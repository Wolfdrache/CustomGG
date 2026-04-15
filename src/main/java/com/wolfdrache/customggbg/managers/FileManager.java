package com.wolfdrache.customggbg.managers;

import java.io.File;
import java.util.List;
import java.util.function.Consumer;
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
        changeOptions(optionModel, (options) -> options.add(optionModel.text));
    }
    
    public void removeOption(ReplaceTextModel optionModel) {
        changeOptions(optionModel, (options) -> options.remove(optionModel.text));
    }

    public void replaceTextModel(ReplaceTextModel original, ReplaceTextModel edited) {
        if (!original.equals(edited)) {
            changeOptions(original, (options) -> {
                int index = options.indexOf(original.text);
                if (index >= 0) options.set(index, edited.text);
                else options.add(edited.text);
                /*options.remove(original.text);
                options.add(edited.text);*/
            });
        }
    }

    private void changeOptions(ReplaceTextModel model, Consumer<List<String>> optionAction) {
        File targetFile = model.isSpecial ? specialOptionsFile : optionsFile;
        YamlConfiguration config = YamlConfiguration.loadConfiguration(targetFile);
        String key = model.isGg
                ? (model.isSpecial ? "specialGgs" : "ggs")
                : (model.isSpecial ? "specialBgs" : "bgs");
        List<String> options = config.getStringList(key);

        optionAction.accept(options);

        config.set(key, options);
        try {
            config.save(targetFile);
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "Couldn't save " + (model.isSpecial ? "special" : "") + " GG/BG Options: ", e);
        }
    }
}
