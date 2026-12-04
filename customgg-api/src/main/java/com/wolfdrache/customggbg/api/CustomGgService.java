package com.wolfdrache.customggbg.api;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface CustomGgService {
    boolean setReplacement(Player player, String replacement, boolean isGg);
    String getReplacement(Player player, boolean isGg);
    boolean updateFavorites(Player player, String option, boolean isGg);
    List<String> getFavorites(Player player, boolean isGg);
    List<String> getBoughtOptions(Player player, boolean isGg);
    List<String> getAvailableOptions(Player player, boolean isGg);
    boolean isOptionAvailable(Player player, String option, boolean isGg);
    List<ItemStack> getAvailableOptionsItems(Player player, boolean isGg);
    boolean addBoughtOption(Player player, String option, boolean isGg);
    int getPriceForOption(String option, boolean isGg);
    String getOptionFromItem(ItemStack item);
    void openOwnOptionsGui(Player player, boolean isGg);
    boolean hasOwnOptionPermission(Player player);
}
