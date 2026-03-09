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

public class GgOptionsGui implements Listener {
    private final GgReplaceManager ggReplaceManager;

    public GgOptionsGui(GgReplaceManager ggReplaceManager) {
        this.ggReplaceManager = ggReplaceManager;
    }

    public void open(Player player){
        Inventory gui = Bukkit.createInventory(null, 9, "GG Options");
        gui.setItem(0, createOptionItem("gg", Material.PAPER));
        gui.setItem(1, createOptionItem("ggs", Material.PAPER));
        gui.setItem(2, createOptionItem("gg wp", Material.PAPER));
        gui.setItem(3, createOptionItem("good game", Material.PAPER));
        gui.setItem(4, createOptionItem("good game, well played", Material.PAPER));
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
            meta.setDisplayName(name);
            item.setItemMeta(meta);
        }
        return item;
    }
}