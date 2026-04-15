package com.wolfdrache.customggbg.managers;

import net.kyori.adventure.text.Component;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class ColorButtonManager {

    private record ColorBlockData(int index, Material material, String code, String displayName) {}
    
    private static final List<ColorBlockData> colorBlocks = List.of(
        new ColorBlockData(10, Material.BLUE_WOOL, "&9&l", ChatColor.BLUE + "Blue"),
        new ColorBlockData(11, Material.BLUE_CONCRETE, "&1&l", ChatColor.DARK_BLUE + "Dark Blue"),
        new ColorBlockData(12, Material.PURPLE_CONCRETE, "&5&l", ChatColor.DARK_PURPLE + "Purple"),
        new ColorBlockData(13, Material.LIGHT_GRAY_CONCRETE, "&7&l", ChatColor.GRAY + "Gray"),
        new ColorBlockData(14, Material.RED_TERRACOTTA, "&c&l", ChatColor.RED + "Red"),
        new ColorBlockData(15, Material.YELLOW_WOOL, "&e&l", ChatColor.YELLOW + "Yellow"),
        new ColorBlockData(16, Material.GREEN_TERRACOTTA, "&2&l", ChatColor.DARK_GREEN + "Dark Green"),
        new ColorBlockData(19, Material.CYAN_CONCRETE, "&3&l", ChatColor.AQUA + "Cyan"),
        new ColorBlockData(20, Material.LIGHT_BLUE_CONCRETE, "&b&l", ChatColor.AQUA + "Light Blue"),
        new ColorBlockData(21, Material.MAGENTA_CONCRETE, "&d&l", ChatColor.LIGHT_PURPLE + "Magenta"),
        new ColorBlockData(22, Material.GRAY_CONCRETE, "&8&l", ChatColor.DARK_GRAY + "Dark Gray"),
        new ColorBlockData(23, Material.RED_CONCRETE, "&4&l", ChatColor.DARK_RED + "Dark Red"),
        new ColorBlockData(24, Material.YELLOW_TERRACOTTA, "&6&l", ChatColor.GOLD + "Gold"),
        new ColorBlockData(25, Material.LIME_CONCRETE, "&a&l", ChatColor.GREEN + "Lime"),
        new ColorBlockData(31, Material.WHITE_WOOL, "&f&l", ChatColor.WHITE + "White")
    );

    public static final List<Material> colorBlockMaterials = colorBlocks
            .stream()
            .map((cb) -> cb.material)
            .toList();

    public static void giveColorBlocks(Player player) {
        for (ColorBlockData colorBlock : colorBlocks) {
            addColorBlock(player, colorBlock.index, colorBlock.material, colorBlock.code, colorBlock.displayName);
        }
    }

    private static void addColorBlock(Player player, int slot, Material mat, String code, String name) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text(name));
        meta.lore(List.of(
            Component.text(ChatColor.GRAY + "Click to insert:"),
            Component.text(ChatColor.YELLOW + code)
        ));

        item.setItemMeta(meta);
        player.getInventory().setItem(slot, item);
    }
}