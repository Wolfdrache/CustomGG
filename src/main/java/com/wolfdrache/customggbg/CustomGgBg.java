package com.wolfdrache.customggbg;

import com.wolfdrache.customggbg.commands.BgCommand;
import com.wolfdrache.customggbg.commands.GgCommand;
import com.wolfdrache.customggbg.commands.OwnBgCommand;
import com.wolfdrache.customggbg.commands.OwnGgCommand;

import com.wolfdrache.customggbg.listeners.MsgListener;

import com.wolfdrache.customggbg.managers.GgReplaceManager;

import com.wolfdrache.customggbg.ui.OptionsGui;
import com.wolfdrache.customggbg.ui.OwnBgGui;
import com.wolfdrache.customggbg.ui.OwnGgGui;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class CustomGgBg extends JavaPlugin {

    private GgReplaceManager ggReplaceManager;
    private OptionsGui optionsGui;
    private OwnGgGui ownGgGui;
    private OwnBgGui ownBgGui;

    @Override
    public void onEnable() {
        saveResource("ggOptions.yml", false);

        this.ggReplaceManager = new GgReplaceManager();
        this.optionsGui = new OptionsGui(ggReplaceManager, this);
        this.ownGgGui = new OwnGgGui(ggReplaceManager, this);
        this.ownBgGui = new OwnBgGui(ggReplaceManager, this);

        getServer().getPluginManager().registerEvents(new MsgListener(ggReplaceManager), this);
        getServer().getPluginManager().registerEvents(optionsGui, this);
        getServer().getPluginManager().registerEvents(ownGgGui, this);
        getServer().getPluginManager().registerEvents(ownBgGui, this);

        registerCommandSafely("gg", new GgCommand(optionsGui));
        registerCommandSafely("bg", new BgCommand(optionsGui));
        registerCommandSafely("owngg", new OwnGgCommand(ggReplaceManager, ownGgGui));

        if (ownBgGui != null) {
            registerCommandSafely("ownbg", new OwnBgCommand(ggReplaceManager, ownBgGui));
        } else {
            registerCommandSafely("ownbg", (sender, command, label, args) -> {
                sender.sendMessage(ChatColor.RED + "This feature is unavailable because ProtocolLib is missing.");
                return true;
            });
        }

        getLogger().info("CustomGgBg has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("CustomGgBg has been disabled!");
    }

    private void registerCommandSafely(String name, CommandExecutor executor) {
        PluginCommand pluginCommand = getCommand(name);
        if (pluginCommand == null) {
            getLogger().severe("Command '/" + name + "' is missing in plugin.yml and was not registered.");
            return;
        }
        pluginCommand.setExecutor(executor);
    }
}
