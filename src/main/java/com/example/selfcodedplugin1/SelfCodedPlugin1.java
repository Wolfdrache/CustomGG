package com.example.selfcodedplugin1;

import org.bukkit.plugin.java.JavaPlugin;

public final class SelfCodedPlugin1 extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("SelfCodedPlugin1 has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("SelfCodedPlugin1 has been disabled!");
    }
}
