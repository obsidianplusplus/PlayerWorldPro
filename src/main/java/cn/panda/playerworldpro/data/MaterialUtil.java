package cn.panda.playerworldpro.data;

import org.bukkit.Material;

public class MaterialUtil {
    // 是否为1.13以上版本
    private final boolean isNewVersion = (Material.getMaterial("RED_WOOL") != null);

    // 定义材质枚举
    public enum MaterialType {
        OAK_SAPLING,   // 橡树树苗
        PLAYER_HEAD,   // 玩家头颅
        COMMAND_BLOCK, // 命令方块
        CLOCK,       // 时钟
        RED_BED,     // 红床
        WRITABLE_BOOK, // 书和笔
        WOODEN_SWORD, // 木剑
        DEAD_BUSH // 枯死灌木
    }
    // 根据版本和枚举获取材质名称
    private String getMaterialName(MaterialType type) {
        switch (type) {
            case OAK_SAPLING:
                return "SAPLING";
            case PLAYER_HEAD:
                return "SKULL_ITEM";
            case COMMAND_BLOCK:
                return "COMMAND";
            case CLOCK:
                return "WATCH";
            case RED_BED:
                return "BED";
            case WRITABLE_BOOK:
                return "BOOK_AND_QUILL";
            case WOODEN_SWORD:
                return "WOOD_SWORD";
            case DEAD_BUSH:
                return "DEAD_BUSH";
        }
        return "BEDROCK";
    }
    // 根据枚举获取材质
    public Material getMaterial(MaterialType type) {
        if (isNewVersion) {
            return Material.getMaterial(String.valueOf(type));
        }
        return Material.getMaterial(getMaterialName(type));
    }
}