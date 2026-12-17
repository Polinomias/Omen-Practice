package com.hysteria.practice.game.kit;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

@Getter
@AllArgsConstructor
public enum KitCategory {

    COMPETITIVE("Competitive", new ItemStack(Material.DIAMOND_SWORD), 10, 5),
    UHC("UHC", new ItemStack(Material.GOLDEN_APPLE), 11, 1),
    BEDWARS("Bedwars", new ItemStack(Material.BED), 12, 11),
    ARCADE("Arcade", createArcadeHead(), 13, 5),
    NONE("None", null, -1, 7);

    private static final String ARCADE_SKULL = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjFlMmJkNjllNzczZWYyMjlmY2FhNDY3OWRjZGY0YWYzMjlkOWZhNzRlZTQ3ZDZkNjBhNTBmNTI1ZmVjY2Y3YSJ9fX0=";

    private final String displayName;
    private final ItemStack icon;
    private final int categorySlot;
    private final int glassColor;

    private static ItemStack createArcadeHead() {
        ItemStack head = new ItemStack(Material.SKULL_ITEM, 1, (byte) 3);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        meta.setOwner("MHF_Alex");
        head.setItemMeta(meta);
        return head;
    }

    public ItemStack getCategoryIcon(boolean active) {
        if (this == NONE) return null;
        if (active) {
            return new ItemStack(Material.STAINED_GLASS_PANE, 1, (byte) 13);
        }
        return icon.clone();
    }

    public static KitCategory fromString(String name) {
        try {
            return valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
