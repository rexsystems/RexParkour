package me.rexsystems.rexparkour.gui;

import me.rexsystems.rexparkour.Main;
import me.rexsystems.rexparkour.data.LeaderboardEntry;
import me.rexsystems.rexparkour.data.Parkour;
import me.rexsystems.rexparkour.managers.ColorManager;
import me.rexsystems.rexparkour.utils.ItemBuilder;
import me.rexsystems.rexparkour.utils.Sounds;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public class PlayParkour_GUI implements Listener {

	private final HashMap<UUID, Integer> opened;
	private final List<Integer> borders;
	private final NamespacedKey parkourKey;

	private final Main main;

	public PlayParkour_GUI(Main main) {
		this.main = main;
		this.opened = new HashMap<>();
		this.borders = Arrays.asList(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 17, 18, 26, 27, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44);
		this.parkourKey = new NamespacedKey(main, "parkourID");
		this.main.getServer().getPluginManager().registerEvents(this, this.main);
	}

	public HashMap<UUID, Integer> getOpened() {
		return opened;
	}

	private void openPage(Player p, int page) {

		List<Parkour> parkours = new ArrayList<>(main.getParkourHandler().getParkours().values());

		if(page > 0 && parkours.size() < (page * 21) + 1) {
			openPage(p, page - 1);
			return;
		}

		Inventory gui = Bukkit.createInventory(null, 45, main.getLanguageHandler().getMessage("GUIs.Play.title"));

		ItemStack edge = new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE, 1).setName("").toItemStack();

		for (Integer i : borders) {
			gui.setItem(i, edge);
		}

		if (page > 0) {
			gui.setItem(18, new ItemBuilder(Material.ENDER_PEARL, 1).setName(ColorManager.translate("&aPrevious page")).toItemStack());
		} else {
			gui.setItem(18, new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE, 1).setName("").toItemStack());
		}

		if (parkours.size() > (page + 1) * 21) {
			gui.setItem(26, new ItemBuilder(Material.ENDER_PEARL, 1).setName(ColorManager.translate("&aNext page")).toItemStack());
		} else {
			gui.setItem(26, new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE, 1).setName("").toItemStack());
		}

		if (parkours.size() > 21) parkours = parkours.subList(page * 21, Math.min((page * 21) + 21, parkours.size()));

		if(!parkours.isEmpty()) {
			for (Parkour parkour : parkours) {
				List<String> lore = new ArrayList<>();
				lore.add(" ");

				lore.add(ColorManager.translate("  &fYour Last Time  "));
				if (main.getPlayerDataHandler().getData(p).getLastTimes().get(parkour.getId()) > 0)
					lore.add(ColorManager.translate("    &e" + main.getTimerManager().millisToString(main.getLanguageHandler().getMessage("Timer.Formats.ParkourTimer"), main.getPlayerDataHandler().getData(p).getLastTimes().get(parkour.getId())) + "  "));
				else
					lore.add(ColorManager.translate("    &eNone  "));

				lore.add(" ");

				lore.add(ColorManager.translate("  &fYour Record Time  "));
				if (main.getPlayerDataHandler().getData(p).getBestTimes().get(parkour.getId()) > 0)
					lore.add(ColorManager.translate("    &e" + main.getTimerManager().millisToString(main.getLanguageHandler().getMessage("Timer.Formats.ParkourTimer"), main.getPlayerDataHandler().getData(p).getBestTimes().get(parkour.getId())) + "  "));
				else
					lore.add(ColorManager.translate("    &eNone  "));

				List<LeaderboardEntry> leaderboard = main.getLeaderboardHandler().getLeaderboard(parkour.getId());

				if (!leaderboard.isEmpty()) {
					lore.add("");
					lore.add(ColorManager.translate("  &fWorld records  "));
					int i = 0;
					for (LeaderboardEntry entry : leaderboard) {
						lore.add(ColorManager.translate("    &7" + entry.getName() + " &f- &c" + main.getTimerManager().millisToString(main.getLanguageHandler().getMessage("Timer.Formats.ParkourTimer"), entry.getTime()) + "  "));
						if (i == 2) break;
						i++;
					}
				}

				lore.add("");
				lore.add(ColorManager.translate("&6Click to play the parkour!"));

				ItemStack item = new ItemBuilder(parkour.getIcon()).setName(ColorManager.translate("&a&l" + parkour.getName())).setLore(lore).toItemStack();
				ItemMeta meta = item.getItemMeta();
				meta.getPersistentDataContainer().set(parkourKey, PersistentDataType.STRING, parkour.getId());
				item.setItemMeta(meta);
				gui.addItem(item);
			}
		} else {
			gui.setItem(22, new ItemBuilder(Material.RED_STAINED_GLASS_PANE, 1).setName(ColorManager.translate("&c")).toItemStack());
		}

		Bukkit.getScheduler().runTaskLater(main, () -> opened.put(p.getUniqueId(), page), 1L);

		p.openInventory(gui);

		Sounds.playSound(p, p.getLocation(), Sounds.MySound.CLICK, 100, 3);

	}

	public void open(Player p) {
		p.updateInventory();
		openPage(p, 0);
	}

	@EventHandler
	public void onInventoryClickEvent(InventoryClickEvent e) {
		Player p = (Player) e.getWhoClicked();

		if (e.getCurrentItem() == null) return;
		if (e.getCurrentItem().getType() == Material.AIR) return;

		if (opened.containsKey(p.getUniqueId())) {
			e.setCancelled(true);
			int slot = e.getRawSlot();
			if (slot == 18 && e.getCurrentItem().getType() == Material.ENDER_PEARL) {
				openPage(p, opened.get(p.getUniqueId()) - 1);
			} else if (slot == 26 && e.getCurrentItem().getType() == Material.ENDER_PEARL) {
				openPage(p, opened.get(p.getUniqueId()) + 1);
			} else if ((slot >= 10 && slot <= 16) || (slot >= 19 && slot <= 25) || (slot >= 28 && slot <= 34)) {
				ItemMeta meta = e.getCurrentItem().getItemMeta();
				if (meta != null && meta.getPersistentDataContainer().has(parkourKey, PersistentDataType.STRING)) {
					String id = meta.getPersistentDataContainer().get(parkourKey, PersistentDataType.STRING);
					Parkour parkour = main.getParkourHandler().getParkourById(id);
					if (parkour != null) p.teleport(parkour.getSpawn());
				}
			}
		}
	}

	@EventHandler
	public void InventoryCloseEvent(InventoryCloseEvent e) {
		Player p = (Player) e.getPlayer();
		opened.remove(p.getUniqueId());
	}

}
