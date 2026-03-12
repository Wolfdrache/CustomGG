package com.wolfdrache.customggbg.ui;

import com.wolfdrache.customggbg.managers.GgReplaceManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class OwnGgGui implements Listener {
	private static final String ENTER_TEXT_PROMPT = ChatColor.RED + "Please enter your custom gg text in the anvil input field.";
	private static final Map<Integer, ColorButton> COLOR_BUTTONS = new LinkedHashMap<>();

	static {
		COLOR_BUTTONS.put(0, new ColorButton(Material.LIME_CONCRETE, "&a", "Green (&a)"));
		COLOR_BUTTONS.put(1, new ColorButton(Material.CYAN_CONCRETE, "&b", "Aqua (&b)"));
		COLOR_BUTTONS.put(2, new ColorButton(Material.RED_CONCRETE, "&c", "Red (&c)"));
		COLOR_BUTTONS.put(3, new ColorButton(Material.MAGENTA_CONCRETE, "&d", "Light Purple (&d)"));
		COLOR_BUTTONS.put(4, new ColorButton(Material.YELLOW_CONCRETE, "&e", "Yellow (&e)"));
		COLOR_BUTTONS.put(5, new ColorButton(Material.WHITE_CONCRETE, "&f", "White (&f)"));
		COLOR_BUTTONS.put(6, new ColorButton(Material.BLUE_CONCRETE, "&9", "Blue (&9)"));
		COLOR_BUTTONS.put(7, new ColorButton(Material.BLACK_CONCRETE, "&0", "Black (&0)"));
		COLOR_BUTTONS.put(8, new ColorButton(Material.GRAY_CONCRETE, "&7", "Gray (&7)"));
	}

	private final GgReplaceManager ggReplaceManager;
	private final Map<UUID, Map<Integer, ItemStack>> storedInventoryItems = new ConcurrentHashMap<>();
	private final Set<UUID> activeOwnGgSessions = ConcurrentHashMap.newKeySet();

	public OwnGgGui(GgReplaceManager ggReplaceManager) {
		this.ggReplaceManager = ggReplaceManager;
	}

	public void open(Player player) {
		injectColorButtons(player);
		OwnGgInventoryHolder holder = new OwnGgInventoryHolder();
		Inventory anvilGui = Bukkit.createInventory(holder, InventoryType.ANVIL);
		holder.setInventory(anvilGui);
		anvilGui.setItem(0, createInputItem());
		activeOwnGgSessions.add(player.getUniqueId());
		player.openInventory(anvilGui);
	}

	@EventHandler
	public void onPrepareAnvil(PrepareAnvilEvent event) {
		UUID playerId = event.getView().getPlayer().getUniqueId();
		if (!isOwnGgInventory(event.getView().getTopInventory(), playerId)) {
			return;
		}

		AnvilInventory anvilInventory = event.getInventory();

		String renameText = anvilInventory.getRenameText();
		anvilInventory.setRepairCost(0);
		if (renameText == null || renameText.trim().isEmpty()) {
			event.setResult(null);
			return;
		}

		ItemStack result = new ItemStack(Material.NAME_TAG);
		ItemMeta meta = result.getItemMeta();
		if (meta != null) {
			meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', renameText.trim()));
			result.setItemMeta(meta);
		}
		event.setResult(result);
	}

	@EventHandler
	public void onInventoryClick(InventoryClickEvent event) {
		if (!(event.getWhoClicked() instanceof Player player)) {
			return;
		}

		if (!isOwnGgInventory(event.getView().getTopInventory(), player.getUniqueId())) {
			return;
		}

		if (!(event.getInventory() instanceof AnvilInventory anvilInventory)) {
			return;
		}

		event.setCancelled(true);

		if (event.getClickedInventory() != null
				&& event.getClickedInventory().getType() == InventoryType.PLAYER
				&& COLOR_BUTTONS.containsKey(event.getSlot())) {
			ColorButton button = COLOR_BUTTONS.get(event.getSlot());
			appendCodeToInput(anvilInventory, button.code());
			player.sendMessage(ChatColor.GRAY + "Added color code: " + button.code());
			return;
		}

		if (event.getRawSlot() != 2) {
			return;
		}

		String input = anvilInventory.getRenameText();
		if (input == null || input.trim().isEmpty()) {
			player.sendMessage(ENTER_TEXT_PROMPT);
			return;
		}

		String customMessage = input.trim();
		UUID playerUUID = player.getUniqueId();
		ggReplaceManager.replaceGg(playerUUID, customMessage);
		player.sendMessage("Your custom GG message has been set to: " + ChatColor.translateAlternateColorCodes('&', customMessage));
		player.closeInventory();
	}

	@EventHandler
	public void onInventoryClose(InventoryCloseEvent event) {
		if (!(event.getPlayer() instanceof Player player)) {
			return;
		}

		if (!isOwnGgInventory(event.getView().getTopInventory(), player.getUniqueId())) {
			return;
		}

		activeOwnGgSessions.remove(player.getUniqueId());

		restoreInventory(player);
	}

	private boolean isOwnGgInventory(Inventory inventory, UUID playerId) {
		boolean holderMatch = inventory != null && inventory.getHolder() instanceof OwnGgInventoryHolder;
		boolean sessionMatch = inventory != null
				&& inventory.getType() == InventoryType.ANVIL
				&& activeOwnGgSessions.contains(playerId);
		return holderMatch || sessionMatch;
	}

	private ItemStack createInputItem() {
		ItemStack inputItem = new ItemStack(Material.PAPER);
		ItemMeta meta = inputItem.getItemMeta();
		if (meta != null) {
			meta.setDisplayName("");
			inputItem.setItemMeta(meta);
		}
		return inputItem;
	}

	private void injectColorButtons(Player player) {
		UUID uuid = player.getUniqueId();
		if (storedInventoryItems.containsKey(uuid)) {
			return;
		}

		Map<Integer, ItemStack> backup = new HashMap<>();
		for (Map.Entry<Integer, ColorButton> entry : COLOR_BUTTONS.entrySet()) {
			int slot = entry.getKey();
			ItemStack existing = player.getInventory().getItem(slot);
			backup.put(slot, existing == null ? null : existing.clone());
			player.getInventory().setItem(slot, createColorButtonItem(entry.getValue()));
		}
		storedInventoryItems.put(uuid, backup);
		player.updateInventory();
	}

	private void restoreInventory(Player player) {
		Map<Integer, ItemStack> backup = storedInventoryItems.remove(player.getUniqueId());
		if (backup == null) {
			return;
		}

		for (Map.Entry<Integer, ItemStack> entry : backup.entrySet()) {
			int slot = entry.getKey();
			ItemStack previous = entry.getValue();
			player.getInventory().setItem(slot, previous == null ? null : previous.clone());
		}
		player.updateInventory();
	}

	private void appendCodeToInput(AnvilInventory anvilInventory, String code) {
		String current = anvilInventory.getRenameText();
		String next = (current == null ? "" : current) + code;

		ItemStack input = anvilInventory.getItem(0);
		if (input == null || input.getType() == Material.AIR) {
			input = new ItemStack(Material.PAPER);
		}

		ItemMeta meta = input.getItemMeta();
		if (meta != null) {
			meta.setDisplayName(next);
			input.setItemMeta(meta);
		}
		anvilInventory.setItem(0, input);
	}

	private ItemStack createColorButtonItem(ColorButton colorButton) {
		ItemStack item = new ItemStack(colorButton.material());
		ItemMeta meta = item.getItemMeta();
		if (meta != null) {
			meta.setDisplayName(colorButton.label());
			item.setItemMeta(meta);
		}
		return item;
	}

	private record ColorButton(Material material, String code, String label) {
	}

	private static final class OwnGgInventoryHolder implements InventoryHolder {
		private Inventory inventory;

		private void setInventory(Inventory inventory) {
			this.inventory = inventory;
		}

		@Override
		public Inventory getInventory() {
			return inventory;
		}
	}
}
