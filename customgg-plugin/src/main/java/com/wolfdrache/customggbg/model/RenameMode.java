package com.wolfdrache.customggbg.model;

public enum RenameMode {
    GG(true, false),
    BG(false, false),
    SpecialGG(true, true),
    SpecialBG(false, true);
    
    RenameMode(boolean isGG, boolean isSpecial){
        this.isGG = isGG;
        this.isSpecial = isSpecial;
    }

    public final boolean isGG;
    public final boolean isSpecial;
}
