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

public class BgOptionsGui implements Listener {
    private final GgReplaceManager ggReplaceManager;

    public BgOptionsGui(GgReplaceManager ggReplaceManager) {
        this.ggReplaceManager = ggReplaceManager;
    }

    public void open(Player player){
        Inventory gui = Bukkit.createInventory(null, 9, "BG Options");
        gui.setItem(0, createOptionItem("&4&lBGs", Material.PAPER));
        gui.setItem(1, createOptionItem("&c&lBad &4&lGame", Material.PAPER));
        gui.setItem(2, createOptionItem("&4&lSchlechtes &c&lSpiel", Material.PAPER));
        gui.setItem(3, createOptionItem("&4&lF&kuck&4&l!", Material.PAPER));
        gui.setItem(4, createOptionItem("&7&lHacker&4&l!!!", Material.PAPER));
        gui.setItem(5, createOptionItem("&7&lEs hat gelagged", Material.PAPER));
        gui.setItem(6, createOptionItem("&5&lUnverdient", Material.PAPER));
        gui.setItem(7, createOptionItem("&3&lIch habe doch getroffen!", Material.PAPER));
        gui.setItem(8, createOptionItem("&d&lKnapp", Material.PAPER));

        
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