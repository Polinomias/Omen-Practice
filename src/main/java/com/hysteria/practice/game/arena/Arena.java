package com.hysteria.practice.game.arena;

import com.google.common.collect.Maps;
import com.hysteria.practice.HyPractice;
import com.hysteria.practice.chunk.ChunkRestorationManager;
import com.hysteria.practice.game.arena.cuboid.Cuboid;
import com.hysteria.practice.game.kit.Kit;
import com.hysteria.practice.utilities.ItemBuilder;
import com.hysteria.practice.utilities.LocationUtil;
import com.hysteria.practice.utilities.chat.CC;
import org.bukkit.*;
import com.hysteria.practice.game.arena.impl.SharedArena;
import com.hysteria.practice.game.arena.impl.StandaloneArena;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class Arena extends Cuboid {

	@Getter private final static List<Arena> arenas = new ArrayList<>();

	@Getter @Setter protected String name;
	@Getter protected String displayName;
	@Setter protected Location spawnA;
	@Setter protected Location spawnB;
	@Setter private ItemStack displayIcon;
	@Getter @Setter private Integer voidY;
	@Getter @Setter private Integer minimumHigh;
	@Getter @Setter private Integer maximumHigh;
	@Getter protected boolean active;
	@Getter @Setter private List<String> kits = new ArrayList<>();
	@Getter @Setter private String author = "Unknown";

	@Getter @Setter List<Integer> ratingList = new ArrayList<>();
	@Getter @Setter private Double rating;

	public Arena(String name, Location location1, Location location2) {
		super(location1, location2);
		this.name = name;
		this.displayIcon = new ItemStack(Material.GRASS);
	}

	public ArenaType getType() {
		return ArenaType.DUPLICATE;
	}

	public boolean isSetup() {
		return getLowerCorner() != null && getUpperCorner() != null && spawnA != null && spawnB != null;
	}

	public int getMaxBuildHeight() {
		if (getUpperCorner() != null) return getUpperCorner().getBlockY() + 5;

		if (spawnA == null || spawnB == null) return 255;

		int highest = (int) (Math.max(spawnA.getY(), spawnB.getY()));
		return highest + 5;
	}

	public Location getSpawnA() {
		if (spawnA == null) return null;

		return spawnA.clone();
	}

	public Location getSpawnB() {
		if (spawnB == null) return null;

		return spawnB.clone();
	}

	public static String getArenaRating(Arena arena) {
		if (arena.getRating() <= 1.0D)
			return CC.translate("&c&l[" + arena.getRating() + "]");
		if (arena.getRating() > 1.0D && arena.getRating() < 2.0D)
			return CC.translate("&6&l[" + arena.getRating() + "]");
		if (arena.getRating() > 2.0D && arena.getRating() < 3.0D)
			return CC.translate("&e&l[" + arena.getRating() + "]");
		if (arena.getRating() > 3.0D && arena.getRating() < 5.0D)
			return CC.translate("&a&l[" + arena.getRating() + "]");
		return CC.translate("&2&l[" + arena.getRating() + "]");
	}

	public static void calculateRating(Arena arena) {
		//  int size = arena.getRatingList().size();
		double result = arena.getRatingList().stream().reduce(0, Integer::sum);
		arena.setRating(Math.round(10.0D * result) / 10.0D);
		arena.save();
	}

	public void setActive(boolean active) {
		if (getType() != ArenaType.SHARED) this.active = active;
	}

	public void save() {
		for (Arena arena : Arena.getArenas()) {
			if (arena instanceof StandaloneArena) {
				ChunkRestorationManager.getIChunkRestoration().copy(arena);
			}
		}
	}

	public void delete() {
		arenas.remove(this);
	}

	public static void init() {
		FileConfiguration configuration = HyPractice.get().getArenasConfig().getConfiguration();

		Location location1FFA = LocationUtil.deserialize(HyPractice.get().getMainConfig().getString("FFA.SAFEZONE.location1"));
		Location location2FFA = LocationUtil.deserialize(HyPractice.get().getMainConfig().getString("FFA.SAFEZONE.location2"));
		if (location1FFA != null && location1FFA.getWorld() != null && location2FFA != null && location2FFA.getWorld() != null) {
			HyPractice.get().getFfaManager().setFfaSafezone(new Cuboid(location1FFA, location2FFA));
		} else {
			Bukkit.getConsoleSender().sendMessage(CC.translate(HyPractice.get().getPrefix() + "&cFFA Safezone locations not configured or world not loaded, skipping."));
		}

		if (configuration.contains("arenas")) {
			for (String arenaName : configuration.getConfigurationSection("arenas").getKeys(false)) {
				String path = "arenas." + arenaName;

				ArenaType arenaType = ArenaType.valueOf(configuration.getString(path + ".type"));
				Location location1 = LocationUtil.deserialize(configuration.getString(path + ".cuboid.location1"));
				Location location2 = LocationUtil.deserialize(configuration.getString(path + ".cuboid.location2"));

				if (location1 == null || location1.getWorld() == null || location2 == null || location2.getWorld() == null) {
					Bukkit.getConsoleSender().sendMessage(CC.translate(HyPractice.get().getPrefix() + "&cArena " + arenaName + " has invalid locations, skipping."));
					continue;
				}

				Arena arena;

				if (arenaType == ArenaType.STANDALONE) arena = new StandaloneArena(arenaName, location1, location2);
				else if (arenaType == ArenaType.SHARED) arena = new SharedArena(arenaName, location1, location2);
				else continue;

				if (configuration.contains(path + ".icon")) {
					arena.setDisplayIcon(new ItemBuilder(Material.valueOf(configuration.getString(path + ".icon.material")))
							.durability(configuration.getInt(path + ".icon.durability"))
							.build());
				}

				if (configuration.contains(path + ".spawnA"))
					arena.setSpawnA(LocationUtil.deserialize(configuration.getString(path + ".spawnA")));

				if (configuration.contains(path + ".spawnB"))
					arena.setSpawnB(LocationUtil.deserialize(configuration.getString(path + ".spawnB")));

				if (configuration.contains(path + ".author")) {
					String author = configuration.getString(path + ".author");
					arena.setAuthor(author);
				}

				if (configuration.contains(path + ".voidY")) {
					arena.setVoidY(configuration.getInt(path + ".voidY"));
				}

				if (configuration.contains(path + ".minimumHigh")) {
					arena.setMinimumHigh(configuration.getInt(path + ".minimumHigh"));
				}

				if (configuration.contains(path + ".maximumHigh")) {
					arena.setMaximumHigh(configuration.getInt(path + ".maximumHigh"));
				}

				if (configuration.contains(path + ".kits")) {
					for (String kitName : configuration.getStringList(path + ".kits")) {
						arena.getKits().add(kitName);
					}
				}

				if (arena instanceof StandaloneArena) {
					if(configuration.contains(path + ".spawnred")) {
						StandaloneArena standaloneArena = (StandaloneArena) arena;
						location1 = LocationUtil.deserialize(configuration.getString(path + ".spawnred.location1"));
						location2 = LocationUtil.deserialize(configuration.getString(path + ".spawnred.location2"));
						standaloneArena.setSpawnRed(new Cuboid(location1, location2));
					}
					if(configuration.contains(path + ".spawnblue")) {
						StandaloneArena standaloneArena = (StandaloneArena) arena;
						location1 = LocationUtil.deserialize(configuration.getString(path + ".spawnblue.location1"));
						location2 = LocationUtil.deserialize(configuration.getString(path + ".spawnblue.location2"));
						standaloneArena.setSpawnBlue(new Cuboid(location1, location2));
					}

					if(configuration.contains(path + ".redcage")) {
						location1 = LocationUtil.deserialize(configuration.getString(path + ".redcage.location1"));
						location2 = LocationUtil.deserialize(configuration.getString(path + ".redcage.location2"));
						((StandaloneArena) arena).setRedCage(new Cuboid(location1, location2));
					}

					if(configuration.contains(path + ".bluecage")) {
						location1 = LocationUtil.deserialize(configuration.getString(path + ".bluecage.location1"));
						location2 = LocationUtil.deserialize(configuration.getString(path + ".bluecage.location2"));
						((StandaloneArena) arena).setBlueCage(new Cuboid(location1, location2));
					}

					if(configuration.contains(path + ".redbase")) {
						location1 = LocationUtil.deserialize(configuration.getString(path + ".redbase.location1"));
						location2 = LocationUtil.deserialize(configuration.getString(path + ".redbase.location2"));
						((StandaloneArena) arena).setRedBase(new Cuboid(location1, location2));
					}

					if(configuration.contains(path + ".bluebase")) {
						location1 = LocationUtil.deserialize(configuration.getString(path + ".bluebase.location1"));
						location2 = LocationUtil.deserialize(configuration.getString(path + ".bluebase.location2"));
						((StandaloneArena) arena).setBlueBase(new Cuboid(location1, location2));
					}

					if(configuration.contains(path + ".middle")) {
						location1 = LocationUtil.deserialize(configuration.getString(path + ".middle.location1"));
						location2 = LocationUtil.deserialize(configuration.getString(path + ".middle.location2"));
						((StandaloneArena) arena).setMiddle(new Cuboid(location1, location2));
					}
				}

				if (arena instanceof StandaloneArena && configuration.contains(path + ".duplicates")) {
					for (String duplicateId : configuration.getConfigurationSection(path + ".duplicates").getKeys(false)) {
						location1 = LocationUtil.deserialize(configuration.getString(path + ".duplicates." + duplicateId + ".cuboid.location1"));
						location2 = LocationUtil.deserialize(configuration.getString(path + ".duplicates." + duplicateId + ".cuboid.location2"));
						Location spawn1 = LocationUtil.deserialize(configuration.getString(path + ".duplicates." + duplicateId + ".spawnA"));
						Location spawn2 = LocationUtil.deserialize(configuration.getString(path + ".duplicates." + duplicateId + ".spawnB"));

						Arena duplicate = new Arena(arenaName, location1, location2);

						duplicate.setSpawnA(spawn1);
						duplicate.setSpawnB(spawn2);
						duplicate.setKits(arena.getKits());
						duplicate.setDisplayIcon(arena.getDisplayIcon());

						if (configuration.contains(path + ".duplicates." + duplicateId + ".voidY")) {
							duplicate.setVoidY(configuration.getInt(path + ".duplicates." + duplicateId + ".voidY"));
						} else {
							duplicate.setVoidY(arena.getVoidY());
						}

						if (configuration.contains(path + ".duplicates." + duplicateId + ".minimumHigh")) {
							duplicate.setMinimumHigh(configuration.getInt(path + ".duplicates." + duplicateId + ".minimumHigh"));
						} else {
							duplicate.setMinimumHigh(arena.getMinimumHigh());
						}

						if (configuration.contains(path + ".duplicates." + duplicateId + ".maximumHigh")) {
							duplicate.setMaximumHigh(configuration.getInt(path + ".duplicates." + duplicateId + ".maximumHigh"));
						} else {
							duplicate.setMaximumHigh(arena.getMaximumHigh());
						}

						((StandaloneArena) arena).getDuplicates().add(duplicate);

						Arena.getArenas().add(duplicate);
					}
				}

				if(arena instanceof StandaloneArena) {
					ChunkRestorationManager.getIChunkRestoration().copy(arena);
				}

				Arena.getArenas().add(arena);
			}
		}

		getArenas().forEach(arenas -> arenas.getChunks().forEach(Chunk::load));
	}

	public static Arena getByName(String name) {
		for (Arena arena : arenas) {
			if (arena.getType() != ArenaType.DUPLICATE && arena.getName() != null &&
			    arena.getName().equalsIgnoreCase(name)) {
				return arena;
			}
		}

		return null;
	}

	public StandaloneArena getStandalone() {
		if (this instanceof StandaloneArena) return (StandaloneArena) this;
		if (getType() == ArenaType.DUPLICATE) return (StandaloneArena) getByName(getName());
		return null;
	}

	public static Arena getRandomArena(Kit kit) {
		List<Arena> _arenas = new ArrayList<>();

		for (Arena arena : arenas) {
			if (!arena.isSetup()) continue;

			if (!arena.getKits().contains(kit.getName())) continue;

			if ((kit.getGameRules().isBuild() || kit.getGameRules().isHcftrap() || kit.getGameRules().isSpleef() || kit.getGameRules().isBridge()) && !arena.isActive() && (arena.getType() == ArenaType.STANDALONE || arena.getType() == ArenaType.DUPLICATE)) {
				_arenas.add(arena);
			} else if ((!kit.getGameRules().isBuild() || !kit.getGameRules().isHcftrap() || !kit.getGameRules().isSpleef() || !kit.getGameRules().isBridge()) && arena.getType() == ArenaType.SHARED) {
				_arenas.add(arena);
			}
		}

		if (_arenas.isEmpty()) return null;

		return _arenas.get(ThreadLocalRandom.current().nextInt(_arenas.size()));
	}

	public ItemStack getDisplayIcon() {
		return this.displayIcon.clone();
	}
}
