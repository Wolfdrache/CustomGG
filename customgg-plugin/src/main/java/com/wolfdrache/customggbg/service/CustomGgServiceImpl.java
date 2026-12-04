package com.wolfdrache.customggbg.service;

import java.util.List;

import com.wolfdrache.customggbg.api.CustomGgService;
import com.wolfdrache.customggbg.managers.GgReplaceManager;
import com.wolfdrache.customggbg.model.OwnMsgGuiMode;
import com.wolfdrache.customggbg.ui.OwnMessageGui;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class CustomGgServiceImpl implements CustomGgService {
    private final GgReplaceManager ggReplaceManager;
    private final OwnMessageGui ownMessageGui;

    public CustomGgServiceImpl(GgReplaceManager ggReplaceManager, OwnMessageGui ownMessageGui) {
        this.ggReplaceManager = ggReplaceManager;
        this.ownMessageGui = ownMessageGui;
    }

    @Override
    public boolean setReplacement(Player player, String replacement, boolean isGg) {
        return ggReplaceManager.setReplace(player, replacement, isGg);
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

    @Override
    public List<String> getAvailableOptions(Player player, boolean isGg) {
        return ggReplaceManager.getAvailableOptions(player, isGg);
    }

    @Override
    public boolean isOptionAvailable(Player player, String option, boolean isGg) {
        return ggReplaceManager.isOptionAvailable(player, option, isGg);
    }

    @Override
    public List<ItemStack> getAvailableOptionsItems(Player player, boolean isGg) {
        return ggReplaceManager.getAvailableOptionsItems(player, isGg);
    }

    @Override
    public boolean addBoughtOption(Player player, String option, boolean isGg) {
        return ggReplaceManager.addBoughtOption(player, option, isGg);
    }

    @Override
    public int getPriceForOption(String option, boolean isGg) {
        return ggReplaceManager.getPrice(option, isGg);
    }

    @Override
    public String getOptionFromItem(ItemStack item) {
        return ggReplaceManager.getOptionFromItem(item);
    }

    @Override
    public void openOwnOptionsGui(Player player, boolean isGg) {
        if (isGg) {
            ownMessageGui.open(player, "&a&lGG", OwnMsgGuiMode.GG);
        } else {
            ownMessageGui.open(player, "&b&lBG", OwnMsgGuiMode.BG);
        }
    }

    @Override
    public boolean hasOwnOptionPermission(Player player) {
        return player.hasPermission("customggbg.ownggbg");
    }
}
