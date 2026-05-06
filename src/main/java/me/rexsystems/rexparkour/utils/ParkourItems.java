package me.rexsystems.rexparkour.utils;

import me.rexsystems.rexparkour.Main;
import me.rexsystems.rexparkour.managers.ColorManager;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class ParkourItems {

    private ItemStack returnItem;
    private ItemStack checkpointItem;

    private final Main main;
    public ParkourItems(Main main) {
        this.main = main;
    }

    private Material getMaterial(String path, String defaultMaterial) {
        if (main.getConfig().contains(path + ".Material")) {
            String name = main.getConfig().getString(path + ".Material");
            Material m = Material.matchMaterial(name != null ? name : "");
            if (m != null) return m;
        }
        if (main.getConfig().contains(path + ".ID")) {
            int id = main.getConfig().getInt(path + ".ID");
            if (id == 166) return Material.NETHER_STAR;
            if (id == 148) return Material.COMPASS;
        }
        Material m = Material.matchMaterial(defaultMaterial);
        return m != null ? m : Material.NETHER_STAR;
    }

    public void loadReturnItem() {
        Material mat = getMaterial("Items.Restart", "NETHER_STAR");
        String name = ColorManager.translate(main.getConfig().getString("Items.Restart.Name"));
        String lore = ColorManager.translate(main.getConfig().getString("Items.Restart.Lore"));
        returnItem = new ItemBuilder(mat, 1).setName(name).setLore(lore).toItemStack();
    }

    public void loadCheckpointItem() {
        Material mat = getMaterial("Items.Checkpoint", "COMPASS");
        String name = ColorManager.translate(main.getConfig().getString("Items.Checkpoint.Name"));
        String lore = ColorManager.translate(main.getConfig().getString("Items.Checkpoint.Lore"));
        checkpointItem = new ItemBuilder(mat, 1).setName(name).setLore(lore).toItemStack();
    }

    public ItemStack getRestartItem() {
        return returnItem;
    }

    public ItemStack getCheckpointItem() {
        return checkpointItem;
    }

}
