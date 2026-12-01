package com.wolfdrache.customggbg.service;

import java.util.List;

import com.wolfdrache.customggbg.api.CustomGgService;
import com.wolfdrache.customggbg.managers.GgReplaceManager;

import org.bukkit.entity.Player;

public class CustomGgServiceImpl implements CustomGgService {
    private final GgReplaceManager ggReplaceManager;

    public CustomGgServiceImpl(GgReplaceManager ggReplaceManager) {
        this.ggReplaceManager = ggReplaceManager;
    }

    @Override
    public boolean setReplacement(Player player, String replacement, boolean isGg) {
        return ggReplaceManager.setReplace(player, replacement, isGg);
    }

    @Override
    public String getSelectedReplacement(Player player, boolean isGg) {
        return ggReplaceManager.getSelectedReplace(player, isGg);
    }

    @Override
    public String getReplacement(Player player, boolean isGg) {
        return ggReplaceManager.getReplace(player, isGg);
    }

    @Override
    public boolean updateFavorites(Player player, String option, boolean isGg) {
        return ggReplaceManager.updateFavorites(player, option, isGg);
    }

    @Override
    public List<String> getFavorites(Player player, boolean isGg) {
        return ggReplaceManager.getFavorites(player, isGg);
    }

    @Override
    public List<String> getBoughtOptions(Player player, boolean isGg) {
        return ggReplaceManager.getBoughtOptions(player, isGg);
    }
}
