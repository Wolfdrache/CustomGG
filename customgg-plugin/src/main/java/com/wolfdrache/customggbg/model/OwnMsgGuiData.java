package com.wolfdrache.customggbg.model;

import org.bukkit.inventory.ItemStack;

public class OwnMsgGuiData {
    public String text;
    public OwnMsgGuiMode mode;
    public ItemStack[] inventoryItems;
    public boolean completedEditRename;

    public OwnMsgGuiData(String text, OwnMsgGuiMode mode, ItemStack[] inventoryItems) {
        this.text = text;
        this.mode = mode;
        this.inventoryItems = inventoryItems;
        this.completedEditRename = false;
    }
}
