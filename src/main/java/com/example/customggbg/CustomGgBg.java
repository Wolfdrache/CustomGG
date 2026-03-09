package com.example.customggbg;

import org.bukkit.plugin.java.JavaPlugin;

import com.example.customggbg.listeners.MsgListener;

import com.example.customggbg.commands.GgCommand;
import com.example.customggbg.commands.BgCommand;
import com.example.customggbg.commands.OwnGgCommand;
import com.example.customggbg.commands.OwnBgCommand;

import com.example.customggbg.managers.GgReplaceManager;

import com.example.customggbg.ui.GgOptionsGui;
import com.example.customggbg.ui.BgOptionsGui;

public final class CustomGgBg extends JavaPlugin {

    private GgReplaceManager ggReplaceManager;
    private GgOptionsGui ggOptionsGui;
    private BgOptionsGui bgOptionsGui;

    @Override
    public void onEnable() {
        this.ggReplaceManager = new GgReplaceManager();
        this.ggOptionsGui = new GgOptionsGui(ggReplaceManager);
        this.bgOptionsGui = new BgOptionsGui(ggReplaceManager);

        getServer().getPluginManager().registerEvents(new MsgListener(ggReplaceManager), this);

        getCommand("gg").setExecutor(new GgCommand(ggReplaceManager, ggOptionsGui));
        getCommand("bg").setExecutor(new BgCommand(ggReplaceManager, bgOptionsGui));
        getCommand("owngg").setExecutor(new OwnGgCommand(ggReplaceManager));
        getCommand("ownbg").setExecutor(new OwnBgCommand(ggReplaceManager));


        getLogger().info("CustomGgBg has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("CustomGgBg has been disabled!");
    }
}
