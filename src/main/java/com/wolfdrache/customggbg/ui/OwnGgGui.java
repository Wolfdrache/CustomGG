package com.wolfdrache.customggbg.ui;

import com.comphenix.protocol.*;
import com.comphenix.protocol.events.*;
import net.wesjd.anvilgui.AnvilGUI;
import com.wolfdrache.customggbg.managers.GgReplaceManager;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class OwnGgGui implements Listener {

    private final GgReplaceManager ggReplaceManager;
    private final JavaPlugin plugin;
    private final ProtocolManager protocolManager;

    private final Map<UUID, ItemStack[]> storedInventoryItems = new HashMap<>();
    private final Map<UUID, String> currentText = new HashMap<>();
    private final Set<UUID> activeSessions = new HashSet<>();

    public OwnGgGui(GgReplaceManager ggReplaceManager, JavaPlugin plugin) {
        this.ggReplaceManager = ggReplaceManager;
        this.plugin = plugin;
        this.protocolManager = ProtocolLibrary.getProtocolManager();

        registerPacketListener();
    }

    public void open(Player player) {
        storedInventoryItems.put(player.getUniqueId(), player.getInventory().getContents().clone());
        player.getInventory().clear();

        giveColorBlocks(player);

        activeSessions.add(player.getUniqueId());
        currentText.put(player.getUniqueId(), "&l");

        buildGui(player, "&l");
    }

    private void buildGui(Player player, String initialText) {
        new AnvilGUI.Builder()
                .onClick((slot, snapshot) -> {

                    if (slot != AnvilGUI.Slot.OUTPUT) return List.of();

                    String text = currentText.getOrDefault(player.getUniqueId(), "");

                    if (text.isEmpty()) {
                        player.sendMessage(ChatColor.GREEN + "Please enter a custom GG message.");
                        return List.of();
                    }

                    String colored = ChatColor.translateAlternateColorCodes('&', text);

                    ggReplaceManager.replaceGg(player.getUniqueId(), colored);

                    player.sendMessage(ChatColor.GREEN + "Set to: " + colored);

                    restoreInventory(player);
                    activeSessions.remove(player.getUniqueId());

                    return List.of(AnvilGUI.ResponseAction.close());
                })
                .itemOutput(createOutputItem(initialText))
                .text(initialText)
                .title("Enter your GG text")
                .plugin(plugin)
                .onClose(state -> {
                    restoreInventory(state.getPlayer());
                    activeSessions.remove(state.getPlayer().getUniqueId());
                })
                .open(player);
    }

    // 🔥 REAL-TIME INPUT VIA PROTOCOLLIB
    private void registerPacketListener() {
        protocolManager.addPacketListener(new PacketAdapter(plugin,
                ListenerPriority.NORMAL,
                PacketType.Play.Client.ITEM_NAME) {

            @Override
            public void onPacketReceiving(PacketEvent event) {
                Player player = event.getPlayer();
                UUID id = player.getUniqueId();

                if (!activeSessions.contains(id)) return;

                String text = event.getPacket().getStrings().read(0);
                currentText.put(id, text);

                Bukkit.getScheduler().runTask(plugin, () -> updateOutput(player, text));
            }
        });
    }

    // 🔄 Update output item live
    private void updateOutput(Player player, String text) {
        Inventory inv = player.getOpenInventory().getTopInventory();
        if (inv == null) return;

        ItemStack item = createOutputItem(text);
        inv.setItem(2, item); // output slot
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

    // 🎨 COLOR BLOCKS
    private void giveColorBlocks(Player player) {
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
                ChatColor.GRAY + "Click to insert:",
                ChatColor.YELLOW + code
        ));

        item.setItemMeta(meta);
        player.getInventory().setItem(slot, item);
    }

    // 🎯 CLICK HANDLING (insert color codes)
    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        UUID id = player.getUniqueId();
        if (!activeSessions.contains(id)) return;

        event.setCancelled(true);

        ItemStack item = event.getCurrentItem();
        if (item == null || !item.hasItemMeta()) return;

        List<String> lore = item.getItemMeta().getLore();
        if (lore == null || lore.size() < 2) return;

        String code = ChatColor.stripColor(lore.get(1));

        // 🔥 append color code to current text
        String newText = currentText.getOrDefault(id, "") + code;
        currentText.put(id, newText);

        // 🔥 update anvil input WITHOUT reopening
        sendRenamePacket(player, newText);

        // 🔄 update output visually
        updateOutput(player, newText);
    }

    private void sendRenamePacket(Player player, String text) {
        PacketContainer packet = protocolManager.createPacket(PacketType.Play.Server.SET_SLOT);

        // slot 0 = input slot
        ItemStack paper = new ItemStack(Material.PAPER);
        ItemMeta meta = paper.getItemMeta();
        meta.setDisplayName(text);
        paper.setItemMeta(meta);

        packet.getIntegers().write(0, 0); // window id
        packet.getIntegers().write(1, 0); // slot
        packet.getItemModifier().write(0, paper);

        try {
            protocolManager.sendServerPacket(player, packet);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}