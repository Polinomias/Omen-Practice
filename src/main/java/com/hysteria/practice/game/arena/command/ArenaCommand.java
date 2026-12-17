package com.hysteria.practice.game.arena.command;

import com.hysteria.practice.api.command.BaseCommand;
import com.hysteria.practice.api.command.Command;
import com.hysteria.practice.api.command.CommandArgs;
import com.hysteria.practice.utilities.chat.CC;
import org.bukkit.command.CommandSender;


public class ArenaCommand extends BaseCommand {

    public ArenaCommand() {
        super();
        new ArenaAddKitCommand();
        new ArenaCreateCommand();
        new ArenaDeleteCommand();
        new ArenaGenerateCommand();
        new ArenaGenHelperCommand();
        new ArenaRemoveKitCommand();
        new ArenaSaveCommand();
        new ArenaManageCommand();
        new ArenaSelectionCommand();
        new ArenaSetSpawnCommand();
        new ArenaStatusCommand();
        new ArenaSetAuthorCommand();
        new ArenaTeleportCommand();
        new ArenaSetIconCommand();
        new ArenaRenameCommand();
        new ArenaSetVoidCommand();
    }

    @Command(name = "arena", permission = "hypractice.arena.admin", inGameOnly = false)
    @Override
    public void onCommand(CommandArgs commandArgs) {
        CommandSender sender = commandArgs.getSender();

        sender.sendMessage(CC.CHAT_BAR);
        sender.sendMessage(CC.translate("&c&lArena Help &7(Page 1/1)"));
        sender.sendMessage(CC.translate(" &f<> &7= &fRequired &7| &f [] &7= &fOptional"));
        sender.sendMessage(CC.translate("&f"));
        sender.sendMessage(CC.translate(" &f/arena create &7<&farena&8> &7<&fSHARED/STANDALONE&8> &8- &7Crea una arena"));
        sender.sendMessage(CC.translate(" &f/arena setspawn &7<&farena&8> &7<&fa/b/[red/blue]&8> &8- &7Establece los spawns de una arena"));
        sender.sendMessage(CC.translate(" &f/arena setauthor &7<&farena&8> &7<&fauthor&8> &8- &7Establece el autor de una arena"));
        sender.sendMessage(CC.translate(" &f/arena removekit &7<&farena&8> &7<&fkit&8> &8- &7Elimina un kit de una arena"));
        sender.sendMessage(CC.translate(" &f/arena addkit &7<&farena&8> &7<&fkit&8> &8- &7A\u00f1ade un kit a una arena"));
        sender.sendMessage(CC.translate(" &f/arena teleport &7<&farena&8> &8- &7Teletransporta a una arena"));
        sender.sendMessage(CC.translate(" &f/arena seticon &7<&farena&8> &8- &7Establece el icono de una arena"));
        sender.sendMessage(CC.translate(" &f/arena rename &7<&foldname&8> &7<&fnewname&8> &8- &7Renombra una arena"));
        sender.sendMessage(CC.translate(" &f/arena setvoid &7<&farena&8> &7<&fy-level&8> &8- &7Establece el nivel del vac\u00edo"));
        sender.sendMessage(CC.translate(" &f/arena status &7<&farena&8> &8- &7Ve el estado de las arenas"));
        sender.sendMessage(CC.translate(" &f/arena delete &7<&farena&8> &8- &7Elimina una arena"));
        sender.sendMessage(CC.translate(" &f/arena manage &8- &7Abre un gui para gestionar arenas"));
        sender.sendMessage(CC.translate(" &f/arena wand &8- &7Obtener la herramienta de selecci\u00f3n"));
        sender.sendMessage(CC.translate(" &f/arenas &8- &7Lista todas las arenas"));
        sender.sendMessage(CC.translate(" &f/bridge &8- &7Configuraci\u00f3n de las arenas de bridge"));
        sender.sendMessage(CC.translate(" &f/arena generate &7<&farena&8> &8- &7Genera una arena"));
        sender.sendMessage(CC.translate(" &f/arena genhelper &7<&farena&8> &8- &7Abre un gui para generar una arena"));
        sender.sendMessage(CC.translate(" &f/arena save &8- &7Guarda una arena"));
        sender.sendMessage(CC.translate("&f "));        
        sender.sendMessage(CC.translate("&cTo view other pages, use '&f/arena help <page#>&c'."));
        sender.sendMessage(CC.CHAT_BAR);
    }
}
