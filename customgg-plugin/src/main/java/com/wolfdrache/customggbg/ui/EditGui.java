package com.wolfdrache.customggbg.ui;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import com.wolfdrache.customggbg.model.EditGuiData;
import net.kyori.adventure.text.Component;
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

import com.wolfdrache.customggbg.managers.GgReplaceManager;
import com.wolfdrache.customggbg.model.OwnMsgGuiMode;
import com.wolfdrache.customggbg.model.ReplaceTextModel;

public class EditGui implements Listener {

    private final GgReplaceManager ggReplaceManager;

    private final HashMap<UUID, EditGuiData> activeSessions = new HashMap<>();

    private final OwnMessageGui ownMessageGui;

    public EditGui(GgReplaceManager ggReplaceManager, OwnMessageGui ownMessageGui) {
        this.ggReplaceManager = ggReplaceManager;
        this.ownMessageGui = ownMessageGui;
    }

    public void removeSession(UUID playerId) {
        if(activeSessions.containsKey(playerId))
            activeSessions.remove(playerId);
    }

    public void open(Player player, ReplaceTextModel model) {
        EditGuiData data;
        if (activeSessions.containsKey(player.getUniqueId())) {
            data = activeSessions.get(player.getUniqueId());
            data.edited = model;
        } else {
            data = new EditGuiData(model);
            activeSessions.put(player.getUniqueId(), data);
        }

        open(player, data);
    }
    
    private void open(Player player, EditGuiData data) {
        Inventory editInventory = Bukkit.createInventory(null, 36, Component.text("§6§lBearbeite Option"));
        data.inventory = editInventory;

        ItemStack originalTextItem = getModelItem(data.original);

        ItemStack editedTextItem = getModelItem(data.edited);

        ItemStack renameItem;
        if (data.edited.text.length() > 50) {
            renameItem = new ItemStack(Material.REDSTONE_BLOCK);
            ItemMeta renameMeta = renameItem.getItemMeta();
            renameMeta.displayName(Component.text("§c§lText zu lang"));
            renameMeta.lore(List.of(
                Component.text("§7Der Text überschreited das 50 Zeichen Limit."),
                Component.text("§7Benenne es per Command um.")
            ));
            renameItem.setItemMeta(renameMeta);
        } else {
            renameItem = new ItemStack(Material.ANVIL);
            ItemMeta renameMeta = renameItem.getItemMeta();
            renameMeta.displayName(Component.text("§e§lOption umbenennen"));
            renameItem.setItemMeta(renameMeta);
        }

        ItemStack nameTagIsSpecial = new ItemStack(Material.NAME_TAG);
        ItemMeta nameTagIsSpecialMeta = nameTagIsSpecial.getItemMeta();
        nameTagIsSpecialMeta.displayName(Component.text("§e§lIst Special"));
        nameTagIsSpecial.setItemMeta(nameTagIsSpecialMeta);
        ItemStack toggleIsSpecial;
        if (data.edited.isSpecial) {
            toggleIsSpecial = new ItemStack(Material.GREEN_WOOL);
        } else {
            toggleIsSpecial = new ItemStack(Material.RED_WOOL);
        }
        ItemMeta toggleIsSpecialMeta = toggleIsSpecial.getItemMeta();
        toggleIsSpecialMeta.displayName(Component.text("§e§lIst Special: " + (data.edited.isSpecial ? "Ja" : "Nein")));
        toggleIsSpecial.setItemMeta(toggleIsSpecialMeta);

        ItemStack saveItem = new ItemStack(Material.EMERALD);
        ItemMeta saveItemMeta = saveItem.getItemMeta();
        saveItemMeta.displayName(Component.text("§a§lÄnderungen speichern"));
        saveItem.setItemMeta(saveItemMeta);

        ItemStack cancelItem = new ItemStack(Material.MAGMA_CREAM);
        ItemMeta cancelItemMeta = cancelItem.getItemMeta();
        cancelItemMeta.displayName(Component.text("§c§lAbbrechen"));
        cancelItem.setItemMeta(cancelItemMeta);

        ItemStack deleteItem = new ItemStack(Material.BARRIER);
        ItemMeta deleteItemMeta = deleteItem.getItemMeta();
        deleteItemMeta.displayName(Component.text("§c§lOption löschen"));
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
        editInventory.setItem(29, cancelItem);
        editInventory.setItem(33, saveItem);
        editInventory.setItem(22, deleteItem);
        player.openInventory(editInventory);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getClickedInventory() == null || event.getClickedInventory().getType() != InventoryType.CHEST) return;
        if (!activeSessions.containsKey(player.getUniqueId())) return;

