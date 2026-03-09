package com.wolfdrache.customggbg.ui;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import com.wolfdrache.customggbg.managers.GgReplaceManager;

public class OwnGgGui implements Listener {
    private final GgReplaceManager ggReplaceManager;

    public OwnGgGui(GgReplaceManager ggReplaceManager) {
        this.ggReplaceManager = ggReplaceManager;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getView().getTitle().equals("Edit GG Replace")) {
            event.setCancelled(true);
            if (event.getRawSlot() == 0 && event.getCurrentItem() != null && event.getCurrentItem().getType() == Material.PAPER) {
                String newGgReplace = event.getCurrentItem().getItemMeta().getDisplayName();
                ggReplaceManager.setGgReplace(newGgReplace);
                event.getWhoClicked().sendMessage(ChatColor.GREEN + "GG Replace updated to: " + newGgReplace);
                event.getWhoClicked().closeInventory();
            }
        }
    }

    public void open(Player player){
        AnvilInventory anvil = (AnvilInventory) Bukkit.createInventory(player, 9, "Edit GG Replace");
        ItemStack paper = new ItemStack(Material.PAPER);
        ItemMeta meta = paper.getItemMeta();
        meta.setDisplayName(ChatColor.GREEN + "Enter new GG Replace");
        paper.setItemMeta(meta);
        anvil.setItem(0, paper);
        player.openInventory(anvil);
    }
}