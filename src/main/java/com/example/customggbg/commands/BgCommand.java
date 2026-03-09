package com.example.customggbg.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import java.util.UUID;

import com.example.customggbg.managers.GgReplaceManager;
import com.example.customggbg.ui.BgOptionsGui;

public class BgCommand implements CommandExecutor {

    private final GgReplaceManager ggReplaceManager;
    private final BgOptionsGui bgOptionsGui;

    public BgCommand(GgReplaceManager ggReplaceManager, BgOptionsGui bgOptionsGui) {
        this.ggReplaceManager = ggReplaceManager;
        this.bgOptionsGui = bgOptionsGui;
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
            bgOptionsGui.open(player);
            return true;
        }

        String message = String.join(" ", args);
        String replacedMessage = ggReplaceManager.replaceBg(playerUUID, message);
        player.sendMessage("Your 'bg' message is now " + replacedMessage);

        return true;
    }
}
