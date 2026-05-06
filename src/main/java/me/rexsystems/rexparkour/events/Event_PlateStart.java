package me.rexsystems.rexparkour.events;

import me.rexsystems.rexparkour.Main;
import me.rexsystems.rexparkour.api.events.ParkourStartEvent;
import me.rexsystems.rexparkour.data.Parkour;
import me.rexsystems.rexparkour.managers.ColorManager;
import me.rexsystems.rexparkour.utils.Sounds;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.ArrayList;
import java.util.List;

public class Event_PlateStart implements Listener {

    private final Main main;
    public Event_PlateStart(Main main) {
        this.main = main;
    }

    private final List<Player> cooldown = new ArrayList<>();

    @EventHandler
    public void Plate(PlayerInteractEvent e) {
        final Player p = e.getPlayer();
        Action action = e.getAction();

        if (action == Action.PHYSICAL) {
            if (e.getClickedBlock().getType() == Material.HEAVY_WEIGHTED_PRESSURE_PLATE) {

                Parkour parkour = main.getParkourHandler().getParkourByLocation(e.getClickedBlock().getLocation());

                if (parkour == null) return;

                e.setCancelled(true);

                if (!parkour.getCheckpointLocations().contains(e.getClickedBlock().getLocation())) {
                    if (e.getClickedBlock().getLocation().equals(parkour.getStart().getLocation())) {
                        if (parkour.isPermissionRequired()) {
                            if (!main.getPlayerDataHandler().playerHasPermission(p, parkour.getPermission())) {
                                if (!cooldown.contains(p)) {
                                    cooldown.add(p);
                                    p.sendMessage(ColorManager.translate(main.getLanguageHandler().getPrefix() + " " + parkour.getPermissionMessage()));
                                    Sounds.playSound(p, p.getLocation(), Sounds.MySound.NOTE_PLING, 10, 0);
                                    Bukkit.getScheduler().runTaskLaterAsynchronously(main, () -> cooldown.remove(p), 40);
                                    return;
                                }
                                return;
                            }
                        }

                        if (!main.getTimerManager().hasPlayerTimer(p)) {
                            String message = main.getLanguageHandler().getMessage("Messages.Started");
                            if(!message.isEmpty())
                                p.sendMessage(message);

                            main.getSoundUtil().playStart(p);

                            if (main.isParkourItemsEnabled()) {
                                main.getPlayerDataHandler().savePlayerInventory(p);
                                if (!parkour.getCheckpoints().isEmpty()) {
                                    p.getInventory().setItem(3, main.getParkourItems().getRestartItem());
                                    p.getInventory().setItem(5, main.getParkourItems().getCheckpointItem());
                                } else {
                                    p.getInventory().setItem(4, main.getParkourItems().getRestartItem());
                                }
                            }

                            p.setFlying(false);

                            main.getTitleUtil().sendStartTitle(p, parkour);

                            main.getSessionHandler().createSession(p, parkour);

                            Bukkit.getPluginManager().callEvent(new ParkourStartEvent(p, parkour));
                        }
                    }
                }
            }
        }
    }

}
