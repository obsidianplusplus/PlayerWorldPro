package cn.panda.playerworldpro.gui;

import cn.panda.playerworldpro.PlayerWorldsPro;
import cn.panda.playerworldpro.data.ConfigManager;
import cn.panda.playerworldpro.data.WorldManager;
import cn.panda.playerworldpro.data.ConfigManager.ConfigType;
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

public class PreBuiltMapGUI implements Listener {

    private final PlayerWorldsPro plugin;
    private final ConfigManager configManager;
    private final WorldManager worldManager;


    public PreBuiltMapGUI(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.worldManager = plugin.getWorldManager();
    }

    public void openPreBuiltMapGUI(Player player) {
        if (worldManager.hasPlayerWorld(player.getName())) {
            player.closeInventory();
            player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Already-Have").replace("&", "§"));
            return;
        }
        Inventory inventory = Bukkit.createInventory(null, 54, configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Pre-built-Maps.Title").replace("&", "§"));
        player.openInventory(inventory);

        byte slot = 0;
        if(plugin.getConfig().isConfigurationSection("Pre-built-Maps")) {
            for (String mapName : plugin.getConfig().getConfigurationSection("Pre-built-Maps").getKeys(false)) {
                if (slot < inventory.getSize()) {
                    inventory.setItem(slot, createMapItem(mapName));
                    slot++;
                }
            }
        }
    }
    // 创建预设地图选择物品
    private ItemStack createMapItem(String mapName) {
        ItemStack itemStack = new ItemStack(Material.PAPER);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Pre-built-Maps.Items.Map.Displayname").replace("&", "§").replace("%name%", mapName));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Pre-built-Maps.Items.Map.Lore")) {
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
        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Pre-built-Maps.Title").replace("&", "§"))) {
            if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta() || !event.getCurrentItem().getItemMeta().hasDisplayName())
                return;
            event.setCancelled(true);

            if(event.getCurrentItem().getType() == Material.PAPER){
                String mapName = null;
                if (plugin.getConfig().isConfigurationSection("Pre-built-Maps")) {
                    for(String mapKey : plugin.getConfig().getConfigurationSection("Pre-built-Maps").getKeys(false)){
                        if (event.getCurrentItem().getItemMeta().getDisplayName().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Pre-built-Maps.Items.Map.Displayname").replace("&", "§").replace("%name%", mapKey))){
                            mapName = mapKey;
                            break; // 这个break是合法的，因为它在for循环内部
                        }
                    }
                }

                if(mapName != null){
                    if(worldManager.isExpirationEnabled()){
                        if(plugin.getConfig().getBoolean("Claim.Enabled") && !configManager.getPlayerConfig().contains("Claim." + player.getName())){
                            player.closeInventory();
                            worldManager.createPlayerWorld(player, WorldManager.WorldType.EMPTY, mapName, null, plugin.getConfig().getInt("Claim.Length"), null, true);
                            /**
                             * 语法修复：
                             * 将原先非法的 'break;' 替换为 'return;'。
                             * 'return;' 会正确地终止当前方法的执行，这是在此处期望的行为。
                             */
                            return;
                        }
                        plugin.getWorldBuyGUI().openWorldBuyGUI(player, WorldManager.WorldType.EMPTY, mapName,null);
                        return;
                    }
                    player.closeInventory();
                    worldManager.createPlayerWorld(player, WorldManager.WorldType.EMPTY, mapName, null, null, null, false);
                }
            }
        }
    }
}