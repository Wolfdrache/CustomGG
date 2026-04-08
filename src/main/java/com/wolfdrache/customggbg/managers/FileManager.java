package com.wolfdrache.customggbg.managers;

import java.io.File;
import java.util.List;
import java.util.logging.Level;

import com.wolfdrache.customggbg.CustomGgBg;
import com.wolfdrache.customggbg.model.ReplaceTextModel;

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

    public void addOption(ReplaceTextModel optionModel) {
        File targetFile = optionModel.getIsSpecial() ? specialOptionsFile : optionsFile;
        YamlConfiguration config = YamlConfiguration.loadConfiguration(targetFile);
        String key = optionModel.getIsGg()
                ? (optionModel.getIsSpecial() ? "specialGgs" : "ggs")
                : (optionModel.getIsSpecial() ? "specialBgs" : "bgs");
        List<String> options = config.getStringList(key);
        options.add(optionModel.getText());
        config.set(key, options);
        try {
            config.save(targetFile);
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "Couldn't save " + (optionModel.getIsSpecial() ? "special" : "") + " GG/BG Options: ", e);
        }
    }
    
    public void removeOption(ReplaceTextModel optionModel) {
        File targetFile = optionModel.getIsSpecial() ? specialOptionsFile : optionsFile;
        YamlConfiguration config = YamlConfiguration.loadConfiguration(targetFile);
        String key = optionModel.getIsGg()
        ? (optionModel.getIsSpecial() ? "specialGgs" : "ggs")
        : (optionModel.getIsSpecial() ? "specialBgs" : "bgs");
        List<String> options = config.getStringList(key);
        options.remove(optionModel.getText());
        config.set(key, options);
        try {
            config.save(targetFile);
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "Couldn't save " + (optionModel.getIsSpecial() ? "special" : "") + " GG/BG Options: ", e);
        }
    }

    public void replaceTextModel(ReplaceTextModel original, ReplaceTextModel edited) {
        if (!original.getText().equals(edited.getText()) || original.getIsGg() != edited.getIsGg() || original.getIsSpecial() != edited.getIsSpecial()) {
            removeOption(original);
            addOption(edited);
        }
    }
}
