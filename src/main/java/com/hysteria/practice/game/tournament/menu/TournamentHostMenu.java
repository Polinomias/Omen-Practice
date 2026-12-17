package com.hysteria.practice.game.tournament.menu;

import com.google.common.collect.Maps;
import com.hysteria.practice.HyPractice;
import com.hysteria.practice.game.kit.Kit;
import com.hysteria.practice.utilities.ItemBuilder;
import com.hysteria.practice.utilities.chat.CC;
import com.hysteria.practice.utilities.menu.Button;
import com.hysteria.practice.utilities.menu.Menu;
import lombok.AllArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TournamentHostMenu extends Menu {

    private static final int[] LIMIT_SLOTS = {10, 12, 14, 16};
    private static final int[] LIMITS = {8, 16, 32, 64};

    private final int selectedLimit;
    private final int page;

    public TournamentHostMenu() {
        this(8, 0);
    }

    private TournamentHostMenu(int selectedLimit, int page) {
        this.selectedLimit = selectedLimit;
        this.page = page;
        setPlaceholder(true);
    }

    @Override
    public String getTitle(Player player) {
        return "&6&lHost Tournament";
    }

    @Override
    public int getSize() {
        return 6 * 9;
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = Maps.newHashMap();
        for (int i = 0; i < LIMITS.length; i++) {
            buttons.put(LIMIT_SLOTS[i], new LimitButton(LIMITS[i], selectedLimit, page));
        }

        List<Kit> kits = new ArrayList<>();
        for (Kit kit : HyPractice.get().getKitRepository().getKits()) {
            if (kit.isEnabled()) kits.add(kit);
        }

        int start = page * 27;
        int end = Math.min(start + 27, kits.size());
        for (int index = start; index < end; index++) {
            buttons.put(18 + index - start, new KitButton(kits.get(index), selectedLimit));
        }
        if (page > 0) buttons.put(45, new PageButton(page - 1, page, selectedLimit));
        if (end < kits.size()) buttons.put(53, new PageButton(page + 1, page, selectedLimit));

        buttons.put(49, Button.placeholder(Material.BOOK, (byte) 0,
                CC.translate("&eSelected limit: &f" + selectedLimit)));
        return buttons;
    }

    @AllArgsConstructor
    private static class LimitButton extends Button {
        private final int limit;
        private final int selectedLimit;
        private final int page;

        @Override
        public ItemStack getButtonItem(Player player) {
            boolean selected = limit == selectedLimit;
            return new ItemBuilder(Material.INK_SACK)
                    .durability(selected ? 14 : 8)
                    .name((selected ? "&6&l" : "&e") + limit + " players")
                    .lore(selected ? "&eCurrently selected." : "&eClick to select.")
                    .build();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            new TournamentHostMenu(limit, page).openMenu(player);
        }
    }

    @AllArgsConstructor
    private static class KitButton extends Button {
        private final Kit kit;
        private final int selectedLimit;

        @Override
        public ItemStack getButtonItem(Player player) {
            return new ItemBuilder(kit.getDisplayIcon())
                    .name("&e" + kit.getDisplayName())
                    .lore("&7Click to host a solo tournament.")
                    .build();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (!player.hasPermission("tournament.admin")) {
                player.sendMessage(CC.translate("&cYou do not have permission to host a tournament."));
                return;
            }
            player.closeInventory();
            player.performCommand("tournament start solo " + kit.getName() + " " + selectedLimit);
        }
    }

    @AllArgsConstructor
    private static class PageButton extends Button {
        private final int page;
        private final int currentPage;
        private final int selectedLimit;

        @Override
        public ItemStack getButtonItem(Player player) {
            boolean next = page > currentPage;
            return new ItemBuilder(Material.ARROW)
                    .name(next ? "&eNext page" : "&ePrevious page")
                    .build();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            new TournamentHostMenu(selectedLimit, page).openMenu(player);
        }
    }
}
