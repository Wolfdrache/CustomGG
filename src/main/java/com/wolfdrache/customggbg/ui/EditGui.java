package com.wolfdrache.customggbg.ui;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import com.wolfdrache.customggbg.managers.FileManager;
import com.wolfdrache.customggbg.model.ReplaceTextModel;

public class EditGui implements Listener {

    private final FileManager fileManager;

    private final Map<UUID, ReplaceTextModel> playerOriginalModel = new HashMap<>();
    private final Map<UUID, ReplaceTextModel> playerEditingModel = new HashMap<>();

    public EditGui(FileManager fileManager) {
        this.fileManager = fileManager;
    }
    
    public void open(Player player, ReplaceTextModel originalTextModel) {
        Inventory editInventory = Bukkit.createInventory(null, 27, ChatColor.translateAlternateColorCodes('&', "&6&lEdit Option"));
        ItemStack originalTextItem;
        if (originalTextModel.getIsSpecial()){
            originalTextItem = new ItemStack(Material.NAME_TAG);
        } else {
            originalTextItem = new ItemStack(Material.PAPER);
        }
        ItemMeta originalTextMeta = originalTextItem.getItemMeta();
        originalTextMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&e&lOriginal Text"));
        List<String> originalTextLore = new ArrayList<>();
        originalTextLore.add(ChatColor.GRAY + "Text: " + ChatColor.WHITE + originalTextModel.getText());
        originalTextLore.add(ChatColor.GRAY + "Type: " + ChatColor.WHITE + (originalTextModel.getIsGg() ? "GG" : "BG"));
        originalTextLore.add(ChatColor.GRAY + "Special: " + ChatColor.WHITE + (originalTextModel.getIsSpecial() ? "Yes" : "No"));
        originalTextMeta.setLore(originalTextLore);
        originalTextItem.setItemMeta(originalTextMeta);

        ItemStack renameItem = new ItemStack(Material.ANVIL);
        ItemMeta renameMeta = renameItem.getItemMeta();
        renameMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&e&lRename Option"));
        renameItem.setItemMeta(renameMeta);

        ItemStack nameTagIsSpecial = new ItemStack(Material.NAME_TAG);
        ItemMeta nameTagIsSpecialMeta = nameTagIsSpecial.getItemMeta();
        nameTagIsSpecialMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&e&lToggle Special"));
        nameTagIsSpecial.setItemMeta(nameTagIsSpecialMeta);
        ItemStack toggleIsSpecial;
        if (originalTextModel.getIsSpecial()) {
            toggleIsSpecial = new ItemStack(Material.GREEN_WOOL);
        } else {
            toggleIsSpecial = new ItemStack(Material.RED_WOOL);
        }
        ItemMeta toggleIsSpecialMeta = toggleIsSpecial.getItemMeta();
        toggleIsSpecialMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&e&lIs Special: " + (originalTextModel.getIsSpecial() ? "Yes" : "No")));
        toggleIsSpecial.setItemMeta(toggleIsSpecialMeta);

        ItemStack saveItem = new ItemStack(Material.EMERALD);
        ItemMeta saveItemMeta = saveItem.getItemMeta();
        saveItemMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&a&lSave Changes"));
        saveItem.setItemMeta(saveItemMeta);

        ItemStack cancleItem = new ItemStack(Material.MAGMA_CREAM);
        ItemMeta cancleItemMeta = cancleItem.getItemMeta();
        cancleItemMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&c&lCancel"));
        cancleItem.setItemMeta(cancleItemMeta);

        /*
            * Inventory Layout:
            * [00] [01] [02] [03] [04] [05] [06] [07] [08]
            * [09] [10] [11] [12] [13] [14] [15] [16] [17]
            * [18] [19] [20] [21] [22] [23] [24] [25] [26]
        */

        editInventory.setItem(4, originalTextItem);
        editInventory.setItem(15, nameTagIsSpecial);
        editInventory.setItem(16, toggleIsSpecial);
        editInventory.setItem(11, renameItem);
        editInventory.setItem(21, cancleItem);
        editInventory.setItem(23, saveItem);

        player.openInventory(editInventory);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getClickedInventory() == null || event.getClickedInventory().getType() != InventoryType.CHEST) return;
        if (!event.getView().getTitle().equals(ChatColor.translateAlternateColorCodes('&', "&6&lEdit Option"))) return;

        event.setCancelled(true);
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || !clickedItem.hasItemMeta()) return;

        String displayName = clickedItem.getItemMeta().getDisplayName();
        if (displayName.equals(ChatColor.translateAlternateColorCodes('&', "&e&lRename Option"))) {
            // Handle rename logic
        } else if (displayName.equals(ChatColor.translateAlternateColorCodes('&', "&e&lToggle Special"))) {
            toggleIsSpecial(player);
        } else if (displayName.equals(ChatColor.translateAlternateColorCodes('&', "&a&lSave Changes"))) {
            saveChanges(player);
        } else if (displayName.equals(ChatColor.translateAlternateColorCodes('&', "&c&lCancel"))) {
            player.closeInventory();
            resetPlayer(player);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        if (!event.getView().getTitle().equals(ChatColor.translateAlternateColorCodes('&', "&6&lEdit Option"))) return;
        
        resetPlayer(player);
    }


    private void saveChanges(Player player) {
        ReplaceTextModel originalModel = playerOriginalModel.get(player.getUniqueId());
        ReplaceTextModel editingModel = playerEditingModel.get(player.getUniqueId());
        if (editingModel == null) return;

        fileManager.replaceTextModel(originalModel,editingModel);
        player.closeInventory();
        player.sendMessage(ChatColor.GREEN + "Changes saved successfully!");
        resetPlayer(player);
    }

    private void resetPlayer(Player player) {
        playerEditingModel.remove(player.getUniqueId());
        playerOriginalModel.remove(player.getUniqueId());
    }

    private void toggleIsSpecial(Player player) {
        ReplaceTextModel editingModel;
        if (!playerEditingModel.containsKey(player.getUniqueId())){
            editingModel = playerOriginalModel.get(player.getUniqueId());
        } else {
            editingModel = playerEditingModel.get(player.getUniqueId());
        }
        editingModel.setIsSpecial(!editingModel.getIsSpecial());
        player.getOpenInventory().getItem(16).setType(editingModel.getIsSpecial() ? Material.GREEN_WOOL : Material.RED_WOOL);
        ItemMeta toggleIsSpecialMeta = player.getOpenInventory().getItem(16).getItemMeta();
        toggleIsSpecialMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&e&lIs Special: " + (editingModel.getIsSpecial() ? "Yes" : "No")));
        player.getOpenInventory().getItem(16).setItemMeta(toggleIsSpecialMeta);
        playerEditingModel.put(player.getUniqueId(), editingModel);
    }
}
