package me.rexsystems.rexparkour.handlers;

import me.rexsystems.rexparkour.Main;
import me.rexsystems.rexparkour.data.Parkour;
import me.rexsystems.rexparkour.data.Plate;
import me.rexsystems.rexparkour.data.Reward;
import me.rexsystems.rexparkour.data.WalkableBlock;
import me.rexsystems.rexparkour.managers.ColorManager;
import me.rexsystems.rexparkour.utils.ItemBuilder;
import de.oliver.fancyholograms.api.FancyHologramsPlugin;
import de.oliver.fancyholograms.api.HologramManager;
import de.oliver.fancyholograms.api.data.TextHologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.permissions.Permission;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ParkourHandler {

	private final HashMap<String, Parkour> parkours;
	private final HashMap<String, File> parkourFiles;
	private final HashMap<String, YamlConfiguration> parkourConfigs;

	private GameMode parkourGamemode;

	private final Main main;

	public ParkourHandler(Main main) {
		this.main = main;
		this.parkours = new HashMap<>();
		this.parkourFiles = new HashMap<>();
		this.parkourConfigs = new HashMap<>();
		this.parkourGamemode = GameMode.valueOf(this.main.getConfig().getString("ParkourGamemode"));
	}

	public HashMap<String, Parkour> getParkours() {
		return parkours;
	}

	public HashMap<String, File> getParkourFiles() {
		return parkourFiles;
	}

	public HashMap<String, YamlConfiguration> getParkourConfigs() {
		return parkourConfigs;
	}

	public GameMode getParkourGamemode() {
		return parkourGamemode;
	}

	public void setParkourGamemode(GameMode parkourGamemode) {
		this.parkourGamemode = parkourGamemode;
	}

	public boolean createParkour(String id) {
		File file = new File(main.getDataFolder(), "parkours/" + id + ".yml");
		if(!file.exists()) {
			try {
				file.createNewFile();
				parkourFiles.put(id, file);
				parkourConfigs.put(id, YamlConfiguration.loadConfiguration(file));
				return true;
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		return false;
	}

	public boolean removeParkour(String id) {
		if(parkourFiles.containsKey(id) && parkourConfigs.containsKey(id)) {
			File file = parkourFiles.get(id);
			file.delete();
			parkourFiles.remove(id);
			parkourConfigs.remove(id);
			main.getDatabaseHandler().deleteParkourRows(id);
			return true;
		}
		return false;
	}

	public void saveConfig(String id) {
		try {
			File file = parkourFiles.get(id);
			if(file.exists()) {
				parkourConfigs.get(id).save(file);
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public FileConfiguration getConfig(String id) {
		return parkourConfigs.get(id);
	}

	public void loadParkours() {

		parkourConfigs.clear();
		parkourFiles.clear();
		parkours.clear();

		File directory = new File(main.getDataFolder(), "parkours");
		if(!directory.exists()) {
			directory.mkdir();
		}

		Main.log.sendMessage(ColorManager.translate(""));
		Main.log.sendMessage(ColorManager.translate("  &eLoading parkours:"));
		File[] allFiles = new File(main.getDataFolder(), "parkours").listFiles();
		for (File file : allFiles) {
			String id = file.getName().toLowerCase().replace(".yml", "");

			YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
			String name = config.getString("parkour.name");

			parkourFiles.put(id, file);
			parkourConfigs.put(id, config);

			if(!Character.isDigit(id.charAt(0))) {
				if (validParkourData(config)) {
					Location spawn = (Location) config.get("parkour.spawn");
					Location start = (Location) config.get("parkour.start");
					Location end = (Location) config.get("parkour.end");
					Location statsHologram = null;
					Location topHologram = null;

					if (main.isHologramsEnabled()) {
						if ((Location) config.get("parkour.holograms.stats") != null) {
							statsHologram = (Location) config.get("parkour.holograms.stats");
						}

						if ((Location) config.get("parkour.holograms.top") != null) {
							topHologram = (Location) config.get("parkour.holograms.top");
						}
					}

					Parkour parkour = new Parkour(main, id, name, spawn, start, end, statsHologram, topHologram);
					parkours.put(id, parkour);

					if (!config.contains("parkour.icon")) {
						config.set("parkour.icon", "ITEM_FRAME");
					} else {
						Material iconMat = parseIconMaterial(config.getString("parkour.icon"));
						if (iconMat != null) parkour.setIcon(new ItemBuilder(iconMat, 1).toItemStack());
					}

					if (config.contains("parkour.walkableBlocks")) {
						List<WalkableBlock> walkable = getWalkableBlocks(id);
						parkour.setWalkableBlocks(walkable);
						saveWalkableBlocksString(id, walkable);
					}

					if (!config.contains("parkour.rewards")) {
						config.set("parkour.rewards", new ArrayList<>());
					}

					if (!config.contains("parkour.checkpoints")) {
						config.set("parkour.checkpoints", new ArrayList<>());
					}

					if (!config.contains("parkour.permissionRequired")) {
						config.set("parkour.permissionRequired.enabled", false);
						config.set("parkour.permissionRequired.permission", "aparkour.permission." + id);
						config.set("parkour.permissionRequired.message", "&cYou dont have permission to start this parkour!");
					}


					if (config.contains("parkour.permissionRequired")) {
						parkour.setPermissionRequired(config.getBoolean("parkour.permissionRequired.enabled"));
						parkour.setPermission(config.getString("parkour.permissionRequired.permission"));
						parkour.setPermissionMessage(config.getString("parkour.permissionRequired.message"));

						if (main.getServer().getPluginManager().getPermission(parkour.getPermission()) == null) {
							main.getServer().getPluginManager().addPermission(new Permission(parkour.getPermission()));
						}
					}

					if (!config.contains("parkour.checkpointsRequired")) {
						config.set("parkour.checkpointsRequired.enabled", true);
					}

					if (config.contains("parkour.checkpointsRequired")) {
						parkour.setRequireCheckpoints(config.getBoolean("parkour.checkpointsRequired.enabled", true));
					}

					if (!config.contains("parkour.plateHolograms.start")) {
						config.set("parkour.plateHolograms.start.enabled", false);
						config.set("parkour.plateHolograms.start.distanceBelowPlate", 2.5D);
					}

					if (!config.contains("parkour.plateHolograms.end")) {
						config.set("parkour.plateHolograms.end.enabled", false);
						config.set("parkour.plateHolograms.end.distanceBelowPlate", 2.5D);
					}

					if (!config.contains("parkour.plateHolograms.checkpoints")) {
						config.set("parkour.plateHolograms.checkpoints.enabled", false);
						config.set("parkour.plateHolograms.checkpoints.distanceBelowPlate", 2.5D);
					}

					if (!config.contains("parkour.titles.start")) {
						config.set("parkour.titles.start.enabled", false);
					}

					if (!config.contains("parkour.titles.end")) {
						config.set("parkour.titles.end.enabled", false);
					}

					if (!config.contains("parkour.titles.checkpoint")) {
						config.set("parkour.titles.checkpoint.enabled", false);
					}

					saveConfig(id);

					main.getCheckpointsHandler().loadCheckpoints(parkour, config);

					if (config.contains("parkour.plateHolograms")) {
						parkour.getStart().setHologramEnabled(config.getBoolean("parkour.plateHolograms.start.enabled"));
						parkour.getStart().setHologramDistance(config.getDouble("parkour.plateHolograms.start.distanceBelowPlate"));
						parkour.getEnd().setHologramEnabled(config.getBoolean("parkour.plateHolograms.end.enabled"));
						parkour.getEnd().setHologramDistance(config.getDouble("parkour.plateHolograms.end.distanceBelowPlate"));

						if(!parkour.getCheckpoints().isEmpty()) {
							boolean enabled = config.getBoolean("parkour.plateHolograms.checkpoints.enabled");
							double distance = config.getDouble("parkour.plateHolograms.checkpoints.distanceBelowPlate");
							for(Plate checkpoint : parkour.getCheckpoints()) {
								checkpoint.setHologramEnabled(enabled);
								checkpoint.setHologramDistance(distance);
							}
						}
					}

					if (config.contains("parkour.titles.start")) {
						parkour.setStartTitleEnabled(config.getBoolean("parkour.titles.start.enabled"));
					}

					if (config.contains("parkour.titles.end")) {
						parkour.setEndTitleEnabled(config.getBoolean("parkour.titles.end.enabled"));
					}

					if (config.contains("parkour.titles.checkpoint")) {
						parkour.setCheckpointTitleEnabled(config.getBoolean("parkour.titles.checkpoint.enabled"));
					}

					main.getPlateManager().loadPlates(parkour);

					Main.log.sendMessage(ColorManager.translate("    &a'" + name + "' &7- " + (!parkour.getCheckpoints().isEmpty() ? "&a" : "&c") + parkour.getCheckpoints().size() + " checkpoints"));
				} else {
					Main.log.sendMessage(ColorManager.translate("    &c'" + name + "' not loaded because parkour data is not correct!"));
				}
			} else {
				Main.log.sendMessage(ColorManager.translate("    &c'" + name + "' not loaded because parkour id starts with a number!"));
			}
		}
		
		if(parkours.isEmpty())
			Main.log.sendMessage(ColorManager.translate("    &cNo parkour has been loaded!"));
		
		Main.log.sendMessage(ColorManager.translate(""));
	}

	public void loadHolograms() {
		if (main.isHologramsEnabled()) {
			HologramManager manager = FancyHologramsPlugin.get().getHologramManager();
			for (Parkour parkour : parkours.values()) {
				if (parkour.getStart().isHologramEnabled()) {
					Location loc = parkour.getStart().getLocation().clone().add(0.5D, parkour.getStart().getHologramDistance(), 0.5D);
					TextHologramData data = new TextHologramData("aparkour_plate_start_" + parkour.getId(), loc);
					data.setText(List.of(main.getLanguageHandler().getMessage("Holograms.Plates.Start.Line1"), main.getLanguageHandler().getMessage("Holograms.Plates.Start.Line2")));
					data.setPersistent(false);
					Hologram hologram = manager.create(data);
					manager.addHologram(hologram);
					parkour.getStart().setHologram(hologram);
				}
				if (parkour.getEnd().isHologramEnabled()) {
					Location loc = parkour.getEnd().getLocation().clone().add(0.5D, parkour.getEnd().getHologramDistance(), 0.5D);
					TextHologramData data = new TextHologramData("aparkour_plate_end_" + parkour.getId(), loc);
					data.setText(List.of(main.getLanguageHandler().getMessage("Holograms.Plates.End.Line1"), main.getLanguageHandler().getMessage("Holograms.Plates.End.Line2")));
					data.setPersistent(false);
					Hologram hologram = manager.create(data);
					manager.addHologram(hologram);
					parkour.getEnd().setHologram(hologram);
				}
				if (!parkour.getCheckpoints().isEmpty()) {
					int iterator = 1;
					for (Plate checkpoint : parkour.getCheckpoints()) {
						if (checkpoint.isHologramEnabled()) {
							Location loc = checkpoint.getLocation().clone().add(0.5D, checkpoint.getHologramDistance(), 0.5D);
							TextHologramData data = new TextHologramData("aparkour_plate_cp_" + parkour.getId() + "_" + iterator, loc);
							data.setText(List.of(
									main.getLanguageHandler().getMessage("Holograms.Plates.Checkpoint.Line1").replaceAll("%checkpoint%", Integer.toString(iterator)),
									main.getLanguageHandler().getMessage("Holograms.Plates.Checkpoint.Line2").replaceAll("%checkpoint%", Integer.toString(iterator))));
							data.setPersistent(false);
							Hologram hologram = manager.create(data);
							manager.addHologram(hologram);
							checkpoint.setHologram(hologram);
							iterator++;
						}
					}
				}
			}
		}
	}

	public void loadHolograms(Parkour parkour) {
		if (main.isHologramsEnabled()) {
			HologramManager manager = FancyHologramsPlugin.get().getHologramManager();
			if (parkour.getStart().isHologramEnabled()) {
				Location loc = parkour.getStart().getLocation().clone().add(0.5D, parkour.getStart().getHologramDistance(), 0.5D);
				TextHologramData data = new TextHologramData("aparkour_plate_start_" + parkour.getId(), loc);
				data.setText(List.of(main.getLanguageHandler().getMessage("Holograms.Plates.Start.Line1"), main.getLanguageHandler().getMessage("Holograms.Plates.Start.Line2")));
				data.setPersistent(false);
				Hologram hologram = manager.create(data);
				manager.addHologram(hologram);
				parkour.getStart().setHologram(hologram);
			}
			if (parkour.getEnd().isHologramEnabled()) {
				Location loc = parkour.getEnd().getLocation().clone().add(0.5D, parkour.getEnd().getHologramDistance(), 0.5D);
				TextHologramData data = new TextHologramData("aparkour_plate_end_" + parkour.getId(), loc);
				data.setText(List.of(main.getLanguageHandler().getMessage("Holograms.Plates.End.Line1"), main.getLanguageHandler().getMessage("Holograms.Plates.End.Line2")));
				data.setPersistent(false);
				Hologram hologram = manager.create(data);
				manager.addHologram(hologram);
				parkour.getEnd().setHologram(hologram);
			}
			if (!parkour.getCheckpoints().isEmpty()) {
				int iterator = 1;
				for (Plate checkpoint : parkour.getCheckpoints()) {
					if (checkpoint.isHologramEnabled()) {
						Location loc = checkpoint.getLocation().clone().add(0.5D, checkpoint.getHologramDistance(), 0.5D);
						TextHologramData data = new TextHologramData("aparkour_plate_cp_" + parkour.getId() + "_" + iterator, loc);
						data.setText(List.of(
								main.getLanguageHandler().getMessage("Holograms.Plates.Checkpoint.Line1").replaceAll("%checkpoint%", Integer.toString(iterator)),
								main.getLanguageHandler().getMessage("Holograms.Plates.Checkpoint.Line2").replaceAll("%checkpoint%", Integer.toString(iterator))));
						data.setPersistent(false);
						Hologram hologram = manager.create(data);
						manager.addHologram(hologram);
						checkpoint.setHologram(hologram);
						iterator++;
					}
				}
			}
		}
	}

	public void loadCheckpointHologram(Parkour parkour, Plate checkpoint) {
		if (main.isHologramsEnabled()) {
			FileConfiguration config = getConfig(parkour.getId());
			boolean enabled = config.getBoolean("parkour.plateHolograms.checkpoints.enabled");
			double distance = config.getDouble("parkour.plateHolograms.checkpoints.distanceBelowPlate");
			checkpoint.setHologramEnabled(enabled);
			checkpoint.setHologramDistance(distance);
			if (enabled) {
				int num = parkour.getCheckpoints().size();
				Location loc = checkpoint.getLocation().clone().add(0.5D, checkpoint.getHologramDistance(), 0.5D);
				TextHologramData data = new TextHologramData("aparkour_plate_cp_" + parkour.getId() + "_" + num, loc);
				data.setText(List.of(
						main.getLanguageHandler().getMessage("Holograms.Plates.Checkpoint.Line1").replaceAll("%checkpoint%", Integer.toString(num)),
						main.getLanguageHandler().getMessage("Holograms.Plates.Checkpoint.Line2").replaceAll("%checkpoint%", Integer.toString(num))));
				data.setPersistent(false);
				HologramManager manager = FancyHologramsPlugin.get().getHologramManager();
				Hologram hologram = manager.create(data);
				manager.addHologram(hologram);
				checkpoint.setHologram(hologram);
			}
		}
	}

	public void removeCheckpointHolograms(Parkour parkour) {
		if (main.isHologramsEnabled()) {
			HologramManager manager = FancyHologramsPlugin.get().getHologramManager();
			for (Plate checkpoint : parkour.getCheckpoints()) {
				if (checkpoint.isHologramEnabled() && checkpoint.getHologram() != null) {
					manager.removeHologram(checkpoint.getHologram());
				}
			}
		}
	}

	public void loadCheckpointHolograms(Parkour parkour) {
		if (main.isHologramsEnabled()) {
			HologramManager manager = FancyHologramsPlugin.get().getHologramManager();
			int iterator = 1;
			for (Plate checkpoint : parkour.getCheckpoints()) {
				if (checkpoint.isHologramEnabled()) {
					Location loc = checkpoint.getLocation().clone().add(0.5D, checkpoint.getHologramDistance(), 0.5D);
					TextHologramData data = new TextHologramData("aparkour_plate_cp_" + parkour.getId() + "_" + iterator, loc);
					data.setText(List.of(
							main.getLanguageHandler().getMessage("Holograms.Plates.Checkpoint.Line1").replaceAll("%checkpoint%", Integer.toString(iterator)),
							main.getLanguageHandler().getMessage("Holograms.Plates.Checkpoint.Line2").replaceAll("%checkpoint%", Integer.toString(iterator))));
					data.setPersistent(false);
					Hologram hologram = manager.create(data);
					manager.addHologram(hologram);
					checkpoint.setHologram(hologram);
					iterator++;
				}
			}
		}
	}

	public void removeHologram(String id) {
		if (main.isHologramsEnabled()) {
			Parkour parkour = parkours.get(id);
			if (parkour != null) {
				HologramManager manager = FancyHologramsPlugin.get().getHologramManager();
				if (parkour.getStart().isHologramEnabled() && parkour.getStart().getHologram() != null) {
					manager.removeHologram(parkour.getStart().getHologram());
				}
				if (parkour.getEnd().isHologramEnabled() && parkour.getEnd().getHologram() != null) {
					manager.removeHologram(parkour.getEnd().getHologram());
				}
				for (Plate checkpoint : parkour.getCheckpoints()) {
					if (checkpoint.getHologram() != null) {
						manager.removeHologram(checkpoint.getHologram());
					}
				}
			}
		}
	}

	public boolean parkourExists(String id) {
		return parkourFiles.containsKey(id);
	}

	public Parkour getParkourById(String id) {
		for (Parkour parkour : parkours.values()) {
			if (parkour.getId().equalsIgnoreCase(id))
				return parkour;
		}
		return null;
	}

	public Parkour getParkourByLocation(Location loc) {
		for (Parkour parkour : parkours.values()) {
			if (loc.equals(parkour.getStart().getLocation()) ||
					loc.equals(parkour.getEnd().getLocation()) ||
					parkour.getCheckpointLocations().contains(loc))
				return parkour;
		}
		return null;
	}

	/** Parse icon config value: "MATERIAL_NAME" or legacy "id:data" (389:0 = ITEM_FRAME). */
	public static Material parseIconMaterial(String icon) {
		if (icon == null || icon.isEmpty()) return Material.ITEM_FRAME;
		if (icon.contains(":")) {
			try {
				int id = Integer.parseInt(icon.split(":")[0]);
				if (id == 389) return Material.ITEM_FRAME;
			} catch (NumberFormatException ignored) { }
			return Material.ITEM_FRAME;
		}
		Material m = Material.matchMaterial(icon);
		return m != null ? m : Material.ITEM_FRAME;
	}

	public List<WalkableBlock> getWalkableBlocks(String id) {
		List<WalkableBlock> walkable = new ArrayList<>();
		if (parkourConfigs.get(id).contains("parkour.walkableBlocks")) {
			for (String block : parkourConfigs.get(id).getStringList("parkour.walkableBlocks")) {
				String trimmed = block.trim();
				WalkableBlock wb;
				if (trimmed.contains(":")) {
					String[] parts = trimmed.split(":");
					try {
						int legacyId = Integer.parseInt(parts[0]);
						byte data = parts.length >= 2 ? Byte.parseByte(parts[1]) : 0;
						wb = WalkableBlock.fromLegacy(legacyId, data);
					} catch (NumberFormatException e) {
						wb = new WalkableBlock(trimmed);
					}
				} else {
					wb = new WalkableBlock(trimmed);
				}
				if (!walkable.contains(wb)) walkable.add(wb);
			}
		}
		return walkable;
	}

	public List<String> getWalkableBlocksString(List<WalkableBlock> walkable) {
		List<String> list = new ArrayList<>();
		for (WalkableBlock block : walkable) {
			list.add(block.getMaterialKey());
		}
		return list;
	}

	public void saveWalkableBlocksString(String id, List<WalkableBlock> walkable) {
		List<String> list = new ArrayList<>();
		for (WalkableBlock block : walkable) {
			list.add(block.getMaterialKey());
		}
		parkourConfigs.get(id).set("parkour.walkableBlocks", list);
		saveConfig(id);
	}

	public List<Reward> getRewards(String id) {
		List<Reward> rewards = new ArrayList<>();
		FileConfiguration config = parkourConfigs.get(id);
		if (config.contains("parkour.rewards")) {
			if (config.getConfigurationSection("parkour.rewards") != null) {
				for (String rewardid : config.getConfigurationSection("parkour.rewards").getKeys(false)) {
					if(!config.contains("parkour.rewards." + rewardid + ".chance")) {
						config.set("parkour.rewards." + rewardid + ".chance", 100);
						saveConfig(id);
					}
					if (validRewardData(id, rewardid)) {
						String permission = config.getString("parkour.rewards." + rewardid + ".permission");
						String command = config.getString("parkour.rewards." + rewardid + ".command");
						boolean firstTime = config.getBoolean("parkour.rewards." + rewardid + ".firstTime");
						int chance = config.getInt("parkour.rewards." + rewardid + ".chance");
						rewards.add(new Reward(rewardid, permission, command, firstTime, chance));

						if (main.getServer().getPluginManager().getPermission(permission) == null) {
							main.getServer().getPluginManager().addPermission(new Permission(permission));
						}
					}
				}
			}
		}
		return rewards;
	}

	public List<Plate> getCheckpoints(String pid) {
		List<Plate> checkpoints = new ArrayList<>();
		if (parkourConfigs.get(pid).contains("parkour.checkpoints")) {
			if (parkourConfigs.get(pid).getConfigurationSection("parkour.checkpoints") != null) {
				for (String id : parkourConfigs.get(pid).getConfigurationSection("parkour.checkpoints").getKeys(false)) {
					Location loc = (Location) parkourConfigs.get(id).get("parkour.checkpoints." + Integer.parseInt(id));
					checkpoints.add(new Plate(loc));
				}
			}
		}
		return checkpoints;
	}

	public boolean validParkourData(YamlConfiguration config) {
		return config.contains("parkour.spawn")
				&& config.contains("parkour.start")
				&& config.contains("parkour.end");
	}

	private boolean validRewardData(String parkourID, String rewardID) {
		FileConfiguration config = parkourConfigs.get(parkourID);
		return config.contains("parkour.rewards." + rewardID + ".permission")
				&& config.contains("parkour.rewards." + rewardID + ".command")
				&& config.contains("parkour.rewards." + rewardID + ".firstTime")
				&& config.contains("parkour.rewards." + rewardID + ".chance");
	}

	public void resetPlayer(Player p) {
		if(main.getSessionHandler().getSession(p) != null) {
			p.setFlying(false);
			p.setFallDistance(0);
			p.setNoDamageTicks(40);

			if (main.isParkourItemsEnabled()) {
				main.getPlayerDataHandler().restorePlayerInventory(p);
			}

			main.getSessionHandler().getSession(p).getParkour().getPlaying().remove(p.getUniqueId());
			main.getSessionHandler().getSession(p).cancelTimer();
			main.getSessionHandler().removeSession(p);
		}
	}

}
