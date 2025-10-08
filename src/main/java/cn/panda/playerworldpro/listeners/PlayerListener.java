package cn.panda.playerworldpro.listeners;

import cn.panda.playerworldpro.PlayerWorldsPro;
import cn.panda.playerworldpro.data.ConfigManager;
import cn.panda.playerworldpro.data.WorldManager;
import cn.panda.playerworldpro.data.ConfigManager.ConfigType;
import org.bukkit.Bukkit;
import org.bukkit.Difficulty;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.Plugin;

public class PlayerListener implements Listener {

    private final PlayerWorldsPro plugin;
    private final ConfigManager configManager;
    private final WorldManager worldManager;

    public PlayerListener(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.worldManager = plugin.getWorldManager();
    }
    /**
     * 玩家加入服务器事件处理器
     * @param event 玩家加入事件
     */
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        String worldName = player.getWorld().getName();
        String worldOwner = worldManager.getWorldOwner(worldName);

        worldManager.handleWorldLoad(worldName);

        // 健壮性增强：确保 worldOwner 有效再进行后续操作，避免在非玩家世界（如主城）时出错
        if (worldOwner != null && worldManager.hasPlayerWorld(worldOwner)) {
            player.setGameMode(GameMode.valueOf(worldManager.getWorldGameMode(worldOwner)));
        }
    }

    /**
     * 玩家退出服务器事件处理器
     * @param event 玩家退出事件
     */
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        plugin.getMainMenuGUI().stopUpdateTask(player.getName());
        String worldName = player.getWorld().getName();
        String worldOwner = worldManager.getWorldOwner(worldName);
        worldManager.handleWorldUnload(player.getWorld(), worldOwner);
    }
    /**
     * 玩家重生事件处理器
     * @param event 玩家重生事件
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        if (plugin.getConfig().getBoolean("Basic.Respawn")) {
            String worldName = player.getWorld().getName();
            String worldOwner = worldManager.getWorldOwner(worldName);
            if (worldManager.hasPlayerWorld(worldOwner)) {
                worldManager.loadOverworld(worldOwner, false);
                // 检查玩家是否被当前世界封禁
                if(plugin.getConfigManager().getPlayerConfig().getStringList("Worlds."+ worldOwner+".Banned").contains(player.getName())){
                    player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Ban.Teleport").replace("&", "§"));
                    // 如果被封禁，则不设置重生点，让其在默认地点（如主城）重生
                    return;
                }
                // 检查世界访问权限
                if (worldManager.getWorldAccess(worldOwner).equals("PRIVATE") && !worldManager.isWorldMember(player,worldOwner)) {
                    player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Access.Only-For-Members").replace("&", "§"));
                    return;
                }
                Location spawnLocation = worldManager.getWorldSpawnLocation(worldOwner);
                // 确保重生点在世界边界内
                if (!isOutsideWorldBorder(spawnLocation)){
                    event.setRespawnLocation(spawnLocation);
                }
            }
        }

    }

    /**
     * 判断坐标是否在世界边界之外
     * @param location 要检查的坐标
     * @return 如果在边界外则为 true，否则为 false
     */
    private boolean isOutsideWorldBorder(Location location) {
        WorldBorder worldBorder = location.getWorld().getWorldBorder();
        double borderSize = worldBorder.getSize() / 2.0D;
        Location borderCenter = worldBorder.getCenter();
        double distanceX = location.getX() - borderCenter.getX();
        double distanceZ = location.getZ() - borderCenter.getZ();
        return (distanceX > borderSize || -distanceX > borderSize || distanceZ > borderSize || -distanceZ > borderSize);
    }

    /**
     * 世界初始化事件处理器
     * @param event 世界初始化事件
     */
    @EventHandler
    public void onWorldInit(org.bukkit.event.world.WorldInitEvent event) {
        World world = event.getWorld();
        String worldOwner = worldManager.getWorldOwner(world.getName());
        if (worldManager.hasPlayerWorld(worldOwner)) {
            world.setKeepSpawnInMemory(plugin.getConfig().getBoolean("Basic.Optimization.Keep-Spawn-In-Memory"));
            world.setDifficulty(Difficulty.valueOf(worldManager.getWorldDifficulty(worldOwner)));
        }
    }

    /**
     * 玩家传送事件处理器（高级别）
     * 逻辑重构：修复了原版错误拦截所有传送的bug，实现了精确的权限控制。
     * @param event 玩家传送事件
     */
    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        World fromWorld = event.getFrom().getWorld();
        World toWorld = event.getTo().getWorld();

        // 1. 保留观战模式（SPECTATE）的限制：禁止在不同所有者的玩家世界间进行观战传送
        if (event.getCause() == PlayerTeleportEvent.TeleportCause.SPECTATE) {
            String fromWorldOwner = worldManager.getWorldOwner(fromWorld.getName());
            String toWorldOwner = worldManager.getWorldOwner(toWorld.getName());
            if (fromWorldOwner != null && toWorldOwner != null && !fromWorldOwner.equals(toWorldOwner)) {
                event.setCancelled(true);
                return;
            }
        }

        // 2. 检查目标世界是否为玩家世界，如果不是则不进行任何处理
        String toWorldOwner = worldManager.getWorldOwner(toWorld.getName());
        if (!worldManager.hasPlayerWorld(toWorldOwner)) {
            return;
        }

        Player player = event.getPlayer();

        // 3. 检查玩家是否被目标世界封禁
        if (worldManager.isPlayerBanned(player, toWorldOwner)) {
            event.setCancelled(true);
            player.sendMessage(configManager.getPluginPrefix() +
                    configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Ban.Teleport").replace("&", "§"));
            // 如果玩家已经在目标世界中（例如通过指令尝试移动），则将其传送回大厅
            if (fromWorld.equals(toWorld)) {
                Bukkit.getScheduler().runTaskLater(plugin,
                        () -> worldManager.teleportPlayerToLobbySpawn(player, false), 1L);
            }
            return;
        }

        // 4. 检查世界是否为私有，以及玩家是否是成员
        boolean isPrivate = "PRIVATE".equals(worldManager.getWorldAccess(toWorldOwner));
        if (isPrivate && !worldManager.isWorldMember(player, toWorldOwner)) {
            event.setCancelled(true);
            player.sendMessage(configManager.getPluginPrefix() +
                    configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Access.Only-For-Members").replace("&", "§"));
            if (fromWorld.equals(toWorld)) {
                Bukkit.getScheduler().runTaskLater(plugin,
                        () -> worldManager.teleportPlayerToLobbySpawn(player, false), 1L);
            }
            return;
        }

        // 5. 如果通过以上所有检查，则允许传送
    }

    /**
     * 玩家通过传送门事件处理器
     * @param event 玩家传送门事件
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerPortal(PlayerPortalEvent event) {
        if (plugin.getConfig().getBoolean("Basic.Portals")) {
            Player player = event.getPlayer();
            String worldName = player.getWorld().getName();
            String worldOwner = worldManager.getWorldOwner(worldName);
            if (worldManager.hasPlayerWorld(worldOwner)) {
                if (event.getCause() == PlayerTeleportEvent.TeleportCause.NETHER_PORTAL) {
                    if (worldName.endsWith("_nether")) {
                        // 从地狱返回主世界
                        worldManager.handlePlayerNetherPortalEvent(event);
                    } else {
                        // 从主世界进入地狱
                        worldManager.handlePlayerWorldNetherPortalEvent(worldOwner, player,event);
                    }
                } else if (event.getCause() == PlayerTeleportEvent.TeleportCause.END_PORTAL) {
                    event.setCancelled(true);
                    if(worldName.endsWith("_the_end")){
                        // 从末地返回主世界
                        worldManager.teleportPlayerToEndWorld(player, worldOwner, false);
                    }else{
                        // 从主世界进入末地
                        worldManager.teleportPlayerToEndWorld(worldOwner, player);
                    }
                }
            }
        }
    }
    /**
     * 玩家切换世界事件处理器
     * @param event 玩家切换世界事件
     */
    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();
        World toWorld = player.getWorld();
        String toWorldOwner = worldManager.getWorldOwner(toWorld.getName());
        World fromWorld = event.getFrom();
        String fromWorldOwner = worldManager.getWorldOwner(fromWorld.getName());
        worldManager.handleWorldLoad(toWorld.getName());

        // 处理玩家进出世界的广播消息
        if(plugin.getConfig().getBoolean("JoinAndLeaveMSG.Enabled")){
            if(plugin.getConfig().getBoolean("JoinAndLeaveMSG.Bypass") &&  player.hasPermission("PlayerWorldsPro.bypass.JoinAndLeaveMSG"))
                return;
            // 进入新的玩家世界
            if (toWorldOwner != null && !toWorldOwner.equals(fromWorldOwner)) {
                for (String worldName : worldManager.getWorldFamilyNames(toWorldOwner)) {
                    World world = Bukkit.getWorld(worldName);
                    if(world != null){
                        for (Player onlinePlayer : world.getPlayers()) {
                            if (!onlinePlayer.equals(player)) {
                                onlinePlayer.sendMessage(configManager.getMessage(ConfigType.MESSAGES).getString("JoinAndLeaveMSG.Join").replace("&", "§").replace("%player%", player.getName()));
                            }
                        }
                    }
                }
            }
            // 离开旧的玩家世界
            if (fromWorldOwner != null && !fromWorldOwner.equals(toWorldOwner)) {
                for (String worldName : worldManager.getWorldFamilyNames(fromWorldOwner)) {
                    World world = Bukkit.getWorld(worldName);
                    if (world != null) {
                        for (Player onlinePlayer : world.getPlayers()) {
                            onlinePlayer.sendMessage(configManager.getMessage(ConfigType.MESSAGES).getString("JoinAndLeaveMSG.Leave").replace("&", "§").replace("%player%", player.getName()));
                        }
                    }
                }
            }

        }
        // 设置玩家在新世界的游戏模式
        if(toWorldOwner != null){
            player.setGameMode(GameMode.valueOf(worldManager.getWorldGameMode(toWorldOwner)));
        }
        // 处理旧世界的卸载任务
        worldManager.handleWorldUnload(fromWorld, fromWorldOwner);
    }
}