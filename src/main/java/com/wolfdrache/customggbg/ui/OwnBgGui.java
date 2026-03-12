package com.wolfdrache.customggbg.ui;

import com.wolfdrache.customggbg.managers.GgReplaceManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import com.wolfdrache.customggbg.CustomGgBg;

import java.util.UUID;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class OwnBgGui implements Listener {
    private static final String OWN_BG_TITLE = ChatColor.translateAlternateColorCodes('&', "&6&lEnter Your Custom BG Text");
    private final GgReplaceManager ggReplaceManager;
    private final CustomGgBg plugin;
    private final Set<UUID> activeOwnBgSessions = ConcurrentHashMap.newKeySet();

    public OwnBgGui(GgReplaceManager ggReplaceManager, CustomGgBg plugin) {
        this.ggReplaceManager = ggReplaceManager;
        this.plugin = plugin;
    }

    public void open(Player player) {
        OwnBgInventoryHolder holder = new OwnBgInventoryHolder();
        Inventory anvilGui = Bukkit.createInventory(holder, InventoryType.ANVIL, OWN_BG_TITLE);
        holder.setInventory(anvilGui);
        anvilGui.setItem(0, createInputItem());
        activeOwnBgSessions.add(player.getUniqueId());
        player.openInventory(anvilGui);
    }

    @EventHandler
    public void onAnvilPrepare(PrepareAnvilEvent event) {
        plugin.getLogger().info("Anvil GUI opened by: " + event.getView().getPlayer().getName());
        UUID playerId = event.getView().getPlayer().getUniqueId();
        if (!isOwnBgInventory(event.getView().getTopInventory(), playerId, event.getView().getTitle())) {
            return;
        }

        AnvilInventory anvilInventory = event.getInventory();
        String renameText = anvilInventory.getRenameText();
        anvilInventory.setRepairCost(0);
        if (renameText == null || renameText.trim().isEmpty()) {
            event.setResult(null);
            return;
        }

        ItemStack result = new ItemStack(Material.PAPER);
        ItemMeta meta = result.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', renameText.trim()));
            result.setItemMeta(meta);
        }
        event.setResult(result);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        plugin.getLogger().info("Inventory click detected by: " + event.getWhoClicked().getName() + " in inventory: " + event.getView().getTitle());
        plugin.getLogger().info("Event inventory type: " + event.getInventory().getType() + ", top inventory type: " + event.getView().getTopInventory().getType());
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (!isOwnBgInventory(event.getView().getTopInventory(), player.getUniqueId(), event.getView().getTitle())) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getInventory().getType() == InventoryType.ANVIL)) {
            return;
        }
        AnvilInventory anvilInventory = (AnvilInventory) event.getInventory();

        if (event.getRawSlot() != 2) {
            return;
        }

        String customMessage = anvilInventory.getRenameText();
        if (customMessage == null || customMessage.trim().isEmpty()) {
            player.sendMessage(ChatColor.RED + "Please enter your custom bg text in the anvil input field.");
            return;
        }

        UUID playerId = player.getUniqueId();
        String trimmedMessage = customMessage.trim();
        ggReplaceManager.replaceBg(playerId, trimmedMessage);
        player.sendMessage(ChatColor.GREEN + "Your custom BG message has been set to: " + ChatColor.translateAlternateColorCodes('&', trimmedMessage));
        player.closeInventory();
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }

        if (isOwnBgInventory(event.getView().getTopInventory(), player.getUniqueId(), event.getView().getTitle())) {
            activeOwnBgSessions.remove(player.getUniqueId());
        }
    }

    private boolean isOwnBgInventory(Inventory inventory, UUID playerId, String title) {
        boolean holderMatch = inventory != null && inventory.getHolder() instanceof OwnBgInventoryHolder;
        boolean sessionMatch = inventory != null
                && inventory.getType() == InventoryType.ANVIL
                && activeOwnBgSessions.contains(playerId)
                && OWN_BG_TITLE.equals(title);
        return holderMatch || sessionMatch;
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