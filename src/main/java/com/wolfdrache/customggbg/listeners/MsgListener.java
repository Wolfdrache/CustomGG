package com.wolfdrache.customggbg.listeners;

import java.util.UUID;
import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import com.wolfdrache.customggbg.managers.GgReplaceManager;

public class MsgListener implements Listener {
    private final GgReplaceManager ggReplaceManager;

    public MsgListener(GgReplaceManager ggReplaceManager) {
        this.ggReplaceManager = ggReplaceManager;
    }

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        UUID playerId = event.getPlayer().getUniqueId();
        String message = event.getMessage().toLowerCase().trim();
        if (message.equals("gg")) {
            event.setMessage(ChatColor.translateAlternateColorCodes('&', ggReplaceManager.getGgReplace(playerId)));
        }
        if (message.equals("bg")) {
            event.setMessage(ChatColor.translateAlternateColorCodes('&', ggReplaceManager.getBgReplace(playerId)));
        }
    }
}
