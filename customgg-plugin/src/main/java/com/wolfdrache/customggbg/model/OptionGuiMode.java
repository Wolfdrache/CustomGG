package com.wolfdrache.customggbg.model;

public enum OptionGuiMode {
    GG(true, false),
    BG(false, false),
    EditGG(true, true),
    EditBG(false, true);

    OptionGuiMode(boolean isGG, boolean isEdit) {
        this.isGG = isGG;
        this.isEdit = isEdit;
    }

    public final boolean isGG;
    public final boolean isEdit;
}
