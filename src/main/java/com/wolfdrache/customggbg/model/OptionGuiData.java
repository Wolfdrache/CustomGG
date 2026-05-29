package com.wolfdrache.customggbg.model;

import org.bukkit.inventory.Inventory;

public record OptionGuiData(OptionGuiMode mode, int page, Inventory gui) {}
