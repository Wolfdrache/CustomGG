package com.wolfdrache.customggbg.ui;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.customggbg.model.OptionGuiMode;
import com.wolfdrache.customggbg.model.OwnMsgGuiMode;

import net.kyori.adventure.text.Component;

public class MenuGui implements Listener {
    private final Map<Player, Inventory> playerInventories = new HashMap<>();

    private final OptionsGui optionsGui;
    private final OwnMessageGui ownMessagesGui;

    private final ItemStack ggOptions;
    private final ItemStack bgOptions;
    private final ItemStack ownGG;
    private final ItemStack ownBG;
    private final ItemStack editGG;
    private final ItemStack editBG;
    private final ItemStack addNewGGOption;
    private final ItemStack addNewBGOption;
    private final ItemStack addNewSpecialGGOption;
    private final ItemStack addNewSpecialBGOption;
    private final ItemStack noPermission;

    {
        ItemStack ggItem = new ItemStack(Material.LIME_CONCRETE);
        var ggMeta = ggItem.getItemMeta();
        if (ggMeta != null) {
            ggMeta.displayName(Component.text("§a§lGG Optionen"));
            ggItem.setItemMeta(ggMeta);
        }
        ggOptions = ggItem;

        ItemStack bgItem = new ItemStack(Material.RED_CONCRETE);
        var bgMeta = bgItem.getItemMeta();
        if (bgMeta != null) {
            bgMeta.displayName(Component.text("§c§lBG Optionen"));
            bgItem.setItemMeta(bgMeta);
        }
        bgOptions = bgItem;

        ItemStack ownGGItem = new ItemStack(Material.GREEN_CONCRETE);
        var ownGGMeta = ownGGItem.getItemMeta();
        if (ownGGMeta != null) {
            ownGGMeta.displayName(Component.text("§2§lEigenes GG"));
            ownGGItem.setItemMeta(ownGGMeta);
        }
        ownGG = ownGGItem;

        ItemStack ownBGItem = new ItemStack(Material.ORANGE_CONCRETE);
        var ownBGMeta = ownBGItem.getItemMeta();
        if (ownBGMeta != null) {
            ownBGMeta.displayName(Component.text("§6§lEigenes BG"));
            ownBGItem.setItemMeta(ownBGMeta);
        }
        ownBG = ownBGItem;

        ItemStack editGGItem = new ItemStack(Material.CRAFTING_TABLE);
        var editGGMeta = editGGItem.getItemMeta();
        if (editGGMeta != null) {
            editGGMeta.displayName(Component.text("§a§lBearbeite GGs"));
            editGGItem.setItemMeta(editGGMeta);
        }
        editGG = editGGItem;

        ItemStack editBGItem = new ItemStack(Material.SMITHING_TABLE);
        var editBGMeta = editBGItem.getItemMeta();
        if (editBGMeta != null) {
            editBGMeta.displayName(Component.text("§4§lBearbeite BGs"));
            editBGItem.setItemMeta(editBGMeta);
        }
        editBG = editBGItem;

        ItemStack addNewGGItem = new ItemStack(Material.LIME_DYE);
        var addNewGGMeta = addNewGGItem.getItemMeta();
        if (addNewGGMeta != null) {
            addNewGGMeta.displayName(Component.text("§a§lNeue GG Option"));
            addNewGGItem.setItemMeta(addNewGGMeta);
        }
        addNewGGOption = addNewGGItem;

        ItemStack addNewBGItem = new ItemStack(Material.RED_DYE);
        var addNewBGMeta = addNewBGItem.getItemMeta();
        if (addNewBGMeta != null) {
            addNewBGMeta.displayName(Component.text("§c§lNeue BG Option"));
            addNewBGItem.setItemMeta(addNewBGMeta);
        }
        addNewBGOption = addNewBGItem;

        ItemStack addNewSpecialGGItem = new ItemStack(Material.GREEN_DYE);
        var addNewSpecialGGMeta = addNewSpecialGGItem.getItemMeta();
        if (addNewSpecialGGMeta != null) {
            addNewSpecialGGMeta.displayName(Component.text("§2§lNeue SpecialGG Option"));
            addNewSpecialGGItem.setItemMeta(addNewSpecialGGMeta);
        }
        addNewSpecialGGOption = addNewSpecialGGItem;

        ItemStack addNewSpecialBGItem = new ItemStack(Material.ORANGE_DYE);
        var addNewSpecialBGMeta = addNewSpecialBGItem.getItemMeta();
        if (addNewSpecialBGMeta != null) {
            addNewSpecialBGMeta.displayName(Component.text("§6§lNeue SpecialBG Option"));
            addNewSpecialBGItem.setItemMeta(addNewSpecialBGMeta);
        }
        addNewSpecialBGOption = addNewSpecialBGItem;

        ItemStack noPermissionItem = new ItemStack(Material.BARRIER);
        var noPermissionMeta = noPermissionItem.getItemMeta();
        if (noPermissionMeta != null) {
            noPermissionMeta.displayName(Component.text("§c§lKeine Berechtigung"));
            noPermissionItem.setItemMeta(noPermissionMeta);
        }
        noPermission = noPermissionItem;
    }

