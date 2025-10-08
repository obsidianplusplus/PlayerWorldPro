package cn.panda.playerworldpro.gui;

import cn.panda.playerworldpro.PlayerWorldsPro;
import cn.panda.playerworldpro.data.ConfigManager;
import cn.panda.playerworldpro.data.WorldManager;
import cn.panda.playerworldpro.data.ConfigManager.ConfigType;
import cn.panda.playerworldpro.data.MaterialUtil;
import cn.panda.playerworldpro.data.MaterialUtil.MaterialType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;


public class WorldCreateGUI implements Listener {

    private final PlayerWorldsPro plugin;
    private final ConfigManager configManager;
    private final WorldManager worldManager;
    private final MaterialUtil materialUtil;


    public WorldCreateGUI(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.worldManager = plugin.getWorldManager();
        this.materialUtil = new MaterialUtil();
    }

    public void openWorldCreateGUI(Player player) {
        if (worldManager.hasPlayerWorld(player.getName())) {
            player.closeInventory();
            player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Already-Have").replace("&", "§"));

            return;
        }
        if (plugin.getConfig().getBoolean("Permissions.Create-World") && !player.hasPermission("PlayerWorldsPro.createWorld")) {
            player.closeInventory();
            player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Insufficient-Permission-Create-World").replace("&", "§"));
            return;
        }

        Inventory inventory = Bukkit.createInventory(null, 27, configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Create-World.Title").replace("&", "§"));
        player.openInventory(inventory);
        inventory.setItem(10, createNormalWorldItem(player));
        inventory.setItem(11, createFlatWorldItem(player));
        inventory.setItem(12, createEmptyWorldItem(player));
        inventory.setItem(15, createPreBuiltMapItem(player));
        inventory.setItem(16, createCustomGeneratorItem(player));
    }

    // 创建普通世界类型的物品
    private ItemStack createNormalWorldItem(Player player) {
        if(plugin.getConfig().getBoolean("Permissions.Create-World-Type.Normal") && !player.hasPermission("PlayerWorldsPro.createWorld.normal") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")){
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(materialUtil.getMaterial(MaterialType.OAK_SAPLING));
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Create-World.Items.Normal.Displayname").replace("&", "§"));

        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Create-World.Items.Normal.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);

        return itemStack;
    }
    // 创建平坦世界类型的物品
    private ItemStack createFlatWorldItem(Player player) {
        if (plugin.getConfig().getBoolean("Permissions.Create-World-Type.Flat") && !player.hasPermission("PlayerWorldsPro.createWorld.flat") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")) {
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(Material.GRASS);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Create-World.Items.Flat.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Create-World.Items.Flat.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);

        return itemStack;
    }
    // 创建虚空世界类型的物品
    private ItemStack createEmptyWorldItem(Player player) {
        if (plugin.getConfig().getBoolean("Permissions.Create-World-Type.Empty") && !player.hasPermission("PlayerWorldsPro.createWorld.empty") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")) {
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(Material.BARRIER);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Create-World.Items.Empty.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Create-World.Items.Empty.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建预设地图类型的物品
    private ItemStack createPreBuiltMapItem(Player player) {
        if(plugin.getConfig().getBoolean("Permissions.Create-World-Type.Pre-built-Maps") && !player.hasPermission("PlayerWorldsPro.createWorld.preBuiltMaps") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")){
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(Material.BRICK);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Create-World.Items.Pre-built-Maps.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Create-World.Items.Pre-built-Maps.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建自定义生成器类型的物品
    private ItemStack createCustomGeneratorItem(Player player) {
        if(plugin.getConfig().getBoolean("Permissions.Create-World-Type.Custom-Generators") && !player.hasPermission("PlayerWorldsPro.createWorld.customGenerators") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")){
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(materialUtil.getMaterial(MaterialType.COMMAND_BLOCK));
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Create-World.Items.Custom-Generators.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Create-World.Items.Custom-Generators.Lore")) {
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

        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Create-World.Title").replace("&", "§"))) {
            if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta() || !event.getCurrentItem().getItemMeta().hasDisplayName())
                return;
            event.setCancelled(true);

            if (event.getCurrentItem().getType() == materialUtil.getMaterial(MaterialType.OAK_SAPLING)) {
                if (plugin.getConfig().getBoolean("Permissions.Create-World-Type.Normal") && !player.hasPermission("PlayerWorldsPro.createWorld.normal")) {
                    player.closeInventory();
                    player.updateInventory();
                    player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Insufficient-Permission-Create-World.Type").replace("&", "§"));
                    return;
                }
                if(worldManager.isExpirationEnabled()){
                    if (plugin.getConfig().getBoolean("Claim.Enabled") && !plugin.getConfigManager().getPlayerConfig().contains("Claim." + player.getName())) {
                        player.closeInventory();
                        player.updateInventory();
                        worldManager.createPlayerWorld(player, WorldManager.WorldType.NORMAL, null, null, plugin.getConfig().getInt("Claim.Length"), null, true);
                    } else {
                        openWorldBuyGUI(player,WorldManager.WorldType.NORMAL,null,null);
                    }
                }else{
                    player.closeInventory();
                    player.updateInventory();
                    worldManager.createPlayerWorld(player, WorldManager.WorldType.NORMAL, null, null, null, null, false);
                }

            } else if (event.getCurrentItem().getType() == Material.GRASS) {
                if(plugin.getConfig().getBoolean("Permissions.Create-World-Type.Flat") && !player.hasPermission("PlayerWorldsPro.createWorld.flat")){
                    player.closeInventory();
                    player.updateInventory();
                    player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Insufficient-Permission-Create-World.Type").replace("&", "§"));

                    return;
                }
                if(worldManager.isExpirationEnabled()){
                    if(plugin.getConfig().getBoolean("Claim.Enabled") && !plugin.getConfigManager().getPlayerConfig().contains("Claim." + player.getName())) {
                        player.closeInventory();
                        player.updateInventory();
                        worldManager.createPlayerWorld(player, WorldManager.WorldType.FLAT, null, null, plugin.getConfig().getInt("Claim.Length"), null, true);
                    } else {
                        openWorldBuyGUI(player,WorldManager.WorldType.FLAT,null,null);
                    }
                }else{
                    player.closeInventory();
                    player.updateInventory();
                    worldManager.createPlayerWorld(player, WorldManager.WorldType.FLAT, null, null, null, null, false);
                }
            } else if (event.getCurrentItem().getType() == Material.BARRIER) {
                if(plugin.getConfig().getBoolean("Permissions.Create-World-Type.Empty") && !player.hasPermission("PlayerWorldsPro.createWorld.empty")){
                    player.closeInventory();
                    player.updateInventory();
                    player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Insufficient-Permission-Create-World.Type").replace("&", "§"));
                    return;
                }
                if(worldManager.isExpirationEnabled()){
                    if(plugin.getConfig().getBoolean("Claim.Enabled") && !plugin.getConfigManager().getPlayerConfig().contains("Claim." + player.getName())) {
                        player.closeInventory();
                        player.updateInventory();
                        worldManager.createPlayerWorld(player, WorldManager.WorldType.EMPTY, null, null, plugin.getConfig().getInt("Claim.Length"), null, true);
                    } else {
                        openWorldBuyGUI(player,WorldManager.WorldType.EMPTY,null,null);
                    }
                }else{
                    player.closeInventory();
                    player.updateInventory();
                    worldManager.createPlayerWorld(player, WorldManager.WorldType.EMPTY, null, null, null, null, false);
                }
            } else if (event.getCurrentItem().getType() == Material.BRICK) {
                if(plugin.getConfig().getBoolean("Permissions.Create-World-Type.Pre-built-Maps") && !player.hasPermission("PlayerWorldsPro.createWorld.preBuiltMaps")){
                    player.closeInventory();
                    player.updateInventory();
                    player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Insufficient-Permission-Create-World.Type").replace("&", "§"));
                    return;
                }
                plugin.getPreBuiltMapGUI().openPreBuiltMapGUI(player);
            }else if(event.getCurrentItem().getType() == materialUtil.getMaterial(MaterialType.COMMAND_BLOCK)){
                if (plugin.getConfig().getBoolean("Permissions.Create-World-Type.Custom-Generators") && !player.hasPermission("PlayerWorldsPro.createWorld.customGenerators")) {
                    player.closeInventory();
                    player.updateInventory();
                    player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Insufficient-Permission-Create-World.Type").replace("&", "§"));
                    return;
                }
                plugin.getCustomGeneratorGUI().openCustomGeneratorGUI(player);
            }

        }
    }

    public void openWorldBuyGUI(Player player, WorldManager.WorldType type,String mapName,String generatorName){
        plugin.getWorldBuyGUI().openWorldBuyGUI(player,type,mapName,generatorName);
    }
}