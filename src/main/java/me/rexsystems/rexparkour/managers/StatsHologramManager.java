package me.rexsystems.rexparkour.managers;

import de.oliver.fancyholograms.api.FancyHologramsPlugin;
import de.oliver.fancyholograms.api.HologramManager;
import de.oliver.fancyholograms.api.data.TextHologramData;
import de.oliver.fancyholograms.api.data.property.Visibility;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.rexsystems.rexparkour.Main;
import me.rexsystems.rexparkour.data.Parkour;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class StatsHologramManager {

	private static final String PREFIX = "aparkour_stats_";

	private final Main main;

	public StatsHologramManager(Main main) {
		this.main = main;
	}

	public void loadStatsHolograms(Player p) {
		if (main.isHologramsEnabled()) {
			for (String parkour : main.getParkourHandler().getParkours().keySet()) {
				loadStatsHologram(p, parkour);
			}
		}
	}

	public void loadStatsHologram(Player p, String id) {
		if (main.isHologramsEnabled()) {
			Parkour parkour = main.getParkourHandler().getParkours().get(id);
			if (parkour.getStatsHologram() != null) {
				List<String> lines = new ArrayList<>();
				lines.add(main.getLanguageHandler().getMessage("Holograms.Stats.Line1"));
				lines.add(main.getLanguageHandler().getMessage("Holograms.Stats.Line2"));
				lines.replaceAll(s -> s.replaceAll("%player%", main.getPlayerDataHandler().getPlayerName(p.getWorld(), p.getName()))
						.replaceAll("%time%", ColorManager.translate(main.getLanguageHandler().getMessage("Times.Loading")))
						.replaceAll("%parkour%", parkour.getName()));

				String name = PREFIX + p.getUniqueId() + "_" + parkour.getId();
				TextHologramData data = new TextHologramData(name, parkour.getStatsHologram().clone().add(0.5D, 2.0D, 0.5D));
				data.setText(lines);
				data.setVisibility(Visibility.MANUAL);
				data.setPersistent(false);

				HologramManager manager = FancyHologramsPlugin.get().getHologramManager();
				Hologram hologram = manager.create(data);
				manager.addHologram(hologram);
				hologram.forceShowHologram(p);

				main.getPlayerDataHandler().getData(p).getHolograms().put(parkour.getId(), hologram);
			}
		}
	}

	public void reloadStatsHolograms(Player p) {
		if (main.isHologramsEnabled()) {
			for (String parkour : main.getParkourHandler().getParkours().keySet()) {
				reloadStatsHologram(p, parkour);
			}
		}
	}

	public void reloadStatsHologram(Player p, String id) {
		if (main.isHologramsEnabled()) {
			Parkour parkour = main.getParkourHandler().getParkours().get(id);
			if (!haveParkourData(p, id)) return;
			if (main.getPlayerDataHandler().getData(p).getHolograms().containsKey(parkour.getId())) {
				Hologram hologram = main.getPlayerDataHandler().getData(p).getHolograms().get(parkour.getId());
				long bestTime = main.getPlayerDataHandler().getData(p).getBestTimes().get(parkour.getId());
				List<String> lines = getLines(parkour, p, bestTime);
				TextHologramData data = (TextHologramData) hologram.getData();
				data.setText(lines);
				hologram.forceUpdate();
			}
		}
	}

	public boolean haveParkourData(Player p, String id) {
		Parkour parkour = main.getParkourHandler().getParkours().get(id);
		if (p == null || !p.isOnline()) return false;
		if (parkour == null) return false;
		if (main.getPlayerDataHandler().getData(p) == null) return false;
		return main.getPlayerDataHandler().getData(p).getBestTimes().containsKey(parkour.getId());
	}

	public List<String> getLines(Parkour parkour, Player p, long bestTime) {
		List<String> lines = new ArrayList<>();
		String noBestTime = main.getLanguageHandler().getMessage("Times.NoBestTime");
		lines.add(main.getLanguageHandler().getMessage("Holograms.Stats.Line1"));
		lines.add(main.getLanguageHandler().getMessage("Holograms.Stats.Line2"));
		if (bestTime != 0) {
			lines.replaceAll(s -> s.replaceAll("%player%", main.getPlayerDataHandler().getPlayerName(p.getWorld(), p.getName()))
					.replaceAll("%time%", main.getTimerManager().millisToString(main.getLanguageHandler().getMessage("Timer.Formats.ParkourTimer"), bestTime))
					.replaceAll("%parkour%", parkour.getName()));
		} else {
			lines.replaceAll(s -> s.replaceAll("%player%", main.getPlayerDataHandler().getPlayerName(p.getWorld(), p.getName()))
					.replaceAll("%time%", noBestTime)
					.replaceAll("%parkour%", parkour.getName()));
		}
		return lines;
	}

	public void removeStatsHolograms(Player p) {
		if (main.isHologramsEnabled()) {
			HologramManager manager = FancyHologramsPlugin.get().getHologramManager();
			for (Parkour parkour : main.getParkourHandler().getParkours().values()) {
				if (parkour.getStatsHologram() != null) {
					removeStatsHologram(p, parkour.getId());
				}
			}
			main.getPlayerDataHandler().getData(p).getHolograms().clear();
		}
	}

	public void removeStatsHologram(Player p, String id) {
		if (main.isHologramsEnabled()) {
			if (main.getPlayerDataHandler().getData(p).getHolograms().containsKey(id)) {
				Hologram h = main.getPlayerDataHandler().getData(p).getHolograms().get(id);
				FancyHologramsPlugin.get().getHologramManager().removeHologram(h);
				main.getPlayerDataHandler().getData(p).getHolograms().remove(id);
			}
		}
	}

	public void reloadStatsHolograms() {
		if (main.isHologramsEnabled()) {
			HologramManager manager = FancyHologramsPlugin.get().getHologramManager();
			for (Hologram h : manager.getHolograms()) {
				if (h.getData().getName().startsWith(PREFIX)) {
					manager.removeHologram(h);
				}
			}
		}
	}
}
