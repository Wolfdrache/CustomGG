package com.wolfdrache.customggbg.model;

import java.util.ArrayList;
import java.util.List;

public class PlayerReplaceModel {
    public String ggReplace;
    public String bgReplace;
    public List<String> favoriteGgs = new ArrayList<>();
    public List<String> favoriteBgs = new ArrayList<>();
    public List<String> boughtGgs = new ArrayList<>();
    public List<String> boughtBgs = new ArrayList<>();

    public PlayerReplaceModel(String gg, String bg, List<String> favoriteGgs, List<String> favoriteBgs, List<String> boughtGgs, List<String> boughtBgs){
        this.ggReplace = gg;
        this.bgReplace = bg;
        this.favoriteGgs = favoriteGgs;
        this.favoriteBgs = favoriteBgs;
        this.boughtGgs = boughtGgs;
        this.boughtBgs = boughtBgs;
    }

    public String getReplace(boolean isGg) {
        List<String> favorites = isGg ? favoriteGgs : favoriteBgs;
        if (!favorites.isEmpty()) {
            return randomFromList(favorites);
        }
        String returnStr = isGg ? ggReplace : bgReplace;
        if (returnStr == null){
            return isGg ? "&a&lGG" : "&c&lBG";
        }
        return returnStr;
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
