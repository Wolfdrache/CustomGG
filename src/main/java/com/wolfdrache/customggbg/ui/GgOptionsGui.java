package com.wolfdrache.customggbg.ui;

import com.wolfdrache.customggbg.managers.GgReplaceManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.UUID;

public class GgOptionsGui implements Listener {
    private final GgReplaceManager ggReplaceManager;

    public GgOptionsGui(GgReplaceManager ggReplaceManager) {
        this.ggReplaceManager = ggReplaceManager;
    }

    public void open(Player player){
        Inventory gui = Bukkit.createInventory(null, 27, "GG Options");
        gui.setItem(0, createOptionItem("gg", Material.PAPER));
        gui.setItem(1, createOptionItem("ggs", Material.PAPER));
        gui.setItem(2, createOptionItem("gg wp", Material.PAPER));
        gui.setItem(3, createOptionItem("good game", Material.PAPER));
        gui.setItem(4, createOptionItem("good game, well played", Material.PAPER));
        
        // Colored variants
        gui.setItem(9, createOptionItem("&agg", Material.LIME_CONCRETE));
        gui.setItem(10, createOptionItem("&bgg", Material.CYAN_CONCRETE));
        gui.setItem(11, createOptionItem("&6gg", Material.ORANGE_CONCRETE));
        gui.setItem(12, createOptionItem("&egood game", Material.YELLOW_CONCRETE));
        gui.setItem(13, createOptionItem("&awell played", Material.LIME_CONCRETE));
        gui.setItem(14, createOptionItem("&9gg", Material.BLUE_CONCRETE));
        gui.setItem(15, createOptionItem("&dgg wp", Material.MAGENTA_CONCRETE));
        
        player.openInventory(gui);
    }

    @EventHandler
    public void OnInventoryClick(InventoryClickEvent event) {
        if (event.getView().getTitle().equals("GG Options")) {
            event.setCancelled(true);
            Player player = (Player) event.getWhoClicked();
            UUID playerId = player.getUniqueId();
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem == null || clickedItem.getType() == Material.AIR) {
                return;
            }
            String option = clickedItem.getItemMeta().getDisplayName();
            ggReplaceManager.replaceGg(playerId, option);
            player.sendMessage("Your 'gg' message is now " + option);
        }
    }

    private ItemStack createOptionItem(String name, Material material) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
            item.setItemMeta(meta);
        }
        return item;
    }
}