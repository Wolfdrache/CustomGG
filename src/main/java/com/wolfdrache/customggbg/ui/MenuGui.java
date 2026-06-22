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

import com.wolfdrache.customggbg.model.MenuMode;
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
    private final ItemStack fillerItem;
    private final String menuTitle = "CustomGG - Main Menu";

    private final Map<MenuMode, Inventory> menuInventories = new HashMap<>();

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

        ItemStack fillerItemStack = new ItemStack(Material.LIGHT_GRAY_STAINED_GLASS_PANE);
        var fillerItemMeta = fillerItemStack.getItemMeta();
        if (fillerItemMeta != null){
            fillerItemMeta.displayName(Component.text(" "));
            fillerItemStack.setItemMeta(fillerItemMeta);
        }
        fillerItem = fillerItemStack;

        menuInventories.put(MenuMode.All, createInventoryByMode(MenuMode.All));
        menuInventories.put(MenuMode.OwnAdd, createInventoryByMode(MenuMode.OwnAdd));
        menuInventories.put(MenuMode.OwnEdit, createInventoryByMode(MenuMode.OwnEdit));
        menuInventories.put(MenuMode.AddEdit, createInventoryByMode(MenuMode.AddEdit));
        menuInventories.put(MenuMode.Add, createInventoryByMode(MenuMode.All));
        menuInventories.put(MenuMode.Edit, createInventoryByMode(MenuMode.Edit));
        menuInventories.put(MenuMode.Own, createInventoryByMode(MenuMode.Own));
        menuInventories.put(MenuMode.Non, createInventoryByMode(MenuMode.Non));
    }

    public MenuGui(OptionsGui optionsGui, OwnMessageGui ownMessagesGui) {
        this.optionsGui = optionsGui;
        this.ownMessagesGui = ownMessagesGui;
    }

    public void open(Player player) {
        Inventory inventory = getInventoryByPermission(player);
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
            ownMessagesGui.open(player, "Neue GG Option", OwnMsgGuiMode.AddGG);
        } else if (clickedItem.isSimilar(addNewBGOption)) {
            event.setCancelled(true);
            ownMessagesGui.open(player, "Neue BG Option", OwnMsgGuiMode.AddBG);
        } else if (clickedItem.isSimilar(addNewSpecialGGOption)) {
            event.setCancelled(true);
            ownMessagesGui.open(player, "Neue SpecialGG Option", OwnMsgGuiMode.AddSpecialGG);
        } else if (clickedItem.isSimilar(addNewSpecialBGOption)) {
            event.setCancelled(true);
            ownMessagesGui.open(player, "Neue SpecialBG Option", OwnMsgGuiMode.AddSpecialBG);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        if (!playerInventories.containsKey(player) || !event.getInventory().equals(playerInventories.get(player))) return;
        playerInventories.remove(player);
    }

    private Inventory getInventoryByPermission(Player player){
        boolean ownPermission = player.hasPermission("customggbg.ownggbg");
        boolean addPermission = player.hasPermission("customggbg.addoption");
        boolean editPermission = player.hasPermission("customggbg.editoption");
        MenuMode mode = getMenuMode(ownPermission, addPermission, editPermission);
        return menuInventories.get(mode);
    }

    private Inventory createInventoryByMode(MenuMode mode) {
        int size = (mode == MenuMode.Non)? 27 : 36;
        Inventory inventory = Bukkit.createInventory(null, size, menuTitle);
        switch (mode) {
            case All:
                /*
                [00] [01] [GG] [03] [EG] [05] [AN] [07] [08]
                [09] [OG] [11] [12] [13] [14] [15] [AS] [17]
                [18] [OB] [20] [21] [22] [23] [24] [AS] [26]
                [27] [28] [BG] [30] [EB] [32] [AN] [34] [35]
                */
                inventory.setItem(2, ggOptions);
                inventory.setItem(29, bgOptions);
                inventory.setItem(10, ownGG);
                inventory.setItem(19, ownBG);
                inventory.setItem(4, editGG);
                inventory.setItem(31, editBG);
                inventory.setItem(6, addNewGGOption);
                inventory.setItem(16, addNewSpecialGGOption);
                inventory.setItem(33 , addNewBGOption);
                inventory.setItem(25, addNewSpecialBGOption);
                break;
            case OwnAdd:       
                /*
                [00] [01] [02] [GG] [04] [AN] [08] [07] [08]
                [09] [10] [OG] [12] [13] [14] [AS] [16] [17]
                [18] [19] [OB] [21] [22] [23] [AS] [25] [26]
                [27] [28] [29] [BG] [31] [AN] [33] [34] [35]
                */
                inventory.setItem(3, ggOptions);
                inventory.setItem(5, addNewGGOption);
                inventory.setItem(11, ownGG);
                inventory.setItem(15, addNewSpecialGGOption);
                inventory.setItem(20, ownBG);
                inventory.setItem(24, addNewSpecialBGOption);
                inventory.setItem(30, bgOptions);
                inventory.setItem(32, addNewBGOption);
                break;
            case AddEdit: 
                /*
                [00] [01] [02] [03] [EG] [05] [AN] [07] [08]
                [09] [10] [GG] [12] [13] [14] [15] [AS] [17]
                [18] [19] [BG] [21] [22] [23] [24] [AS] [26]
                [27] [28] [29] [30] [EB] [32] [AN] [34] [35]
                */
                inventory.setItem(4, editGG);
                inventory.setItem(6, addNewGGOption);
                inventory.setItem(11, ggOptions);
                inventory.setItem(16, addNewSpecialGGOption);
                inventory.setItem(20, bgOptions);
                inventory.setItem(25, addNewSpecialBGOption);
                inventory.setItem(31, editBG);
                inventory.setItem(33, addNewBGOption);
                break;
            case OwnEdit:
                /*
                [00] [01] [02] [03] [EG] [05] [06] [07] [08]
                [09] [10] [GG] [12] [13] [14] [OG] [16] [17]
                [18] [19] [BG] [21] [22] [23] [OB] [25] [26]
                [27] [28] [29] [30] [EB] [32] [33] [34] [35]
                */
                inventory.setItem(4, editGG);
                inventory.setItem(11, ggOptions);
                inventory.setItem(15, ownGG);
                inventory.setItem(20, bgOptions);
                inventory.setItem(24, ownBG);
                inventory.setItem(31, editBG);
                break;
            case Edit:
                /*
                [00] [01] [GG] [03] [04] [05] [EG] [07] [08]
                [09] [10] [11] [12] [13] [14] [15] [16] [17]
                [18] [19] [20] [21] [22] [23] [24] [25] [26]
                [27] [28] [BG] [30] [31] [32] [EB] [34] [35]
                */
                inventory.setItem(2, ggOptions);
                inventory.setItem(6, editGG);
                inventory.setItem(29, bgOptions);
                inventory.setItem(33, editBG);
                break;
            case Own:
                /*
                [00] [01] [GG] [03] [04] [05] [OG] [07] [08]
                [09] [10] [11] [12] [13] [14] [15] [16] [17]
                [18] [19] [20] [21] [22] [23] [24] [25] [26]
                [27] [28] [BG] [30] [31] [32] [OB] [34] [35]
                */
                inventory.setItem(2, ggOptions);
                inventory.setItem(6, ownGG);
                inventory.setItem(29, bgOptions);
                inventory.setItem(33, ownBG);
                break;
            case Add:
                /*
                [00] [01] [02] [03] [04] [AN] [06] [07] [08]
                [09] [10] [GG] [12] [13] [14] [AS] [16] [17]
                [18] [19] [BG] [21] [22] [23] [AS] [25] [26]
                [27] [28] [29] [30] [31] [AN] [33] [34] [35]
                */
                inventory.setItem(5, addNewGGOption);
                inventory.setItem(11, ggOptions);
                inventory.setItem(15, addNewSpecialGGOption);
                inventory.setItem(20, bgOptions);
                inventory.setItem(24, addNewSpecialBGOption);
                inventory.setItem(32, addNewBGOption);
                break;
            case Non:
                /*
                [00] [01] [02] [03] [04] [05] [06] [07] [08]
                [09] [10] [GG] [12] [13] [14] [BG] [16] [17]
                [18] [19] [20] [21] [22] [23] [24] [25] [26]
                */
               inventory.setItem(11, ggOptions);
               inventory.setItem(15, bgOptions);
               break;
            
            default:
                /*
                [00] [01] [02] [03] [04] [05] [06] [07] [08]
                [09] [10] [GG] [12] [13] [14] [BG] [16] [17]
                [18] [19] [20] [21] [22] [23] [24] [25] [26]
                */
               inventory.setItem(11, ggOptions);
               inventory.setItem(15, bgOptions);
               break;
        }
        for (int i = 0; i < inventory.getSize(); i++) {
            ItemStack item = inventory.getItem(i);
            if (item == null || item.getType() == Material.AIR) {
                inventory.setItem(i, fillerItem);
            }
        }
        return inventory;
    }

    private MenuMode getMenuMode(boolean ownPermission, boolean addPermission, boolean editPermission) {
        if (ownPermission){
            if (addPermission){
                if (editPermission){
                    return MenuMode.All;
                }
                return MenuMode.OwnAdd;
            } else if (editPermission){
                return MenuMode.OwnEdit;
            }
            return MenuMode.Own;
        } else if (addPermission){
            if (editPermission){
                return MenuMode.AddEdit;
            }
            return MenuMode.Add;
        } else if (editPermission){
            return MenuMode.Edit;
        }
        return MenuMode.Non;
    }
}
