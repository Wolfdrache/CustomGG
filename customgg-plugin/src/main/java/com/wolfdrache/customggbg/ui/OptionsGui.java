package com.wolfdrache.customggbg.ui;

import com.wolfdrache.customggbg.managers.CoinManager;
import com.wolfdrache.customggbg.managers.FileManager;
import com.wolfdrache.customggbg.managers.GgReplaceManager;
import com.wolfdrache.customggbg.model.OptionGuiData;
import com.wolfdrache.customggbg.model.OptionGuiMode;
import com.wolfdrache.customggbg.model.ReplaceTextModel;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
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
    private final Map<UUID, OptionGuiData> playerOptions = new HashMap<>();
    private final int maxSize = 54;
    private final TextComponent ggOptionsTitle = Component.text(ChatColor.translateAlternateColorCodes('&', "&2&lGG Optionen"));
    private final TextComponent bgOptionsTitle = Component.text(ChatColor.translateAlternateColorCodes('&', "&4&lBG Optionen"));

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
    private final CoinManager coinManager;

    private final EditGui editGui;

    private final NamespacedKey rawOptionKey;

    public OptionsGui(GgReplaceManager ggReplaceManager, FileManager fileManager, CoinManager coinManager, EditGui editGui) {
        this.ggReplaceManager = ggReplaceManager;
        this.fileManager = fileManager;
        this.coinManager = coinManager;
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
        boolean specialPermission = player.hasPermission("customggbg.specialoptions");
        List<String> favorites = new ArrayList<>(ggReplaceManager.getFavorites(player, mode.isGG));
        List<String> options = new ArrayList<>(mode.isGG ? ggOptions : bgOptions);
        if (specialPermission) options.addAll(getCurrentSpecialOptions(mode));
        favorites.removeAll(options);
        options.addAll(favorites);

        Inventory gui;
        if(options.size() <= maxSize) {
            int size = calculateNeededUiSize(options.size());
            gui = createAndFillInventory(mode, size, options, player, buildInventoryTitle(mode));
        } else {
            int maxOptionsPerPage = maxSize - 9;
            int maxPages = ((options.size()) / (maxOptionsPerPage)) + 1;
            options = options.subList((page - 1) * maxOptionsPerPage, Math.min(page * maxOptionsPerPage, options.size()));
            int size = calculateNeededUiSize(options.size()) + 9;

            gui = createAndFillInventory(mode, size, options, player, buildInventoryTitle(mode, page));
            if (page > 1) {
                gui.setItem(size - 9, createOptionItem("&a&lVorherige Seite", Material.ARROW, player, mode));
            }
            if (page < maxPages) {
                gui.setItem(size - 1, createOptionItem("&a&lNächste Seite", Material.ARROW, player, mode));
            }
        }
        playerOptions.put(player.getUniqueId(), new OptionGuiData(mode, page, gui));
        player.openInventory(gui);
    }

    private Inventory createAndFillInventory(OptionGuiMode mode, int size, List<String> options, Player player, TextComponent title) {
        Inventory gui = Bukkit.createInventory(null, size, title);
        for (int i = 0; i < options.size(); i++) {
            Material material = getMaterial(options.get(i), mode.isGG, player);

            gui.setItem(i, createOptionItem(options.get(i), material, player, mode));
        }

        return gui;
    }

    private Material getMaterial(String option, boolean isGG, Player player){
        List<String> normalOptions = isGG ? ggOptions : bgOptions;
        List<String> specialOptions = isGG ? specialGgOptions : specialBgOptions;

        boolean hasSpecialPermission = player.hasPermission("customggbg.specialoptions");
        if (normalOptions.contains(option)) return Material.PAPER;
        else if (specialOptions.contains(option) && hasSpecialPermission) return Material.NAME_TAG;
        else return Material.EMERALD;
    }

    private TextComponent buildInventoryTitle(OptionGuiMode mode) {
        if (mode.isGG) return ggOptionsTitle;
        else return bgOptionsTitle;
    }

    private TextComponent buildInventoryTitle(OptionGuiMode mode, int page) {
        TextComponent pageSuffix = Component.text(": " + page);
        if (mode.isGG) return Component.textOfChildren(ggOptionsTitle, pageSuffix);
        else return Component.textOfChildren(bgOptionsTitle, pageSuffix);
    }

    private List<String> getCurrentSpecialOptions(OptionGuiMode mode) {
        if (mode.isGG) return specialGgOptions;
        else return specialBgOptions;
    }

    private boolean isOptionSpecial(OptionGuiMode mode, String option) {
        return getCurrentSpecialOptions(mode).contains(option);
    }

    private int calculateNeededUiSize(int num) {
        int mod = num % 9;
        if (mod == 0) return num;
        return num - mod + 9;
    }

    @EventHandler
    public void OnInventoryClick(InventoryClickEvent event){
        Player player = (Player) event.getWhoClicked();
        UUID playerId = player.getUniqueId();
        OptionGuiData data = playerOptions.get(playerId);
        if (data == null) {
            return;
        }
        if (event.getInventory().equals(data.gui())) {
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
                if (event.getSlot() == event.getView().getTopInventory().getSize() - 9) {
                    open(player, data.mode(), data.page() - 1);
                } else if (event.getSlot() == event.getView().getTopInventory().getSize() - 1) {
                    open(player, data.mode(), data.page() + 1);
                }
                return;
            }
            if (data.mode().isEdit){
                ItemMeta meta = clickedItem.getItemMeta();
                String option = meta.getPersistentDataContainer().get(rawOptionKey, PersistentDataType.STRING);
                if (option == null) return;
                editGui.open(player, new ReplaceTextModel(option, data.mode().isGG, clickedItem.getType() == Material.NAME_TAG));
                return;
            }
            
            List<String> boughtOptions = ggReplaceManager.getBoughtOptions(player, data.mode().isGG);
            String optionStr = clickedItem.getItemMeta().getPersistentDataContainer().get(rawOptionKey, PersistentDataType.STRING);
            if (optionStr == null) return;
            if (!boughtOptions.contains(optionStr) && !player.hasPermission("customggbg.alloptions")) {
                int price = fileManager.getOptionPrice(isOptionSpecial(data.mode(), optionStr));
                if (coinManager.hasEnoughCoins(player, price)) {
                    if (coinManager.withdrawPlayer(player, price)) {
                        ggReplaceManager.addBoughtOption(player, optionStr, data.mode().isGG);
                        String colored = ChatColor.translateAlternateColorCodes('&', optionStr);
                        player.sendMessage(Component.text("Du hast die Option gekauft: " + colored));
                        if (event.getClick() == ClickType.RIGHT) {
                            if (ggReplaceManager.updateFavorites(player, optionStr, data.mode().isGG)) {
                                player.sendMessage(colored + "§f wurde zu Favoriten hinzugefügt!");
                            }
                        }
                    }
                    open(player, data.mode(), data.page());
                } else {
                    player.sendMessage(Component.text("Du hast nicht genug Coins um diese Option zu kaufen."));
                }
                return;
            }

            if (event.getClick() == ClickType.RIGHT){
                String option = clickedItem.getItemMeta().getPersistentDataContainer().get(rawOptionKey, PersistentDataType.STRING);
                if (option == null) return;
                String coloredOption = ChatColor.translateAlternateColorCodes('&', option);
                if(ggReplaceManager.updateFavorites(player, option, data.mode().isGG)){
                    player.sendMessage(coloredOption + "§f wurde zu Favoriten hinzugefügt!");
                } else {
                    player.sendMessage(coloredOption + "§f wurde von Favoriten entfernt!");
                }
                open(player, data.mode(), data.page());
                return;
            }

            Component option = clickedItem.getItemMeta().displayName();
            if (ggReplaceManager.setReplace(player, LegacyComponentSerializer.legacyAmpersand().serialize(option), data.mode().isGG)){
                player.sendMessage(
                    Component.text("Deine '")
                        .append(Component.text((data.mode().isGG ? "gg" : "bg")))
                        .append(Component.text("' Nachricht ist jetzt "))
                        .append(option)
                );
            } else {
                player.sendMessage("Dein " + (data.mode().isGG ? "gg" : "bg") + " wurde zurückgesetzt");
            }
            player.closeInventory();
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        if (playerOptions.containsKey(player.getUniqueId()) && event.getInventory().equals(playerOptions.get(player.getUniqueId()).gui())) {
            playerOptions.remove(player.getUniqueId());
        }
    }

    private ItemStack createOptionItem(String name, Material material, Player player, OptionGuiMode mode) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            String selectedOption = ggReplaceManager.getReplace(player, mode.isGG);
            String strippedSelectedOption = selectedOption == null ? null : ChatColor.stripColor(selectedOption);
            List<String> favoriteOptions = ggReplaceManager.getFavorites(player, mode.isGG);
            List<String> strippedFavoriteOptions = favoriteOptions.stream().map(ChatColor::stripColor).toList();
            List<String> lore = new ArrayList<>();

            List<String> boughtOptions = ggReplaceManager.getBoughtOptions(player, mode.isGG);
            if (boughtOptions.contains(name) || player.hasPermission("customggbg.alloptions")) {
                lore.add("§a§lGekauft");
            } else {
                int price = fileManager.getOptionPrice(isOptionSpecial(mode, name));
                lore.add("§cPris: " + price + " Coins");
                if (coinManager.hasEnoughCoins(player, price)) {
                    lore.add("§7Klicke zum kaufen");
                } else {
                    lore.add("§cDu hast nicht genug coins");
                }
            }

            if (strippedSelectedOption != null && strippedSelectedOption.equals(ChatColor.stripColor(name))) {
                lore.add("§a§lAusgewählt");
                meta.addEnchant(Enchantment.UNBREAKING, 1, true);
                meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            }

            if (strippedFavoriteOptions.contains(ChatColor.stripColor(name))) {
                lore.add("§a§lFavorit");
                meta.addEnchant(Enchantment.UNBREAKING, 1, true);
                meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            }
            meta.setLore(lore);
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
            meta.getPersistentDataContainer().set(rawOptionKey, PersistentDataType.STRING, name);
            item.setItemMeta(meta);
        }
        return item;
    }
}