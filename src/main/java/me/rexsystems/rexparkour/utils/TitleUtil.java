package me.rexsystems.rexparkour.utils;

import com.google.common.base.Strings;
import me.rexsystems.rexparkour.Main;
import me.rexsystems.rexparkour.data.Parkour;
import me.rexsystems.rexparkour.data.ParkourSession;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Objects;


public class TitleUtil implements Listener {

    private final Main main;

    /** 5-arg sendTitle (title, subtitle, fadeIn, stay, fadeOut) - present on 1.11+; null on 1.8 */
    private static final MethodHandle SEND_TITLE_FIVE;

    static {
        MethodHandle five = null;
        try {
            five = MethodHandles.lookup().findVirtual(Player.class, "sendTitle",
                    MethodType.methodType(void.class, String.class, String.class, int.class, int.class, int.class));
        } catch (NoSuchMethodException | IllegalAccessException ignored) {
        }
        SEND_TITLE_FIVE = five;
    }

    public TitleUtil(Main main) {
        this.main = main;
    }

    public void sendStartTitle(Player player, Parkour parkour) {
        if (parkour.isStartTitleEnabled()) {
            String title = main.getLanguageHandler().getMessage("Titles.Start.Title")
                    .replaceAll("%parkour%", parkour.getName());
            String subtitle = main.getLanguageHandler().getMessage("Titles.Start.Subtitle")
                    .replaceAll("%parkour%", parkour.getName());
            sendTitle(player, 5, 20, 5, title, subtitle);
        }
    }

    public void sendEndTitle(Player player, Parkour parkour, String time) {
        if (parkour.isEndTitleEnabled()) {
            String title = main.getLanguageHandler().getMessage("Titles.End.Title")
                    .replaceAll("%parkour%", parkour.getName())
                    .replaceAll("%time%", time)
                    .replaceAll("%endTime%", time);
            String subtitle = main.getLanguageHandler().getMessage("Titles.End.Subtitle")
                    .replaceAll("%parkour%", parkour.getName())
                    .replaceAll("%time%", time)
                    .replaceAll("%endTime%", time);
            sendTitle(player, 5, 20, 5, title, subtitle);
        }
    }

    public void sendCheckpointTitle(Player player, Parkour parkour, ParkourSession session) {
        if (parkour.isCheckpointTitleEnabled()) {
            String title = main.getLanguageHandler().getMessage("Titles.Checkpoint.Title")
                    .replaceAll("%checkpoint%", Integer.toString(session.getLastCheckpoint() + 1))
                    .replaceAll("%parkour%", parkour.getName());
            String subtitle = main.getLanguageHandler().getMessage("Titles.Checkpoint.Subtitle")
                    .replaceAll("%checkpoint%", Integer.toString(session.getLastCheckpoint() + 1))
                    .replaceAll("%parkour%", parkour.getName());
            sendTitle(player, 5, 20, 5, title, subtitle);
        }
    }

    /**
     * Sends a title message with title and subtitle to a player using the Bukkit API (1.11+).
     *
     * @param player   the player to send the title to.
     * @param fadeIn   the amount of ticks for title to fade in.
     * @param stay     the amount of ticks for the title to stay.
     * @param fadeOut  the amount of ticks for the title to fade out.
     * @param title    the title message.
     * @param subtitle the subtitle message.
     */
    public static void sendTitle(Player player,
                                 int fadeIn, int stay, int fadeOut,
                                 String title, String subtitle) {
        Objects.requireNonNull(player, "Cannot send title to null player");
        if (title == null && subtitle == null) return;
        String t = title != null ? ChatColor.translateAlternateColorCodes('&', title) : "";
        String s = subtitle != null ? ChatColor.translateAlternateColorCodes('&', subtitle) : "";
        try {
            if (SEND_TITLE_FIVE != null) {
                SEND_TITLE_FIVE.invoke(player, t, s, fadeIn, stay, fadeOut);
            } else {
                player.sendTitle(t, s);
            }
        } catch (Throwable e) {
            player.sendTitle(t, s);
        }
    }

