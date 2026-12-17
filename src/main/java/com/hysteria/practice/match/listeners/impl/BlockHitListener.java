package com.hysteria.practice.match.listeners.impl;

import com.hysteria.practice.player.profile.Profile;
import com.hysteria.practice.player.profile.ProfileState;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class BlockHitListener implements Listener {

	@EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
	public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
		if (!(event.getDamager() instanceof Player) || !(event.getEntity() instanceof Player)) return;

		Player victim = (Player) event.getEntity();
		if (!victim.isBlocking()) return;

		Profile profile = Profile.get(victim.getUniqueId());
		if (profile == null || profile.getState() != ProfileState.FIGHTING) return;

		if (!profile.getOptions().blockhitNotifier()) return;

		victim.playSound(victim.getLocation(), Sound.NOTE_PLING, 1.0F, 1.5F);
	}
}