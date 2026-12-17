package com.hysteria.practice.essentials.command.player;

import com.hysteria.practice.HyPractice;
import com.hysteria.practice.api.command.BaseCommand;
import com.hysteria.practice.api.command.Command;
import com.hysteria.practice.api.command.CommandArgs;
import com.hysteria.practice.match.bot.menu.BotDifficultyMenu;
import com.hysteria.practice.player.profile.Profile;
import com.hysteria.practice.utilities.chat.CC;
import me.activated.core.plugin.Nightmare;
import org.bukkit.entity.Player;

public class BotFight extends BaseCommand {

    @Command(name = "botfight")
    @Override
    public void onCommand(CommandArgs commandArgs) {
        Player player = commandArgs.getPlayer();
        if (!HyPractice.get().isRunningNightmare() || Nightmare.INSTANCE == null
                || Nightmare.INSTANCE.getNpcManagement() == null) {
            player.sendMessage(CC.translate("&cOmen Practice is no available"));
            return;
        }

        if (Profile.get(player.getUniqueId()).isBusy()) {
            player.sendMessage(CC.translate("&cYou cannot start a bot fight right now."));
            return;
        }

        new BotDifficultyMenu().openMenu(player);
    }
}
