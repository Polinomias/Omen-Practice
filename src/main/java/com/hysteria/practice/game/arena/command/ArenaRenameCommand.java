package com.hysteria.practice.game.arena.command;

import com.hysteria.practice.HyPractice;
import com.hysteria.practice.game.arena.Arena;
import com.hysteria.practice.game.arena.impl.StandaloneArena;
import com.hysteria.practice.utilities.chat.CC;
import com.hysteria.practice.api.command.BaseCommand;
import com.hysteria.practice.api.command.Command;
import com.hysteria.practice.api.command.CommandArgs;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.io.IOException;

public class ArenaRenameCommand extends BaseCommand {

	@Command(name = "arena.rename", permission = "hypractice.arena.admin")
	@Override
	public void onCommand(CommandArgs commandArgs) {
		Player player = commandArgs.getPlayer();
		String[] args = commandArgs.getArgs();

		if (args.length != 2) {
			player.sendMessage(CC.CHAT_BAR);
			player.sendMessage(CC.translate("&cPlease usage: /arena rename (oldname) (newname)"));
			player.sendMessage(CC.CHAT_BAR);
			return;
		}

		Arena oldArena = Arena.getByName(args[0]);

		if (oldArena == null) {
			player.sendMessage(CC.translate("&cAn arena with that name could not be found."));
			return;
		}

		if (oldArena.isActive()) {
			player.sendMessage(CC.translate("&cYou cannot rename an arena while it is active."));
			return;
		}

		if (Arena.getByName(args[1]) != null) {
			player.sendMessage(CC.translate("&cAn arena named \"" + args[1] + "\" already exists."));
			return;
		}

		String oldName = oldArena.getName();
		oldArena.setName(args[1]);

		if (oldArena instanceof StandaloneArena) {
			StandaloneArena standaloneArena = (StandaloneArena) oldArena;
			standaloneArena.getDuplicates().forEach(duplicate -> duplicate.setName(args[1]));
		}

		oldArena.save();

		FileConfiguration configuration = HyPractice.get().getArenasConfig().getConfiguration();
		configuration.set("arenas." + oldName, null);

		try {
			configuration.save(HyPractice.get().getArenasConfig().getFile());
		} catch (IOException e) {
			e.printStackTrace();
		}

		HyPractice.get().getArenasConfig().reload();

		player.sendMessage(CC.CHAT_BAR);
		player.sendMessage(CC.translate("&7Renamed arena &6\"" + oldName + "\" &7to &6\"" + args[1] + "\""));
		player.sendMessage(CC.CHAT_BAR);
	}
}