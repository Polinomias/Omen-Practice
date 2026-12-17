package com.hysteria.practice.player.profile.meta.option.command;

import com.hysteria.practice.player.profile.Profile;
import com.hysteria.practice.api.command.BaseCommand;
import com.hysteria.practice.api.command.Command;
import com.hysteria.practice.api.command.CommandArgs;
import com.hysteria.practice.utilities.chat.CC;
import org.bukkit.entity.Player;

public class ToggleBlockhitCommand extends BaseCommand {

    @Command(name = "blockhit")
    @Override
    public void onCommand(CommandArgs commandArgs) {
        Player player = commandArgs.getPlayer();
        Profile profile = Profile.get(player.getUniqueId());
        profile.getOptions().blockhitNotifier(!profile.getOptions().blockhitNotifier());

        player.sendMessage(profile.getOptions().blockhitNotifier()
                ? CC.translate("&aBlockhit notifications enabled.")
                : CC.translate("&cBlockhit notifications disabled."));
    }
}