package com.hysteria.practice.game.bridge.command;

import com.hysteria.practice.api.command.BaseCommand;
import com.hysteria.practice.api.command.Command;
import com.hysteria.practice.api.command.CommandArgs;
import com.hysteria.practice.utilities.chat.CC;
import org.bukkit.command.CommandSender;

public class BridgeCommand extends BaseCommand {

	public BridgeCommand() {
		super();
		new BridgeSetSpawnerCagesCommand();
		new BridgeSetMinimumHighCommand();
		new BridgeSetMaximumHighCommand();
		new BridgeSetVoidCommand();
		new BridgeSetBaseCommand();
		new BridgeSetMiddleCommand();
	}

	@Command(name = "bridge", permission = "hypractice.arena.admin", inGameOnly = false)
	@Override
	public void onCommand(CommandArgs commandArgs) {
		CommandSender sender = commandArgs.getSender();

		sender.sendMessage(CC.CHAT_BAR);
		sender.sendMessage(CC.translate("&c&lBridge Help &7(Page 1/1)"));
		sender.sendMessage(CC.translate(" &f<> &7= &fRequired &7| &f [] &7= &fOptional"));
		sender.sendMessage(CC.translate("&c"));
		sender.sendMessage(CC.translate(" &f/bridge setspawnercages &7<&fred/blue&8> &8- &7Celdas de aparici\u00f3n (aplica a todas las arenas de bridge)"));
		sender.sendMessage(CC.translate(" &f/bridge setminimumhigh &7<&farena&8> &7<&flevel&8> &8- &7Altura m\u00ednima de construcci\u00f3n"));
		sender.sendMessage(CC.translate(" &f/bridge setmaximumhigh &7<&farena&8> &7<&flevel&8> &8- &7Altura m\u00e1xima de construcci\u00f3n"));
		sender.sendMessage(CC.translate(" &f/bridge setvoid &7<&farena&8> &7<&flevel&8> &8- &7Nivel del vac\u00edo (void)"));
		sender.sendMessage(CC.translate(" &f/bridge setbase &7<&farena&8> &7<&fred/blue&8> &8- &7Base donde no se puede construir"));
		sender.sendMessage(CC.translate(" &f/bridge setmiddle &7<&farena&8> &8- &7Zona central donde se puede construir"));
		sender.sendMessage(CC.translate("&c"));
		sender.sendMessage(CC.translate("&cTo view other pages, use '&f/bridge help <page#>&c'."));
		sender.sendMessage(CC.CHAT_BAR);
	}
}