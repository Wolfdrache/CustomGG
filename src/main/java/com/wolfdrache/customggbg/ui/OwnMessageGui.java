package com.wolfdrache.customggbg.ui;

import com.comphenix.protocol.*;
import com.comphenix.protocol.events.*;
import net.wesjd.anvilgui.AnvilGUI;
import com.wolfdrache.customggbg.managers.GgReplaceManager;
import com.wolfdrache.customggbg.managers.ColorButtonManager;
import com.wolfdrache.customggbg.managers.FileManager;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class OwnMessageGui implements Listener {
    private final GgReplaceManager ggReplaceManager;
    private final JavaPlugin plugin;
    private final ProtocolManager protocolManager;
    private final FileManager fileManager;

    // private final Map<UUID, ItemStack[]> storedInventoryItems = new HashMap<>();
    // private final Map<UUID, String> currentText = new HashMap<>();
    // private final Map<UUID, GuiMode> activeMode = new HashMap<>();
    // private final Set<UUID> activeSessions = new HashSet<>();
    private final Map<UUID, GuiData> pendingGuiData = new HashMap<>();

    public OwnMessageGui(GgReplaceManager ggReplaceManager, JavaPlugin plugin, FileManager fileManager) {
        this.ggReplaceManager = ggReplaceManager;
        this.plugin = plugin;
        this.protocolManager = ProtocolLibrary.getProtocolManager();
        this.fileManager = fileManager;

        registerPacketListener();
    }

    public void open(Player player, String initialText, GuiMode mode) {
        // storedInventoryItems.put(player.getUniqueId(), player.getInventory().getContents().clone());
        pendingGuiData.put(player.getUniqueId(), new GuiData(initialText, mode, player.getInventory().getContents().clone()));
        player.getInventory().clear();

        ColorButtonManager.giveColorBlocks(player);

        // activeSessions.add(player.getUniqueId());
        // currentText.put(player.getUniqueId(), initialText);
        // activeMode.put(player.getUniqueId(), mode);

        buildGui(player, initialText, mode);
    }

    private void buildGui(Player player, String initialText, GuiMode mode) {
        new AnvilGUI.Builder()
                .onClick((slot, snapshot) -> {

                    if (slot != AnvilGUI.Slot.OUTPUT) return List.of();

                    // String text = currentText.getOrDefault(player.getUniqueId(), "");
                    String text = pendingGuiData.getOrDefault(player.getUniqueId(), new GuiData("", mode, new ItemStack[0])).getText();

                    String colored = ChatColor.translateAlternateColorCodes('&', text);

                    if (!mode.isAdd) {
                        ggReplaceManager.setReplace(player.getUniqueId(), colored, mode.isGG);
                        player.sendMessage("Set " + (mode.isGG ? "GG" : "BG") + " to: " + colored);
                    } else {
                        fileManager.addOption(colored, mode.isGG, mode.isSpecial);

                        player.sendMessage("Added new option: " + colored + " to " + (mode.isSpecial ? "special " : "") + (mode.isGG ? "GG" : "BG"));
                    }

                    restoreInventory(player);
                    // activeSessions.remove(player.getUniqueId());
                    pendingGuiData.remove(player.getUniqueId());

                    return List.of(AnvilGUI.ResponseAction.close());
                })
                .itemOutput(createOutputItem(initialText))
                .text(initialText)
                .title("Enter your " + (mode.isGG ? "GG" : "BG") + " text")
                .plugin(plugin)
                .onClose(state -> {
                    // restoreInventory(state.getPlayer());
                    // activeSessions.remove(state.getPlayer().getUniqueId());
                    // activeMode.remove(state.getPlayer().getUniqueId());
                    pendingGuiData.remove(state.getPlayer().getUniqueId());
                })
                .open(player);
    }

    private void registerPacketListener() {
        protocolManager.addPacketListener(new PacketAdapter(plugin,
                ListenerPriority.NORMAL,
                PacketType.Play.Client.ITEM_NAME) {

            @Override
            public void onPacketReceiving(PacketEvent event) {
                Player player = event.getPlayer();
                UUID id = player.getUniqueId();

                // if (!activeSessions.contains(id)) return;
                if (!pendingGuiData.containsKey(id)) return;

                String text = event.getPacket().getStrings().read(0);
                // currentText.put(id, text);
                GuiData data = pendingGuiData.get(id);
                if (data != null) {
                    data.setText(text);
                }

                Bukkit.getScheduler().runTask(plugin, () -> updateOutput(player, text));
            }
        });
    }

    private void updateOutput(Player player, String text) {
        Inventory inv = player.getOpenInventory().getTopInventory();
        if (inv == null) return;

        ItemStack item = createOutputItem(text);
        inv.setItem(2, item);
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

        // if (storedInventoryItems.containsKey(id)) {
        //     player.getInventory().setContents(storedInventoryItems.get(id));
        //     storedInventoryItems.remove(id);
        // }

        if(pendingGuiData.containsKey(id)) {
            player.getInventory().setContents(pendingGuiData.get(id).getInventoryItems());
            pendingGuiData.remove(id);
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        UUID id = player.getUniqueId();
        // if (!activeSessions.contains(id)) return;
        if (!pendingGuiData.containsKey(id)) return;

        if (event.getClickedInventory() == null ||
                event.getClickedInventory() != player.getInventory()) {
            return;
        }

        ItemStack item = event.getCurrentItem();
        if (item == null || !item.hasItemMeta()) return;

        if (!(item.getType().name().endsWith("_WOOL")
                || item.getType().name().endsWith("_CONCRETE")
                || item.getType().name().endsWith("_TERRACOTTA")))
            return;

        List<String> lore = item.getItemMeta().getLore();
        if (lore == null || lore.size() < 2) return;

        event.setCancelled(true);

        String code = ChatColor.stripColor(lore.get(1));

        // String current = currentText.getOrDefault(id, "&a&lGG");
        String current = pendingGuiData.getOrDefault(id, new GuiData("&a&lGG", GuiMode.GG, new ItemStack[0])).getText();
        if (current.length() == 1)
            current = code;
        else if (!current.contains("&")){
            current = code + current;
        }
        else {
            current += code;
        }
        String newText = current;

        // currentText.put(id, newText);
        GuiData data = pendingGuiData.get(id);
        if (data != null) {
            data.setText(newText);
        }

        Bukkit.getScheduler().runTask(plugin, () -> {
            // GuiMode mode = activeMode.getOrDefault(id, GuiMode.GG);
            GuiMode mode = pendingGuiData.getOrDefault(id, new GuiData("", GuiMode.GG, new ItemStack[0])).getMode();
            player.closeInventory();
            open(player, newText, mode);
        });

        updateOutput(player, newText);
    }
}

final class GuiData {
    private String text;
    private GuiMode mode;
    private ItemStack[] inventoryItems;

    public GuiData(String text, GuiMode mode, ItemStack[] inventoryItems) {
        this.text = text;
        this.mode = mode;
        this.inventoryItems = inventoryItems;
    }

    public String getText() {
        return text;
    }
    public GuiMode getMode() {
        return mode;
    }
    public ItemStack[] getInventoryItems() {
        return inventoryItems;
    }
    public void setText(String text) {
        this.text = text;
    }
}