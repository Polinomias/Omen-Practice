package com.hysteria.practice.visual.tablist;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.hysteria.practice.HyPractice;
import com.hysteria.practice.game.event.game.EventGame;
import com.hysteria.practice.game.event.game.EventGameState;
import com.hysteria.practice.utilities.BukkitReflection;
import com.hysteria.practice.utilities.TimeUtil;
import com.hysteria.practice.utilities.elo.EloUtil;
import com.hysteria.practice.utilities.lag.LagRunnable;
import com.hysteria.practice.utilities.file.type.BasicConfigurationFile;
import com.hysteria.practice.visual.tablist.impl.GhostlyAdapter;
import com.hysteria.practice.visual.tablist.impl.TabListCommons;
import com.hysteria.practice.visual.tablist.impl.utils.BufferedTabObject;
import com.hysteria.practice.visual.tablist.impl.utils.SkinTexture;
import com.hysteria.practice.visual.tablist.impl.utils.TabColumn;
import com.hysteria.practice.visual.leaderboard.PracticeTopRotation;
import com.hysteria.practice.game.kit.Kit;
import com.hysteria.practice.match.Match;
import com.hysteria.practice.match.impl.BasicFreeForAllMatch;
import com.hysteria.practice.match.impl.BasicTeamMatch;
import com.hysteria.practice.match.participant.MatchGamePlayer;
import com.hysteria.practice.player.party.Party;
import com.hysteria.practice.player.profile.Profile;
import com.hysteria.practice.player.profile.participant.alone.GameParticipant;
import com.hysteria.practice.player.profile.weight.Weight;
import com.hysteria.practice.utilities.chat.CC;
import lombok.Getter;
import lombok.SneakyThrows;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

public class TabAdapter implements GhostlyAdapter {

    private final HyPractice plugin = HyPractice.get();
    @Getter private static final LinkedList<Weight> ranks = Lists.newLinkedList();

    @Override
    public String getFooter(Player player) {
        return simpleText(player, tabConfigFor(player).getStringList("SIMPLE.FOOTER"));
    }

    @Override
    public String getHeader(Player player) {
        return simpleText(player, tabConfigFor(player).getStringList("SIMPLE.HEADER"));
    }

    private boolean simpleTab(Profile profile) {
        return profile != null && (profile.getOptions().vanillaTab() || profile.getTabType() == TabType.WEIGHT);
    }

