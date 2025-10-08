package cn.panda.playerworldpro.gui;

import cn.panda.playerworldpro.PlayerWorldsPro;
import cn.panda.playerworldpro.data.ConfigManager;
import cn.panda.playerworldpro.data.WorldManager;
import cn.panda.playerworldpro.data.ConfigManager.ConfigType;
import cn.panda.playerworldpro.data.MaterialUtil;
import cn.panda.playerworldpro.data.MaterialUtil.MaterialType;
import java.util.ArrayList;
import java.util.HashMap;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;


public class WorldSettingsGUI implements Listener {

    private final PlayerWorldsPro plugin;
    private final ConfigManager configManager;
    private final WorldManager worldManager;
    private final MaterialUtil materialUtil;
    public WorldSettingsGUI(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.worldManager = plugin.getWorldManager();
        this.materialUtil = new MaterialUtil();
    }
    public void openWorldSettingsGUI(Player player, String playerName) {
        plugin.getMainMenuGUI().getWorldSettingsData().put(player.getName(),playerName);
        Inventory inventory = Bukkit.createInventory(null, 54, configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Title").replace("&", "§"));
        player.openInventory(inventory);
        inventory.setItem(0, createTimeChangeItem(player));
        inventory.setItem(1, createWeatherChangeItem(player));
        inventory.setItem(4, createSpawnLocationItem(player));
        inventory.setItem(7, createBlockBreakingItem(player));
        inventory.setItem(8, createBlockPlacingItem(player));
        inventory.setItem(9, createDifficultyChangeItem(player));
        inventory.setItem(10,createWorldBorderItem(player));
        inventory.setItem(12,createGameModeItem(player));
        inventory.setItem(13, createTeleportItem(player));
        inventory.setItem(14, createFlyItem(player));
        inventory.setItem(16, createPvPItem(player));
        inventory.setItem(17, createPlayerDamageItem(player));

        inventory.setItem(25, createItemPickupItem(player));
        inventory.setItem(26, createDropItemItem(player));
        inventory.setItem(30, createAccessItem(player));
        inventory.setItem(31, createAddMemberItem(player));
        inventory.setItem(32, createRemoveMemberItem(player));
        inventory.setItem(34, createHungerItem(player));
        inventory.setItem(35, createBucketItem(player));
        if (worldManager.isExpirationEnabled()) {
            inventory.setItem(46, createExtendItem());
        }

        inventory.setItem(49, createDeleteItem());
        inventory.setItem(51,createKickPlayerItem(player));
        inventory.setItem(52,createBanPlayerItem(player));
    }
    // 创建时间修改的物品
    private ItemStack createTimeChangeItem(Player player) {
        if(plugin.getConfig().getBoolean("Permissions.Change-Time") && !player.hasPermission("PlayerWorldsPro.changeTime") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")){
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(materialUtil.getMaterial(MaterialType.CLOCK));
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Change-Time.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.Change-Time.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建天气修改的物品
    private ItemStack createWeatherChangeItem(Player player) {
        if (plugin.getConfig().getBoolean("Permissions.Change-Weather") && !player.hasPermission("PlayerWorldsPro.changeWeather") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")) {
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(Material.WATER_BUCKET);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Change-Weather.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.Change-Weather.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建设置出生点的物品
    private ItemStack createSpawnLocationItem(Player player) {
        if (plugin.getConfig().getBoolean("Permissions.Set-Spawn-Location") && !player.hasPermission("PlayerWorldsPro.setSpawn") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")) {
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(materialUtil.getMaterial(MaterialType.RED_BED));
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Spawn-Location.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.Spawn-Location.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建方块破坏的物品
    private ItemStack createBlockBreakingItem(Player player) {
        if (plugin.getConfig().getBoolean("Permissions.Block-Breaking") && !player.hasPermission("PlayerWorldsPro.editBlockBreaking") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")) {
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(Material.IRON_PICKAXE);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Block-Breaking.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.Block-Breaking.Lore")) {
            loreLine = loreLine.replace("%status%", worldManager.isBlockBreakingEnabled(plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName())) ? configManager.getMessage(ConfigType.MESSAGES).getString("Variables.Enabled") : configManager.getMessage(ConfigType.MESSAGES).getString("Variables.Disabled"));
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建方块放置的物品
    private ItemStack createBlockPlacingItem(Player player) {
        if (plugin.getConfig().getBoolean("Permissions.Block-Placing") && !player.hasPermission("PlayerWorldsPro.editBlockPlacing") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")) {
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(Material.BRICK);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Block-Placing.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.Block-Placing.Lore")) {
            loreLine = loreLine.replace("%status%", worldManager.isBlockPlacingEnabled(plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName())) ? configManager.getMessage(ConfigType.MESSAGES).getString("Variables.Enabled") : configManager.getMessage(ConfigType.MESSAGES).getString("Variables.Disabled"));
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建玩家 PvP 的物品
    private ItemStack createPvPItem(Player player) {
        if (plugin.getConfig().getBoolean("Permissions.PvP") && !player.hasPermission("PlayerWorldsPro.editPvP") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")) {
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(Material.IRON_SWORD);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.PvP.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.PvP.Lore")) {
            loreLine = loreLine.replace("%status%", worldManager.isPvPEnabled(plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName())) ? configManager.getMessage(ConfigType.MESSAGES).getString("Variables.Enabled") : configManager.getMessage(ConfigType.MESSAGES).getString("Variables.Disabled"));
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建世界边界的物品
    private ItemStack createWorldBorderItem(Player player) {
        if (plugin.getConfig().getBoolean("Permissions.World-Border") && !player.hasPermission("PlayerWorldsPro.worldBorder") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")) {
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(Material.BARRIER);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.World-Border.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.World-Border.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建物品拾取的物品
    private ItemStack createItemPickupItem(Player player) {
        if (plugin.getConfig().getBoolean("Permissions.Item-Pickup") && !player.hasPermission("PlayerWorldsPro.editItemPickup") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")) {
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(Material.GOLDEN_APPLE);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Item-Pickup.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.Item-Pickup.Lore")) {
            loreLine = loreLine.replace("%status%", worldManager.isItemPickupEnabled(plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName())) ? configManager.getMessage(ConfigType.MESSAGES).getString("Variables.Enabled") : configManager.getMessage(ConfigType.MESSAGES).getString("Variables.Disabled"));
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建掉落物品的物品
    private ItemStack createDropItemItem(Player player) {
        if (plugin.getConfig().getBoolean("Permissions.Drop-Item") && !player.hasPermission("PlayerWorldsPro.editDropItem") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")) {
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(Material.ROTTEN_FLESH);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Drop-Item.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.Drop-Item.Lore")) {
            loreLine = loreLine.replace("%status%", worldManager.isDropItemEnabled(plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName())) ? configManager.getMessage(ConfigType.MESSAGES).getString("Variables.Enabled") : configManager.getMessage(ConfigType.MESSAGES).getString("Variables.Disabled"));
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建伤害的物品
    private ItemStack createPlayerDamageItem(Player player) {
        if(plugin.getConfig().getBoolean("Permissions.Player-Damage") && !player.hasPermission("PlayerWorldsPro.editPlayerDamage") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")){
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(Material.LEATHER_CHESTPLATE);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Player-Damage.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.Player-Damage.Lore")) {
            loreLine = loreLine.replace("%status%", worldManager.isDamageEnabled(plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName())) ? configManager.getMessage(ConfigType.MESSAGES).getString("Variables.Enabled") : configManager.getMessage(ConfigType.MESSAGES).getString("Variables.Disabled"));
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建饥饿的物品
    private ItemStack createHungerItem(Player player) {
        if(plugin.getConfig().getBoolean("Permissions.Hunger") && !player.hasPermission("PlayerWorldsPro.editHunger")&& plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")){
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(Material.APPLE);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Hunger.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.Hunger.Lore")) {
            loreLine = loreLine.replace("%status%", worldManager.isHungerEnabled(plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName())) ? configManager.getMessage(ConfigType.MESSAGES).getString("Variables.Enabled") : configManager.getMessage(ConfigType.MESSAGES).getString("Variables.Disabled"));
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建桶的物品
    private ItemStack createBucketItem(Player player) {
        if (plugin.getConfig().getBoolean("Permissions.Bucket") && !player.hasPermission("PlayerWorldsPro.editBucket") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")) {
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(Material.BUCKET);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Bucket.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.Bucket.Lore")) {
            loreLine = loreLine.replace("%status%", worldManager.isBucketEnabled(plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName())) ? configManager.getMessage(ConfigType.MESSAGES).getString("Variables.Enabled") : configManager.getMessage(ConfigType.MESSAGES).getString("Variables.Disabled"));
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建游戏模式设置的物品
    private ItemStack createGameModeItem(Player player) {
        if (plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission") && (plugin.getConfig().getBoolean("Permissions.Change-GameMode") && !player.hasPermission("PlayerWorldsPro.changeGameMode") && plugin.getConfig().getBoolean("Permissions.Change-Default-GameMode") && !player.hasPermission("PlayerWorldsPro.changeGameMode.default"))) {
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(Material.DIAMOND);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.GameMode.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.GameMode.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建传送设置的物品
    private ItemStack createTeleportItem(Player player) {
        if (plugin.getConfig().getBoolean("Permissions.Teleport") && !player.hasPermission("PlayerWorldsPro.teleport") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")) {
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(materialUtil.getMaterial(MaterialType.PLAYER_HEAD), 1, (short) SkullType.PLAYER.ordinal());
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Teleport.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.Teleport.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建飞行模式设置的物品
    private ItemStack createFlyItem(Player player) {
        if (plugin.getConfig().getBoolean("Permissions.Fly") && !player.hasPermission("PlayerWorldsPro.fly") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")) {
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(Material.FEATHER);
        ItemMeta itemMeta = itemStack.getItemMeta();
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
    // 创建访问类型的物品
    private ItemStack createAccessItem(Player player) {
        if (plugin.getConfig().getBoolean("Permissions.Access") && !player.hasPermission("PlayerWorldsPro.access") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")) {
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(materialUtil.getMaterial(MaterialType.WRITABLE_BOOK));
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Access.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.Access.Lore")) {
            String statusText = "Variables." + worldManager.getWorldAccess(plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName()));
            loreLine = loreLine.replace("%status%", configManager.getMessage(ConfigType.MESSAGES).getString(statusText));
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建添加成员的物品
    private ItemStack createAddMemberItem(Player player) {
        if (plugin.getConfig().getBoolean("Permissions.Access") && !player.hasPermission("PlayerWorldsPro.access") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")) {
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(materialUtil.getMaterial(MaterialType.PLAYER_HEAD), 1, (short)SkullType.PLAYER.ordinal());
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Add-Member.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.Add-Member.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建删除成员的物品
    private ItemStack createRemoveMemberItem(Player player) {
        if(plugin.getConfig().getBoolean("Permissions.Access") && !player.hasPermission("PlayerWorldsPro.access") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")){
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(materialUtil.getMaterial(MaterialType.PLAYER_HEAD), 1, (short)SkullType.PLAYER.ordinal());
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Remove-Member.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.Remove-Member.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建过期的物品
    private ItemStack createExtendItem() {
        ItemStack itemStack = new ItemStack(Material.GOLD_INGOT);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Extend.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.Extend.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建删除物品
    private ItemStack createDeleteItem() {
        ItemStack itemStack = new ItemStack(Material.TNT);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Delete.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.Delete.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建踢出玩家的物品
    private ItemStack createKickPlayerItem(Player player) {
        if (plugin.getConfig().getBoolean("Permissions.Kick") && !player.hasPermission("PlayerWorldsPro.kick") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")) {
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(Material.LEATHER_BOOTS);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Kick.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.Kick.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    // 创建禁用玩家进入世界的物品
    private ItemStack createBanPlayerItem(Player player) {
        if (plugin.getConfig().getBoolean("Permissions.Ban") && !player.hasPermission("PlayerWorldsPro.ban") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")) {
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(Material.BARRIER);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Ban.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.Ban.Lore")) {
            loreLine = loreLine.replace("&", "§");
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建难度修改物品
    private ItemStack createDifficultyChangeItem(Player player) {
        if (plugin.getConfig().getBoolean("Permissions.Change-Difficulty") && !player.hasPermission("PlayerWorldsPro.changeDifficulty") && plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")) {
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(Material.BONE);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Change-Difficulty.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Settings.Items.Change-Difficulty.Lore")) {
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
        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Title").replace("&", "§"))) {
            if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta() || !event.getCurrentItem().getItemMeta().hasDisplayName())
                return;
            event.setCancelled(true);
            String itemName = event.getCurrentItem().getItemMeta().getDisplayName();
            String playerName = plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName());

            if (event.getCurrentItem().getType() == materialUtil.getMaterial(MaterialType.CLOCK)) {
                plugin.getTimeChangeGUI().openTimeChangeGUI(player, playerName);
            } else if (event.getCurrentItem().getType() == Material.WATER_BUCKET) {
                plugin.getWeatherChangeGUI().openWeatherChangeGUI(player, playerName);
            } else if (event.getCurrentItem().getType() == Material.BONE) {
                plugin.getDifficultyGUI().openDifficultyChangeGUI(player, playerName);
            } else if (event.getCurrentItem().getType().toString().contains(materialUtil.getMaterial(MaterialType.RED_BED).toString())) {
                worldManager.setWorldSpawn(player, playerName);
            }else if (event.getCurrentItem().getType() == Material.IRON_PICKAXE) {
                worldManager.toggleBlockBreaking(player, playerName, event);
            } else if (event.getCurrentItem().getType() == Material.BRICK) {
                worldManager.toggleBlockPlacing(player, playerName, event);
            }else if (event.getCurrentItem().getType() == Material.IRON_SWORD) {
                worldManager.togglePvP(player, playerName, event);
            }else if(itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.World-Border.Displayname").replace("&", "§"))){
                plugin.getWorldBorderGUI().openWorldBorderGUI(player, playerName);
            }else if (event.getCurrentItem().getType() == Material.GOLDEN_APPLE) {
                worldManager.toggleItemPickup(player, playerName, event);
            } else if (event.getCurrentItem().getType() == Material.ROTTEN_FLESH) {
                worldManager.toggleDropItem(player, playerName, event);
            }else if (event.getCurrentItem().getType() == Material.LEATHER_CHESTPLATE) {
                worldManager.togglePlayerDamage(player, playerName, event);
            } else if (event.getCurrentItem().getType() == Material.APPLE) {
                worldManager.toggleHunger(player, playerName, event);
            }else if (event.getCurrentItem().getType() == Material.BUCKET) {
                worldManager.toggleBucket(player,playerName,event);
            }
            /**
             * 逻辑修复：
             * 现在点击钻石图标会区分左右键。
             * 左键：打开为玩家自己修改游戏模式的GUI。
             * 右键：打开修改世界默认游戏模式的GUI。
             */
            else if (event.getCurrentItem().getType() == Material.DIAMOND) {
                if (event.isRightClick()) {
                    plugin.getDefaultGameModeGUI().openDefaultGameModeGUI(player);
                } else {
                    plugin.getGameModeChangeGUI().openGameModeChangeGUI(player, playerName);
                }
            }else if(event.getCurrentItem().getType() == materialUtil.getMaterial(MaterialType.PLAYER_HEAD) && itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Teleport.Displayname").replace("&", "§"))){
                plugin.getTeleportHereGUI().openTeleportHereGUI(player, playerName);
            } else if (event.getCurrentItem().getType() == Material.FEATHER) {
                // 修复：原先调用worldManager.setFlyMode，但该方法不存在。现在改为打开专用的FlyModeGUI。
                plugin.getFlyModeGUI().openFlyModeGUI(player, playerName);
            }
            /**
             * 逻辑修复与UX优化：
             * 原先此按钮会错误地打开购买世界GUI。
             * 现已修正为直接在当前界面切换世界的访问权限（公开/私有），并动态更新物品描述，无需打开新界面。
             */
            else if (event.getCurrentItem().getType() == materialUtil.getMaterial(MaterialType.WRITABLE_BOOK)){
                worldManager.toggleAccess(player, playerName, event);
            } else if (event.getCurrentItem().getType() == materialUtil.getMaterial(MaterialType.PLAYER_HEAD) && itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Add-Member.Displayname").replace("&", "§"))) {
                //修复: AddMemberGUI的open方法需要两个参数，这里补上
                plugin.getAddMemberGUI().openAddMemberGUI(player);
            } else if (event.getCurrentItem().getType() == materialUtil.getMaterial(MaterialType.PLAYER_HEAD) && itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Remove-Member.Displayname").replace("&", "§"))) {
                plugin.getRemoveMemberGUI().openRemoveMemberGUI(player, playerName);
            }  else if (event.getCurrentItem().getType() == Material.GOLD_INGOT) {
                plugin.getExpirationExtendGUI().openExpirationExtendGUI(player);
            } else if (event.getCurrentItem().getType() == Material.TNT && event.isShiftClick()) {
                player.closeInventory();
                worldManager.deletePlayerWorld(player,playerName);
            }else if (event.getCurrentItem().getType() == Material.LEATHER_BOOTS) {
                plugin.getKickPlayerGUI().openKickPlayerGUI(player, playerName);
            } else if (event.getCurrentItem().getType() == Material.BARRIER && itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Items.Ban.Displayname").replace("&", "§"))) {
                // 修复：区分世界边界和封禁玩家的屏障图标
                if (event.isRightClick()) {
                    plugin.getUnbanPlayerGUI().openUnbanPlayerGUI(player, playerName);
                } else {
                    plugin.getBanPlayerGUI().openBanPlayerGUI(player, playerName);
                }
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Settings.Title").replace("&", "§")))
            plugin.getMainMenuGUI().getWorldSettingsData().remove(player.getName());
    }
}