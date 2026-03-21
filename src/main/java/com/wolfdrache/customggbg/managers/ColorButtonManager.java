package com.wolfdrache.customggbg.managers;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class ColorButtonManager {
    // 🎨 COLOR BLOCKS
    public void giveColorBlocks(Player player) {
        addColorBlock(player, 10, Material.RED_WOOL, "&c&l", ChatColor.RED + "Red");
        addColorBlock(player, 11, Material.BLUE_WOOL, "&9&l", ChatColor.BLUE + "Blue");
        addColorBlock(player, 12, Material.GREEN_WOOL, "&a&l", ChatColor.GREEN + "Green");
        addColorBlock(player, 14, Material.YELLOW_WOOL, "&e&l", ChatColor.YELLOW + "Yellow");
        addColorBlock(player, 16, Material.WHITE_WOOL, "&f&l", ChatColor.WHITE + "White");
        addColorBlock(player, 17, Material.BLUE_CONCRETE, "&1&l", ChatColor.DARK_BLUE + "Dark Blue");
        addColorBlock(player, 18, Material.GREEN_CONCRETE, "&2&l", ChatColor.DARK_GREEN + "Dark Green");
        addColorBlock(player, 19, Material.CYAN_CONCRETE, "&3&l", ChatColor.AQUA + "Cyan");
        addColorBlock(player, 20, Material.RED_CONCRETE, "&4&l", ChatColor.DARK_RED + "Dark Red");
        addColorBlock(player, 21, Material.PURPLE_CONCRETE, "&5&l", ChatColor.DARK_PURPLE + "Dark Purple");
        addColorBlock(player, 22, Material.ORANGE_CONCRETE, "&6&l", ChatColor.GOLD + "Gold");
        addColorBlock(player, 23, Material.GRAY_CONCRETE, "&7&l", ChatColor.GRAY + "Gray");
        addColorBlock(player, 24, Material.LIGHT_GRAY_CONCRETE, "&8&l", ChatColor.DARK_GRAY + "Dark Gray");
        addColorBlock(player, 25, Material.BLACK_CONCRETE, "&0&l", ChatColor.BLACK + "Black");
        addColorBlock(player, 26, Material.PINK_CONCRETE, "&d&l", ChatColor.LIGHT_PURPLE + "Pink");
        addColorBlock(player, 27, Material.LIME_CONCRETE, "&a&l", ChatColor.GREEN + "Lime");
    }

    private void addColorBlock(Player player, int slot, Material mat, String code, String name) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(name);
        meta.setLore(Arrays.asList(
                ChatColor.GRAY + "Click to insert:",
                ChatColor.YELLOW + code
        ));

        item.setItemMeta(meta);
        player.getInventory().setItem(slot, item);
    }
}