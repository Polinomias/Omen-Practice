package com.hysteria.practice.essentials.command.player;

import com.hysteria.practice.HyPractice;
import com.hysteria.practice.api.command.BaseCommand;
import com.hysteria.practice.api.command.Command;
import com.hysteria.practice.api.command.CommandArgs;
import com.hysteria.practice.game.tournament.Tournament;
import com.hysteria.practice.player.profile.Profile;
import com.hysteria.practice.player.profile.ProfileState;
import com.hysteria.practice.utilities.chat.CC;
import org.bukkit.entity.Player;

public class LeaveCommand extends BaseCommand {

    @Command(name = "leave")
    @Override
    public void onCommand(CommandArgs commandArgs) {
        Player player = commandArgs.getPlayer();
        Profile profile = Profile.get(player.getUniqueId());

        if (profile.getState() == ProfileState.FIGHTING && profile.getMatch() != null) {
            profile.getMatch().forfeit(player);
            return;
        }

        Tournament<?> tournament = Tournament.getTournament();
        if (profile.isInTournament() && tournament != null) {
            HyPractice.get().getTournamentManager().handleLeave(player);
            return;
        }

        player.sendMessage(CC.translate("&cYou are not in a match or tournament."));
    }
}
