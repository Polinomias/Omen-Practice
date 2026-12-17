package com.hysteria.practice.match.duel.command;

import com.hysteria.practice.Locale;
import com.hysteria.practice.match.duel.DuelRequest;
import com.hysteria.practice.player.profile.Profile;
import com.hysteria.practice.utilities.MessageFormat;
import com.hysteria.practice.utilities.chat.CC;
import com.hysteria.practice.api.command.BaseCommand;
import com.hysteria.practice.api.command.Command;
import com.hysteria.practice.api.command.CommandArgs;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class AcceptCommand extends BaseCommand {

	@Command(name = "accept")
	@Override
	public void onCommand(CommandArgs commandArgs) {
		Player player = commandArgs.getPlayer();
		String[] args = commandArgs.getArgs();
		Profile playerProfile = Profile.get(player.getUniqueId());

		if (playerProfile.isInTournament()) {
			return;
		}

		if (args.length >= 1) {
			Player target = Bukkit.getPlayer(args[0]);
			if (target == null) {
				new MessageFormat(Locale.PLAYER_NOT_FOUND.format(playerProfile.getLocale()))
						.send(player);
				return;
			}
			DuelAcceptCommand.accept(player, target);
			return;
		}

		Player target = null;
		Set<UUID> senders = new HashSet<>();

		for (DuelRequest duelRequest : playerProfile.getDuelRequests()) {
			if (playerProfile.isDuelRequestExpired(duelRequest)) continue;

			UUID sender = duelRequest.getSender();
			if (!senders.add(sender)) continue;

			if (target != null) {
				player.sendMessage(CC.translate("&cYou have multiple duel requests. Use /accept <player>"));
				return;
			}

			target = Bukkit.getPlayer(sender);
		}

		if (target == null) {
			new MessageFormat(Locale.DUEL_DONT_HAVE_DUEL_REQUEST.format(playerProfile.getLocale()))
					.send(player);
			return;
		}

		DuelAcceptCommand.accept(player, target);
	}
}