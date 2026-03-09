package com.example.customggbg;

import org.bukkit.plugin.java.JavaPlugin;

import com.example.customggbg.listeners.MsgListener;

import com.example.customggbg.commands.GgCommand;
import com.example.customggbg.commands.BgCommand;

import com.example.customggbg.managers.GgReplaceManager;

import com.example.customggbg.ui.GgOptionsGui;
import com.example.customggbg.ui.BgOptionsGui;

public final class CustomGgBg extends JavaPlugin {

    private GgReplaceManager ggReplacementManager;
    private GgOptionsGui ggOptionsGui;
    private BgOptionsGui bgOptionsGui;

    @Override
    public void onEnable() {
        this.ggReplacementManager = new GgReplaceManager();
        this.ggOptionsGui = new GgOptionsGui(this, ggReplacementManager);
        this.bgOptionsGui = new BgOptionsGui(this, ggReplacementManager);

        getServer().getPluginManager().registerEvents(new MsgListener(ggReplacementManager), this);

        getCommand("gg").setExecutor(new GgCommand(ggReplacementManager, ggOptionsGui));
        getCommand("bg").setExecutor(new BgCommand(ggReplacementManager, bgOptionsGui));


        getLogger().info("CustomGgBg has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("CustomGgBg has been disabled!");
    }
}
