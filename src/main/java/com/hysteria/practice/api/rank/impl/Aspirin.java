package com.hysteria.practice.api.rank.impl;

import com.hysteria.practice.api.rank.Rank;
import meth.crystal.aspirin.api.player.PlayerData;
import meth.crystal.aspirin.api.rank.RankData;
import meth.crystal.aspirin.plugin.AspirinAPI;

import java.util.UUID;

public class Aspirin implements Rank {

    @Override
    public String getName(UUID uuid) {
        PlayerData data = AspirinAPI.INSTANCE.getPlayerData(uuid);
        return data == null ? "No Data" : data.getHighestRank().getName();
    }

    @Override
    public String getPrefix(UUID uuid) {
        PlayerData data = AspirinAPI.INSTANCE.getPlayerData(uuid);
        return data == null ? "No Data" : data.getHighestRank().getPrefix();
    }

    @Override
    public String getSuffix(UUID uuid) {
        PlayerData data = AspirinAPI.INSTANCE.getPlayerData(uuid);
        return data == null ? "No Data" : data.getHighestRank().getSuffix();
    }

    @Override
    public String getColor(UUID uuid) {
        PlayerData data = AspirinAPI.INSTANCE.getPlayerData(uuid);
        return data == null ? "No Data" : data.getHighestRank().getColor() + data.getHighestRank().getName();
    }

    @Override
    public int getWeight(UUID uuid) {
        PlayerData data = AspirinAPI.INSTANCE.getPlayerData(uuid);
        return data == null ? 0 : data.getHighestRank().getWeight();
    }

}
