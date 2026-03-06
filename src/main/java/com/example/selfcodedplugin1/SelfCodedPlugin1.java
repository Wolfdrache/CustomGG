package com.example.selfcodedplugin1;

import org.bukkit.plugin.java.JavaPlugin;

import com.example.selfcodedplugin1.listeners.MsgListener;

import com.example.selfcodedplugin1.commands.GgCommand;
import com.example.selfcodedplugin1.commands.BgCommand;

import com.example.selfcodedplugin1.managers.GgReplaceManager;

public final class SelfCodedPlugin1 extends JavaPlugin {

    private GgReplaceManager ggReplacementManager;

    @Override
    public void onEnable() {
        this.ggReplacementManager = new GgReplaceManager();

        getServer().getPluginManager().registerEvents(new MsgListener(ggReplacementManager), this);

        getCommand("gg").setExecutor(new GgCommand(ggReplacementManager));
        getCommand("bg").setExecutor(new BgCommand(ggReplacementManager));

        
        getLogger().info("SelfCodedPlugin1 has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("SelfCodedPlugin1 has been disabled!");
    }
}
