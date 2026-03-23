package com.wolfdrache.customggbg.managers;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GgReplaceManager {
    private final Map<UUID, String> playerReplaceGgTexts = new ConcurrentHashMap<>();
    private final Map<UUID, String> playerReplaceBgTexts = new ConcurrentHashMap<>();

    public void setReplace(UUID uuid, String replaceText, boolean isGg) {
        if (isGg) {
            playerReplaceGgTexts.put(uuid, replaceText);
        } else {
            playerReplaceBgTexts.put(uuid, replaceText);
        }
    }

    public String getReplace(UUID uuid, boolean isGg) {
        if (isGg) {
            return playerReplaceGgTexts.getOrDefault(uuid, "&a&lGG");
        } else {
            return playerReplaceBgTexts.getOrDefault(uuid, "&c&lBG");
        }
    }
}
