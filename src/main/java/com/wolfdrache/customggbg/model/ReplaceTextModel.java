package com.wolfdrache.customggbg.model;

public class ReplaceTextModel {
    private String text;
    private boolean isGg;
    private boolean isSpecial;

    public ReplaceTextModel(String text, boolean isGg, boolean isSpecial) {
        this.text = text;
        this.isGg = isGg;
        this.isSpecial = isSpecial;
    }

    public String getText() {
        return text;
    }
    
    public boolean getIsGg() {
        return isGg;
    }

    public boolean getIsSpecial() {
        return isSpecial;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setIsGg(boolean isGg) {
        this.isGg = isGg;
    }

    public void setIsSpecial(boolean isSpecial) {
        this.isSpecial = isSpecial;
    }
}
