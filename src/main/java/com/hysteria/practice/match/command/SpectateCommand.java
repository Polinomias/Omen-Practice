package com.hysteria.practice.match.command;

import com.hysteria.practice.Locale;
import com.hysteria.practice.player.profile.Profile;
import com.hysteria.practice.player.profile.ProfileState;
import com.hysteria.practice.utilities.MessageFormat;
import com.hysteria.practice.utilities.TaskUtil;
import com.hysteria.practice.utilities.chat.CC;
import com.hysteria.practice.api.command.BaseCommand;
import com.hysteria.practice.api.command.Command;
import com.hysteria.practice.api.command.CommandArgs;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class SpectateCommand extends BaseCommand {

	@Command(name = "spectate", aliases = {"spec"})
	@Override
	public void onCommand(CommandArgs commandArgs) {
		Player player = commandArgs.getPlayer();
		String[] args = commandArgs.getArgs();

		if (args.length == 0) {
			player.sendMessage(CC.RED + "Please usage: /spectate (player)");
			return;
		}

		Player target = Bukkit.getPlayer(args[0]);
		spectate(player, target);
	}

	/**
	 * Shared spectate logic used by /spec and staff-mode /tp alias.
	 *
	 * @return true if spectating was started (or scheduled)
	 */
	public static boolean spectate(Player player, Player target) {
		Profile playerProfile = Profile.get(player.getUniqueId());

		if (target == null) {
			new MessageFormat(Locale.PLAYER_NOT_FOUND.format(playerProfile.getLocale()))
					.send(player);
			return false;
		}

		if (playerProfile.isBusy() && playerProfile.getState() != ProfileState.STAFF_MODE) {
			player.sendMessage(CC.RED + "You must be in the lobby and not queueing to spectate.");
			return false;
		}

		if (playerProfile.getParty() != null) {
			player.sendMessage(CC.RED + "You must leave your party to spectate a match.");
			return false;
		}

		Profile targetProfile = Profile.get(target.getUniqueId());
		if (targetProfile.getState() != ProfileState.FIGHTING) {
			player.sendMessage(CC.RED + "That player is not in a match.");
			return false;
		}

		if (targetProfile.getMatch() == null) {
			player.sendMessage(CC.RED + "That player is not in a match.");
			return false;
		}

		// Staff can always spectate; normal players respect the option
		if (playerProfile.getState() != ProfileState.STAFF_MODE && !targetProfile.getOptions().allowSpectators()) {
			player.sendMessage(CC.RED + "That player is not allowing spectators.");
			return false;
		}

		// Leaving a previous spectated match before joining another
		if (playerProfile.getMatch() != null && playerProfile.getMatch() != targetProfile.getMatch()) {
			playerProfile.getMatch().removeSpectator(player);
			playerProfile.setMatch(null);
			TaskUtil.runLater(() -> targetProfile.getMatch().addSpectator(player, target), 2L);
		} else {
			TaskUtil.run(() -> targetProfile.getMatch().addSpectator(player, target));
		}
		return true;
	}
}
