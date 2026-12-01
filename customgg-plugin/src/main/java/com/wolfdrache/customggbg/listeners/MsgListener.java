package com.wolfdrache.customggbg.listeners;

import com.wolfdrache.customggbg.managers.GgReplaceManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class MsgListener implements Listener {
    private final GgReplaceManager ggReplaceManager;

    public MsgListener(GgReplaceManager ggReplaceManager) {
        this.ggReplaceManager = ggReplaceManager;
    }

    @EventHandler (priority = EventPriority.LOWEST)
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        String message = event.getMessage().toLowerCase().trim();
        if (message.equals("gg") || message.equals("bg")) {
            String replacement = ggReplaceManager.getReplace(player, message.equals("gg"));
            event.setMessage(ChatColor.translateAlternateColorCodes('&', replacement));
        }
    }
}
