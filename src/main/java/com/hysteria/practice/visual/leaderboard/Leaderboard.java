package com.hysteria.practice.visual.leaderboard;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.hysteria.practice.HyPractice;
import com.hysteria.practice.utilities.TaskUtil;
import com.hysteria.practice.utilities.elo.EloUtil;
import com.hysteria.practice.visual.leaderboard.entry.LeaderboardKitsEntry;
import com.hysteria.practice.player.clan.Clan;
import com.hysteria.practice.player.profile.Profile;
import lombok.Getter;
import org.bukkit.Bukkit;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Leaderboard {

    @Getter public static Map<String, List<LeaderboardKitsEntry>> kitLeaderboards = Maps.newHashMap();
    @Getter public static List<Profile> leaderboards = Lists.newArrayList();
    @Getter public static Map<String, List<Profile>> dailyTopByKit = Maps.newHashMap();
    @Getter public static Map<String, Integer> clanLeaderboards = Maps.newHashMap();

    public static void init() {
        if (Bukkit.getPluginManager().getPlugin("HolographicDisplays") != null) {
            try {
                Class.forName("com.hysteria.practice.visual.leaderboard.LeaderboardHolograms")
                        .getDeclaredMethod("register")
                        .invoke(null);
            } catch (Exception e) {
                System.out.println("[Omen] Error registering HolographicDisplays placeholders: " + e.getMessage());
            }
        } else {
            System.out.println("[Omen] HolographicDisplays not found; holograms disabled.");
        }

        TaskUtil.runTimerAsync(() -> {

            leaderboards.clear();
            leaderboards.addAll(Profile.getProfiles().values());

            kitLeaderboards.clear();
            HyPractice.get().getKitRepository().getKits().stream().filter(kit -> kit.getGameRules().isRanked()).forEach(kit -> {
                List<LeaderboardKitsEntry> entry = Lists.newArrayList();
                Profile.getProfiles().values().stream()
                        .sorted(Comparator.comparingInt((Profile o) -> o.getKitData().get(kit).getElo()).reversed())
                        .limit(10)
                        .forEach(profile -> entry.add(new LeaderboardKitsEntry(profile, profile.getKitData().get(kit).getElo())));
                kitLeaderboards.put(kit.getName(), entry);
            });

            clanLeaderboards.clear();
            for (String s : Clan.getClans().keySet()) {
                Clan clan = Clan.getClans().get(s);
                clanLeaderboards.put(clan.getName(), clan.getPoints());
            }

            Comparator<Map.Entry<String, Integer>> comparator = Map.Entry.comparingByValue();
            clanLeaderboards = clanLeaderboards.entrySet().stream()
                    .sorted(comparator.reversed())
                    .limit(10)
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                            (e1, e2) -> e1, LinkedHashMap::new));

            leaderboards = Profile.getProfiles().values().stream()
                    .sorted(Comparator.comparingInt(EloUtil::getGlobalElo).reversed())
                    .limit(10)
                    .collect(Collectors.toList());

            dailyTopByKit.clear();
            HyPractice.get().getKitRepository().getKits().forEach(kit -> {
                List<Profile> top = Profile.getProfiles().values().stream()
                        .filter(profile -> profile.getKitData().get(kit) != null)
                        .filter(profile -> profile.getKitData().get(kit).getDailyStreakEffective() > 0)
                        .sorted(Comparator.comparingInt((Profile profile) -> profile.getKitData().get(kit).getDailyStreakEffective()).reversed())
                        .limit(3)
                        .collect(Collectors.toList());
                if (!top.isEmpty()) dailyTopByKit.put(kit.getName(), top);
            });

        }, 100L, 600L);
    }

}
