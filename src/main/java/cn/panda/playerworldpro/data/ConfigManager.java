package cn.panda.playerworldpro.data;

import com.google.common.base.Charsets;
import cn.panda.playerworldpro.PlayerWorldsPro;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class ConfigManager {

    private final PlayerWorldsPro plugin;
    private final HashMap<ConfigType, File> configFileMap = new HashMap<>();
    private final HashMap<ConfigType, FileConfiguration> configMap = new HashMap<>();

    public ConfigManager(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        loadDefaultConfigs();
    }
    // 配置类型枚举
    public enum ConfigType {
        DATA, MESSAGES, PLAYERS;
    }
    // 获取配置文件的文件名
    private String getFileName(ConfigType configType) {
        return configType.toString().toLowerCase() + ".yml";
    }
    // 加载所有的配置文件
    public void loadConfigs() {
        for (ConfigType configType : ConfigType.values()) {
            loadConfig(configType);
        }
    }
    // 加载默认配置文件
    private void loadDefaultConfigs() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdir();
        }
        File prebuiltMaps = new File(plugin.getDataFolder(), "Pre-built Maps");
        if (!prebuiltMaps.exists()) {
            prebuiltMaps.mkdir();
        }

        for (ConfigType configType : ConfigType.values()) {
            File configFile = new File(plugin.getDataFolder(), getFileName(configType));
            if (!configFile.exists()) {
                plugin.saveResource(getFileName(configType), false);
            }
            this.configFileMap.put(configType, configFile);
            loadConfig(configType);
        }
    }
    // 获取配置文件
    public FileConfiguration getMessage(ConfigType type) {
        return this.configMap.get(type);
    }

    public FileConfiguration getPlayerConfig() {
        return this.configMap.get(ConfigType.PLAYERS);
    }

    // 保存配置文件
    public void savePlayerConfig() {
        try{
            this.configMap.get(ConfigType.PLAYERS).save(this.configFileMap.get(ConfigType.PLAYERS));
        }catch (IOException e){
            e.printStackTrace();
        }
    }
    // 保存指定配置文件
    public void saveConfig(ConfigType type) {
        try {
            this.configMap.get(type).save(this.configFileMap.get(type));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    // 加载指定的配置文件
    public void loadConfig(ConfigType configType) {
        this.configMap.put(configType, YamlConfiguration.loadConfiguration(this.configFileMap.get(configType)));

        InputStream defaultConfig = plugin.getResource(getFileName(configType));
        if (defaultConfig == null) {
            return;
        }
        this.configMap.get(configType).setDefaults((Configuration) YamlConfiguration.loadConfiguration(new InputStreamReader(defaultConfig, Charsets.UTF_8)));
    }

    // 重载配置文件
    public void reloadPlayerConfig() {
        loadConfig(ConfigType.PLAYERS);
    }
    // 获取插件前缀
    public String getPluginPrefix() {
        String prefix = null;
        if (this.configMap.containsKey(ConfigType.MESSAGES)) {
            prefix = this.configMap.get(ConfigType.MESSAGES).getString("Prefix");
        }
        if (prefix == null || prefix.isEmpty()) {
            prefix = plugin.getConfig().getString("Basic.Prefix");
        }
        if (prefix == null || prefix.isEmpty()) {
            prefix = "&7[PlayerWorldPro]&r ";
        }
        return prefix.replace("&", "§");
    }

    /**
     * 检查大厅出生点是否已在 config.yml 中配置。
     * 反混淆重构：替换原先的混淆方法 c()。
     * @return 如果已配置，返回 true；否则返回 false。
     */
    public boolean isLobbyConfigured() {
        return plugin.getConfig().contains("Lobby.Spawn");
    }

    /**
     * 获取配置的大厅出生点位置。
     * 反混淆重构：替换原先的混淆方法 d()。
     * @return 返回 Location 对象；如果未配置或格式错误，返回 null。
     */
    public Location getLobbySpawn() {
        if (!isLobbyConfigured()) {
            return null;
        }
        String locationString = plugin.getConfig().getString("Lobby.Spawn");
        String[] parts = locationString.split(";");
        try {
            String worldName = parts[0];
            double x = Double.parseDouble(parts[1]);
            double y = Double.parseDouble(parts[2]);
            double z = Double.parseDouble(parts[3]);
            float yaw = Float.parseFloat(parts[4]);
            float pitch = Float.parseFloat(parts[5]);
            return new Location(Bukkit.getWorld(worldName), x, y, z, yaw, pitch);
        } catch (Exception e) {
            plugin.getLogger().warning("Lobby spawn location format is invalid in config.yml!");
            return null;
        }
    }
}