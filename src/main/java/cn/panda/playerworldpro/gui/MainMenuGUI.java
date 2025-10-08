package cn.panda.playerworldpro.gui;

import cn.panda.playerworldpro.PlayerWorldsPro;
import cn.panda.playerworldpro.data.ConfigManager;
import cn.panda.playerworldpro.data.WorldManager;
import cn.panda.playerworldpro.data.ConfigManager.ConfigType;
import cn.panda.playerworldpro.data.MaterialUtil;
import cn.panda.playerworldpro.data.MaterialUtil.MaterialType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.scheduler.BukkitTask;

public class MainMenuGUI implements Listener {

    private static final String PREVIOUS_PAGE_TOKEN = "§0<PWP:PREV>";
    private static final String NEXT_PAGE_TOKEN = "§0<PWP:NEXT>";

    private final PlayerWorldsPro plugin;
    private final ConfigManager configManager;
    private final WorldManager worldManager;
    private final MaterialUtil materialUtil;
    private final HashMap<String, BukkitTask> updateTasks = new HashMap<>();
    private final HashMap<String, Integer> pageMap = new HashMap<>();
    private final LinkedHashSet<String> viewingUsers = new LinkedHashSet<>();
    private final HashMap<String, String> worldSettingsData = new HashMap<>();

    public HashMap<String, String> getWorldSettingsData() {
        return worldSettingsData;
    }

    public MainMenuGUI(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.worldManager = plugin.getWorldManager();
        this.materialUtil = new MaterialUtil();
    }


    public int getPage(String playerName) {
        return pageMap.getOrDefault(playerName, 0);
    }

    public void setPage(String playerName, int page) {
        pageMap.put(playerName, Math.max(page, 0));
    }

    public void incPage(String playerName) {
        setPage(playerName, getPage(playerName) + 1);
    }

    public void decPage(String playerName) {
        setPage(playerName, Math.max(getPage(playerName) - 1, 0));
    }

    public void resetPage(String playerName) {
        setPage(playerName, 0);
    }

    public boolean isViewing(String playerName) {
        return viewingUsers.contains(playerName);
    }

    public void markViewing(String playerName) {
        viewingUsers.add(playerName);
    }

