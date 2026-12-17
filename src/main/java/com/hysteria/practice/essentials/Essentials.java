package com.hysteria.practice.essentials;

import com.hysteria.practice.HyPractice;
import com.hysteria.practice.essentials.event.SpawnTeleportEvent;
import com.hysteria.practice.utilities.LocationUtil;
import com.hysteria.practice.utilities.chat.CC;
import com.hysteria.practice.player.profile.Profile;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.util.List;
import java.util.logging.Level;

public class Essentials {

	private final HyPractice plugin;
	@Setter @Getter private Location spawn;
	@Setter @Getter private Location partySpawn;
	@Setter @Getter private Location fpsSpawn;
	@Setter @Getter private List<String> motd;

	public Essentials(HyPractice plugin) {
		this.plugin = plugin;
		this.spawn = LocationUtil.deserialize(plugin.getMainConfig().getString("ESSENTIAL_SPAWN_LOCATION"));
		this.partySpawn = LocationUtil.deserialize(plugin.getMainConfig().getString("ESSENTIAL_PARTY_SPAWN_LOCATION"));
		this.fpsSpawn = LocationUtil.deserialize(plugin.getMainConfig().getString("ESSENTIAL_FPS_SPAWN_LOCATION"));
		if(spawn != null){
			Bukkit.getWorlds().get(0).setSpawnLocation(spawn.getBlockX(), spawn.getBlockY(), spawn.getBlockZ());
		} else {
			Bukkit.getLogger().log(Level.WARNING, "World spawn not found");
		}
		this.motd = CC.translate(plugin.getLangConfig().getStringList("MOTD"));
	}

	public void setSpawnAndSave(Location location) {
		spawn = location;
		saveSpawn("ESSENTIAL_SPAWN_LOCATION", this.spawn);
	}

	public void setPartySpawnAndSave(Location location) {
		partySpawn = location;
		saveSpawn("ESSENTIAL_PARTY_SPAWN_LOCATION", this.partySpawn);
	}

	public void setFpsSpawnAndSave(Location location) {
		fpsSpawn = location;
		saveSpawn("ESSENTIAL_FPS_SPAWN_LOCATION", this.fpsSpawn);
	}

	private void saveSpawn(String key, Location location) {
		if (location == null) {
			plugin.getMainConfig().getConfiguration().set(key, null);
		} else {
			plugin.getMainConfig().getConfiguration().set(key, LocationUtil.serialize(location));
		}

		try {
			plugin.getMainConfig().getConfiguration().save(plugin.getMainConfig().getFile());
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public void teleportToSpawn(Player player) {
		Location location = getSpawnLocation(player);

		SpawnTeleportEvent event = new SpawnTeleportEvent(player, location);
		event.call();

		if (!event.isCancelled() && event.getLocation() != null) {
			player.teleport(event.getLocation());
		}

		if (isAtPartySpawn(player)) {
			com.hysteria.practice.player.profile.visibility.VisibilityLogic.refreshAll();
		}
	}

	public boolean isAtPartySpawn(Player player) {
		return isNearSpawn(player, partySpawn);
	}

	public boolean isAtSpawn(Player player) {
		return isNearSpawn(player, spawn) || isNearSpawn(player, partySpawn) || isNearSpawn(player, fpsSpawn);
	}

	private boolean isNearSpawn(Player player, Location location) {
		if (location == null) return false;
		if (player.getWorld() == null || !player.getWorld().equals(location.getWorld())) return false;
		return player.getLocation().distanceSquared(location) <= (50D * 50D);
	}

	private Location getSpawnLocation(Player player) {
		Profile profile = Profile.get(player.getUniqueId());

		if (profile != null) {
			if (profile.getParty() != null && partySpawn != null) {
				return partySpawn;
			}
			if (profile.getOptions().fpsMode() && fpsSpawn != null) {
				return fpsSpawn;
			}
		}

		return spawn == null ? plugin.getServer().getWorlds().get(0).getSpawnLocation() : spawn;
	}

	public void clearEntities(World world) {
		for (Entity entity : world.getEntities()) {
			if (entity.getType() == EntityType.PLAYER) continue;

			entity.remove();
		}
	}

	public int clearEntities(World world, EntityType... excluded) {
		int removed = 0;

		entityLoop:
		for (Entity entity : world.getEntities()) {
			if (entity instanceof Item) {
				removed++;
				entity.remove();
				continue;
			}

			for (EntityType type : excluded) {
				if (entity.getType() == EntityType.PLAYER) continue entityLoop;

				if (entity.getType() == type) continue entityLoop;
			}

			removed++;
			entity.remove();
		}

		return removed;
	}

}
