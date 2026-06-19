package com.wolfdrache.customggbg.managers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.wolfdrache.customggbg.model.PlayerReplaceModel;

public class GgReplaceManager {
    private final Map<UUID, PlayerReplaceModel> playerReplaceModels = new HashMap<>();

    public void setReplace(UUID uuid, String replaceText, boolean isGg) {
        PlayerReplaceModel model = playerReplaceModels.computeIfAbsent(uuid, k -> new PlayerReplaceModel());
        model.setReplace(replaceText, isGg);
    }

    public String getReplace(UUID uuid, boolean isGg) {
        PlayerReplaceModel model = playerReplaceModels.get(uuid);
        if (model != null) {
            return model.getReplace(isGg);
        }
        return isGg ? "&a&lGG" : "&c&lBG";
    }

    public boolean updateFavorites(UUID uuid, String option, boolean isGg) {
        PlayerReplaceModel model = playerReplaceModels.computeIfAbsent(uuid, k -> new PlayerReplaceModel());
        return model.updateFavorites(option, isGg);
    }

    public List<String> getFavorites(UUID uniqueId, boolean isGG) {
        PlayerReplaceModel model = playerReplaceModels.get(uniqueId);
        if (model != null) {
            return model.getFavorites(isGG);
        }
        return List.of();
    }
}
