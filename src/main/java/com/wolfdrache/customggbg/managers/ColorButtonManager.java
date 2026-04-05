package com.wolfdrache.customggbg.managers;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;

public class ColorButtonManager {
    
    private static final List<Object[]> colorBlocks = List.of(
        new Object[]{10, Material.BLUE_WOOL, "&9&l", ChatColor.BLUE + "Blue"},
        new Object[]{11, Material.BLUE_CONCRETE, "&1&l", ChatColor.DARK_BLUE + "Dark Blue"},
        new Object[]{12, Material.PURPLE_CONCRETE, "&5&l", ChatColor.DARK_PURPLE + "Purple"},
        new Object[]{13, Material.LIGHT_GRAY_CONCRETE, "&7&l", ChatColor.GRAY + "Gray"},
        new Object[]{14, Material.RED_TERRACOTTA, "&c&l", ChatColor.RED + "Red"},
        new Object[]{15, Material.YELLOW_WOOL, "&e&l", ChatColor.YELLOW + "Yellow"},
        new Object[]{16, Material.GREEN_TERRACOTTA, "&2&l", ChatColor.DARK_GREEN + "Dark Green"},
        new Object[]{19, Material.CYAN_CONCRETE, "&3&l", ChatColor.AQUA + "Cyan"},
        new Object[]{20, Material.LIGHT_BLUE_CONCRETE, "&b&l", ChatColor.AQUA + "Light Blue"},
        new Object[]{21, Material.MAGENTA_CONCRETE, "&d&l", ChatColor.LIGHT_PURPLE + "Magenta"},
        new Object[]{22, Material.GRAY_CONCRETE, "&8&l", ChatColor.DARK_GRAY + "Dark Gray"},
        new Object[]{23, Material.RED_CONCRETE, "&4&l", ChatColor.DARK_RED + "Dark Red"},
        new Object[]{24, Material.YELLOW_TERRACOTTA, "&6&l", ChatColor.GOLD + "Gold"},
        new Object[]{25, Material.LIME_CONCRETE, "&a&l", ChatColor.GREEN + "Lime"},
        new Object[]{31, Material.WHITE_WOOL, "&f&l", ChatColor.WHITE + "White"}
    );

    public static void giveColorBlocks(Player player) {
        for (Object[] colorBlock : colorBlocks) {
            addColorBlock(player, (int) colorBlock[0], (Material) colorBlock[1], (String) colorBlock[2], (String) colorBlock[3]);
        }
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