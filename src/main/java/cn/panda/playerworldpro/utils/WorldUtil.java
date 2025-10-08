package cn.panda.playerworldpro.utils;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

public class WorldUtil {

    /**
     * 处理玩家通过传送门的事件，确保传送门能够被创建和使用。
     * @param event 玩家传送门事件
     */
    public void handlePortalEvent(PlayerPortalEvent event) {
        event.useTravelAgent(true);
        event.getPortalTravelAgent().setCanCreatePortal(true);
    }

    /**
     * 设置指定世界的出生点坐标。
     * @param world 目标世界
     * @param location 出生点位置
     */
    public void setWorldSpawn(World world, Location location) {
        world.setSpawnLocation((int) location.getX(), (int) location.getY(), (int) location.getZ());
    }


    /**
     * 传送玩家到指定位置
     * 反混淆重构：原方法名为 a(...)，现已重命名为 teleportPlayer(...) 以提高代码可读性。
     *
     * @param player 待传送的玩家
     * @param location 目标位置
     * @param createPlatform 如果目标位置下方是空气，是否在其下方创建一个石质平台
     */
    public void teleportPlayer(Player player, Location location, boolean createPlatform) {
        if (createPlatform) {
            // 检查下方方块是否为空气，如果是则创建一个平台
            if (location.getBlock().getRelative(BlockFace.DOWN).getType() == Material.AIR) {
                location.getBlock().getRelative(BlockFace.DOWN).setType(Material.STONE);
            }
        }
        player.teleport(location, PlayerTeleportEvent.TeleportCause.PLUGIN);
    }

}