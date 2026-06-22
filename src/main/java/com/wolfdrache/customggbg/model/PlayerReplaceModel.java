package com.wolfdrache.customggbg.model;

import java.util.ArrayList;
import java.util.List;

public class PlayerReplaceModel {
    public String playerName;
    public String ggReplace;
    public String bgReplace;
    public List<String> favoriteGgs = new ArrayList<>();
    public List<String> favoriteBgs = new ArrayList<>();
    public List<String> boughtGgs = new ArrayList<>();
    public List<String> boughtBgs = new ArrayList<>();

    public PlayerReplaceModel(String playerName, String gg, String bg, List<String> favoriteGgs, List<String> favoriteBgs, List<String> boughtGgs, List<String> boughtBgs){
        this.playerName = playerName;
        this.ggReplace = gg;
        this.bgReplace = bg;
        this.favoriteGgs = favoriteGgs;
        this.favoriteBgs = favoriteBgs;
        this.boughtGgs = boughtGgs;
        this.boughtBgs = boughtBgs;
    }

    public String getReplace(boolean isGg) {
        String replace = isGg ? ggReplace : bgReplace;
        if (replace == null || replace.isBlank()){
            List<String> favorites = isGg ? favoriteGgs : favoriteBgs;
            if (favorites != null && !favorites.isEmpty()){
                replace = randomFromList(favorites);
            } else {
                replace = isGg ? "§a§lGG" : "§c§lBG";
            }
        }
        return replace;
    }

    private String randomFromList(List<String> list) {
        int index = (int) (Math.random() * list.size());
        return list.get(index);
    }

    public boolean updateFavorites(String option, boolean isGg) {
        List<String> favorites = isGg ? favoriteGgs : favoriteBgs;
        if (favorites.contains(option)) {
            favorites.remove(option);
            return false;
        } else {
            favorites.add(option);
            return true;
        }
    }
}
