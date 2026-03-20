package com.wolfdrache.customggbg.commands;

import com.wolfdrache.customggbg.ui.GgOptionsGui;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class GgCommand implements CommandExecutor {

    private final GgOptionsGui ggOptionsGui;

    public GgCommand(GgOptionsGui ggOptionsGui) {
        this.ggOptionsGui = ggOptionsGui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            ggOptionsGui.open(player);
            return true;
        }
        return true;
    }
}
