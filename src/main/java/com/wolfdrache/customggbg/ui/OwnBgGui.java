package com.wolfdrache.customggbg.ui;

import com.wolfdrache.customggbg.managers.GgReplaceManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.UUID;

public class OwnBgGui implements Listener{
    private final GgReplaceManager ggReplaceManager;

    public OwnBgGui(GgReplaceManager ggReplaceManager) {
        this.ggReplaceManager = ggReplaceManager;
    }

    public void open(Player player) {
        Inventory anvilGui = Bukkit.createInventory(player, InventoryType.ANVIL);
        anvilGui.setItem(0, createPlaceholderItem());
        player.openInventory(anvilGui);
    }

    @EventHandler
    public void onAnvilPrepare(PrepareAnvilEvent event) {
        if (event.getInventory().getType() != InventoryType.ANVIL) return;

        String newName = event.getInventory().getRenameText();
        if (newName == null || newName.trim().isEmpty()) return;

        ItemStack result = new ItemStack(Material.NAME_TAG);
		ItemMeta meta = result.getItemMeta();
		if (meta != null) {
			meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', newName.trim()));
			result.setItemMeta(meta);
		}
		event.setResult(result);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getInventory().getType() != InventoryType.ANVIL) return;
        if (event.getCurrentItem() == null || event.getCurrentItem().getType() == Material.AIR) return;

        if (event.getCurrentItem().getType() == Material.NAME_TAG) {
            event.setCancelled(true);
            Player player = (Player) event.getWhoClicked();
            UUID playerId = player.getUniqueId();
            ItemStack resultItem = event.getCurrentItem();
            String displayName = resultItem.getItemMeta() != null ? resultItem.getItemMeta().getDisplayName() : null;
            if (displayName != null) {
                ggReplaceManager.replaceBg(playerId, displayName);
                player.closeInventory();
            }
        }
    }

    private ItemStack createPlaceholderItem() {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("");
            item.setItemMeta(meta);
        }
        return item;
    }
}