package com.wolfdrache.customggbg.model;

import java.util.ArrayList;
import java.util.List;

public class PlayerReplaceModel {
    private String ggReplace;
    private String bgReplace;
    private List<String> favoriteGgs = new ArrayList<>();
    private List<String> favoriteBgs = new ArrayList<>();

    public String getReplace(boolean isGg) {
        List<String> favorites = isGg ? favoriteGgs : favoriteBgs;
        if (!favorites.isEmpty()) {
            return randomFromList(favorites);
        }
        return isGg ? ggReplace : bgReplace;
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

    public void setReplace(String replace, boolean isGg) {
        if (isGg) {
            this.ggReplace = replace;
        } else {
            this.bgReplace = replace;
        }
    }

    public List<String> getFavorites(boolean isGg) {
        return isGg ? favoriteGgs : favoriteBgs;
    }
}
