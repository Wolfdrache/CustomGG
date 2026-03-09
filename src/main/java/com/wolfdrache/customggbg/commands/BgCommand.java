package com.wolfdrache.customggbg.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.wolfdrache.customggbg.ui.BgOptionsGui;

public class BgCommand implements CommandExecutor {

    private final BgOptionsGui bgOptionsGui;

    public BgCommand(BgOptionsGui bgOptionsGui) {
        this.bgOptionsGui = bgOptionsGui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            bgOptionsGui.open(player);
            return true;
        }
        return true;
    }
}
