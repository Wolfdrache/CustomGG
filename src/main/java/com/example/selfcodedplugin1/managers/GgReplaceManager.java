package com.example.selfcodedplugin1.managers;

public class GgReplaceManager {
    private class PlayerReplaceText{
        public UUID uuid;
        public String newText;
        public PlayerReplaceText(UUID uuid, String newText) {
            this.uuid = uuid;
            this.newText = newText;
        }
    }
    private List<PlayerReplaceText> playerReplaceGgTexts = new ArrayList<>();
    private List<PlayerReplaceText> playerReplaceBgTexts = new ArrayList<>();

    public String replaceGg(UUID uuid, String replaceText){
        foreach (prt in playerReplaceGgTexts){
            if (prt.uuid.equals(uuid)){
                prt.newText = replaceText;
                return replaceText;
            }
        }
        playerReplaceGgTexts.add(new PlayerReplaceText(uuid, replaceText));
        return replaceText;
    }
    
    public String replaceBg(UUID uuid, String replaceText){
        foreach (prt in playerReplaceBgTexts){
            if (prt.uuid.equals(uuid)){
                prt.newText = replaceText;
                return replaceText;
            }
        }
        playerReplaceBgTexts.add(new PlayerReplaceText(uuid, replaceText));
        return replaceText;
    }

    public String getGgReplace(UUID uuid){
        foreach (prt in playerReplaceGgTexts){
            if (prt.uuid.equals(uuid)){
                return prt.newText;
            }
        }
        return "gg";
    }

    public String getBgReplace(UUID uuid){
        foreach (prt in playerReplaceBgTexts){
            if (prt.uuid.equals(uuid)){
                return prt.newText;
            }
        }
        return "bg";
    }
}