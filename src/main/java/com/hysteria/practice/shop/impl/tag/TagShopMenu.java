package com.hysteria.practice.shop.impl.tag;

import com.hysteria.practice.utilities.menu.Button;
import com.hysteria.practice.utilities.menu.Menu;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class TagShopMenu extends Menu
{

    @Override
    public String getTitle(final Player player) {
        return "Tag Shop";
    }

    @Override
    public Map<Integer, Button> getButtons(final Player player) {
        final Map<Integer, Button> buttons = new HashMap<>();
        return buttons;
    }

    @Override
    public int getSize() {
        return 27;
    }
}
