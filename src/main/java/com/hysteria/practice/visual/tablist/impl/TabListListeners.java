package com.hysteria.practice.visual.tablist.impl;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class TabListListeners implements Listener {

    private final TabList instance;

    public TabListListeners(TabList instance) {
        this.instance = instance;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        instance.getTablists().put(player.getUniqueId(), new GhostlyTablist(player, instance));
        for (GhostlyTablist tablist : instance.getTablists().values()) {
            if (tablist.getPlayer().getUniqueId().equals(player.getUniqueId())) continue;
            tablist.hideRealPlayer(player);
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        instance.getTablists().remove(player.getUniqueId());
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        GhostlyTablist tablist = instance.getTablists().get(event.getPlayer().getUniqueId());
        if (tablist != null) {
            tablist.removeRealPlayers();
        }
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        GhostlyTablist tablist = instance.getTablists().get(event.getPlayer().getUniqueId());
        if (tablist == null) return;

        // Skipping remove on world change while in a match — REMOVE_PLAYER after arena
        // teleport is what made opponents invisible in-game on 1.8.
        com.hysteria.practice.player.profile.Profile profile =
                com.hysteria.practice.player.profile.Profile.get(event.getPlayer().getUniqueId());
        if (profile != null && profile.getMatch() != null
                && (profile.getState() == com.hysteria.practice.player.profile.ProfileState.FIGHTING
                || profile.getState() == com.hysteria.practice.player.profile.ProfileState.SPECTATING
                || profile.getState() == com.hysteria.practice.player.profile.ProfileState.EVENT
                || profile.getState() == com.hysteria.practice.player.profile.ProfileState.STAFF_MODE)) {
            return;
        }

        tablist.removeRealPlayers();
    }

}
