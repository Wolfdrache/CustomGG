package com.wolfdrache.customggbg.model;

import org.bukkit.inventory.ItemStack;

public class OwnMsgGuiData {
    private String text;
    private OwnMsgGuiMode mode;
    private ItemStack[] inventoryItems;

    public OwnMsgGuiData(String text, OwnMsgGuiMode mode, ItemStack[] inventoryItems) {
        this.text = text;
        this.mode = mode;
        this.inventoryItems = inventoryItems;
    }

    public String getText() {
        return text;
    }
    public OwnMsgGuiMode getMode() {
        return mode;
    }
    public ItemStack[] getInventoryItems() {
        return inventoryItems;
    }
    public void setText(String text) {
        this.text = text;
    }
}
