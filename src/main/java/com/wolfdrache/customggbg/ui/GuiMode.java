package com.wolfdrache.customggbg.ui;

public enum GuiMode {
    GG(true, false, false),
    BG(false, false, false),
    AddGG(true, false, true),
    AddBG(false, false, true),
    AddSpecialGG(true, true, true),
    AddSpecialBG(false, true, true);

    GuiMode(boolean isGG, boolean isSpecial, boolean isAdd) {
        this.isGG = isGG;
        this.isSpecial = isSpecial;
        this.isAdd = isAdd;
    }

    final boolean isGG;
    final boolean isSpecial;
    final boolean isAdd;
}
