package com.example.selfcodedplugin1.listeners;

import java.util.UUID;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import com.example.selfcodedplugin1.managers.GgReplaceManager;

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
            event.setMessage(ggReplaceManager.getGgReplace(playerId));
        }
        if (message.equals("bg")) {
            event.setMessage(ggReplaceManager.getBgReplace(playerId));
        }
    }
}