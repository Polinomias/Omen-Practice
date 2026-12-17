package com.hysteria.practice.essentials.command.management;

import com.hysteria.practice.HyPractice;
import com.hysteria.practice.utilities.chat.CC;
import com.hysteria.practice.api.command.BaseCommand;
import com.hysteria.practice.api.command.Command;
import com.hysteria.practice.api.command.CommandArgs;
import lombok.val;
import org.bukkit.command.CommandSender;

public class HyPracticeCommand extends BaseCommand {

    @Command(name = "omen", aliases = {"practice"}, inGameOnly = false, permission = "hypractice.owner")
    @Override
    public void onCommand(CommandArgs commandArgs) {
        CommandSender sender = commandArgs.getSender();
        String[] args = commandArgs.getArgs();

        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            val start = System.currentTimeMillis();
            HyPractice.get().getMainConfig().reload();
            sender.sendMessage(CC.translate("&7▢ &6Config reloaded in &8(&7" + (System.currentTimeMillis() - start) + "ms &8) &7▢"));
            HyPractice.get().getLang().reload();
            sender.sendMessage(CC.translate("&7▢ &6Lang reloaded in &8(&7" + (System.currentTimeMillis() - start) + "ms &8) &7▢"));
            HyPractice.get().getLangConfig().reload();
            sender.sendMessage(CC.translate("&7▢ &6LangConfig reloaded in &8(&7" + (System.currentTimeMillis() - start) + "ms &8) &7▢"));
            HyPractice.get().getHotbarConfig().reload();
            sender.sendMessage(CC.translate("&7▢ &6HotbarConfig reloaded in &8(&7" + (System.currentTimeMillis() - start) + "ms &8) &7▢"));
            HyPractice.get().getAbilityConfig().reload();
            sender.sendMessage(CC.translate("&7▢ &6AbilityConfig reloaded in &8(&7" + (System.currentTimeMillis() - start) + "ms &8) &7▢"));
            HyPractice.get().getArenasConfig().reload();
            sender.sendMessage(CC.translate("&7▢ &6ArenasConfig reloaded in &8(&7" + (System.currentTimeMillis() - start) + "ms &8) &7▢"));
            HyPractice.get().getEventsConfig().reload();
            sender.sendMessage(CC.translate("&7▢ &6EventsConfig reloaded in &8(&7" + (System.currentTimeMillis() - start) + "ms &8) &7▢"));
            HyPractice.get().getKitsConfig().reload();
            sender.sendMessage(CC.translate("&7▢ &6KitsConfig reloaded in &8(&7" + (System.currentTimeMillis() - start) + "ms &8) &7▢"));
            HyPractice.get().getKitEditorConfig().reload();
            sender.sendMessage(CC.translate("&7▢ &6KiteditorConfig reloaded in &8(&7" + (System.currentTimeMillis() - start) + "ms &8) &7▢"));
            HyPractice.get().getLeaderboardConfig().reload();
            sender.sendMessage(CC.translate("&7▢ &6LeaderboardConfig reloaded in &8(&7" + (System.currentTimeMillis() - start) + "ms &8) &7▢"));
            HyPractice.get().getScoreboardConfig().reload();
            sender.sendMessage(CC.translate("&7▢ &6ScoreboardConfig reloaded in &8(&7" + (System.currentTimeMillis() - start) + "ms &8) &7▢"));
            HyPractice.get().getTabLobbyConfig().reload();
            sender.sendMessage(CC.translate("&7▢ &6TabLobbyConfig reloaded in &8(&7" + (System.currentTimeMillis() - start) + "ms &8) &7▢"));
            HyPractice.get().getTabPartyLobbyConfig().reload();
            sender.sendMessage(CC.translate("&7▢ &6TabPartyLobbyConfig reloaded in &8(&7" + (System.currentTimeMillis() - start) + "ms &8) &7▢"));
            HyPractice.get().getTabSingleFFAFightConfig().reload();
            sender.sendMessage(CC.translate("&7▢ &6TabSingleFFAFightConfig reloaded in &8(&7" + (System.currentTimeMillis() - start) + "ms &8) &7▢"));
            HyPractice.get().getTabSingleTeamFightConfig().reload();
            sender.sendMessage(CC.translate("&7▢ &6TabSingleTeamFightConfig reloaded in &8(&7" + (System.currentTimeMillis() - start) + "ms &8) &7▢"));
            HyPractice.get().getTabPartyFFAFightConfig().reload();
            sender.sendMessage(CC.translate("&7▢ &6TabPartyFFAFightConfig reloaded in &8(&7" + (System.currentTimeMillis() - start) + "ms &8) &7▢"));
            HyPractice.get().getTabPartyTeamFightConfig().reload();
            sender.sendMessage(CC.translate("&7▢ &6TabPartyTeamFightConfig reloaded in &8(&7" + (System.currentTimeMillis() - start) + "ms &8) &7▢"));
            HyPractice.get().getTabEventConfig().reload();
            sender.sendMessage(CC.translate("&7▢ &6TabEventConfig reloaded in &8(&7" + (System.currentTimeMillis() - start) + "ms &8) &7▢"));
            HyPractice.get().getTabFFAConfig().reload();
            sender.sendMessage(CC.translate("&7▢ &6TabFFAConfig reloaded in &8(&7" + (System.currentTimeMillis() - start) + "ms &8) &7▢"));
            HyPractice.get().getMenuConfig().reload();
            sender.sendMessage(CC.translate("&7▢ &6MenuConfig reloaded in &8(&7" + (System.currentTimeMillis() - start) + "ms &8) &7▢"));
            HyPractice.get().getEssentials().setMotd(CC.translate(HyPractice.get().getLangConfig().getStringList("MOTD")));
            sender.sendMessage(CC.translate("&7▢ &6MOTD reloaded in &8(&7" + (System.currentTimeMillis() - start) + "ms &8) &7▢"));
            val finish = System.currentTimeMillis();
            sender.sendMessage(CC.CHAT_BAR);
            sender.sendMessage(CC.translate(" &7▢ &6Omen &fhas been reloaded. &8(&7" + (finish - start) + "&8) &7▢"));
            sender.sendMessage(CC.CHAT_BAR);
            return;
        }

