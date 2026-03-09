package com.wolfdrache.customggbg.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import com.wolfdrache.customggbg.ui.OwnGgGui;

public class AnvilGgCommand implements CommandExecutor {

    private final OwnGgGui ownGgGui;

    public AnvilGgCommand(OwnGgGui ownGgGui) {
        this.ownGgGui = ownGgGui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            ownGgGui.open(player);
            return true;
        }
        sender.sendMessage("Only players can use this command.");
        return false;
    }
}