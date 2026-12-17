package com.hysteria.practice.game.knockback.impl;

import com.hysteria.practice.game.knockback.KnockbackProfiler;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class LushSpigot implements KnockbackProfiler {

    @Override
    public void setKnockback(Player player, String profileName) {
        try {
            Class<?> apiClass = Class.forName("dev.azurite.spigot.api.SpigotAPI");
            Object spigot = apiClass.getMethod("getInstance").invoke(null);
            if (spigot == null) {
                throw new IllegalStateException("LushSpigot API is not initialized");
            }

            Object manager = spigot.getClass().getMethod("getKnockbackManager").invoke(spigot);
            Object profile = manager.getClass().getMethod("getByName", String.class).invoke(manager, profileName);

            if (profile == null) {
                Object activeProfile = manager.getClass().getMethod("getActiveProfile").invoke(manager);
                String fallbackName = (String) activeProfile.getClass().getMethod("getName").invoke(activeProfile);
                Bukkit.getLogger().warning("[Omen] LushSpigot knockback profile '" + profileName
                        + "' was not found; using active profile '" + fallbackName + "'.");
                profile = activeProfile;
            }

            Object handle = player.getClass().getMethod("getHandle").invoke(player);
            Method setter = handle.getClass().getMethod("setKnockbackProfile", profile.getClass());
            setter.invoke(handle, profile);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("Failed to set LushSpigot knockback profile '"
                    + profileName + "' for " + player.getName(), e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not access the LushSpigot knockback API for "
                    + player.getName(), e);
        }
    }
}
