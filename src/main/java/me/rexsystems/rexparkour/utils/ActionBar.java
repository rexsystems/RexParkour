/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2020 Crypto Morin
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED,
 * INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR
 * PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE
 * FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE,
 * ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package me.rexsystems.rexparkour.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Objects;
import java.util.concurrent.Callable;

/**
 * Action bar utility using Paper's Adventure API (1.21+).
 * Messages support legacy color codes (§ or &).
 */
public class ActionBar {

	private static final LegacyComponentSerializer LEGACY_SECTION = LegacyComponentSerializer.legacySection();
	private static final LegacyComponentSerializer LEGACY_AMPERSAND = LegacyComponentSerializer.legacyAmpersand();

	/**
	 * Sends an action bar to a player.
	 * Safe to call from async; sends on main thread.
	 */
	public static void sendActionBar(Player player, String message) {
		Objects.requireNonNull(player, "Cannot send action bar to null player");
		if (message == null) return;

		Component component = message.contains("&") && !message.contains("§")
				? LEGACY_AMPERSAND.deserialize(message)
				: LEGACY_SECTION.deserialize(message);

		if (!Bukkit.isPrimaryThread()) {
			JavaPlugin plugin = (JavaPlugin) Bukkit.getPluginManager().getPlugin("RexParkour");
			if (plugin != null) {
				Bukkit.getScheduler().runTask(plugin, () -> player.sendActionBar(component));
			} else {
				player.sendActionBar(component);
			}
			return;
		}
		player.sendActionBar(component);
	}

	public static void sendPlayersActionBar(String message) {
		for (Player player : Bukkit.getOnlinePlayers()) sendActionBar(player, message);
	}

	public static void sendActionBarWhile(JavaPlugin plugin, Player player, String message, Callable<Boolean> callable) {
		new BukkitRunnable() {
			@Override
			public void run() {
				try {
					if (!callable.call()) {
						cancel();
						return;
					}
				} catch (Exception ex) {
					ex.printStackTrace();
				}
				sendActionBar(player, message);
			}
		}.runTaskTimerAsynchronously(plugin, 0L, 40L);
	}

	public static void sendActionBarWhile(JavaPlugin plugin, Player player, Callable<String> message, Callable<Boolean> callable) {
		new BukkitRunnable() {
			@Override
			public void run() {
				try {
					if (!callable.call()) {
						cancel();
						return;
					}
					sendActionBar(player, message.call());
				} catch (Exception ex) {
					ex.printStackTrace();
				}
			}
		}.runTaskTimerAsynchronously(plugin, 0L, 40L);
	}

	public static void sendActionBar(JavaPlugin plugin, Player player, String message, long duration) {
		if (duration < 1) return;
		new BukkitRunnable() {
			long repeater = duration;

			@Override
			public void run() {
				sendActionBar(player, message);
				repeater -= 40L;
				if (repeater - 40L < -20L) cancel();
			}
		}.runTaskTimerAsynchronously(plugin, 0L, 40L);
	}
}
