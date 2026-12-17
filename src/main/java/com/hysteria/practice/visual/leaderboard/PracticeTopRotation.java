package com.hysteria.practice.visual.leaderboard;

import com.hysteria.practice.HyPractice;
import com.hysteria.practice.game.kit.Kit;
import com.hysteria.practice.player.profile.Profile;
import com.hysteria.practice.visual.leaderboard.entry.LeaderboardKitsEntry;
import me.activated.core.commons.hologram.Hologram;
import me.activated.core.commons.npc.Npc;
import me.activated.core.plugin.Nightmare;
import org.bukkit.Location;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class PracticeTopRotation {

    private static final long KIT_ROTATION_MILLIS = 30000L;
    private static final long STATS_ROTATION_MILLIS = 10000L;
    private static final String[] LAST_NPC_NAMES = new String[3];
    private static List<Kit> rankedKits = Collections.emptyList();
    private static int currentKitIndex;
    private static long lastKitChange;
    private static boolean showOverallStats;
    private static long lastStatsChange;

    private PracticeTopRotation() {
    }

    public static void start() {
        new BukkitRunnable() {
            @Override
            public void run() {
                update();
            }
        }.runTaskTimer(HyPractice.get(), 20L, 20L);
    }

    public static String getCurrentKitName() {
        Kit kit = getCurrentKit();
        return kit == null ? "No ranked kits" : kit.getDisplayName();
    }

    public static Kit getCurrentKit() {
        List<Kit> kits = getRankedKits();
        if (kits.isEmpty()) return null;
        if (currentKitIndex >= kits.size()) currentKitIndex = 0;
        return kits.get(currentKitIndex);
    }

    public static String getStatsPlaceholderPrefix() {
        return "hypractice_" + (showOverallStats ? "overall_" : "");
    }

    public static String getStatsModeLabel() {
        return showOverallStats ? "&7Overall" : "&eRanked";
    }

    private static List<Kit> getRankedKits() {
        if (rankedKits.isEmpty()) {
            rankedKits = new ArrayList<>();
            for (Kit kit : HyPractice.get().getKitRepository().getKits()) {
                if (kit.isEnabled() && kit.getGameRules().isRanked()) rankedKits.add(kit);
            }
        }
        return rankedKits;
    }

    private static void update() {
        updateStatsHologram();

        List<Kit> kits = getRankedKits();
        if (kits.isEmpty()) return;

        long now = System.currentTimeMillis();
        if (lastKitChange == 0L) lastKitChange = now;
        else if (now - lastKitChange >= KIT_ROTATION_MILLIS) {
            currentKitIndex = (currentKitIndex + 1) % kits.size();
            lastKitChange = now;
        }

        Kit kit = getCurrentKit();
        if (kit == null) return;
        List<LeaderboardKitsEntry> leaders = Leaderboard.getKitLeaderboards().get(kit.getName());
        updateLeaderboardHologram(kit);

        if (!HyPractice.get().isRunningNightmare() || Nightmare.INSTANCE == null
                || Nightmare.INSTANCE.getNpcManagement() == null
                || Nightmare.INSTANCE.getHologramManagement() == null) return;

        for (int position = 1; position <= 3; position++) {
            final int npcPosition = position;
            final int index = position - 1;
            Npc npc = Nightmare.INSTANCE.getNpcManagement().getNpcs().values().stream()
                    .filter(candidate -> ("practice-top-" + npcPosition).equalsIgnoreCase(candidate.getType()))
                    .findFirst().orElse(null);
            if (npc == null) continue;

            LeaderboardKitsEntry entry = leaders != null && leaders.size() > index ? leaders.get(index) : null;
            Profile profile = entry == null ? null : entry.getProfile();
            String playerName = profile == null ? "No player" : profile.getName();
            String rankColor = profile == null ? "&7"
                    : HyPractice.get().getRankManager().getRank().getColor(profile.getUuid());
            if (rankColor == null || rankColor.isEmpty()) rankColor = "&7";

            if (profile != null && !playerName.equalsIgnoreCase(LAST_NPC_NAMES[index])) {
                npc.setName(playerName);
                Nightmare.INSTANCE.getNpcManagement().setSkin(npc.getId(), playerName);
                LAST_NPC_NAMES[index] = playerName;
            }

            updateNpcHologram(position, npc, rankColor + playerName);
        }
    }

    private static void updateLeaderboardHologram(Kit kit) {
        if (!HyPractice.get().isRunningNightmare() || Nightmare.INSTANCE == null
                || Nightmare.INSTANCE.getHologramManagement() == null) return;
        Hologram hologram = Nightmare.INSTANCE.getHologramManagement().getByName("practice_top");
        if (hologram != null) {
            hologram.setLines(Arrays.asList("&6&lElo Leaderboard", "&e" + kit.getDisplayName()));
        }
    }

    /**
     * Alternates the statistics hologram between ranked and overall stats every
     * 10 seconds, using the same lines for both modes.
     */
    private static void updateStatsHologram() {
        long now = System.currentTimeMillis();
        if (lastStatsChange == 0L) lastStatsChange = now;
        else if (now - lastStatsChange >= STATS_ROTATION_MILLIS) {
            showOverallStats = !showOverallStats;
            lastStatsChange = now;
        }

        if (!HyPractice.get().isRunningNightmare() || Nightmare.INSTANCE == null
                || Nightmare.INSTANCE.getHologramManagement() == null) return;
        Hologram hologram = Nightmare.INSTANCE.getHologramManagement().getByName("practice_stats");
        if (hologram == null) return;

        String prefix = getStatsPlaceholderPrefix();
        List<String> lines = Arrays.asList(
                "&6&lYour Statistics",
                getStatsModeLabel(),
                "&7",
                "&7Wins: &f%" + prefix + "wins%",
                "&7Losses: &f%" + prefix + "losses%",
                "&7W/L Ratio: &f%" + prefix + "wlratio%",
                "&7",
                "&7Current Winstreak: &f%" + prefix + "currentws%",
                "&7Highest Winstreak: &f%" + prefix + "highestws%",
                "&f",
                "&eClick to view statistic"
        );
        if (!lines.equals(hologram.getLines())) hologram.setLines(lines);
    }

    private static void updateNpcHologram(int position, Npc npc, String playerLine) {
        String hologramName = "practice_top_npc_" + position;
        Hologram hologram = Nightmare.INSTANCE.getHologramManagement().getByName(hologramName);
        Location location = npc.getLocation();
        if (location == null) return;
        location.add(0.0D, 0.6D, 0.0D);

        List<String> lines = Arrays.asList(
                position == 1 ? "&6&lTop #1" : position == 2 ? "&e&lTop #2" : "&7&lTop #3",
                playerLine
        );
        if (hologram == null) {
            Nightmare.INSTANCE.getHologramManagement().createHologram(
                    hologramName, String.join("\\n", lines), location);
            return;
        }
        if (!lines.equals(hologram.getLines())) hologram.setLines(lines);
        if (!location.equals(hologram.getLocation())) hologram.setLocation(location);
    }
}
