package com.wolfdrache.customggbg.model;

import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EditGuiData {
    @NotNull
    public ReplaceTextModel original;

    @NotNull
    public ReplaceTextModel edited;

    @Nullable
    public Inventory inventory;

    public EditGuiData(ReplaceTextModel original) {
        this.original = original;
        this.edited = new ReplaceTextModel(original.text, original.isGg, original.isSpecial);
        this.inventory = null;
    }
}
