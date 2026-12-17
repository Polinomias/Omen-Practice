package com.hysteria.practice.match.duel.menu;

import com.google.common.collect.Maps;
import com.hysteria.practice.HyPractice;
import com.hysteria.practice.game.arena.Arena;
import com.hysteria.practice.game.kit.Kit;
import com.hysteria.practice.game.kit.KitCategory;
import com.hysteria.practice.player.profile.Profile;
import com.hysteria.practice.utilities.ItemBuilder;
import com.hysteria.practice.utilities.chat.CC;
import com.hysteria.practice.utilities.menu.Button;
import com.hysteria.practice.utilities.menu.Menu;
import lombok.AllArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class DuelSelectKitMenu extends Menu {

    private static final int[] CATEGORY_SLOTS = {1, 3, 5, 7};
    private static final int[] INDICATOR_SLOTS = {10, 12, 14, 16};
    private static final int PREV_SLOT = 9;
    private static final int NEXT_SLOT = 17;
    private static final int CONTENT_START_ROW = 2;
    private static final int KITS_PER_ROW = 7;
    private static final int CONTENT_ROWS = 4;
    private static final int ITEMS_PER_PAGE = KITS_PER_ROW * CONTENT_ROWS;
    private static final KitCategory[] CATEGORIES = {KitCategory.COMPETITIVE, KitCategory.UHC, KitCategory.BEDWARS, KitCategory.ARCADE};

    private static final ConcurrentHashMap<UUID, String> activeCategories = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, Integer> pageNumbers = new ConcurrentHashMap<>();

    private final KitCategory forcedCategory;
    private final Integer forcedPage;

    public DuelSelectKitMenu() {
        this(null, null);
    }

    public DuelSelectKitMenu(KitCategory forcedCategory, Integer forcedPage) {
        this.forcedCategory = forcedCategory;
        this.forcedPage = forcedPage;
    }

    private KitCategory resolveActiveCategory(Player player) {
        if (forcedCategory != null) return forcedCategory;
        UUID uuid = player.getUniqueId();
        String stored = activeCategories.get(uuid);
        if (stored != null) {
            KitCategory cached = KitCategory.fromString(stored);
            if (cached != null) return cached;
        }
        Profile profile = Profile.get(uuid);
        String saved = profile.getLastDuelCategory();
        KitCategory cat = CATEGORIES[0];
        if (saved != null && !saved.equals("NONE")) {
            KitCategory parsed = KitCategory.fromString(saved);
            if (parsed != null) cat = parsed;
        }
        activeCategories.put(uuid, cat.name());
        return cat;
    }

    @Override
    public String getTitle(Player player) {
        String base = HyPractice.get().getLangConfig().getString("DUEL.SELECT.KIT_MENU.TITLE");
        KitCategory cat = resolveActiveCategory(player);
        String title = base + CC.GRAY + " - " + CC.GREEN + cat.getDisplayName();
        if (CC.translate(title).length() > 32) {
            title = CC.GREEN + cat.getDisplayName() + " " + CC.GRAY + "» Duel";
        }
        return title;
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = Maps.newHashMap();

        KitCategory activeCategory = resolveActiveCategory(player);

        int indicatorSlot = INDICATOR_SLOTS[activeCategory.ordinal()];

        for (int i = 0; i < CATEGORIES.length; i++) {
            boolean isActive = (CATEGORIES[i] == activeCategory);
            buttons.put(CATEGORY_SLOTS[i], new CategoryTabButton(CATEGORIES[i], isActive));
        }

        for (int slot = PREV_SLOT; slot <= NEXT_SLOT; slot++) {
            if (slot == indicatorSlot) continue;
            buttons.put(slot, new GlassSeparatorButton());
        }
        buttons.put(indicatorSlot, new IndicatorButton(activeCategory));

        List<Kit> kits = getFilteredKits(player, activeCategory);
        int totalPages = Math.max(1, (int) Math.ceil((double) kits.size() / ITEMS_PER_PAGE));
        int currentPage = forcedPage != null ? forcedPage : pageNumbers.getOrDefault(player.getUniqueId(), 0);
        if (currentPage >= totalPages) currentPage = 0;

        if (currentPage > 0) {
            buttons.put(PREV_SLOT, new PageButton(currentPage - 1, activeCategory));
        }
        if (currentPage < totalPages - 1) {
            buttons.put(NEXT_SLOT, new PageButton(currentPage + 1, activeCategory));
        }

        int start = currentPage * ITEMS_PER_PAGE;
        int end = Math.min(start + ITEMS_PER_PAGE, kits.size());

        for (int i = start; i < end; i++) {
            Kit kit = kits.get(i);
            int contentIndex = i - start;
            int row = contentIndex / KITS_PER_ROW;
            int col = contentIndex % KITS_PER_ROW;
            int slot = ((CONTENT_START_ROW + row) * 9) + (col + 1);
            buttons.put(slot, new SelectKitButton(kit));
        }

        Profile profile = Profile.get(player.getUniqueId());
        if (profile.getParty() != null) {
            Kit hcfKit = HyPractice.get().getKitRepository().getKitByName("HCF");
            if (hcfKit != null && hcfKit.isEnabled() && hcfKit.getCategory() == activeCategory) {
                buttons.put(28, new SelectKitButton(hcfKit));
            }
        }

        return buttons;
    }

    @Override
    public int getSize() {
        return 54;
    }

    @Override
    public void onClose(Player player) {
        activeCategories.remove(player.getUniqueId());
        pageNumbers.remove(player.getUniqueId());

        if (!isClosedByMenu()) {
            Profile profile = Profile.get(player.getUniqueId());
            profile.setDuelProcedure(null);
        }
    }

    private List<Kit> getFilteredKits(Player player, KitCategory activeCategory) {
        return HyPractice.get().getKitRepository().getKits().stream()
                .filter(Kit::isEnabled)
                .filter(k -> k.getCategory() == activeCategory)
                .collect(Collectors.toList());
    }

    @AllArgsConstructor
    private static class CategoryTabButton extends Button {
        private final KitCategory category;
        private final boolean active;

        @Override
        public ItemStack getButtonItem(Player player) {
            if (active) {
                return new ItemBuilder(category.getIcon().clone())
                        .name(CC.translate("&a&l" + category.getDisplayName()))
                        .lore(CC.translate("&7Currently selected"))
                        .build();
            }
            return new ItemBuilder(category.getIcon().clone())
                    .name(CC.translate("&7" + category.getDisplayName()))
                    .lore(CC.translate("&7Click to select"))
                    .build();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (active) return;
            UUID uuid = player.getUniqueId();
            activeCategories.put(uuid, category.name());
            pageNumbers.put(uuid, 0);
            playSuccess(player);
            new DuelSelectKitMenu(category, 0).openMenu(player);
        }
    }

    @AllArgsConstructor
    private static class IndicatorButton extends Button {
        private final KitCategory activeCategory;

        @Override
        public ItemStack getButtonItem(Player player) {
            return new ItemBuilder(Material.STAINED_GLASS_PANE)
                    .durability(5)
                    .name(CC.translate("&a&l" + activeCategory.getDisplayName()))
                    .build();
        }
    }

    @AllArgsConstructor
    private static class GlassSeparatorButton extends Button {
        @Override
        public ItemStack getButtonItem(Player player) {
            return new ItemBuilder(Material.STAINED_GLASS_PANE)
                    .durability(15)
                    .name(CC.translate(" "))
                    .build();
        }
    }

    @AllArgsConstructor
    private static class SelectKitButton extends Button {
        private final Kit kit;

        @Override
        public ItemStack getButtonItem(Player player) {
            return new ItemBuilder(kit.getDisplayIcon())
                    .name(HyPractice.get().getLangConfig().getString("DUEL.SELECT.KIT_MENU.NAME").replace("{name}", kit.getDisplayName()))
                    .build();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = Profile.get(player.getUniqueId());

            if (profile.getDuelProcedure() == null) {
                player.sendMessage(CC.RED + "Could not find duel procedure.");
                return;
            }

            profile.setLastDuelCategory(kit.getCategory().name());

            if (!player.hasPermission("hypractice.duel.map")) {
                profile.getDuelProcedure().setKit(kit);
                profile.getDuelProcedure().setArena(Arena.getRandomArena(profile.getDuelProcedure().getKit()));
                profile.getDuelProcedure().send();
                Menu.currentlyOpenedMenus.get(player.getName()).setClosedByMenu(true);
                player.closeInventory();
            } else {
                profile.getDuelProcedure().setKit(kit);
                Menu.currentlyOpenedMenus.get(player.getName()).setClosedByMenu(true);
                player.closeInventory();
                new DuelSelectArenaMenu().openMenu(player);
            }
        }
    }

    @AllArgsConstructor
    private static class PageButton extends Button {
        private final int page;
        private final KitCategory category;

        @Override
        public ItemStack getButtonItem(Player player) {
            int current = pageNumbers.getOrDefault(player.getUniqueId(), 0);
            boolean isLeft = page < current;
            return new ItemBuilder(Material.ARROW)
                    .name(CC.translate(isLeft ? "&e<" : "&e>"))
                    .lore(CC.translate("&7Go to page &f" + (page + 1)))
                    .build();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            pageNumbers.put(player.getUniqueId(), page);
            playSuccess(player);
            new DuelSelectKitMenu(category, page).openMenu(player);
        }
    }
}
