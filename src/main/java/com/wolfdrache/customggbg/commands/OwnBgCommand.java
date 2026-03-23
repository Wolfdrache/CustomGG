package com.wolfdrache.customggbg.commands;

import com.wolfdrache.customggbg.managers.GgReplaceManager;
import com.wolfdrache.customggbg.ui.OwnBgGui;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class OwnBgCommand implements CommandExecutor {
    private final GgReplaceManager ggReplaceManager;
    private final OwnBgGui ownBgGui;

    public OwnBgCommand(GgReplaceManager ggReplaceManager, OwnBgGui ownBgGui) {
        this.ggReplaceManager = ggReplaceManager;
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

        if (args.length == 0) {
            ownBgGui.open(player, "&c&lBG");
            return true;
        }

        String message = String.join(" ", args);
        ggReplaceManager.setReplace(player.getUniqueId(), message, false);
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', "Your custom BG message has been set to: " + message));
        return true;
    }
}