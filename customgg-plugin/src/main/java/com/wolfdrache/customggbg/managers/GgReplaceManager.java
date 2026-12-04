package com.wolfdrache.customggbg.managers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.wolfdrache.helper.Helper;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;

import com.wolfdrache.customggbg.model.PlayerReplaceModel;
import com.wolfdrache.customggbg.model.ReplaceTextModel;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class GgReplaceManager {
    private final FileManager fileManager;
    private final NamespacedKey ggReplaceOption = new NamespacedKey("customggbg", "gg_replace_option");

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

    public boolean addBoughtOption(Player player, String optionStr, boolean isGG) {
        PlayerReplaceModel model = playerReplaceModels.get(player);
        if (isGG ? model.boughtGgs.contains(optionStr) : model.boughtBgs.contains(optionStr)) {
            return false; // Option already bought
        }
        if (isGG){
            model.boughtGgs.add(optionStr);
        } else {
            model.boughtBgs.add(optionStr);
        }
        fileManager.saveBoughtFile(player.getUniqueId(), model);
        return true;
    }

    public void leavePlayer(Player player) {
        PlayerReplaceModel model = playerReplaceModels.get(player);
        fileManager.saveBoughtFile(player.getUniqueId(), model);
        playerReplaceModels.remove(player);
    }

    public List<String> getAvailableOptions(Player player, boolean isGg) {
        List<String> allOptions = fileManager.loadOptions(isGg);
        if (player.hasPermission("customggbg.specialoptions")) {
            allOptions.addAll(fileManager.loadSpecialOptions(isGg));
        }
        List<String> favorites = new ArrayList<>(getFavorites(player, isGg));
        favorites.removeAll(allOptions);
        allOptions.addAll(favorites);
        PlayerReplaceModel model = playerReplaceModels.get(player);
        if (model != null) {
            if (isGg && model.ggReplace != null && !allOptions.contains(model.ggReplace)) {
                allOptions.add(model.ggReplace);
            } else if (!isGg && model.bgReplace != null && !allOptions.contains(model.bgReplace)) {
                allOptions.add(model.bgReplace);
            }
        }
        return allOptions;
    }

    public boolean isOptionAvailable(Player player, String option, boolean isGg) {
        if (player.hasPermission("customggbg.allOptions")) {
            return true;
        }
        PlayerReplaceModel model = playerReplaceModels.get(player);
        if (model != null) {
            return isGg ? (model.boughtGgs.contains(option) || model.favoriteGgs.contains(option) || model.ggReplace != null && model.ggReplace.equals(option))
                    : (model.boughtBgs.contains(option) || model.favoriteBgs.contains(option) || model.bgReplace != null && model.bgReplace.equals(option));
        }
        return false;
    }

    public List<ItemStack> getAvailableOptionsItems(Player player, boolean isGg) {
        List<String> availableOptions = getAvailableOptions(player, isGg);
        List<ItemStack> items = new ArrayList<>();
        List<String> specialOptions = fileManager.loadSpecialOptions(isGg);
        PlayerReplaceModel model = playerReplaceModels.get(player);
        for (String option : availableOptions) {
            Material material;
            if (isGg ? model.ggReplace != null && model.ggReplace.equals(option) : model.bgReplace != null && model.bgReplace.equals(option)) material = Material.ECHO_SHARD;
            else if (isGg ? model.favoriteGgs.contains(option) : model.favoriteBgs.contains(option)) material = Material.AMETHYST_SHARD;
            else if (specialOptions.contains(option)) {
                if (isOptionAvailable(player, option, isGg)) material = Material.NAME_TAG;
                else material = Material.FILLED_MAP;
            }
            else if (isOptionAvailable(player, option, isGg)) material = Material.CREEPER_BANNER_PATTERN;
            else material = Material.PAPER;

            items.add(createGGItem(material, option, isGg, player, model));
        }
        return items;
    }

    private ItemStack createGGItem(Material material, String option, boolean isGg, Player player, PlayerReplaceModel model) {
        List<String> lore = new ArrayList<>();
        lore.add("");
        if (isOptionAvailable(player, option, isGg)) {
            boolean selected = false;
            if (isGg ? model.favoriteGgs.contains(option) : model.favoriteBgs.contains(option)) {
                lore.add("§6⭐");
                selected = true;
            }
            if (isGg ? model.ggReplace != null && model.ggReplace.equals(option) : model.bgReplace != null && model.bgReplace.equals(option)) {
                lore.add("§aAusgewählt");
                selected = true;
            }
            if (!selected) {
                lore.add("§7Klicke um auszuwählen");
            }
        } else {
            int price = getPrice(option, isGg);
            lore.add("§7Klicke um zu kaufen");
            lore.add("§ePreis: " + price);
        }
        ItemStack item = Helper.createItemWithLore(material, option.replace("&", "§"), lore.toArray(new String[0]));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(ggReplaceOption, PersistentDataType.STRING, option);
            item.setItemMeta(meta);
        }
        return item;
    }

    public String getOptionFromItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return null;
        }
        return meta.getPersistentDataContainer().get(ggReplaceOption, PersistentDataType.STRING);
    }

    public int getPrice(String option, boolean isGg) {
        return fileManager.getOptionPrice(fileManager.loadSpecialOptions(isGg).contains(option));
    }
}
