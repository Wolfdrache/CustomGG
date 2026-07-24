package com.wolfdrache.customggbg.commands.AdminSubCommands;

import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.wolfdrache.customggbg.model.OptionGuiMode;
import com.wolfdrache.customggbg.ui.OptionsGui;

public class EditSubCommand {
    private final OptionsGui optionsGui;

    public EditSubCommand(OptionsGui optionsGui) {
        this.optionsGui = optionsGui;
    }

    public boolean execute(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }
        if (!sender.hasPermission("customggbg.editoption")) {
            sender.sendMessage("Du hast keine Berechtigung diesen Command zu nutzen.");
            return true;
        }
        if (args.length != 1) {
            sendWrongCommandUsage(sender);
            return true;
        }

        String mode = args[0].toLowerCase();
        if ("gg".equals(mode)) {
            optionsGui.open(player, OptionGuiMode.EditGG, 1);
            return true;
        }
        if ("bg".equals(mode)) {
            optionsGui.open(player, OptionGuiMode.EditBG, 1);
            return true;
        }

        sendWrongCommandUsage(sender);
        return true;
    }

    public List<String> getTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) return List.of();

        return List.of("gg", "bg").stream()
            .filter(opt -> opt.startsWith(args[0].toLowerCase()))
            .toList();
    }

    private void sendWrongCommandUsage(CommandSender sender) {
        sender.sendMessage("Nutzung: /ggadmin editoption <gg|bg>");
    }
}
