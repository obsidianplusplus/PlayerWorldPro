package cn.panda.playerworldpro.data;

import cn.panda.playerworldpro.PlayerWorldsPro;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.plugin.Plugin;

public class PluginUtil {
    private final PlayerWorldsPro plugin;

    public PluginUtil(PlayerWorldsPro plugin) {
        this.plugin = plugin;
    }
    // 插件工具类,此类没有具体的逻辑,提供给其他类使用
}