package com.hysteria.practice.utilities;

import com.hysteria.practice.game.arena.cuboid.Cuboid;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;

import java.util.ArrayList;
import java.util.List;

public class CellUtil {

	private static final int RADIUS = 3;
	private static final int HEIGHT = 4;

	public static List<BlockState> buildCell(Cuboid cuboid) {
		if (cuboid == null) return new ArrayList<>();
		Location center = cuboid.getCenter();
		center.setY(cuboid.getLowerCorner().getY() + 1);
		return buildCell(center);
	}

	public static List<BlockState> buildCell(Location center) {
		List<BlockState> originals = new ArrayList<>();
		if (center == null || center.getWorld() == null) return originals;

		World world = center.getWorld();
		int baseY = center.getBlockY() - 1;
		int cx = center.getBlockX();
		int cz = center.getBlockZ();

		for (int y = 0; y < HEIGHT; y++) {
			for (int x = -RADIUS; x <= RADIUS; x++) {
				for (int z = -RADIUS; z <= RADIUS; z++) {
					if (Math.abs(x) != RADIUS && Math.abs(z) != RADIUS) continue;

					Block block = world.getBlockAt(cx + x, baseY + y, cz + z);
					if (block.getType() == Material.AIR || block.getType() == Material.GLASS) {
						originals.add(block.getState());
						block.setType(Material.GLASS);
					}
				}
			}
		}
		return originals;
	}

	public static void removeCells(List<BlockState> cells) {
		if (cells == null) return;

		// Restore in reverse order so the ORIGINAL state (recorded first) wins
		for (int i = cells.size() - 1; i >= 0; i--) {
			cells.get(i).update(true, false);
		}
		cells.clear();
	}

	/**
	 * Copies a cage template onto the given anchor (the team spawn of the map).
	 *
	 * <p>The template box is centered on the anchor's X/Z and its bottom edge is placed at
	 * anchor Y - 1, in the anchor's world (the template's own world is irrelevant).
	 * The template shell (its 6 faces) is stamped onto open air; any other glass found
	 * around the anchor (legacy cage or static map cage) is cleared to air first so the
	 * new cage replaces it. Original block states are recorded so they can be restored
	 * when the cells are removed.
	 */
	public static List<BlockState> buildCellTemplate(Cuboid template, Location anchor) {
		List<BlockState> originals = new ArrayList<>();
		if (template == null || anchor == null || anchor.getWorld() == null) return originals;

		World world = anchor.getWorld();

		World templateWorld;
		try {
			templateWorld = template.getWorld();
		} catch (IllegalStateException e) {
			// Template world not loaded at the moment; assume it is the same world as the anchor
			// (multi-map setups commonly live in one world).
			templateWorld = world;
		}

		int tw = template.getUpperX() - template.getLowerX() + 1;
		int th = template.getUpperY() - template.getLowerY() + 1;
		int td = template.getUpperZ() - template.getLowerZ() + 1;

		int minX = anchor.getBlockX() - tw / 2;
		int minZ = anchor.getBlockZ() - td / 2;
		int minY = anchor.getBlockY() - 1;
		int maxX = minX + tw - 1;
		int maxZ = minZ + td - 1;
		int maxY = minY + th - 1;

		// Region to clean: union of the template footprint and the legacy cage box
		int clearX1 = Math.min(minX, anchor.getBlockX() - RADIUS);
		int clearX2 = Math.max(maxX, anchor.getBlockX() + RADIUS);
		int clearZ1 = Math.min(minZ, anchor.getBlockZ() - RADIUS);
		int clearZ2 = Math.max(maxZ, anchor.getBlockZ() + RADIUS);
		int clearY1 = Math.min(minY, anchor.getBlockY() - 1);
		int clearY2 = Math.max(maxY, anchor.getBlockY() + HEIGHT - 2);

		// Phase 1: remove EVERY glass block in the region (static/legacy cage), so the old
		// crystal cage is demolished before the template is stamped over it.
		for (int y = clearY1; y <= clearY2; y++) {
			for (int x = clearX1; x <= clearX2; x++) {
				for (int z = clearZ1; z <= clearZ2; z++) {
					Block block = world.getBlockAt(x, y, z);
					if (block.getType() == Material.GLASS) {
						originals.add(block.getState());
						block.setType(Material.AIR);
					}
				}
			}
		}

		// Phase 2: copy the WHOLE template box (every non-air block, including interior,
		// materials and data) onto the target position. Air stays air.
		int tMinX = template.getLowerX();
		int tMinY = template.getLowerY();
		int tMinZ = template.getLowerZ();

		for (int y = 0; y < th; y++) {
			for (int x = 0; x < tw; x++) {
				for (int z = 0; z < td; z++) {
					Block src = templateWorld.getBlockAt(tMinX + x, tMinY + y, tMinZ + z);
					if (src.getType() == Material.AIR) continue;

					Block target = world.getBlockAt(minX + x, minY + y, minZ + z);
					if (target.getType() != Material.AIR) continue;

					originals.add(target.getState());
					target.setType(src.getType());
					target.setData(src.getData());
				}
			}
		}

		return originals;
	}
}