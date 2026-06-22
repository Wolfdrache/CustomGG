package com.wolfdrache.customggbg.commands;

import com.wolfdrache.customggbg.managers.GgReplaceManager;
import com.wolfdrache.customggbg.model.OwnMsgGuiMode;
import com.wolfdrache.customggbg.ui.OwnMessageGui;

import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

public class OwnGgCommand implements TabExecutor {
    private final GgReplaceManager ggReplaceManager;
    private final OwnMessageGui ownMessageGui;

    public OwnGgCommand(GgReplaceManager ggReplaceManager, OwnMessageGui ownMessageGui) {
        this.ggReplaceManager = ggReplaceManager;
        this.ownMessageGui = ownMessageGui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args){
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        if (!player.hasPermission("customggbg.ownggbg")) {
            player.sendMessage(ChatColor.RED + "Du hast keine Berechtigung diesen Command zu nutzen.");
            return true;
        }
        if (args.length == 0) {
            ownMessageGui.open(player, "&a&lGG", OwnMsgGuiMode.GG);
            return true;
        }

        String message = String.join(" ", args);
        ggReplaceManager.setReplace(player, message, true);
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', "Deine GG Nachricht wurde gesetzt auf: " + message));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return List.of();
    }
}