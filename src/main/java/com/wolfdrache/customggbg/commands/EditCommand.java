package com.wolfdrache.customggbg.commands;

import java.util.List;
import java.util.Map;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import com.wolfdrache.customggbg.model.OptionGuiMode;
import com.wolfdrache.customggbg.ui.OptionsGui;

public class EditCommand implements TabExecutor {
    private final OptionsGui optionsGui;

    private final Map<String, OptionGuiMode> validModes = Map.of(
        "gg", OptionGuiMode.EditGG,
        "bg", OptionGuiMode.EditBG
    );

    public EditCommand(OptionsGui optionsGui) {
        this.optionsGui = optionsGui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if(!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }
        if (!sender.hasPermission("customggbg.editoption")) {
            sender.sendMessage("You don't have permission to use this command.");
            return true;
        }
        if (args.length == 0 || args.length > 1) {
            sender.sendMessage("Usage: /editoption [option]");
            sender.sendMessage("Options: gg, bg, specialgg, specialbg");
            return true;
        }
        String option = args[0].toLowerCase();
        if (!validModes.containsKey(option)) {
            sender.sendMessage("Invalid option. Valid options are: gg, bg");
            return true;
        }
        OptionGuiMode mode = validModes.get(option);
        optionsGui.open(player, mode, 1);
        return true;
    }


    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return validModes.keySet().stream()
                .filter(opt -> opt.startsWith(args[0].toLowerCase()))
                .toList();
    }
}
