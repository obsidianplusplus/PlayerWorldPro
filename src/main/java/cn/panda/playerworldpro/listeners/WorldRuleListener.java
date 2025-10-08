package cn.panda.playerworldpro.listeners;

import cn.panda.playerworldpro.PlayerWorldsPro;
import cn.panda.playerworldpro.data.ConfigManager;
import cn.panda.playerworldpro.data.WorldManager;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.weather.WeatherChangeEvent;

public class WorldRuleListener implements Listener {

    private final PlayerWorldsPro plugin;
    private final WorldManager worldManager;

    public WorldRuleListener(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        this.worldManager = plugin.getWorldManager();
    }
    /**
     * 处理天气变化事件
     * 如果世界禁用了天气循环，并且当前不是由玩家手动更改天气，则取消事件。
     * @param event 天气变化事件
     */
    @EventHandler
    public void onWeatherChange(WeatherChangeEvent event) {
        String worldName = event.getWorld().getName();
        String worldOwner = worldManager.getWorldOwner(worldName);
        if (worldManager.hasPlayerWorld(worldOwner)
                && !worldManager.isWeatherCycleEnabled(worldOwner)
                && !worldManager.isWeatherChanging(worldOwner)) {
            event.setCancelled(true);
        }
    }
    /**
     * 处理方块破坏事件
     * 如果世界对非成员禁用了方块破坏，则取消事件。
     * @param event 方块破坏事件
     */
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        String worldName = player.getWorld().getName();
        String worldOwner = worldManager.getWorldOwner(worldName);
        if (worldManager.hasPlayerWorld(worldOwner) && !worldManager.isWorldMember(player,worldOwner) && !worldManager.isBlockBreakingEnabled(worldOwner)) {
            event.setCancelled(true);
        }
    }
    /**
     * 处理方块放置事件
     * 如果世界对非成员禁用了方块放置，则取消事件。
     * @param event 方块放置事件
     */
    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        String worldName = player.getWorld().getName();
        String worldOwner = worldManager.getWorldOwner(worldName);
        if (worldManager.hasPlayerWorld(worldOwner) && !worldManager.isWorldMember(player,worldOwner) && !worldManager.isBlockPlacingEnabled(worldOwner)) {
            event.setCancelled(true);
        }
    }
    /**
     * 处理实体间伤害事件，用于PVP控制
     * 如果世界禁用了PVP，则取消玩家对玩家的伤害。
     * @param event 实体间伤害事件
     */
    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            if (event.getDamager() instanceof Player || (event.getDamager() instanceof Projectile && ((Projectile) event.getDamager()).getShooter() instanceof Player)) {
                String worldName = player.getWorld().getName();
                String worldOwner = worldManager.getWorldOwner(worldName);
                if (worldManager.hasPlayerWorld(worldOwner) && !worldManager.isPvPEnabled(worldOwner)) {
                    event.setCancelled(true);
                }
            }
        }
    }
    /**
     * 处理玩家拾取物品事件
     * 如果世界对非成员禁用了物品拾取，则取消事件。
     * @param event 玩家拾取物品事件
     */
    @EventHandler
    public void onPlayerPickupItem(PlayerPickupItemEvent event) {
        Player player = event.getPlayer();
        String worldName = player.getWorld().getName();
        String worldOwner = worldManager.getWorldOwner(worldName);
        if (worldManager.hasPlayerWorld(worldOwner) && !worldManager.isWorldMember(player,worldOwner) && !worldManager.isItemPickupEnabled(worldOwner)) {
            event.setCancelled(true);
        }
    }

    /**
     * 处理玩家丢弃物品事件
     * 如果世界对非成员禁用了物品丢弃，则取消事件。
     * @param event 玩家丢弃物品事件
     */
    @EventHandler
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        String worldName = player.getWorld().getName();
        String worldOwner = worldManager.getWorldOwner(worldName);
        if (worldManager.hasPlayerWorld(worldOwner) && !worldManager.isWorldMember(player,worldOwner) && !worldManager.isDropItemEnabled(worldOwner)) {
            event.setCancelled(true);
        }
    }

    /**
     * 处理实体受到伤害事件
     * 如果世界禁用了玩家伤害，则取消事件。特别地，如果伤害来源是虚空，则将玩家传送回世界出生点。
     * @param event 实体受到伤害事件
     */
    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            String worldName = player.getWorld().getName();
            String worldOwner = worldManager.getWorldOwner(worldName);
            if (worldManager.hasPlayerWorld(worldOwner) && !worldManager.isDamageEnabled(worldOwner)) {
                event.setCancelled(true);
                if (event.getCause() == EntityDamageEvent.DamageCause.VOID) {
                    worldManager.teleportPlayerToWorldSpawn(player, worldOwner, false);
                }
            }
        }
    }
    /**
     * 处理食物等级变化事件
     * 如果世界禁用了饥饿，则取消事件并保持玩家饥饿度为满。
     * @param event 食物等级变化事件
     */
    @EventHandler
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            String worldName = player.getWorld().getName();
            String worldOwner = worldManager.getWorldOwner(worldName);
            if (worldManager.hasPlayerWorld(worldOwner) && !worldManager.isHungerEnabled(worldOwner)) {
                event.setCancelled(true);
                if (player.getFoodLevel() < 19) {
                    player.setFoodLevel(20);
                }
            }
        }
    }
    /**
     * 处理玩家装满桶事件
     * 如果世界对非成员禁用了桶的使用，则取消事件。
     * @param event 玩家装满桶事件
     */
    @EventHandler
    public void onPlayerBucketFill(PlayerBucketFillEvent event) {
        Player player = event.getPlayer();
        String worldName = player.getWorld().getName();
        String worldOwner = worldManager.getWorldOwner(worldName);
        if (worldManager.hasPlayerWorld(worldOwner) && !worldManager.isWorldMember(player,worldOwner) && !worldManager.isBucketEnabled(worldOwner)) {
            event.setCancelled(true);
        }
    }

    /**
     * 处理玩家倒空桶事件
     * 如果世界对非成员禁用了桶的使用，则取消事件。
     * @param event 玩家倒空桶事件
     */
    @EventHandler
    public void onPlayerBucketEmpty(PlayerBucketEmptyEvent event) {
        Player player = event.getPlayer();
        String worldName = player.getWorld().getName();
        String worldOwner = worldManager.getWorldOwner(worldName);
        if (worldManager.hasPlayerWorld(worldOwner)
                && !worldManager.isWorldMember(player, worldOwner)
                && !worldManager.isBucketEnabled(worldOwner)) {
            event.setCancelled(true);
        }
    }
}