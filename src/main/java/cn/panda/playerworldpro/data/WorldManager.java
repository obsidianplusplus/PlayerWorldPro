package cn.panda.playerworldpro.data;

import cn.panda.playerworldpro.PlayerWorldsPro;
import cn.panda.playerworldpro.utils.WorldUtil;
import net.milkbowl.vault.economy.Economy;
import org.apache.commons.io.FileUtils;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class WorldManager {

    private final PlayerWorldsPro plugin;
    private final WorldUtil worldUtil;
    private Boolean useOldMethods;
    private final HashMap<String, Long> creationCooldowns = new HashMap<>();
    private final ConfigManager configManager;
    private final HashMap<String, BukkitTask> unloadTasks = new HashMap<>();
    private final Set<String> weatherChangingOwners = ConcurrentHashMap.newKeySet();
    private static Economy econ = null;

    /**
     * WorldManager 构造函数
     * @param plugin PlayerWorldsPro 插件主类的实例
     */
    public WorldManager(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        this.worldUtil = new WorldUtil();
        this.configManager = plugin.getConfigManager();
        checkMethods();
        if (isExpirationEnabled()) {
            setupEconomy();
        }
    }

    /**
     * 设置 Vault 经济插件的钩子
     * @return 是否成功设置
     */
    private boolean setupEconomy() {
        if (plugin.getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = plugin.getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        econ = rsp.getProvider();
        return econ != null;
    }


    public PlayerWorldsPro getPlugin() {
        return plugin;
    }

    /**
     * 获取世界名称前缀
     * @return 世界前缀字符串
     */
    public String getWorldPrefix() {
        String prefix = plugin.getConfig().getString("Basic.World-Prefix");
        if (prefix == null || prefix.isEmpty()) {
            prefix = plugin.getConfig().getString("Worlds.Prefix");
        }
        return (prefix == null || prefix.isEmpty()) ? "pwp_" : prefix;
    }

    /**
     * 根据所有者名称获取基础世界名 (主世界)
     * @param owner 所有者名称
     * @return 基础世界名
     */
    public String getBaseWorldName(String owner) {
        return getWorldPrefix() + owner;
    }

    /**
     * 获取玩家世界家族的所有世界名称 (主世界, 地狱, 末地)
     * @param owner 所有者名称
     * @return 包含所有相关世界名的列表
     */
    public List<String> getWorldFamilyNames(String owner) {
        ArrayList<String> worldNames = new ArrayList<>();
        String baseName = getBaseWorldName(owner);
        worldNames.add(baseName);

        if (plugin.getConfig().getBoolean("Basic.Portals")) {
            worldNames.add(baseName + "_nether");
            worldNames.add(baseName + "_the_end");
        }
        return worldNames;
    }

    /**
     * 获取在指定玩家世界家族中的在线玩家数量
     * @param owner 世界所有者
     * @return 在线玩家数量
     */
    public int getOnlineCountInWorldFamily(String owner) {
        int count = 0;
        boolean usePlayerCountBypass = plugin.getConfig().getBoolean("Permissions.Player-Count");

        for (String worldName : getWorldFamilyNames(owner)) {
            World world = Bukkit.getWorld(worldName);
            if (world == null) {
                continue;
            }
            for (Player player : world.getPlayers()) {
                if (usePlayerCountBypass && player.hasPermission("PlayerWorldsPro.bypass.PlayerCount") && player.getGameMode() == GameMode.SPECTATOR) {
                    continue;
                }
                count++;
            }
        }
        return count;
    }

    /**
     * 检查指定所有者的世界是否启用了日夜更替。
     * @param owner 世界所有者名称
     * @return 如果启用则返回 true，默认也为 true。
     */
    public boolean isDaylightCycleEnabled(String owner) {
        return configManager.getPlayerConfig().getBoolean("Worlds." + owner + ".DaylightCycle", true);
    }

    /**
     * 设置指定所有者世界的日夜更替状态，并将其持久化。
     * @param owner 世界所有者名称
     * @param enabled 是否启用
     */
    public void setDaylightCycle(String owner, boolean enabled) {
        configManager.getPlayerConfig().set("Worlds." + owner + ".DaylightCycle", enabled);
        configManager.savePlayerConfig();

        World world = Bukkit.getWorld(getBaseWorldName(owner));
        if (world != null) {
            world.setGameRuleValue("doDaylightCycle", Boolean.toString(enabled));
        }
    }

    /**
     * 检查服务端版本以确定使用何种API方法
     */
    private void checkMethods() {
        try {
            World.class.getMethod("setSpawnLocation", int.class, int.class, int.class);
            this.useOldMethods = false;
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            this.useOldMethods = true;
        }
    }

    public enum WorldType {
        NORMAL, FLAT, EMPTY, CUSTOM
    }

    /**
     * 在插件启动时加载所有已配置的玩家世界
     */
    public void loadPlayerWorlds() {
        if (configManager.getPlayerConfig().contains("Worlds") && plugin.getConfig().getBoolean("Basic.Load-On-Startup")) {
            boolean usePortals = plugin.getConfig().getBoolean("Basic.Portals");

            Bukkit.getConsoleSender().sendMessage(configManager.getPluginPrefix() + "§eLoading player worlds...");
            for (String worldOwner : configManager.getPlayerConfig().getConfigurationSection("Worlds").getKeys(false)) {
                loadOverworld(worldOwner, false);

                if (usePortals) {
                    String baseWorldName = getBaseWorldName(worldOwner);
                    loadNetherWorld(worldOwner, baseWorldName + "_nether", true);
                    loadEndWorld(worldOwner, baseWorldName + "_the_end", true);
                }
                Bukkit.getConsoleSender().sendMessage(configManager.getPluginPrefix() + "§aPlayer world of player " + worldOwner + " has been successfully loaded!");
            }
        }
    }

    /**
     * 处理从地狱传送门返回主世界的事件
     * @param event 玩家传送门事件
     */
    public void handlePlayerNetherPortalEvent(PlayerPortalEvent event) {
        String worldName = event.getPlayer().getWorld().getName();
        String overworldName = worldName.replace("_nether", "");
        loadOverworld(getWorldOwner(overworldName), false);
        Location to = new Location(Bukkit.getWorld(overworldName), event.getFrom().getBlockX() * 8.0D, event.getFrom().getBlockY(), event.getFrom().getBlockZ() * 8.0D);
        handlePortalEvent(event);
        event.setTo(to);
    }

    /**
     * 处理从玩家主世界通过地狱门传送的事件
     * @param worldOwner 世界所有者
     * @param player 玩家
     * @param event 玩家传送门事件
     */
    public void handlePlayerWorldNetherPortalEvent(String worldOwner, Player player, PlayerPortalEvent event) {
        teleportPlayerToNetherWorld(worldOwner, player, event);
    }

    private void teleportPlayerToNetherWorld(String worldOwner, Player player, PlayerPortalEvent event){
        String netherWorldName = getBaseWorldName(worldOwner) + "_nether";
        loadNetherWorld(worldOwner,netherWorldName ,false);
        Location to = new Location(Bukkit.getWorld(netherWorldName), event.getFrom().getBlockX() / 8.0D, event.getFrom().getBlockY(), event.getFrom().getBlockZ() / 8.0D);
        handlePortalEvent(event);
        event.setTo(to);
    }

    private void handlePortalEvent(PlayerPortalEvent event) {
        event.getPortalTravelAgent().setCanCreatePortal(true);
        event.useTravelAgent(true);
    }

    public void loadNetherWorld(String worldOwner, String worldName, boolean loadIfNotExist) {
        if (Bukkit.getWorld(worldName) == null) {
            boolean worldExists = (new File(Bukkit.getWorldContainer(), worldName)).exists();
            if (loadIfNotExist && !worldExists)
                return;
            if (!worldExists)
                createNetherWorld(worldOwner, worldName);
            Bukkit.createWorld((new WorldCreator(worldName)).environment(World.Environment.NETHER));
        }
    }

    private void createNetherWorld(String worldOwner, String worldName) {
        if (plugin.getConfig().getBoolean("Commands.Create.Nether.Enabled")) {
            for (String command : plugin.getConfig().getStringList("Commands.Create.Nether.List")) {
                command = command.replace("%owner%", worldOwner).replace("%world%", worldName);
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
            }
        }
    }

    public void loadEndWorld(String worldOwner, String worldName, boolean loadIfNotExist) {
        if (Bukkit.getWorld(worldName) == null) {
            boolean worldExists = (new File(Bukkit.getWorldContainer(), worldName)).exists();
            if (loadIfNotExist && !worldExists)
                return;
            if (!worldExists)
                createEndWorld(worldOwner, worldName);
            Bukkit.createWorld((new WorldCreator(worldName)).environment(World.Environment.THE_END));
        }
    }

    private void createEndWorld(String worldOwner, String worldName) {
        if (plugin.getConfig().getBoolean("Commands.Create.End.Enabled")) {
            for (String command : plugin.getConfig().getStringList("Commands.Create.End.List")) {
                command = command.replace("%owner%", worldOwner).replace("%world%", worldName);
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
            }
        }
    }

    public void teleportPlayerToEndWorld(Player player, String worldOwner, boolean createPlatform) {
        String baseWorldName = getBaseWorldName(worldOwner);
        loadOverworld(worldOwner, false);
        worldUtil.teleportPlayer(player, getWorldSpawnLocation(worldOwner), createPlatform);
    }

    public void teleportPlayerToEndWorld(String worldOwner, Player player) {
        String endWorldName = getBaseWorldName(worldOwner) + "_the_end";
        loadEndWorld(worldOwner,endWorldName,false);
        Location location = new Location(Bukkit.getWorld(endWorldName), 100.0D, 50.0D, 0.0D);
        Block block = location.getBlock();
        for (int i = block.getX() - 2; i <= block.getX() + 2; i++) {
            for (int j = block.getZ() - 2; j <= block.getZ() + 2; j++) {
                Block block1 = location.getWorld().getBlockAt(i, block.getY() - 1, j);
                if (block1.getType() != Material.OBSIDIAN) {
                    block1.setType(Material.OBSIDIAN);
                }
                for (byte b1 = 1; b1 <= 3; b1++) {
                    Block block2 = block1.getRelative(BlockFace.UP, b1);
                    if (block2.getType() != Material.AIR) {
                        block2.setType(Material.AIR);
                    }
                }
            }
        }
        worldUtil.teleportPlayer(player,location,false);
    }

    public void loadOverworld(String worldOwner,boolean setSpawn) {
        String worldName = getBaseWorldName(worldOwner);
        if(Bukkit.getWorld(worldName) == null){
            WorldCreator worldCreator = null;
            WorldType worldType = WorldType.valueOf(configManager.getPlayerConfig().getString("Worlds." + worldOwner + ".Type"));
            switch (worldType) {
                case NORMAL:
                    worldCreator = new WorldCreator(worldName).environment(World.Environment.NORMAL).type(org.bukkit.WorldType.NORMAL);
                    break;
                case FLAT:
                    worldCreator = new WorldCreator(worldName).environment(World.Environment.NORMAL).type(org.bukkit.WorldType.FLAT);
                    break;
                case EMPTY:
                    worldCreator = new WorldCreator(worldName).environment(World.Environment.NORMAL).generator(new EmptyGenerator());
                    break;
                case CUSTOM:
                    String generator = configManager.getPlayerConfig().getString("Worlds." + worldOwner + ".Generator");
                    worldCreator = new WorldCreator(worldName).environment(World.Environment.NORMAL).generator(generator);
                    break;
            }
            if(worldCreator != null){
                World world = Bukkit.createWorld(worldCreator);
                if (setSpawn && world != null) {
                    world.getBlockAt(world.getSpawnLocation()).setType(Material.BEDROCK);
                }
            }
        }
    }

    /**
     * 核心功能：创建玩家世界
     * @param player 玩家
     * @param worldType 世界类型
     * @param mapName 预设地图名 (可为null)
     * @param generatorName 自定义生成器名 (可为null)
     * @param length 过期天数 (可为null)
     * @param price 价格 (可为null)
     * @param isClaim 是否为免费领取
     */
    public void createPlayerWorld(Player player, WorldType worldType, String mapName, String generatorName, Integer length, Integer price, boolean isClaim) {
        String playerName = player.getName();
        if (hasPlayerWorld(playerName)) {
            player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigManager.ConfigType.MESSAGES).getString("Messages.Already-Have").replace("&", "§"));
            return;
        }

        if (price != null && price > 0 && econ != null) {
            if (econ.getBalance(player) < price) {
                player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigManager.ConfigType.MESSAGES).getString("Messages.Not-Enough-Money").replace("&", "§"));
                return;
            }
            econ.withdrawPlayer(player, price);
            player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigManager.ConfigType.MESSAGES).getString("Messages.Money-Charged").replace("&", "§").replace("%price%", String.valueOf(price)));
        }

        if (isClaim) {
            configManager.getPlayerConfig().set("Claim." + playerName, true);
        }

        String worldName = getBaseWorldName(playerName);
        configManager.getPlayerConfig().set("Worlds." + playerName + ".Type", worldType.name());

        if (mapName != null) {
            File mapDir = new File(plugin.getDataFolder() + "/Pre-built Maps/" + mapName);
            if (mapDir.exists()) {
                try {
                    FileUtils.copyDirectory(mapDir, new File(Bukkit.getWorldContainer(), worldName));
                } catch (IOException e) {
                    e.printStackTrace();
                    player.sendMessage(configManager.getPluginPrefix() + "§cAn error occurred while copying map data.");
                    return;
                }
            }
        } else if (generatorName != null) {
            configManager.getPlayerConfig().set("Worlds." + playerName + ".Generator", generatorName);
        }

        if (length != null && length > 0) {
            long expirationTime = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(length);
            configManager.getPlayerConfig().set("Worlds." + playerName + ".Expiration", expirationTime);
        }

        configManager.savePlayerConfig();
        loadOverworld(playerName, true);
        player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigManager.ConfigType.MESSAGES).getString("Messages.World-Created").replace("&", "§"));
        teleportPlayerToWorld(player, playerName, true);
    }

    /**
     * 设置大厅传送点，并将其保存到主配置文件 config.yml 中。
     * @param location 大厅的位置
     */
    public void setLobbySpawn(Location location) {
        String worldName = location.getWorld().getName();
        double x = location.getX();
        double y = location.getY();
        double z = location.getZ();
        float yaw = location.getYaw();
        float pitch = location.getPitch();

        String locationString = worldName + ";" + x + ";" + y + ";" + z + ";" + yaw + ";" + pitch;
        plugin.getConfig().set("Lobby.Spawn", locationString);
        plugin.saveConfig();
    }

    // --- NMS 反射工具 ---
    private void flushNmsIOAndCloseRegionFiles_1_12() {
        try {
            // 等待文件IO线程: FileIOThread.a().b();
            Class<?> fioClass = Class.forName("net.minecraft.server.v1_12_R1.FileIOThread");
            Object fio = fioClass.getMethod("a").invoke(null); // static a(): getInstance
            fioClass.getMethod("b").invoke(fio);               // instance b(): waitForFinish

            // 清理 RegionFileCache: RegionFileCache.a();
            Class<?> rfc = Class.forName("net.minecraft.server.v1_12_R1.RegionFileCache");
            rfc.getMethod("a").invoke(null);                   // static a(): clearCache
        } catch (Throwable t) {
            plugin.getLogger().warning("[PlayerWorldPro] NMS flush/close failed (1.12), continue anyway: " + t.getMessage());
        }
    }

    /**
     * 删除玩家世界（主世界、下界、末地）的健壮实现。
     * @param sender 执行此操作的命令发送者
     * @param worldOwner 世界的所有者名称
     */
    public void deletePlayerWorld(CommandSender sender, String worldOwner) {
        if (!hasPlayerWorld(worldOwner)) {
            if (sender != null) {
                sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigManager.ConfigType.MESSAGES).getString("Messages.Doesnt-Have").replace("&", "§").replace("%player%", worldOwner));
            }
            return;
        }

        // --- 步骤 1: 主线程准备和卸载 ---
        Bukkit.getScheduler().runTask(plugin, () -> {
            String baseName = getBaseWorldName(worldOwner);
            World over = Bukkit.getWorld(baseName);
            World nether = Bukkit.getWorld(baseName + "_nether");
            World theEnd = Bukkit.getWorld(baseName + "_the_end");
            World[] worlds = new World[]{over, nether, theEnd};

            // 1a. 将所有玩家传送走
            for (World w : worlds) {
                if (w == null) continue;
                for (Player p : new ArrayList<>(w.getPlayers())) {
                    teleportPlayerToLobbySpawn(p, false);
                }
            }

            // 给予传送 1 tick 的时间完成
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                // 1b. 保存并卸载世界
                boolean unloadOk = true;
                // 倒序卸载：末地 -> 下界 -> 主世界
                for (World w : new World[]{theEnd, nether, over}) {
                    if (w == null) continue;

                    // 确保已没有玩家
                    if (!w.getPlayers().isEmpty()) {
                        plugin.getLogger().warning("[PlayerWorldPro] Could not evacuate all players from " + w.getName() + ". Aborting delete.");
                        unloadOk = false;
                        break;
                    }

                    w.setAutoSave(false);
                    w.save();

                    for (Chunk c : w.getLoadedChunks()) {
                        w.unloadChunk(c.getX(), c.getZ());
                    }

                    if (!Bukkit.unloadWorld(w, false)) {
                        plugin.getLogger().warning("[PlayerWorldPro] Failed to unload world '" + w.getName() + "'. Deletion aborted.");
                        unloadOk = false;
                        break;
                    }
                }

                if (!unloadOk) {
                    if (sender != null) {
                        sender.sendMessage(configManager.getPluginPrefix() + "§c无法卸载世界，删除操作中止。请检查控制台。");
                    }
                    return;
                }

                // 1c. 卸载成功后，清理NMS底层IO和缓存
                flushNmsIOAndCloseRegionFiles_1_12();

                // 1d. (可选) 给Windows系统更多时间释放文件句柄
                try {
                    System.gc();
                    Thread.sleep(100);
                } catch (InterruptedException ignored) {}

                // --- 步骤 2: 异步删除文件 ---
                Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
                    boolean allFilesDeleted = true;
                    for (String worldName : getWorldFamilyNames(worldOwner)) {
                        try {
                            Path worldFolder = Bukkit.getWorldContainer().toPath().resolve(worldName);
                            if (Files.exists(worldFolder)) {
                                deletePathWithRetries(worldFolder, 10, 200);
                            }
                        } catch (IOException e) {
                            allFilesDeleted = false;
                            plugin.getLogger().severe("Failed to delete directory for world '" + worldName + "'.");
                            e.printStackTrace();
                        }
                    }

                    // --- 步骤 3: 回到主线程更新配置和发送最终消息 ---
                    final boolean deletionSuccessful = allFilesDeleted;
                    Bukkit.getScheduler().runTask(plugin, () -> {
                        if (deletionSuccessful) {
                            configManager.getPlayerConfig().set("Worlds." + worldOwner, null);
                            configManager.savePlayerConfig();
                            if (sender != null) {
                                sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigManager.ConfigType.MESSAGES).getString("Messages.World-Deleted").replace("&", "§"));
                            }
                        } else {
                            if (sender != null) {
                                sender.sendMessage(configManager.getPluginPrefix() + "§c世界已卸载，但部分文件删除失败。请检查控制台。");
                            }
                        }
                    });
                });
            }, 1L); // 延迟1 tick 执行卸载
        });
    }

    /**
     * 使用 Java NIO 和重试机制来递归删除一个路径（目录或文件）。
     * @param root 要删除的根路径
     * @param maxRetries 最大重试次数
     * @param backoffMillis 每次重试前的等待时间（毫秒）
     * @throws IOException 如果在所有重试后仍然无法删除
     */
    private void deletePathWithRetries(Path root, int maxRetries, long backoffMillis) throws IOException {
        IOException lastException = null;
        long currentBackoff = backoffMillis;
        for (int i = 0; i < maxRetries; i++) {
            try {
                if (!Files.exists(root)) {
                    return; // 路径已不存在，视为成功
                }
                Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
                    @Override
                    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                        Files.delete(file);
                        return FileVisitResult.CONTINUE;
                    }
                    @Override
                    public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                        Files.delete(dir);
                        return FileVisitResult.CONTINUE;
                    }
                });
                return; // 删除成功，直接返回
            } catch (IOException e) {
                lastException = e;
                plugin.getLogger().warning("Deletion attempt " + (i + 1) + "/" + maxRetries + " for '" + root + "' failed ("+e.getMessage()+"). Retrying in " + currentBackoff + "ms...");
                try {
                    System.gc();
                    Thread.sleep(currentBackoff);
                    currentBackoff *= 2; // 指数回退
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        throw new IOException("Failed to delete path '" + root + "' after " + maxRetries + " retries.", lastException);
    }

    public void setWorldSpawn(Player player, String worldOwner) {
        String worldName = getBaseWorldName(worldOwner);
        if(worldName.equals(player.getWorld().getName())){
            Location location = player.getLocation();
            worldUtil.setWorldSpawn(player.getWorld(), location);
            String locationString = location.getWorld().getName() + ";" + location.getX() + ";" + location.getY() + ";" + location.getZ() + ";" + location.getYaw() + ";" + location.getPitch();
            configManager.getPlayerConfig().set("Worlds." + worldOwner + ".Spawn", locationString);
            configManager.savePlayerConfig();
            player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigManager.ConfigType.MESSAGES).getString("Messages.Spawn-Setup").replace("&", "§"));
        } else{
            player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigManager.ConfigType.MESSAGES).getString("Messages.Same-World").replace("&", "§"));
        }
    }

    public Location getWorldSpawnLocation(String worldOwner) {
        if (hasPlayerWorld(worldOwner)) {
            String worldName = getBaseWorldName(worldOwner);
            World world = Bukkit.getWorld(worldName);
            if(world != null){
                if (configManager.getPlayerConfig().contains("Worlds." + worldOwner + ".Spawn")) {
                    String[] parts = configManager.getPlayerConfig().getString("Worlds." + worldOwner + ".Spawn").split(";");
                    return new Location(Bukkit.getWorld(parts[0]), Double.parseDouble(parts[1]), Double.parseDouble(parts[2]), Double.parseDouble(parts[3]), Float.parseFloat(parts[4]), Float.parseFloat(parts[5]));
                }
                Location spawnLocation = world.getSpawnLocation().add(0.5, 0.5, 0.5);
                if (spawnLocation.getBlock().isLiquid() || spawnLocation.getBlock().getRelative(BlockFace.DOWN).isLiquid()) {
                    return world.getHighestBlockAt(spawnLocation).getLocation().add(0.5, 1.5, 0.5);
                }
                return spawnLocation;
            }
        }
        return null;
    }

    public String getWorldOwner(String worldName) {
        if(worldName == null) return null;
        String prefix = getWorldPrefix();
        if (worldName.startsWith(prefix)) {
            String potentialOwner = worldName.substring(prefix.length());
            if (potentialOwner.endsWith("_nether")) {
                return potentialOwner.substring(0, potentialOwner.length() - "_nether".length());
            } else if (potentialOwner.endsWith("_the_end")) {
                return potentialOwner.substring(0, potentialOwner.length() - "_the_end".length());
            }
            return potentialOwner;
        }
        return null;
    }

    public boolean hasPlayerWorld(String playerName) {
        return playerName != null && configManager.getPlayerConfig().contains("Worlds." + playerName);
    }

    public boolean isPlayerBanned(Player player, String worldOwner) {
        return configManager.getPlayerConfig().getStringList("Worlds." + worldOwner + ".Banned").contains(player.getName());
    }

    public boolean isWorldMember(Player player, String worldOwner) {
        if (player.getName().equalsIgnoreCase(worldOwner)) return true;
        return configManager.getPlayerConfig().getStringList("Worlds." + worldOwner + ".Members").contains(player.getName());
    }

    public boolean isExpirationEnabled() {
        return plugin.getConfig().getBoolean("Expiration.Enabled") && Bukkit.getPluginManager().isPluginEnabled("Vault");
    }

    public boolean isWeatherCycleEnabled(String owner) {
        return configManager.getPlayerConfig().getBoolean("Worlds." + owner + ".WeatherCycle", true);
    }

    public void markWeatherChanging(String owner) { if (owner != null) weatherChangingOwners.add(owner); }
    public void unmarkWeatherChanging(String owner) { if (owner != null) weatherChangingOwners.remove(owner); }
    public boolean isWeatherChanging(String owner) { return owner != null && weatherChangingOwners.contains(owner); }
    public Set<String> getWeatherChangingOwners() { return Collections.unmodifiableSet(weatherChangingOwners); }

    public String getWorldDifficulty(String playerName) { return configManager.getPlayerConfig().getString("Worlds." + playerName + ".Difficulty", "NORMAL"); }
    public boolean isBlockBreakingEnabled(String playerName) { return configManager.getPlayerConfig().getBoolean("Worlds." + playerName + ".Block-Breaking", true); }
    public boolean isBlockPlacingEnabled(String playerName) { return configManager.getPlayerConfig().getBoolean("Worlds." + playerName + ".Block-Placing", true); }
    public boolean isPvPEnabled(String playerName) { return configManager.getPlayerConfig().getBoolean("Worlds." + playerName + ".PvP", true); }
    public boolean isItemPickupEnabled(String playerName) { return configManager.getPlayerConfig().getBoolean("Worlds." + playerName + ".Item-Pickup", true); }
    public boolean isDropItemEnabled(String playerName) { return configManager.getPlayerConfig().getBoolean("Worlds." + playerName + ".Drop-Item", true); }
    public boolean isDamageEnabled(String playerName) { return configManager.getPlayerConfig().getBoolean("Worlds." + playerName + ".Player-Damage", true); }
    public boolean isHungerEnabled(String playerName) { return configManager.getPlayerConfig().getBoolean("Worlds." + playerName + ".Hunger", true); }
    public boolean isBucketEnabled(String owner) { return configManager.getPlayerConfig().getBoolean("Worlds." + owner + ".Bucket", true); }
    public String getWorldGameMode(String playerName) { return configManager.getPlayerConfig().getString("Worlds." + playerName + ".GameMode", "SURVIVAL"); }
    public String getWorldAccess(String playerName) { return configManager.getPlayerConfig().getString("Worlds." + playerName + ".Access", "PUBLIC"); }
    public Long getExpiration(String playerName) { return configManager.getPlayerConfig().getLong("Worlds." + playerName + ".Expiration", 0L); }

    public String getExpirationDate(String playerName) {
        Long time = getExpiration(playerName);
        if (time > 0L) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(plugin.getConfig().getString("Expiration.Format", "yyyy-MM-dd HH:mm:ss"));
                return sdf.format(new Date(time));
            } catch (IllegalArgumentException e) { return "Error - Invalid Date Format"; }
        }
        return "-";
    }

    public void setWeatherCycle(String playerName, boolean enable) {
        configManager.getPlayerConfig().set("Worlds." + playerName + ".WeatherCycle", enable);
        configManager.savePlayerConfig();
    }

    public void setWorldWeather(Player executor, String owner, boolean thunder, boolean storm) {
        for (String worldName : getWorldFamilyNames(owner)) {
            World world = Bukkit.getWorld(worldName);
            if (world != null) {
                world.setStorm(storm);
                world.setThundering(thunder);
                if (!storm && !thunder) {
                    world.setWeatherDuration(1);
                }
            }
        }
    }

    /**
     * 设置指定世界的时间
     * @param worldName 世界名称
     * @param time 时间 (ticks)
     */
    public void setWorldTime(String worldName, long time) {
        World world = Bukkit.getWorld(worldName);
        if (world != null) {
            world.setTime(time);
        }
    }


    /**
     * 将玩家踢出当前世界
     * @param player 执行者
     * @param targetName 目标玩家名
     */
    public void kickPlayer(Player player, String targetName) {
        String worldOwner =  plugin.getMainMenuGUI().getWorldSettingsData().get(player.getName());
        Player target = Bukkit.getPlayerExact(targetName);
        if (target != null && target.isOnline()) {
            String targetWorldOwner = getWorldOwner(target.getWorld().getName());
            if (worldOwner != null && worldOwner.equals(targetWorldOwner)) {
                if (configManager.isLobbyConfigured()) {
                    teleportPlayerToLobbySpawn(target, true);
                    target.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigManager.ConfigType.MESSAGES).getString("Messages.Kick.Kicked").replace("&", "§"));
                } else {
                    target.kickPlayer(configManager.getPluginPrefix() + configManager.getMessage(ConfigManager.ConfigType.MESSAGES).getString("Messages.Lobby-Is-Not-Configured").replace("&", "§"));
                }
            }
        }
        player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigManager.ConfigType.MESSAGES).getString("Messages.Kick.Player").replace("&", "§").replace("%player%", targetName));
    }


    public void unbanPlayer(Player player, String worldOwner, String targetName) {
        List<String> bannedPlayers = configManager.getPlayerConfig().getStringList("Worlds." + worldOwner + ".Banned");
        if (bannedPlayers.remove(targetName)) {
            configManager.getPlayerConfig().set("Worlds." + worldOwner + ".Banned", bannedPlayers);
            configManager.savePlayerConfig();
            player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigManager.ConfigType.MESSAGES).getString("Messages.Ban.Unban-Player").replace("&", "§").replace("%player%", targetName));
        }
    }

    public void startCheckWorldsExpirationTask() {
        if (!isExpirationEnabled()) return;
        Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, () -> {
            if (configManager.getPlayerConfig().contains("Worlds")) {
                for (String worldOwner : configManager.getPlayerConfig().getConfigurationSection("Worlds").getKeys(false)) {
                    if (getExpiration(worldOwner) < System.currentTimeMillis()) {
                        Bukkit.getScheduler().runTask(plugin, () -> deletePlayerWorld(null, worldOwner));
                    }
                }
            }
        }, 60L, 1200L);
    }

    public void cancelTasks() { unloadTasks.values().forEach(BukkitTask::cancel); unloadTasks.clear(); }
    public int getTotalWorlds() { return configManager.getPlayerConfig().contains("Worlds") ? configManager.getPlayerConfig().getConfigurationSection("Worlds").getKeys(false).size() : 0; }
    public int getOnlinePlayersInWorlds() { return (int) Bukkit.getOnlinePlayers().stream().filter(p -> getWorldOwner(p.getWorld().getName()) != null).count(); }

    public void teleportPlayerToLobbySpawn(Player player, boolean showMessage) {
        Location lobby = configManager.getLobbySpawn();
        if (lobby != null) {
            player.teleport(lobby);
            if (showMessage) player.sendMessage(configManager.getPluginPrefix() + "You have been teleported to the lobby.");
        } else {
            player.kickPlayer("Lobby is not set!");
        }
    }

    public void banPlayer(Player executor, String targetName) {
        String worldOwner = plugin.getMainMenuGUI().getWorldSettingsData().get(executor.getName());
        List<String> banned = configManager.getPlayerConfig().getStringList("Worlds." + worldOwner + ".Banned");
        if (!banned.contains(targetName)) {
            banned.add(targetName);
            configManager.getPlayerConfig().set("Worlds." + worldOwner + ".Banned", banned);
            configManager.savePlayerConfig();
        }
        executor.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigManager.ConfigType.MESSAGES).getString("Messages.Ban.Player").replace("&", "§").replace("%player%", targetName));

        Player target = Bukkit.getPlayer(targetName);
        if (target != null && target.isOnline() && worldOwner.equals(getWorldOwner(target.getWorld().getName()))) {
            teleportPlayerToLobbySpawn(target, true);
        }
    }

    public void setFlyMode(Player player, String worldOwner, InventoryClickEvent event) {
        boolean currentFly = configManager.getPlayerConfig().getBoolean("Worlds." + worldOwner + ".Fly", false);
        boolean newFly = !currentFly;
        configManager.getPlayerConfig().set("Worlds." + worldOwner + ".Fly", newFly);
        configManager.savePlayerConfig();

        for (String worldName : getWorldFamilyNames(worldOwner)) {
            World world = Bukkit.getWorld(worldName);
            if (world != null) {
                for (Player p : world.getPlayers()) {
                    p.setAllowFlight(newFly);
                    if (!newFly) {
                        p.setFlying(false);
                    }
                }
            }
        }

        player.sendMessage(configManager.getPluginPrefix() + "Fly mode for your world has been " + (newFly ? "§aenabled" : "§cdisabled") + ".");
        player.closeInventory();
    }

    public void toggleAccess(Player player, String worldOwner, InventoryClickEvent event) {
        String newAccess = getWorldAccess(worldOwner).equals("PUBLIC") ? "PRIVATE" : "PUBLIC";
        configManager.getPlayerConfig().set("Worlds." + worldOwner + ".Access", newAccess);
        configManager.savePlayerConfig();

        ItemStack item = event.getCurrentItem();
        ItemMeta meta = item.getItemMeta();
        List<String> lore = new ArrayList<>();
        String status = configManager.getMessage(ConfigManager.ConfigType.MESSAGES).getString("Variables." + newAccess);
        for (String line : configManager.getMessage(ConfigManager.ConfigType.MESSAGES).getStringList("GUI.Settings.Items.Access.Lore")) {
            lore.add(line.replace("%status%", status).replace("&", "§"));
        }
        meta.setLore(lore);
        item.setItemMeta(meta);

        player.sendMessage(configManager.getPluginPrefix() + "World access set to " + newAccess);
    }

    public void genericToggle(Player player, String worldOwner, InventoryClickEvent event, String node, String displayName) {
        boolean newValue = !configManager.getPlayerConfig().getBoolean("Worlds." + worldOwner + "." + node, true);
        configManager.getPlayerConfig().set("Worlds." + worldOwner + "." + node, newValue);
        configManager.savePlayerConfig();

        ItemStack item = event.getCurrentItem();
        ItemMeta meta = item.getItemMeta();
        List<String> lore = new ArrayList<>(meta.getLore());
        String status = configManager.getMessage(ConfigManager.ConfigType.MESSAGES).getString(newValue ? "Variables.Enabled" : "Variables.Disabled");

        boolean updated = false;
        for (int i = 0; i < lore.size(); i++) {
            if (lore.get(i).contains("§7Status:")) {
                lore.set(i, "§7Status: " + status);
                updated = true;
                break;
            }
        }
        if(updated) {
            meta.setLore(lore);
            item.setItemMeta(meta);
        }

        player.sendMessage(configManager.getPluginPrefix() + displayName + " " + status + "§r.");
    }
    public void toggleBlockBreaking(Player p, String owner, InventoryClickEvent e) { genericToggle(p, owner, e, "Block-Breaking", "Block Breaking"); }
    public void toggleBlockPlacing(Player p, String owner, InventoryClickEvent e) { genericToggle(p, owner, e, "Block-Placing", "Block Placing"); }
    public void togglePvP(Player p, String owner, InventoryClickEvent e) { genericToggle(p, owner, e, "PvP", "PvP"); }
    public void toggleItemPickup(Player p, String owner, InventoryClickEvent e) { genericToggle(p, owner, e, "Item-Pickup", "Item Pickup"); }
    public void toggleDropItem(Player p, String owner, InventoryClickEvent e) { genericToggle(p, owner, e, "Drop-Item", "Item Dropping"); }
    public void togglePlayerDamage(Player p, String owner, InventoryClickEvent e) { genericToggle(p, owner, e, "Player-Damage", "Player Damage"); }
    public void toggleHunger(Player p, String owner, InventoryClickEvent e) { genericToggle(p, owner, e, "Hunger", "Hunger"); }
    public void toggleBucket(Player p, String owner, InventoryClickEvent e) { genericToggle(p, owner, e, "Bucket", "Bucket Usage"); }

    public void setPlayerGameMode(Player target, GameMode mode) {
        target.setGameMode(mode);
    }

    public void setPlayerGameMode(Player executor, String targetName, GameMode mode) {
        Player target = Bukkit.getPlayer(targetName);
        if (target != null && target.isOnline()) {
            target.setGameMode(mode);
            executor.sendMessage(configManager.getPluginPrefix() + "Set " + targetName + "'s gamemode to " + mode.name());
        } else {
            executor.sendMessage(configManager.getPluginPrefix() + "Player not found.");
        }
    }

    public void setWorldDefaultGameMode(String worldOwner, String gameMode) {
        configManager.getPlayerConfig().set("Worlds." + worldOwner + ".GameMode", gameMode.toUpperCase());
        configManager.savePlayerConfig();
    }
    public void setWorldDifficulty(String worldOwner, String worldName, Difficulty difficulty) {
        configManager.getPlayerConfig().set("Worlds." + worldOwner + ".Difficulty", difficulty.name());
        configManager.savePlayerConfig();
        World world = Bukkit.getWorld(worldName);
        if (world != null) world.setDifficulty(difficulty);
    }
    public void removeMember(Player player, String worldOwner, String targetName) {
        List<String> members = configManager.getPlayerConfig().getStringList("Worlds." + worldOwner + ".Members");
        if (members.remove(targetName)) {
            configManager.getPlayerConfig().set("Worlds." + worldOwner + ".Members", members);
            configManager.savePlayerConfig();
            player.sendMessage(configManager.getPluginPrefix() + "Removed " + targetName + " from your world.");
        }
    }

    public void handleWorldLoad(String worldName) {
        BukkitTask task = unloadTasks.remove(worldName);
        if (task != null) task.cancel();
    }

    public void handleWorldUnload(World world, String owner) {
        if (owner == null || world == null) return;
        if (world.getPlayers().isEmpty() && plugin.getConfig().getBoolean("Basic.Optimization.Unload-Worlds")) {
            long delay = plugin.getConfig().getLong("Basic.Optimization.Unload-Delay", 300) * 20;
            unloadTasks.put(world.getName(), Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if(world.getPlayers().isEmpty()) Bukkit.unloadWorld(world, true);
            }, delay));
        }
    }

    public void teleportPlayerToWorld(Player player, String worldOwner, boolean useSpawn) {
        if (!hasPlayerWorld(worldOwner)) {
            player.sendMessage(configManager.getPluginPrefix() + "§cThat player does not have a world.");
            return;
        }
        loadOverworld(worldOwner, false);
        World targetWorld = Bukkit.getWorld(getBaseWorldName(worldOwner));
        if (targetWorld != null) {
            Location loc = useSpawn ? getWorldSpawnLocation(worldOwner) : new Location(targetWorld, player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ(), player.getLocation().getYaw(), player.getLocation().getPitch());
            player.teleport(loc);
        } else {
            player.sendMessage(configManager.getPluginPrefix() + "§cCould not find or load world.");
        }
    }


    public void teleportPlayerToWorldSpawn(Player player, String worldOwner, boolean createPlatform) {
        Location spawn = getWorldSpawnLocation(worldOwner);
        if(spawn != null) {
            worldUtil.teleportPlayer(player, spawn, createPlatform);
        } else {
            player.sendMessage(configManager.getPluginPrefix() + "§cSpawn location not found!");
        }
    }

    public void setWorldBorder(String playerName, int size, CommandSender sender) {
        World world = Bukkit.getWorld(getBaseWorldName(playerName));
        if (world != null) {
            world.getWorldBorder().setSize(size);
        } else {
            if (sender != null) sender.sendMessage(configManager.getPluginPrefix() + "World not loaded.");
        }
    }

    public void setExpiration(CommandSender sender, String playerName, String days, boolean extend) {
        try {
            long daysToAdd = Long.parseLong(days);
            long currentExp = extend ? getExpiration(playerName) : System.currentTimeMillis();
            long newExp = currentExp + TimeUnit.DAYS.toMillis(daysToAdd);
            configManager.getPlayerConfig().set("Worlds." + playerName + ".Expiration", newExp);
            configManager.savePlayerConfig();
            if (sender != null) sender.sendMessage(configManager.getPluginPrefix() + "Expiration updated.");
        } catch (NumberFormatException e) {
            if (sender != null) sender.sendMessage(configManager.getPluginPrefix() + "Invalid number of days.");
        }
    }

    public void extendExpiration(CommandSender sender, String playerName, String daysKey, boolean isPlayer) {
        Player player = isPlayer ? (Player) sender : null;
        String path = "GUI.Extend-Player-World.Items." + daysKey;
        int days = plugin.getConfig().getInt(path + ".Length");
        double price = plugin.getConfig().getDouble(path + ".Price");

        if (isPlayer && econ != null && econ.getBalance(player) < price) {
            player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigManager.ConfigType.MESSAGES).getString("Messages.Not-Enough-Money"));
            return;
        }

        if (isPlayer && econ != null) econ.withdrawPlayer(player, price);

        long currentExp = getExpiration(playerName);
        if (currentExp < System.currentTimeMillis()) currentExp = System.currentTimeMillis();
        long newExp = currentExp + TimeUnit.DAYS.toMillis(days);
        configManager.getPlayerConfig().set("Worlds." + playerName + ".Expiration", newExp);
        configManager.savePlayerConfig();

        if (sender != null) sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigManager.ConfigType.MESSAGES).getString("Messages.Expiration-Extended").replace("%length%", String.valueOf(days)));
    }
}