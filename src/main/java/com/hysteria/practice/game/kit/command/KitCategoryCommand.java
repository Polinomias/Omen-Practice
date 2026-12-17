package com.hysteria.practice.game.kit.command;

import com.hysteria.practice.HyPractice;
import com.hysteria.practice.game.kit.Kit;
import com.hysteria.practice.game.kit.KitCategory;
import com.hysteria.practice.utilities.chat.CC;
import com.hysteria.practice.api.command.BaseCommand;
import com.hysteria.practice.api.command.Command;
import com.hysteria.practice.api.command.CommandArgs;
import org.bukkit.entity.Player;

public class KitCategoryCommand extends BaseCommand {

    @Command(name = "kit.category", permission = "hypractice.kit.admin", inGameOnly = false)
    @Override
    public void onCommand(CommandArgs commandArgs) {
        Player player = commandArgs.getPlayer();
        String[] args = commandArgs.getArgs();

        if (args.length < 2) {
            player.sendMessage(CC.RED + "Usage: /kit category <kit> <category>");
            player.sendMessage(CC.RED + "Categories: COMPETITIVE, UHC, BEDWARS, ARCADE, NONE");
            return;
        }

        Kit kit = HyPractice.get().getKitRepository().getKitByName(args[0]);
        if (kit == null) {
            player.sendMessage(CC.RED + "Kit '" + args[0] + "' not found.");
            return;
        }

        KitCategory category = KitCategory.fromString(args[1]);
        if (category == null) {
            player.sendMessage(CC.RED + "Invalid category: " + args[1]);
            player.sendMessage(CC.RED + "Categories: COMPETITIVE, UHC, BEDWARS, ARCADE, NONE");
            return;
        }

        kit.setCategory(category);
        HyPractice.get().getKitRepository().saveKit(kit);
        player.sendMessage(CC.GREEN + "Kit '" + kit.getName() + "' category set to " + category.getDisplayName() + ".");
    }
}
