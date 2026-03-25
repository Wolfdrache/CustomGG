package com.wolfdrache.customggbg.managers;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public abstract class ColorButtonManager {
    // 🎨 COLOR BLOCKS
    public static void giveColorBlocks(Player player) {
        addColorBlock(player, 10, Material.BLUE_WOOL, "&9&l", ChatColor.BLUE + "Blue");
        addColorBlock(player, 11, Material.BLUE_CONCRETE, "&1&l", ChatColor.DARK_BLUE + "Dark Blue");
        addColorBlock(player, 12, Material.PURPLE_CONCRETE, "&5&l", ChatColor.DARK_PURPLE + "Purple");
        addColorBlock(player, 13, Material.LIGHT_GRAY_CONCRETE, "&7&l", ChatColor.GRAY + "Gray");
        addColorBlock(player, 14, Material.RED_TERRACOTTA, "&c&l", ChatColor.RED + "Red");
        addColorBlock(player, 15, Material.YELLOW_WOOL, "&e&l", ChatColor.YELLOW + "Yellow");
        addColorBlock(player, 16, Material.GREEN_TERRACOTTA, "&2&l", ChatColor.DARK_GREEN + "Dark Green");

        addColorBlock(player, 19, Material.CYAN_CONCRETE, "&3&l", ChatColor.AQUA + "Cyan");
        addColorBlock(player, 20, Material.LIGHT_BLUE_CONCRETE, "&b&l", ChatColor.AQUA + "Light Blue");
        addColorBlock(player, 21, Material.MAGENTA_CONCRETE, "&d&l", ChatColor.LIGHT_PURPLE + "MAGENTA");
        addColorBlock(player, 22, Material.GRAY_CONCRETE, "&8&l", ChatColor.DARK_GRAY + "Dark Gray");

        addColorBlock(player, 23, Material.RED_CONCRETE, "&4&l", ChatColor.DARK_RED + "Dark Red");
        addColorBlock(player, 24, Material.YELLOW_TERRACOTTA, "&6&l", ChatColor.GOLD + "Gold");
        addColorBlock(player, 25, Material.LIME_CONCRETE, "&a&l", ChatColor.GREEN + "Lime");
        addColorBlock(player, 31, Material.WHITE_WOOL, "&f&l", ChatColor.WHITE + "White");
    }

    private static void addColorBlock(Player player, int slot, Material mat, String code, String name) {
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