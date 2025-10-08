package cn.panda.playerworldpro.gui;

import cn.panda.playerworldpro.PlayerWorldsPro;
import cn.panda.playerworldpro.data.ConfigManager;
import cn.panda.playerworldpro.data.WorldManager;
import cn.panda.playerworldpro.data.ConfigManager.ConfigType;
import cn.panda.playerworldpro.data.MaterialUtil;
import cn.panda.playerworldpro.data.MaterialUtil.MaterialType;
import java.util.ArrayList;
import org.bukkit.Bukkit;
import org.bukkit.Difficulty;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class DifficultyGUI implements Listener {

    private final PlayerWorldsPro plugin;
    private final ConfigManager configManager;
    private final WorldManager worldManager;
    private final MaterialUtil materialUtil;

    public DifficultyGUI(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.worldManager = plugin.getWorldManager();
        this.materialUtil = new MaterialUtil();
    }

    public void openDifficultyChangeGUI(Player player, String playerName) {
        if (!plugin.getMainMenuGUI().getWorldSettingsData().containsKey(player.getName())) {
            player.closeInventory();
            player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Unloaded-World").replace("&", "§"));
            return;
        }
        String worldOwner = plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName());
        String baseWorldName = plugin.getWorldManager().getBaseWorldName(worldOwner);
        if (Bukkit.getWorld(baseWorldName) == null) {
            player.closeInventory();
            player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Unloaded-World").replace("&", "§"));
            return;
        }
        if (plugin.getConfig().getBoolean("Permissions.Change-Difficulty") && !player.hasPermission("PlayerWorldsPro.changeDifficulty")) {
            player.closeInventory();
            player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Difficulty.Insufficient-Permission").replace("&", "§"));
            return;
        }
        Inventory inventory = Bukkit.createInventory(null, 27, configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Difficulty.Title").replace("&", "§"));
        player.openInventory(inventory);
        inventory.setItem(10, createPeacefulItem());
        inventory.setItem(12, createEasyItem());
        inventory.setItem(14, createNormalItem());
        inventory.setItem(16, createHardItem());
    }
    // 创建和平模式的物品
    private ItemStack createPeacefulItem() {
        ItemStack itemStack = new ItemStack(Material.GOLDEN_APPLE);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Difficulty.Items.Peaceful.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Change-Difficulty.Items.Peaceful.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建简单模式的物品
    private ItemStack createEasyItem() {
        ItemStack itemStack = new ItemStack(materialUtil.getMaterial(MaterialType.WOODEN_SWORD));
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Difficulty.Items.Easy.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Change-Difficulty.Items.Easy.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建普通模式的物品
    private ItemStack createNormalItem() {
        ItemStack itemStack = new ItemStack(Material.IRON_SWORD);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Difficulty.Items.Normal.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Change-Difficulty.Items.Normal.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建困难模式的物品
    private ItemStack createHardItem() {
        ItemStack itemStack = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Difficulty.Items.Hard.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Change-Difficulty.Items.Hard.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Difficulty.Title").replace("&", "§"))) {
            if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta() || !event.getCurrentItem().getItemMeta().hasDisplayName())
                return;
            event.setCancelled(true);
            String itemName = event.getCurrentItem().getItemMeta().getDisplayName();
            String playerName = plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName());
            String baseWorld = plugin.getWorldManager().getBaseWorldName(playerName);
            if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Difficulty.Items.Peaceful.Displayname").replace("&", "§"))) {
                worldManager.setWorldDifficulty(playerName, baseWorld, Difficulty.PEACEFUL);
                player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Difficulty.Peaceful").replace("&", "§"));
            } else if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Difficulty.Items.Easy.Displayname").replace("&", "§"))) {
                worldManager.setWorldDifficulty(playerName, baseWorld, Difficulty.EASY);
                player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Difficulty.Easy").replace("&", "§"));
            } else if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Difficulty.Items.Normal.Displayname").replace("&", "§"))) {
                worldManager.setWorldDifficulty(playerName, baseWorld, Difficulty.NORMAL);
                player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Difficulty.Normal").replace("&", "§"));
            } else if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Difficulty.Items.Hard.Displayname").replace("&", "§"))) {
                worldManager.setWorldDifficulty(playerName, baseWorld, Difficulty.HARD);
                player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Difficulty.Hard").replace("&", "§"));
            }
            player.closeInventory();
            player.updateInventory();
            plugin.getMainMenuGUI().getWorldSettingsData().remove(player.getName());

        }
    }
}