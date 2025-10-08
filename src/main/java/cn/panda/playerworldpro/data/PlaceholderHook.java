package cn.panda.playerworldpro.data;

import cn.panda.playerworldpro.PlayerWorldsPro;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;

public class PlaceholderHook extends PlaceholderExpansion {
    private final PlayerWorldsPro plugin;
    private final WorldManager worldManager;

    public PlaceholderHook(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        this.worldManager = plugin.getWorldManager();
    }
    // 重写，是否需要持久化
    @Override
    public boolean persist() {
        return true;
    }
    // 重写，是否可注册
    @Override
    public boolean canRegister() {
        return true;
    }
    // 获取插件变量前缀
    @Override
    public String getIdentifier() {
        return "pwp";
    }
    // 获取插件作者
    @Override
    public String getAuthor() {
        return plugin.getDescription().getAuthors().toString();
    }
    // 获取插件版本
    @Override
    public String getVersion() {
        return plugin.getDescription().getVersion();
    }
    /**
     * 处理 PlaceholderAPI 的变量请求
     *
     * @param player 玩家对象
     * @param identifier 变量名
     * @return 变量解析后的字符串
     */
    @Override
    public String onRequest(OfflinePlayer player, String identifier) {
        if (player == null) {
            return "";
        }
        /**
         * 反混淆修复：
         * 将原先调用的混淆方法 d() 和 e() 替换为功能明确的 getTotalWorlds() 和 getOnlinePlayersInWorlds()。
         * 这使得代码更具可读性和可维护性。
         */
        if (identifier.equals("worlds")) {
            return String.valueOf(plugin.getWorldManager().getTotalWorlds());
        }
        if (identifier.equals("online_players")) {
            return String.valueOf(plugin.getWorldManager().getOnlinePlayersInWorlds());
        }
        if (identifier.equals("has_world")) {
            return Boolean.toString(plugin.getWorldManager().hasPlayerWorld(player.getName()));
        }
        /**
         * 新增 'in_world' 变量
         * 用于判断玩家当前是否在自己的世界（或其附属维度）中。
         */
        if (identifier.equals("in_world")) {
            if (player.isOnline() && worldManager.hasPlayerWorld(player.getName())) {
                for (String worldName : worldManager.getWorldFamilyNames(player.getName())) {
                    if (player.getPlayer().getWorld().getName().equals(worldName)) {
                        return "true";
                    }
                }
            }
            return "false";
        }
        return null;
    }
    /**
     * 冗余代码移除：
     * 删除了类末尾重复的 worldManager 字段声明，该字段已在构造函数中正确初始化。
     */
}