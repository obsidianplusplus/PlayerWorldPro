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

public class TimeChangeGUI implements Listener {

    private final PlayerWorldsPro plugin;
    private final ConfigManager configManager;
    private final WorldManager worldManager;
    private final MaterialUtil materialUtil;


    public TimeChangeGUI(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.worldManager = plugin.getWorldManager();
        this.materialUtil = new MaterialUtil();
    }

    public void openTimeChangeGUI(Player player, String playerName) {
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
        if (plugin.getConfig().getBoolean("Permissions.Change-Time") && !player.hasPermission("PlayerWorldsPro.changeTime")) {
            player.closeInventory();
            player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Insufficient-Permission").replace("&", "§"));
            return;
        }

        Inventory inventory = Bukkit.createInventory(null, 27, configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Time.Title").replace("&", "§"));
        player.openInventory(inventory);
        inventory.setItem(10, createDayItem());
        inventory.setItem(11, createSunsetItem());
        inventory.setItem(12, createNightItem());
        inventory.setItem(13, createSunriseItem());
        inventory.setItem(16, createDayCycleItem(worldOwner)); // 修复：传入 worldOwner 以正确获取状态

    }

    // 创建白天物品
    private ItemStack createDayItem() {
        ItemStack itemStack = new ItemStack(materialUtil.getMaterial(MaterialType.CLOCK));
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Time.Items.Day.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Change-Time.Items.Day.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建黄昏物品
    private ItemStack createSunsetItem() {
        ItemStack itemStack = new ItemStack(materialUtil.getMaterial(MaterialType.CLOCK));
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Time.Items.Sunset.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Change-Time.Items.Sunset.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建夜晚物品
    private ItemStack createNightItem() {
        ItemStack itemStack = new ItemStack(materialUtil.getMaterial(MaterialType.CLOCK));
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Time.Items.Night.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Change-Time.Items.Night.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建日出物品
    private ItemStack createSunriseItem() {
        ItemStack itemStack = new ItemStack(materialUtil.getMaterial(MaterialType.CLOCK));
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Time.Items.Sunrise.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Change-Time.Items.Sunrise.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    /**
     * 创建“日夜更替”开关物品
     * 逻辑修复：现在该物品的状态显示将严格依据配置文件中的持久化设置，确保了显示与功能的一致性。
     * @param worldOwner 世界所有者名称
     * @return 用于切换日夜更替状态的 ItemStack
     */
    private ItemStack createDayCycleItem(String worldOwner) {
        // 根据持久化配置判断当前状态是锁定还是解锁
        String cycleText = worldManager.isDaylightCycleEnabled(worldOwner) ? "Lock" : "Unlock";

        ItemStack itemStack = new ItemStack(materialUtil.getMaterial(MaterialType.DEAD_BUSH));
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES)
                .getString("GUI.Change-Time.Items.Daylight-Cycle-" + cycleText + ".Displayname")
                .replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES)
                .getStringList("GUI.Change-Time.Items.Daylight-Cycle-" + cycleText + ".Lore")) {
            lore.add(loreLine.replace("&", "§"));
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Time.Title").replace("&", "§"))) {
            if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta() || !event.getCurrentItem().getItemMeta().hasDisplayName())
                return;
            event.setCancelled(true);
            String playerName = plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName());
            String baseWorldName = plugin.getWorldManager().getBaseWorldName(playerName);
            String itemName = event.getCurrentItem().getItemMeta().getDisplayName();
            if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Time.Items.Day.Displayname").replace("&", "§"))) {
                worldManager.setWorldTime(baseWorldName, 1000);
                player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Time.Day").replace("&", "§"));
            } else if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Time.Items.Sunset.Displayname").replace("&", "§"))) {
                worldManager.setWorldTime(baseWorldName, 12000);
                player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Time.Sunset").replace("&", "§"));
            }else if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Time.Items.Night.Displayname").replace("&", "§"))) {
                worldManager.setWorldTime(baseWorldName, 13000);
                player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Time.Night").replace("&", "§"));
            } else if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Time.Items.Sunrise.Displayname").replace("&", "§"))) {
                worldManager.setWorldTime(baseWorldName, 23000);
                player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Time.Sunrise").replace("&", "§"));
            }
            /**
             * 逻辑修复：
             * 点击日夜更替开关时，调用 WorldManager 中已修复的 setDaylightCycle 方法。
             * 该方法会同步更新游戏规则（Gamerule）和配置文件，确保设置能够持久化。
             */
            else if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Time.Items.Daylight-Cycle-Lock.Displayname").replace("&", "§"))) {
                worldManager.setDaylightCycle(playerName, false);
                player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Time.Daylight-Cycle.Lock").replace("&", "§"));
            } else if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-Time.Items.Daylight-Cycle-Unlock.Displayname").replace("&", "§"))) {
                worldManager.setDaylightCycle(playerName, true);
                player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Change-Time.Daylight-Cycle.Unlock").replace("&", "§"));
            }
            player.closeInventory();
            player.updateInventory();
            plugin.getMainMenuGUI().getWorldSettingsData().remove(player.getName());
        }
    }
}