        EditGuiData data = activeSessions.get(player.getUniqueId());

        if (!event.getInventory().equals(data.inventory)) return;

        event.setCancelled(true);
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || !clickedItem.hasItemMeta()) return;

        switch (clickedItem.getType()) {
            case ANVIL -> openRenameGui(player, data.edited);
            case GREEN_WOOL, RED_WOOL -> toggleIsSpecial(player);
            case EMERALD -> saveChanges(player);
            case MAGMA_CREAM -> cancelChanges(player);
            case BARRIER -> deleteOption(player);
            default -> {}
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        if (!activeSessions.containsKey(player.getUniqueId())) return;

        EditGuiData data = activeSessions.get(player.getUniqueId());

        if (!event.getInventory().equals(data.inventory)) return;

        if (event.getReason() == InventoryCloseEvent.Reason.PLAYER)
            activeSessions.remove(player.getUniqueId());
    }

    private void deleteOption(Player player) {
        if (!player.hasPermission("customggbg.deleteoption")) {
            player.sendMessage("§cDu hast keine Berechtigung um Optionen zu löschen!");
            return;
        }
        ReplaceTextModel originalModel = activeSessions.get(player.getUniqueId()).original;
        if(ggReplaceManager.removeOption(originalModel)){
            player.sendMessage("§aOption: " + ChatColor.translateAlternateColorCodes('&', originalModel.text) + "§a wurde erfolgreich gelöscht!");
        } else {
            player.sendMessage("§cDie Option konnte nicht gelöscht werden.");
        }
        player.closeInventory();
        activeSessions.remove(player.getUniqueId());
    }

    private void openRenameGui(Player player, ReplaceTextModel model) {
        if (model.isSpecial) {
            ownMessageGui.open(player, model.text, model.isGg ? OwnMsgGuiMode.EditSpecialGG : OwnMsgGuiMode.EditSpecialBG);
        } else {
            ownMessageGui.open(player, model.text, model.isGg ? OwnMsgGuiMode.EditGG : OwnMsgGuiMode.EditBG);
        }
    }

    private ItemStack getModelItem(ReplaceTextModel model) {
        ItemStack item;
        if (model.isSpecial) {
            item = new ItemStack(Material.NAME_TAG);
        } else {
            item = new ItemStack(Material.PAPER);
        }
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(ChatColor.translateAlternateColorCodes('&', model.text)));
        meta.lore(List.of(
            Component.text("§7Art: §f" + (model.isGg ? "GG" : "BG")),
            Component.text("§7Special: §f" + (model.isSpecial ? "Ja" : "Nein"))
        ));
        item.setItemMeta(meta);
        return item;
    }

    private void saveChanges(Player player) {
        EditGuiData data = activeSessions.get(player.getUniqueId());

        if(ggReplaceManager.replaceTextModel(data.original, data.edited)) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', data.original.text) + "§a wurde geupdated zu: §f" + ChatColor.translateAlternateColorCodes('&', data.edited.text));
        } else {
            player.sendMessage("§cÄnderungen konnten nicht gespeichert werden.");
        }
        player.closeInventory();
        activeSessions.remove(player.getUniqueId());
    }

    private void cancelChanges(Player player) {
        activeSessions.remove(player.getUniqueId());
        player.closeInventory();
    }

    private void toggleIsSpecial(Player player) {
        EditGuiData data = activeSessions.get(player.getUniqueId());
        data.edited.isSpecial = !data.edited.isSpecial;

        ItemStack wool = player.getOpenInventory().getItem(16);
        if (wool == null) return;

        wool.setType(data.edited.isSpecial ? Material.GREEN_WOOL : Material.RED_WOOL);
        ItemMeta toggleIsSpecialMeta = wool.getItemMeta();
        toggleIsSpecialMeta.displayName(Component.text("§e§lIst Special: " + (data.edited.isSpecial ? "Ja" : "Nein")));
        wool.setItemMeta(toggleIsSpecialMeta);
        player.getOpenInventory().setItem(16, wool);
        player.getOpenInventory().setItem(5, getModelItem(data.edited));
    }
}