        if(args.length > 0 && args[0].equalsIgnoreCase("help")) {
            sender.sendMessage(CC.CHAT_BAR);
            sender.sendMessage(CC.translate("&6&lSetup &7&m-&r &6&lHelp"));
            sender.sendMessage(CC.CHAT_BAR);
            sender.sendMessage(CC.translate(" &7▢ &6/arena &8(&7&oSetup arenas&8&o)"));
            sender.sendMessage(CC.translate(" &7▢ &6/event &8(&7&oSetup events&8&o)"));
            sender.sendMessage(CC.translate(" &7▢ &6/kit &8(&7&oSetup kits&8&o)"));
            sender.sendMessage(CC.CHAT_BAR);
            sender.sendMessage(CC.translate("&6&lCommands &7&m-&r &6&lHelp"));
            sender.sendMessage(CC.CHAT_BAR);
            sender.sendMessage(CC.translate(" &7▢ &6/leaderboard &8(&7&oView leaderboard&8&o)"));
            sender.sendMessage(CC.translate(" &7▢ &6/settings &8(&7&oView player settings&8&o)"));
            sender.sendMessage(CC.translate(" &7▢ &6/party &8(&7&oParty commands&8&o)"));
            sender.sendMessage(CC.translate(" &7▢ &6/clan &8(&7&oClan commands&8&o)"));
            sender.sendMessage(CC.translate(" &7▢ &6/stats &8(&7&oView player stats&8&o)"));
            sender.sendMessage(CC.translate(" &7▢ &6/fly &8(&7&oToggle flight&8&o)"));
            sender.sendMessage(CC.translate(" &7▢ &6/ffa &8(&7&oFFA commands&8&o)"));
            sender.sendMessage(CC.CHAT_BAR);
            return;
        }
        sender.sendMessage(CC.CHAT_BAR);
        sender.sendMessage(CC.translate("&6&lOMEN &7made by &6xPolinomias"));
        sender.sendMessage(CC.translate("&7Version: &6" + HyPractice.get().getDescription().getVersion()));
        sender.sendMessage(CC.CHAT_BAR);
        sender.sendMessage(CC.translate("&6&lAdmin &7&m-&r &6&lHelp"));
        sender.sendMessage(CC.translate(" &7▢ &6/omen reload &8(&7&oReload configs&8&o)"));
        sender.sendMessage(CC.translate(" &7▢ &6/omen help &8(&7&oView help command&8&o)"));
        sender.sendMessage(CC.CHAT_BAR);
    }
}