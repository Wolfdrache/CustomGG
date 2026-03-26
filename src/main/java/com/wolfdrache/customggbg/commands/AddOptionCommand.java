package com.wolfdrache.customggbg.commands;

import com.wolfdrache.customggbg.ui.OwnMessageGui;
import com.wolfdrache.customggbg.managers.FileManager;

import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

public class AddOptionCommand implements TabExecutor {

    private final OwnMessageGui ownMessageGui;
    private final FileManager fileManager;
    private static final List<String> VALID_OPTIONS = List.of("gg", "bg", "specialgg", "specialbg");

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
            sender.sendMessage("You don't have permission to use this command.");
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage("Usage: /addoption [option] [message]");
            sender.sendMessage("Options: gg, bg, specialgg, specialbg");
            return true;
        }
        String option = args[0].toLowerCase();
        
        if (!VALID_OPTIONS.contains(option)) {
            sender.sendMessage("Invalid option. Valid options are: gg, bg, specialgg, specialbg");
            return true;
        }

        if (args.length == 1) {
            ownMessageGui.open((Player) sender, "add " + option, VALID_OPTIONS.indexOf(option) + 2);
            return true;
        }

        String message = String.join(" ", args).substring(option.length()).trim();

        boolean isGg = option.contains("gg");
        boolean isSpecial = option.contains("special");
        fileManager.addOption(message, isGg, isSpecial);

        sender.sendMessage("Option '" + option + "' with message '" + message + "' has been added.");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return VALID_OPTIONS.stream()
                .filter(opt -> opt.startsWith(args[0].toLowerCase()))
                .toList();
    }
}
