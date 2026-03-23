package com.wolfdrache.customggbg.commands;

import com.wolfdrache.customggbg.managers.GgReplaceManager;
import com.wolfdrache.customggbg.ui.OwnGgGui;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class OwnGgCommand implements CommandExecutor {
    private final GgReplaceManager ggReplaceManager;
    private final OwnGgGui ownGgGui;

    public OwnGgCommand(GgReplaceManager ggReplaceManager, OwnGgGui ownGgGui) {
        this.ggReplaceManager = ggReplaceManager;
        this.ownGgGui = ownGgGui;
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
            ownGgGui.open(player, "&a&lGG");
            return true;
        }

        String message = String.join(" ", args);
        ggReplaceManager.setReplace(player.getUniqueId(), message, true);
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', "Your custom GG message has been set to: " + message));
        return true;
    }
}