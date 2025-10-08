package cn.panda.playerworldpro.commands;

import cn.panda.playerworldpro.PlayerWorldsPro;
import cn.panda.playerworldpro.data.ConfigManager;
import cn.panda.playerworldpro.data.WorldManager;
import cn.panda.playerworldpro.gui.MainMenuGUI;
import cn.panda.playerworldpro.utils.WorldUtil;
import cn.panda.playerworldpro.data.ConfigManager.ConfigType;
import cn.panda.playerworldpro.data.WorldManager.WorldType;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class CommandHandler implements CommandExecutor {

    private final PlayerWorldsPro plugin;
    private final ConfigManager configManager;
    private final WorldManager worldManager;
    private final MainMenuGUI mainMenuGUI;
    private final WorldUtil worldUtil;

    public CommandHandler(PlayerWorldsPro plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.worldManager = plugin.getWorldManager();
        this.mainMenuGUI = plugin.getMainMenuGUI();
        this.worldUtil = plugin.getWorldUtil();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            // 发送帮助信息
            sender.sendMessage(configManager.getPluginPrefix() + "§6§l熊猫世界 §2§l茶馆 §cV" + plugin.getDescription().getVersion());
            sender.sendMessage(configManager.getPluginPrefix());
            sender.sendMessage(configManager.getPluginPrefix() + "§6§l命令帮助:");
            sender.sendMessage(configManager.getPluginPrefix() + "§a/pwp menu §b- §a打开世界主菜单");
            sender.sendMessage(configManager.getPluginPrefix() + "§a/pwp join <玩家> §b- §a传送到该玩家的世界");
            sender.sendMessage(configManager.getPluginPrefix() + "§a/pwp spawn §b- §a返回到当前世界的出生点");
            sender.sendMessage(configManager.getPluginPrefix() + "§a/pwp settings [玩家] §b- §a打开玩家世界设置 (需要权限)");
            sender.sendMessage(configManager.getPluginPrefix() + "§a/pwp setlobby §b- §a设置大厅传送点 (管理员)");
            sender.sendMessage(configManager.getPluginPrefix() + "§a/pwp reload §b- §a重载插件配置 (管理员)");
            sender.sendMessage(configManager.getPluginPrefix() + "§a/pwp setborder <玩家> <大小> §b- §a设置世界边界 (管理员)");
            sender.sendMessage(configManager.getPluginPrefix() + "§a/pwp expiration <set|extend> <玩家> <天数> §b- §a设置/延长世界到期时间 (管理员)");
            sender.sendMessage(configManager.getPluginPrefix() + "§a/pwp create <玩家> <type> <days> [generator] §b- §a为玩家创建世界 (管理员)");
            sender.sendMessage(configManager.getPluginPrefix() + "§a/pwp delete <玩家> §b- §a删除指定玩家的世界 (管理员)");
            sender.sendMessage(configManager.getPluginPrefix());
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "menu":
                if (sender instanceof Player) {
                    mainMenuGUI.openMainMenu((Player) sender);
                } else {
                    sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Send-From-Game").replace("&", "§"));
                }
                break;

            case "join":
                if (sender instanceof Player) {
                    if (args.length >= 2) {
                        worldManager.teleportPlayerToWorld((Player) sender, args[1], true);
                    } else {
                        sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Usage.Join").replace("&", "§"));
                    }
                } else {
                    sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Send-From-Game").replace("&", "§"));
                }
                break;

            case "spawn":
                if (sender instanceof Player) {
                    Player player = (Player) sender;
                    String worldOwner = worldManager.getWorldOwner(player.getWorld().getName());
                    if (worldManager.hasPlayerWorld(worldOwner)) {
                        worldManager.teleportPlayerToWorldSpawn(player, worldOwner, false);
                        player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Teleported").replace("&", "§"));
                    } else {
                        sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.In-Player-World").replace("&", "§"));
                    }
                } else {
                    sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Send-From-Game").replace("&", "§"));
                }
                break;

            case "settings":
                if (args.length > 1) {
                    if (!sender.hasPermission("playerworldspro.admin.settings.other")) {
                        sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Insufficient-Permission").replace("&", "§"));
                        return true;
                    }
                    if (worldManager.hasPlayerWorld(args[1])) {
                        // 修复：确保调用存在的方法
                        plugin.getWorldSettingsGUI().openWorldSettingsGUI((Player) sender, args[1]);
                    } else {
                        sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Doesnt-Have").replace("&", "§").replace("%player%", args[1]));
                    }
                } else if (sender instanceof Player) {
                    Player player = (Player) sender;
                    if (worldManager.hasPlayerWorld(player.getName())) {
                        plugin.getWorldSettingsGUI().openWorldSettingsGUI(player, player.getName());
                    } else {
                        player.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Dont-Have").replace("&", "§"));
                    }
                } else {
                    sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Send-From-Game").replace("&", "§"));
                }
                break;

            case "setlobby":
                if (sender instanceof Player) {
                    if (sender.hasPermission("playerworldspro.admin.setlobby")) {
                        worldManager.setLobbySpawn(((Player) sender).getLocation());
                        sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Lobby-Setup").replace("&", "§"));
                    } else {
                        sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Insufficient-Permission").replace("&", "§"));
                    }
                } else {
                    sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Send-From-Game").replace("&", "§"));
                }
                break;

            case "reload":
                if (sender.hasPermission("playerworldspro.admin.reload")) {
                    plugin.reloadConfig();
                    configManager.loadConfigs();
                    sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Configuration-Reloaded").replace("&", "§"));
                } else {
                    sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Insufficient-Permission").replace("&", "§"));
                }
                break;

            case "setborder":
            case "setworldborder":
                if (!sender.hasPermission("playerworldspro.admin.setborder")) {
                    sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Insufficient-Permission").replace("&", "§"));
                    return true;
                }
                if (args.length > 2) {
                    String playerName = args[1];
                    if (worldManager.hasPlayerWorld(playerName)) {
                        try {
                            int size = Integer.parseInt(args[2]);
                            worldManager.setWorldBorder(playerName, size, sender);
                            sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.World-Border.Set").replace("&", "§").replace("%size%", String.valueOf(size)));
                        }
                        catch (NumberFormatException e) {
                            sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Invalid-Number").replace("&", "§").replace("%number%", args[2]));
                        }
                    } else {
                        sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Doesnt-Have").replace("&", "§").replace("%player%", playerName));
                    }
                } else {
                    sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Usage.SetWorldBorder").replace("&", "§"));
                }
                break;

            case "expiration":
                if (args.length > 3) {
                    String action = args[1].toLowerCase();
                    String playerName = args[2];
                    String daysStr = args[3];

                    if (!worldManager.hasPlayerWorld(playerName)) {
                        sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Doesnt-Have").replace("&", "§").replace("%player%", playerName));
                        return true;
                    }

                    int days;
                    try {
                        days = Integer.parseInt(daysStr);
                        if (days <= 0) {
                            sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Positive-Number").replace("&", "§").replace("%number%", daysStr));
                            return true;
                        }
                    } catch (NumberFormatException e) {
                        sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Invalid-Number").replace("&", "§").replace("%number%", daysStr));
                        return true;
                    }

                    if (action.equals("set")) {
                        if (sender.hasPermission("playerworldspro.admin.expiration.set")) {
                            worldManager.setExpiration(sender, playerName, daysStr, false);
                        } else {
                            sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Insufficient-Permission").replace("&", "§"));
                        }
                    } else if (action.equals("extend")) {
                        if (sender.hasPermission("playerworldspro.admin.expiration.extend")) {
                            worldManager.setExpiration(sender, playerName, daysStr, true);
                        } else {
                            sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Insufficient-Permission").replace("&", "§"));
                        }
                    } else {
                        sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Usage.Expiration").replace("&", "§"));
                    }
                } else {
                    sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Usage.Expiration").replace("&", "§"));
                }
                break;

            case "create":
                if (!sender.hasPermission("playerworldspro.admin.create")) {
                    sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Insufficient-Permission").replace("&", "§"));
                    return true;
                }
                if (args.length > 3) {
                    Player player = Bukkit.getPlayer(args[1]);
                    if (player == null) {
                        sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Not-Online").replace("&", "§").replace("%player%", args[1]));
                        return true;
                    }

                    WorldType worldType;
                    try {
                        worldType = WorldType.valueOf(args[2].toUpperCase());
                    } catch (IllegalArgumentException e) {
                        sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Usage.Create").replace("&", "§"));
                        return true;
                    }

                    int length;
                    try {
                        length = Integer.parseInt(args[3]);
                    } catch (NumberFormatException e) {
                        sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Invalid-Number").replace("&", "§").replace("%number%", args[3]));
                        return true;
                    }

                    String generator = null;
                    if (args.length > 4) {
                        StringBuilder builder = new StringBuilder();
                        for (int i = 4; i < args.length; i++) {
                            builder.append(args[i]).append(" ");
                        }
                        generator = builder.toString().trim();

                        if(plugin.getConfig().contains("Pre-built-Maps." + generator)) {
                            worldManager.createPlayerWorld(player, WorldType.EMPTY, generator, null, length, null, false);
                            sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.World-Created").replace("&", "§"));
                            return true;
                        }

                        List<String> generators = plugin.getConfig().getStringList("Custom-Generators");
                        if (generators.contains(generator)) {
                            worldManager.createPlayerWorld(player, WorldType.CUSTOM, null, generator, length, null, false);
                            sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.World-Created").replace("&", "§"));
                            return true;
                        }
                    }

                    worldManager.createPlayerWorld(player, worldType, null, null, length, null, false);
                    sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.World-Created").replace("&", "§"));
                } else {
                    sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Usage.Create").replace("&", "§"));
                }
                break;

            case "delete":
                if (sender.hasPermission("playerworldspro.admin.delete")) {
                    if (args.length > 1) {
                        worldManager.deletePlayerWorld(sender, args[1]);
                    } else {
                        sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Usage.Delete").replace("&", "§"));
                    }
                } else {
                    sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Insufficient-Permission").replace("&", "§"));
                }
                break;

            default:
                sender.sendMessage(configManager.getPluginPrefix() + configManager.getMessage(ConfigType.MESSAGES).getString("Messages.Unknown-Argument").replace("&", "§").replace("%argument%", args[0]));
                break;
        }
        return true;
    }
}