    private String simpleText(Player player, List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return "";
        }
        int lastLine = lines.size() - 1;
        while (lastLine >= 0 && (lines.get(lastLine) == null || lines.get(lastLine).trim().isEmpty())) {
            lastLine--;
        }
        if (lastLine < 0) {
            return "";
        }
        String text = String.join("\n", lines.subList(0, lastLine + 1));
        text = replaceSimple(text, player);
        text = text.replaceAll("(?:\\r?\\n[\\t ]*)+$", "");
        return CC.translate(text);
    }

    public String replaceSimple(String string, Player player) {
        Profile profile = Profile.get(player.getUniqueId());
        String statsPrefix = PracticeTopRotation.getStatsPlaceholderPrefix();
        string = string
                .replace("%player%", player.getName())
                .replace("%online%", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("%max_online%", String.valueOf(Bukkit.getMaxPlayers()))
                .replace("%rank%", plugin.getRankManager().getRank().getName(player.getUniqueId()))
                .replace("%prefix%", plugin.getRankManager().getRank().getPrefix(player.getUniqueId()))
                .replace("%coins%", profile == null ? "0" : String.valueOf(profile.getCoins()))
                .replace("%ping%", String.valueOf(BukkitReflection.getPing(player)))
                .replace("%fecha%", new SimpleDateFormat("dd/MM/yyyy").format(new Date()))
                .replace("%server%", plugin.getMainConfig().getStringOrDefault("SERVER_NAME", "Omen"))
                .replace("<store>", plugin.getLangConfig().getString("STORE"))
                .replace("<discord>", plugin.getLangConfig().getString("DISCORD"))
                .replace("<teamspeak>", plugin.getLangConfig().getString("TEAMSPEAK"))
                .replace("<twitter>", plugin.getLangConfig().getString("TWITTER"))
                .replace("<website>", plugin.getLangConfig().getString("WEBSITE"))
                .replace("{stats-type}", PracticeTopRotation.getStatsModeLabel());
        if (statsPrefix.equals("hypractice_overall_")) {
            string = string
                    .replace("%hypractice_wins%", "%hypractice_overall_wins%")
                    .replace("%hypractice_losses%", "%hypractice_overall_losses%")
                    .replace("%hypractice_wlratio%", "%hypractice_overall_wlratio%")
                    .replace("%hypractice_currentws%", "%hypractice_overall_currentws%")
                    .replace("%hypractice_highestws%", "%hypractice_overall_highestws%");
        }
        return plugin.isRunningPlaceholderAPI() ? PlaceholderAPI.setPlaceholders(player, string) : string;
    }

    private BasicConfigurationFile tabConfigFor(Player player) {
        Profile profile = Profile.get(player.getUniqueId());
        switch (profile.getState()) {
            case SPECTATING:
            case FFA:
                return plugin.getTabFFAConfig();
            case FIGHTING:
                Match match = profile.getMatch();
                Party party = profile.getParty();
                if (party != null) {
                    if (match instanceof BasicFreeForAllMatch) {
                        return plugin.getTabPartyFFAFightConfig();
                    } else if (match instanceof BasicTeamMatch) {
                        return plugin.getTabPartyTeamFightConfig();
                    }
                } else {
                    if (match instanceof BasicFreeForAllMatch) {
                        return plugin.getTabSingleFFAFightConfig();
                    } else if (match instanceof BasicTeamMatch) {
                        return plugin.getTabSingleTeamFightConfig();
                    }
                }
                return plugin.getTabLobbyConfig();
            case EVENT:
                return plugin.getTabEventConfig();
            default:
                return profile.getParty() == null ? plugin.getTabLobbyConfig() : plugin.getTabPartyLobbyConfig();
        }
    }

    private Set<BufferedTabObject> buildVanillaTab(Profile profile, Player player) {
        List<Player> online = new ArrayList<>(Bukkit.getOnlinePlayers());
        online.removeIf(realPlayer -> realPlayer.getUniqueId().equals(player.getUniqueId()));
        online.sort((first, second) -> {
            Weight firstWeight = TabAdapter.getByUuid(first.getUniqueId());
            Weight secondWeight = TabAdapter.getByUuid(second.getUniqueId());
            int firstInteger = firstWeight == null ? 0 : firstWeight.getInteger();
            int secondInteger = secondWeight == null ? 0 : secondWeight.getInteger();
            return Integer.compare(secondInteger, firstInteger);
        });

        Set<BufferedTabObject> tabObjects = Sets.newHashSet();

        int index = 0;
        for (Player realPlayer : online) {
            if (index >= 19) break;
            Profile targetProfile = Profile.get(realPlayer.getUniqueId());
            tabObjects.add(new BufferedTabObject()
                    .text((targetProfile == null ? ChatColor.WHITE : targetProfile.getColor()) + realPlayer.getName())
                    .skin(TabListCommons.getSkinData(realPlayer.getUniqueId()))
                    .slot((index % 20) + 1)
                    .ping(BukkitReflection.getPing(realPlayer))
                    .column(TabColumn.LEFT));
            index++;
        }

        return tabObjects;
    }

    private Set<BufferedTabObject> buildPlayersTab(Profile profile, Player player) {
        return buildPlayersTab(profile, player, 80);
    }

    private Set<BufferedTabObject> buildPlayersTab(Profile profile, Player player, int capacity) {
        List<Player> online = new ArrayList<>(Bukkit.getOnlinePlayers());
        online.removeIf(realPlayer -> realPlayer.getUniqueId().equals(player.getUniqueId()));
        online.sort((first, second) -> {
            Weight firstWeight = TabAdapter.getByUuid(first.getUniqueId());
            Weight secondWeight = TabAdapter.getByUuid(second.getUniqueId());
            int firstInteger = firstWeight == null ? 0 : firstWeight.getInteger();
            int secondInteger = secondWeight == null ? 0 : secondWeight.getInteger();
            return Integer.compare(secondInteger, firstInteger);
        });

        Set<BufferedTabObject> tabObjects = Sets.newHashSet();

        int index = 0;
        for (Player realPlayer : online) {
            if (index >= capacity) break;
            Profile targetProfile = Profile.get(realPlayer.getUniqueId());
            TabColumn column;
            if (index < 20) {
                column = TabColumn.LEFT;
            } else if (index < 40) {
                column = TabColumn.MIDDLE;
            } else if (index < 60) {
                column = TabColumn.RIGHT;
            } else {
                column = TabColumn.FAR_RIGHT;
            }
            tabObjects.add(new BufferedTabObject()
                    .text((targetProfile == null ? ChatColor.WHITE : targetProfile.getColor()) + realPlayer.getName())
                    .skin(TabListCommons.getSkinData(realPlayer.getUniqueId()))
                    .slot((index % 20) + 1)
                    .ping(BukkitReflection.getPing(realPlayer))
                    .column(column));
            index++;
        }

        return tabObjects;
    }

    @Override
    public Set<BufferedTabObject> getSlots(Player player) {
        LinkedList<Weight> ranksSorted = ranks.stream().sorted(Comparator.comparing(Weight::getInteger).reversed()).limit(80L).collect(Collectors.toCollection(LinkedList::new)); //ranks.stream().limit(80).collect(Collectors.toCollection(LinkedList::new));

        Set<BufferedTabObject> tabObjects = Sets.newHashSet();
        Profile profile = Profile.get(player.getUniqueId());

        if (simpleTab(profile)) {
            return this.buildVanillaTab(profile, player);
        }

        if (profile.getTabType() == TabType.DEFAULT) {
            for (int i = 1; i < 21; i++) {
                switch (profile.getState()) {
                    case SPECTATING:
                    case FFA:
                        tabObjects.add(new BufferedTabObject()
                                .text(replaceFFA(plugin.getTabFFAConfig().getString("TABLIST.LEFT." + i + ".text"), player))
                                .skin(skin(plugin.getTabFFAConfig().getString("TABLIST.LEFT." + i + ".head"), player))
                                .slot(i)
                                .ping(0)
                                .column(TabColumn.LEFT));
                        tabObjects.add(new BufferedTabObject()
                                .text(replaceFFA(plugin.getTabFFAConfig().getString("TABLIST.CENTER." + i + ".text"), player))
                                .skin(skin(plugin.getTabFFAConfig().getString("TABLIST.CENTER." + i + ".head"), player))
                                .slot(i)
                                .ping(0)
                                .column(TabColumn.MIDDLE));
                        tabObjects.add(new BufferedTabObject()
                                .text(replaceFFA(plugin.getTabFFAConfig().getString("TABLIST.RIGHT." + i + ".text"), player))
                                .skin(skin(plugin.getTabFFAConfig().getString("TABLIST.RIGHT." + i + ".head"), player))
                                .slot(i)
                                .ping(0)
                                .column(TabColumn.RIGHT));
                        tabObjects.add(new BufferedTabObject()
                                .text(replaceFFA(plugin.getTabFFAConfig().getString("TABLIST.EXTERNAL-RIGHT." + i + ".text"), player))
                                .skin(skin(plugin.getTabFFAConfig().getString("TABLIST.EXTERNAL-RIGHT." + i + ".head"), player))
                                .slot(i)
                                .ping(0)
                                .column(TabColumn.FAR_RIGHT));
                        break;
                    case FIGHTING:
                        Match match = profile.getMatch();
                        Party party = profile.getParty();
                        if (party != null) {
                            if (match instanceof BasicFreeForAllMatch) {
                                tabObjects.add(new BufferedTabObject()
                                        .text(replaceFFAFighting(plugin.getTabPartyFFAFightConfig().getString("TABLIST.LEFT." + i + ".text"), match, player))
                                        .skin(skin(plugin.getTabPartyFFAFightConfig().getString("TABLIST.LEFT." + i + ".head"), player))
                                        .slot(i)
                                        .ping(0)
                                        .column(TabColumn.LEFT));
                                tabObjects.add(new BufferedTabObject()
                                        .text(replaceFFAFighting(plugin.getTabPartyFFAFightConfig().getString("TABLIST.CENTER." + i + ".text"), match, player))
                                        .skin(skin(plugin.getTabPartyFFAFightConfig().getString("TABLIST.CENTER." + i + ".head"), player))
                                        .slot(i)
                                        .ping(0)
                                        .column(TabColumn.MIDDLE));
                                tabObjects.add(new BufferedTabObject()
                                        .text(replaceFFAFighting(plugin.getTabPartyFFAFightConfig().getString("TABLIST.RIGHT." + i + ".text"), match, player))
                                        .skin(skin(plugin.getTabPartyFFAFightConfig().getString("TABLIST.RIGHT." + i + ".head"), player))
                                        .slot(i)
                                        .ping(0)
                                        .column(TabColumn.RIGHT));
                                tabObjects.add(new BufferedTabObject()
                                        .text(replaceFFAFighting(plugin.getTabPartyFFAFightConfig().getString("TABLIST.EXTERNAL-RIGHT." + i + ".text"), match, player))
                                        .skin(skin(plugin.getTabPartyFFAFightConfig().getString("TABLIST.EXTERNAL-RIGHT." + i + ".head"), player))
                                        .slot(i)
                                        .ping(0)
                                        .column(TabColumn.FAR_RIGHT));
                            } else if (match instanceof BasicTeamMatch) {
                                tabObjects.add(new BufferedTabObject()
                                        .text(replacePartyTeamFighting(plugin.getTabPartyTeamFightConfig().getString("TABLIST.LEFT." + i + ".text"), match, player))
                                        .skin(skin(plugin.getTabPartyTeamFightConfig().getString("TABLIST.LEFT." + i + ".head"), player))
                                        .slot(i)
                                        .ping(0)
                                        .column(TabColumn.LEFT));
                                tabObjects.add(new BufferedTabObject()
                                        .text(replacePartyTeamFighting(plugin.getTabPartyTeamFightConfig().getString("TABLIST.CENTER." + i + ".text"), match, player))
                                        .skin(skin(plugin.getTabPartyTeamFightConfig().getString("TABLIST.CENTER." + i + ".head"), player))
                                        .slot(i)
                                        .ping(0)
                                        .column(TabColumn.MIDDLE));
                                tabObjects.add(new BufferedTabObject()
                                        .text(replacePartyTeamFighting(plugin.getTabPartyTeamFightConfig().getString("TABLIST.RIGHT." + i + ".text"), match, player))
                                        .skin(skin(plugin.getTabPartyTeamFightConfig().getString("TABLIST.RIGHT." + i + ".head"), player))
                                        .slot(i)
                                        .ping(0)
                                        .column(TabColumn.RIGHT));
                                tabObjects.add(new BufferedTabObject()
                                        .text(replacePartyTeamFighting(plugin.getTabPartyTeamFightConfig().getString("TABLIST.EXTERNAL-RIGHT." + i + ".text"), match, player))
                                        .skin(skin(plugin.getTabPartyTeamFightConfig().getString("TABLIST.EXTERNAL-RIGHT." + i + ".head"), player))
                                        .slot(i)
                                        .ping(0)
                                        .column(TabColumn.FAR_RIGHT));
                                /*tabObjects.add(new BufferedTabObject()
                                        .text(replacePartyTeamFighting(plugin.getTabPartyTeamFightConfig().getString("TABLIST.LEFT." + i + ".text"), match, player))
                                        .skin(skin(plugin.getTabPartyTeamFightConfig().getString("TABLIST.LEFT." + i + ".head"), player))
                                        .slot(i)
                                        .ping(0)
                                        .column(TabColumn.LEFT));
                                tabObjects.add(new BufferedTabObject()
                                        .text(replacePartyTeamFighting(plugin.getTabPartyTeamFightConfig().getString("TABLIST.CENTER." + i + ".text"), match, player))
                                        .skin(skin(plugin.getTabPartyTeamFightConfig().getString("TABLIST.CENTER." + i + ".head"), player))
                                        .slot(i)
                                        .ping(0)
                                        .column(TabColumn.MIDDLE));
                                tabObjects.add(new BufferedTabObject()
                                        .text(replacePartyTeamFighting(plugin.getTabPartyTeamFightConfig().getString("TABLIST.RIGHT." + i + ".text"), match, player))
                                        .skin(skin(plugin.getTabPartyTeamFightConfig().getString("TABLIST.RIGHT." + i + ".head"), player))
                                        .slot(i)
                                        .ping(0)
                                        .column(TabColumn.RIGHT));
                                tabObjects.add(new BufferedTabObject()
                                        .text(replacePartyTeamFighting(plugin.getTabPartyTeamFightConfig().getString("TABLIST.EXTERNAL-RIGHT." + i + ".text"), match, player))
                                        .skin(skin(plugin.getTabPartyTeamFightConfig().getString("TABLIST.EXTERNAL-RIGHT." + i + ".head"), player))
                                        .slot(i)
                                        .ping(0)
                                        .column(TabColumn.FAR_RIGHT));*/
                            }
                        } else {
                            if (match instanceof BasicFreeForAllMatch) {
                                tabObjects.add(new BufferedTabObject()
                                        .text(replaceFFAFighting(plugin.getTabSingleFFAFightConfig().getString("TABLIST.LEFT." + i + ".text"), match, player))
                                        .skin(skin(plugin.getTabSingleFFAFightConfig().getString("TABLIST.LEFT." + i + ".head"), player))
                                        .slot(i)
                                        .ping(0)
                                        .column(TabColumn.LEFT));
                                tabObjects.add(new BufferedTabObject()
                                        .text(replaceFFAFighting(plugin.getTabSingleFFAFightConfig().getString("TABLIST.CENTER." + i + ".text"), match, player))
                                        .skin(skin(plugin.getTabSingleFFAFightConfig().getString("TABLIST.CENTER." + i + ".head"), player))
                                        .slot(i)
                                        .ping(0)
                                        .column(TabColumn.MIDDLE));
                                tabObjects.add(new BufferedTabObject()
                                        .text(replaceFFAFighting(plugin.getTabSingleFFAFightConfig().getString("TABLIST.RIGHT." + i + ".text"), match, player))
                                        .skin(skin(plugin.getTabSingleFFAFightConfig().getString("TABLIST.RIGHT." + i + ".head"), player))
                                        .slot(i)
                                        .ping(0)
                                        .column(TabColumn.RIGHT));
                                tabObjects.add(new BufferedTabObject()
                                        .text(replaceFFAFighting(plugin.getTabSingleFFAFightConfig().getString("TABLIST.EXTERNAL-RIGHT." + i + ".text"), match, player))
                                        .skin(skin(plugin.getTabSingleFFAFightConfig().getString("TABLIST.EXTERNAL-RIGHT." + i + ".head"), player))
                                        .slot(i)
                                        .ping(0)
                                        .column(TabColumn.FAR_RIGHT));
                            } else if (match instanceof BasicTeamMatch) {
                                tabObjects.add(new BufferedTabObject()
                                        .text(replaceSingleTeamFighting(plugin.getTabSingleTeamFightConfig().getString("TABLIST.LEFT." + i + ".text"), match, player))
                                        .skin(skin(plugin.getTabSingleTeamFightConfig().getString("TABLIST.LEFT." + i + ".head"), player))
                                        .slot(i)
                                        .ping(0)
                                        .column(TabColumn.LEFT));
                                tabObjects.add(new BufferedTabObject()
                                        .text(replaceSingleTeamFighting(plugin.getTabSingleTeamFightConfig().getString("TABLIST.CENTER." + i + ".text"), match, player))
                                        .skin(skin(plugin.getTabSingleTeamFightConfig().getString("TABLIST.CENTER." + i + ".head"), player))
                                        .slot(i)
                                        .ping(0)
                                        .column(TabColumn.MIDDLE));
                                tabObjects.add(new BufferedTabObject()
                                        .text(replaceSingleTeamFighting(plugin.getTabSingleTeamFightConfig().getString("TABLIST.RIGHT." + i + ".text"), match, player))
                                        .skin(skin(plugin.getTabSingleTeamFightConfig().getString("TABLIST.RIGHT." + i + ".head"), player))
                                        .slot(i)
                                        .ping(0)
                                        .column(TabColumn.RIGHT));
                                tabObjects.add(new BufferedTabObject()
                                        .text(replaceSingleTeamFighting(plugin.getTabSingleTeamFightConfig().getString("TABLIST.EXTERNAL-RIGHT." + i + ".text"), match, player))
                                        .skin(skin(plugin.getTabSingleTeamFightConfig().getString("TABLIST.EXTERNAL-RIGHT." + i + ".head"), player))
                                        .slot(i)
                                        .ping(0)
                                        .column(TabColumn.FAR_RIGHT));
                            }
                        }
                        break;
                    case EVENT:
                        EventGame event = EventGame.getActiveGame();
                        tabObjects.add(new BufferedTabObject()
                                .text(replaceEvent(plugin.getTabEventConfig().getString("TABLIST.LEFT." + i + ".text"), event, player))
                                .skin(skin(plugin.getTabEventConfig().getString("TABLIST.LEFT." + i + ".head"), player))
                                .slot(i)
                                .ping(0)
                                .column(TabColumn.LEFT));
                        tabObjects.add(new BufferedTabObject()
                                .text(replaceEvent(plugin.getTabEventConfig().getString("TABLIST.CENTER." + i + ".text"), event, player))
                                .skin(skin(plugin.getTabEventConfig().getString("TABLIST.CENTER." + i + ".head"), player))
                                .slot(i)
                                .ping(0)
                                .column(TabColumn.MIDDLE));
                        tabObjects.add(new BufferedTabObject()
                                .text(replaceEvent(plugin.getTabEventConfig().getString("TABLIST.RIGHT." + i + ".text"), event, player))
                                .skin(skin(plugin.getTabEventConfig().getString("TABLIST.RIGHT." + i + ".head"), player))
                                .slot(i)
                                .ping(0)
                                .column(TabColumn.RIGHT));
                        tabObjects.add(new BufferedTabObject()
                                .text(replaceEvent(plugin.getTabEventConfig().getString("TABLIST.EXTERNAL-RIGHT." + i + ".text"), event, player))
                                .skin(skin(plugin.getTabEventConfig().getString("TABLIST.EXTERNAL-RIGHT." + i + ".head"), player))
                                .slot(i)
                                .ping(0)
                                .column(TabColumn.FAR_RIGHT));
                        break;
                    default:
                        com.hysteria.practice.utilities.file.type.BasicConfigurationFile lobbyConfig =
                                profile.getParty() == null ? plugin.getTabLobbyConfig() : plugin.getTabPartyLobbyConfig();
                        tabObjects.add(new BufferedTabObject()
                                .text(replaceLobby(lobbyConfig.getString("TABLIST.LEFT." + i + ".text"), player))
                                .skin(skin(lobbyConfig.getString("TABLIST.LEFT." + i + ".head"), player))
                                .slot(i)
                                .ping(0)
                                .column(TabColumn.LEFT));
                        tabObjects.add(new BufferedTabObject()
                                .text(replaceLobby(lobbyConfig.getString("TABLIST.CENTER." + i + ".text"), player))
                                .skin(skin(lobbyConfig.getString("TABLIST.CENTER." + i + ".head"), player))
                                .slot(i)
                                .ping(0)
                                .column(TabColumn.MIDDLE));
                        tabObjects.add(new BufferedTabObject()
                                .text(replaceLobby(lobbyConfig.getString("TABLIST.RIGHT." + i + ".text"), player))
                                .skin(skin(lobbyConfig.getString("TABLIST.RIGHT." + i + ".head"), player))
                                .slot(i)
                                .ping(0)
                                .column(TabColumn.RIGHT));
                        tabObjects.add(new BufferedTabObject()
                                .text(replaceLobby(lobbyConfig.getString("TABLIST.EXTERNAL-RIGHT." + i + ".text"), player))
                                .skin(skin(lobbyConfig.getString("TABLIST.EXTERNAL-RIGHT." + i + ".head"), player))
                                .slot(i)
                                .ping(0)
                                .column(TabColumn.FAR_RIGHT));
                        break;
                }
            }
        }

        if (!tabObjects.isEmpty()) return tabObjects;
        return this.buildPlayersTab(profile, player);
    }

    public String replaceLobby(String string, Player player) {
        if (string == null) return "";
        Profile profile = Profile.get(player.getUniqueId());
        String event = EventGame.getActiveGame() != null ? EventGame.getActiveGame().getEvent().getDisplayName() :
                EventGame.getCooldown().hasExpired() ? "None" : TimeUtil.millisToTimer(EventGame.getCooldown().getRemaining());
        List<Kit> kit = HyPractice.get().getKitRepository().getKits().stream().filter(Kit::isEnabled).filter(kits -> kits.getGameRules().isRanked()).collect(Collectors.toList());
        String partyLeader = "None";
        String partyMembers = "0";
        String partyLimit = "0";
        String partyPrivacy = "N/A";
        if (profile.getParty() != null) {
            partyLeader = Profile.get(profile.getParty().getLeader().getUniqueId()).getColor()
                    + profile.getParty().getLeader().getName();
            partyMembers = String.valueOf(profile.getParty().getPlayers().size());
            partyLimit = String.valueOf(profile.getParty().getLimit());
            partyPrivacy = profile.getParty().getPrivacy().getReadable();
        }
        string = string
                .replace("{name}", player.getName())
                .replace("{rank}", plugin.getRankManager().getRank().getName(player.getUniqueId()))
                .replace("{player-color}", profile.getColor())
                .replace("{rank-prefix}", plugin.getRankManager().getRank().getPrefix(player.getUniqueId()))
                .replace("{rank-suffix}", plugin.getRankManager().getRank().getSuffix(player.getUniqueId()))
                .replace("{online}", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("{slots}", String.valueOf(Bukkit.getMaxPlayers()))
                .replace("{discord}", plugin.getLangConfig().getString("DISCORD"))
                .replace("{store}", plugin.getLangConfig().getString("STORE"))
                .replace("{teamspeak}", plugin.getLangConfig().getString("TEAMSPEAK"))
                .replace("{twitter}", plugin.getLangConfig().getString("TWITTER"))
                .replace("{website}", plugin.getLangConfig().getString("WEBSITE"))
                .replace("{ping}", String.valueOf(BukkitReflection.getPing(player)))
                .replace("{bars}", CC.TAB_BAR)
                .replace("{inqueue}", String.valueOf(plugin.getInQueues()))
                .replace("{infight}", String.valueOf(plugin.getInFights()))
                .replace("{event}", event)
                .replace("{globalelo}", String.valueOf(EloUtil.getGlobalElo(profile)))
                .replace("{party-leader}", partyLeader)
                .replace("{party-members}", partyMembers)
                .replace("{party-limit}", partyLimit)
                .replace("{party-privacy}", partyPrivacy)
                .replace("{tps}", format(LagRunnable.getTPS()));
                //.replace("{tps}", format(Bukkit.spigot().getTPS()[0]));
        for (Kit kits : kit)
            string = string.replace("{" + kits.getName().toLowerCase() + "_elo}", String.valueOf(profile.getKitData().get(kits).getElo()));
        return string;
    }

    public String replaceFFA(String string, Player player) {
        if (string == null) return "";
        Profile profile = Profile.get(player.getUniqueId());
        List<Kit> kit = HyPractice.get().getKitRepository().getKits().stream().filter(Kit::isEnabled).filter(kits -> kits.getGameRules().isRanked()).collect(Collectors.toList());
        string = string
                .replace("{name}", player.getName())
                .replace("{rank}", plugin.getRankManager().getRank().getName(player.getUniqueId()))
                .replace("{player-color}", profile.getColor())
                .replace("{rank-prefix}", plugin.getRankManager().getRank().getPrefix(player.getUniqueId()))
                .replace("{rank-suffix}", plugin.getRankManager().getRank().getSuffix(player.getUniqueId()))
                .replace("{online}", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("{slots}", String.valueOf(Bukkit.getMaxPlayers()))
                .replace("{discord}", plugin.getLangConfig().getString("DISCORD"))
                .replace("{store}", plugin.getLangConfig().getString("STORE"))
                .replace("{teamspeak}", plugin.getLangConfig().getString("TEAMSPEAK"))
                .replace("{twitter}", plugin.getLangConfig().getString("TWITTER"))
                .replace("{website}", plugin.getLangConfig().getString("WEBSITE"))
                .replace("{ping}", String.valueOf(BukkitReflection.getPing(player)))
                .replace("{bars}", CC.TAB_BAR)
                .replace("{players}", String.valueOf(HyPractice.get().getFfaManager().getFFAPlayers().size()))
                .replace("{kit}", HyPractice.get().getFfaManager().getKit().getName())
                .replace("{tps}", format(LagRunnable.getTPS()));
                //.replace("{tps}", format(Bukkit.spigot().getTPS()[0]));
        for (Kit kits : kit)
            string = string.replace("{" + kits.getName().toLowerCase() + "_elo}", String.valueOf(profile.getKitData().get(kits).getElo()));
        return string;
    }


    private String format(double tps) {
        int max = 20;
        return ((tps > 18.0D) ? ChatColor.GREEN : ((tps > 16.0D) ? ChatColor.YELLOW : ChatColor.RED)) + ((tps > max) ? "*" : "") + Math.min(Math.round(tps * 100.0D) / 100.0D, max);
    }

    public String replaceEvent(String string, EventGame event, Player player) {
        if (string == null) return "";
        if (event == null || event.getEvent() == null) return replaceLobby(string, player);
        Profile profile = Profile.get(player.getUniqueId());
        string = string
                .replace("{name}", player.getName())
                .replace("{rank}", plugin.getRankManager().getRank().getName(player.getUniqueId()))
                .replace("{player-color}", profile.getColor())
                .replace("{rank-prefix}", plugin.getRankManager().getRank().getPrefix(player.getUniqueId()))
                .replace("{rank-suffix}", plugin.getRankManager().getRank().getSuffix(player.getUniqueId()))
                .replace("{online}", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("{slots}", String.valueOf(Bukkit.getMaxPlayers()))
                .replace("{discord}", plugin.getLangConfig().getString("DISCORD"))
                .replace("{store}", plugin.getLangConfig().getString("STORE"))
                .replace("{teamspeak}", plugin.getLangConfig().getString("TEAMSPEAK"))
                .replace("{twitter}", plugin.getLangConfig().getString("TWITTER"))
                .replace("{website}", plugin.getLangConfig().getString("WEBSITE"))
                .replace("{inqueue}", String.valueOf(plugin.getInQueues()))
                .replace("{infight}", String.valueOf(plugin.getInFights()))
                .replace("{ping}", String.valueOf(BukkitReflection.getPing(player)))
                .replace("{bars}", CC.TAB_BAR)
                .replace("{event}", event.getEvent().getDisplayName())
                .replace("{remaining-players}", String.valueOf(event.getRemainingPlayers()))
                .replace("{max-players}", String.valueOf(event.getMaximumPlayers()))
                .replace("{map-name}", event.getGameState() == EventGameState.PLAYING_ROUND ? event.getGameMap().getMapName() : "None")
                .replace("{hoster}", event.getGameHost().getUsername());
        return string;
    }

    public String replaceFFAFighting(String string, Match match, Player player) {
        if (string == null) return "";
        BasicFreeForAllMatch match1 = (BasicFreeForAllMatch) match;
        Profile profile = Profile.get(player.getUniqueId());
        string = string
                .replace("{name}", player.getName())
                .replace("{rank}", plugin.getRankManager().getRank().getName(player.getUniqueId()))
                .replace("{player-color}", profile.getColor())
                .replace("{rank-prefix}", plugin.getRankManager().getRank().getPrefix(player.getUniqueId()))
                .replace("{rank-suffix}", plugin.getRankManager().getRank().getSuffix(player.getUniqueId()))
                .replace("{online}", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("{slots}", String.valueOf(Bukkit.getMaxPlayers()))
                .replace("{discord}", plugin.getLangConfig().getString("DISCORD"))
                .replace("{store}", plugin.getLangConfig().getString("STORE"))
                .replace("{teamspeak}", plugin.getLangConfig().getString("TEAMSPEAK"))
                .replace("{twitter}", plugin.getLangConfig().getString("TWITTER"))
                .replace("{website}", plugin.getLangConfig().getString("WEBSITE"))
                .replace("{ping}", String.valueOf(BukkitReflection.getPing(player)))
                .replace("{bars}", CC.TAB_BAR)
                .replace("{duration}", match.getDuration())
                .replace("{kit}", match.getKit().getName())
                .replace("{arena-name}", match.getArena().getName())
                .replace("{arena-author}", match.getArena().getAuthor());

        for (int b = 0; b < match1.getParticipants().size(); b++) {
            string = string.replace("{match-left-player-" + (b + 1) + "}", ChatColor.GRAY + match1.getParticipants().get(b).getConjoinedNames());
        }

        for (int b = 0; b < 31; b++) {
            string = string.replace("{match-left-player-" + (b + 1) + "}", "");
        }
        return string;
    }

    public String replaceSingleTeamFighting(String string, Match match, Player player) {
        if (string == null) return "";
        BasicTeamMatch match1 = (BasicTeamMatch) match;
        GameParticipant<MatchGamePlayer> opponent;
        Profile profile = Profile.get(player.getUniqueId());
        if (match1.getParticipantA().containsPlayer(player.getUniqueId())) opponent = match1.getParticipantB();
        else opponent = match1.getParticipantA();
        string = string
                .replace("{name}", player.getName())
                .replace("{rank}", plugin.getRankManager().getRank().getName(player.getUniqueId()))
                .replace("{player-color}", profile.getColor())
                .replace("{rank-prefix}", plugin.getRankManager().getRank().getPrefix(player.getUniqueId()))
                .replace("{rank-suffix}", plugin.getRankManager().getRank().getSuffix(player.getUniqueId()))
                .replace("{online}", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("{slots}", String.valueOf(Bukkit.getMaxPlayers()))
                .replace("{discord}", plugin.getLangConfig().getString("DISCORD"))
                .replace("{store}", plugin.getLangConfig().getString("STORE"))
                .replace("{teamspeak}", plugin.getLangConfig().getString("TEAMSPEAK"))
                .replace("{twitter}", plugin.getLangConfig().getString("TWITTER"))
                .replace("{website}", plugin.getLangConfig().getString("WEBSITE"))
                .replace("{ping}", String.valueOf(BukkitReflection.getPing(player)))
                .replace("{bars}", CC.TAB_BAR)
                .replace("{duration}", match.getDuration())
                .replace("{kit}", match.getKit().getName())
                .replace("{arena-name}", match.getArena().getName())
                .replace("{arena-author}", match.getArena().getAuthor())
                .replace("{player-fight}", CC.GREEN + player.getName())
                .replace("{opponent-player}", opponent.getLeader().getPlayer() != null ? CC.RED + opponent.getLeader().getPlayer().getName() : "");
        return string;
    }

    public String replacePartyTeamFighting(String string, Match match, Player player) {
        if (string == null) return "";
        BasicTeamMatch match1 = (BasicTeamMatch) match;
        GameParticipant<MatchGamePlayer> team;
        GameParticipant<MatchGamePlayer> opponent;
        Profile profile = Profile.get(player.getUniqueId());
        if (match1.getParticipantA().containsPlayer(player.getUniqueId())) {
            opponent = match1.getParticipantB();
            team = match1.getParticipantA();
        }
        else {
            opponent = match1.getParticipantA();
            team = match1.getParticipantB();
        }
        string = string
                .replace("{name}", player.getName())
                .replace("{rank}", plugin.getRankManager().getRank().getName(player.getUniqueId()))
                .replace("{player-color}", profile.getColor())
                .replace("{rank-prefix}", plugin.getRankManager().getRank().getPrefix(player.getUniqueId()))
                .replace("{rank-suffix}", plugin.getRankManager().getRank().getSuffix(player.getUniqueId()))
                .replace("{online}", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("{slots}", String.valueOf(Bukkit.getMaxPlayers()))
                .replace("{discord}", plugin.getLangConfig().getString("DISCORD"))
                .replace("{store}", plugin.getLangConfig().getString("STORE"))
                .replace("{teamspeak}", plugin.getLangConfig().getString("TEAMSPEAK"))
                .replace("{twitter}", plugin.getLangConfig().getString("TWITTER"))
                .replace("{website}", plugin.getLangConfig().getString("WEBSITE"))
                .replace("{ping}", String.valueOf(BukkitReflection.getPing(player)))
                .replace("{bars}", CC.TAB_BAR)
                .replace("{duration}", match.getDuration())
                .replace("{kit}", match.getKit().getName())
                .replace("{arena-name}", match.getArena().getName())
                .replace("{arena-author}", match.getArena().getAuthor());
        for (int b = 0; b < team.getPlayers().size(); b++) {
            if (team.getPlayers().get(b) != null) {
                string = string.replace("{team-player-" + (b + 1) + "}", team.getPlayers().get(b).getUsername());
            }
        }

        for (int b = 0; b < opponent.getPlayers().size(); b++) {
            if (opponent.getPlayers().get(b) != null) {
                string = string.replace("{opponent-player-" + (b + 1) + "}", opponent.getPlayers().get(b).getUsername());
            }
        }

        for (int b = 0; b < 11; b++) {
            string = string.replace("{team-player-" + (b + 1) + "}", "")
                    .replace("{opponent-player-" + (b + 1) + "}", "");
        }
        return string;
    }

    @SneakyThrows
    public SkinTexture skin(String string, Player player) {
        if (string == null) return TabListCommons.defaultTexture;
        SkinTexture skin = TabListCommons.defaultTexture;
        switch (string) {
            case "{player}":
                skin = TabListCommons.getSkinData(player.getUniqueId());
                break;
            case "{discord}":
                skin = TabListCommons.DISCORD_TEXTURE;
                break;
            case "{twitter}":
                skin = TabListCommons.TWITTER_TEXTURE;
                break;
            case "{brayding}":
                skin = TabListCommons.getSkinData(UUID.fromString("fa3b9ca0-b410-4f03-90a7-3e40eeebc0ee"));
                break;
            case "{ziue}":
                skin = TabListCommons.getSkinData(UUID.fromString("74e89738-6c9e-4f59-83ef-d365849e6049"));
                break;
            case "{green}":
                skin = TabListCommons.GREEN_DOT;
                break;
            case "{blue}":
                skin = TabListCommons.BLUE_DOT;
                break;
            case "{dark_blue}":
                skin = TabListCommons.DARK_BLUE_DOT;
                break;
            case "{dark_aqua}":
                skin = TabListCommons.DARK_AQUA_DOT;
                break;
            case "{purple}":
                skin = TabListCommons.DARK_PURPLE_DOT;
                break;
            case "{pink}":
                skin = TabListCommons.LIGHT_PURPLE_DOT;
                break;
            case "{gray}":
                skin = TabListCommons.GRAY_DOT;
                break;
            case "{red}":
                skin = TabListCommons.RED_DOT;
                break;
            case "{yellow}":
                skin = TabListCommons.YELLOW_DOT;
                break;
            case "{dark_green}":
                skin = TabListCommons.DARK_GREEN_DOT;
                break;
            case "{dark_red}":
                skin = TabListCommons.DARK_RED_DOT;
                break;
            case "{gold}":
                skin = TabListCommons.GOLD_DOT;
                break;
            case "{aqua}":
                skin = TabListCommons.AQUA_DOT;
                break;
            case "{white}":
                skin = TabListCommons.WHITE_DOT;
                break;
            case "{dark_gray}":
                skin = TabListCommons.DARK_GRAY;
                break;
            case "{black}":
                skin = TabListCommons.BLACK_DOT;
                break;
        }
        return skin;
    }

    public static Weight getByUuid(UUID uuid) {
        return ranks.stream()
                .filter(weight -> weight.getUuid().equals(uuid))
                .findFirst()
                .orElse(null);
    }
}