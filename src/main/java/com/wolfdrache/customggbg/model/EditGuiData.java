package com.wolfdrache.customggbg.model;

import org.bukkit.inventory.Inventory;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class EditGuiData {
    @Nonnull
    public ReplaceTextModel original;

    @Nonnull
    public ReplaceTextModel edited;

    @Nullable
    public Inventory inventory;

    public EditGuiData(ReplaceTextModel original) {
        this.original = original;
        this.edited = new ReplaceTextModel(original.text, original.isGg, original.isSpecial);
        this.inventory = null;
    }
}
