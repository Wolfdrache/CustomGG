package com.wolfdrache.customggbg.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import java.util.UUID;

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
        UUID playerUUID = player.getUniqueId();

        if (args.length == 0){
            sender.sendMessage("Usage: /owngg <custom message>");
            return true;
        }

        String customMessage = String.join(" ", args);
        ggReplaceManager.replaceGg(playerUUID, customMessage);
        sender.sendMessage("Your custom GG message has been set to: " + ChatColor.translateAlternateColorCodes('&', customMessage));
        return true;
    }
}