package me.rexsystems.rexparkour.data;

import org.bukkit.Material;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a block type that can be walked on without failing parkour.
 * Stores material by name (1.13+). Legacy config "id:data" is converted via LEGACY_IDS.
 */
public class WalkableBlock {

    /** Legacy block id (1.8) -> material name for config migration. */
    private static final Map<Integer, String> LEGACY_IDS = new HashMap<>();
    static {
        LEGACY_IDS.put(1, "STONE");
        LEGACY_IDS.put(2, "GRASS_BLOCK");
        LEGACY_IDS.put(3, "DIRT");
        LEGACY_IDS.put(4, "COBBLESTONE");
        LEGACY_IDS.put(5, "OAK_PLANKS");
        LEGACY_IDS.put(6, "OAK_SAPLING");
        LEGACY_IDS.put(7, "BEDROCK");
        LEGACY_IDS.put(8, "WATER");
        LEGACY_IDS.put(9, "WATER");
        LEGACY_IDS.put(10, "LAVA");
        LEGACY_IDS.put(12, "SAND");
        LEGACY_IDS.put(17, "OAK_LOG");
        LEGACY_IDS.put(18, "OAK_LEAVES");
        LEGACY_IDS.put(19, "SPONGE");
        LEGACY_IDS.put(20, "GLASS");
        LEGACY_IDS.put(24, "SANDSTONE");
        LEGACY_IDS.put(44, "STONE_SLAB");
        LEGACY_IDS.put(45, "BRICKS");
        LEGACY_IDS.put(48, "MOSSY_COBBLESTONE");
        LEGACY_IDS.put(49, "OBSIDIAN");
        LEGACY_IDS.put(80, "SNOW");
        LEGACY_IDS.put(126, "OAK_SLAB");
        LEGACY_IDS.put(144, "PLAYER_HEAD");
        LEGACY_IDS.put(155, "QUARTZ_BLOCK");
        LEGACY_IDS.put(156, "QUARTZ_SLAB");
        LEGACY_IDS.put(157, "ACTIVATOR_RAIL");
        LEGACY_IDS.put(158, "DROPPER");
        LEGACY_IDS.put(159, "WHITE_TERRACOTTA");
        LEGACY_IDS.put(160, "WHITE_STAINED_GLASS_PANE");
        LEGACY_IDS.put(161, "ACACIA_LEAVES");
        LEGACY_IDS.put(162, "ACACIA_LOG");
        LEGACY_IDS.put(163, "ACACIA_STAIRS");
        LEGACY_IDS.put(164, "DARK_OAK_STAIRS");
        LEGACY_IDS.put(165, "SLIME_BLOCK");
        LEGACY_IDS.put(166, "BARRIER");
        LEGACY_IDS.put(167, "IRON_TRAPDOOR");
        LEGACY_IDS.put(168, "PRISMARINE");
        LEGACY_IDS.put(169, "SEA_LANTERN");
        LEGACY_IDS.put(170, "HAY_BLOCK");
        LEGACY_IDS.put(171, "WHITE_CARPET");
        LEGACY_IDS.put(172, "TERRACOTTA");
        LEGACY_IDS.put(173, "COAL_BLOCK");
        LEGACY_IDS.put(174, "PACKED_ICE");
        LEGACY_IDS.put(175, "SUNFLOWER");
        LEGACY_IDS.put(198, "END_ROD");
        LEGACY_IDS.put(199, "CHORUS_PLANT");
        LEGACY_IDS.put(202, "PURPUR_BLOCK");
        LEGACY_IDS.put(208, "GRASS_PATH");
        LEGACY_IDS.put(213, "MAGMA_BLOCK");
        LEGACY_IDS.put(235, "WHITE_GLAZED_TERRACOTTA");
        LEGACY_IDS.put(236, "ORANGE_GLAZED_TERRACOTTA");
        LEGACY_IDS.put(251, "WHITE_CONCRETE");
    }

    private final String materialKey;

    public WalkableBlock(String materialKey) {
        this.materialKey = materialKey == null || materialKey.isEmpty() ? "STONE" : materialKey.toUpperCase();
    }

    /** Load from legacy config format (id:data). */
    public static WalkableBlock fromLegacy(int id, byte data) {
        String name = LEGACY_IDS.get(id);
        return new WalkableBlock(name != null ? name : "STONE");
    }

    /** For backward compat when config still has "id:data" and we parse id. */
    public WalkableBlock(int legacyId, byte data) {
        this(LEGACY_IDS.getOrDefault(legacyId, "STONE"));
    }

    public String getMaterialKey() {
        return materialKey;
    }

    public Material getMaterial() {
        Material m = Material.matchMaterial(materialKey);
        return m != null ? m : Material.STONE;
    }

    /** @deprecated Use getMaterialKey() or getMaterial(). */
    @Deprecated
    public int getId() {
        Material m = getMaterial();
        return m.ordinal();
    }

    /** @deprecated No data on 1.13+. */
    @Deprecated
    public byte getData() {
        return 0;
    }

    public boolean isDirectional() {
        return false;
    }

    public boolean isSkull() {
        return materialKey.contains("HEAD") || materialKey.equals("SKULL");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WalkableBlock that = (WalkableBlock) o;
        return materialKey.equals(that.materialKey);
    }

    @Override
    public int hashCode() {
        return materialKey.hashCode();
    }

    @Override
    public String toString() {
        return "WalkableBlock{" + "materialKey='" + materialKey + "'}";
    }
}
