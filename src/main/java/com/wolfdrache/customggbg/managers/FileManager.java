package com.wolfdrache.customggbg.managers;

import java.io.File;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.logging.Level;

import com.wolfdrache.customggbg.CustomGgBg;
import com.wolfdrache.customggbg.model.PlayerReplaceModel;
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
            removeOptionAllPlayer(optionModel.text, optionModel.isGg);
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
                    replaceOptionAllPlayer(original.text, edited.text, original.isGg);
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
                    replaceOptionAllPlayer(original.text, edited.text, original.isGg);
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

    public PlayerReplaceModel getPlayerReplaces(Player player){
        if (player == null) return new PlayerReplaceModel(null, null, List.of(), List.of(), List.of(), List.of());
        YamlConfiguration config = YamlConfiguration.loadConfiguration(boughtOptionsFile);
        UUID playerId = player.getUniqueId();
        List<String> boughtGgs = config.getStringList(playerId + ".bought.ggs");
        List<String> boughtBgs = config.getStringList(playerId + ".bought.bgs");
        List<String> favoriteGgs = config.getStringList(playerId + ".favorites.ggs");
        List<String> favoriteBgs = config.getStringList(playerId + ".favorites.bgs");
        String selectedGg = config.getString(playerId + ".selected.gg", null);
        String selectedBg = config.getString(playerId + ".selected.bg", null);
        return new PlayerReplaceModel(selectedGg, selectedBg, favoriteGgs, favoriteBgs, boughtGgs, boughtBgs);
    }

    public void saveBoughtFile(Player player, PlayerReplaceModel model) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(boughtOptionsFile);
        UUID playerId = player.getUniqueId();
        config.set(playerId + ".playerName", player.getName());
        config.set(playerId + ".bought.ggs", model.boughtGgs);
        config.set(playerId + ".bought.bgs", model.boughtBgs);
        config.set(playerId + ".favorites.ggs", model.favoriteGgs);
        config.set(playerId + ".favorites.bgs", model.favoriteBgs);
        config.set(playerId + ".selected.gg", model.ggReplace);
        config.set(playerId + ".selected.bg", model.bgReplace);
        try {
            config.save(boughtOptionsFile);
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "Couldn't save bought options for player " + player.getName() + ": ", e);
        }
    }

    public void removeOptionAllPlayer(String optionStr, boolean isGG) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(boughtOptionsFile);
        for (String playerIdStr : config.getKeys(false)) {
            Player player = plugin.getServer().getPlayer(UUID.fromString(playerIdStr));
            PlayerReplaceModel model = getPlayerReplaces(player);
            if (isGG){
                model.boughtGgs.remove(optionStr);
                model.favoriteGgs.remove(optionStr);
                if (model.ggReplace != null && model.ggReplace.equals(optionStr))
                    model.ggReplace = null;
            } else {
                model.boughtBgs.remove(optionStr);
                model.favoriteBgs.remove(optionStr);
                if (model.bgReplace != null && model.bgReplace.equals(optionStr))
                    model.bgReplace = null;
            }
            saveBoughtFile(player, model);
        }
    }

    public void replaceOptionAllPlayer(String originalStr, String newStr, boolean isGG) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(boughtOptionsFile);
        for (String playerIdStr : config.getKeys(false)) {
            Player player = plugin.getServer().getPlayer(UUID.fromString(playerIdStr));
            PlayerReplaceModel model = getPlayerReplaces(player);
            if (isGG){
                if (model.boughtGgs.contains(originalStr)){
                    model.boughtGgs.remove(originalStr);
                    model.boughtGgs.add(newStr);
                }
                if (model.favoriteGgs.contains(originalStr)){
                    model.favoriteGgs.remove(originalStr);
                    model.favoriteGgs.add(newStr);
                }
                if (model.ggReplace != null && model.ggReplace.equals(originalStr)){
                    model.ggReplace = newStr;
                }
            } else {
                if (model.boughtBgs.contains(originalStr)){
                    model.boughtBgs.remove(originalStr);
                    model.boughtBgs.add(newStr);
                }
                if (model.favoriteBgs.contains(originalStr)){
                    model.favoriteBgs.remove(originalStr);
                    model.favoriteBgs.add(newStr);
                }
                if (model.bgReplace != null && model.bgReplace.equals(originalStr)){
                    model.bgReplace = newStr;
                }
            }
            saveBoughtFile(player, model);
        }
    }
}
