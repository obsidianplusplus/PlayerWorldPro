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
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class FlyModeGUI implements Listener {

    private final PlayerWorldsPro plugin;
    private final ConfigManager configManager;
    private final WorldManager worldManager;
    private final MaterialUtil materialUtil;

    public FlyModeGUI(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.worldManager = plugin.getWorldManager();
        this.materialUtil = new MaterialUtil();
    }

    public void openFlyModeGUI(Player player, String playerName) {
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
        if (plugin.getConfig().getBoolean("Permissions.Fly") && !player.hasPermission("PlayerWorldsPro.fly")) {
            player.closeInventory();
            player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Fly.Insufficient-Permission").replace("&", "§"));
            return;
        }
        Inventory inventory = Bukkit.createInventory(null, 27, configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Fly.Title").replace("&", "§"));
        player.openInventory(inventory);
        inventory.setItem(13, createFlyItem());

    }
    /**
     * 创建飞行模式切换物品
     * @return ItemStack 物品
     */
    private ItemStack createFlyItem() {
        ItemStack itemStack = new ItemStack(Material.FEATHER);
        ItemMeta itemMeta = itemStack.getItemMeta();
        // 注意：这里的 Displayname 和 Lore 路径与 WorldSettingsGUI 中的飞行物品一致
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Fly.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.Fly.Lore")) {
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
        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Fly.Title").replace("&", "§"))) {
            if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta() || !event.getCurrentItem().getItemMeta().hasDisplayName())
                return;
            event.setCancelled(true);
            if (event.getCurrentItem().getType() == Material.FEATHER) {
                // 调用在 WorldManager 中实现的方法
                worldManager.setFlyMode(player, plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName()), event);
            }
            player.closeInventory();
            player.updateInventory();
            plugin.getMainMenuGUI().getWorldSettingsData().remove(player.getName());
        }
    }
}