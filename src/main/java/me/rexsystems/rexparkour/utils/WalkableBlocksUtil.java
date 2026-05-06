package me.rexsystems.rexparkour.utils;

import me.rexsystems.rexparkour.data.WalkableBlock;
import org.bukkit.Material;

import java.util.List;

public class WalkableBlocksUtil {

    public static boolean noContainsWalkable(List<WalkableBlock> walkableBlocks, Material material) {
        if (material == null || material.isAir()) return true;
        String key = material.name();
        for (WalkableBlock w : walkableBlocks) {
            if (w.getMaterialKey().equals(key)) return false;
        }
        return true;
    }

    public static boolean noContainsWalkable(List<WalkableBlock> walkableBlocks, int id, byte data) {
        WalkableBlock fromLegacy = WalkableBlock.fromLegacy(id, data);
        return noContainsWalkable(walkableBlocks, fromLegacy.getMaterial());
    }

    public static WalkableBlock getWalkableBlock(List<WalkableBlock> walkableBlocks, Material material) {
        if (material == null) return null;
        String key = material.name();
        for (WalkableBlock w : walkableBlocks) {
            if (w.getMaterialKey().equals(key)) return w;
        }
        return null;
    }

    public static WalkableBlock getWalkableBlock(List<WalkableBlock> walkableBlocks, int id, byte data) {
        return getWalkableBlock(walkableBlocks, WalkableBlock.fromLegacy(id, data).getMaterial());
    }
}
