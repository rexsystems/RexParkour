package me.rexsystems.rexparkour.gui;

import me.rexsystems.rexparkour.Main;
import me.rexsystems.rexparkour.conversation.RenameMenu;
import me.rexsystems.rexparkour.data.Parkour;
import me.rexsystems.rexparkour.handlers.ParkourHandler;
import me.rexsystems.rexparkour.managers.ColorManager;
import me.rexsystems.rexparkour.utils.ItemBuilder;
import me.rexsystems.rexparkour.utils.Sounds;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.util.HashMap;
import java.util.Objects;
import java.util.UUID;

public class Miscellaneous_GUI implements Listener {

    private final HashMap<UUID, String> opened;
    private final HashMap<String, Inventory> guis;

    private final Main main;

    public Miscellaneous_GUI(Main main) {
        this.main = main;
        this.opened = new HashMap<>();
        this.guis = new HashMap<>();
        this.main.getServer().getPluginManager().registerEvents(this, this.main);
    }

    public HashMap<UUID, String> getOpened() {
        return opened;
    }

    public HashMap<String, Inventory> getGuis() {
        return guis;
    }

    public void loadGUI() {
        for (File file : Objects.requireNonNull(new File(main.getDataFolder(), "parkours").listFiles())) {
            loadGUI(file.getName().toLowerCase().replace(".yml", ""));
        }
    }

    public void loadGUI(String id) {
        if(guis.containsKey(id)) return;

        Inventory gui = Bukkit.createInventory(null, 45, main.getLanguageHandler().getMessage("GUIs.Misc.title").replaceAll("%parkour%", id));
        ItemStack edge = new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE, 1).setName("").toItemStack();
        ItemStack back = new ItemBuilder(Material.ARROW, 1).setName(ColorManager.translate("&aBack to config")).toItemStack();

        FileConfiguration config = main.getParkourHandler().getConfig(id);

        gui.setItem(11, new ItemBuilder(Material.NAME_TAG, 1).setName(ColorManager.translate("&aParkour icon"))
                .setLore(
                        "",
                        ColorManager.translate(" &7Click in a item of your "),
                        ColorManager.translate(" &7inventory to set it "),
                        ColorManager.translate(" &7to parkour icon. "),
                        "",
                        ColorManager.translate(" &7Click on the icon on gui "),
                        ColorManager.translate(" &7to set to the default icon. "),
                        ""
                )
                .toItemStack());

        Material iconMat = ParkourHandler.parseIconMaterial(config.getString("parkour.icon"));
        String name = iconMat.name().replace("_", " ");
        String displayName = name.isEmpty() ? "Icon" : name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();

        if (iconMat != Material.ITEM_FRAME) {
            gui.setItem(20, new ItemBuilder(iconMat, 1).setName(ColorManager.translate("&a" + displayName)).setLore("", ColorManager.translate("&eClick to remove!")).toItemStack());
        } else {
            gui.setItem(20, new ItemBuilder(iconMat, 1).setName(ColorManager.translate("&c" + displayName)).setLore("", ColorManager.translate("&eDefault parkour icon!")).toItemStack());
        }

        gui.setItem(13, new ItemBuilder(Material.NAME_TAG, 1).setName(ColorManager.translate("&aRequire checkpoints"))
                .setLore(
                        "",
                        ColorManager.translate(" &7You can toggle if "),
                        ColorManager.translate(" &7need to reach all "),
                        ColorManager.translate(" &7checkpoints to finish. "),
                        ColorManager.translate(" &7the parkour. "),
                        ""
                )
                .toItemStack());
        if(config.getBoolean("parkour.checkpointsRequired.enabled")) {
            gui.setItem(22, new ItemBuilder(Material.LIME_DYE, 1).setName(ColorManager.translate("&cClick to disable")).toItemStack());
        } else {
            gui.setItem(22, new ItemBuilder(Material.GRAY_DYE, 1).setName(ColorManager.translate("&aClick to enable")).toItemStack());
        }

