package com.hysteria.practice.game.arena.menu;

import com.google.common.collect.Maps;
import com.hysteria.practice.HyPractice;
import com.hysteria.practice.game.arena.Arena;
import com.hysteria.practice.game.arena.ArenaType;
import com.hysteria.practice.game.kit.Kit;
import com.hysteria.practice.utilities.ItemBuilder;
import com.hysteria.practice.utilities.menu.Button;
import com.hysteria.practice.utilities.menu.Menu;
import com.hysteria.practice.utilities.menu.pagination.PaginatedMenu;
import lombok.AllArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ArenaKitMapsMenu extends PaginatedMenu {

	private final Kit kit;

	public ArenaKitMapsMenu(Kit kit) {
		this.kit = kit;
	}

	@Override
	public String getPrePaginatedTitle(Player player) {
		return "&8Maps: &6" + displayName(kit);
	}

	@Override
	public Map<Integer, Button> getAllPagesButtons(Player player) {
		Map<Integer, Button> buttons = Maps.newHashMap();
		List<Arena> arenas = getAssignedArenas(kit, true);

		for (int index = 0; index < arenas.size(); index++) {
			buttons.put(index, new SelectArenaButton(arenas.get(index)));
		}
		return buttons;
	}

	@Override
	public int getMaxItemsPerPage(Player player) {
		return 36;
	}

	@Override
	public Map<Integer, Button> getGlobalButtons(Player player) {
		Map<Integer, Button> buttons = Maps.newHashMap();
		buttons.put(45, new Button() {
			@Override
			public ItemStack getButtonItem(Player player) {
				return new ItemBuilder(Material.ARROW)
						.name("&eBack to kits")
						.build();
			}

			@Override
			public void clicked(Player player, ClickType clickType) {
				new ArenaManagementMenu().openMenu(player);
			}
		});
		buttons.put(49, new Button() {
			@Override
			public ItemStack getButtonItem(Player player) {
				return new ItemBuilder(Material.MAP)
						.name("&6&lUse These Maps For Another Kit")
						.lore("&7Import all maps assigned to this kit.")
						.lore("&7The original kit keeps its maps.")
						.build();
			}

			@Override
			public void clicked(Player player, ClickType clickType) {
				new ArenaKitImportMenu(kit).openMenu(player);
			}
		});
		return buttons;
	}

	public static List<Arena> getAssignedArenas(Kit kit, boolean requireSetup) {
		return Arena.getArenas().stream()
				.filter(arena -> arena.getType() != ArenaType.DUPLICATE)
				.filter(arena -> !requireSetup || arena.isSetup())
				.filter(arena -> arena.getKits().stream().anyMatch(name -> name.equalsIgnoreCase(kit.getName())))
				.sorted(Comparator.comparing(Arena::getName, String.CASE_INSENSITIVE_ORDER))
				.collect(Collectors.toList());
	}

	private static String displayName(Kit kit) {
		return kit.getDisplayName() == null || kit.getDisplayName().isEmpty()
				? kit.getName() : kit.getDisplayName();
	}

	@AllArgsConstructor
	private static class SelectArenaButton extends Button {

		private final Arena arena;

		@Override
		public ItemStack getButtonItem(Player player) {
			return new ItemBuilder(arena.getDisplayIcon())
					.name("&6" + arena.getName())
					.lore("")
					.lore("&6Arena Information:")
					.lore(" &6↣ &fIs Setup: &6" + arena.isSetup())
					.lore(" &6↣ &fActive: &6" + arena.isActive())
					.lore(" &6↣ &fType: &6" + arena.getType().toString())
					.lore("")
					.lore("&6&lLEFT-CLICK &6to teleport to arena.")
					.lore("&6&lRIGHT-CLICK &6to see arena status.")
					.lore("&6&lMIDDLE-CLICK &6to delete arena.")
					.build();
		}

		@Override
		public void clicked(Player player, ClickType clickType) {
			Menu currentMenu = Menu.currentlyOpenedMenus.get(player.getName());
			if (currentMenu != null) {
				currentMenu.setClosedByMenu(true);
			}
			player.closeInventory();

			switch (clickType) {
				case MIDDLE:
					player.performCommand("arena delete " + arena.getName());
					break;
				case LEFT:
					player.performCommand("arena teleport " + arena.getName());
					break;
				case RIGHT:
					player.performCommand("arena status " + arena.getName());
					break;
				default:
					break;
			}
		}
	}
}
