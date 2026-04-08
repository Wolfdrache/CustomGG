package com.wolfdrache.customggbg.model;

public enum OwnMsgGuiMode {
    GG(true, false, false),
    BG(false, false, false),
    AddGG(true, false, true),
    AddBG(false, false, true),
    AddSpecialGG(true, true, true),
    AddSpecialBG(false, true, true);

    OwnMsgGuiMode(boolean isGG, boolean isSpecial, boolean isAdd) {
        this.isGG = isGG;
        this.isSpecial = isSpecial;
        this.isAdd = isAdd;
    }

    public final boolean isGG;
    public final boolean isSpecial;
    public final boolean isAdd;
}
