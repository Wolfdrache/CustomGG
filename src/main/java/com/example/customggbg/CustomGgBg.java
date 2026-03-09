package com.example.customggbg;

import org.bukkit.plugin.java.JavaPlugin;

import com.example.customggbg.listeners.MsgListener;

import com.example.customggbg.commands.GgCommand;
import com.example.customggbg.commands.BgCommand;

import com.example.customggbg.managers.GgReplaceManager;

public final class CustomGgBg extends JavaPlugin {

    private GgReplaceManager ggReplacementManager;

    @Override
    public void onEnable() {
        this.ggReplacementManager = new GgReplaceManager();

        getServer().getPluginManager().registerEvents(new MsgListener(ggReplacementManager), this);

        getCommand("gg").setExecutor(new GgCommand(ggReplacementManager));
        getCommand("bg").setExecutor(new BgCommand(ggReplacementManager));


        getLogger().info("CustomGgBg has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("CustomGgBg has been disabled!");
    }
}
