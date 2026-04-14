package com.wolfdrache.customggbg.ui;

import com.wolfdrache.customggbg.managers.FileManager;
import com.wolfdrache.customggbg.managers.GgReplaceManager;
import com.wolfdrache.customggbg.model.OptionGuiMode;
import com.wolfdrache.customggbg.model.ReplaceTextModel;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.UUID;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;

public class OptionsGui implements Listener {
    private final GgReplaceManager ggReplaceManager;
    private final Map<UUID, OptionGuiMode> playerOptions = new HashMap<>();
    private final Map<UUID, Integer> playerPages = new HashMap<>();
    private final int maxSize = 54;
    private final String ggOptionsTitle = ChatColor.translateAlternateColorCodes('&', "&2&lGG Options");
    private final String bgOptionsTitle = ChatColor.translateAlternateColorCodes('&', "&4&lBG Options");

    private final List<String> defaultGgOptions = List.of(
            "&2&lGGs",
            "&a&lGood &2&lGame",
            "&2&lGutes &a&lSpiel",
            "&2&lGG &5&leZ",
            "&a&lGG &6&lwp",
            "&e&lWell &6&lPlayed",
            "&6&lDie Coins",
            "&3&lSkill"
    );
    private final List<String> defaultBgOptions = List.of(
            "&4&lBGs",
            "&c&lBad &4&lGame",
            "&4&lSchlechtes &c&lSpiel",
            "&4&lF&kuck&4&l!",
            "&7&lHacker&4&l!!!",
            "&7&lEs hat gelagged",
            "&5&lUnverdient",
            "&3&lIch habe doch getroffen!",
            "&d&lKnapp"
    );

    private List<String> ggOptions;
    private List<String> bgOptions;

    private List<String> specialGgOptions;
    private List<String> specialBgOptions;

    private final FileManager fileManager;

    private final EditGui editGui;

    private final NamespacedKey rawOptionKey;

    public OptionsGui(GgReplaceManager ggReplaceManager, FileManager fileManager, EditGui editGui) {
        this.ggReplaceManager = ggReplaceManager;
        this.fileManager = fileManager;
        this.editGui = editGui;
        this.rawOptionKey = new NamespacedKey("customggbg", "raw_option");
    }

    private void loadOptionsFromFile() {
        List<String> loadedGgs = fileManager.loadOptions(true);
        List<String> loadedBgs = fileManager.loadOptions(false);

        this.specialGgOptions = fileManager.loadSpecialOptions(true);
        this.specialBgOptions = fileManager.loadSpecialOptions(false);

        if (!loadedGgs.isEmpty()) {
            this.ggOptions = loadedGgs;
        }
        else{
            ggOptions = defaultGgOptions;
        }
        if (!loadedBgs.isEmpty()) {
            this.bgOptions = loadedBgs;
        }
        else{
            bgOptions = defaultBgOptions;
        }
    }

