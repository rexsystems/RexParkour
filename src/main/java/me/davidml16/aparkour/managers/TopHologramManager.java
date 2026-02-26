package me.davidml16.aparkour.managers;

import de.oliver.fancyholograms.api.FancyHologramsPlugin;
import de.oliver.fancyholograms.api.HologramManager;
import de.oliver.fancyholograms.api.data.TextHologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.davidml16.aparkour.Main;
import me.davidml16.aparkour.data.LeaderboardEntry;
import me.davidml16.aparkour.data.Parkour;
import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TopHologramManager {

	private static final String PREFIX_HEADER = "aparkour_top_header_";
	private static final String PREFIX_BODY = "aparkour_top_body_";
	private static final String PREFIX_FOOTER = "aparkour_top_footer_";

	private final Map<String, Hologram> holoHeader;
	private final Map<String, Hologram> holoBody;
	private final Map<String, Hologram> holoFooter;

	private int timeLeft;
	private int reloadInterval;
	private final Main main;

	public TopHologramManager(Main main, int reloadInterval) {
		this.main = main;
		this.reloadInterval = reloadInterval;
		this.holoHeader = new HashMap<>();
		this.holoBody = new HashMap<>();
		this.holoFooter = new HashMap<>();
	}

	public Map<String, Hologram> getHoloHeader() { return holoHeader; }
	public Map<String, Hologram> getHoloBody() { return holoBody; }
	public Map<String, Hologram> getHoloFooter() { return holoFooter; }
	public int getTimeLeft() { return timeLeft; }
	public void setReloadInterval(int reloadInterval) { this.reloadInterval = reloadInterval; }
	public void restartTimeLeft() { this.timeLeft = reloadInterval; }

	public void loadTopHolograms() {
		holoBody.clear();
		holoHeader.clear();
		holoFooter.clear();
		if (main.isHologramsEnabled()) {
			for (String parkour : main.getParkourHandler().getParkours().keySet()) {
				loadTopHologram(parkour);
			}
		}
	}

	public void loadTopHologram(String id) {
		if (main.isHologramsEnabled()) {
			Parkour parkour = main.getParkourHandler().getParkours().get(id);
			main.getDatabaseHandler().getParkourBestTimes(parkour.getId(), 10).thenAccept(leaderboard -> {
				main.getLeaderboardHandler().addLeaderboard(parkour.getId(), leaderboard);
				Bukkit.getScheduler().scheduleSyncDelayedTask(main, () -> {
					if (parkour.getTopHologram() != null) {
						HologramManager manager = FancyHologramsPlugin.get().getHologramManager();

						TextHologramData headerData = new TextHologramData(PREFIX_HEADER + id, parkour.getTopHologram().clone().add(0.5D, 4.5D, 0.5D));
						List<String> headerLines = new ArrayList<>();
						headerLines.add(main.getLanguageHandler().getMessage("Holograms.Top.Header.Line1").replaceAll("%parkour%", parkour.getName()));
						headerLines.add(main.getLanguageHandler().getMessage("Holograms.Top.Header.Line2").replaceAll("%parkour%", parkour.getName()));
						headerData.setText(headerLines);
						headerData.setPersistent(false);
						Hologram header = manager.create(headerData);
						manager.addHologram(header);

						TextHologramData bodyData = new TextHologramData(PREFIX_BODY + id, parkour.getTopHologram().clone().add(0.5D, 3.75D, 0.5D));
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
							for (int j = i; j < 10; j++) {
								bodyLines.add(main.getLanguageHandler().getMessage("Holograms.Top.Body.NoTime").replaceAll("%position%", Integer.toString(j + 1)));
							}
						} else {
							for (int i = 0; i < 10; i++) {
								bodyLines.add(main.getLanguageHandler().getMessage("Holograms.Top.Body.NoTime").replaceAll("%position%", Integer.toString(i + 1)));
							}
						}
						bodyData.setText(bodyLines);
						bodyData.setPersistent(false);
						Hologram body = manager.create(bodyData);
						manager.addHologram(body);

						TextHologramData footerData = new TextHologramData(PREFIX_FOOTER + id, parkour.getTopHologram().clone().add(0.5D, 1D, 0.5D));
						List<String> footerLines = new ArrayList<>();
						footerLines.add(main.getLanguageHandler().getMessage("Holograms.Top.Footer.Line")
								.replaceAll("%time%", main.getTimerManager().millisToString(main.getLanguageHandler().getMessage("Timer.Formats.HologramUpdate"), timeLeft * 1000L)));
						footerData.setText(footerLines);
						footerData.setPersistent(false);
						Hologram footer = manager.create(footerData);
						manager.addHologram(footer);

						holoHeader.put(id, header);
						holoBody.put(id, body);
						holoFooter.put(id, footer);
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
							if (holoFooter.containsKey(parkour.getId())) {
								TextHologramData fd = (TextHologramData) holoFooter.get(parkour.getId()).getData();
								fd.setText(List.of(main.getLanguageHandler().getMessage("Holograms.Top.Footer.Updating")));
								holoFooter.get(parkour.getId()).forceUpdate();
							}
						});
					}
					main.getDatabaseHandler().getParkourBestTimes(parkour.getId(), 10).thenAccept(leaderboard -> {
						main.getLeaderboardHandler().addLeaderboard(parkour.getId(), leaderboard);
						Bukkit.getScheduler().scheduleSyncDelayedTask(main, () -> {
							if (parkour.getTopHologram() != null && holoBody.containsKey(parkour.getId()) && holoFooter.containsKey(parkour.getId())) {
								Hologram body = holoBody.get(parkour.getId());
								TextHologramData bodyData = (TextHologramData) body.getData();
								List<String> bodyLines = new ArrayList<>();
								int i = 0;
								for (; i < leaderboard.size(); i++) {
									LeaderboardEntry e = leaderboard.get(i);
									bodyLines.add(main.getLanguageHandler().getMessage("Holograms.Top.Body.Line")
											.replaceAll("%position%", Integer.toString(i + 1))
											.replaceAll("%player%", main.getPlayerDataHandler().getPlayerName(body.getData().getLocation().getWorld(), e.getName()))
											.replaceAll("%time%", main.getTimerManager().millisToString(main.getLanguageHandler().getMessage("Timer.Formats.ParkourTimer"), e.getTime())));
								}
								for (int j = i; j < 10; j++) {
									bodyLines.add(main.getLanguageHandler().getMessage("Holograms.Top.Body.NoTime").replaceAll("%position%", Integer.toString(j + 1)));
								}
								bodyData.setText(bodyLines);
								body.forceUpdate();
							}
						}, 20L);
					});
				}
				restartTimeLeft();
			}
			Bukkit.getScheduler().runTask(main, () -> {
				for (String parkour : main.getParkourHandler().getParkours().keySet()) {
					if (holoFooter.containsKey(parkour)) {
						TextHologramData fd = (TextHologramData) holoFooter.get(parkour).getData();
						String footerLine = main.getLanguageHandler()
								.getMessage("Holograms.Top.Footer.Line")
								.replaceAll(
										"%time%",
										main.getTimerManager().millisToString(
												main.getLanguageHandler().getMessage("Timer.Formats.HologramUpdate"),
												timeLeft * 1000L
										)
								);
						fd.setText(java.util.Collections.singletonList(footerLine));
						holoFooter.get(parkour).forceUpdate();
					}
				}
			});
			timeLeft--;
		}
	}

	public void removeHologram(String id) {
		if (main.isHologramsEnabled()) {
			HologramManager manager = FancyHologramsPlugin.get().getHologramManager();
			if (holoHeader.containsKey(id)) {
				manager.removeHologram(holoHeader.get(id));
				holoHeader.remove(id);
			}
			if (holoBody.containsKey(id)) {
				manager.removeHologram(holoBody.get(id));
				holoBody.remove(id);
			}
			if (holoFooter.containsKey(id)) {
				manager.removeHologram(holoFooter.get(id));
				holoFooter.remove(id);
			}
		}
	}
}
