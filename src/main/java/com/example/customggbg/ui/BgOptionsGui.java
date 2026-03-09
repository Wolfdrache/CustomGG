package com.example.customggbg.ui;

import com.example.customggbg.managers.GgReplaceManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryClickEvent;
import java.util.UUID;

public class BgOptionsGui implements Listener {
    private final GgReplaceManager ggReplaceManager;

    public BgOptionsGui(GgReplaceManager ggReplaceManager) {
        this.ggReplaceManager = ggReplaceManager;
    }

    public void open(Player player){
        Inventory gui = Bukkit.createInventory(null, 27, "BG Options");
        gui.setItem(0, createOptionItem("bg", Material.PAPER));
        gui.setItem(1, createOptionItem("bgs", Material.PAPER));
        gui.setItem(2, createOptionItem("undeserved", Material.PAPER));
        gui.setItem(3, createOptionItem("bad game", Material.PAPER));
        gui.setItem(4, createOptionItem("bad game, undeserved", Material.PAPER));
        
        // Colored variants
        gui.setItem(9, createOptionItem("&cbg", Material.RED_CONCRETE));
        gui.setItem(10, createOptionItem("&4bad game", Material.DARK_RED_CONCRETE));
        gui.setItem(11, createOptionItem("&cundeserved", Material.RED_CONCRETE));
        gui.setItem(12, createOptionItem("&6oof", Material.ORANGE_CONCRETE));
        gui.setItem(13, createOptionItem("&crip", Material.RED_CONCRETE));
        gui.setItem(14, createOptionItem("&8gg", Material.DARK_GRAY_CONCRETE));
        gui.setItem(15, createOptionItem("&4F", Material.DARK_RED_CONCRETE));
        
        player.openInventory(gui);
    }

    @EventHandler
    public void OnInventoryClick(InventoryClickEvent event) {
        if (event.getView().getTitle().equals("BG Options")) {
            event.setCancelled(true);
            Player player = (Player) event.getWhoClicked();
            UUID playerId = player.getUniqueId();
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem == null || clickedItem.getType() == Material.AIR) {
                return;
            }
            String option = clickedItem.getItemMeta().getDisplayName();
            ggReplaceManager.replaceBg(playerId, option);
            player.sendMessage("Your 'bg' message is now " + option);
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