package com.hysteria.practice.player.profile.modmode;

import com.hysteria.practice.player.profile.visibility.VisibilityLogic;
import com.hysteria.practice.utilities.MessageFormat;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import com.hysteria.practice.Locale;
import com.hysteria.practice.HyPractice;
import com.hysteria.practice.match.command.SpectateCommand;
import com.hysteria.practice.player.profile.Profile;
import com.hysteria.practice.player.profile.ProfileState;
import com.hysteria.practice.player.profile.hotbar.Hotbar;
import com.hysteria.practice.player.profile.hotbar.impl.HotbarItem;
import me.activated.core.api.player.PlayerData;
import me.activated.core.plugin.Nightmare;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class ModmodeListener implements Listener {

    /**
     * Staff mode normally locks building down, but Nightmare's build mode is an explicit
     * opt-in from the staff member, so it takes precedence.
     */
    private static boolean isBuildMode(Player player) {
        PlayerData playerData = Nightmare.INSTANCE.getPlayerManagement().getPlayerData(player.getUniqueId());
        return playerData != null && playerData.isBuildMode();
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getItem() != null && (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK)) {
            Player player = event.getPlayer();
            Profile profile = Profile.get(player.getUniqueId());
            HotbarItem hotbarItem = Hotbar.fromItemStack(event.getItem());

            if (hotbarItem != null) {
                if (hotbarItem == HotbarItem.RANDOM_TELEPORT) {
                    event.setCancelled(true);
                    List<Player> players = Bukkit.getOnlinePlayers().stream()
                            .filter(player1 -> Profile.get(player1.getUniqueId()).getState() == ProfileState.FIGHTING)
                            .collect(Collectors.toList());

                    if (players.isEmpty()) {
                        new MessageFormat(Locale.STAFF_MODE_NO_PLAYERS_SPEC.format(profile.getLocale()))
                                .send(player);
                    } else {
                        Player target = players.get(ThreadLocalRandom.current().nextInt(players.size()));
                        SpectateCommand.spectate(player, target);
                    }
                }
                else if (hotbarItem == HotbarItem.RESET) {
                    if (profile.getMatch() != null) {
                        profile.getMatch().removeSpectator(player);
                        profile.setMatch(null);
                    }
                    HyPractice.get().getEssentials().teleportToSpawn(player);
                    for (Player otherPlayer : Bukkit.getOnlinePlayers()) {
                        VisibilityLogic.handle(player, otherPlayer);
                        VisibilityLogic.handle(otherPlayer, player);
                    }
                    new MessageFormat(Locale.STAFF_MODE_NOW_IN_SPAWN.format(profile.getLocale()))
                            .send(player);
                }
            }
        }
    }

    /**
     * While in Omen staffmode, /tp &lt;player&gt; and /teleport &lt;player&gt; act as /spec.
     * Any other /tp usage (coords, two players) or when not in staffmode is left alone.
     */
    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onStaffModeTeleportAlias(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        Profile profile = Profile.get(player.getUniqueId());
        if (profile.getState() != ProfileState.STAFF_MODE) {
            return;
        }

        String raw = event.getMessage().trim();
        if (raw.isEmpty() || raw.charAt(0) != '/') {
            return;
        }

        String withoutSlash = raw.substring(1);
        String[] parts = withoutSlash.split("\\s+");
        if (parts.length != 2) {
            return;
        }

        String label = parts[0].toLowerCase();
        // Strip plugin prefix e.g. nightmare:tp
        int colon = label.indexOf(':');
        if (colon >= 0) {
            label = label.substring(colon + 1);
        }

        if (!label.equals("tp") && !label.equals("teleport")) {
            return;
        }

        Player target = Bukkit.getPlayer(parts[1]);
        event.setCancelled(true);
        SpectateCommand.spectate(player, target);
    }

    @EventHandler
    public void onPlayerInteractEntityEvent(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        Profile profile = Profile.get(player.getUniqueId());

        if (profile.getState() == ProfileState.STAFF_MODE && event.getRightClicked() instanceof Player && player.getItemInHand() != null) {
            Player target = (Player) event.getRightClicked();

            if (Hotbar.fromItemStack(player.getItemInHand()) == HotbarItem.VIEW_INVENTORYSTAFF) {
                player.performCommand("invsee " + target.getName());
            }

            if (Hotbar.fromItemStack(player.getItemInHand()) == HotbarItem.FREEZE) {
                player.performCommand("ss " + target.getName());
            }
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Profile profile = Profile.get(player.getUniqueId());

        if (profile.getState() == ProfileState.STAFF_MODE && !isBuildMode(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Profile profile = Profile.get(player.getUniqueId());

        if (profile.getState() == ProfileState.STAFF_MODE && !isBuildMode(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        Modmode.getStaffmode().remove(player.getUniqueId());
    }
}
