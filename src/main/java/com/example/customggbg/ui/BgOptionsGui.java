package com.example.customggbg.ui;

import com.example.customggbg.managers.GgReplaceManager;
import org.bukkit.Bukkit;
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
        Inventory gui = Bukkit.createInventory(null, 9, "BG Options");
        gui.setItem(0, createOptionItem("bg", Material.PAPER));
        gui.setItem(1, createOptionItem("bgs", Material.PAPER));
        gui.setItem(2, createOptionItem("undeserved", Material.PAPER));
        gui.setItem(3, createOptionItem("bad game", Material.PAPER));
        gui.setItem(4, createOptionItem("bad game, undeserved", Material.PAPER));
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
            meta.setDisplayName(name);
            item.setItemMeta(meta);
        }
        return item;
    }
}