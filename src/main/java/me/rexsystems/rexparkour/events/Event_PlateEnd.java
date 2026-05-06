package me.rexsystems.rexparkour.events;

import me.rexsystems.rexparkour.Main;
import me.rexsystems.rexparkour.api.events.ParkourEndEvent;
import me.rexsystems.rexparkour.data.Parkour;
import me.rexsystems.rexparkour.data.ParkourSession;
import me.rexsystems.rexparkour.data.Profile;
import me.rexsystems.rexparkour.utils.RandomFirework;
import me.rexsystems.rexparkour.utils.Sounds;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.ArrayList;
import java.util.List;

public class Event_PlateEnd implements Listener {

	private final Main main;
	public Event_PlateEnd(Main main) {
		this.main = main;
	}

	private final List<Player> cooldown = new ArrayList<>();

	@EventHandler
	public void Plate(PlayerInteractEvent e) {
		final Player p = e.getPlayer();
		Action action = e.getAction();

		if (action == Action.PHYSICAL) {
			if (e.getClickedBlock().getType() == Material.LIGHT_WEIGHTED_PRESSURE_PLATE) {

				Parkour parkour = main.getParkourHandler().getParkourByLocation(e.getClickedBlock().getLocation());

				if (parkour == null) return;

				e.setCancelled(true);

				ParkourSession session = main.getSessionHandler().getSession(p);

				if (e.getClickedBlock().getLocation().equals(parkour.getEnd().getLocation())) {
					if (session == null) return;
					if (parkour != session.getParkour()) return;

					if (main.getTimerManager().hasPlayerTimer(p)) {

							if(parkour.isRequireCheckpoints()) {
								if (session.getLastCheckpoint() != (parkour.getCheckpoints().size() - 1)) {
									if (!cooldown.contains(p)) {
										cooldown.add(p);
										String message = main.getLanguageHandler().getMessage("Messages.NeedCheckpoint");
										if (!message.isEmpty())
										p.sendMessage(message);
										Sounds.playSound(p, p.getLocation(), Sounds.MySound.NOTE_PLING, 10, 0);
										Bukkit.getScheduler().runTaskLaterAsynchronously(main, () -> cooldown.remove(p), 40);
									}
									return;
								}
							}

							Profile profile = main.getPlayerDataHandler().getData(p);

							long total = session.getLiveTime();

							main.getSoundUtil().playEnd(p);

							main.getTitleUtil().sendEndTitle(p, parkour, main.getTimerManager().millisToString(main.getLanguageHandler().getMessage("Timer.Formats.ParkourTimer"), total));

							String end = main.getLanguageHandler().getMessage("EndMessage.Normal");
							if(!end.isEmpty())
								p.sendMessage(end
										.replace("%endTime%", main.getTimerManager().millisToString(main.getLanguageHandler().getMessage("Timer.Formats.ParkourTimer"),total)));

							if (profile.getBestTimes().get(parkour.getId()) == 0 && profile.getLastTimes().get(parkour.getId()) == 0) {
								String message = main.getLanguageHandler().getMessage("EndMessage.FirstTime");
								if(!message.isEmpty())
									p.sendMessage(message.replace("%endTime%", main.getTimerManager().millisToString(main.getLanguageHandler().getMessage("Timer.Formats.ParkourTimer"),total)));
								main.getRewardHandler().giveParkourRewards(p, parkour.getId(), true);
							}

							profile.setLastTime(total, parkour.getId());
							if (profile.getBestTimes().get(parkour.getId()) == 0) {
								profile.setBestTime(total, parkour.getId());
							}

							main.getParkourHandler().resetPlayer(p);

							main.getRewardHandler().giveParkourRewards(p, parkour.getId(), false);

							if (main.getConfig().getBoolean("TpToParkourSpawn.Enabled")) {
								p.teleport(parkour.getSpawn());
							}

							if (main.getConfig().getBoolean("Firework.Enabled")) {
								RandomFirework.launchRandomFirework(p.getLocation());
							}

							if (profile.isBestTime(total, parkour.getId())) {
								Player eplayer = e.getPlayer();
								long bestTotal = profile.getBestTimes().get(parkour.getId()) - total;

								String record = main.getLanguageHandler().getMessage("EndMessage.Record");

								profile.setBestTime(total, parkour.getId());

								if(!record.isEmpty())
									eplayer.sendMessage(ChatColor.translateAlternateColorCodes('&', record)
											.replace("%recordTime%", main.getTimerManager().millisToString(main.getLanguageHandler().getMessage("Timer.Formats.ParkourTimer"),bestTotal)));
							}

							profile.save(parkour.getId());

							main.getStatsHologramManager().reloadStatsHologram(p, parkour.getId());

							Bukkit.getPluginManager().callEvent(new ParkourEndEvent(p, parkour));

					}
				}
			}
		}
	}

}
