package com.hysteria.practice.match.bot.menu;

import com.google.common.collect.Maps;
import com.hysteria.practice.match.bot.BotDifficulty;
import com.hysteria.practice.utilities.ItemBuilder;
import com.hysteria.practice.utilities.menu.Button;
import com.hysteria.practice.utilities.menu.Menu;
import lombok.AllArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public class BotDifficultyMenu extends Menu {

    public BotDifficultyMenu() {
        setPlaceholder(true);
    }

    @Override
    public String getTitle(Player player) {
        return "&6&lChoose a Bot";
    }

    @Override
    public int getSize() {
        return 27;
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = Maps.newHashMap();
        BotDifficulty[] difficulties = BotDifficulty.values();
        Material[] icons = {Material.WOOD_SWORD, Material.STONE_SWORD, Material.IRON_SWORD,
                Material.DIAMOND_SWORD, Material.DIAMOND_AXE};

        for (int i = 0; i < difficulties.length; i++) {
            buttons.put(10 + i, new DifficultyButton(difficulties[i], icons[i]));
        }
        return buttons;
    }

    @AllArgsConstructor
    private static class DifficultyButton extends Button {

        private final BotDifficulty difficulty;
        private final Material icon;

        @Override
        public ItemStack getButtonItem(Player player) {
            return new ItemBuilder(icon)
                    .name(difficulty.getColor() + "&l" + difficulty.getDisplayName())
                    .lore("&7CPS: &f" + difficulty.getCps(),
                            "&7Reach: &f" + difficulty.getAttackRange(),
                            "", "&eClick to continue.")
                    .build();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            new BotKitMenu(difficulty, 0).openMenu(player);
        }
    }
}
