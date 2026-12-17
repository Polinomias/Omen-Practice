package com.hysteria.practice.utilities;

import com.hysteria.practice.match.impl.BasicTeamMatch;
import com.hysteria.practice.player.profile.Profile;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

public class LocationUtil {

	public static Location[] getFaces(Location start) {
		Location[] faces = new Location[4];
		faces[0] = new Location(start.getWorld(), start.getX() + 1, start.getY(), start.getZ());
		faces[1] = new Location(start.getWorld(), start.getX() - 1, start.getY(), start.getZ());
		faces[2] = new Location(start.getWorld(), start.getX(), start.getY() + 1, start.getZ());
		faces[3] = new Location(start.getWorld(), start.getX(), start.getY() - 1, start.getZ());
		return faces;
	}

	public static String serialize(Location location) {
		if (location == null) {
			return "null";
		}

		return location.getWorld().getName() + ":" + location.getX() + ":" + location.getY() + ":" + location.getZ() +
		       ":" + location.getYaw() + ":" + location.getPitch();
	}

	public static Location deserialize(String source) {
		if (source == null) {
			return null;
		}

		String[] split = source.split(":");
		World world = Bukkit.getServer().getWorld(split[0]);

		if (world == null) {
			return null;
		}

		return new Location(world, Double.parseDouble(split[1]), Double.parseDouble(split[2]), Double.parseDouble(split[3]), Float.parseFloat(split[4]), Float.parseFloat(split[5]));
	}

	public static boolean isTeamPortal(Player player) {
		Profile profile = Profile.get(player.getUniqueId());
		if (profile == null || profile.getMatch() == null) return false;
		if (!(profile.getMatch() instanceof BasicTeamMatch)) return false;

		BasicTeamMatch match = (BasicTeamMatch) profile.getMatch();
		Location portal = player.getLocation();
		boolean isTeamA = match.getParticipantA().containsPlayer(player.getUniqueId());

		Location ownSpawn = isTeamA ? match.getArena().getSpawnA() : match.getArena().getSpawnB();
		Location enemySpawn = isTeamA ? match.getArena().getSpawnB() : match.getArena().getSpawnA();

		if (ownSpawn == null || enemySpawn == null || ownSpawn.getWorld() != portal.getWorld()) return false;

		return portal.distanceSquared(ownSpawn) < portal.distanceSquared(enemySpawn);
	}
}
