package com.hysteria.practice.game.event.game.menu;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.hysteria.practice.HyPractice;
import com.hysteria.practice.Locale;
import com.hysteria.practice.game.event.Event;
import com.hysteria.practice.player.cosmetics.impl.killeffects.KillEffectType;
import com.hysteria.practice.player.cosmetics.impl.killeffects.menu.KillEffectsMenu;
import com.hysteria.practice.player.profile.Profile;
import com.hysteria.practice.utilities.ItemBuilder;
import com.hysteria.practice.utilities.MessageFormat;
import com.hysteria.practice.utilities.chat.CC;
import com.hysteria.practice.utilities.menu.Button;
import com.hysteria.practice.utilities.menu.Menu;
import lombok.AllArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;

public class EventHostMenu extends Menu {

	public EventHostMenu() {
		// Keep separator slots empty instead of filling the menu with glass.
		setPlaceholder(false);
	}

	@Override
	public String getTitle(Player player) {
		return HyPractice.get().getEventsConfig().getString("EVENTS.TITLE");
	}

	@Override
	public int getSize() {
		return 4*9;
	}

	@Override
	public Map<Integer, Button> getButtons(Player player) {
		Map<Integer, Button> buttons = Maps.newHashMap();

		// Slot 1 of the first row closes the menu.
		buttons.put(0, new CloseButton());

		// Events use columns 2-8 of rows 2-4; the first and last columns
		// remain empty as separators.
		int[] slots = getEventSlots();
		int index = 0;

		for (Event event : Event.events) {
			if (index >= slots.length) break;
			buttons.put(slots[index++], new SelectEventButton(event));
		}

		return buttons;
	}

	/**
	 * Event slots: columns 2-8 of rows 2-4, leaving separators on each side.
	 */
	private static int[] getEventSlots() {
		List<Integer> slots = Lists.newArrayList();

		for (int row = 1; row < 4; row++) {
			for (int column = 1; column < 8; column++) {
				slots.add(row * 9 + column);
			}
		}

		int[] array = new int[slots.size()];
		for (int i = 0; i < slots.size(); i++) array[i] = slots.get(i);
		return array;
	}

	private static class CloseButton extends Button {

		@Override
		public ItemStack getButtonItem(Player player) {
			return new ItemBuilder(Material.BED)
					.name("&6&lClose Menu")
					.lore("&eClick to close the menu.")
					.build();
		}

		@Override
		public void clicked(Player player, ClickType clickType) {
			player.closeInventory();
		}
	}

	@AllArgsConstructor
	private static class SelectEventButton extends Button {

		private final Event event;

		@Override
		public ItemStack getButtonItem(Player player) {
			List<String> lore = Lists.newArrayList();

			for (String s : HyPractice.get().getEventsConfig().getStringList("EVENTS." + event.getName().toUpperCase() + ".DESCRIPTION")) {
				if (s.contains("{context}")) {
					if (event.canHost(player)) {
						for (String m : HyPractice.get().getEventsConfig().getStringList("EVENTS.HOST_DESCRIPTION.WITH_PERMISSION")) {
							lore.add(m.replace("{slots}", String.valueOf(Profile.getHostSlots(player.getUniqueId()))));
						}
					} else {
						lore.addAll(HyPractice.get().getEventsConfig().getStringList("EVENTS.HOST_DESCRIPTION.NO_PERMISSION"));
					}
					continue;
				}
				lore.add(s.replace("{bars}", CC.MENU_BAR));
			}

			return new ItemBuilder(event.getIcon().clone())
					.name(event.getDisplayName())
					.durability(event.getDurability())
					.lore(lore)
					.build();
		}

		@Override
		public void clicked(Player player, ClickType clickType) {
			if (event.canHost(player)) {
				player.chat("/host " + event.getName());
			} else {
				new MessageFormat(Locale.EVENT_CANT_HOST.format(Profile.get(player.getUniqueId()).getLocale()))
						.send(player);
			}
		}
	}
}
