package com.hysteria.practice.player.profile.meta.option.command;

import com.hysteria.practice.HyPractice;
import com.hysteria.practice.player.profile.Profile;
import com.hysteria.practice.api.command.BaseCommand;
import com.hysteria.practice.api.command.Command;
import com.hysteria.practice.api.command.CommandArgs;
import com.hysteria.practice.utilities.chat.CC;
import org.bukkit.entity.Player;

public class ToggleFpsCommand extends BaseCommand {

	@Command(name = "togglefps", aliases = {"tfps", "bajagama"})
	@Override
	public void onCommand(CommandArgs commandArgs) {
		Player player = commandArgs.getPlayer();
		Profile profile = Profile.get(player.getUniqueId());
		profile.getOptions().fpsMode(!profile.getOptions().fpsMode());

		if (profile.getOptions().fpsMode()) {
			player.sendMessage(CC.translate("&aYou have enabled the low graphics / fps mode!"));
		} else {
			player.sendMessage(CC.translate("&cYou have disabled the low graphics / fps mode!"));
		}

		HyPractice.get().getEssentials().teleportToSpawn(player);
	}
}