package com.wolfdrache.customggbg;

import com.wolfdrache.customggbg.api.CustomGgService;
import com.wolfdrache.customggbg.commands.CustomGgCommand;
import com.wolfdrache.customggbg.commands.GgAdminCommand;
import com.wolfdrache.customggbg.commands.OwnBgCommand;
import com.wolfdrache.customggbg.commands.OwnGgCommand;
import com.wolfdrache.customggbg.listeners.ConnectionListener;
import com.wolfdrache.customggbg.listeners.MsgListener;

import com.wolfdrache.customggbg.managers.GgReplaceManager;
import com.wolfdrache.customggbg.managers.CoinManager;
import com.wolfdrache.customggbg.managers.FileManager;
import com.wolfdrache.customggbg.ui.EditGui;
import com.wolfdrache.customggbg.ui.MenuGui;
import com.wolfdrache.customggbg.ui.OptionsGui;
import com.wolfdrache.customggbg.ui.OwnMessageGui;
import com.wolfdrache.customggbg.service.CustomGgServiceImpl;
import com.wolfdrache.serverapi.ApiService;
import com.wolfdrache.serverapi.coins.CoinService;
import com.wolfdrache.serverapi.gamemodes.GameCmdCategory;
import com.wolfdrache.serverapi.gamemodes.GameService;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabExecutor;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

public final class CustomGgBg extends JavaPlugin {

    private CustomGgService customGgService;

    private GgReplaceManager ggReplaceManager;
    private FileManager fileManager;
    private CoinManager coinManager;
    private OptionsGui optionsGui;
    private OwnMessageGui ownMessageGui;
    private EditGui editGui;
    private MenuGui menuGui;

    @Override
    public void onEnable() {

        saveDefaultConfig();
        saveResource("ggOptions.yml", false);
        saveResource("specialOptions.yml", false);
        saveResource("boughtOptions.yml", false);

        this.fileManager = new FileManager(this);
        this.coinManager = new CoinManager();
        this.ggReplaceManager = new GgReplaceManager(fileManager);

        this.ownMessageGui = new OwnMessageGui(ggReplaceManager, this, fileManager);
        this.editGui = new EditGui(ggReplaceManager, ownMessageGui);
        this.optionsGui = new OptionsGui(ggReplaceManager, fileManager, coinManager, editGui);
        this.menuGui = new MenuGui(optionsGui, ownMessageGui);
        ownMessageGui.setEditGui(editGui);

        this.customGgService = new CustomGgServiceImpl(ggReplaceManager, ownMessageGui);
        Bukkit.getServicesManager().register(CustomGgService.class, customGgService, this, ServicePriority.Normal);

        getServer().getPluginManager().registerEvents(new MsgListener(ggReplaceManager), this);
        getServer().getPluginManager().registerEvents(new ConnectionListener(ggReplaceManager), this);
        getServer().getPluginManager().registerEvents(optionsGui, this);
        getServer().getPluginManager().registerEvents(ownMessageGui, this);
        getServer().getPluginManager().registerEvents(editGui, this);
        getServer().getPluginManager().registerEvents(menuGui, this);

        registerCommandSafely("gg", new CustomGgCommand(menuGui));
        registerCommandSafely("owngg", new OwnGgCommand(ggReplaceManager, ownMessageGui));
        registerCommandSafely("ownbg", new OwnBgCommand(ggReplaceManager, ownMessageGui));
        GgAdminCommand ggAdminCommand = new GgAdminCommand(fileManager, ggReplaceManager, ownMessageGui, optionsGui);

        GameService gameService = ApiService.getGameService();
        GameCmdCategory category = gameService.registerCommandCategory("CustomGG", this);
        gameService.registerCommand(category, GameService.CommandType.ADMIN, ggAdminCommand, Bukkit.getPluginManager().getPermission("customggbg.admin"));
        getLogger().info("CustomGgBg has been enabled!");
    }

    @Override
    public void onDisable() {
        if (customGgService != null) {
            Bukkit.getServicesManager().unregister(CustomGgService.class, customGgService);
        }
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