    public MenuGui(OptionsGui optionsGui, OwnMessageGui ownMessagesGui) {
        this.optionsGui = optionsGui;
        this.ownMessagesGui = ownMessagesGui;
    }

    public void open(Player player) {
        /*
        [00] [01] [GG] [03] [EG] [05] [AN] [07] [08]
        [09] [OG] [11] [12] [13] [14] [15] [AS] [17]
        [18] [OB] [20] [21] [22] [23] [24] [AS] [26]
        [27] [28] [BG] [30] [EB] [32] [AN] [34] [35]
        */
        Inventory inventory = Bukkit.createInventory(null, 36, "CustomGG - Main Menu");
        inventory.setItem(2, ggOptions);
        inventory.setItem(29, bgOptions);
        if (player.hasPermission("customggbg.ownggbg")) {
            inventory.setItem(10, ownGG);
            inventory.setItem(19, ownBG);
        } else {
            inventory.setItem(10, noPermission);
            inventory.setItem(19, noPermission);
        }
        if (player.hasPermission("customggbg.editoption")) {
            inventory.setItem(4, editGG);
            inventory.setItem(31, editBG);
        } else {
            inventory.setItem(4, noPermission);
            inventory.setItem(31, noPermission);
        }
        if (player.hasPermission("customggbg.addoption")) {
            inventory.setItem(6, addNewGGOption);
            inventory.setItem(16, addNewSpecialGGOption);
            inventory.setItem(33 , addNewBGOption);
            inventory.setItem(25, addNewSpecialBGOption);
        } else {
            inventory.setItem(6, noPermission);
            inventory.setItem(16, noPermission);
            inventory.setItem(33 , noPermission);
            inventory.setItem(25, noPermission);
        }
        playerInventories.put(player, inventory);
        player.openInventory(inventory);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!playerInventories.containsKey(player)) return;
        if (!event.getClickedInventory().equals(playerInventories.get(player))) return;
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null) return;
        if (clickedItem.isSimilar(ggOptions)){
            event.setCancelled(true);
            optionsGui.open(player, OptionGuiMode.GG, 1);
        } else if (clickedItem.isSimilar(bgOptions)) {
            event.setCancelled(true);
            optionsGui.open(player, OptionGuiMode.BG, 1);
        } else if (clickedItem.isSimilar(ownGG)) {
            event.setCancelled(true);
            ownMessagesGui.open(player, "&a&lGG", OwnMsgGuiMode.GG);
        } else if (clickedItem.isSimilar(ownBG)) {
            event.setCancelled(true);
            ownMessagesGui.open(player, "&c&lBG", OwnMsgGuiMode.BG);
        } else if (clickedItem.isSimilar(editGG)) {
            event.setCancelled(true);
            optionsGui.open(player, OptionGuiMode.EditGG, 1);
        } else if (clickedItem.isSimilar(editBG)) {
            event.setCancelled(true);
            optionsGui.open(player, OptionGuiMode.EditBG, 1);
        } else if (clickedItem.isSimilar(addNewGGOption)) {
            event.setCancelled(true);
            ownMessagesGui.open(player, "Add New GG Option", OwnMsgGuiMode.AddGG);
        } else if (clickedItem.isSimilar(addNewBGOption)) {
            event.setCancelled(true);
            ownMessagesGui.open(player, "Add New BG Option", OwnMsgGuiMode.AddBG);
        } else if (clickedItem.isSimilar(addNewSpecialGGOption)) {
            event.setCancelled(true);
            ownMessagesGui.open(player, "Add New Special GG Option", OwnMsgGuiMode.AddSpecialGG);
        } else if (clickedItem.isSimilar(addNewSpecialBGOption)) {
            event.setCancelled(true);
            ownMessagesGui.open(player, "Add New Special BG Option", OwnMsgGuiMode.AddSpecialBG);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        if (!playerInventories.containsKey(player) || !event.getInventory().equals(playerInventories.get(player))) return;
        playerInventories.remove(player);
    }
}
