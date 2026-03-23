package com.wolfdrache.customggbg.commands;

import com.wolfdrache.customggbg.ui.OptionsGui;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class GgCommand implements CommandExecutor {

    private final OptionsGui optionsGui;

    public GgCommand(OptionsGui optionsGui) {
        this.optionsGui = optionsGui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            optionsGui.open(player, true);
            return true;
        }
        return true;
    }
}
