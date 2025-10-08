package cn.panda.playerworldpro.gui;

import cn.panda.playerworldpro.PlayerWorldsPro;
import cn.panda.playerworldpro.data.ConfigManager;
import cn.panda.playerworldpro.data.WorldManager;
import cn.panda.playerworldpro.data.ConfigManager.ConfigType;
import java.util.ArrayList;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;


public class GameModeChangeGUI implements Listener {

    private final PlayerWorldsPro plugin;
    private final ConfigManager configManager;
    private final WorldManager worldManager;

    public GameModeChangeGUI(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.worldManager = plugin.getWorldManager();
    }

    public void openGameModeChangeGUI(Player player,String playerName) {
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
        if(plugin.getConfig().getBoolean("Permissions.Change-GameMode") && !player.hasPermission("PlayerWorldsPro.changeGameMode")){
            player.closeInventory();
            player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-GameMode.Insufficient-Permission").replace("&", "§"));
            return;
        }
        Inventory inventory = Bukkit.createInventory(null, 27, configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-GameMode.Title").replace("&", "§"));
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
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-GameMode.Items.Survival.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Change-GameMode.Items.Survival.Lore")) {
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
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-GameMode.Items.Creative.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Change-GameMode.Items.Creative.Lore")) {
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
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-GameMode.Items.Adventure.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Change-GameMode.Items.Adventure.Lore")) {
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
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-GameMode.Items.Spectator.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Change-GameMode.Items.Spectator.Lore")) {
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
        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-GameMode.Title").replace("&", "§"))) {
            if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta() || !event.getCurrentItem().getItemMeta().hasDisplayName())
                return;
            event.setCancelled(true);
            if(plugin.getMainMenuGUI().getWorldSettingsData().containsKey(player.getName())){
                String itemName = event.getCurrentItem().getItemMeta().getDisplayName();
                String playerName =  plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName());
                if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-GameMode.Items.Survival.Displayname").replace("&", "§"))) {
                    worldManager.setPlayerGameMode(player, playerName, GameMode.SURVIVAL);
                    player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-GameMode.Survival").replace("&", "§"));
                } else if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-GameMode.Items.Creative.Displayname").replace("&", "§"))) {
                    worldManager.setPlayerGameMode(player, playerName, GameMode.CREATIVE);
                    player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-GameMode.Creative").replace("&", "§"));
                } else if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-GameMode.Items.Adventure.Displayname").replace("&", "§"))) {
                    worldManager.setPlayerGameMode(player, playerName, GameMode.ADVENTURE);
                    player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-GameMode.Adventure").replace("&", "§"));
                } else if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-GameMode.Items.Spectator.Displayname").replace("&", "§"))) {
                    worldManager.setPlayerGameMode(player, playerName, GameMode.SPECTATOR);
                    player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-GameMode.Spectator").replace("&", "§"));
                }
            }
            player.closeInventory();
            player.updateInventory();
            plugin.getMainMenuGUI().getWorldSettingsData().remove(player.getName());
        }
    }
}