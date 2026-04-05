package com.wolfdrache.customggbg.managers;

import java.io.File;
import java.util.List;
import java.util.logging.Level;

import com.wolfdrache.customggbg.CustomGgBg;
import org.bukkit.configuration.file.YamlConfiguration;

public class FileManager {
    private final File optionsFile;
    private final File specialOptionsFile;
    private final CustomGgBg plugin;

    public FileManager(CustomGgBg plugin) {
        this.optionsFile = new File(plugin.getDataFolder(), "ggOptions.yml");
        this.specialOptionsFile = new File(plugin.getDataFolder(), "specialOptions.yml");
        this.plugin = plugin;
    }

    public List<String> loadOptions(boolean isGg) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(optionsFile);
        return isGg ? config.getStringList("ggs") : config.getStringList("bgs");
    }

    public List<String> loadSpecialOptions(boolean isGg) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(specialOptionsFile);
        return isGg ? config.getStringList("specialGgs") : config.getStringList("specialBgs");
    }

    public void addOption(String newOption, boolean isGg, boolean isSpecial) {
        File targetFile = isSpecial ? specialOptionsFile : optionsFile;
        YamlConfiguration config = YamlConfiguration.loadConfiguration(targetFile);
        String key = isGg ? (isSpecial ? "specialGgs" : "ggs") : (isSpecial ? "specialBgs" : "bgs");
        List<String> options = config.getStringList(key);
        options.add(newOption);
        config.set(key, options);
        try {
            config.save(targetFile);
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "Couldn't save " + (isSpecial ? "special" : "") + " GG/BG Options: ", e);
        }
    }
}
