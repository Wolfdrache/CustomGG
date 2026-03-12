package com.wolfdrache.customggbg.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.wolfdrache.customggbg.managers.GgReplaceManager;

public class OwnGgCommand implements CommandExecutor {
    private final GgReplaceManager ggReplaceManager;

    public OwnGgCommand(GgReplaceManager ggReplaceManager) {
        this.ggReplaceManager = ggReplaceManager;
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
        if (args.length == 0) {
            player.sendMessage(ChatColor.RED + "Usage: /owngg <message>");
            return true;
        }
        String message = String.join(" ", args);
        ggReplaceManager.replaceGg(player.getUniqueId(), message);
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', "Your custom GG message has been set to: " + message));
        return true;
    }
}