package com.hysteria.practice.game.bridge.command;

import com.hysteria.practice.game.arena.cuboid.Cuboid;
import com.hysteria.practice.game.arena.selection.Selection;
import com.hysteria.practice.game.bridge.BridgeTemplate;
import com.hysteria.practice.utilities.chat.CC;
import com.hysteria.practice.api.command.BaseCommand;
import com.hysteria.practice.api.command.Command;
import com.hysteria.practice.api.command.CommandArgs;
import org.bukkit.entity.Player;

public class BridgeSetSpawnerCagesCommand extends BaseCommand {

	@Command(name = "bridge.setspawnercages", permission = "hypractice.arena.admin")
	@Override
	public void onCommand(CommandArgs commandArgs) {
		Player player = commandArgs.getPlayer();
		String[] args = commandArgs.getArgs();

		if (args.length == 0) {
			player.sendMessage(CC.CHAT_BAR);
			player.sendMessage(CC.translate("&cPlease usage: /bridge setspawnercages (red/blue)"));
			player.sendMessage(CC.CHAT_BAR);
			return;
		}

		String pos = args[0];
		if (!pos.equalsIgnoreCase("red") && !pos.equalsIgnoreCase("blue")) {
			player.sendMessage(CC.CHAT_BAR);
			player.sendMessage(CC.translate("&cPlease usage: /bridge setspawnercages (red/blue)"));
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

		Cuboid cuboid = new Cuboid(selection.getPoint1(), selection.getPoint2());
		BridgeTemplate.setTemplate(pos, cuboid);

		int w = cuboid.getUpperX() - cuboid.getLowerX() + 1;
		int h = cuboid.getUpperY() - cuboid.getLowerY() + 1;
		int d = cuboid.getUpperZ() - cuboid.getLowerZ() + 1;

		player.sendMessage(CC.CHAT_BAR);
		player.sendMessage(CC.translate("&7Set the &6" + pos + " &7cage template (&6" + w + "x" + h + "x" + d + "&7). It will be copied to the spawn of every bridge arena."));
		player.sendMessage(CC.CHAT_BAR);
	}
}