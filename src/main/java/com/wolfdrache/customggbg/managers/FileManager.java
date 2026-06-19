package com.wolfdrache.customggbg.managers;

import java.io.File;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.logging.Level;

import com.wolfdrache.customggbg.CustomGgBg;
import com.wolfdrache.customggbg.model.ReplaceTextModel;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

public class FileManager {
    private final File optionsFile;
    private final File specialOptionsFile;
    private final File boughtOptionsFile;
    private final CustomGgBg plugin;

    public FileManager(CustomGgBg plugin) {
        this.optionsFile = new File(plugin.getDataFolder(), "ggOptions.yml");
        this.specialOptionsFile = new File(plugin.getDataFolder(), "specialOptions.yml");
        this.boughtOptionsFile = new File(plugin.getDataFolder(), "boughtOptions.yml");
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

    public boolean addOption(ReplaceTextModel optionModel) {
        return changeOptions(optionModel, (options) -> options.add(optionModel.text));
    }
    
    public boolean removeOption(ReplaceTextModel optionModel) {
        if (changeOptions(optionModel, (options) -> options.remove(optionModel.text))) {
            removeBoughtOptionAllPlayer(optionModel.text, optionModel.isGg);
            return true;
        }
        return false;
    }

    public boolean replaceTextModel(ReplaceTextModel original, ReplaceTextModel edited) {
        if (!original.equals(edited)) {
            if(original.isSpecial == edited.isSpecial){
                if (changeOptions(original, (options) -> {
                    int index = options.indexOf(original.text);
                    if (index >= 0) options.set(index, edited.text);
                    else options.add(edited.text);
                })) {
                    replaceBoughtOptionAllPlayer(original.text, edited.text, original.isGg);
                    return true;
                } else {
                    return false;
                }
            } else{
                boolean addedNew = addOption(edited);
                boolean removedOld;
                if(addedNew) removedOld = removeOption(original);
                else removedOld = false;
                if (removedOld && addedNew) {
                    replaceBoughtOptionAllPlayer(original.text, edited.text, original.isGg);
                    return true;
                }
            }
        }
        return false;
    }

    private boolean changeOptions(ReplaceTextModel model, Consumer<List<String>> optionAction) {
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
            return true;
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "Couldn't save " + (model.isSpecial ? "special" : "") + " GG/BG Options: ", e);
            return false;
        }
    }

    public int getOptionPrice(boolean isSpecial) {
        return plugin.getConfig().getInt("price." + (isSpecial ? "special" : "normal"), 100);
    }

    public List<String> getBoughtOptions(Player player, boolean isGG) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(boughtOptionsFile);
        UUID playerId = player.getUniqueId();
        String key = playerId.toString() + "." + (isGG ? "ggs" : "bgs");
        return config.getStringList(key);
    }

    public void addBoughtOption(Player player, String optionStr, boolean isGG) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(boughtOptionsFile);
        UUID playerId = player.getUniqueId();
        List<String> optionsGG = config.getStringList(playerId + "." + "ggs");
        List<String> optionsBG = config.getStringList(playerId + "." + "bgs");
        List<String> options = isGG ? optionsGG : optionsBG;
        if (!options.contains(optionStr)) {
            options.add(optionStr);
            saveBoughtFile(player, optionsGG, optionsBG, config);
        }
    }

    private void removeBoughtOptionAllPlayer(String optionStr, boolean isGG) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(boughtOptionsFile);
        for (String playerIdStr : config.getKeys(false)) {
            Player player = plugin.getServer().getPlayer(UUID.fromString(playerIdStr));
            List<String> optionsGG = config.getStringList(playerIdStr + ".ggs");
            List<String> optionsBG = config.getStringList(playerIdStr + ".bgs");
            List<String> options = isGG ? optionsGG : optionsBG;
            if (options.contains(optionStr)) {
                options.remove(optionStr);
            }
            saveBoughtFile(player, optionsGG, optionsBG, config);
        }
    }

    private void replaceBoughtOptionAllPlayer(String originalStr, String newStr, boolean isGG) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(boughtOptionsFile);
        for (String playerIdStr : config.getKeys(false)) {
            Player player = plugin.getServer().getPlayer(UUID.fromString(playerIdStr));
            List<String> optionsGG = config.getStringList(playerIdStr + ".ggs");
            List<String> optionsBG = config.getStringList(playerIdStr + ".bgs");
            List<String> options = isGG ? optionsGG : optionsBG;
            if (options.contains(originalStr)) {
                options.remove(originalStr);
                options.add(newStr);
            }
            saveBoughtFile(player, optionsGG, optionsBG, config);
        }
    }

    private void saveBoughtFile(Player player, List<String> ggs, List<String> bgs, YamlConfiguration config) {
        UUID playerId = player.getUniqueId();
        config.set(playerId.toString() + ".playerName", player.getName());
        config.set(playerId.toString() + ".ggs", ggs);
        config.set(playerId.toString() + ".bgs", bgs);
        try {
            config.save(boughtOptionsFile);
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "Couldn't save bought options for player " + player.getName() + ": ", e);
        }
    }
}
