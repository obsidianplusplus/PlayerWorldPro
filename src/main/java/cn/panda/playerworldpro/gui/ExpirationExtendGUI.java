package cn.panda.playerworldpro.gui;

import cn.panda.playerworldpro.PlayerWorldsPro;
import cn.panda.playerworldpro.data.ConfigManager;
import cn.panda.playerworldpro.data.WorldManager;
import cn.panda.playerworldpro.data.ConfigManager.ConfigType;
import java.util.ArrayList;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;


public class ExpirationExtendGUI implements Listener {

    private final PlayerWorldsPro plugin;
    private final ConfigManager configManager;
    private final WorldManager worldManager;

    public ExpirationExtendGUI(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.worldManager = plugin.getWorldManager();
    }

    public void openExpirationExtendGUI(Player player) {
        if (!plugin.getMainMenuGUI().getWorldSettingsData().containsKey(player.getName())) {
            player.closeInventory();
            player.updateInventory();
            return;
        }
        Inventory inventory = Bukkit.createInventory(null, 27, configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Extend-Player-World.Title").replace("&", "§"));
        player.openInventory(inventory);
        inventory.setItem(11, createItem("First"));
        inventory.setItem(13, createItem("Second"));
        inventory.setItem(15, createItem("Third"));
    }
    // 创建物品
    private ItemStack createItem(String itemName) {
        ItemStack itemStack = new ItemStack(Material.GOLD_INGOT);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Extend-Player-World.Items." + itemName + ".Displayname").replace("&", "§").replace("%length%", plugin.getConfig().getString("GUI.Extend-Player-World.Items." + itemName + ".Length")));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Extend-Player-World.Items." + itemName + ".Lore")) {
            loreLine = loreLine.replace("&", "§");
            loreLine = loreLine.replace("%price%", plugin.getConfig().getString("GUI.Extend-Player-World.Items." + itemName + ".Price"));
            lore.add(loreLine);
        }
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Extend-Player-World.Title").replace("&", "§"))) {
            if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta() || !event.getCurrentItem().getItemMeta().hasDisplayName())
                return;
            event.setCancelled(true);
            player.closeInventory();
            player.updateInventory();

            if (plugin.getMainMenuGUI().getWorldSettingsData().containsKey(player.getName())) {
                switch (event.getSlot()) {
                    case 11:
                        worldManager.extendExpiration((CommandSender)player, plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName()), "First", true);
                        break;
                    case 13:
                        worldManager.extendExpiration((CommandSender)player, plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName()), "Second", true);
                        break;
                    case 15:
                        worldManager.extendExpiration((CommandSender)player, plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName()), "Third", true);
                        break;
                }
            }
            plugin.getMainMenuGUI().getWorldSettingsData().remove(player.getName());
        }
    }
    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Extend-Player-World.Title").replace("&", "§"))) {
            plugin.getMainMenuGUI().getWorldSettingsData().remove(player.getName());
        }
    }
}