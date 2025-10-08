package cn.panda.playerworldpro.gui;

import cn.panda.playerworldpro.PlayerWorldsPro;
import cn.panda.playerworldpro.data.ConfigManager;
import cn.panda.playerworldpro.data.ConfigManager.ConfigType;
import cn.panda.playerworldpro.data.MaterialUtil;
import cn.panda.playerworldpro.data.MaterialUtil.MaterialType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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

public class AddMemberGUI implements Listener {

    private static final String PREVIOUS_PAGE_TOKEN = "§0<PWP:PREV>";
    private static final String NEXT_PAGE_TOKEN = "§0<PWP:NEXT>";
    private static final long UPDATE_PERIOD_TICKS = 10L;

    private final PlayerWorldsPro plugin;
    private final ConfigManager configManager;
    private final MaterialUtil materialUtil;

    public AddMemberGUI(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.materialUtil = new MaterialUtil();
    }

    public void openAddMemberGUI(Player player) {
        if(!plugin.getMainMenuGUI().getWorldSettingsData().containsKey(player.getName())){
            player.closeInventory();
            player.updateInventory();
            return;
        }
        if (plugin.getConfig().getBoolean("Permissions.Access") && !player.hasPermission("PlayerWorldsPro.access")) {
            player.closeInventory();
            player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Access.Insufficient-Permission").replace("&", "§"));
            return;
        }

        Inventory inventory = Bukkit.createInventory(null, 54, configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Add-Member.Title").replace("&", "§"));
        player.openInventory(inventory);
        plugin.getMainMenuGUI().resetPage(player.getName());
        scheduleInventory(player, inventory, false);
    }
    // 创建一个同步任务来更新 GUI
    private void scheduleInventory(Player player, Inventory inventory, boolean restart) {
        Runnable task = () -> refreshInventory(player, inventory);
        if (restart) {
            plugin.getMainMenuGUI().restartSyncUpdateTask(player.getName(), task, UPDATE_PERIOD_TICKS);
        } else {
            plugin.getMainMenuGUI().startSyncUpdateTask(player.getName(), task, UPDATE_PERIOD_TICKS);
        }
    }
    // 清理指定索引后的Inventory的物品并显示在线玩家
    private void refreshInventory(Player player, Inventory inventory) {
        String playerName = player.getName();
        inventory.setItem(0, createPreviousPageItem(playerName));
        inventory.setItem(8, createNextPageItem(playerName));
        int slot = 9;

        if(plugin.getMainMenuGUI().getWorldSettingsData().containsKey(playerName)) {
            String worldOwner = plugin.getMainMenuGUI().getWorldSettingsData().get(playerName);
            List<Player> candidates = new ArrayList<>();
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                if (!onlinePlayer.getName().equals(worldOwner) && !plugin.getConfigManager().getPlayerConfig().getStringList("Worlds." + worldOwner + ".Members").contains(onlinePlayer.getName())) {
                    candidates.add(onlinePlayer);
                }
            }

            int startIndex = plugin.getMainMenuGUI().getPage(playerName) * 45;
            int endIndex = Math.min(startIndex + 45, candidates.size());

            for (int i = startIndex; i < endIndex && slot < inventory.getSize(); i++) {
                Player onlinePlayer = candidates.get(i);
                ItemStack itemStack = new ItemStack(materialUtil.getMaterial(MaterialType.PLAYER_HEAD), 1, (short) SkullType.PLAYER.ordinal());
                SkullMeta skullMeta = (SkullMeta) itemStack.getItemMeta();
                skullMeta.setOwner(onlinePlayer.getName());

                skullMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Add-Member.Items.Player.Displayname").replace("&", "§").replace("%player%", onlinePlayer.getName()));

                ArrayList<String> lore = new ArrayList<>();
                for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Add-Member.Items.Player.Lore")) {
                    loreLine = loreLine.replace("&", "§");
                    lore.add(loreLine);
                }

                skullMeta.setLore(lore);
                itemStack.setItemMeta((ItemMeta) skullMeta);
                inventory.setItem(slot, itemStack);

                slot++;
            }

            plugin.getMainMenuGUI().clearInventorySlots(slot, inventory);
            plugin.getMainMenuGUI().markViewing(playerName);
        }else{
            plugin.getMainMenuGUI().stopUpdateTask(player.getName());
        }

    }
    // 创建上一页物品
    private ItemStack createPreviousPageItem(String playerName) {
        if (plugin.getMainMenuGUI().getPage(playerName) > 0) {
            ItemStack itemStack = new ItemStack(Material.ARROW);
            ItemMeta itemMeta = itemStack.getItemMeta();
            itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Add-Member.Items.Previous").replace("&", "§"));
            itemMeta.setLore(Collections.singletonList(PREVIOUS_PAGE_TOKEN));
            itemStack.setItemMeta(itemMeta);
            return itemStack;
        }
        return new ItemStack(Material.AIR);
    }
    // 创建下一页物品
    private ItemStack createNextPageItem(String playerName) {
        int worldAmount = 0;
        if(plugin.getMainMenuGUI().getWorldSettingsData().containsKey(playerName)){
            String worldOwner = plugin.getMainMenuGUI().getWorldSettingsData().get(playerName);
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                if(!onlinePlayer.getName().equals(worldOwner) &&  !plugin.getConfigManager().getPlayerConfig().getStringList("Worlds." + worldOwner + ".Members").contains(onlinePlayer.getName())){
                    worldAmount++;
                }
            }
        }
        if ((plugin.getMainMenuGUI().getPage(playerName) + 1) * 45 < worldAmount) {
            ItemStack itemStack = new ItemStack(Material.ARROW);
            ItemMeta itemMeta = itemStack.getItemMeta();
            itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Add-Member.Items.Next").replace("&", "§"));
            itemMeta.setLore(Collections.singletonList(NEXT_PAGE_TOKEN));
            itemStack.setItemMeta(itemMeta);
            return itemStack;
        }
        return new ItemStack(Material.AIR);
    }
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Add-Member.Title").replace("&", "§"))) {
            if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta() || !event.getCurrentItem().getItemMeta().hasDisplayName())
                return;
            event.setCancelled(true);
            List<String> lore = event.getCurrentItem().getItemMeta().hasLore() ? event.getCurrentItem().getItemMeta().getLore() : Collections.emptyList();
            boolean isPreviousButton = event.getCurrentItem().getType() == Material.ARROW && lore != null && !lore.isEmpty() && PREVIOUS_PAGE_TOKEN.equals(lore.get(0));
            boolean isNextButton = event.getCurrentItem().getType() == Material.ARROW && lore != null && !lore.isEmpty() && NEXT_PAGE_TOKEN.equals(lore.get(0));

            if (event.getCurrentItem().getType() == Material.ARROW && !isPreviousButton && !isNextButton) {
                String displayName = event.getCurrentItem().getItemMeta().getDisplayName();
                if (displayName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Add-Member.Items.Previous").replace("&", "§"))) {
                    isPreviousButton = true;
                } else if (displayName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Add-Member.Items.Next").replace("&", "§"))) {
                    isNextButton = true;
                }
            }

            if(isPreviousButton){
                plugin.getMainMenuGUI().decPage(player.getName());
                scheduleInventory(player, player.getOpenInventory().getTopInventory(), true);
            }else if (isNextButton) {
                plugin.getMainMenuGUI().incPage(player.getName());
                scheduleInventory(player, player.getOpenInventory().getTopInventory(), true);
            }else if(event.getCurrentItem().getType() == materialUtil.getMaterial(MaterialType.PLAYER_HEAD)){
                Player target = Bukkit.getPlayer(plugin.getMainMenuGUI().getItemName("GUI.Add-Member.Items.Player.Displayname",event.getCurrentItem().getItemMeta().getDisplayName()));
                String worldOwner =  plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName());

                if(target != null && target.isOnline() && !target.getName().equals(worldOwner)){
                    List<String> members;
                    if (plugin.getConfigManager().getPlayerConfig().contains("Worlds." + worldOwner + ".Members")) {
                        members =  plugin.getConfigManager().getPlayerConfig().getStringList("Worlds." + worldOwner + ".Members");
                    } else {
                        members = new ArrayList<>();
                    }
                    members.add(target.getName());
                    plugin.getConfigManager().getPlayerConfig().set("Worlds." + worldOwner + ".Members", members);
                    plugin.getConfigManager().savePlayerConfig();
                    plugin.getConfigManager().reloadPlayerConfig();
                    player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Access.Add-Member").replace("&", "§").replace("%player%", target.getName()));
                    player.closeInventory();
                    player.updateInventory();
                    plugin.getMainMenuGUI().getWorldSettingsData().remove(player.getName());

                }

            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Add-Member.Title").replace("&", "§"))) {
            plugin.getMainMenuGUI().stopUpdateTask(player.getName());
        }
    }
}
