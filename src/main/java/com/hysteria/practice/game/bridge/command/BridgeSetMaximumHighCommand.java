package com.hysteria.practice.game.bridge.command;

import com.hysteria.practice.game.arena.Arena;
import com.hysteria.practice.game.arena.impl.StandaloneArena;
import com.hysteria.practice.utilities.chat.CC;
import com.hysteria.practice.api.command.BaseCommand;
import com.hysteria.practice.api.command.Command;
import com.hysteria.practice.api.command.CommandArgs;
import org.bukkit.entity.Player;

public class BridgeSetMaximumHighCommand extends BaseCommand {

	@Command(name = "bridge.setmaximumhigh", permission = "hypractice.arena.admin")
	@Override
	public void onCommand(CommandArgs commandArgs) {
		Player player = commandArgs.getPlayer();
		String[] args = commandArgs.getArgs();

		if (args.length < 2) {
			player.sendMessage(CC.CHAT_BAR);
			player.sendMessage(CC.translate("&cPlease usage: /bridge setmaximumhigh (arena) (level)"));
			player.sendMessage(CC.CHAT_BAR);
			return;
		}

		Arena arena = Arena.getByName(args[0]);
		if (arena == null) {
			player.sendMessage(CC.CHAT_BAR);
			player.sendMessage(CC.RED + "An arena with that name could not be found.");
			player.sendMessage(CC.CHAT_BAR);
			return;
		}

		int level;
		try {
			level = Integer.parseInt(args[1]);
		} catch (NumberFormatException e) {
			player.sendMessage(CC.CHAT_BAR);
			player.sendMessage(CC.RED + "Please provide a valid Y level.");
			player.sendMessage(CC.CHAT_BAR);
			return;
		}

		arena.setMaximumHigh(level);

		if (arena instanceof StandaloneArena) {
			((StandaloneArena) arena).getDuplicates().forEach(duplicate -> duplicate.setMaximumHigh(level));
		}

		arena.save();

		player.sendMessage(CC.CHAT_BAR);
		player.sendMessage(CC.translate("&7Set maximum build height for arena &6\"" + arena.getName() + "\" &7to &6" + level));
		player.sendMessage(CC.CHAT_BAR);
	}
}