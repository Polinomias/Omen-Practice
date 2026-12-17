package com.hysteria.practice.game.bridge.command;

import com.hysteria.practice.game.arena.Arena;
import com.hysteria.practice.game.arena.cuboid.Cuboid;
import com.hysteria.practice.game.arena.impl.StandaloneArena;
import com.hysteria.practice.game.arena.selection.Selection;
import com.hysteria.practice.utilities.chat.CC;
import com.hysteria.practice.api.command.BaseCommand;
import com.hysteria.practice.api.command.Command;
import com.hysteria.practice.api.command.CommandArgs;
import org.bukkit.entity.Player;

public class BridgeSetMiddleCommand extends BaseCommand {

	@Command(name = "bridge.setmiddle", permission = "hypractice.arena.admin")
	@Override
	public void onCommand(CommandArgs commandArgs) {
		Player player = commandArgs.getPlayer();
		String[] args = commandArgs.getArgs();

		if (args.length == 0) {
			player.sendMessage(CC.CHAT_BAR);
			player.sendMessage(CC.translate("&cPlease usage: /bridge setmiddle (arena)"));
			player.sendMessage(CC.CHAT_BAR);
			return;
		}

		Arena arena = Arena.getByName(args[0]);
		if (arena == null || !(arena instanceof StandaloneArena)) {
			player.sendMessage(CC.CHAT_BAR);
			player.sendMessage(CC.RED + "Only a standalone arena allows this.");
			player.sendMessage(CC.CHAT_BAR);
			return;
		}

		Selection selection = Selection.createOrGetSelection(player);
		if (!selection.isFullObject()) {
			player.sendMessage(CC.CHAT_BAR);
			player.sendMessage(CC.RED + "Your selection is incomplete.");
			player.sendMessage(CC.CHAT_BAR);
			return;
		}

		StandaloneArena standaloneArena = (StandaloneArena) arena;
		standaloneArena.setMiddle(new Cuboid(selection.getPoint1(), selection.getPoint2()));

		standaloneArena.save();

		player.sendMessage(CC.CHAT_BAR);
		player.sendMessage(CC.translate("&7Set the middle zone for arena &6\"" + arena.getName() + "\""));
		player.sendMessage(CC.CHAT_BAR);
	}
}