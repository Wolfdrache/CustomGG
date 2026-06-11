package com.wolfdrache.customggbg;

import com.wolfdrache.customggbg.commands.BgCommand;
import com.wolfdrache.customggbg.commands.CustomGgCommand;
import com.wolfdrache.customggbg.commands.EditCommand;
import com.wolfdrache.customggbg.commands.GgCommand;
import com.wolfdrache.customggbg.commands.OwnBgCommand;
import com.wolfdrache.customggbg.commands.OwnGgCommand;
import com.wolfdrache.customggbg.commands.AddOptionCommand;

import com.wolfdrache.customggbg.listeners.MsgListener;

import com.wolfdrache.customggbg.managers.GgReplaceManager;
import com.wolfdrache.customggbg.managers.FileManager;
import com.wolfdrache.customggbg.ui.EditGui;
import com.wolfdrache.customggbg.ui.MenuGui;
import com.wolfdrache.customggbg.ui.OptionsGui;
import com.wolfdrache.customggbg.ui.OwnMessageGui;

import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabExecutor;
import org.bukkit.plugin.java.JavaPlugin;

public final class CustomGgBg extends JavaPlugin {

    private GgReplaceManager ggReplaceManager;
    private FileManager fileManager;
    private OptionsGui optionsGui;
    private OwnMessageGui ownMessageGui;
    private EditGui editGui;
    private MenuGui menuGui;

    @Override
    public void onEnable() {
        saveResource("ggOptions.yml", false);
        saveResource("specialOptions.yml", false);

        this.fileManager = new FileManager(this);
        this.ggReplaceManager = new GgReplaceManager();
        this.ownMessageGui = new OwnMessageGui(ggReplaceManager, this, fileManager);
        this.editGui = new EditGui(fileManager, ownMessageGui);
        this.optionsGui = new OptionsGui(ggReplaceManager, fileManager, editGui);
        this.menuGui = new MenuGui(optionsGui, ownMessageGui);
        ownMessageGui.setEditGui(editGui);

        getServer().getPluginManager().registerEvents(new MsgListener(ggReplaceManager), this);
        getServer().getPluginManager().registerEvents(optionsGui, this);
        getServer().getPluginManager().registerEvents(ownMessageGui, this);
        getServer().getPluginManager().registerEvents(editGui, this);

        registerCommandSafely("gg", new CustomGgCommand(menuGui));
        registerCommandSafely("bg", new CustomGgCommand(menuGui));
        registerCommandSafely("customgg", new GgCommand(optionsGui));
        registerCommandSafely("custombg", new BgCommand(optionsGui));
        registerCommandSafely("customowngg", new OwnGgCommand(ggReplaceManager, ownMessageGui));
        registerCommandSafely("customownbg", new OwnBgCommand(ggReplaceManager, ownMessageGui));
        registerCommandSafely("addoption", new AddOptionCommand(ownMessageGui, fileManager));
        registerCommandSafely("editoption", new EditCommand(optionsGui));
        getLogger().info("CustomGgBg has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("CustomGgBg has been disabled!");
    }

    private void registerCommandSafely(String name, TabExecutor executor) {
        PluginCommand pluginCommand = getCommand(name);
        if (pluginCommand == null) {
            getLogger().severe("Command '/" + name + "' is missing in plugin.yml and was not registered.");
            return;
        }
        pluginCommand.setExecutor(executor);
        pluginCommand.setTabCompleter(executor);
    }
}
