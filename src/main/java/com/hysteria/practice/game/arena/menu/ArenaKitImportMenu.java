package com.hysteria.practice.game.arena.menu;

import com.google.common.collect.Maps;
import com.hysteria.practice.HyPractice;
import com.hysteria.practice.game.arena.Arena;
import com.hysteria.practice.game.kit.Kit;
import com.hysteria.practice.utilities.ItemBuilder;
import com.hysteria.practice.utilities.chat.CC;
import com.hysteria.practice.utilities.menu.Button;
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

public class ArenaKitImportMenu extends PaginatedMenu {

	private final Kit sourceKit;

	public ArenaKitImportMenu(Kit sourceKit) {
		this.sourceKit = sourceKit;
	}

	@Override
	public String getPrePaginatedTitle(Player player) {
		return "&8Import maps to: &6" + displayName(sourceKit);
	}

	@Override
	public Map<Integer, Button> getAllPagesButtons(Player player) {
		Map<Integer, Button> buttons = Maps.newHashMap();
		List<Kit> kits = HyPractice.get().getKitRepository().getKits().stream()
				.filter(kit -> !kit.getName().equalsIgnoreCase(sourceKit.getName()))
				.sorted(Comparator.comparing(Kit::getName, String.CASE_INSENSITIVE_ORDER))
				.collect(Collectors.toList());

		for (int index = 0; index < kits.size(); index++) {
			buttons.put(index, new ImportMapsButton(sourceKit, kits.get(index)));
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
						.name("&eBack to maps")
						.build();
			}

			@Override
			public void clicked(Player player, ClickType clickType) {
				new ArenaKitMapsMenu(sourceKit).openMenu(player);
			}
		});
		return buttons;
	}

	private static String displayName(Kit kit) {
		return kit.getDisplayName() == null || kit.getDisplayName().isEmpty()
				? kit.getName() : kit.getDisplayName();
	}

	@AllArgsConstructor
	private static class ImportMapsButton extends Button {

		private final Kit sourceKit;
		private final Kit targetKit;

		@Override
		public ItemStack getButtonItem(Player player) {
			int mapCount = ArenaKitMapsMenu.getAssignedArenas(sourceKit, false).size();
			return new ItemBuilder(targetKit.getDisplayIcon())
					.name("&6" + displayName(targetKit))
					.lore("&7Maps to import: &f" + mapCount)
					.lore("&eClick to add these maps to this kit.")
					.build();
		}

		@Override
		public void clicked(Player player, ClickType clickType) {
			List<Arena> sourceMaps = ArenaKitMapsMenu.getAssignedArenas(sourceKit, false);
			if (sourceMaps.isEmpty()) {
				player.sendMessage(CC.translate("&c" + displayName(sourceKit) + " has no assigned maps to import."));
				new ArenaKitMapsMenu(sourceKit).openMenu(player);
				return;
			}

			int imported = 0;
			for (Arena arena : sourceMaps) {
				boolean alreadyAssigned = arena.getKits().stream()
						.anyMatch(name -> name.equalsIgnoreCase(targetKit.getName()));
				if (!alreadyAssigned) {
					arena.getKits().add(targetKit.getName());
					arena.save();
					imported++;
				}
			}

			if (imported == 0) {
				player.sendMessage(CC.translate("&eAll maps from &6" + displayName(sourceKit)
						+ " &eare already assigned to &6" + displayName(targetKit) + "&e."));
			} else {
				player.sendMessage(CC.translate("&aImported &f" + imported + " &amaps from &6"
						+ displayName(sourceKit) + " &ato &6" + displayName(targetKit) + "&a."));
			}
			new ArenaKitMapsMenu(sourceKit).openMenu(player);
		}
	}
}
