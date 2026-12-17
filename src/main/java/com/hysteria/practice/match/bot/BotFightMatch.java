package com.hysteria.practice.match.bot;

import com.hysteria.practice.HyPractice;
import com.hysteria.practice.game.arena.Arena;
import com.hysteria.practice.game.kit.Kit;
import com.hysteria.practice.match.Match;
import com.hysteria.practice.match.MatchState;
import com.hysteria.practice.match.participant.MatchGamePlayer;
import com.hysteria.practice.player.profile.Profile;
import com.hysteria.practice.player.profile.meta.ProfileKitData;
import com.hysteria.practice.player.profile.participant.alone.GameParticipant;
import com.hysteria.practice.player.queue.Queue;
import com.hysteria.practice.utilities.PlayerUtil;
import com.hysteria.practice.utilities.TimeUtil;
import com.hysteria.practice.utilities.chat.ChatComponentBuilder;
import me.activated.core.commons.npc.Npc;
import me.activated.core.commons.npc.NpcAttackEvent;
import me.activated.core.commons.npc.NpcManagement;
import me.activated.core.plugin.Nightmare;
import net.md_5.bungee.api.chat.BaseComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BotFightMatch extends Match implements Listener {

    private final Player player;
    private final BotDifficulty difficulty;
    private final GameParticipant<MatchGamePlayer> playerParticipant;
    private final List<GameParticipant<MatchGamePlayer>> participants;
    private final NpcManagement npcManagement;
    private int botHealCharges;
    private Npc botNpc;
    private BukkitRunnable botTask;
    private int botHealth = 20;
    private int botHits;
    private int playerHits;
    private int playerHitCooldown;
    private int botHealCooldown;
    private int regenerationTicks;
    private int strafeTicks;
    private int retreatTicks;
    private int wTapTicks;
    private int wTapCooldown;
    private double attackProgress;
    private int strafeDirection = 1;
    private boolean ended;
    private Boolean playerWon;

    public BotFightMatch(Player player, Kit kit, Arena arena, BotDifficulty difficulty) {
        super((Queue) null, kit, arena, false);
        this.player = player;
        this.difficulty = difficulty;
        this.playerParticipant = new GameParticipant<>(
                new MatchGamePlayer(player.getUniqueId(), player.getName()));
        this.participants = Collections.singletonList(this.playerParticipant);
        this.botHealCharges = countHealingPotions(kit);
        Plugin nightmarePlugin = Bukkit.getPluginManager().getPlugin("Nightmare");
        this.npcManagement = nightmarePlugin instanceof Nightmare
                ? ((Nightmare) nightmarePlugin).getNpcManagement() : null;
    }

    @Override
    public void start() {
        if (this.npcManagement == null) {
            player.sendMessage(ChatColor.RED + "Omen Practice is no available");
            Match.getMatches().remove(this);
            return;
        }

        Bukkit.getPluginManager().registerEvents(this, HyPractice.get());
        super.start();
        this.startBotTask();
    }

    @Override
    public void setupPlayer(Player player) {
        super.setupPlayer(player);
        PlayerUtil.allowMovement(player);
        player.teleport(getArena().getSpawnA());
        player.setHealth(player.getMaxHealth());
        player.setFoodLevel(20);
        player.setFallDistance(0.0F);
    }

    @Override
    protected boolean shouldBuildBridgeCells() {
        return false;
    }

    private void startBotTask() {
        this.botTask = new BukkitRunnable() {
            private int ticks;

            @Override
            public void run() {
                if (ended || !player.isOnline()) {
                    if (!ended) finish(false);
                    cancel();
                    return;
                }

                if (getState() != MatchState.PLAYING_ROUND) return;
                if (botNpc == null) {
                    spawnBot();
                    if (botNpc == null) {
                        player.sendMessage(ChatColor.RED + "The bot could not be spawned.");
                        abortMatch();
                        cancel();
                        return;
                    }
                }

                ticks++;
                if (ticks % 2 == 0) moveBot();
                if (playerHitCooldown > 0) playerHitCooldown--;
                if (botHealCooldown > 0) botHealCooldown--;
                if (wTapCooldown > 0) wTapCooldown--;
                healBot();

                if (canAttackPlayer()) {
                    attackProgress += difficulty.getCps() / 20.0D;
                    while (attackProgress >= 1.0D && canAttackPlayer() && !ended) {
                        attackProgress -= 1.0D;
                        attackPlayer();
                    }
                } else {
                    attackProgress = 0.0D;
                }
            }
        };
        this.botTask.runTaskTimer(HyPractice.get(), 1L, 1L);
    }

    private static int countHealingPotions(Kit kit) {
        int charges = 0;
        for (ItemStack item : kit.getKitLoadout().getContents()) {
            if (item == null || item.getType() != Material.POTION) continue;

            int potionType = item.getDurability() & 0xF;
            if (potionType == 1 || potionType == 5) charges += item.getAmount();
        }
        return charges;
    }

    private void spawnBot() {
        Location spawn = getArena().getSpawnB();
        if (spawn == null || spawn.getWorld() == null) return;

        this.botNpc = npcManagement.createTemporaryBotNpc(
                "OmenBot" + difficulty.name().substring(0, 1), spawn, player);
        if (botNpc == null) return;

        botNpc.setEquipment(Npc.EquipmentSlot.HELMET, getKit().getKitLoadout().getArmor()[3]);
        botNpc.setEquipment(Npc.EquipmentSlot.CHESTPLATE, getKit().getKitLoadout().getArmor()[2]);
        botNpc.setEquipment(Npc.EquipmentSlot.LEGGINGS, getKit().getKitLoadout().getArmor()[1]);
        botNpc.setEquipment(Npc.EquipmentSlot.BOOTS, getKit().getKitLoadout().getArmor()[0]);
        botNpc.setEquipment(Npc.EquipmentSlot.HAND, getKit().getKitLoadout().getContents().length == 0
                ? null : getKit().getKitLoadout().getContents()[0]);
        npcManagement.updateEquipment(botNpc);
    }

    private void moveBot() {
        Location current = botNpc.getLocation();
        Location target = player.getLocation();
        if (current == null || target.getWorld() == null
                || !current.getWorld().equals(target.getWorld())) {
            abortMatch();
            return;
        }

        Vector towardPlayer = target.toVector().subtract(current.toVector());
        towardPlayer.setY(0);
        double distance = towardPlayer.length();
        if (distance < 0.001D) return;
        towardPlayer.normalize();

        if (++strafeTicks >= Math.max(8, 24 - difficulty.getCps() / 2)) {
            strafeTicks = 0;
            if (Math.random() < 0.35D) strafeDirection *= -1;
        }

        double spacing = Math.max(0.8D, difficulty.getAttackRange() - 0.35D);
        double forward = distance > spacing + 0.15D ? 1.0D
                : distance < spacing - 0.2D ? -0.75D : 0.0D;
        if (wTapTicks > 0) {
            wTapTicks--;
            forward = 0.0D;
        }
        if (retreatTicks > 0) {
            retreatTicks--;
            forward = -1.0D;
        }

        Vector strafe = new Vector(-towardPlayer.getZ(), 0, towardPlayer.getX())
                .multiply(strafeDirection * (distance < spacing + 0.5D ? 0.85D : 0.5D));
        Vector direction = towardPlayer.multiply(forward).add(strafe);
        if (direction.lengthSquared() < 0.001D) {
            current.setDirection(target.toVector().subtract(current.toVector()));
            if (!npcManagement.moveTemporaryBotNpc(botNpc, current, player)) abortMatch();
            return;
        }
        direction.normalize().multiply(difficulty.getMoveSpeed() * 2.0D);

        Location next = current.clone().add(direction);
        next.setY(resolveStepHeight(current, next));
        if (!isSpaceClear(next)) {
            Vector sideways = new Vector(-direction.getZ(), 0, direction.getX()).normalize()
                    .multiply(difficulty.getMoveSpeed() * 2.0D);
            Location alternate = current.clone().add(sideways);
            alternate.setY(resolveStepHeight(current, alternate));
            if (isSpaceClear(alternate)) {
                next = alternate;
            } else {
                alternate = current.clone().subtract(sideways);
                alternate.setY(resolveStepHeight(current, alternate));
                if (!isSpaceClear(alternate)) return;
                next = alternate;
            }
        }

        next.setDirection(target.toVector().subtract(next.toVector()));
        if (!npcManagement.moveTemporaryBotNpc(botNpc, next, player)) abortMatch();
    }

    private void healBot() {
        if (botHealth >= 20) return;

        if (getKit().getGameRules().isHealthRegeneration() && ++regenerationTicks >= 40) {
            regenerationTicks = 0;
            botHealth = Math.min(20, botHealth + 1);
        }

        if (botHealCharges <= 0 || botHealCooldown > 0 || botHealth > 12) return;
        botHealth = Math.min(20, botHealth + 4);
        botHealCharges--;
        botHealCooldown = 80;
        if (botNpc != null) npcManagement.animateTemporaryBotNpc(botNpc, player, 0);
    }

    private double resolveStepHeight(Location current, Location next) {
        int currentY = current.getBlockY();
        int nextX = next.getBlockX();
        int nextZ = next.getBlockZ();
        Block feet = next.getWorld().getBlockAt(nextX, currentY, nextZ);
        Block head = next.getWorld().getBlockAt(nextX, currentY + 1, nextZ);

        if (feet.getType() != Material.AIR && head.getType() == Material.AIR) return currentY + 1.0D;
        if (feet.getType() == Material.AIR
                && next.getWorld().getBlockAt(nextX, currentY - 1, nextZ).getType() != Material.AIR) {
            return currentY;
        }
        return current.getY();
    }

    private boolean isSpaceClear(Location location) {
        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();
        return location.getWorld().getBlockAt(x, y, z).getType() == Material.AIR
                && location.getWorld().getBlockAt(x, y + 1, z).getType() == Material.AIR;
    }

    private boolean canAttackPlayer() {
        if (botNpc == null || getState() != MatchState.PLAYING_ROUND) return false;
        Location botLocation = botNpc.getLocation();
        if (botLocation == null || !botLocation.getWorld().equals(player.getWorld())) return false;
        double dx = botLocation.getX() - player.getLocation().getX();
        double dz = botLocation.getZ() - player.getLocation().getZ();
        return dx * dx + dz * dz <= difficulty.getAttackRange() * difficulty.getAttackRange()
                && Math.abs(botLocation.getY() - player.getLocation().getY()) <= 3.0D;
    }

    private void attackPlayer() {
        npcManagement.animateTemporaryBotNpc(botNpc, player, 0);
        if (wTapCooldown == 0) {
            wTapTicks = 1;
            wTapCooldown = 10;
        }
        playerHits++;
        MatchGamePlayer gamePlayer = getGamePlayer(player);
        if (gamePlayer != null) gamePlayer.resetCombo();

        if (getKit().getGameRules().isBoxing()) {
            int maxHits = HyPractice.get().getMainConfig().getInteger("MATCH.BOXING_MAX_HITS");
            if (playerHits >= maxHits) {
                finish(false);
            }
            return;
        }

        if (getKit().getGameRules().isNodamage() || getKit().getGameRules().isSpleef()) {
            player.setVelocity(knockbackFromBot());
            return;
        }

        double remainingHealth = player.getHealth() - difficulty.getDamage();
        if (player.getNoDamageTicks() > player.getMaximumNoDamageTicks() / 2) {
            player.setVelocity(knockbackFromBot());
            return;
        }
        player.setNoDamageTicks(player.getMaximumNoDamageTicks());
        if (remainingHealth <= 0.0D) {
            player.setHealth(1.0D);
            finish(false);
            return;
        }
        player.setHealth(remainingHealth);
        player.setVelocity(knockbackFromBot());
    }

    private Vector knockbackFromBot() {
        Vector away = player.getLocation().toVector().subtract(botNpc.getLocation().toVector());
        away.setY(0);
        if (away.lengthSquared() < 0.001D) away = new Vector(0, 0, 1);
        away.normalize().multiply(0.32D).setY(0.18D);
        return away;
    }

    @EventHandler
    public void onNpcAttack(NpcAttackEvent event) {
        if (ended || getState() != MatchState.PLAYING_ROUND || playerHitCooldown > 0
                || botNpc == null || botNpc.getLocation() == null || event.getNpc() != botNpc
                || !event.getPlayer().getUniqueId().equals(player.getUniqueId())) return;
        if (getState() != MatchState.PLAYING_ROUND || player.getLocation().distanceSquared(botNpc.getLocation())
                > 4.0D * 4.0D) return;

        this.handlePlayerHit(this.getHeldItemDamage());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (event.getEntity().getUniqueId().equals(player.getUniqueId())) finish(false);
    }

    private void handlePlayerHit(int damage) {
        playerHitCooldown = Math.max(1, getKit().getGameRules().getHitDelay() / 2);
        botHits++;
        if (botNpc != null) {
            npcManagement.animateTemporaryBotNpc(botNpc, player, 1);
            npcManagement.animateTemporaryBotNpc(botNpc, player, 0);
            applyBotKnockback();
        }
        MatchGamePlayer gamePlayer = getGamePlayer(player);
        if (gamePlayer != null) gamePlayer.handleHit();

        if (getKit().getGameRules().isBoxing()) {
            int maxHits = HyPractice.get().getMainConfig().getInteger("MATCH.BOXING_MAX_HITS");
            if (botHits >= maxHits) finish(true);
            return;
        }

        int armorPoints = getBotArmorPoints();
        double reduction = Math.max(0.2D, 1.0D - armorPoints * 0.04D);
        botHealth -= Math.max(1, (int) Math.ceil(damage * reduction));
        if (botHealth <= 0) {
            finish(true);
        }
    }

    private int getBotArmorPoints() {
        int points = 0;
        ItemStack[] armor = getKit().getKitLoadout().getArmor();
        for (int slot = 0; slot < armor.length; slot++) {
            ItemStack item = armor[slot];
            if (item == null) continue;
            String type = item.getType().name();
            int slotPoints = 0;
            if (slot == 0) {
                if (type.endsWith("_BOOTS")) slotPoints = armorPoints(type, 1, 1, 1, 2, 3);
            } else if (slot == 1) {
                if (type.endsWith("_LEGGINGS")) slotPoints = armorPoints(type, 2, 3, 4, 5, 6);
            } else if (slot == 2) {
                if (type.endsWith("_CHESTPLATE")) slotPoints = armorPoints(type, 3, 5, 5, 6, 8);
            } else if (type.endsWith("_HELMET")) {
                slotPoints = armorPoints(type, 1, 2, 2, 2, 3);
            }
            points += slotPoints;
        }
        return Math.min(20, points);
    }

    private int armorPoints(String type, int leather, int gold, int chain, int iron, int diamond) {
        if (type.startsWith("LEATHER")) return leather;
        if (type.startsWith("GOLD")) return gold;
        if (type.startsWith("CHAINMAIL")) return chain;
        if (type.startsWith("IRON")) return iron;
        if (type.startsWith("DIAMOND")) return diamond;
        return 0;
    }

    private void applyBotKnockback() {
        Location location = botNpc.getLocation();
        Vector away = location.toVector().subtract(player.getLocation().toVector());
        away.setY(0);
        if (away.lengthSquared() < 0.001D) away = new Vector(1, 0, 0);
        location.add(away.normalize().multiply(0.25D));
        location.setDirection(player.getLocation().toVector().subtract(location.toVector()));
        npcManagement.moveTemporaryBotNpc(botNpc, location, player);
        retreatTicks = 3;
    }

    private int getHeldItemDamage() {
        ItemStack held = player.getItemInHand();
        if (held == null) return 1;
        String type = held.getType().name();
        if (type.endsWith("_SWORD")) {
            if (type.startsWith("DIAMOND")) return 7;
            if (type.startsWith("IRON")) return 6;
            if (type.startsWith("STONE")) return 5;
            return 4;
        }
        if (type.endsWith("_AXE")) {
            if (type.startsWith("DIAMOND")) return 6;
            if (type.startsWith("IRON")) return 5;
            if (type.startsWith("STONE")) return 4;
            return 3;
        }
        return type.equals("AIR") ? 1 : 2;
    }

    @EventHandler
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if (getState() != MatchState.PLAYING_ROUND) return;
        if (!(event.getEntity() instanceof Arrow)) return;
        final Arrow projectile = (Arrow) event.getEntity();
        if (!(projectile.getShooter() instanceof Player)
                || !((Player) projectile.getShooter()).getUniqueId().equals(player.getUniqueId())) return;

        new BukkitRunnable() {
            @Override
            public void run() {
                if (ended || projectile.isDead() || botNpc == null || !player.isOnline()) {
                    cancel();
                    return;
                }
                Location botLocation = botNpc.getLocation();
                if (botLocation != null && botLocation.getWorld().equals(projectile.getWorld())
                        && botLocation.distanceSquared(projectile.getLocation()) <= 1.5D) {
                    projectile.remove();
                    int arrowDamage = Math.max(1, Math.min(8,
                            (int) Math.round(projectile.getVelocity().length() * 2.0D)));
                    handlePlayerHit(arrowDamage);
                    cancel();
                }
            }
        }.runTaskTimer(HyPractice.get(), 1L, 1L);
    }

    private void finish(boolean won) {
        if (ended) return;
        ended = true;
        playerWon = won;

        if (botTask != null) botTask.cancel();
        if (botNpc != null) {
            npcManagement.removeTemporaryBotNpc(botNpc, player);
            botNpc = null;
        }

        MatchGamePlayer gamePlayer = getGamePlayer(player);
        if (gamePlayer != null) {
            gamePlayer.setDead(!won);
            gamePlayer.setDisconnected(!player.isOnline());
        }

        if (player.isOnline()) {
            Profile profile = Profile.get(player.getUniqueId());
            profile.applyMatchResult(getKit(), won);
            ProfileKitData kitData = profile.getKitData().computeIfAbsent(getKit(), kit -> new ProfileKitData());
            if (won) kitData.incrementWon();
            else kitData.incrementLost();
        }

        if (getState() != MatchState.ENDING_MATCH) setState(MatchState.ENDING_MATCH);
        org.bukkit.event.HandlerList.unregisterAll(this);
        super.end();
    }

    private void abortMatch() {
        if (ended) return;
        ended = true;
        playerWon = null;
        if (botTask != null) botTask.cancel();
        if (botNpc != null) {
            npcManagement.removeTemporaryBotNpc(botNpc, player);
            botNpc = null;
        }
        org.bukkit.event.HandlerList.unregisterAll(this);
        if (getState() != MatchState.ENDING_MATCH) setState(MatchState.ENDING_MATCH);
        super.end();
    }

    @Override
    public void forfeit(Player player) {
        if (player.getUniqueId().equals(this.player.getUniqueId())) finish(false);
    }

    @Override
    public void onDeath(Player dead) {
        if (dead.getUniqueId().equals(this.player.getUniqueId())) finish(false);
    }

    @Override
    public void onDisconnect(Player dead) {
        if (!dead.getUniqueId().equals(this.player.getUniqueId()) || ended) return;
        MatchGamePlayer gamePlayer = getGamePlayer(dead);
        if (gamePlayer != null) gamePlayer.setDisconnected(true);
        finish(false);
    }

    @Override
    public boolean canEndMatch() {
        return true;
    }

    @Override
    public boolean canStartRound() {
        return false;
    }

    @Override
    public boolean canEndRound() {
        return true;
    }

    @Override
    public boolean isOnSameTeam(Player first, Player second) {
        return first.getUniqueId().equals(second.getUniqueId());
    }

    @Override
    public List<GameParticipant<MatchGamePlayer>> getParticipants() {
        return participants;
    }

    @Override
    public ChatColor getRelationColor(Player viewer, Player target) {
        return viewer.equals(target) ? ChatColor.GREEN : ChatColor.RED;
    }

    @Override
    public List<String> getScoreboardLines(Player player) {
        List<String> lines = new ArrayList<>();
        lines.add("&7Opponent: " + difficulty.getColor() + difficulty.getDisplayName());
        lines.add("&7Bot health: &f" + Math.max(0, botHealth) + "&c ❤");
        return lines;
    }

    @Override
    public List<BaseComponent[]> generateEndComponents(Player viewer) {
        String result = playerWon == null ? "&c&lBOT FIGHT CANCELLED"
                : Boolean.TRUE.equals(playerWon) ? "&a&lVICTORY" : "&c&lDEFEAT";
        String elapsed = TimeUtil.millisToTimer(System.currentTimeMillis() - getMatchStartTime());
        List<BaseComponent[]> lines = new ArrayList<>();
        lines.add(centerLine(new ChatComponentBuilder(result).create()));
        lines.add(centerLine(new ChatComponentBuilder(" ").create()));
        lines.add(centerLine(new ChatComponentBuilder("&fMode: &e" + getKit().getDisplayName()
                + " &7❘ &fDuration: &c" + elapsed).create()));
        lines.add(centerLine(new ChatComponentBuilder(" ").create()));
        lines.add(centerLine(new ChatComponentBuilder("&fOpponent: " + difficulty.getColor()
                + difficulty.getDisplayName() + " Bot").create()));
        return lines;
    }
}
