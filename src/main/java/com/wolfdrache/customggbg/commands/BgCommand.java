package com.wolfdrache.customggbg.commands;

import com.wolfdrache.customggbg.model.OptionGuiMode;
import com.wolfdrache.customggbg.ui.OptionsGui;

import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

public class BgCommand implements TabExecutor {

    private final OptionsGui optionsGui;

    public BgCommand(OptionsGui optionsGui) {
        this.optionsGui = optionsGui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if (args.length == 0) {
            optionsGui.open(player, OptionGuiMode.BG, 1);
            return true;
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return List.of();
    }
}
