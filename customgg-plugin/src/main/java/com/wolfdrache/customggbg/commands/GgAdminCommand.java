package com.wolfdrache.customggbg.commands;

import java.util.Arrays;
import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

import com.wolfdrache.customggbg.commands.AdminSubCommands.AddOptionCommand;
import com.wolfdrache.customggbg.commands.AdminSubCommands.EditSubCommand;
import com.wolfdrache.customggbg.commands.AdminSubCommands.RenameOptionCommand;
import com.wolfdrache.customggbg.managers.FileManager;
import com.wolfdrache.customggbg.managers.GgReplaceManager;
import com.wolfdrache.customggbg.ui.OptionsGui;
import com.wolfdrache.customggbg.ui.OwnMessageGui;

public class GgAdminCommand implements TabExecutor {
    private final AddOptionCommand addOptionCommand;
    private final RenameOptionCommand renameOptionCommand;
    private final EditSubCommand editSubCommand;

    public GgAdminCommand(FileManager fileManager, GgReplaceManager ggReplaceManager, OwnMessageGui ownMessageGui, OptionsGui optionsGui) {
        this.addOptionCommand = new AddOptionCommand(ownMessageGui, fileManager);
        this.renameOptionCommand = new RenameOptionCommand(ggReplaceManager, fileManager);
        this.editSubCommand = new EditSubCommand(optionsGui);
    }
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendCommandUsage(sender, label);
            return true;
        }

        String subCommand = args[0].toLowerCase();
        String[] subCommandArgs = Arrays.copyOfRange(args, 1, args.length);

        return switch (subCommand) {
            case "addoption", "add" -> addOptionCommand.execute(sender, command, label, subCommandArgs);
            case "renameoption", "rename" -> renameOptionCommand.execute(sender, command, label, subCommandArgs);
            case "editoption", "edit" -> editSubCommand.execute(sender, command, label, subCommandArgs);
            default -> {
                sendCommandUsage(sender, label);
                yield true;
            }
        };
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("addoption", "add", "renameoption", "rename", "editoption", "edit").stream()
                .filter(opt -> opt.startsWith(args[0].toLowerCase()))
                .toList();
        }

        if (args.length > 1) {
            String subCommand = args[0].toLowerCase();
            String[] subCommandArgs = Arrays.copyOfRange(args, 1, args.length);

            return switch (subCommand) {
                case "addoption", "add" -> addOptionCommand.getTabComplete(sender, command, alias, subCommandArgs);
                case "renameoption", "rename" -> renameOptionCommand.getTabComplete(sender, command, alias, subCommandArgs);
                case "editoption", "edit" -> editSubCommand.getTabComplete(sender, command, alias, subCommandArgs);
                default -> List.of();
            };
        }

        return List.of();
    }

    private void sendCommandUsage(CommandSender sender, String label) {
        sender.sendMessage("Nutzung: /" + label + " <addoption|renameoption|editoption> [...]");
        sender.sendMessage("Beispiel: /" + label + " editoption <gg|bg>");
    }
}
