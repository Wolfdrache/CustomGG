package com.example.customggbg.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import java.util.UUID;

import com.example.customggbg.managers.GgReplaceManager;
import com.example.customggbg.ui.GgOptionsGui;

public class GgCommand implements CommandExecutor {

    private final GgReplaceManager ggReplaceManager;
    private final GgOptionsGui ggOptionsGui;

    public GgCommand(GgReplaceManager ggReplaceManager, GgOptionsGui ggOptionsGui) {
        this.ggReplaceManager = ggReplaceManager;
        this.ggOptionsGui = ggOptionsGui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        Player player = (Player) sender;
        UUID playerUUID = player.getUniqueId();

        if (args.length == 0) {
            ggReplaceGUI.open(player);
            return true;
        }

        String message = String.join(" ", args);
        String replacedMessage = ggReplaceManager.replaceGg(playerUUID, message);
        player.sendMessage("Your 'gg' message is now " + replacedMessage);

        return true;
    }
}
