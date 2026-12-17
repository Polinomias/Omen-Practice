package com.hysteria.practice.game.event.game.menu;

import com.google.common.collect.Maps;
import com.hysteria.practice.HyPractice;
import com.hysteria.practice.game.tournament.menu.TournamentHostMenu;
import com.hysteria.practice.utilities.ItemBuilder;
import com.hysteria.practice.utilities.menu.Button;
import com.hysteria.practice.utilities.menu.Menu;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class GamesMenu extends Menu {

	public GamesMenu() {
		setPlaceholder(true);
	}

	@Override
	public String getTitle(Player player) {
		String title = HyPractice.get().getEventsConfig().getString("EVENTS.GAMES-TITLE");
		return title == null || title.isEmpty() || title.equalsIgnoreCase("&6&lJuegos")
				? "&6&lGames" : title;
	}

	@Override
	public int getSize() {
		return 3 * 9;
	}

	@Override
	public Map<Integer, Button> getButtons(Player player) {
		Map<Integer, Button> buttons = Maps.newHashMap();

		buttons.put(10, new GameButton(Material.FIREWORK, "&6&lHost Event",
				lore("&7Open the minigame menu", "&7to host an event.", "", "&eClick to open."),
				click -> new EventHostMenu().openMenu(click)));

		buttons.put(12, new GameButton(Material.DIAMOND_AXE, "&6&lHost Tournament",
				lore("&7Select a kit and the player limit.", "", "&eClick to configure."),
				click -> new TournamentHostMenu().openMenu(click)));

		buttons.put(14, new GameButton(Material.DIAMOND_SWORD, "&e&lFree for All",
				lore("&7Join the FFA mode.", "", "&eClick to join."),
				click -> click.chat("/ffa join")));

		buttons.put(16, new GameButton(Material.LEATHER_CHESTPLATE, "&7&lFight a Bot",
				lore("&7Practice your aim against a bot.", "", "&eClick to fight."),
				click -> click.chat("/botfight")));

		return buttons;
	}

	private List<String> lore(String... lines) {
		return Arrays.asList(lines);
	}

	private static class GameButton extends Button {

		private final Material material;
		private final String name;
		private final List<String> lore;
		private final Consumer<Player> action;

		private GameButton(Material material, String name, List<String> lore, Consumer<Player> action) {
			this.material = material;
			this.name = name;
			this.lore = lore;
			this.action = action;
		}

		@Override
		public ItemStack getButtonItem(Player player) {
			return new ItemBuilder(material).name(name).lore(lore).build();
		}

		@Override
		public void clicked(Player player, ClickType clickType) {
			action.accept(player);
		}
	}
}