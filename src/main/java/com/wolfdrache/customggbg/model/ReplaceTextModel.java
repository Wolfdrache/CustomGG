package com.wolfdrache.customggbg.model;

public class ReplaceTextModel {
    public String text;
    public boolean isGg;
    public boolean isSpecial;

    public ReplaceTextModel(String text, boolean isGg, boolean isSpecial) {
        this.text = text;
        this.isGg = isGg;
        this.isSpecial = isSpecial;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof ReplaceTextModel other) {
            return text.equals(other.text) && isGg == other.isGg && isSpecial == other.isSpecial;
        }
        return super.equals(obj);
    }
}
