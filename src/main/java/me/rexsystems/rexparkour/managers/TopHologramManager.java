package me.rexsystems.rexparkour.managers;

import de.oliver.fancyholograms.api.FancyHologramsPlugin;
import de.oliver.fancyholograms.api.HologramManager;
import de.oliver.fancyholograms.api.data.TextHologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.rexsystems.rexparkour.Main;
import me.rexsystems.rexparkour.data.LeaderboardEntry;
import me.rexsystems.rexparkour.data.Parkour;
import org.bukkit.Bukkit;
import org.bukkit.entity.Display;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TopHologramManager {

	private static final String PREFIX_TOP = "aparkour_top_";

	/** Single hologram per parkour (header + body + footer in one, like HolographicDisplays). */
	private final Map<String, Hologram> topHolograms;

	private int timeLeft;
	private int reloadInterval;
	private final Main main;

	public TopHologramManager(Main main, int reloadInterval) {
		this.main = main;
		this.reloadInterval = reloadInterval;
		this.topHolograms = new HashMap<>();
	}

	public Map<String, Hologram> getTopHolograms() { return topHolograms; }
	public int getTimeLeft() { return timeLeft; }
	public void setReloadInterval(int reloadInterval) { this.reloadInterval = reloadInterval; }
	public void restartTimeLeft() { this.timeLeft = reloadInterval; }

	private int getTopTimesEntries() {
		return Math.min(10, Math.max(1, main.getConfig().getInt("Hologram.TopTimesEntries", 10)));
	}

	public void loadTopHolograms() {
		topHolograms.clear();
		if (main.isHologramsEnabled()) {
			for (String parkour : main.getParkourHandler().getParkours().keySet()) {
				loadTopHologram(parkour);
			}
		}
	}

	/** Builds all lines for one top hologram. FancyHolograms: index 0 = top, lines stack downward. Order: header, body 1..10, footer. */
	private List<String> buildTopHologramLines(Parkour parkour, java.util.List<LeaderboardEntry> leaderboard, String footerLine) {
		String headerLine1 = main.getLanguageHandler().getMessage("Holograms.Top.Header.Line1").replaceAll("%parkour%", parkour.getName());
		String headerLine2 = main.getLanguageHandler().getMessage("Holograms.Top.Header.Line2").replaceAll("%parkour%", parkour.getName());

		List<String> bodyLines = new ArrayList<>();
		if (leaderboard != null) {
			int i = 0;
			for (LeaderboardEntry entry : leaderboard) {
				bodyLines.add(main.getLanguageHandler().getMessage("Holograms.Top.Body.Line")
						.replaceAll("%player%", main.getPlayerDataHandler().getPlayerName(parkour.getTopHologram().getWorld(), entry.getName()))
						.replaceAll("%position%", Integer.toString(i + 1))
						.replaceAll("%time%", main.getTimerManager().millisToString(main.getLanguageHandler().getMessage("Timer.Formats.ParkourTimer"), entry.getTime())));
				i++;
			}
			int entries = getTopTimesEntries();
			for (int j = bodyLines.size(); j < entries; j++) {
				bodyLines.add(main.getLanguageHandler().getMessage("Holograms.Top.Body.NoTime").replaceAll("%position%", Integer.toString(j + 1)));
			}
		} else {
			int entries = getTopTimesEntries();
			for (int i = 0; i < entries; i++) {
				bodyLines.add(main.getLanguageHandler().getMessage("Holograms.Top.Body.NoTime").replaceAll("%position%", Integer.toString(i + 1)));
			}
		}

		List<String> lines = new ArrayList<>();
		lines.add(headerLine1);
		lines.add(headerLine2);
		lines.addAll(bodyLines);
		lines.add(footerLine);
		return lines;
	}

	public void loadTopHologram(String id) {
		if (main.isHologramsEnabled()) {
			Parkour parkour = main.getParkourHandler().getParkours().get(id);
			main.getDatabaseHandler().getParkourBestTimes(parkour.getId(), getTopTimesEntries()).thenAccept(leaderboard -> {
				main.getLeaderboardHandler().addLeaderboard(parkour.getId(), leaderboard);
				Bukkit.getScheduler().scheduleSyncDelayedTask(main, () -> {
					if (parkour.getTopHologram() != null) {
						HologramManager manager = FancyHologramsPlugin.get().getHologramManager();
						String footerLine = main.getLanguageHandler().getMessage("Holograms.Top.Footer.Line")
								.replaceAll("%time%", main.getTimerManager().millisToString(main.getLanguageHandler().getMessage("Timer.Formats.HologramUpdate"), timeLeft * 1000L));
						List<String> lines = buildTopHologramLines(parkour, leaderboard, footerLine);

						TextHologramData data = new TextHologramData(PREFIX_TOP + id, parkour.getTopHologram().clone().add(0.5D, 0.5D, 0.5D));
						data.setText(lines);
						data.setPersistent(false);
						data.setBillboard(main.getConfig().getBoolean("Hologram.TopTimesFacePlayer", true) ? Display.Billboard.CENTER : Display.Billboard.FIXED);
						Hologram hologram = manager.create(data);
						manager.addHologram(hologram);
						topHolograms.put(id, hologram);
					}
				}, 20L);
			});
		}
	}

	public void reloadTopHolograms() {
		if (main.isHologramsEnabled()) {
			if (timeLeft <= 0) {
				for (Parkour parkour : main.getParkourHandler().getParkours().values()) {
					if (parkour.getTopHologram() != null) {
						Bukkit.getScheduler().runTask(main, () -> {
							if (topHolograms.containsKey(parkour.getId())) {
								TextHologramData data = (TextHologramData) topHolograms.get(parkour.getId()).getData();
								List<String> lines = data.getText();
								if (!lines.isEmpty()) {
									List<String> updated = new ArrayList<>(lines);
									updated.set(updated.size() - 1, main.getLanguageHandler().getMessage("Holograms.Top.Footer.Updating"));
									data.setText(updated);
									topHolograms.get(parkour.getId()).forceUpdate();
								}
							}
						});
					}
					main.getDatabaseHandler().getParkourBestTimes(parkour.getId(), getTopTimesEntries()).thenAccept(leaderboard -> {
						main.getLeaderboardHandler().addLeaderboard(parkour.getId(), leaderboard);
						Bukkit.getScheduler().scheduleSyncDelayedTask(main, () -> {
							if (parkour.getTopHologram() != null && topHolograms.containsKey(parkour.getId())) {
								String footerLine = main.getLanguageHandler().getMessage("Holograms.Top.Footer.Line")
										.replaceAll("%time%", main.getTimerManager().millisToString(
												main.getLanguageHandler().getMessage("Timer.Formats.HologramUpdate"),
												timeLeft * 1000L));
								List<String> lines = buildTopHologramLines(parkour, leaderboard, footerLine);
								TextHologramData data = (TextHologramData) topHolograms.get(parkour.getId()).getData();
								data.setText(lines);
								topHolograms.get(parkour.getId()).forceUpdate();
							}
						}, 20L);
					});
				}
				restartTimeLeft();
			}
			Bukkit.getScheduler().runTask(main, () -> {
				for (String parkourId : main.getParkourHandler().getParkours().keySet()) {
					if (topHolograms.containsKey(parkourId)) {
						Parkour parkour = main.getParkourHandler().getParkours().get(parkourId);
						java.util.List<LeaderboardEntry> leaderboard = main.getLeaderboardHandler().getLeaderboard(parkour.getId());
						String footerLine = main.getLanguageHandler()
								.getMessage("Holograms.Top.Footer.Line")
								.replaceAll(
										"%time%",
										main.getTimerManager().millisToString(
												main.getLanguageHandler().getMessage("Timer.Formats.HologramUpdate"),
												timeLeft * 1000L
										)
								);
						List<String> lines = buildTopHologramLines(parkour, leaderboard, footerLine);
						TextHologramData data = (TextHologramData) topHolograms.get(parkourId).getData();
						data.setText(lines);
						topHolograms.get(parkourId).forceUpdate();
					}
				}
			});
			timeLeft--;
		}
	}

	public void removeHologram(String id) {
		if (main.isHologramsEnabled()) {
			HologramManager manager = FancyHologramsPlugin.get().getHologramManager();
			if (topHolograms.containsKey(id)) {
				manager.removeHologram(topHolograms.get(id));
				topHolograms.remove(id);
			}
		}
	}
}
