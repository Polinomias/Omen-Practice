package com.hysteria.practice.api.rank.impl;

import com.hysteria.practice.api.rank.Rank;

import java.util.UUID;

public class Nightmare implements Rank {

    @Override
    public String getName(UUID uuid) {
        return this.invokeString(this.getRank(uuid), "getName", "Default");
    }

    @Override
    public String getPrefix(UUID uuid) {
        return this.invokeString(this.getRank(uuid), "getPrefix", "");
    }

    @Override
    public String getSuffix(UUID uuid) {
        return this.invokeString(this.getRank(uuid), "getSuffix", "");
    }

    @Override
    public String getColor(UUID uuid) {
        Object color = this.invoke(this.getRank(uuid), "getColor");
        return color == null ? "&r" : color.toString();
    }

    @Override
    public int getWeight(UUID uuid) {
        Object weight = this.invoke(this.getRank(uuid), "getWeight");
        return weight instanceof Integer ? (Integer) weight : 0;
    }

    private Object getRank(UUID uuid) {
        me.activated.core.plugin.Nightmare nightmare = me.activated.core.plugin.Nightmare.INSTANCE;
        if (nightmare == null) return null;
        try {
            Object playerData = nightmare.getPlayerManagement().getPlayerData(uuid);
            if (playerData == null) return null;
            return playerData.getClass().getMethod("getHighestRank").invoke(playerData);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private Object invoke(Object object, String method) {
        if (object == null) return null;
        try {
            return object.getClass().getMethod(method).invoke(object);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private String invokeString(Object object, String method, String fallback) {
        Object value = this.invoke(object, method);
        return value == null ? fallback : value.toString();
    }
}