    public void startSyncUpdateTask(String playerName, Runnable refresh, long periodTicks) {
        BukkitTask existingTask = updateTasks.remove(playerName);
        if (existingTask != null) {
            existingTask.cancel();
        }
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, refresh, 0L, periodTicks);
        updateTasks.put(playerName, task);
    }

    public void restartSyncUpdateTask(String playerName, Runnable refresh, long periodTicks) {
        startSyncUpdateTask(playerName, refresh, periodTicks);
    }

    /**
     * 功能补全：新增 openWorldSettingsGUI 方法
     * 此方法用于打开指定玩家的世界设置界面。
     * @param player 执行操作的玩家
     * @param targetPlayerName 目标世界的所有者名称
     */
    public void openWorldSettingsGUI(Player player, String targetPlayerName) {
        plugin.getWorldSettingsGUI().openWorldSettingsGUI(player, targetPlayerName);
    }


    public void openMainMenu(Player player) {
        Inventory inventory = Bukkit.createInventory(null, 54, configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Main.Title").replace("&", "§"));
        player.openInventory(inventory);
        resetPage(player.getName());
        startSyncUpdateTask(player.getName(), () -> refreshInventory(player, inventory), 10L);
    }

    // 刷新GUI物品
    private void refreshInventory(Player player, Inventory inventory) {
        String playerName = player.getName();
        inventory.setItem(0, createPreviousPageItem(playerName));
        inventory.setItem(8, createNextPageItem(playerName));
        inventory.setItem(2, createStatisticsItem());
        inventory.setItem(4, createMyWorldItem(playerName));
        inventory.setItem(6, createCreateWorldItem(player)); // 新增：创建世界按钮

        int slot = 9;
        int startIndex = getPage(playerName) * (54 - 9); // 每页显示45个

        if (configManager.getPlayerConfig().contains("Worlds")) {
            List<String> worldOwners = new ArrayList<>(configManager.getPlayerConfig().getConfigurationSection("Worlds").getKeys(false));
            int endIndex = Math.min(startIndex + (54 - 9), worldOwners.size());

            for (int i = startIndex; i < endIndex && slot < inventory.getSize(); i++) {
                String worldOwner = worldOwners.get(i);
                int onlineCount = worldManager.getOnlineCountInWorldFamily(worldOwner);
                ItemStack itemStack = new ItemStack(materialUtil.getMaterial(MaterialType.PLAYER_HEAD), Math.max(1, onlineCount), (short) 3);
                SkullMeta skullMeta = (SkullMeta) itemStack.getItemMeta();
                skullMeta.setOwner(worldOwner);

                String itemType = worldManager.isWorldMember(player, worldOwner) ? "Player-World-Own" : "Player-World";
                skullMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Main.Items." + itemType + ".Displayname").replace("&", "§").replace("%player%", worldOwner));

                ArrayList<String> lore = new ArrayList<>();
                for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Main.Items." + itemType + ".Lore")) {
                    if (!worldManager.isExpirationEnabled() && loreLine.contains("%expiration%")) continue;

                    loreLine = loreLine.replace("&", "§")
                            .replace("%players%", String.valueOf(onlineCount))
                            .replace("%expiration%", worldManager.getExpirationDate(worldOwner))
                            .replace("%access%", configManager.getMessage(ConfigType.MESSAGES).getString("Variables." + worldManager.getWorldAccess(worldOwner)).replace("&", "§"));
                    lore.add(loreLine);
                }

                skullMeta.setLore(lore);
                itemStack.setItemMeta(skullMeta);
                inventory.setItem(slot, itemStack);
                slot++;
            }
        }

        clearInventorySlots(slot, inventory);
        markViewing(playerName);
    }

    // 清理Inventory指定索引后的所有物品
    public void clearInventorySlots(int startSlot, Inventory inventory) {
        for (int i = startSlot; i < inventory.getSize(); i++) {
            inventory.setItem(i, new ItemStack(Material.AIR));
        }
    }
    // 创建上一页的物品
    private ItemStack createPreviousPageItem(String playerName) {
        if (getPage(playerName) > 0) {
            ItemStack itemStack = new ItemStack(Material.ARROW);
            ItemMeta itemMeta = itemStack.getItemMeta();
            itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Main.Items.Previous").replace("&", "§"));
            itemMeta.setLore(Collections.singletonList(PREVIOUS_PAGE_TOKEN));
            itemStack.setItemMeta(itemMeta);
            return itemStack;
        }
        return new ItemStack(Material.AIR);
    }
    // 创建下一页的物品
    private ItemStack createNextPageItem(String playerName) {
        int worldAmount = worldManager.getTotalWorlds();
        if ((getPage(playerName) + 1) * 45 < worldAmount) {
            ItemStack itemStack = new ItemStack(Material.ARROW);
            ItemMeta itemMeta = itemStack.getItemMeta();
            itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Main.Items.Next").replace("&", "§"));
            itemMeta.setLore(Collections.singletonList(NEXT_PAGE_TOKEN));
            itemStack.setItemMeta(itemMeta);
            return itemStack;
        }
        return new ItemStack(Material.AIR);
    }

    // 创建统计信息的物品
    private ItemStack createStatisticsItem() {
        ItemStack itemStack = new ItemStack(Material.EMERALD);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Main.Items.Statistics.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Main.Items.Statistics.Lore")) {
            loreLine = loreLine.replace("&", "§");
            loreLine = loreLine.replace("%total_player_worlds%", String.valueOf(worldManager.getTotalWorlds()));
            loreLine = loreLine.replace("%total_players%", String.valueOf(worldManager.getOnlinePlayersInWorlds()));
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
    // 创建我的世界物品
    private ItemStack createMyWorldItem(String playerName) {
        ItemStack itemStack = new ItemStack(materialUtil.getMaterial(MaterialType.PLAYER_HEAD), 1, (short) SkullType.PLAYER.ordinal());
        SkullMeta skullMeta = (SkullMeta) itemStack.getItemMeta();
        skullMeta.setOwner(playerName);

        String itemType = worldManager.hasPlayerWorld(playerName) ? "My-World" : "My-World-Dont-Have";
        skullMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Main.Items."+itemType+".Displayname").replace("&", "§"));

        ArrayList<String> lore = new ArrayList<>();
        if (worldManager.hasPlayerWorld(playerName)) {
            int onlineCount = worldManager.getOnlineCountInWorldFamily(playerName);
            for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Main.Items." + itemType + ".Lore")) {
                if (!worldManager.isExpirationEnabled() && loreLine.contains("%expiration%")) continue;
                loreLine = loreLine.replace("&", "§")
                        .replace("%players%", String.valueOf(onlineCount))
                        .replace("%expiration%", worldManager.getExpirationDate(playerName));
                lore.add(loreLine);
            }
        } else {
            for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Main.Items." + itemType + ".Lore")) {
                lore.add(loreLine.replace("&", "§"));
            }
        }

        skullMeta.setLore(lore);
        itemStack.setItemMeta(skullMeta);
        return itemStack;
    }

    // 创建创建世界物品
    private ItemStack createCreateWorldItem(Player player) {
        if(plugin.getConfig().getBoolean("Permissions.Create-World") && !player.hasPermission("PlayerWorldsPro.createWorld")&& plugin.getConfig().getBoolean("GUI.Basic.Hide-Without-Permission")){
            return new ItemStack(Material.AIR);
        }
        ItemStack itemStack = new ItemStack(materialUtil.getMaterial(MaterialType.COMMAND_BLOCK));
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Main.Items.Create-World.Displayname").replace("&", "§"));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Main.Items.Create-World.Lore")) {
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
        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Main.Title").replace("&", "§"))) {
            if(event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta() || !event.getCurrentItem().getItemMeta().hasDisplayName())
                return;
            event.setCancelled(true);

            String itemName = event.getCurrentItem().getItemMeta().getDisplayName();
            List<String> lore = event.getCurrentItem().getItemMeta().hasLore() ? event.getCurrentItem().getItemMeta().getLore() : Collections.emptyList();
            boolean isPreviousButton = event.getCurrentItem().getType() == Material.ARROW && lore != null && !lore.isEmpty() && PREVIOUS_PAGE_TOKEN.equals(lore.get(0));
            boolean isNextButton = event.getCurrentItem().getType() == Material.ARROW && lore != null && !lore.isEmpty() && NEXT_PAGE_TOKEN.equals(lore.get(0));

            if (event.getCurrentItem().getType() == Material.ARROW && !isPreviousButton && !isNextButton) {
                if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Main.Items.Previous").replace("&", "§"))) {
                    isPreviousButton = true;
                } else if (itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Main.Items.Next").replace("&", "§"))) {
                    isNextButton = true;
                }
            }

            if (isPreviousButton) {
                decPage(player.getName());
            } else if (isNextButton) {
                incPage(player.getName());
            }else if(event.getCurrentItem().getType() == materialUtil.getMaterial(MaterialType.COMMAND_BLOCK)){
                plugin.getWorldCreateGUI().openWorldCreateGUI(player);
            }else if(event.getCurrentItem().getType() == materialUtil.getMaterial(MaterialType.PLAYER_HEAD)){
                String playerWorldName = null;
                boolean isMyWorldItem = itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Main.Items.My-World.Displayname").replace("&", "§")) ||
                        itemName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Main.Items.My-World-Dont-Have.Displayname").replace("&", "§"));

                if(isMyWorldItem){
                    if(worldManager.hasPlayerWorld(player.getName())){
                        playerWorldName = player.getName();
                    }else{
                        plugin.getWorldCreateGUI().openWorldCreateGUI(player);
                        return;
                    }
                } else {
                    String patternOwn = configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Main.Items.Player-World-Own.Displayname").replace("&", "§");
                    String patternPublic = configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Main.Items.Player-World.Displayname").replace("&", "§");
                    playerWorldName = getItemName(patternOwn, itemName);
                    if (playerWorldName.equals(itemName)) { // Doesn't match first pattern
                        playerWorldName = getItemName(patternPublic, itemName);
                    }
                }

                if (playerWorldName != null && !playerWorldName.equals(itemName)) {
                    if(event.isRightClick() && worldManager.isWorldMember(player, playerWorldName)) {
                        plugin.getWorldSettingsGUI().openWorldSettingsGUI(player, playerWorldName);
                        return;
                    }
                    player.closeInventory();
                    worldManager.teleportPlayerToWorld(player, playerWorldName, true);
                }
            }
        }
    }

    public String getItemName(String itemPath, String itemName) {
        String displayname = configManager.getMessage(ConfigType.MESSAGES).getString(itemPath);
        if (displayname == null) return itemName;
        displayname = displayname.replace("&", "§");
        String placeholder = "%player%";
        if (!displayname.contains(placeholder)) return itemName;

        String start = StringUtils.substringBefore(displayname, placeholder);
        String end = StringUtils.substringAfter(displayname, placeholder);
        if (itemName.startsWith(start) && itemName.endsWith(end)) {
            return itemName.substring(start.length(), itemName.length() - end.length());
        }
        return itemName;
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Main.Title").replace("&", "§"))) {
            stopUpdateTask(player.getName());
        }
    }

    public void stopUpdateTask(String playerName) {
        BukkitTask task = updateTasks.remove(playerName);
        if (task != null) {
            task.cancel();
        }
        viewingUsers.remove(playerName);
        pageMap.remove(playerName);
    }
}