package com.hysteria.practice.game.kit.command;

import com.hysteria.practice.HyPractice;
import com.hysteria.practice.game.kit.Kit;
import com.hysteria.practice.utilities.chat.CC;
import com.hysteria.practice.api.command.BaseCommand;
import com.hysteria.practice.api.command.Command;
import com.hysteria.practice.api.command.CommandArgs;
import org.bukkit.entity.Player;

public class KitStatusCommand extends BaseCommand {

	@Command(name = "kit.status", permission = "hypractice.kit.admin")
	@Override
	public void onCommand(CommandArgs commandArgs) {
		Player player = commandArgs.getPlayer();
		String[] args = commandArgs.getArgs();

		if (args.length == 0) {
			player.sendMessage(CC.RED + "Please usage: /kit status (kit)");
			return;
		}

		Kit kit = HyPractice.get().getKitRepository().getKitByName(args[0]);
		if (kit == null) {
			player.sendMessage(CC.RED + "A kit with that name does not exist.");
			return;
		}
		player.sendMessage(CC.CHAT_BAR);
		player.sendMessage(CC.translate("&6&lKits Status &7(" + (kit.isEnabled() ? "&a" : "&6") + kit.getName() + "&7)"));
		player.sendMessage(CC.CHAT_BAR);
		player.sendMessage(CC.translate(" &7▢ &6Ranked&f: " + (kit.getGameRules().isRanked() ? "&a\u2713" : "&6\u2717")));
		player.sendMessage(CC.translate(" &7▢ &6Category&f: &f" + kit.getCategory().getDisplayName()));
		player.sendMessage(CC.translate(" &7▢ &6Build&f: " + (kit.getGameRules().isBuild() ? "&a\u2713" : "&6\u2717")));
		player.sendMessage(CC.translate(" &7▢ &6Spleef&f: " + (kit.getGameRules().isSpleef() ? "&a\u2713" : "&6\u2717")));
		player.sendMessage(CC.translate(" &7▢ &6Sumo&f: " + (kit.getGameRules().isSumo() ? "&a\u2713" : "&6\u2717")));
		player.sendMessage(CC.translate(" &7▢ &6Soup&f: " + (kit.getGameRules().isSoup() ? "&a\u2713" : "&6\u2717")));
		player.sendMessage(CC.translate(" &7▢ &6Parkour&f: " + (kit.getGameRules().isParkour() ? "&a\u2713" : "&6\u2717")));
		player.sendMessage(CC.translate(" &7▢ &6HCF&f: " + (kit.getGameRules().isHcf() ? "&a\u2713" : "&6\u2717")));
		player.sendMessage(CC.translate(" &7▢ &6HCFTrap&f: " + (kit.getGameRules().isHcftrap() ? "&a\u2713" : "&6\u2717")));
		player.sendMessage(CC.translate(" &7▢ &6Battle Rush&f: " + (kit.getGameRules().isBattlerush() ? "&a\u2713" : "&6\u2717")));
		player.sendMessage(CC.translate(" &7▢ &6Bridge&f: " + (kit.getGameRules().isBridge() ? "&a\u2713" : "&6\u2717")));
		player.sendMessage(CC.translate(" &7▢ &6Lives&f: " + (kit.getGameRules().isLives() ? "&a\u2713" : "&6\u2717")));
		player.sendMessage(CC.translate(" &7▢ &6BedFight&f: " + (kit.getGameRules().isBedFight() ? "&a\u2713" : "&6\u2717")));
		player.sendMessage(CC.translate(" &7▢ &6Health Regeneration&f: " + (kit.getGameRules().isHealthRegeneration() ? "&a\u2713" : "&6\u2717")));
		player.sendMessage(CC.translate(" &7▢ &6NoFall Damage&f: " + (kit.getGameRules().isNofalldamage() ? "&a\u2713" : "&6\u2717")));
		player.sendMessage(CC.translate(" &7▢ &6No Damage&f: " + (kit.getGameRules().isNodamage() ? "&a\u2713" : "&6\u2717")));
		player.sendMessage(CC.translate(" &7▢ &6Anti Food&f: " + (kit.getGameRules().isAntiFood() ? "&a\u2713" : "&6\u2717")));
		player.sendMessage(CC.translate(" &7▢ &6Show Health&f: " + (kit.getGameRules().isShowHealth() ? "&a\u2713" : "&6\u2717")));
		player.sendMessage(CC.translate(" &7▢ &6BotFight&f: " + (kit.getGameRules().isBot() ? "&a\u2713" : "&6\u2717")));
		player.sendMessage(CC.translate(" &7▢ &6Hit Delay&f: " + kit.getGameRules().getHitDelay()));
		player.sendMessage(CC.translate(" &7▢ &6KB Profile&f: " + kit.getGameRules().getKbProfile()));
		player.sendMessage(CC.CHAT_BAR);
	}
}
