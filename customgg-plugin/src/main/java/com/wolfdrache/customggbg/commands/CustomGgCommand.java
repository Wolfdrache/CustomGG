package com.wolfdrache.customggbg.commands;

import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import com.wolfdrache.customggbg.ui.MenuGui;

public class CustomGgCommand implements TabExecutor {
    private final MenuGui menuGui;

    public CustomGgCommand(MenuGui menuGui) {
        this.menuGui = menuGui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        menuGui.open(player);
        
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return List.of();
    }
    
}
