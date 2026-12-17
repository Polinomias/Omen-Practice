package com.hysteria.practice.essentials.command.management;

import com.hysteria.practice.HyPractice;
import com.hysteria.practice.utilities.chat.CC;
import com.hysteria.practice.api.command.BaseCommand;
import com.hysteria.practice.api.command.Command;
import com.hysteria.practice.api.command.CommandArgs;
import org.bukkit.entity.Player;

public class SetSpawnCommand extends BaseCommand {

	@Command(name = "setspawn", permission = "hypractice.command.setspawn")
	@Override
	public void onCommand(CommandArgs commandArgs) {
		Player player = commandArgs.getPlayer();

		if (commandArgs.getArgs().length == 0) {
			HyPractice.get().getEssentials().setSpawnAndSave(player.getLocation());
			player.sendMessage(CC.GREEN + "You updated this world's spawn.");
			return;
		}

		String type = commandArgs.getArgs(0).toLowerCase();

		switch (type) {
			case "party": {
				HyPractice.get().getEssentials().setPartySpawnAndSave(player.getLocation());
				player.sendMessage(CC.GREEN + "You updated the party spawn.");
				break;
			}
			case "fps": {
				HyPractice.get().getEssentials().setFpsSpawnAndSave(player.getLocation());
				player.sendMessage(CC.GREEN + "You updated the fps (low graphics) spawn.");
				break;
			}
			default: {
				player.sendMessage(CC.RED + "Usage: /setspawn" + CC.GOLD + " <party/fps>");
				break;
			}
		}
	}
}
