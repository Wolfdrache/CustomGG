package com.wolfdrache.customggbg;

import com.wolfdrache.customggbg.commands.CustomGgCommand;
import com.wolfdrache.customggbg.commands.OwnBgCommand;
import com.wolfdrache.customggbg.commands.OwnGgCommand;
import com.wolfdrache.customggbg.commands.RenameOptionCommand;
import com.wolfdrache.customggbg.commands.AddOptionCommand;
import com.wolfdrache.customggbg.listeners.ConnectionListener;
import com.wolfdrache.customggbg.listeners.MsgListener;

import com.wolfdrache.customggbg.managers.GgReplaceManager;
import com.wolfdrache.customggbg.managers.CoinManager;
import com.wolfdrache.customggbg.managers.FileManager;
import com.wolfdrache.customggbg.ui.EditGui;
import com.wolfdrache.customggbg.ui.MenuGui;
import com.wolfdrache.customggbg.ui.OptionsGui;
import com.wolfdrache.customggbg.ui.OwnMessageGui;

import net.milkbowl.vault.economy.Economy;

import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabExecutor;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public final class CustomGgBg extends JavaPlugin {

    private Economy economy;

    private GgReplaceManager ggReplaceManager;
    private FileManager fileManager;
    private CoinManager coinManager;
    private OptionsGui optionsGui;
    private OwnMessageGui ownMessageGui;
    private EditGui editGui;
    private MenuGui menuGui;

    @Override
    public void onEnable() {
        if (!setupEconomy()) {
            getLogger().severe("Vault not found! Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        saveDefaultConfig();
        saveResource("ggOptions.yml", false);
        saveResource("specialOptions.yml", false);
        saveResource("boughtOptions.yml", false);

        this.fileManager = new FileManager(this);
        this.coinManager = new CoinManager(economy);
        this.ggReplaceManager = new GgReplaceManager(fileManager);
        this.ownMessageGui = new OwnMessageGui(ggReplaceManager, this, fileManager);
        this.editGui = new EditGui(ggReplaceManager, ownMessageGui);
        this.optionsGui = new OptionsGui(ggReplaceManager, fileManager, coinManager, editGui);
        this.menuGui = new MenuGui(optionsGui, ownMessageGui);
        ownMessageGui.setEditGui(editGui);

        getServer().getPluginManager().registerEvents(new MsgListener(ggReplaceManager), this);
        getServer().getPluginManager().registerEvents(new ConnectionListener(ggReplaceManager), this);
        getServer().getPluginManager().registerEvents(optionsGui, this);
        getServer().getPluginManager().registerEvents(ownMessageGui, this);
        getServer().getPluginManager().registerEvents(editGui, this);
        getServer().getPluginManager().registerEvents(menuGui, this);

        registerCommandSafely("gg", new CustomGgCommand(menuGui));
        registerCommandSafely("owngg", new OwnGgCommand(ggReplaceManager, ownMessageGui));
        registerCommandSafely("ownbg", new OwnBgCommand(ggReplaceManager, ownMessageGui));
        registerCommandSafely("addoption", new AddOptionCommand(ownMessageGui, fileManager));
        registerCommandSafely("renameoption", new RenameOptionCommand(ggReplaceManager, fileManager));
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

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }

        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }

        economy = rsp.getProvider();
        return economy != null;
    }
}
