package com.hysteria.practice.game.bridge;

import com.hysteria.practice.HyPractice;
import com.hysteria.practice.game.arena.cuboid.Cuboid;

import java.io.IOException;

public class BridgeTemplate {

	private static Cuboid redCageTemplate;
	private static Cuboid blueCageTemplate;

	static {
		redCageTemplate = loadTemplate("RED");
		blueCageTemplate = loadTemplate("BLUE");
	}

	public static Cuboid getRedCageTemplate() {
		if (redCageTemplate == null) {
			redCageTemplate = loadTemplate("RED");
			if (redCageTemplate == null) {
				System.out.println("[Omen-Bridge] Plantilla RED no disponible (sin valores validos en config.yml BRIDGE.RED_CAGE_TEMPLATE)");
			}
		}
		return redCageTemplate;
	}

	public static Cuboid getBlueCageTemplate() {
		if (blueCageTemplate == null) {
			blueCageTemplate = loadTemplate("BLUE");
			if (blueCageTemplate == null) {
				System.out.println("[Omen-Bridge] Plantilla BLUE no disponible (sin valores validos en config.yml BRIDGE.BLUE_CAGE_TEMPLATE)");
			}
		}
		return blueCageTemplate;
	}

	public static void setTemplate(String team, Cuboid cuboid) {
		if (team.equalsIgnoreCase("red")) {
			redCageTemplate = cuboid;
		} else if (team.equalsIgnoreCase("blue")) {
			blueCageTemplate = cuboid;
		}

		String path = "BRIDGE." + team.toUpperCase() + "_CAGE_TEMPLATE";

		HyPractice.get().getMainConfig().getConfiguration().set(path + ".world", cuboid.getWorldName());
		HyPractice.get().getMainConfig().getConfiguration().set(
				path + ".corner1", cuboid.getLowerX() + ":" + cuboid.getLowerY() + ":" + cuboid.getLowerZ());
		HyPractice.get().getMainConfig().getConfiguration().set(
				path + ".corner2", cuboid.getUpperX() + ":" + cuboid.getUpperY() + ":" + cuboid.getUpperZ());

		try {
			HyPractice.get().getMainConfig().getConfiguration().save(HyPractice.get().getMainConfig().getFile());
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private static Cuboid loadTemplate(String team) {
		String path = "BRIDGE." + team + "_CAGE_TEMPLATE";
		if (!HyPractice.get().getMainConfig().getConfiguration().contains(path)) {
			System.out.println("[Omen-Bridge] loadTemplate(" + team + "): ruta " + path + " NO existe en config.yml");
			return null;
		}

		String world = HyPractice.get().getMainConfig().getString(path + ".world");
		String corner1 = HyPractice.get().getMainConfig().getString(path + ".corner1");
		String corner2 = HyPractice.get().getMainConfig().getString(path + ".corner2");

		if (world == null || corner1 == null || corner2 == null) {
			System.out.println("[Omen-Bridge] loadTemplate(" + team + "): faltan world/corner1/corner2 (world=" + world + ", corner1=" + corner1 + ", corner2=" + corner2 + ")");
			// Legacy format: two serialized locations (world:x:y:z:yaw:pitch)
			String serialized1 = HyPractice.get().getMainConfig().getString(path + ".location1");
			String serialized2 = HyPractice.get().getMainConfig().getString(path + ".location2");
			if (serialized1 == null || serialized2 == null) {
				System.out.println("[Omen-Bridge] loadTemplate(" + team + "): tampoco hay location1/location2");
				return null;
			}
			Cuboid legacy = fromSerializedLocations(serialized1, serialized2);
			if (legacy != null) {
				System.out.println("[Omen-Bridge] loadTemplate(" + team + "): cargo formato legacy location1/location2");
			}
			return legacy;
		}

		String[] p1 = corner1.split(":");
		String[] p2 = corner2.split(":");
		if (p1.length != 3 || p2.length != 3) {
			System.out.println("[Omen-Bridge] loadTemplate(" + team + "): corner1/corner2 con formato invalido (" + corner1 + " / " + corner2 + ")");
			// Legacy format: two serialized locations
			String serialized1 = HyPractice.get().getMainConfig().getString(path + ".location1");
			String serialized2 = HyPractice.get().getMainConfig().getString(path + ".location2");
			if (serialized1 == null || serialized2 == null) {
				System.out.println("[Omen-Bridge] loadTemplate(" + team + "): tampoco hay location1/location2");
				return null;
			}
			return fromSerializedLocations(serialized1, serialized2);
		}

		try {
			Cuboid cuboid = new Cuboid(world,
					Integer.parseInt(p1[0]), Integer.parseInt(p1[1]), Integer.parseInt(p1[2]),
					Integer.parseInt(p2[0]), Integer.parseInt(p2[1]), Integer.parseInt(p2[2]));
			System.out.println("[Omen-Bridge] loadTemplate(" + team + "): plantilla cargada (" + cuboid.getWorldName() + ", " +
					(cuboid.getUpperX() - cuboid.getLowerX() + 1) + "x" +
					(cuboid.getUpperY() - cuboid.getLowerY() + 1) + "x" +
					(cuboid.getUpperZ() - cuboid.getLowerZ() + 1) + ")");
			return cuboid;
		} catch (NumberFormatException e) {
			System.out.println("[Omen-Bridge] loadTemplate(" + team + "): error parseando enteros de corner1/corner2 (" + corner1 + " / " + corner2 + ")");
			return null;
		}
	}

	private static Cuboid fromSerializedLocations(String serialized1, String serialized2) {
		String world = serialized1.substring(0, serialized1.indexOf(':'));
		int[] c1 = parseSerialized(serialized1);
		int[] c2 = parseSerialized(serialized2);
		if (c1 == null || c2 == null) {
			return null;
		}
		return new Cuboid(world, c1[0], c1[1], c1[2], c2[0], c2[1], c2[2]);
	}

	private static int[] parseSerialized(String serialized) {
		try {
			String[] p = serialized.split(":");
			if (p.length < 4) {
				return null;
			}
			return new int[]{
					(int) Double.parseDouble(p[1]),
					(int) Double.parseDouble(p[2]),
					(int) Double.parseDouble(p[3])
			};
		} catch (NumberFormatException e) {
			return null;
		}
	}
}