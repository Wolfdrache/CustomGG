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

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class OwnBgGui {

    private final GgReplaceManager ggReplaceManager;
    private final ProtocolManager protocolManager;
    private final JavaPlugin plugin;

    private static final List<String> COLORS = Arrays.asList(
            "&c", "&6", "&e", "&a", "&b", "&d"
    );

    private static final List<String> COLOR_NAMES = Arrays.asList(
            "Red", "Orange", "Yellow", "Green", "Aqua", "Purple"
    );

    public OwnBgGui(GgReplaceManager ggReplaceManager, JavaPlugin plugin) {
        this.ggReplaceManager = ggReplaceManager;
        this.protocolManager = ProtocolLibrary.getProtocolManager();
        this.plugin = plugin;
    }

    public void open(Player player) {
        buildGui(player, "");
    }

    private void buildGui(Player player, String initialText) {
        new AnvilGUI.Builder()
                .onClick((slot, snapshot) -> {
                    // Only handle output slot
                    if (slot != AnvilGUI.Slot.OUTPUT) return List.of();

                    String input = snapshot.getText();
                    if (input == null || input.isEmpty()) {
                        snapshot.getPlayer().sendMessage(ChatColor.RED + "Please enter a custom BG message.");
                        return List.of();
                    }

                    UUID playerId = snapshot.getPlayer().getUniqueId();
                    ggReplaceManager.replaceBg(playerId, ChatColor.translateAlternateColorCodes('&', input));
                    snapshot.getPlayer().sendMessage(ChatColor.GREEN + "Your custom BG message has been set to: " + ChatColor.translateAlternateColorCodes('&', input));
                    return List.of(AnvilGUI.ResponseAction.close());
                })
                .preventClose()
                .text(initialText)
                .title("Enter your BG text")
                .plugin(plugin) // Assuming your manager has a getPlugin() method
                .onClose(state -> {}) // Optional: handle close
                .open(player);

        // Add color injection via ProtocolLib packets
        injectColorButtons(player);
    }

    private void injectColorButtons(Player player) {
        protocolManager.addPacketListener(new PacketAdapter(
                plugin,
                ListenerPriority.NORMAL,
                PacketType.Play.Client.WINDOW_CLICK
        ) {
            @Override
            public void onPacketReceiving(PacketEvent event) {
                if (!event.getPlayer().equals(player)) return;

                // Here you can detect clicks on your "color buttons" in the GUI (slot numbers)
                int slot = event.getPacket().getIntegers().read(1);
                if (slot >= 0 && slot < COLORS.size()) {
                    String currentText = ""; // get current AnvilGUI text (reflection or snapshot)
                    String newText = currentText + COLORS.get(slot);
                    // Update AnvilGUI input without reopening using AnvilGUI API
                    // Note: AnvilGUI 1.10+ supports stateSnapshot.replaceInputText(newText)
                    // This is conceptual; exact API depends on snapshot reference
                }
            }
        });
    }
}