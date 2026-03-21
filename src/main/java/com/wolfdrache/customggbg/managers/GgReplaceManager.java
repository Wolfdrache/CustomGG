package com.wolfdrache.customggbg.managers;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GgReplaceManager {
    private final Map<UUID, String> playerReplaceGgTexts = new ConcurrentHashMap<>();
    private final Map<UUID, String> playerReplaceBgTexts = new ConcurrentHashMap<>();

    public String replaceGg(UUID uuid, String replaceText) {
        playerReplaceGgTexts.put(uuid, replaceText);
        return replaceText;
    }

    public String replaceBg(UUID uuid, String replaceText) {
        playerReplaceBgTexts.put(uuid, replaceText);
        return replaceText;
    }

    public String getGgReplace(UUID uuid) {
        return playerReplaceGgTexts.getOrDefault(uuid, "&a&lGG");
    }

    public String getBgReplace(UUID uuid) {
        return playerReplaceBgTexts.getOrDefault(uuid, "&c&lBG");
    }
}
