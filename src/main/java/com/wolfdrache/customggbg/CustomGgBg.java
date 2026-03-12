package com.wolfdrache.customggbg;

import org.bukkit.plugin.java.JavaPlugin;

import com.wolfdrache.customggbg.listeners.MsgListener;

import com.wolfdrache.customggbg.commands.GgCommand;
import com.wolfdrache.customggbg.commands.BgCommand;
import com.wolfdrache.customggbg.commands.OwnGgCommand;
import com.wolfdrache.customggbg.commands.OwnBgCommand;

import com.wolfdrache.customggbg.managers.GgReplaceManager;

import com.wolfdrache.customggbg.ui.GgOptionsGui;
import com.wolfdrache.customggbg.ui.BgOptionsGui;
import com.wolfdrache.customggbg.ui.OwnGgGui;
import com.wolfdrache.customggbg.ui.OwnBgGui;

public final class CustomGgBg extends JavaPlugin {

    private GgReplaceManager ggReplaceManager;
    private GgOptionsGui ggOptionsGui;
    private BgOptionsGui bgOptionsGui;
    private OwnGgGui ownGgGui;
    private OwnBgGui ownBgGui;

    @Override
    public void onEnable() {
        this.ggReplaceManager = new GgReplaceManager();
        this.ggOptionsGui = new GgOptionsGui(ggReplaceManager);
        this.bgOptionsGui = new BgOptionsGui(ggReplaceManager);
        this.ownGgGui = new OwnGgGui(ggReplaceManager);
        this.ownBgGui = new OwnBgGui(ggReplaceManager, this);

        getServer().getPluginManager().registerEvents(new MsgListener(ggReplaceManager), this);
        getServer().getPluginManager().registerEvents(ggOptionsGui, this);
        getServer().getPluginManager().registerEvents(bgOptionsGui, this);
        getServer().getPluginManager().registerEvents(ownGgGui, this);
        getServer().getPluginManager().registerEvents(ownBgGui, this);

        getCommand("gg").setExecutor(new GgCommand(ggOptionsGui));
        getCommand("bg").setExecutor(new BgCommand(bgOptionsGui));
        getCommand("owngg").setExecutor(new OwnGgCommand(ggReplaceManager, ownGgGui));
        getCommand("ownbg").setExecutor(new OwnBgCommand(ggReplaceManager, ownBgGui));

        getLogger().info("CustomGgBg has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("CustomGgBg has been disabled!");
    }
}
