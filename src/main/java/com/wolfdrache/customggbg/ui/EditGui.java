package com.wolfdrache.customggbg.ui;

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
import com.wolfdrache.customggbg.model.OwnMsgGuiMode;
import com.wolfdrache.customggbg.model.ReplaceTextModel;

public class EditGui implements Listener {

    private final FileManager fileManager;

    private final Map<UUID, ReplaceTextModel> playerOriginalModel = new HashMap<>();
    private final Map<UUID, ReplaceTextModel> playerEditingModel = new HashMap<>();

    private final OwnMessageGui ownMessageGui;

    public EditGui(FileManager fileManager, OwnMessageGui ownMessageGui) {
        this.fileManager = fileManager;
        this.ownMessageGui = ownMessageGui;
    }

    public void reopen(Player player, ReplaceTextModel newModel) {
        playerEditingModel.put(player.getUniqueId(), newModel);
        open(player, newModel);
    }

    public void firstOpen(Player player, ReplaceTextModel model) {
        playerOriginalModel.put(player.getUniqueId(), model);
        ReplaceTextModel editingModel = new ReplaceTextModel(model.getText(), model.getIsGg(), model.getIsSpecial());
        playerEditingModel.put(player.getUniqueId(), editingModel);
        open(player, model);
    }
    
    private void open(Player player, ReplaceTextModel editedTextModel) {

        ReplaceTextModel originalModel = playerOriginalModel.get(player.getUniqueId());

        Inventory editInventory = Bukkit.createInventory(null, 36, ChatColor.translateAlternateColorCodes('&', "&6&lEdit Option"));

        ItemStack originalTextItem = getModelItem(originalModel);

        ItemStack editedTextItem = getModelItem(editedTextModel);

        ItemStack renameItem;
        if (editedTextModel.getText().length() > 50){
            renameItem = new ItemStack(Material.REDSTONE_BLOCK);
            ItemMeta renameMeta = renameItem.getItemMeta();
            renameMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&c&lText Too Long"));
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.GRAY + "The text exceeds the 50 character limit.");
            lore.add(ChatColor.GRAY + "Delete and create new per command.");
            renameMeta.setLore(lore);
            renameItem.setItemMeta(renameMeta);
        } else {
            renameItem = new ItemStack(Material.ANVIL);
            ItemMeta renameMeta = renameItem.getItemMeta();
            renameMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&e&lRename Option"));
            renameItem.setItemMeta(renameMeta);
        }

        ItemStack nameTagIsSpecial = new ItemStack(Material.NAME_TAG);
        ItemMeta nameTagIsSpecialMeta = nameTagIsSpecial.getItemMeta();
        nameTagIsSpecialMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&e&lToggle Special"));
        nameTagIsSpecial.setItemMeta(nameTagIsSpecialMeta);
        ItemStack toggleIsSpecial;
        if (editedTextModel.getIsSpecial()) {
            toggleIsSpecial = new ItemStack(Material.GREEN_WOOL);
        } else {
            toggleIsSpecial = new ItemStack(Material.RED_WOOL);
        }
        ItemMeta toggleIsSpecialMeta = toggleIsSpecial.getItemMeta();
        toggleIsSpecialMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&e&lIs Special: " + (editedTextModel.getIsSpecial() ? "Yes" : "No")));
        toggleIsSpecial.setItemMeta(toggleIsSpecialMeta);

        ItemStack saveItem = new ItemStack(Material.EMERALD);
        ItemMeta saveItemMeta = saveItem.getItemMeta();
        saveItemMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&a&lSave Changes"));
        saveItem.setItemMeta(saveItemMeta);

        ItemStack cancleItem = new ItemStack(Material.MAGMA_CREAM);
        ItemMeta cancleItemMeta = cancleItem.getItemMeta();
        cancleItemMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&c&lCancel"));
        cancleItem.setItemMeta(cancleItemMeta);

        ItemStack deleteItem = new ItemStack(Material.BARRIER);
        ItemMeta deleteItemMeta = deleteItem.getItemMeta();
        deleteItemMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&c&lDelete Option"));
        deleteItem.setItemMeta(deleteItemMeta);

        /*
            * Inventory Layout:
            * [00] [01] [02] [03] [04] [05] [06] [07] [08]
            * [09] [10] [11] [12] [13] [14] [15] [16] [17]
            * [18] [19] [20] [21] [22] [23] [24] [25] [26]
            * [27] [28] [29] [30] [31] [32] [33] [34] [35]
            
            * [00] [01] [02] [XX] [04] [XX] [06] [07] [08]
            * [09] [10] [XX] [12] [13] [14] [XX] [XX] [17]
            * [18] [19] [20] [21] [XX] [23] [24] [25] [26]
            * [27] [28] [XX] [30] [31] [32] [XX] [34] [35]
        */

