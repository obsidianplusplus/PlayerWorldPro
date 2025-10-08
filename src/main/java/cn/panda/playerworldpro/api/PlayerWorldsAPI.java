package cn.panda.playerworldpro.api;

import cn.panda.playerworldpro.PlayerWorldsPro;
import org.bukkit.entity.Player;

public class PlayerWorldsAPI {

    private static PlayerWorldsPro plugin;

    public PlayerWorldsAPI(PlayerWorldsPro plugin) {
        PlayerWorldsAPI.plugin = plugin;
    }

    // 检查玩家是否拥有自己的世界
    public static boolean hasPlayerWorld(String playerName) {
        return plugin.getWorldManager().hasPlayerWorld(playerName);
    }

    // 获取玩家世界的所有者
    public static String getPlayerWorldOwner(String playerName) {
        return plugin.getWorldManager().getWorldOwner(playerName);
    }
    // 加载玩家世界
    public static void loadPlayerWorld(String playerName) {
        String worldOwner = plugin.getWorldManager().getWorldOwner(playerName);
        if (plugin.getWorldManager().hasPlayerWorld(worldOwner)) {
            String baseWorldName = plugin.getWorldManager().getBaseWorldName(worldOwner);
            if (playerName.endsWith("_nether")) {
                plugin.getWorldManager().loadNetherWorld(worldOwner, baseWorldName + "_nether", true);
            } else if (playerName.endsWith("_the_end")) {
                plugin.getWorldManager().loadEndWorld(worldOwner, baseWorldName + "_the_end", true);
            } else {
                plugin.getWorldManager().loadOverworld(worldOwner, false);
            }
        }
    }

    // 检查玩家是否是指定世界成员
    public static boolean isMember(Player player, String playerName) {
        return plugin.getWorldManager().isWorldMember(player, playerName);
    }

    // 获取是否启用过期时间
    public static boolean isExpirationEnabled() {
        return  plugin.getWorldManager().isExpirationEnabled();
    }
    // 获取世界是否启用天气循环
    public static boolean isWeatherCycle(String playerName) {
        return plugin.getWorldManager().isWeatherCycleEnabled(playerName);
    }
    // 获取世界难度
    public static String getDifficulty(String playerName) {
        return plugin.getWorldManager().getWorldDifficulty(playerName);
    }
    // 获取是否启用方块破坏
    public static boolean isBlockBreaking(String playerName) {
        return plugin.getWorldManager().isBlockBreakingEnabled(playerName);
    }
    // 获取是否启用方块放置
    public static boolean isBlockPlacing(String playerName) {
        return plugin.getWorldManager().isBlockPlacingEnabled(playerName);
    }
    // 获取是否启用玩家PvP
    public static boolean isPvP(String playerName) {
        return plugin.getWorldManager().isPvPEnabled(playerName);
    }
    // 获取世界游戏模式
    public static String getGameMode(String playerName) {
        return plugin.getWorldManager().getWorldGameMode(playerName);
    }
    // 获取是否允许拾取物品
    public static boolean isItemPickup(String playerName) {
        return plugin.getWorldManager().isItemPickupEnabled(playerName);
    }
    // 获取是否允许丢弃物品
    public static boolean isDropItem(String playerName) {
        return plugin.getWorldManager().isDropItemEnabled(playerName);
    }

    // 获取是否允许伤害
    public static boolean isDamage(String playerName) {
        return plugin.getWorldManager().isDamageEnabled(playerName);
    }

    // 获取是否允许饥饿
    public static boolean isHunger(String playerName) {
        return plugin.getWorldManager().isHungerEnabled(playerName);
    }
    // 获取世界访问类型
    public static String getAccess(String playerName) {
        return plugin.getWorldManager().getWorldAccess(playerName);
    }
    // 获取世界过期时间
    public static Long getExpiration(String playerName) {
        return plugin.getWorldManager().getExpiration(playerName);
    }
    // 获取世界过期时间文本
    public static String getExpirationDate(String playerName) {
        return plugin.getWorldManager().getExpirationDate(playerName);
    }
    // 删除玩家世界
    public static void deletePlayerWorld(String playerName) {
        plugin.getWorldManager().deletePlayerWorld(null, playerName);
    }
}