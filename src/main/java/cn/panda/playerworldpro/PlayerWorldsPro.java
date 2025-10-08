package cn.panda.playerworldpro;

import cn.panda.playerworldpro.api.PlayerWorldsAPI;
import cn.panda.playerworldpro.commands.CommandHandler;
import cn.panda.playerworldpro.data.ConfigManager;
import cn.panda.playerworldpro.data.WorldManager;
import cn.panda.playerworldpro.gui.*;
import cn.panda.playerworldpro.listeners.PlayerListener;
import cn.panda.playerworldpro.listeners.WorldRuleListener;
import cn.panda.playerworldpro.utils.WorldUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandExecutor;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public class PlayerWorldsPro extends JavaPlugin {

    private PlayerWorldsAPI playerWorldsAPI;
    private CommandHandler commandHandler;

    private WorldUtil worldUtil;
    private ConfigManager configManager;
    private WorldManager worldManager;
    private MainMenuGUI mainMenuGUI;

    private WorldBuyGUI worldBuyGUI;
    private WorldCreateGUI worldCreateGUI;
    private PreBuiltMapGUI preBuiltMapGUI;
    private CustomGeneratorGUI customGeneratorGUI;
    private TimeChangeGUI timeChangeGUI;
    private WeatherChangeGUI weatherChangeGUI;
    private WorldBorderGUI worldBorderGUI;
    private GameModeSelectionGUI gameModeSelectionGUI;
    private GameModeChangeGUI gameModeChangeGUI;
    private DifficultyGUI difficultyGUI;
    private TeleportHereGUI teleportHereGUI;
    private TeleportToWorldGUI teleportToWorldGUI;
    private AddMemberGUI addMemberGUI;
    private RemoveMemberGUI removeMemberGUI;
    private ExpirationExtendGUI expirationExtendGUI;
    private KickPlayerGUI kickPlayerGUI;
    private BanPlayerGUI banPlayerGUI;
    private UnbanPlayerGUI unbanPlayerGUI;
    private PlayerListener playerListener;
    private WorldRuleListener worldRuleListener;
    /**
     * 新增 WorldSettingsGUI 实例
     * 该GUI是世界设置的主入口，之前版本缺失了初始化。
     */
    private WorldSettingsGUI worldSettingsGUI;
    /**
     * 新增 FlyModeGUI 实例
     * 用于处理飞行模式的切换，之前版本缺失了初始化。
     */
    private FlyModeGUI flyModeGUI;
    /**
     * 新增 DefaultGameModeGUI 实例
     * 用于设置世界的默认游戏模式，之前版本缺失了初始化。
     */
    private DefaultGameModeGUI defaultGameModeGUI;


    public PlayerWorldsAPI getPlayerWorldsAPI() {
        return playerWorldsAPI;
    }

    public CommandHandler getCommandHandler() {
        return commandHandler;
    }

    public WorldUtil getWorldUtil() {
        return worldUtil;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public WorldManager getWorldManager() {
        return worldManager;
    }

    public MainMenuGUI getMainMenuGUI() {
        return mainMenuGUI;
    }

    public WorldBuyGUI getWorldBuyGUI() {
        return  worldBuyGUI;
    }
    public WorldCreateGUI getWorldCreateGUI() {
        return worldCreateGUI;
    }

    public PreBuiltMapGUI getPreBuiltMapGUI() {
        return preBuiltMapGUI;
    }

    public CustomGeneratorGUI getCustomGeneratorGUI() {
        return customGeneratorGUI;
    }

    public TimeChangeGUI getTimeChangeGUI() {
        return timeChangeGUI;
    }

    public WeatherChangeGUI getWeatherChangeGUI() {
        return weatherChangeGUI;
    }

    public WorldBorderGUI getWorldBorderGUI() {
        return worldBorderGUI;
    }

    public GameModeSelectionGUI getGameModeSelectionGUI() {
        return gameModeSelectionGUI;
    }

    public GameModeChangeGUI getGameModeChangeGUI() {
        return gameModeChangeGUI;
    }

    public DifficultyGUI getDifficultyGUI() {
        return difficultyGUI;
    }

    public TeleportHereGUI getTeleportHereGUI() {
        return teleportHereGUI;
    }

    public TeleportToWorldGUI getTeleportToWorldGUI() {
        return teleportToWorldGUI;
    }

    public AddMemberGUI getAddMemberGUI() {
        return addMemberGUI;
    }

    public RemoveMemberGUI getRemoveMemberGUI() {
        return removeMemberGUI;
    }

    public ExpirationExtendGUI getExpirationExtendGUI() {
        return expirationExtendGUI;
    }

    public KickPlayerGUI getKickPlayerGUI() {
        return kickPlayerGUI;
    }

    public BanPlayerGUI getBanPlayerGUI() {
        return banPlayerGUI;
    }

    public UnbanPlayerGUI getUnbanPlayerGUI() {
        return unbanPlayerGUI;
    }

    /**
     * 新增 WorldSettingsGUI 的 Getter 方法
     * @return WorldSettingsGUI 实例
     */
    public WorldSettingsGUI getWorldSettingsGUI() {
        return worldSettingsGUI;
    }

    /**
     * 新增 FlyModeGUI 的 Getter 方法
     * @return FlyModeGUI 实例
     */
    public FlyModeGUI getFlyModeGUI() {
        return flyModeGUI;
    }

    /**
     * 新增 DefaultGameModeGUI 的 Getter 方法
     * @return DefaultGameModeGUI 实例
     */
    public DefaultGameModeGUI getDefaultGameModeGUI() {
        return defaultGameModeGUI;
    }


    @Override
    public void onEnable() {
        // 初始化配置管理器和 bStats
        configManager = new ConfigManager(this);
        if (!isEnabled()) {
            return;
        }
        saveDefaultConfig();
        configManager.loadConfigs();

        // 初始化 API，命令，监听器
        playerWorldsAPI = new PlayerWorldsAPI(this);
        commandHandler = new CommandHandler(this);
        worldUtil = new WorldUtil();
        worldManager = new WorldManager(this);
        mainMenuGUI = new MainMenuGUI(this);
        worldBuyGUI = new WorldBuyGUI(this);
        worldCreateGUI = new WorldCreateGUI(this);
        preBuiltMapGUI = new PreBuiltMapGUI(this);
        customGeneratorGUI = new CustomGeneratorGUI(this);
        timeChangeGUI = new TimeChangeGUI(this);
        weatherChangeGUI = new WeatherChangeGUI(this);
        worldBorderGUI = new WorldBorderGUI(this);
        gameModeSelectionGUI = new GameModeSelectionGUI(this);
        gameModeChangeGUI = new GameModeChangeGUI(this);
        difficultyGUI = new DifficultyGUI(this);
        teleportHereGUI = new TeleportHereGUI(this);
        teleportToWorldGUI = new TeleportToWorldGUI(this);
        addMemberGUI = new AddMemberGUI(this);
        removeMemberGUI = new RemoveMemberGUI(this);
        expirationExtendGUI = new ExpirationExtendGUI(this);
        kickPlayerGUI = new KickPlayerGUI(this);
        banPlayerGUI = new BanPlayerGUI(this);
        unbanPlayerGUI = new UnbanPlayerGUI(this);
        /**
         * 新增对缺失GUI的初始化
         * 确保所有GUI功能都能被正常调用。
         */
        worldSettingsGUI = new WorldSettingsGUI(this);
        flyModeGUI = new FlyModeGUI(this);
        defaultGameModeGUI = new DefaultGameModeGUI(this);


        playerListener = new PlayerListener(this);
        worldRuleListener = new WorldRuleListener(this);

        // 注册命令执行器
        getCommand("PlayerWorldsPro").setExecutor((CommandExecutor)commandHandler);

        // 注册监听器
        PluginManager pluginManager = Bukkit.getPluginManager();

        pluginManager.registerEvents((Listener)this.playerListener, (Plugin)this);
        pluginManager.registerEvents((Listener)this.worldRuleListener, (Plugin)this);
        pluginManager.registerEvents((Listener)this.mainMenuGUI, (Plugin)this);
        pluginManager.registerEvents((Listener)this.worldBuyGUI, (Plugin)this);
        pluginManager.registerEvents((Listener)this.worldCreateGUI, (Plugin)this);
        pluginManager.registerEvents((Listener)this.preBuiltMapGUI, (Plugin)this);
        pluginManager.registerEvents((Listener)this.customGeneratorGUI, (Plugin)this);
        pluginManager.registerEvents((Listener)this.timeChangeGUI, (Plugin)this);
        pluginManager.registerEvents((Listener)this.weatherChangeGUI, (Plugin)this);
        pluginManager.registerEvents((Listener)this.worldBorderGUI, (Plugin)this);
        pluginManager.registerEvents((Listener)this.gameModeSelectionGUI, (Plugin)this);
        pluginManager.registerEvents((Listener)this.gameModeChangeGUI, (Plugin)this);
        pluginManager.registerEvents((Listener)this.difficultyGUI, (Plugin)this);
        pluginManager.registerEvents((Listener)this.teleportHereGUI, (Plugin)this);
        pluginManager.registerEvents((Listener)this.teleportToWorldGUI, (Plugin)this);
        pluginManager.registerEvents((Listener)this.addMemberGUI, (Plugin)this);
        pluginManager.registerEvents((Listener)this.removeMemberGUI, (Plugin)this);
        pluginManager.registerEvents((Listener)this.expirationExtendGUI, (Plugin)this);
        pluginManager.registerEvents((Listener)this.kickPlayerGUI, (Plugin)this);
        pluginManager.registerEvents((Listener)this.banPlayerGUI, (Plugin)this);
        pluginManager.registerEvents((Listener)this.unbanPlayerGUI, (Plugin)this);
        /**
         * 新增对缺失GUI的事件监听器注册
         * 使这些GUI能够响应玩家的点击事件。
         */
        pluginManager.registerEvents((Listener)this.worldSettingsGUI, (Plugin)this);
        pluginManager.registerEvents((Listener)this.flyModeGUI, (Plugin)this);
        pluginManager.registerEvents((Listener)this.defaultGameModeGUI, (Plugin)this);

        // 加载世界
        worldManager.loadPlayerWorlds();
        //开始定时任务
        worldManager.startCheckWorldsExpirationTask();
        // 注册 PlaceholderAPI 支持
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            (new cn.panda.playerworldpro.data.PlaceholderHook(this)).register();
        }
        // 输出加载日志
        getLogger().info("PlayerWorldsPro Plugin has been enabled!");
    }
    @Override
    public void onDisable(){
        worldManager.cancelTasks();
        getLogger().info("PlayerWorldsPro Plugin has been disabled!");
    }
}