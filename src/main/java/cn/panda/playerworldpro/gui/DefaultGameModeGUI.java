package cn.panda.playerworldpro.gui;

import cn.panda.playerworldpro.PlayerWorldsPro;
import cn.panda.playerworldpro.data.ConfigManager;
import cn.panda.playerworldpro.data.WorldManager;
import cn.panda.playerworldpro.data.ConfigManager.ConfigType;
import java.util.ArrayList;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class DefaultGameModeGUI implements Listener {

    private final PlayerWorldsPro plugin;
    private final ConfigManager configManager;
    private final WorldManager worldManager;


    public DefaultGameModeGUI(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.worldManager = plugin.getWorldManager();
    }

    public void openDefaultGameModeGUI(Player player) {
        if (!plugin.getMainMenuGUI().getWorldSettingsData().containsKey(player.getName())) {
            player.closeInventory();
            player.updateInventory();
            return;
        }
        if (plugin.getConfig().getBoolean("Permissions.Change-Default-GameMode") && !player.hasPermission("PlayerWorldsPro.changeGameMode.default")) {
            player.closeInventory();
            player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Default-GameMode.Insufficient-Permission").replace("&", "§"));
            return;
        }
        Inventory inventory = Bukkit.createInventory(null, 27, configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Default-GameMode.Title").replace("&", "§"));
        player.openInventory(inventory);
        inventory.setItem(10, createSurvivalItem());
        inventory.setItem(12, createCreativeItem());
        inventory.setItem(14, createAdventureItem());
        inventory.setItem(16, createSpectatorItem());
    }
    // 创建生存模式的物品
    private ItemStack createSurvivalItem() {
        ItemStack itemStack = new ItemStack(Material.STONE_PICKAXE);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Default-GameMode.Items.Survival.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Change-Default-GameMode.Items.Survival.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建创造模式的物品
    private ItemStack createCreativeItem() {
        ItemStack itemStack = new ItemStack(Material.BRICK);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Default-GameMode.Items.Creative.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Change-Default-GameMode.Items.Creative.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建冒险模式的物品
    private ItemStack createAdventureItem() {
        ItemStack itemStack = new ItemStack(Material.LEATHER_BOOTS);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Default-GameMode.Items.Adventure.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Change-Default-GameMode.Items.Adventure.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建旁观模式的物品
    private ItemStack createSpectatorItem() {
        ItemStack itemStack = new ItemStack(Material.BARRIER);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Default-GameMode.Items.Spectator.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Change-Default-GameMode.Items.Spectator.Lore")) {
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
        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Default-GameMode.Title").replace("&", "§"))) {
            if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta() || !event.getCurrentItem().getItemMeta().hasDisplayName())
                return;
            event.setCancelled(true);
            if (plugin.getMainMenuGUI().getWorldSettingsData().containsKey(player.getName())) {
                String itemName = event.getCurrentItem().getItemMeta().getDisplayName();
                String playerName = plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName());
                if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Default-GameMode.Items.Survival.Displayname").replace("&", "§"))) {
                    worldManager.setWorldDefaultGameMode(playerName, "Survival");
                    player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Default-GameMode.Survival").replace("&", "§"));
                } else if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Default-GameMode.Items.Creative.Displayname").replace("&", "§"))) {
                    worldManager.setWorldDefaultGameMode(playerName, "Creative");
                    player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Default-GameMode.Creative").replace("&", "§"));
                }else if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Default-GameMode.Items.Adventure.Displayname").replace("&", "§"))) {
                    worldManager.setWorldDefaultGameMode(playerName, "Adventure");
                    player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Default-GameMode.Adventure").replace("&", "§"));
                }else if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Default-GameMode.Items.Spectator.Displayname").replace("&", "§"))) {
                    worldManager.setWorldDefaultGameMode(playerName, "Spectator");
                    player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Default-GameMode.Spectator").replace("&", "§"));
                }
            }
            player.closeInventory();
            player.updateInventory();
            plugin.getMainMenuGUI().getWorldSettingsData().remove(player.getName());
        }
    }
}