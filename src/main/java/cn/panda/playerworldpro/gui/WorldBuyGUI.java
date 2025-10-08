package cn.panda.playerworldpro.gui;

import cn.panda.playerworldpro.PlayerWorldsPro;
import cn.panda.playerworldpro.data.ConfigManager;
import cn.panda.playerworldpro.data.WorldManager;
import cn.panda.playerworldpro.data.ConfigManager.ConfigType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;


public class WorldBuyGUI implements Listener {

    private final PlayerWorldsPro plugin;
    private final ConfigManager configManager;
    private final WorldManager worldManager;
    private final HashMap<String, WorldManager.WorldType> worldTypes;
    private final HashMap<String, String> mapNames;
    private final HashMap<String,String> generatorNames;
    public WorldBuyGUI(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.worldManager = plugin.getWorldManager();
        this.worldTypes = new HashMap<>();
        this.mapNames = new HashMap<>();
        this.generatorNames = new HashMap<>();
    }
    public void openWorldBuyGUI(Player player, WorldManager.WorldType worldType,String mapName,String generatorName) {
        this.worldTypes.put(player.getName(), worldType);
        this.mapNames.put(player.getName(),mapName);
        this.generatorNames.put(player.getName(),generatorName);

        Inventory inventory = Bukkit.createInventory(null, 27, configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Buy-Player-World.Title").replace("&", "§"));
        player.openInventory(inventory);
        inventory.setItem(11, createItem("First"));
        inventory.setItem(13, createItem("Second"));
        inventory.setItem(15, createItem("Third"));

    }
    // 创建物品
    private ItemStack createItem(String itemName) {
        ItemStack itemStack = new ItemStack(Material.GOLD_INGOT);
        ItemMeta itemMeta = itemStack.getItemMeta();

        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Buy-Player-World.Items." + itemName + ".Displayname").replace("&", "§").replace("%length%", plugin.getConfig().getString("GUI.Buy-Player-World.Items." + itemName + ".Length")));

        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Buy-Player-World.Items." + itemName + ".Lore")) {
            loreLine = loreLine.replace("&", "§");
            loreLine = loreLine.replace("%price%", plugin.getConfig().getString("GUI.Buy-Player-World.Items." + itemName + ".Price"));
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);

        return itemStack;
    }


    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Buy-Player-World.Title").replace("&", "§"))) {
            if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta() || !event.getCurrentItem().getItemMeta().hasDisplayName())
                return;
            event.setCancelled(true);

            if (worldTypes.containsKey(player.getName())) {
                if (event.getSlot() == 11) {
                    createWorld(player,"First");
                } else if (event.getSlot() == 13) {
                    createWorld(player,"Second");
                } else if (event.getSlot() == 15) {
                    createWorld(player,"Third");
                }
            }
        }
    }

    private void createWorld(Player player, String itemName) {
        int length = plugin.getConfig().getInt("GUI.Buy-Player-World.Items." + itemName + ".Length");
        int price = plugin.getConfig().getInt("GUI.Buy-Player-World.Items." + itemName + ".Price");
        worldManager.createPlayerWorld(player, worldTypes.get(player.getName()), mapNames.get(player.getName()),generatorNames.get(player.getName()), length, price,false);
        player.closeInventory();
        player.updateInventory();
    }


    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigManager.ConfigType.MESSAGES).getString("GUI.Buy-Player-World.Title").replace("&", "§"))) {
            worldTypes.remove(player.getName());
            mapNames.remove(player.getName());
            generatorNames.remove(player.getName());
        }
    }
}