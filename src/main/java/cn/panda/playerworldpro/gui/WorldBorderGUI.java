package cn.panda.playerworldpro.gui;

import cn.panda.playerworldpro.PlayerWorldsPro;
import cn.panda.playerworldpro.data.ConfigManager;
import cn.panda.playerworldpro.data.WorldManager;
import cn.panda.playerworldpro.data.ConfigManager.ConfigType;
import java.util.ArrayList;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class WorldBorderGUI implements Listener {

    private final PlayerWorldsPro plugin;
    private final ConfigManager configManager;
    private final WorldManager worldManager;
    public WorldBorderGUI(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.worldManager = plugin.getWorldManager();
    }

    public void openWorldBorderGUI(Player player,String playerName) {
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
        if (plugin.getConfig().getBoolean("Permissions.World-Border") && !player.hasPermission("PlayerWorldsPro.worldBorder")) {
            player.closeInventory();
            player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Insufficient-Permission").replace("&", "§"));
            return;
        }
        Inventory inventory = Bukkit.createInventory(null, 27, configManager.getMessage(ConfigType.MESSAGES).getString("GUI.World-Border.Title").replace("&", "§"));
        World world = Bukkit.getWorld(baseWorldName);
        double size = world.getWorldBorder().getSize();

        player.openInventory(inventory);
        inventory.setItem(10, createChangeSizeItem(size));
        inventory.setItem(12, createCenterItem());
        inventory.setItem(14, createSetItem());
        inventory.setItem(16, createResetItem());

    }

    // 创建修改世界边界大小的物品
    private ItemStack createChangeSizeItem(double size) {
        ItemStack itemStack = new ItemStack(Material.ARROW);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.World-Border.Items.Change.Displayname").replace("&", "§").replace("%size%", String.valueOf(size)));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.World-Border.Items.Change.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建设置中心点的物品
    private ItemStack createCenterItem() {
        ItemStack itemStack = new ItemStack(Material.COMPASS);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.World-Border.Items.Center.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.World-Border.Items.Center.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建设置世界边界的物品
    private ItemStack createSetItem() {
        ItemStack itemStack = new ItemStack(Material.PAPER);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.World-Border.Items.Set.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.World-Border.Items.Set.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建重置世界边界的物品
    private ItemStack createResetItem() {
        ItemStack itemStack = new ItemStack(Material.BARRIER);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.World-Border.Items.Reset.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.World-Border.Items.Reset.Lore")) {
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
        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.World-Border.Title").replace("&", "§"))) {
            if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta() || !event.getCurrentItem().getItemMeta().hasDisplayName())
                return;
            event.setCancelled(true);
            String itemName = event.getCurrentItem().getItemMeta().getDisplayName();
            String playerName = plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName());
            World world = Bukkit.getWorld(plugin.getWorldManager().getBaseWorldName(playerName));
            if (world != null) {
                WorldBorder worldBorder = world.getWorldBorder();
                double size = worldBorder.getSize();
                if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.World-Border.Items.Change.Displayname").replace("&", "§").replace("%size%", String.valueOf(size)))) {
                    if(event.isLeftClick()){
                        if(size > 100)
                            worldBorder.setSize(size-100);
                        else {
                            worldBorder.setSize(1);
                        }
                    } else if (event.isRightClick()) {
                        worldBorder.setSize(size + 100);
                    }
                    event.getView().getTopInventory().setItem(event.getSlot(), createChangeSizeItem(worldBorder.getSize()));
                }else if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.World-Border.Items.Center.Displayname").replace("&", "§"))) {
                    if (world.getName().equals(player.getWorld().getName())) {
                        worldBorder.setCenter(player.getLocation());
                        player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.World-Border.Center").replace("&", "§"));
                        player.closeInventory();
                        player.updateInventory();
                    }else{
                        player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Same-World").replace("&", "§"));
                        player.closeInventory();
                        player.updateInventory();
                    }
                }else if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.World-Border.Items.Set.Displayname").replace("&", "§"))) {
                    worldBorder.setSize(100);
                    player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.World-Border.Set").replace("&", "§").replace("%size%", "100"));
                } else if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.World-Border.Items.Reset.Displayname").replace("&", "§"))) {
                    worldBorder.setSize(29999984.0D);
                    player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.World-Border.Reset").replace("&", "§"));
                }
            }
            plugin.getMainMenuGUI().getWorldSettingsData().remove(player.getName());
        }
    }
}