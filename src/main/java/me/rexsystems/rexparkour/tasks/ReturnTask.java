package me.rexsystems.rexparkour.tasks;

import me.rexsystems.rexparkour.Main;
import me.rexsystems.rexparkour.api.events.ParkourCheckpointEvent;
import me.rexsystems.rexparkour.api.events.ParkourReturnEvent;
import me.rexsystems.rexparkour.data.ParkourSession;
import me.rexsystems.rexparkour.utils.WalkableBlocksUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;

public class ReturnTask {

    private int id;

    private final Main main;
    public ReturnTask(Main main) {
        this.main = main;
    }

    class Task implements Runnable {
        @SuppressWarnings("deprecation")
        @Override
        public void run() {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (main.getTimerManager().hasPlayerTimer(p)) {
                    ParkourSession session = main.getSessionHandler().getSession(p);

                    if (session.getParkour().getWalkableBlocks().isEmpty()) continue;

                    Block block = p.getLocation().getY() % 1 == 0 ? p.getLocation().getBlock().getRelative(BlockFace.DOWN) : p.getLocation().getBlock();

                    if ((WalkableBlocksUtil.noContainsWalkable(session.getParkour().getWalkableBlocks(), block.getType()) && block.getType() != Material.HEAVY_WEIGHTED_PRESSURE_PLATE && block.getType() != Material.LIGHT_WEIGHTED_PRESSURE_PLATE && block.getType() != Material.AIR)) {
                        Bukkit.getScheduler().scheduleSyncDelayedTask(main, () -> {
                            if (main.getTimerManager().hasPlayerTimer(p)) {

                                p.setFlying(false);

                                if(session.getLastCheckpoint() < 0) {
                                    String message = main.getLanguageHandler().getMessage("Messages.Return");
                                    if(!message.isEmpty())
                                        p.sendMessage(message);

                                    if(main.isKickParkourOnFail()) {
                                        main.getParkourHandler().resetPlayer(p);
                                        p.teleport(session.getParkour().getSpawn());
                                    } else {
                                        Location loc = session.getParkour().getStart().getLocation().clone();
                                        loc.add(0.5, 0, 0.5);
                                        loc.setPitch(p.getLocation().getPitch());
                                        loc.setYaw(p.getLocation().getYaw());
                                        p.teleport(loc);
                                    }

                                    Bukkit.getPluginManager().callEvent(new ParkourReturnEvent(p, session.getParkour()));
                                } else if (session.getLastCheckpoint() >= 0) {
                                    p.teleport(session.getLastCheckpointLocation());

                                    String message = main.getLanguageHandler().getMessage("Messages.ReturnCheckpoint");
                                    if(!message.isEmpty())
                                        p.sendMessage(message.replaceAll("%checkpoint%", Integer.toString(session.getLastCheckpoint() + 1)));

                                    Bukkit.getPluginManager().callEvent(new ParkourCheckpointEvent(p, session.getParkour()));
                                }

                                main.getSoundUtil().playReturn(p);

                                p.setFallDistance(0);
                                p.setNoDamageTicks(40);
                            }
                        });
                    } else if (p.isFlying()) {
                        if (main.getConfig().getBoolean("ReturnOnFly.Enabled")) {
                            Bukkit.getScheduler().scheduleSyncDelayedTask(main, () -> {
                                if (main.getTimerManager().hasPlayerTimer(p)) {
                                    p.teleport(session.getParkour().getSpawn());

                                    String message = main.getLanguageHandler().getMessage("Messages.Fly");
                                    if(!message.isEmpty())
                                        p.sendMessage(message);

                                    main.getParkourHandler().resetPlayer(p);

                                    main.getSoundUtil().playFly(p);

                                    Bukkit.getPluginManager().callEvent(new ParkourReturnEvent(p, session.getParkour()));
                                }
                            });
                        }
                    }
                }
            }
        }
    }

    public int getId() {
        return id;
    }

    @SuppressWarnings("deprecation")
    public void start() {
        id = Bukkit.getServer().getScheduler().scheduleAsyncRepeatingTask(main, new Task(), 0L, 2);
    }

    public void stop() {
        Bukkit.getServer().getScheduler().cancelTask(id);
    }

}
