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
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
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

public class GameModeSelectionGUI implements Listener {

    private static final String PREVIOUS_PAGE_TOKEN = "§0<PWP:PREV>";
    private static final String NEXT_PAGE_TOKEN = "§0<PWP:NEXT>";
    private static final long UPDATE_PERIOD_TICKS = 10L;

    private final PlayerWorldsPro plugin;
    private final ConfigManager configManager;
    private final WorldManager worldManager;
    private final MaterialUtil materialUtil;
    private final HashMap<String, GameMode> gameModeMap = new HashMap<>();

    public GameModeSelectionGUI(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.worldManager = plugin.getWorldManager();
        this.materialUtil = new MaterialUtil();
    }

    public void openGameModeSelectionGUI(Player player, GameMode gameMode) {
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
        this.gameModeMap.put(player.getName(), gameMode);
        Inventory inventory = Bukkit.createInventory(null, 54, configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-GameMode-SelectPlayer.Title").replace("&", "§"));
        player.openInventory(inventory);
        plugin.getMainMenuGUI().resetPage(player.getName());
        scheduleInventory(player, inventory, false);
    }

    private void scheduleInventory(Player player, Inventory inventory, boolean restart) {
        Runnable task = () -> refreshInventory(player, inventory);
        if (restart) {
            plugin.getMainMenuGUI().restartSyncUpdateTask(player.getName(), task, UPDATE_PERIOD_TICKS);
        } else {
            plugin.getMainMenuGUI().startSyncUpdateTask(player.getName(), task, UPDATE_PERIOD_TICKS);
        }
    }
    // 刷新Inventory
    private void refreshInventory(Player player, Inventory inventory) {
        String playerName = player.getName();
        int slot = 9;
        int candidateCount = 0;

        if(plugin.getMainMenuGUI().getWorldSettingsData().containsKey(playerName)){
            String worldOwner =  plugin.getMainMenuGUI().getWorldSettingsData().get(playerName);
            List<Player> candidates = getWorldPlayers(worldOwner, player);
            candidateCount = candidates.size();
            int startIndex = plugin.getMainMenuGUI().getPage(playerName) * 45;
            int endIndex = Math.min(startIndex + 45, candidateCount);

            for (int i = startIndex; i < endIndex && slot < inventory.getSize(); i++) {
                Player target = candidates.get(i);
                ItemStack itemStack = new ItemStack(materialUtil.getMaterial(MaterialType.PLAYER_HEAD), 1, (short)SkullType.PLAYER.ordinal());
                SkullMeta skullMeta = (SkullMeta)itemStack.getItemMeta();

                skullMeta.setOwner(target.getName());
                skullMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-GameMode-SelectPlayer.Items.Player.Displayname").replace("&", "§").replace("%player%", target.getName()));

                ArrayList<String> lore = new ArrayList<>();
                for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Change-GameMode-SelectPlayer.Items.Player.Lore")) {
                    loreLine = loreLine.replace("&", "§");
                    lore.add(loreLine);
                }
                skullMeta.setLore(lore);
                itemStack.setItemMeta((ItemMeta) skullMeta);
                inventory.setItem(slot,itemStack);

                slot++;
            }
        }
        plugin.getMainMenuGUI().clearInventorySlots(slot,inventory);
        plugin.getMainMenuGUI().markViewing(playerName);

        inventory.setItem(0, createPreviousPageItem(playerName));
        inventory.setItem(8, createNextPageItem(playerName, candidateCount));
    }

    private List<Player> getWorldPlayers(String worldOwner, Player viewer) {
        List<Player> players = new ArrayList<>();
        List<String> familyNames = plugin.getWorldManager().getWorldFamilyNames(worldOwner);
        for(Player target : Bukkit.getOnlinePlayers()){
            if(!target.getName().equals(viewer.getName())){
                for (String str : familyNames) {
                    if (target.getWorld().getName().equals(str)) {
                        players.add(target);
                        break;
                    }
                }
            }
        }
        return players;
    }

    private ItemStack createPreviousPageItem(String playerName) {
        if (plugin.getMainMenuGUI().getPage(playerName) > 0) {
            ItemStack itemStack = new ItemStack(Material.ARROW);
            ItemMeta itemMeta = itemStack.getItemMeta();
            itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-GameMode-SelectPlayer.Items.Previous").replace("&", "§"));
            itemMeta.setLore(Collections.singletonList(PREVIOUS_PAGE_TOKEN));
            itemStack.setItemMeta(itemMeta);
            return itemStack;
        }
        return new ItemStack(Material.AIR);
    }
    private ItemStack createNextPageItem(String playerName, int candidateCount) {
        if ((plugin.getMainMenuGUI().getPage(playerName) + 1) * 45 < candidateCount) {
            ItemStack itemStack = new ItemStack(Material.ARROW);
            ItemMeta itemMeta = itemStack.getItemMeta();
            itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-GameMode-SelectPlayer.Items.Next").replace("&", "§"));
            itemMeta.setLore(Collections.singletonList(NEXT_PAGE_TOKEN));
            itemStack.setItemMeta(itemMeta);
            return itemStack;
        }
        return new ItemStack(Material.AIR);
    }
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-GameMode-SelectPlayer.Title").replace("&", "§"))) {
            if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta() || !event.getCurrentItem().getItemMeta().hasDisplayName())
                return;
            event.setCancelled(true);
            List<String> lore = event.getCurrentItem().getItemMeta().hasLore() ? event.getCurrentItem().getItemMeta().getLore() : Collections.emptyList();
            boolean isPreviousButton = event.getCurrentItem().getType() == Material.ARROW && lore != null && !lore.isEmpty() && PREVIOUS_PAGE_TOKEN.equals(lore.get(0));
            boolean isNextButton = event.getCurrentItem().getType() == Material.ARROW && lore != null && !lore.isEmpty() && NEXT_PAGE_TOKEN.equals(lore.get(0));

            if (event.getCurrentItem().getType() == Material.ARROW && !isPreviousButton && !isNextButton) {
                String displayName = event.getCurrentItem().getItemMeta().getDisplayName();
                if (displayName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-GameMode-SelectPlayer.Items.Previous").replace("&", "§"))) {
                    isPreviousButton = true;
                } else if (displayName.equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-GameMode-SelectPlayer.Items.Next").replace("&", "§"))) {
                    isNextButton = true;
                }
            }

            if (isPreviousButton) {
                plugin.getMainMenuGUI().decPage(player.getName());
                scheduleInventory(player, player.getOpenInventory().getTopInventory(), true);
            } else if (isNextButton) {
                plugin.getMainMenuGUI().incPage(player.getName());
                scheduleInventory(player, player.getOpenInventory().getTopInventory(), true);
            } else if (event.getCurrentItem().getType() == materialUtil.getMaterial(MaterialType.PLAYER_HEAD)) {
                Player target = Bukkit.getPlayer(plugin.getMainMenuGUI().getItemName("GUI.Change-GameMode-SelectPlayer.Items.Player.Displayname", event.getCurrentItem().getItemMeta().getDisplayName()));
                if (target == null || !target.isOnline()) {
                    player.closeInventory();
                    return;
                }
                player.closeInventory();
                worldManager.setPlayerGameMode(target, this.gameModeMap.get(player.getName()));
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Change-GameMode-SelectPlayer.Title").replace("&", "§"))) {
            plugin.getMainMenuGUI().stopUpdateTask(player.getName());
            this.gameModeMap.remove(player.getName());
        }
    }
}
