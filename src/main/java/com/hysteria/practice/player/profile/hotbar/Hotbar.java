package com.hysteria.practice.player.profile.hotbar;

import com.hysteria.practice.HyPractice;
import com.hysteria.practice.game.event.game.EventGame;
import com.hysteria.practice.game.event.game.EventGameState;
import com.hysteria.practice.player.profile.hotbar.entry.HotbarEntry;
import com.hysteria.practice.player.profile.hotbar.impl.HotbarItem;
import com.hysteria.practice.utilities.ItemBuilder;
import com.hysteria.practice.player.profile.Profile;
import com.hysteria.practice.utilities.PlayerUtil;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class Hotbar {

	@Getter
	private static final Map<HotbarItem, HotbarEntry> items = new HashMap<>();

	public Hotbar() {
		this.init();
	}

	private void init() {
		FileConfiguration config = HyPractice.get().getHotbarConfig().getConfiguration();

		for (HotbarItem hotbarItem : HotbarItem.values()) {
			try {
				String path = "HOTBAR_ITEMS." + hotbarItem.name() + ".";
				int slot = config.getInt(path + "SLOT");

				ItemBuilder builder = new ItemBuilder(Material.valueOf(config.getString(path + "MATERIAL")));
				builder.durability(config.getInt(path + "DURABILITY"));
				builder.name(config.getString(path + "NAME"));
				builder.lore(config.getStringList(path + "LORE"));
				HotbarEntry hotbarEntry;
				if (slot > 0) hotbarEntry = new HotbarEntry(builder.build(), slot - 1);
				else hotbarEntry = new HotbarEntry(builder.build(), -1);

				items.put(hotbarItem, hotbarEntry);
			} catch (Exception e) {
				System.out.print("Failed to parse item " + hotbarItem.name());
			}
		}

		Map<HotbarItem, String> dynamicContent = new HashMap<>();
		dynamicContent.put(HotbarItem.MAP_SELECTION, "%MAP%");
		dynamicContent.put(HotbarItem.KIT_SELECTION, "%KIT%");

		for (Map.Entry<HotbarItem, String> entry : dynamicContent.entrySet()) {
			HotbarEntry dynamicEntry = Hotbar.getItems().get(entry.getKey());
			if (dynamicEntry == null || dynamicEntry.getItemStack() == null ||
					dynamicEntry.getItemStack().getItemMeta() == null) continue;

			String voteName = dynamicEntry.getItemStack().getItemMeta().getDisplayName();
			if (voteName == null || !voteName.contains(entry.getValue())) continue;
			String[] nameSplit = voteName.split(entry.getValue());

			entry.getKey().setPattern(
					Pattern.compile("(" + nameSplit[0] + ")(.*)(" + (nameSplit.length > 1 ? nameSplit[1] : "") + ")"));
		}
	}

	public static void giveHotbarItems(Player player) {
		Profile profile = Profile.get(player.getUniqueId());

		ItemStack[] itemStacks = new ItemStack[9];
		Arrays.fill(itemStacks, null);

		boolean activeRematch = profile.getRematchData() != null;
		boolean activeEvent = EventGame.getActiveGame() != null &&
				EventGame.getActiveGame().getGameState() == EventGameState.WAITING_FOR_PLAYERS;

		switch (profile.getState()) {
			case LOBBY: {
				if (profile.getParty() == null) {
					if(HyPractice.get().getMenuConfig().getBoolean("QUEUES.ENABLED")) {
						setItem(itemStacks, HotbarItem.QUEUES_JOIN);
					} else {
						setItem(itemStacks, HotbarItem.QUEUE_JOIN_UNRANKED);
						setItem(itemStacks, HotbarItem.QUEUE_JOIN_RANKED);
					}

					setItem(itemStacks, HotbarItem.KIT_EDITOR);
					setItem(itemStacks, HotbarItem.SETTINGS);
					setItem(itemStacks, HotbarItem.COSMETIC);
					setItem(itemStacks, HotbarItem.GAME);

					if (activeRematch && activeEvent) {
						if (profile.getRematchData().isReceive()) setItem(itemStacks, HotbarItem.REMATCH_ACCEPT);
						else setItem(itemStacks, HotbarItem.REMATCH_REQUEST);

						setItem(itemStacks, HotbarItem.EVENT_JOIN);
						setItem(itemStacks, HotbarItem.PARTY_CREATE);
					} else if (activeRematch) {
						if (profile.getRematchData().isReceive()) setItem(itemStacks, HotbarItem.REMATCH_ACCEPT);
						else setItem(itemStacks, HotbarItem.REMATCH_REQUEST);

						setItem(itemStacks, HotbarItem.PARTY_CREATE);
					} else if (activeEvent) {
						setItem(itemStacks, HotbarItem.EVENT_JOIN);
						setItem(itemStacks, HotbarItem.PARTY_CREATE);
					} else
						setItem(itemStacks, HotbarItem.PARTY_CREATE);

					setItem(itemStacks, HotbarItem.LEADERBOARD_MENU);
					if(HyPractice.get().getHotbarConfig().getBoolean("EVENT_SELECT.ENABLED")) {
						setItem(itemStacks, HotbarItem.EVENT_SELECT);
					}
				} else {
					if (profile.getParty().getLeader().getUniqueId().equals(profile.getUuid())) {
						setItem(itemStacks, HotbarItem.PARTY_EVENTS);
						if (profile.getParty().getListOfPlayers().size() > 3)
							setItem(itemStacks, HotbarItem.CLASS_SELECT);
						setItem(itemStacks, HotbarItem.PARTY_INFORMATION);
						setItem(itemStacks, HotbarItem.PARTY_MANAGE);
						setItem(itemStacks, HotbarItem.OTHER_PARTIES);
						setItem(itemStacks, HotbarItem.PARTY_DISBAND);
					} else {
						setItem(itemStacks, HotbarItem.PARTY_INFORMATION);
						setItem(itemStacks, HotbarItem.OTHER_PARTIES);
						setItem(itemStacks, HotbarItem.PARTY_LEAVE);
					}
				}
			}
			break;
			case QUEUEING: {
				setItem(itemStacks, HotbarItem.QUEUE_LEAVE);
			}
			break;
			case TOURNAMENT: {
				setItem(itemStacks, HotbarItem.VIEWTOURNAMENT);
				setItem(itemStacks, HotbarItem.LEAVETOURNAMENT);
			}
			break;
			case SPECTATING:
			case FIGHTING: {
				setItem(itemStacks, HotbarItem.SPECTATE_STOP);
			}
			break;
			case EVENT: {
				setItem(itemStacks, HotbarItem.EVENT_LEAVE);
			}
			break;
			case STAFF_MODE: {
				setItem(itemStacks, HotbarItem.RANDOM_TELEPORT);
				setItem(itemStacks, HotbarItem.RESET);
				setItem(itemStacks, HotbarItem.ONLINE_STAFF);
				setItem(itemStacks, HotbarItem.VIEW_INVENTORYSTAFF);
				setItem(itemStacks, HotbarItem.COMPASS);
				setItem(itemStacks, HotbarItem.FREEZE);
			}
			break;
		}

		PlayerUtil.reset(player);

		for (int i = 0; i < 9; i++) {
			player.getInventory().setItem(i, itemStacks[i]);
		}

		player.updateInventory();
	}

	private static void setItem(ItemStack[] itemStacks, HotbarItem hotbarItem) {
		HotbarEntry entry = items.get(hotbarItem);
		if (entry == null || entry.getSlot() < 0) return;
		itemStacks[entry.getSlot()] = entry.getItemStack();
	}

	public static HotbarItem fromItemStack(ItemStack itemStack) {
		for (Map.Entry<HotbarItem, HotbarEntry> entry : Hotbar.getItems().entrySet()) {
			if (entry.getValue() != null && entry.getValue().getItemStack().equals(itemStack)) {
				return entry.getKey();
			}
		}

		return null;
	}

	public static ItemStack getItem(HotbarItem hotbarItem) {
		HotbarEntry entry = items.get(hotbarItem);
		return entry == null ? null : entry.getItemStack();
	}

	public static int getSlot(HotbarItem hotbarItem) {
		HotbarEntry entry = items.get(hotbarItem);
		return entry == null ? -1 : entry.getSlot();
	}

}
