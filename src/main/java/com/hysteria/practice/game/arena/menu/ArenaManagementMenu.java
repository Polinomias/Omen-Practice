package com.hysteria.practice.game.arena.menu;

import com.google.common.collect.Maps;
import com.hysteria.practice.HyPractice;
import com.hysteria.practice.game.kit.Kit;
import com.hysteria.practice.utilities.ItemBuilder;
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

public class ArenaManagementMenu extends PaginatedMenu {

	@Override
	public String getPrePaginatedTitle(Player player) {
		return "&8Arena Management";
	}

	@Override
	public Map<Integer, Button> getAllPagesButtons(Player player) {
		Map<Integer, Button> buttons = Maps.newHashMap();
		List<Kit> kits = HyPractice.get().getKitRepository().getKits().stream()
				.sorted(Comparator.comparing(Kit::getName, String.CASE_INSENSITIVE_ORDER))
				.collect(Collectors.toList());

		for (int index = 0; index < kits.size(); index++) {
			buttons.put(index, new SelectKitButton(kits.get(index)));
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
		buttons.put(49, new Button() {
			@Override
			public ItemStack getButtonItem(Player player) {
				return new ItemBuilder(Material.BARRIER)
						.name("&cClose")
						.build();
			}

			@Override
			public void clicked(Player player, ClickType clickType) {
				player.closeInventory();
			}
		});
		return buttons;
	}

	@AllArgsConstructor
	private static class SelectKitButton extends Button {

		private final Kit kit;

		@Override
		public ItemStack getButtonItem(Player player) {
			String displayName = kit.getDisplayName() == null || kit.getDisplayName().isEmpty()
					? kit.getName() : kit.getDisplayName();
			return new ItemBuilder(kit.getDisplayIcon())
					.name("&6" + displayName)
					.lore("&7Click to manage maps for this kit.")
					.build();
		}

		@Override
		public void clicked(Player player, ClickType clickType) {
			new ArenaKitMapsMenu(kit).openMenu(player);
		}
	}
}
