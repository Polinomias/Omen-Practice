package com.hysteria.practice.player.nametags;

import com.hysteria.practice.player.profile.Profile;
import com.hysteria.practice.utilities.chat.CC;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

@Getter
@AllArgsConstructor
public abstract class NametagProvider {

    private final String name;
    private final int weight;

    public abstract NametagInfo fetchNametag(Player toRefresh, Player refreshFor);

    public static NametagInfo createNametag(String prefix, String suffix) {
        return (GxNameTag.getOrCreate(limit(CC.translate(prefix)), limit(CC.translate(suffix))));
    }

    private static String limit(String text) {
        if (text.length() <= 16) {
            return text;
        }
        String limited = text.substring(0, 16);
        if (limited.charAt(15) == ChatColor.COLOR_CHAR || limited.charAt(15) == '&') {
            limited = limited.substring(0, 15);
        }
        return limited;
    }

    public static class DefaultNametagProvider extends NametagProvider {

        public DefaultNametagProvider() {
            super("Default Provider", 0);
        }

        @Override
        public NametagInfo fetchNametag(Player toRefresh, Player refreshFor) {
            for (PotionEffect potionEffect : toRefresh.getActivePotionEffects()) {
                if (potionEffect.getType().getName().equalsIgnoreCase("INVISIBILITY")) {
                    return null;
                }
            }
            return (createNametag(Profile.get(toRefresh.getUniqueId()).getColor(), ""));
        }
    }
}