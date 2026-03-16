package com.wolfdrache.customggbg.ui;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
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
    private final Map<UUID, String> currentAnvilText = new HashMap<>();

    private final Map<UUID, ItemStack[]> storedInventoryItems = new HashMap<>();

    public OwnBgGui(GgReplaceManager ggReplaceManager, JavaPlugin plugin) {
        this.ggReplaceManager = ggReplaceManager;
        this.plugin = plugin;
    }

    public void open(Player player) {
        storedInventoryItems.put(player.getUniqueId(), player.getInventory().getContents());
        player.getInventory().clear();
        giveColorBlocks(player);
        buildGui(player, "&l");
    }

    private void buildGui(Player player, String initialText) {
        new AnvilGUI.Builder()
                .onClick((slot, snapshot) -> {

                    String text = snapshot.getText();
                    if (text == null) text = "";

                    currentAnvilText.put(snapshot.getPlayer().getUniqueId(), text);

                    ItemStack output = new ItemStack(Material.PAPER);
                    ItemMeta meta = output.getItemMeta();
                    meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', text));
                    output.setItemMeta(meta);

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

                    currentAnvilText.remove(snapshot.getPlayer().getUniqueId());

                    return List.of(AnvilGUI.ResponseAction.close());
                })
                .itemOutput(CreateOutputItem(initialText))
                .text(initialText)
                .title("Enter your BG text")
                .plugin(plugin)
                .onClose(state -> {
                    UUID playerId = state.getPlayer().getUniqueId();
                    currentAnvilText.remove(playerId);
                    if (storedInventoryItems.containsKey(playerId)) {
                        state.getPlayer().getInventory().setContents(storedInventoryItems.get(playerId));
                        storedInventoryItems.remove(playerId);
                    }
                })
                .open(player);
    }

    private ItemStack CreateOutputItem(String text) {
        ItemStack item = new ItemStack(Material.NAME_TAG);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', text));
        item.setItemMeta(meta);
        return item;
    }

    private void giveColorBlocks(Player player) {
        addColorBlock(player, Material.RED_WOOL, "&c", ChatColor.RED + "Red");
        addColorBlock(player, Material.BLUE_WOOL, "&9", ChatColor.BLUE + "Blue");
        addColorBlock(player, Material.GREEN_WOOL, "&a", ChatColor.GREEN + "Green");
        addColorBlock(player, Material.YELLOW_WOOL, "&e", ChatColor.YELLOW + "Yellow");
        addColorBlock(player, Material.BLACK_WOOL, "&0", ChatColor.BLACK + "Black");
        addColorBlock(player, Material.WHITE_WOOL, "&f", ChatColor.WHITE + "White");
    }

    private void addColorBlock(Player player, Material mat, String code, String name) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(name);
        meta.setLore(Arrays.asList(ChatColor.GRAY + "Click to add color code", ChatColor.DARK_GRAY + code));

        item.setItemMeta(meta);

        player.getInventory().addItem(item);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {

        if (!(event.getWhoClicked() instanceof Player player)) return;

        ItemStack item = event.getCurrentItem();
        if (item == null || !item.hasItemMeta()) return;

        ItemMeta meta = item.getItemMeta();
        if (!meta.hasLore()) return;

        List<String> lore = meta.getLore();
        if (lore.size() < 2) return;

        String code = ChatColor.stripColor(lore.get(1));

        if (!code.startsWith("&")) return;

        event.setCancelled(true);

        String current = currentAnvilText.getOrDefault(player.getUniqueId(), "&l");
        buildGui(player, current + code);
    }
}