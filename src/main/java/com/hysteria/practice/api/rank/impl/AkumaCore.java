package com.hysteria.practice.api.rank.impl;

import com.hysteria.practice.api.rank.Rank;

import java.util.UUID;

public class AkumaCore implements Rank {

    @Override
    public String getName(UUID uuid) {
        return "Unknown";
    }

    @Override
    public String getPrefix(UUID uuid) {
        return "";
    }

    @Override
    public String getSuffix(UUID uuid) {
        return "";
    }

    @Override
    public String getColor(UUID uuid) {
        return "Unknown";
    }

    @Override
    public int getWeight(UUID uuid) {
        return 0;
    }

}
