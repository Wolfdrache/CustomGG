package com.wolfdrache.customggbg.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.wolfdrache.customggbg.ui.OwnBgGui;

public class OwnBgCommand implements CommandExecutor {
    private final OwnBgGui ownBgGui;

    public OwnBgCommand(OwnBgGui ownBgGui) {
        this.ownBgGui = ownBgGui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args){
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        Player player = (Player) sender;
        
        if (!player.hasPermission("customggbg.ownggbg")) {
        player.sendMessage(ChatColor.RED + "You don't have permission to use this command.");
        return true;
    }

        if (args.length == 0){
            ownBgGui.open(player);
            return true;
        }
        return false;

    }
}