        gui.setItem(15, new ItemBuilder(Material.NAME_TAG, 1).setName(ColorManager.translate("&aParkour name"))
                .setLore(
                        "",
                        ColorManager.translate(" &7Click on the anvil "),
                        ColorManager.translate(" &7to start rename menu "),
                        "",
                        ColorManager.translate(" &7Choose 1 to rename parkour "),
                        ColorManager.translate(" &7Choose 2 to save and exit menu. "),
                        ""
                )
                .toItemStack());
        gui.setItem(24,  new ItemBuilder(Material.ANVIL, 1)
                .setName(ColorManager.translate("&aRename parkour"))
                .setLore(
                        "",
                        ColorManager.translate("&eClick to rename parkour! ")
                ).toItemStack());

        for (int i = 0; i < 45; i++) {
            if(gui.getItem(i) == null) {
                gui.setItem(i, edge);
            }
        }

        gui.setItem(40, back);

        guis.put(id, gui);
    }

    public void reloadAllGUI() {
        for(String id : main.getParkourHandler().getParkours().keySet()) {
            reloadGUI(id);
        }
    }

    public void reloadGUI(String id) {
        Inventory gui = guis.get(id);

        FileConfiguration config = main.getParkourHandler().getConfig(id);

        gui.setItem(11, new ItemBuilder(Material.NAME_TAG, 1).setName(ColorManager.translate("&aParkour icon"))
                .setLore(
                        "",
                        ColorManager.translate(" &7Click in a item of your "),
                        ColorManager.translate(" &7inventory to set it "),
                        ColorManager.translate(" &7to parkour icon. "),
                        "",
                        ColorManager.translate(" &7Click on the icon on gui "),
                        ColorManager.translate(" &7to set to the default icon. "),
                        ""
                )
                .toItemStack());

        Material iconMat = config.contains("parkour.icon") ? ParkourHandler.parseIconMaterial(config.getString("parkour.icon")) : Material.ITEM_FRAME;
        String name = iconMat.name().replace("_", " ");
        String displayName = name.isEmpty() ? "Icon" : name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();

        if (iconMat != Material.ITEM_FRAME) {
            gui.setItem(20, new ItemBuilder(iconMat, 1).setName(ColorManager.translate("&a" + displayName)).setLore("", ColorManager.translate("&eClick to remove!")).toItemStack());
        } else {
            gui.setItem(20, new ItemBuilder(iconMat, 1).setName(ColorManager.translate("&c" + displayName)).setLore("", ColorManager.translate("&eDefault parkour icon!")).toItemStack());
        }

        gui.setItem(13, new ItemBuilder(Material.NAME_TAG, 1).setName(ColorManager.translate("&aRequire checkpoints"))
                .setLore(
                        "",
                        ColorManager.translate(" &7You can toggle if "),
                        ColorManager.translate(" &7need to reach all "),
                        ColorManager.translate(" &7checkpoints to finish. "),
                        ColorManager.translate(" &7the parkour. "),
                        ""
                )
                .toItemStack());
        if(config.getBoolean("parkour.checkpointsRequired.enabled")) {
            gui.setItem(22, new ItemBuilder(Material.LIME_DYE, 1).setName(ColorManager.translate("&cClick to disable")).toItemStack());
        } else {
            gui.setItem(22, new ItemBuilder(Material.GRAY_DYE, 1).setName(ColorManager.translate("&aClick to enable")).toItemStack());
        }

        gui.setItem(15, new ItemBuilder(Material.NAME_TAG, 1).setName(ColorManager.translate("&aParkour name"))
                .setLore(
                        "",
                        ColorManager.translate(" &7Click on the anvil "),
                        ColorManager.translate(" &7to start rename menu "),
                        "",
                        ColorManager.translate(" &7Choose 1 to rename parkour "),
                        ColorManager.translate(" &7Choose 2 to save and exit menu. "),
                        ""
                )
                .toItemStack());
        gui.setItem(24,  new ItemBuilder(Material.ANVIL, 1)
                .setName(ColorManager.translate("&aRename parkour"))
                .setLore(
                        "",
                        ColorManager.translate("&eClick to rename parkour! ")
                ).toItemStack());

        for(HumanEntity pl : gui.getViewers()) {
            pl.getOpenInventory().getTopInventory().setContents(gui.getContents());
        }
    }

    public void open(Player p, String id) {
        p.updateInventory();
        p.openInventory(guis.get(id));

        Sounds.playSound(p, p.getLocation(), Sounds.MySound.CLICK, 100, 3);
        Bukkit.getScheduler().runTaskLater(main, () -> opened.put(p.getUniqueId(), id), 1L);
    }

    @SuppressWarnings("deprecation")
    @EventHandler
    public void onInventoryClickEvent(InventoryClickEvent e) {
        Player p = (Player) e.getWhoClicked();

        if (e.getCurrentItem() == null) return;
        if (e.getCurrentItem().getType() == Material.AIR) return;

        if (opened.containsKey(p.getUniqueId())) {
            e.setCancelled(true);
            int slot = e.getRawSlot();
            String id = opened.get(p.getUniqueId());

            if (slot == 20) {
                if (e.getCurrentItem().getType() != Material.ITEM_FRAME) {
                    FileConfiguration config = main.getParkourHandler().getConfig(id);
                    config.set("parkour.icon", "ITEM_FRAME");
                    p.sendMessage(ColorManager.translate(main.getLanguageHandler().getPrefix()
                            + " &cChanged icon of parkour &e" + id + " &cto default!"));
                    main.getParkourHandler().getParkourById(id).setIcon(new ItemBuilder(Material.ITEM_FRAME, 1).toItemStack());
                    main.getParkourHandler().saveConfig(id);
                    Sounds.playSound(p, p.getLocation(), Sounds.MySound.CLICK, 100, 3);
                    reloadGUI(id);
                } else {
                    p.sendMessage(ColorManager.translate(main.getLanguageHandler().getPrefix()
                            + " &cItem frame is the default icon of parkours!"));
                    Sounds.playSound(p, p.getLocation(), Sounds.MySound.NOTE_PLING, 10, 0);
                }
            } else if (slot == 22) {
                FileConfiguration config = main.getParkourHandler().getConfig(id);
                config.set("parkour.checkpointsRequired.enabled", !config.getBoolean("parkour.checkpointsRequired.enabled"));
                main.getParkourHandler().saveConfig(id);

                Parkour parkour = main.getParkourHandler().getParkourById(id);
                parkour.setRequireCheckpoints(config.getBoolean("parkour.checkpointsRequired.enabled"));

                Sounds.playSound(p, p.getLocation(), Sounds.MySound.CLICK, 100, 3);
                reloadGUI(id);
            } else if (slot == 24) {
                Parkour parkour = main.getParkourHandler().getParkourById(id);
                p.closeInventory();
                new RenameMenu(main).getConversation(p, parkour).begin();
                Sounds.playSound(p, p.getLocation(), Sounds.MySound.ANVIL_USE, 100, 3);
            } else if (slot == 40) {
                main.getConfigGUI().open(p, id);
            } else if (slot >= 45 && slot <= 80) {
                if (e.getCurrentItem().getType() == Material.AIR) return;

                FileConfiguration config = main.getParkourHandler().getConfig(id);
                Material mat = e.getCurrentItem().getType();

                config.set("parkour.icon", mat.name());
                main.getParkourHandler().getParkourById(id).setIcon(new ItemBuilder(mat, 1).toItemStack());

                p.sendMessage(ColorManager.translate(main.getLanguageHandler().getPrefix()
                        + " &aChanged icon of parkour &e" + id + " &ato &e" + e.getCurrentItem().getType().name()));
                Sounds.playSound(p, p.getLocation(), Sounds.MySound.CLICK, 100, 3);
                reloadGUI(id);

                main.getParkourHandler().saveConfig(id);
            }
        }
    }

    @EventHandler
    public void InventoryCloseEvent(InventoryCloseEvent e) {
        Player p = (Player) e.getPlayer();
        opened.remove(p.getUniqueId());
    }

}