    public void open(Player player, OptionGuiMode mode, int page) {
        loadOptionsFromFile();
        playerPages.put(player.getUniqueId(), page);
        playerOptions.put(player.getUniqueId(), mode);
        boolean specialPermission = player.hasPermission("customggbg.specialoptions");
        List<String> options = new ArrayList<>(mode.isGG ? ggOptions : bgOptions);
        if (specialPermission) {
            List<String> specialOptions = mode.isGG ? specialGgOptions : specialBgOptions;
            if (!specialOptions.isEmpty()) {
                options.addAll(specialOptions);
            }
        }
        if(options.size() <= maxSize){
            int size = ((options.size() - 1) / 9 + 1) * 9;
            Inventory gui = Bukkit.createInventory(null, size, mode.isGG ? ggOptionsTitle : bgOptionsTitle);
            for (int i = 0; i < options.size(); i++) {
                Material material = Material.PAPER;
                if (specialPermission) {
                    List<String> specialOptions = mode.isGG ? specialGgOptions : specialBgOptions;
                    if (specialOptions.contains(options.get(i))) {
                        material = Material.NAME_TAG;
                    }
                }
                gui.setItem(i, createOptionItem(options.get(i), material, player));
            }
            player.openInventory(gui);
            return;
        }
        int maxPages = (options.size() - 1) / (maxSize - 9);
        int maxOptionsPerPage = maxSize - 9;
        options = options.subList((page - 1) * maxOptionsPerPage, Math.min(page * maxOptionsPerPage, options.size()));
        int size = ((options.size() - 1) / 9 + 1) * 9 + 9;

        Inventory gui = Bukkit.createInventory(null, size, mode.isGG ? ggOptionsTitle+ ": " + page : bgOptionsTitle + ": " + page);
        playerOptions.put(player.getUniqueId(), mode);
        for (int i = 0; i < options.size(); i++) {
            Material material = Material.PAPER;
            if (specialPermission) {
                List<String> specialOptions = mode.isGG ? specialGgOptions : specialBgOptions;
                if (specialOptions.contains(options.get(i))) {
                    material = Material.NAME_TAG;
                }
            }
            gui.setItem(i, createOptionItem(options.get(i), material, player));
        }
        if (page > 1) {
            gui.setItem(size - 9, createOptionItem("&a&lPrevious Page", Material.ARROW, player));
        }
        if (page <= maxPages) {
            gui.setItem(size - 1, createOptionItem("&a&lNext Page", Material.ARROW, player));
        }
        player.openInventory(gui);
    }

    @EventHandler
    public void OnInventoryClick(InventoryClickEvent event){
        Player player = (Player) event.getWhoClicked();
        UUID playerId = player.getUniqueId();
        OptionGuiMode mode = playerOptions.get(playerId);
        if (mode == null) {
            return;
        }
        if ((mode.isGG && event.getView().getTitle().equals(ggOptionsTitle + ": " + playerPages.get(playerId)))
                || (!mode.isGG && event.getView().getTitle().equals(bgOptionsTitle + ": " + playerPages.get(playerId)))
                || (mode.isGG && event.getView().getTitle().equals(ggOptionsTitle))
                || (!mode.isGG && event.getView().getTitle().equals(bgOptionsTitle))) {

            if (event.getClickedInventory() == player.getInventory()) {
                event.setCancelled(true);
                return;
            }
            event.setCancelled(true);
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem == null || clickedItem.getType() == Material.AIR) {
                return;
            }
            if (clickedItem.getType() == Material.ARROW) {
                player.closeInventory();
                int page = playerPages.get(playerId);
                if (event.getSlot() == event.getView().getTopInventory().getSize() - 9) {
                    open(player, mode, page - 1);
                } else if (event.getSlot() == event.getView().getTopInventory().getSize() - 1) {
                    open(player, mode, page + 1);
                }
                return;
            }
            if (mode.isEdit){
                ItemMeta meta = clickedItem.getItemMeta();
                String option = meta.getPersistentDataContainer().get(rawOptionKey, PersistentDataType.STRING);
                if (option == null) return;
                editGui.firstOpen(player, new ReplaceTextModel(option, mode.isGG, clickedItem.getType() == Material.NAME_TAG));
                return;
            }
            String option = clickedItem.getItemMeta().getDisplayName();
            player.sendMessage("Your '" + (mode.isGG ? "gg" : "bg") + "' message is now " + option);
            ggReplaceManager.setReplace(playerId, option, mode.isGG);
            player.closeInventory();
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        playerOptions.remove(player.getUniqueId());
    }

    private ItemStack createOptionItem(String name, Material material, Player player) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        OptionGuiMode mode = playerOptions.get(player.getUniqueId());
        if (meta != null) {
            String selectedOption = ggReplaceManager.getReplace(player.getUniqueId(), mode.isGG);
            String strippedSelectedOption = selectedOption == null ? null : ChatColor.stripColor(selectedOption);

            if (name != null && name.equals(strippedSelectedOption)) {
                meta.setLore(List.of(ChatColor.translateAlternateColorCodes('&', "&a&lCurrently Selected")));
                meta.addEnchant(Enchantment.DURABILITY, 1, true);
                meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            }
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
            meta.getPersistentDataContainer().set(rawOptionKey, PersistentDataType.STRING, name);
            item.setItemMeta(meta);
        }
        return item;
    }
}