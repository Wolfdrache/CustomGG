package com.wolfdrache.customggbg.ui;

import com.comphenix.protocol.*;
import com.comphenix.protocol.events.*;
import com.wolfdrache.customggbg.model.OwnMsgGuiData;
import com.wolfdrache.helper.Helper;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.wesjd.anvilgui.AnvilGUI;
import com.wolfdrache.customggbg.managers.GgReplaceManager;
import com.wolfdrache.customggbg.managers.ColorButtonManager;
import com.wolfdrache.customggbg.managers.FileManager;
import com.wolfdrache.customggbg.model.OwnMsgGuiMode;
import com.wolfdrache.customggbg.model.ReplaceTextModel;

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
    private EditGui editGui;

    private final Map<UUID, OwnMsgGuiData> pendingGuiData = new HashMap<>();
    private final Set<UUID> colorButtonReopen = new HashSet<>();

    private final ItemStack setFavoriteItemButton;

    public OwnMessageGui(GgReplaceManager ggReplaceManager, JavaPlugin plugin, FileManager fileManager) {
        this.ggReplaceManager = ggReplaceManager;
        this.plugin = plugin;
        this.protocolManager = ProtocolLibrary.getProtocolManager();
        this.fileManager = fileManager;
        this.setFavoriteItemButton = Helper.createNamedItem(Material.EMERALD, "§6Als Favorite setzen");

        registerPacketListener();
    }

    public void setEditGui(EditGui editGui) {
        this.editGui = editGui;
    }

    public void open(Player player, String initialText, OwnMsgGuiMode mode) {
        UUID id = player.getUniqueId();
        OwnMsgGuiData existing = pendingGuiData.get(id);

        // Keep original inventory snapshot across GUI reopen cycles
        ItemStack[] originalInventory = (existing != null && existing.inventoryItems != null)
                ? existing.inventoryItems
                : player.getInventory().getContents().clone();

        pendingGuiData.put(id, new OwnMsgGuiData(initialText, mode, originalInventory));
        player.getInventory().clear();

        ColorButtonManager.giveColorBlocks(player);
        buildGui(player, initialText, mode);
    }

    private void buildGui(Player player, String initialText, OwnMsgGuiMode mode) {
        if (mode == OwnMsgGuiMode.GG || mode == OwnMsgGuiMode.BG){
            player.getInventory().setItem(35, setFavoriteItemButton);
        }
        new AnvilGUI.Builder()
                .onClick((slot, snapshot) -> {

                    if (slot != AnvilGUI.Slot.OUTPUT) return List.of();

                    OwnMsgGuiData data = pendingGuiData.getOrDefault(player.getUniqueId(), new OwnMsgGuiData("", mode, new ItemStack[0]));
                    String text = data.text;

                    String colored = ChatColor.translateAlternateColorCodes('&', text);

                    if (mode.isAdd) {
                        if(fileManager.addOption(new ReplaceTextModel(text, mode.isGG, mode.isSpecial))) {
                            player.sendMessage(colored + "§f Als neue Option für " + (mode.isSpecial ? "Special " : "") + (mode.isGG ? "GG" : "BG") + " hinzugefügt.");
                            restoreInventory(player);
                        } else {
                            player.sendMessage(colored + "§f konnte nicht als neue Option für " + (mode.isSpecial ? "Special" : "") + (mode.isGG ? "GG" : "BG") + " hinzugefügt werden.");
                        }

                    } else if (mode.isEdit){
                        data.completedEditRename = true;
                        editGui.open(player, new ReplaceTextModel(text, mode.isGG, mode.isSpecial));
                    } else {
                        ggReplaceManager.setReplace(player, colored, mode.isGG);
                        player.sendMessage("Dein " + (mode.isGG ? "GG" : "BG") + " wurde gesetzt auf: " + colored);
                    }

                    restoreInventory(player);
                    pendingGuiData.remove(player.getUniqueId());

                    return List.of(AnvilGUI.ResponseAction.close());
                })
                .itemOutput(createOutputItem(initialText))
                .text(initialText)
                .title("Gib dein " + (mode.isGG ? "GG" : "BG") + " Text ein")
                .plugin(plugin)
                .onClose(state -> {
                    UUID playerId = state.getPlayer().getUniqueId();
                    OwnMsgGuiData data = pendingGuiData.get(playerId);
                    if (colorButtonReopen.contains(playerId)){
                        colorButtonReopen.remove(playerId);
                        return;
                    }
                    if (mode.isEdit && data != null && !data.completedEditRename && editGui != null) {
                        editGui.removeSession(playerId);
                    }
                    colorButtonReopen.remove(playerId);
                    restoreInventory(state.getPlayer());
                    pendingGuiData.remove(playerId);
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

                if (!pendingGuiData.containsKey(id)) return;

                String text = event.getPacket().getStrings().read(0);
                OwnMsgGuiData data = pendingGuiData.get(id);
                if (data != null) {
                    data.text = text;
                }

                Bukkit.getScheduler().runTask(plugin, () -> updateOutput(player, text));
            }
        });
    }

    private void updateOutput(Player player, String text) {
        Inventory inv = player.getOpenInventory().getTopInventory();

        ItemStack item = createOutputItem(text);
        inv.setItem(2, item);
    }

    private ItemStack createOutputItem(String text) {
        ItemStack item = new ItemStack(Material.NAME_TAG);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text(ChatColor.translateAlternateColorCodes('&', text)));
        item.setItemMeta(meta);

        return item;
    }

    private void restoreInventory(Player player) {
        UUID id = player.getUniqueId();

        if(pendingGuiData.containsKey(id)) {
            player.getInventory().setContents(pendingGuiData.get(id).inventoryItems);
            pendingGuiData.remove(id);
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        UUID id = player.getUniqueId();
        if (!pendingGuiData.containsKey(id)) return;

        if (event.getClickedInventory() == null ||
                event.getClickedInventory() != player.getInventory()) {
            return;
        }

        ItemStack item = event.getCurrentItem();
        if (item == null || !item.hasItemMeta()) return;

        if (item.equals(setFavoriteItemButton)){
            OwnMsgGuiData data = pendingGuiData.getOrDefault(id, new OwnMsgGuiData("&a&lGG", OwnMsgGuiMode.GG, new ItemStack[0]));
            String currentText = data.text;
            ggReplaceManager.updateFavorites(player, currentText, data.mode.isGG);
            String colored = ChatColor.translateAlternateColorCodes('&', currentText);
            player.sendMessage(colored + "§f wurde zu deinen " + (data.mode.isGG ? "GG" : "BG") + "Favoriten hinzugefügt");
            restoreInventory(player);
            player.closeInventory();
            return;
        }

        if (!ColorButtonManager.colorBlockMaterials.contains(item.getType())) return;

        List<Component> lore = item.getItemMeta().lore();
        if (lore == null || lore.size() < 2) return;

        event.setCancelled(true);

        String code = PlainTextComponentSerializer.plainText().serialize(lore.get(1));

        String current = pendingGuiData.getOrDefault(id, new OwnMsgGuiData("&a&lGG", OwnMsgGuiMode.GG, new ItemStack[0])).text;
        if (current.length() == 1)
            current = code;
        else if (!current.contains("&")){
            current = code + current;
        }
        else {
            current += code;
        }
        String newText = current;

        OwnMsgGuiData data = pendingGuiData.get(id);
        if (data != null) {
            data.text = newText;
        }

        Bukkit.getScheduler().runTask(plugin, () -> {
            OwnMsgGuiMode mode = pendingGuiData.getOrDefault(id, new OwnMsgGuiData("", OwnMsgGuiMode.GG, new ItemStack[0])).mode;
            colorButtonReopen.add(id);
            player.closeInventory();
            open(player, newText, mode);
        });

        updateOutput(player, newText);
    }
}