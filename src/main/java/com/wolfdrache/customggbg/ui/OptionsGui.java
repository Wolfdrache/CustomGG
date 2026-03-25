package com.wolfdrache.customggbg.ui;

import com.wolfdrache.customggbg.managers.GgReplaceManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.UUID;
import java.util.Map;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;

public class OptionsGui implements Listener {
    private final GgReplaceManager ggReplaceManager;
    private final Map<UUID, Boolean> playerOptions = new HashMap<>();
    private final Plugin plugin;
    private final int maxSize = 54;

    private List<String> ggOptions;
    private List<String> bgOptions;

    private List<String> specialGgOptions;
    private List<String> specialBgOptions;

    private final File optionsFile;
    private final File specialOptionsFile;

    public OptionsGui(GgReplaceManager ggReplaceManager, JavaPlugin plugin) {
        this.ggReplaceManager = ggReplaceManager;
        this.plugin = plugin;
        this.optionsFile = new File(plugin.getDataFolder(), "ggOptions.yml");
        this.specialOptionsFile = new File(plugin.getDataFolder(), "specialOptions.yml");
        loadOptionsFromFile();
    }

    private void loadOptionsFromFile() {
        FileConfiguration optionsConfig = YamlConfiguration.loadConfiguration(optionsFile);
        FileConfiguration specialOptionsConfig = YamlConfiguration.loadConfiguration(specialOptionsFile);

        List<String> loadedGgs = optionsConfig.getStringList("ggs");
        List<String> loadedBgs = optionsConfig.getStringList("bgs");

        this.specialGgOptions = specialOptionsConfig.getStringList("specialGgs");
        this.specialBgOptions = specialOptionsConfig.getStringList("specialBgs");

        if (!loadedGgs.isEmpty()) {
            this.ggOptions = loadedGgs;
        }
        else{
            ggOptions = loadDefaultOptions(true);
        }
        if (!loadedBgs.isEmpty()) {
            this.bgOptions = loadedBgs;
        }
        else{
            bgOptions = loadDefaultOptions(false);
        }
    }

    public void open(Player player, boolean isGg) {
        boolean specialPermission = player.hasPermission("customggbg.specialoptions");
        List<String> options = new ArrayList<>(isGg ? ggOptions : bgOptions);
        if (specialPermission) {
            List<String> specialOptions = isGg ? specialGgOptions : specialBgOptions;
            if (!specialOptions.isEmpty()) {
                options.addAll(specialOptions);
            }
        }
        int size = ((options.size() - 1) / 9 + 1) * 9;
        if (size > maxSize){
            size = maxSize;

            plugin.getLogger().warning("Too many options for " + (isGg ? "gg" : "bg") + "! Only the first " + maxSize + " from " + options.size() + " will be shown.");
            options = options.subList(0, maxSize);
        }
        Inventory gui = Bukkit.createInventory(null, size, isGg ? "GG Options" : "BG Options");
        playerOptions.put(player.getUniqueId(), isGg);
        for (int i = 0; i < options.size(); i++) {
            Material material = Material.PAPER;
            if (specialPermission) {
                List<String> specialOptions = isGg ? specialGgOptions : specialBgOptions;
                if (specialOptions.contains(options.get(i))) {
                    material = Material.NAME_TAG;
                }
            }
            gui.setItem(i, createOptionItem(options.get(i), material));
        }
        player.openInventory(gui);
    }

    @EventHandler
    public void OnInventoryClick(InventoryClickEvent event){
        Player player = (Player) event.getWhoClicked();
        UUID playerId = player.getUniqueId();
        Boolean isGg = playerOptions.get(playerId);
        if (isGg == null) {
            return;
        }
        if ((isGg && event.getView().getTitle().equals("GG Options")) || (!isGg && event.getView().getTitle().equals("BG Options"))) {
            event.setCancelled(true);
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem == null || clickedItem.getType() == Material.AIR) {
                return;
            }
            String option = clickedItem.getItemMeta().getDisplayName();
            player.sendMessage("Your '" + (isGg ? "gg" : "bg") + "' message is now " + option);
            ggReplaceManager.setReplace(playerId, option, isGg);
            player.closeInventory();
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        playerOptions.remove(player.getUniqueId());
    }

    private ItemStack createOptionItem(String name, Material material) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
            item.setItemMeta(meta);
        }
        return item;
    }

    private List<String> loadDefaultOptions(boolean isGg) {
        if (isGg) {
            return List.of(
                    "&2&lGGs",
                    "&a&lGood &2&lGame",
                    "&2&lGutes &a&lSpiel",
                    "&2&lGG &5&leZ",
                    "&a&lGG &6&lwp",
                    "&e&lWell &6&lPlayed",
                    "&6&lDie Coins",
                    "&3&lSkill"
            );
        } else {
            return List.of(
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
        }
    }
}