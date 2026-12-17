package com.hysteria.practice.match.bot.menu;

import com.google.common.collect.Maps;
import com.hysteria.practice.HyPractice;
import com.hysteria.practice.game.arena.Arena;
import com.hysteria.practice.game.kit.Kit;
import com.hysteria.practice.match.bot.BotDifficulty;
import com.hysteria.practice.match.bot.BotFightMatch;
import com.hysteria.practice.match.Match;
import com.hysteria.practice.player.profile.Profile;
import com.hysteria.practice.utilities.ItemBuilder;
import com.hysteria.practice.utilities.menu.Button;
import com.hysteria.practice.utilities.menu.Menu;
import lombok.AllArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BotKitMenu extends Menu {

    private static final int KITS_PER_PAGE = 28;

    private final BotDifficulty difficulty;
    private final int page;

    public BotKitMenu(BotDifficulty difficulty, int page) {
        this.difficulty = difficulty;
        this.page = Math.max(0, page);
        setPlaceholder(true);
    }

    @Override
    public String getTitle(Player player) {
        return "&6&lBot Kits &7- " + difficulty.getColor() + difficulty.getDisplayName();
    }

    @Override
    public int getSize() {
        return 54;
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = Maps.newHashMap();
        List<Kit> kits = getAvailableKits();
        int pages = Math.max(1, (int) Math.ceil((double) kits.size() / KITS_PER_PAGE));
        int currentPage = Math.min(page, pages - 1);
        int start = currentPage * KITS_PER_PAGE;
        int end = Math.min(start + KITS_PER_PAGE, kits.size());

        for (int i = start; i < end; i++) {
            int index = i - start;
            int slot = ((index / 7) + 1) * 9 + (index % 7) + 1;
            buttons.put(slot, new KitButton(kits.get(i), difficulty));
        }
        if (currentPage > 0) buttons.put(45, new PageButton(difficulty, currentPage - 1, "&ePrevious page"));
        buttons.put(49, new BackButton());
        if (currentPage < pages - 1) buttons.put(53, new PageButton(difficulty, currentPage + 1, "&eNext page"));
        if (kits.isEmpty()) buttons.put(22, new EmptyButton());
        return buttons;
    }

    private List<Kit> getAvailableKits() {
        return HyPractice.get().getKitRepository().getKits().stream()
                .filter(Kit::isEnabled)
                .filter(kit -> kit.getGameRules().isBot())
                .filter(BotKitMenu::supportsBotCombat)
                .filter(kit -> Arena.getRandomArena(kit) != null)
                .collect(Collectors.toList());
    }

    private static boolean supportsBotCombat(Kit kit) {
        return !kit.getGameRules().isBuild()
                && !kit.getGameRules().isSpleef()
                && !kit.getGameRules().isParkour()
                && !kit.getGameRules().isBridge()
                && !kit.getGameRules().isBedFight()
                && !kit.getGameRules().isLives()
                && !kit.getGameRules().isBattlerush()
                && !kit.getGameRules().isHcf()
                && !kit.getGameRules().isHcftrap()
                && !kit.getGameRules().isSumo()
                && !kit.getGameRules().isNodamage();
    }

    @AllArgsConstructor
    private static class KitButton extends Button {
        private final Kit kit;
        private final BotDifficulty difficulty;

        @Override
        public ItemStack getButtonItem(Player player) {
            return new ItemBuilder(kit.getDisplayIcon())
                    .name("&e" + kit.getDisplayName())
                    .lore("&7Fight the &f" + difficulty.getDisplayName() + " &7bot.",
                            "", "&eClick to start.")
                    .build();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = Profile.get(player.getUniqueId());
            if (profile.isBusy()) {
                player.sendMessage(com.hysteria.practice.utilities.chat.CC.translate(
                        "&cYou cannot start a bot fight right now."));
                return;
            }

            Arena arena = Arena.getRandomArena(kit);
            if (arena == null) {
                player.sendMessage(com.hysteria.practice.utilities.chat.CC.translate(
                        "&cThere are no available arenas for this kit."));
                new BotKitMenu(difficulty, 0).openMenu(player);
                return;
            }

            player.closeInventory();
            new BotFightMatch(player, kit, arena, difficulty).start();
        }
    }

    @AllArgsConstructor
    private static class PageButton extends Button {
        private final BotDifficulty difficulty;
        private final int page;
        private final String label;

        @Override
        public ItemStack getButtonItem(Player player) {
            return new ItemBuilder(Material.ARROW).name(label).build();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            new BotKitMenu(difficulty, page).openMenu(player);
        }
    }

    private static class BackButton extends Button {
        @Override
        public ItemStack getButtonItem(Player player) {
            return new ItemBuilder(Material.BARRIER).name("&cBack").build();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            new BotDifficultyMenu().openMenu(player);
        }
    }

    private static class EmptyButton extends Button {
        @Override
        public ItemStack getButtonItem(Player player) {
            return new ItemBuilder(Material.BARRIER)
                    .name("&cNo kits available")
                    .lore("&7Enable a kit with &f/kit <kit> setrule bot true",
                            "&7and associate it with an arena.",
                            "&7Objective/team modes are not bot-compatible.")
                    .build();
        }
    }
}
