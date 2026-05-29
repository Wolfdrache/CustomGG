package com.wolfdrache.customggbg.model;

public enum OwnMsgGuiMode {
    GG(true, false, false, false),
    BG(false, false, false, false),
    AddGG(true, false, true, false),
    AddBG(false, false, true, false),
    AddSpecialGG(true, true, true, false),
    AddSpecialBG(false, true, true, false),
    EditGG(true, false, false, true),
    EditBG(false, false, false, true),
    EditSpecialGG(true, true, false, true),
    EditSpecialBG(false, true, false, true);

    OwnMsgGuiMode(boolean isGG, boolean isSpecial, boolean isAdd, boolean isEdit) {
        this.isGG = isGG;
        this.isSpecial = isSpecial;
        this.isAdd = isAdd;
        this.isEdit = isEdit;
    }

    public final boolean isGG;
    public final boolean isSpecial;
    public final boolean isAdd;
    public final boolean isEdit;
}
