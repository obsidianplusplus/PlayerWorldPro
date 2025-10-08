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

public class CustomGeneratorGUI implements Listener {

    private final PlayerWorldsPro plugin;
    private final ConfigManager configManager;
    private final WorldManager worldManager;

    public CustomGeneratorGUI(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.worldManager = plugin.getWorldManager();
    }

    public void openCustomGeneratorGUI(Player player) {
        if (worldManager.hasPlayerWorld(player.getName())) {
            player.closeInventory();
            player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Already-Have").replace("&", "§"));
            return;
        }
        Inventory inventory = Bukkit.createInventory(null, 54, configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Custom-Generators.Title").replace("&", "§"));
        player.openInventory(inventory);

        byte slot = 0;
        if (plugin.getConfig().contains("Custom-Generators")) {
            for (String generatorName : plugin.getConfig().getStringList("Custom-Generators")) {
                if (slot < inventory.getSize()) {
                    inventory.setItem(slot, createGeneratorItem(generatorName));
                    slot++;
                }
            }
        }
    }
    // 创建自定义生成器物品
    private ItemStack createGeneratorItem(String generatorName) {
        ItemStack itemStack = new ItemStack(Material.PAPER);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Custom-Generators.Items.Generator.Displayname").replace("&", "§").replace("%name%", generatorName));
        ArrayList<String> lore = new ArrayList<>();
        for (String loreLine : configManager.getMessage(ConfigType.MESSAGES).getStringList("GUI.Custom-Generators.Items.Generator.Lore")) {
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
        if (!event.getView().getTitle().isEmpty() && event.getView().getTitle().equals(configManager.getMessage(ConfigType.MESSAGES).getString("GUI.Custom-Generators.Title").replace("&", "§"))) {
            if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta() || !event.getCurrentItem().getItemMeta().hasDisplayName())
                return;
            event.setCancelled(true);

            if (event.getCurrentItem().getType() == Material.PAPER) {
                String generatorName = plugin.getConfig().getStringList("Custom-Generators").get(event.getSlot());
                if (plugin.getConfig().getStringList("Custom-Generators").contains(generatorName))
                    if (worldManager.isExpirationEnabled()) {
                        if (plugin.getConfig().getBoolean("Claim.Enabled") && !plugin.getConfigManager().getPlayerConfig().contains("Claim." + player.getName())) {
                            player.closeInventory();
                            player.updateInventory();
                            worldManager.createPlayerWorld(player, WorldManager.WorldType.CUSTOM, null, generatorName, plugin.getConfig().getInt("Claim.Length"), null, true);
                        } else {
                            plugin.getWorldBuyGUI().openWorldBuyGUI(player, WorldManager.WorldType.CUSTOM,null,generatorName);
                        }
                    }else{
                        player.closeInventory();
                        player.updateInventory();
                        worldManager.createPlayerWorld(player, WorldManager.WorldType.CUSTOM, null, generatorName, null, null, false);
                    }
            }
        }
    }
}