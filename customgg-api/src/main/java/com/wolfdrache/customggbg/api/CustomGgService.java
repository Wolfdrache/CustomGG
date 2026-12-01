package com.wolfdrache.customggbg.api;

import java.util.List;

import org.bukkit.entity.Player;

public interface CustomGgService {
    boolean setReplacement(Player player, String replacement, boolean isGg);
    String getSelectedReplacement(Player player, boolean isGg);
    String getReplacement(Player player, boolean isGg);
    boolean updateFavorites(Player player, String option, boolean isGg);
    List<String> getFavorites(Player player, boolean isGg);
    List<String> getBoughtOptions(Player player, boolean isGg);
}
