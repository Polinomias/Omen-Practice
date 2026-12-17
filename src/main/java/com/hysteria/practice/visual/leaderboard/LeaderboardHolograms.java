package com.hysteria.practice.visual.leaderboard;

import com.gmail.filoghost.holographicdisplays.api.HologramsAPI;
import com.hysteria.practice.HyPractice;
import com.hysteria.practice.visual.leaderboard.variables.*;

public class LeaderboardHolograms {

    public static void register() {
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{globaltop0_elo}", 30, new TopGlobalElo(0));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{globaltop0_name}", 30, new TopGlobalName(0));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{globaltop1_elo}", 30, new TopGlobalElo(1));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{globaltop1_name}", 30, new TopGlobalName(1));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{globaltop2_elo}", 30, new TopGlobalElo(2));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{globaltop2_name}", 30, new TopGlobalName(2));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{globaltop3_elo}", 30, new TopGlobalElo(3));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{globaltop3_name}", 30, new TopGlobalName(3));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{globaltop4_elo}", 30, new TopGlobalElo(4));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{globaltop4_name}", 30, new TopGlobalName(4));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{globaltop5_elo}", 30, new TopGlobalElo(5));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{globaltop5_name}", 30, new TopGlobalName(5));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{globaltop6_elo}", 30, new TopGlobalElo(6));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{globaltop6_name}", 30, new TopGlobalName(6));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{globaltop7_elo}", 30, new TopGlobalElo(7));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{globaltop7_name}", 30, new TopGlobalName(7));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{globaltop8_elo}", 30, new TopGlobalElo(8));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{globaltop8_name}", 30, new TopGlobalName(8));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{globaltop9_elo}", 30, new TopGlobalElo(9));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{globaltop9_name}", 30, new TopGlobalName(9));

        HologramsAPI.registerPlaceholder(HyPractice.get(), "{clantop0_points}", 30, new TopClanPoints(0));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{clantop0_name}", 30, new TopClanName(0));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{clantop0_category}", 30, new TopClanCategory(0));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{clantop1_points}", 30, new TopClanPoints(1));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{clantop1_name}", 30, new TopClanName(1));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{clantop1_category}", 30, new TopClanCategory(1));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{clantop2_points}", 30, new TopClanPoints(2));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{clantop2_name}", 30, new TopClanName(2));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{clantop2_category}", 30, new TopClanCategory(2));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{clantop3_points}", 30, new TopClanPoints(3));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{clantop3_name}", 30, new TopClanName(3));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{clantop3_category}", 30, new TopClanCategory(3));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{clantop4_points}", 30, new TopClanPoints(4));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{clantop4_name}", 30, new TopClanName(4));
        HologramsAPI.registerPlaceholder(HyPractice.get(), "{clantop4_category}", 30, new TopClanCategory(4));

        HyPractice.get().getKitRepository().getKits().stream().filter(kit -> kit.getGameRules().isRanked()).forEach(kit -> {
            for (int i = 0; i < 10; i++) {
                HologramsAPI.registerPlaceholder(HyPractice.get(), "{top" + i + kit.getName().toLowerCase() + "_elo}", 30, new TopKitElo(kit.getName(), i));
                HologramsAPI.registerPlaceholder(HyPractice.get(), "{top" + i + kit.getName().toLowerCase() + "_name}", 30, new TopKitName(kit.getName(), i));
            }
        });
    }
}
