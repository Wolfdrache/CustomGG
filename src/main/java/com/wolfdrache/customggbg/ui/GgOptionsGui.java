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
        Inventory gui = Bukkit.createInventory(null, 9, "GG Options");
        gui.setItem(0, createOptionItem("&2&lGGs", Material.PAPER));
        gui.setItem(1, createOptionItem("&a&lGood &2&lGame", Material.PAPER));
        gui.setItem(2, createOptionItem("&2&lGutes &a&lSpiel", Material.PAPER));
        gui.setItem(3, createOptionItem("&2&lGG &5&leZ", Material.PAPER));
        gui.setItem(4, createOptionItem("&a&lGG &6&lwp", Material.PAPER));
        gui.setItem(5, createOptionItem("&e&lWell &6&lPlayed", Material.PAPER));
        gui.setItem(6, createOptionItem("&6&lDie Coins", Material.PAPER));
        gui.setItem(7, createOptionItem("&3&lSkill", Material.PAPER));
        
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
            player.closeInventory();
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