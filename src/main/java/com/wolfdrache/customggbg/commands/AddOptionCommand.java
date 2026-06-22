package com.wolfdrache.customggbg.commands;

import com.wolfdrache.customggbg.ui.OwnMessageGui;
import com.wolfdrache.customggbg.managers.FileManager;
import com.wolfdrache.customggbg.model.OwnMsgGuiMode;
import com.wolfdrache.customggbg.model.ReplaceTextModel;

import java.util.List;
import java.util.Map;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

public class AddOptionCommand implements TabExecutor {

    private final OwnMessageGui ownMessageGui;
    private final FileManager fileManager;
    private static final Map<String, OwnMsgGuiMode> validModes = Map.of(
        "gg", OwnMsgGuiMode.AddGG,
        "bg", OwnMsgGuiMode.AddBG,
        "specialgg", OwnMsgGuiMode.AddSpecialGG,
        "specialbg", OwnMsgGuiMode.AddSpecialBG
    );

    public AddOptionCommand(OwnMessageGui ownMessageGui, FileManager fileManager) {
        this.ownMessageGui = ownMessageGui;
        this.fileManager = fileManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args){
        if (!(sender instanceof Player)){
            sender.sendMessage("This command can only be used by players.");
            return true;
        }
        if (!sender.hasPermission("customggbg.addoption")) {
            sender.sendMessage("Du hast keine Berechtigung diesen Command zu nutzen.");
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage("Nutzung: /addoption [option] [Nachricht]");
            sender.sendMessage("Optionen: gg, bg, specialgg, specialbg");
            return true;
        }
        String option = args[0].toLowerCase();
        
        if (!validModes.containsKey(option)) {
            sender.sendMessage("Ungültige Option. Gültige Optionen sind: gg, bg, specialgg, specialbg");
            return true;
        }

        if (args.length == 1) {
            ownMessageGui.open((Player) sender, "neues " + option, validModes.get(option));
            return true;
        }

        String message = String.join(" ", args).substring(option.length()).trim();

        boolean isGg = option.contains("gg");
        boolean isSpecial = option.contains("special");
        String coloredMessage = ChatColor.translateAlternateColorCodes('&', message);
        if(fileManager.addOption(new ReplaceTextModel(message, isGg, isSpecial))) {
            sender.sendMessage("Neues '" + option + "' mit der Nachricht '" + coloredMessage + "§f' wurde hinzugefügt.");
        } else {
            sender.sendMessage(coloredMessage + "§f konnte nicht als neues " + option + " hinzugefügt werden.");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return validModes.keySet().stream()
                .filter(opt -> opt.startsWith(args[0].toLowerCase()))
                .toList();
    }
}