    /**
     * Sends a title message with title and subtitle with normal
     * fade in, stay and fade out time to a player.
     *
     * @param player   the player to send the title to.
     * @param title    the title message.
     * @param subtitle the subtitle message.
     * @see #sendTitle(Player, int, int, int, String, String)
     * @since 1.0.0
     */
    public static void sendTitle(Player player, String title, String subtitle) {
        sendTitle(player, 10, 20, 10, title, subtitle);
    }

    /**
     * Parses and sends a title from the config.
     * The configuration section must at least
     * contain {@code title} or {@code subtitle}
     *
     * <p>
     * <b>Example:</b>
     * <blockquote><pre>
     *     ConfigurationSection titleSection = plugin.getConfig().getConfigurationSection("restart-title");
     *     Titles.sendTitle(player, titleSection);
     * </pre></blockquote>
     *
     * @param player the player to send the title to.
     * @param config the configuration section to parse the title properties from.
     * @since 1.0.0
     */
    public static void sendTitle(Player player, ConfigurationSection config) {
        String title = config.getString("title");
        String subtitle = config.getString("subtitle");

        int fadeIn = config.getInt("fade-in");
        int stay = config.getInt("stay");
        int fadeOut = config.getInt("fade-out");

        if (fadeIn < 1) fadeIn = 10;
        if (stay < 1) stay = 20;
        if (fadeOut < 1) fadeOut = 10;

        sendTitle(player, fadeIn, stay, fadeOut, title, subtitle);
    }

    /**
     * Clears the title and subtitle message from the player's screen.
     *
     * @param player the player to clear the title from.
     */
    public static void clearTitle(Player player) {
        Objects.requireNonNull(player, "Cannot clear title from null player");
        player.resetTitle();
    }

    /**
     * Changes the tablist header and footer message for a player.
     * This is not fully completed as it's not used alot.
     *
     * @param player the player to change the tablist for.
     * @param header the header of the tablist.
     * @param footer the footer of the tablist.
     * @since 1.0.0
     */
    public static void sendTabList(Player player, String header, String footer) {
        Objects.requireNonNull(player, "Cannot update tab for null player");
        header = Strings.isNullOrEmpty(header) ?
                "" : StringUtils.replace(ChatColor.translateAlternateColorCodes('&', header), "%player%", player.getDisplayName());
        footer = Strings.isNullOrEmpty(footer) ?
                "" : StringUtils.replace(ChatColor.translateAlternateColorCodes('&', footer), "%player%", player.getDisplayName());

        try {
            if (ReflectionUtils.VERSION.isEmpty()) return;
            Class<?> icbc = ReflectionUtils.getNMSClass("IChatBaseComponent");
            if (icbc == null) return;
            Method chatComponentBuilderMethod = icbc.getDeclaredClasses()[0].getMethod("a", String.class);
            Object tabHeader = chatComponentBuilderMethod.invoke(null, "{\"text\":\"" + header + "\"}");
            Object tabFooter = chatComponentBuilderMethod.invoke(null, "{\"text\":\"" + footer + "\"}");
            Object packet = ReflectionUtils.getNMSClass("PacketPlayOutPlayerListHeaderFooter").getConstructor().newInstance();

            Field aField;
            Field bField;
            try {
                aField = packet.getClass().getDeclaredField("a");
                bField = packet.getClass().getDeclaredField("b");
            } catch (Exception ex) {
                aField = packet.getClass().getDeclaredField("header");
                bField = packet.getClass().getDeclaredField("footer");
            }

            aField.setAccessible(true);
            aField.set(packet, tabHeader);

            bField.setAccessible(true);
            bField.set(packet, tabFooter);

            ReflectionUtils.sendPacket(player, packet);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

}