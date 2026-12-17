package com.hysteria.practice.game.kit.command;

import com.hysteria.practice.utilities.chat.CC;
import com.hysteria.practice.api.command.BaseCommand;
import com.hysteria.practice.api.command.Command;
import com.hysteria.practice.api.command.CommandArgs;
import org.bukkit.entity.Player;

public class KitRulesCommand extends BaseCommand {

	@Command(name = "kit.rules", permission = "hypractice.kit.admin")
	@Override
	public void onCommand(CommandArgs commandArgs) {
		Player player = commandArgs.getPlayer();

		player.sendMessage(CC.CHAT_BAR);
		player.sendMessage(CC.translate("&6&lKit Rules"));
		player.sendMessage(CC.translate(""));
		player.sendMessage(CC.translate("&6Settings:"));
		player.sendMessage(CC.translate(" &7- &6Health Regeneration &7(true/false)"));
		player.sendMessage(CC.translate(" &7- &6NoFall Damage &7(true/false)"));
		player.sendMessage(CC.translate(" &7- &6Effects &7(add/remove/list)"));
		player.sendMessage(CC.translate(" &7- &6AntiFood &7(true/false)"));
		player.sendMessage(CC.translate(" &7- &6Showhealth &7(true/false)"));
		player.sendMessage(CC.translate(" &7- &6AntiFood &7(true/false)"));
		player.sendMessage(CC.translate(" &7- &6Editoritems &7(blank)"));
		player.sendMessage(CC.translate(" &7- &6KBProfile &7(profile)"));
		player.sendMessage(CC.translate(" &7- &6Ranked &7(true/false)"));
		player.sendMessage(CC.translate(" &7- &6Hitdelay &7(int)"));
		player.sendMessage(CC.translate(" &7- &6AllowPotionFill &7(int)"));
		player.sendMessage(CC.translate(""));
		player.sendMessage(CC.translate("&6Gamemodes:"));
		player.sendMessage(CC.translate(" &7- &6Bridge &7(true/false)"));
		player.sendMessage(CC.translate(" &7- &6BedFight &7(true/false)"));
		player.sendMessage(CC.translate(" &7- &6Libes &7(true/false)"));
		player.sendMessage(CC.translate(" &7- &6Spleef &7(true/false)"));
		player.sendMessage(CC.translate(" &7- &6Soup &7(true/false)"));
		player.sendMessage(CC.translate(" &7- &6Build &7(true/false)"));
		player.sendMessage(CC.translate(" &7- &6Sumo &7(true/false)"));
		player.sendMessage(CC.translate(" &7- &6HCF &7(true/false)"));
		player.sendMessage(CC.CHAT_BAR);
	}
}
