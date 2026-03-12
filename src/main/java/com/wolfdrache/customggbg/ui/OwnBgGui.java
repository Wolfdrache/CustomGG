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
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.UUID;

public class OwnBgGui implements Listener {
    private final GgReplaceManager ggReplaceManager;

    public OwnBgGui(GgReplaceManager ggReplaceManager) {
        this.ggReplaceManager = ggReplaceManager;
    }

    public void open(Player player) {
        OwnBgInventoryHolder holder = new OwnBgInventoryHolder();
        Inventory anvilGui = Bukkit.createInventory(holder, InventoryType.ANVIL);
        holder.setInventory(anvilGui);
        anvilGui.setItem(0, createInputItem());
        player.openInventory(anvilGui);
    }

    @EventHandler
    public void onAnvilPrepare(PrepareAnvilEvent event) {
        if (!isOwnBgInventory(event.getView().getTopInventory())) {
            return;
        }

        String newName = event.getInventory().getRenameText();
        if (newName == null || newName.trim().isEmpty()) {
            event.setResult(null);
            return;
        }

        ItemStack result = new ItemStack(Material.PAPER);
        ItemMeta meta = result.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', newName.trim()));
            result.setItemMeta(meta);
        }
        event.setResult(result);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!isOwnBgInventory(event.getView().getTopInventory())) {
            return;
        }

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        event.setCancelled(true);

        if (event.getRawSlot() != 2) {
            return;
        }

        ItemStack resultItem = event.getCurrentItem();
        if (resultItem == null || resultItem.getType() != Material.PAPER) {
            return;
        }

        String displayName = resultItem.getItemMeta() != null ? resultItem.getItemMeta().getDisplayName() : null;
        if (displayName == null || displayName.trim().isEmpty()) {
            player.sendMessage(ChatColor.RED + "Please enter your custom bg text in the anvil input field.");
            return;
        }

        UUID playerId = player.getUniqueId();
        ggReplaceManager.replaceBg(playerId, displayName);
        player.sendMessage(ChatColor.GREEN + "Your custom BG message has been set to: " + displayName);
        player.closeInventory();
    }

    private boolean isOwnBgInventory(Inventory inventory) {
        return inventory != null && inventory.getHolder() instanceof OwnBgInventoryHolder;
    }

    private ItemStack createInputItem() {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("");
            item.setItemMeta(meta);
        }
        return item;
    }

    private static final class OwnBgInventoryHolder implements InventoryHolder {
        private Inventory inventory;

        private void setInventory(Inventory inventory) {
            this.inventory = inventory;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}