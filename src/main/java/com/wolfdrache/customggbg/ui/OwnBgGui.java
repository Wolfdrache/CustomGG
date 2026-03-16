package com.wolfdrache.customggbg.ui;

import net.wesjd.anvilgui.AnvilGUI;
import com.wolfdrache.customggbg.managers.GgReplaceManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.Map;
import java.util.HashMap;

public class OwnBgGui implements Listener {

    private final GgReplaceManager ggReplaceManager;
    private final JavaPlugin plugin;

    private final Map<UUID, ItemStack[]> storedInventoryItems = new HashMap<>();

    public OwnBgGui(GgReplaceManager ggReplaceManager, JavaPlugin plugin) {
        this.ggReplaceManager = ggReplaceManager;
        this.plugin = plugin;
    }

    public void open(Player player) {
        storedInventoryItems.put(player.getUniqueId(), player.getInventory().getContents().clone());
        player.getInventory().clear();

        giveColorBlocks(player);
        buildGui(player, "&l");
    }

    private void buildGui(Player player, String initialText) {
        new AnvilGUI.Builder()
                .onClick((slot, snapshot) -> {

                    String text = snapshot.getText();
                    if (text == null) text = "";

                    if (slot != AnvilGUI.Slot.OUTPUT) {
                        return List.of();
                    }

                    if (text.isEmpty()) {
                        snapshot.getPlayer().sendMessage(ChatColor.RED + "Please enter a custom BG message.");
                        return List.of();
                    }

                    String colored = ChatColor.translateAlternateColorCodes('&', text);

                    ggReplaceManager.replaceBg(snapshot.getPlayer().getUniqueId(), colored);

                    snapshot.getPlayer().sendMessage(
                            ChatColor.GREEN + "Your custom BG message has been set to: " +
                                    ChatColor.translateAlternateColorCodes('&', colored)
                    );

                    restoreInventory(snapshot.getPlayer());

                    return List.of(AnvilGUI.ResponseAction.close());
                })
                .itemOutput(createOutputItem(initialText))
                .text(initialText)
                .title("Enter your BG text")
                .plugin(plugin)
                .onClose(state -> restoreInventory(state.getPlayer()))
                .open(player);
    }

    private ItemStack createOutputItem(String text) {
        ItemStack item = new ItemStack(Material.NAME_TAG);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', text));
        item.setItemMeta(meta);

        return item;
    }

    private void restoreInventory(Player player) {
        UUID id = player.getUniqueId();

        if (storedInventoryItems.containsKey(id)) {
            player.getInventory().setContents(storedInventoryItems.get(id));
            storedInventoryItems.remove(id);
        }
    }

    private void giveColorBlocks(Player player) {

        // slot numbers can be freely changed
        addColorBlock(player, 10, Material.RED_WOOL, "&c", ChatColor.RED + "Red");
        addColorBlock(player, 11, Material.BLUE_WOOL, "&9", ChatColor.BLUE + "Blue");
        addColorBlock(player, 12, Material.GREEN_WOOL, "&a", ChatColor.GREEN + "Green");
        addColorBlock(player, 14, Material.YELLOW_WOOL, "&e", ChatColor.YELLOW + "Yellow");
        addColorBlock(player, 15, Material.BLACK_WOOL, "&0", ChatColor.BLACK + "Black");
        addColorBlock(player, 16, Material.WHITE_WOOL, "&f", ChatColor.WHITE + "White");
    }

    private void addColorBlock(Player player, int slot, Material mat, String code, String name) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(name);
        meta.setLore(Arrays.asList(
                ChatColor.GRAY + "Color code:",
                ChatColor.YELLOW + code
        ));

        item.setItemMeta(meta);

        player.getInventory().setItem(slot, item);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {

        if (!(event.getWhoClicked() instanceof Player player)) return;

        UUID id = player.getUniqueId();

        if (!storedInventoryItems.containsKey(id)) return;

        ItemStack item = event.getCurrentItem();
        if (item == null) return;

        // Prevent moving the color blocks
        event.setCancelled(true);
    }
}