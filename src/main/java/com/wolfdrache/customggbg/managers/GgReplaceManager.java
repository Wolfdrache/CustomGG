package com.wolfdrache.customggbg.managers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.entity.Player;

import com.wolfdrache.customggbg.model.PlayerReplaceModel;
import com.wolfdrache.customggbg.model.ReplaceTextModel;

public class GgReplaceManager {
    private final FileManager fileManager;

    private final Map<Player, PlayerReplaceModel> playerReplaceModels = new HashMap<>();

    public GgReplaceManager(FileManager fileManager){
        this.fileManager = fileManager;
    }

    public void fetchReplaces(Player player){
        PlayerReplaceModel model = fileManager.getPlayerReplaces(player.getUniqueId());
        model.playerName = player.getName();
        playerReplaceModels.put(player, model);
    }

    public boolean setReplace(Player player, String replaceText, boolean isGg) {
        PlayerReplaceModel model = playerReplaceModels.computeIfAbsent(player, k -> fileManager.getPlayerReplaces(player.getUniqueId()));
        if (isGg){
            if (model.ggReplace != null && model.ggReplace.equals(replaceText)){
                model.ggReplace = null;
                return false;
            }
            model.ggReplace = replaceText;
            return true;
        } else {
            if (model.bgReplace != null && model.bgReplace.equals(replaceText)){
                model.bgReplace = null;
                return false;
            }
            model.bgReplace = replaceText;
            return true;
        }
    }

    public String getSelectedReplace(Player player, boolean isGg) {
        PlayerReplaceModel model = playerReplaceModels.get(player);
        if (model != null) {
            String replace = isGg ? model.ggReplace : model.bgReplace;
            if (replace != null && !replace.isEmpty()) {
                return replace;
            }
        }
        return null;
    }

    public String getReplace(Player player, boolean isGg) {
        PlayerReplaceModel model = playerReplaceModels.get(player);
        if (model != null) {
            return model.getReplace(isGg);
        }
        return isGg ? "&a&lGG" : "&c&lBG";
    }

    public boolean updateFavorites(Player player, String option, boolean isGg) {
        PlayerReplaceModel model = playerReplaceModels.computeIfAbsent(player, k -> fileManager.getPlayerReplaces(player.getUniqueId()));
        return model.updateFavorites(option, isGg);
    }

    public List<String> getFavorites(Player player, boolean isGG) {
        PlayerReplaceModel model = playerReplaceModels.get(player);
        if (model != null) {
            return isGG ? model.favoriteGgs : model.favoriteBgs;
        }
        return List.of();
    }

    public List<String> getBoughtOptions(Player player, boolean isGG) {
        PlayerReplaceModel model = playerReplaceModels.get(player);
        if (model != null) {
            return isGG ? model.boughtGgs : model.boughtBgs;
        }
        return List.of();
    }

    public boolean removeOption(ReplaceTextModel originalModel) {
        for (PlayerReplaceModel model : playerReplaceModels.values()) {
            if (originalModel.isGg){
                model.boughtGgs.remove(originalModel.text);
                model.favoriteGgs.remove(originalModel.text);
                if (model.ggReplace != null && model.ggReplace.equals(originalModel.text))
                    model.ggReplace = null;
            } else{
                model.boughtBgs.remove(originalModel.text);
                model.favoriteBgs.remove(originalModel.text);
                if (model.bgReplace != null && model.bgReplace.equals(originalModel.text))
                    model.bgReplace = null;
            }
        }
        return fileManager.removeOption(originalModel);
    }

    public boolean replaceTextModel(ReplaceTextModel original, ReplaceTextModel edited) {
        for (PlayerReplaceModel model : playerReplaceModels.values()){
            
            if (original.isGg){
                if (model.boughtGgs.contains(original.text)){
                    model.boughtGgs.remove(original.text);
                    model.boughtGgs.add(edited.text);
                }
                if (model.favoriteGgs.contains(original.text)){
                    model.favoriteGgs.remove(original.text);
                    model.favoriteGgs.add(edited.text);
                }
                if (model.ggReplace != null && model.ggReplace.equals(original.text)){
                    model.ggReplace = edited.text;
                }
            } else {
                if (model.boughtBgs.contains(original.text)){
                    model.boughtBgs.remove(original.text);
                    model.boughtBgs.add(edited.text);
                }
                if (model.favoriteBgs.contains(original.text)){
                    model.favoriteBgs.remove(original.text);
                    model.favoriteBgs.add(edited.text);
                }
                if (model.bgReplace != null && model.bgReplace.equals(original.text)){
                    model.bgReplace = edited.text;
                }
            }
        }

        return fileManager.replaceTextModel(original, edited);
    }

    public void addBoughtOption(Player player, String optionStr, boolean isGG) {
        PlayerReplaceModel model = playerReplaceModels.get(player);
        if (isGG){
            model.boughtGgs.add(optionStr);
        } else {
            model.boughtBgs.add(optionStr);
        }
        fileManager.saveBoughtFile(player.getUniqueId(), model);
    }

    public void leavePlayer(Player player) {
        PlayerReplaceModel model = playerReplaceModels.get(player);
        fileManager.saveBoughtFile(player.getUniqueId(), model);
        playerReplaceModels.remove(player);
    }
}
