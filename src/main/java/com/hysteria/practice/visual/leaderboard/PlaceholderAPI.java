package com.hysteria.practice.visual.leaderboard;

import com.hysteria.practice.HyPractice;
import com.hysteria.practice.utilities.elo.EloUtil;
import com.hysteria.practice.player.profile.Profile;
import com.hysteria.practice.utilities.chat.CC;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class PlaceholderAPI extends PlaceholderExpansion {

    @Override
    public @NotNull String getIdentifier() {
        return "HyPractice";
    }

    @Override
    public @NotNull String getAuthor() {
        return HyPractice.get().getDescription().getAuthors().toString().replace("[", "").replace("]", "");
    }

    @Override
    public @NotNull String getVersion() {
        return HyPractice.get().getDescription().getVersion();
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {

        if (params.equalsIgnoreCase("kitranked")) {
            return PracticeTopRotation.getCurrentKitName();
        }
        if (params.equalsIgnoreCase("wins") || params.equalsIgnoreCase("losses")
                || params.equalsIgnoreCase("wlratio") || params.equalsIgnoreCase("currentws")
                || params.equalsIgnoreCase("highestws") || params.equalsIgnoreCase("overall_wins")
                || params.equalsIgnoreCase("overall_losses") || params.equalsIgnoreCase("overall_wlratio")
                || params.equalsIgnoreCase("overall_currentws") || params.equalsIgnoreCase("overall_highestws")) {
            Profile profile = Profile.get(player.getUniqueId());
            if (params.equalsIgnoreCase("currentws")) {
                com.hysteria.practice.game.kit.Kit kit = PracticeTopRotation.getCurrentKit();
                return kit == null || profile.getKitData().get(kit) == null
                        ? "0" : String.valueOf(profile.getKitData().get(kit).getKillstreak());
            }
            if (params.equalsIgnoreCase("highestws")) {
                com.hysteria.practice.game.kit.Kit kit = PracticeTopRotation.getCurrentKit();
                return kit == null || profile.getKitData().get(kit) == null
                        ? "0" : String.valueOf(profile.getKitData().get(kit).getHighestWinstreak());
            }
            if (params.equalsIgnoreCase("overall_highestws")) {
                return String.valueOf(profile.getHighestWinstreak());
            }
            if (params.equalsIgnoreCase("overall_wins")) {
                return String.valueOf(profile.getTotalWins());
            }
            if (params.equalsIgnoreCase("overall_losses")) {
                return String.valueOf(profile.getTotalLosses());
            }
            if (params.equalsIgnoreCase("overall_currentws")) {
                return String.valueOf(profile.getCurrentWinstreak());
            }
            if (params.equalsIgnoreCase("overall_wlratio")) {
                return ratio(profile.getTotalWins(), profile.getTotalLosses());
            }

            com.hysteria.practice.game.kit.Kit kit = PracticeTopRotation.getCurrentKit();
            com.hysteria.practice.player.profile.meta.ProfileKitData kitData =
                    kit == null ? null : profile.getKitData().get(kit);
            int wins = kitData == null ? 0 : kitData.getWon();
            int losses = kitData == null ? 0 : kitData.getLost();
            if (params.equalsIgnoreCase("wins")) return String.valueOf(wins);
            if (params.equalsIgnoreCase("losses")) return String.valueOf(losses);
            return ratio(wins, losses);
        }

        if (params.contains("player_elo")) return String.valueOf(EloUtil.getGlobalElo(Profile.get(player.getUniqueId())));

        if (params.contains("globaltop_1_name")) {
            try {
                if (Leaderboard.getLeaderboards().isEmpty()) return " ";
                List<Profile> test = Leaderboard.getLeaderboards();
                if (test.get(0) == null) return " ";
                Profile profile = test.get(0);
                return CC.translate(profile.getColor()) + profile.getName();
            } catch (IndexOutOfBoundsException e) {
                return " ";
            }
        }

        if (params.contains("globaltop_2_name")) {
            try {
                if (Leaderboard.getLeaderboards().isEmpty()) return " ";
                List<Profile> test = Leaderboard.getLeaderboards();
                if (test.get(1) == null) return " ";
                Profile profile = test.get(1);
                return CC.translate(profile.getColor()) + profile.getName();
            } catch (IndexOutOfBoundsException e) {
                return " ";
            }
        }

        if (params.contains("globaltop_3_name")) {
            try {
                if (Leaderboard.getLeaderboards().isEmpty()) return " ";
                List<Profile> test = Leaderboard.getLeaderboards();
                if (test.get(2) == null) return " ";
                Profile profile = test.get(2);
                return CC.translate(profile.getColor()) + profile.getName();
            } catch (IndexOutOfBoundsException e) {
                return " ";
            }
        }

        if (params.contains("globaltop_4_name")) {
            try {
                if (Leaderboard.getLeaderboards().isEmpty()) return " ";
                List<Profile> test = Leaderboard.getLeaderboards();
                if (test.get(3) == null) return " ";
                Profile profile = test.get(3);
                return CC.translate(profile.getColor()) + profile.getName();
            } catch (IndexOutOfBoundsException e) {
                return " ";
            }
        }

        if (params.contains("globaltop_5_name")) {
            try {
                if (Leaderboard.getLeaderboards().isEmpty()) return " ";
                List<Profile> test = Leaderboard.getLeaderboards();
                if (test.get(4) == null) return " ";
                Profile profile = test.get(4);
                return CC.translate(profile.getColor()) + profile.getName();
            } catch (IndexOutOfBoundsException e) {
                return " ";
            }
        }

        if (params.contains("globaltop_6_name")) {
            try {
                if (Leaderboard.getLeaderboards().isEmpty()) return " ";
                List<Profile> test = Leaderboard.getLeaderboards();
                if (test.get(5) == null) return " ";
                Profile profile = test.get(5);
                return CC.translate(profile.getColor()) + profile.getName();
            } catch (IndexOutOfBoundsException e) {
                return " ";
            }
        }

        if (params.contains("globaltop_7_name")) {
            try {
                if (Leaderboard.getLeaderboards().isEmpty()) return " ";
                List<Profile> test = Leaderboard.getLeaderboards();
                if (test.get(6) == null) return " ";
                Profile profile = test.get(6);
                return CC.translate(profile.getColor()) + profile.getName();
            } catch (IndexOutOfBoundsException e) {
                return " ";
            }
        }

        if (params.contains("globaltop_8_name")) {
            try {
                if (Leaderboard.getLeaderboards().isEmpty()) return " ";
                List<Profile> test = Leaderboard.getLeaderboards();
                if (test.get(7) == null) return " ";
                Profile profile = test.get(7);
                return CC.translate(profile.getColor()) + profile.getName();
            } catch (IndexOutOfBoundsException e) {
                return " ";
            }
        }

        if (params.contains("globaltop_9_name")) {
            try {
                if (Leaderboard.getLeaderboards().isEmpty()) return " ";
                List<Profile> test = Leaderboard.getLeaderboards();
                if (test.get(8) == null) return " ";
                Profile profile = test.get(8);
                return CC.translate(profile.getColor()) + profile.getName();
            } catch (IndexOutOfBoundsException e) {
                return " ";
            }
        }

        if (params.contains("globaltop_10_name")) {
            try {
                if (Leaderboard.getLeaderboards().isEmpty()) return " ";
                List<Profile> test = Leaderboard.getLeaderboards();
                if (test.get(9) == null) return " ";
                Profile profile = test.get(9);
                return CC.translate(profile.getColor()) + profile.getName();
            } catch (IndexOutOfBoundsException e) {
                return " ";
            }
        }

        if (params.contains("globaltop_1_elo")) {
            try {
                if (Leaderboard.getLeaderboards().isEmpty()) return " ";
                List<Profile> test = Leaderboard.getLeaderboards();
                if (test.get(0) == null) return " ";
                Profile profile = test.get(0);
                return String.valueOf(EloUtil.getGlobalElo(profile));
            } catch (IndexOutOfBoundsException e) {
                return " ";
            }
        }

        if (params.contains("globaltop_2_elo")) {
            try {
                if (Leaderboard.getLeaderboards().isEmpty()) return " ";
                List<Profile> test = Leaderboard.getLeaderboards();
                if (test.get(1) == null) return " ";
                Profile profile = test.get(1);
                return String.valueOf(EloUtil.getGlobalElo(profile));
            } catch (IndexOutOfBoundsException e) {
                return " ";
            }
        }

        if (params.contains("globaltop_3_elo")) {
            try {
                if (Leaderboard.getLeaderboards().isEmpty()) return " ";
                List<Profile> test = Leaderboard.getLeaderboards();
                if (test.get(2) == null) return " ";
                Profile profile = test.get(2);
                return String.valueOf(EloUtil.getGlobalElo(profile));
            } catch (IndexOutOfBoundsException e) {
                return " ";
            }
        }

        if (params.contains("globaltop_4_elo")) {
            try {
                if (Leaderboard.getLeaderboards().isEmpty()) return " ";
                List<Profile> test = Leaderboard.getLeaderboards();
                if (test.get(3) == null) return " ";
                Profile profile = test.get(3);
                return String.valueOf(EloUtil.getGlobalElo(profile));
            } catch (IndexOutOfBoundsException e) {
                return " ";
            }
        }

        if (params.contains("globaltop_5_elo")) {
            try {
                if (Leaderboard.getLeaderboards().isEmpty()) return " ";
                List<Profile> test = Leaderboard.getLeaderboards();
                if (test.get(4) == null) return " ";
                Profile profile = test.get(4);
                return String.valueOf(EloUtil.getGlobalElo(profile));
            } catch (IndexOutOfBoundsException e) {
                return " ";
            }
        }

        if (params.contains("globaltop_6_elo")) {
            try {
                if (Leaderboard.getLeaderboards().isEmpty()) return " ";
                List<Profile> test = Leaderboard.getLeaderboards();
                if (test.get(5) == null) return " ";
                Profile profile = test.get(5);
                return String.valueOf(EloUtil.getGlobalElo(profile));
            } catch (IndexOutOfBoundsException e) {
                return " ";
            }
        }

        if (params.contains("globaltop_7_elo")) {
            try {
                if (Leaderboard.getLeaderboards().isEmpty()) return " ";
                List<Profile> test = Leaderboard.getLeaderboards();
                if (test.get(6) == null) return " ";
                Profile profile = test.get(6);
                return String.valueOf(EloUtil.getGlobalElo(profile));
            } catch (IndexOutOfBoundsException e) {
                return " ";
            }
        }

        if (params.contains("globaltop_8_elo")) {
            try {
                if (Leaderboard.getLeaderboards().isEmpty()) return " ";
                List<Profile> test = Leaderboard.getLeaderboards();
                if (test.get(7) == null) return " ";
                Profile profile = test.get(7);
                return String.valueOf(EloUtil.getGlobalElo(profile));
            } catch (IndexOutOfBoundsException e) {
                return " ";
            }
        }

        if (params.contains("globaltop_9_elo")) {
            try {
                if (Leaderboard.getLeaderboards().isEmpty()) return " ";
                List<Profile> test = Leaderboard.getLeaderboards();
                if (test.get(8) == null) return " ";
                Profile profile = test.get(8);
                return String.valueOf(EloUtil.getGlobalElo(profile));
            } catch (IndexOutOfBoundsException e) {
                return " ";
            }
        }

        if (params.contains("globaltop_10_elo")) {
            try {
                if (Leaderboard.getLeaderboards().isEmpty()) return " ";
                List<Profile> test = Leaderboard.getLeaderboards();
                if (test.get(9) == null) return " ";
                Profile profile = test.get(9);
                return String.valueOf(EloUtil.getGlobalElo(profile));
            } catch (IndexOutOfBoundsException e) {
                return " ";
            }
        }

        return null;
    }

    private static String ratio(int wins, int losses) {
        double value = losses == 0 ? wins : (double) wins / losses;
        return String.format(java.util.Locale.US, "%.2f", value);
    }
}
