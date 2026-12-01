package com.wolfdrache.customggbg.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.wolfdrache.customggbg.managers.GgReplaceManager;

public class ConnectionListener implements Listener {
    private final GgReplaceManager ggReplaceManager;

    public ConnectionListener(GgReplaceManager ggReplaceManager){
        this.ggReplaceManager = ggReplaceManager;
    }

    @EventHandler
    public void onPlayerConnect(PlayerJoinEvent event){
        ggReplaceManager.fetchReplaces(event.getPlayer());
    }

    @EventHandler
    public void onPlayerLeave(PlayerQuitEvent event){
        ggReplaceManager.leavePlayer(event.getPlayer());
    }
}
