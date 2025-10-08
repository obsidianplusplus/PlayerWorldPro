package cn.panda.playerworldpro.gui;

import cn.panda.playerworldpro.PlayerWorldsPro;
import cn.panda.playerworldpro.data.ConfigManager;
import cn.panda.playerworldpro.data.WorldManager;
import cn.panda.playerworldpro.data.ConfigManager.ConfigType;
import cn.panda.playerworldpro.data.MaterialUtil;
import cn.panda.playerworldpro.data.MaterialUtil.MaterialType;
import java.util.ArrayList;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class WeatherChangeGUI implements Listener {

    private final PlayerWorldsPro plugin;
    private final ConfigManager configManager;
    private final WorldManager worldManager;
    /** 修复：该类使用了 materialUtil，但未定义导致编译错误 */
    private final MaterialUtil materialUtil;

    public WeatherChangeGUI(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.worldManager = plugin.getWorldManager();
        /** 初始化 MaterialUtil，与其它 GUI 一致 */
        this.materialUtil = new MaterialUtil();
    }

    public void openWeatherChangeGUI(Player player, String playerName) {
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
        if (plugin.getConfig().getBoolean("Permissions.Change-Weather") && !player.hasPermission("PlayerWorldsPro.changeWeather")) {
            player.closeInventory();
            player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Weather.Insufficient-Permission").replace("&", "§"));
            return;
        }
        Inventory inventory = Bukkit.createInventory(null, 27, configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Weather.Title").replace("&", "§"));
        player.openInventory(inventory);
        inventory.setItem(10, createClearItem());
        inventory.setItem(11, createRainItem());
        inventory.setItem(12, createThunderItem());
        inventory.setItem(16, createWeatherCycleItem(playerName));
    }
    // 创建晴天物品
    private ItemStack createClearItem() {
        ItemStack itemStack = new ItemStack(Material.DEAD_BUSH);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Weather.Items.Clear.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Change-Weather.Items.Clear.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建下雨物品
    private ItemStack createRainItem() {
        ItemStack itemStack = new ItemStack(Material.WATER_BUCKET);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Weather.Items.Rain.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Change-Weather.Items.Rain.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建雷暴雨物品
    private ItemStack createThunderItem() {
        ItemStack itemStack = new ItemStack(Material.WATER_BUCKET);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Weather.Items.Thunder.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Change-Weather.Items.Thunder.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    /**
     * 天气循环开关显示物品：与监听器 onWeatherChange 使用的 isWeatherCycle(...) 语义一致
     */
    private ItemStack createWeatherCycleItem(String playerName) {
        String cycleText = worldManager.isWeatherCycleEnabled(playerName) ? "Lock" : "Unlock";

        ItemStack itemStack = new ItemStack(materialUtil.getMaterial(MaterialType.DEAD_BUSH));
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES)
                .getString("GUI.Change-Weather.Items.Weather-Cycle-" + cycleText + ".Displayname")
                .replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES)
                .getStringList("GUI.Change-Weather.Items.Weather-Cycle-" + cycleText + ".Lore")) {
            lore.add(loreLine.replace("&", "§"));
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    private void withWeatherChanging(String owner, Runnable action) {
        worldManager.markWeatherChanging(owner);
        try {
            action.run();
        } finally {
            Bukkit.getScheduler().runTask(plugin, () -> worldManager.unmarkWeatherChanging(owner));
        }
    }
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Weather.Title").replace("&", "§"))) {
            if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta() || !event.getCurrentItem().getItemMeta().hasDisplayName())
                return;
            event.setCancelled(true);
            String itemName = event.getCurrentItem().getItemMeta().getDisplayName();
            String playerName = plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName());

            if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Weather.Items.Clear.Displayname").replace("&", "§"))) {
                withWeatherChanging(playerName, () -> worldManager.setWorldWeather(player, playerName, false, false));
                player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Weather.Clear").replace("&", "§"));
            } else if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Weather.Items.Rain.Displayname").replace("&", "§"))) {
                withWeatherChanging(playerName, () -> worldManager.setWorldWeather(player, playerName, false, true));
                player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Weather.Rain").replace("&", "§"));
            } else if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Weather.Items.Thunder.Displayname").replace("&", "§"))) {
                withWeatherChanging(playerName, () -> worldManager.setWorldWeather(player, playerName, true, true));
                player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Weather.Thunder").replace("&", "§"));
            }else if(itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Weather.Items.Weather-Cycle-Lock.Displayname").replace("&", "§")) && worldManager.isWeatherCycleEnabled(playerName)){
                worldManager.setWeatherCycle(playerName, false);
                player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Weather.Weather-Cycle.Lock").replace("&", "§"));
            } else if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Weather.Items.Weather-Cycle-Unlock.Displayname").replace("&", "§")) && !worldManager.isWeatherCycleEnabled(playerName)) {
                worldManager.setWeatherCycle(playerName, true);
                player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Weather.Weather-Cycle.Unlock").replace("&", "§"));
            }
        }
        player.closeInventory();
        player.updateInventory();
        plugin.getMainMenuGUI().getWorldSettingsData().remove(player.getName());
    }
}