        editInventory.setItem(3, originalTextItem);
        editInventory.setItem(5, editedTextItem);
        editInventory.setItem(15, nameTagIsSpecial);
        editInventory.setItem(16, toggleIsSpecial);
        editInventory.setItem(11, renameItem);
        editInventory.setItem(29, cancleItem);
        editInventory.setItem(33, saveItem);
        editInventory.setItem(22, deleteItem);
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
            ReplaceTextModel editingModel;
            if (!playerEditingModel.containsKey(player.getUniqueId())){
                editingModel = playerOriginalModel.get(player.getUniqueId());
            } else {
                editingModel = playerEditingModel.get(player.getUniqueId());
            }
            openRenameGui(player, editingModel);
        } else if (displayName.equals(ChatColor.translateAlternateColorCodes('&', "&e&lToggle Special")) ||
                   displayName.equals(ChatColor.translateAlternateColorCodes('&', "&e&lIs Special: Yes")) ||
                   displayName.equals(ChatColor.translateAlternateColorCodes('&', "&e&lIs Special: No"))) {
            toggleIsSpecial(player);
        } else if (displayName.equals(ChatColor.translateAlternateColorCodes('&', "&a&lSave Changes"))) {
            saveChanges(player);
        } else if (displayName.equals(ChatColor.translateAlternateColorCodes('&', "&c&lCancel"))) {
            player.closeInventory();
        } else if (displayName.equals(ChatColor.translateAlternateColorCodes('&', "&c&lDelete Option"))) {
            deleteOption(player);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        if (!event.getView().getTitle().equals(ChatColor.translateAlternateColorCodes('&', "&6&lEdit Option"))) return;
        
        playerEditingModel.remove(player.getUniqueId());
    }


    private void deleteOption(Player player) {
        if (!player.hasPermission("customggbg.deleteoption")) {
            player.sendMessage(ChatColor.RED + "You don't have permission to delete options!");
            return;
        }
        ReplaceTextModel originalModel = playerOriginalModel.get(player.getUniqueId());
        fileManager.removeOption(originalModel);
        player.sendMessage(ChatColor.GREEN + "Option deleted successfully!");
        player.closeInventory();
    }

    private void openRenameGui(Player player, ReplaceTextModel model) {
        player.closeInventory();
        if (model.getIsSpecial()) {
            ownMessageGui.open(player, model.getText(), model.getIsGg() ? OwnMsgGuiMode.EditSpecialGG : OwnMsgGuiMode.EditSpecialBG);
        } else {
            ownMessageGui.open(player, model.getText(), model.getIsGg() ? OwnMsgGuiMode.EditGG : OwnMsgGuiMode.EditBG);
        }
    }

    private ItemStack getModelItem(ReplaceTextModel model) {
        ItemStack item;
        if (model.getIsSpecial()) {
            item = new ItemStack(Material.NAME_TAG);
        } else {
            item = new ItemStack(Material.PAPER);
        }
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', model.getText()));
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Type: " + ChatColor.WHITE + (model.getIsGg() ? "GG" : "BG"));
        lore.add(ChatColor.GRAY + "Special: " + ChatColor.WHITE + (model.getIsSpecial() ? "Yes" : "No"));
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private void saveChanges(Player player) {
        ReplaceTextModel originalModel = playerOriginalModel.get(player.getUniqueId());
        ReplaceTextModel editingModel = playerEditingModel.get(player.getUniqueId());
        if (editingModel == null) return;

        fileManager.replaceTextModel(originalModel, editingModel);
        player.closeInventory();
        player.sendMessage(ChatColor.GREEN + "Changes saved successfully!");
        playerOriginalModel.remove(player.getUniqueId());
        playerEditingModel.remove(player.getUniqueId());
    }

    private void toggleIsSpecial(Player player) {
        ReplaceTextModel editingModel;
        if (!playerEditingModel.containsKey(player.getUniqueId())){
            //editingModel = playerOriginalModel.get(player.getUniqueId());
            editingModel = new ReplaceTextModel(playerOriginalModel.get(player.getUniqueId()).getText(), playerOriginalModel.get(player.getUniqueId()).getIsGg(), !playerOriginalModel.get(player.getUniqueId()).getIsSpecial());
        } else {
            editingModel = playerEditingModel.get(player.getUniqueId());
        }
        editingModel.setIsSpecial(!editingModel.getIsSpecial());
        player.getOpenInventory().getItem(16).setType(editingModel.getIsSpecial() ? Material.GREEN_WOOL : Material.RED_WOOL);
        ItemMeta toggleIsSpecialMeta = player.getOpenInventory().getItem(16).getItemMeta();
        toggleIsSpecialMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&e&lIs Special: " + (editingModel.getIsSpecial() ? "Yes" : "No")));
        player.getOpenInventory().getItem(16).setItemMeta(toggleIsSpecialMeta);
        playerEditingModel.put(player.getUniqueId(), editingModel);
        player.getOpenInventory().setItem(5, getModelItem(editingModel));
    }
}
