package com.hysteria.practice.player.queue.menus;

import com.hysteria.practice.HyPractice;
import com.hysteria.practice.game.kit.Kit;
import com.hysteria.practice.game.kit.KitCategory;
import com.hysteria.practice.game.kit.menu.KitManagementMenu;
import com.hysteria.practice.match.Match;
import com.hysteria.practice.player.profile.Profile;
import com.hysteria.practice.player.profile.meta.ProfileKitData;
import com.hysteria.practice.player.queue.Queue;
import com.hysteria.practice.utilities.ItemBuilder;
import com.hysteria.practice.utilities.chat.CC;
import com.hysteria.practice.utilities.file.type.BasicConfigurationFile;
import com.hysteria.practice.utilities.menu.Button;
import com.hysteria.practice.utilities.menu.Menu;
import com.hysteria.practice.visual.leaderboard.Leaderboard;
import lombok.AllArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class QueueSelectKitMenu extends Menu {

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

    private final boolean ranked;
    private final KitCategory forcedCategory;
    private final int forcedPage;
    private final boolean kitEditor;
    private final OfflinePlayer statisticsTarget;

    public QueueSelectKitMenu(boolean ranked) {
        this(ranked, null, -1, false, null);
    }

    public QueueSelectKitMenu(boolean ranked, KitCategory forcedCategory, int forcedPage) {
        this(ranked, forcedCategory, forcedPage, false, null);
    }

    public QueueSelectKitMenu(boolean ranked, boolean kitEditor) {
        this(ranked, null, -1, kitEditor, null);
    }

    public QueueSelectKitMenu(OfflinePlayer statisticsTarget) {
        this(false, null, -1, false, statisticsTarget);
    }

    private QueueSelectKitMenu(boolean ranked, KitCategory forcedCategory, int forcedPage,
                               boolean kitEditor, OfflinePlayer statisticsTarget) {
        this.ranked = ranked;
        this.forcedCategory = forcedCategory;
        this.forcedPage = forcedPage;
        this.kitEditor = kitEditor;
        this.statisticsTarget = statisticsTarget;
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
        String saved = profile.getLastQueueCategory();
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
        String base;
        if (kitEditor) base = "&6&lKit Editor";
        else if (statisticsTarget != null) {
            base = HyPractice.get().getMenuConfig().getString("STATS_MENU.TITLE")
                    .replace("{player}", statisticsTarget.getName());
        } else if (ranked) base = HyPractice.get().getMainConfig().getString("QUEUE.RANKED.INVENTORY_TITLE");
        else base = HyPractice.get().getMainConfig().getString("QUEUE.UNRANKED.INVENTORY_TITLE");

        KitCategory cat = resolveActiveCategory(player);
        String title = base + CC.GRAY + " - " + CC.YELLOW + cat.getDisplayName();
        if (CC.translate(title).length() > 32) {
            title = CC.GOLD + cat.getDisplayName() + " " + CC.GRAY + "» " + (ranked ? "Ranked" : "Unranked");
        }
        return title;
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        HashMap<Integer, Button> buttons = new HashMap<>();

        KitCategory activeCategory = resolveActiveCategory(player);

        int indicatorSlot = INDICATOR_SLOTS[activeCategory.ordinal()];

        for (int i = 0; i < CATEGORIES.length; i++) {
            boolean isActive = (CATEGORIES[i] == activeCategory);
            buttons.put(CATEGORY_SLOTS[i], new CategoryTabButton(CATEGORIES[i], isActive, ranked, kitEditor, statisticsTarget));
        }

        for (int slot = PREV_SLOT; slot <= NEXT_SLOT; slot++) {
            if (slot == indicatorSlot) continue;
            buttons.put(slot, new GlassSeparatorButton());
        }
        buttons.put(indicatorSlot, new IndicatorButton(activeCategory));

        List<Kit> filteredKits = getFilteredKits(player, activeCategory);
        int totalPages = Math.max(1, (int) Math.ceil((double) filteredKits.size() / ITEMS_PER_PAGE));
        int currentPage = forcedPage >= 0 ? forcedPage : pageNumbers.getOrDefault(player.getUniqueId(), 0);
        if (currentPage >= totalPages) currentPage = 0;

        if (currentPage > 0) {
            buttons.put(PREV_SLOT, new PageButton(currentPage - 1, activeCategory, ranked, kitEditor, statisticsTarget));
        }
        if (currentPage < totalPages - 1) {
            buttons.put(NEXT_SLOT, new PageButton(currentPage + 1, activeCategory, ranked, kitEditor, statisticsTarget));
        }

        int start = currentPage * ITEMS_PER_PAGE;
        int end = Math.min(start + ITEMS_PER_PAGE, filteredKits.size());

        for (int i = start; i < end; i++) {
            Kit kit = filteredKits.get(i);
            int contentIndex = i - start;
            int row = contentIndex / KITS_PER_ROW;
            int col = contentIndex % KITS_PER_ROW;
            int slot = ((CONTENT_START_ROW + row) * 9) + (col + 1);
            buttons.put(slot, new SelectKitButton(kit, ranked, kitEditor, statisticsTarget));
        }

        return buttons;
    }

    @Override
    public int getSize() {
        return 54;
    }

    private List<Kit> getFilteredKits(Player player, KitCategory activeCategory) {
        return HyPractice.get().getKitRepository().getKits().stream()
                .filter(Kit::isEnabled)
                .filter(k -> k.getCategory() == activeCategory)
                .filter(k -> statisticsTarget == null || k.getGameRules().isRanked())
                .filter(k -> kitEditor || statisticsTarget != null || Queue.getQueues().stream()
                        .anyMatch(q -> q.getKit() == k && q.isRanked() == ranked))
                .collect(Collectors.toList());
    }

    @Override
    public void onClose(Player player) {
        activeCategories.remove(player.getUniqueId());
        pageNumbers.remove(player.getUniqueId());
    }

    @AllArgsConstructor
    private static class CategoryTabButton extends Button {
        private final KitCategory category;
        private final boolean active;
        private final boolean ranked;
        private final boolean kitEditor;
        private final OfflinePlayer statisticsTarget;

        @Override
        public ItemStack getButtonItem(Player player) {
            if (active) {
                return new ItemBuilder(category.getIcon().clone())
                        .name(CC.translate("&6&l" + category.getDisplayName()))
                        .lore(CC.translate("&eCurrently selected"))
                        .build();
            }
            return new ItemBuilder(category.getIcon().clone())
                    .name(CC.translate("&7" + category.getDisplayName()))
                    .lore(CC.translate("&eClick to select"))
                    .build();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (active) return;
            UUID uuid = player.getUniqueId();
            activeCategories.put(uuid, category.name());
            pageNumbers.put(uuid, 0);
            playSuccess(player);
            new QueueSelectKitMenu(ranked, category, 0, kitEditor, statisticsTarget).openMenu(player);
        }
    }

    @AllArgsConstructor
    private static class IndicatorButton extends Button {
        private final KitCategory activeCategory;

        @Override
        public ItemStack getButtonItem(Player player) {
            return new ItemBuilder(Material.STAINED_GLASS_PANE)
                    .durability(1)
                    .name(CC.translate("&6&l" + activeCategory.getDisplayName()))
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
        private final boolean ranked;
        private final boolean kitEditor;
        private final OfflinePlayer statisticsTarget;

        /**
         * Nombre del jugador en la posición indicada del top diario,
         * coloreado con el color de su rango de Nightmare.
         */
        private static String dailyName(List<Profile> top, int index) {
            if (top.size() <= index) return "";
            Profile profile = top.get(index);
            String name = profile.getName() != null ? profile.getName() : "Unknown";
            String color = HyPractice.get().getRankManager().getRank().getColor(profile.getUuid());
            return CC.translate((color != null ? color : "") + name);
        }

        private static String dailyValue(List<Profile> top, int index, Kit kit) {
            if (top.size() <= index) return "";
            ProfileKitData kitData = top.get(index).getKitData().get(kit);
            return kitData == null ? "" : String.valueOf(kitData.getDailyStreakEffective());
        }

        @Override
        public ItemStack getButtonItem(Player player) {
            List<String> lore = new ArrayList<>();
            if (kitEditor) {
                return new ItemBuilder(kit.getDisplayIcon())
                        .addItemFlag(ItemFlag.HIDE_ATTRIBUTES)
                        .addItemFlag(ItemFlag.HIDE_ENCHANTS)
                        .addItemFlag(ItemFlag.HIDE_POTION_EFFECTS)
                        .name(CC.translate("&e" + kit.getDisplayName()))
                        .lore("&eClick to edit this kit.")
                        .build();
            }
            if (statisticsTarget != null) {
                Profile targetProfile = Profile.get(statisticsTarget.getUniqueId());
                ProfileKitData kitData = targetProfile.getKitData().get(kit);
                int wins = kitData == null ? 0 : kitData.getWon();
                int losses = kitData == null ? 0 : kitData.getLost();
                int elo = kitData == null ? 0 : kitData.getElo();
                double ratio = losses == 0 ? wins : (double) wins / losses;
                return new ItemBuilder(kit.getDisplayIcon())
                        .name(CC.translate("&e" + kit.getDisplayName()))
                        .lore(CC.translate("&7Elo: &f" + elo),
                                CC.translate("&7Wins: &f" + wins),
                                CC.translate("&7Losses: &f" + losses),
                                CC.translate("&7W/L Ratio: &f" + String.format(java.util.Locale.US, "%.2f", ratio)))
                        .build();
            }
            Profile profile = Profile.get(player.getUniqueId());

            BasicConfigurationFile config = HyPractice.get().getMainConfig();
            String type = ranked ? "RANKED" : "UNRANKED";

            Queue unrankedQueue = Queue.getQueues().stream()
                    .filter(q -> q.getKit() == kit && !q.isRanked())
                    .findFirst().orElse(null);
            Queue rankedQueue = Queue.getQueues().stream()
                    .filter(q -> q.getKit() == kit && q.isRanked())
                    .findFirst().orElse(null);

            Queue queue = ranked ? rankedQueue : unrankedQueue;

            int inFights = queue != null ? Match.getInFightsCount(queue) : 0;
            int inQueue = queue != null ? queue.getPlayers().size() : 0;
            int unrankedFighting = unrankedQueue != null ? Match.getInFightsCount(unrankedQueue) : 0;
            int unrankedQueuing = unrankedQueue != null ? unrankedQueue.getPlayers().size() : 0;
            int rankedFighting = rankedQueue != null ? Match.getInFightsCount(rankedQueue) : 0;
            int rankedQueuing = rankedQueue != null ? rankedQueue.getPlayers().size() : 0;

            List<Profile> dailyTop = Leaderboard.getDailyTopByKit().getOrDefault(kit.getName(), Collections.emptyList());
            ProfileKitData kitData = profile.getKitData().get(kit);

            config.getStringList("QUEUE." + type + ".LORE").forEach(s ->
                    lore.add(s.replace("{bars}", CC.SB_BAR)
                            .replace("{in-fight}", String.valueOf(inFights))
                            .replace("{winstreak}", String.valueOf(profile.getKitData().get(kit).getKillstreak()))
                            .replace("{elo}", String.valueOf(profile.getKitData().get(kit).getElo()))
                            .replace("{in-queue}", String.valueOf(inQueue))
                            .replace("{unranked_fighting}", String.valueOf(unrankedFighting))
                            .replace("{unranked_queue}", String.valueOf(unrankedQueuing))
                            .replace("{ranked_fighting}", String.valueOf(rankedFighting))
                            .replace("{ranked_queue}", String.valueOf(rankedQueuing))
                            .replace("{currentdailystreak}", String.valueOf(kitData == null ? 0 : kitData.getDailyStreakEffective()))
                            .replace("{firstplayerdaily}", dailyName(dailyTop, 0))
                            .replace("{currentfirstplayerdaily}", dailyValue(dailyTop, 0, kit))
                            .replace("{secondplayerdaily}", dailyName(dailyTop, 1))
                            .replace("{currentsecondplayerdaily}", dailyValue(dailyTop, 1, kit))
                            .replace("{thirdplayerdaily}", dailyName(dailyTop, 2))
                            .replace("{currentthirdplayerdaily}", dailyValue(dailyTop, 2, kit))
                            .replace("{kit}", CC.translate(kit.getDisplayName()))));

            ChatColor color = ChatColor.valueOf(config.getString("QUEUE." + type + ".NAME_COLOR"));
            boolean amount = config.getBoolean("QUEUE.AMOUNT_PER_FIGHTS");

            return new ItemBuilder(kit.getDisplayIcon())
                    .addItemFlag(ItemFlag.HIDE_ATTRIBUTES)
                    .addItemFlag(ItemFlag.HIDE_ENCHANTS)
                    .addItemFlag(ItemFlag.HIDE_POTION_EFFECTS)
                    .name(CC.translate(color + kit.getDisplayName()))
                    .amount(amount ? inFights + 1 : 1)
                    .lore(lore)
                    .build();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = Profile.get(player.getUniqueId());

            if (kitEditor) {
                player.closeInventory();
                profile.getKitEditorData().setSelectedKit(kit);
                new KitManagementMenu(kit).openMenu(player);
                return;
            }
            if (statisticsTarget != null) return;

            if (clickType.isRightClick()) {
                UUID uuid = player.getUniqueId();
                String stored = activeCategories.get(uuid);
                KitCategory category = stored != null ? KitCategory.fromString(stored) : null;
                if (category == null) category = kit.getCategory();
                int page = pageNumbers.getOrDefault(uuid, 0);
                playSuccess(player);
                new QueueSelectKitMenu(!ranked, category, page, false, null).openMenu(player);
                return;
            }

            if (profile.isBusy()) {
                player.sendMessage(CC.RED + "You cannot queue right now.");
                return;
            }

            profile.setLastQueueCategory(kit.getCategory().name());
            player.closeInventory();
            Queue queue = Queue.getQueues().stream()
                    .filter(q -> q.getKit() == kit && q.isRanked() == ranked)
                    .findFirst().orElse(null);
            if (queue != null) {
                queue.addPlayer(player, queue.isRanked() ? profile.getKitData().get(queue.getKit()).getElo() : 0);
            }
        }
    }

    @AllArgsConstructor
    private static class PageButton extends Button {
        private final int page;
        private final KitCategory category;
        private final boolean ranked;
        private final boolean kitEditor;
        private final OfflinePlayer statisticsTarget;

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
            new QueueSelectKitMenu(ranked, category, page, kitEditor, statisticsTarget).openMenu(player);
        }
    }
}
