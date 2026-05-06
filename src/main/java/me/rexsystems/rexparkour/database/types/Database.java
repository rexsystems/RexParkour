package me.rexsystems.rexparkour.database.types;

import me.rexsystems.rexparkour.data.LeaderboardEntry;
import org.bukkit.entity.Player;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface Database {

    void close();

    void open();

    void loadTables();

    void deleteParkourRows(String parkour);

    boolean hasData(UUID uuid, String parkour) throws SQLException;

    void createData(UUID uuid, String parkour) throws SQLException;

    boolean hasName(Player p) throws SQLException;

    void updatePlayerName(Player p);

    String getPlayerName(String uuid) throws SQLException;

    String getPlayerUUID(String name) throws SQLException;

    Long getLastTime(UUID uuid, String parkour) throws SQLException;

    Long getBestTime(UUID uuid, String parkour) throws SQLException;

    void setTimes(UUID uuid, Long lastTime, Long bestTime, String parkour);

    CompletableFuture<Map<String, Long>> getPlayerLastTimes(UUID uuid);

    CompletableFuture<Map<String, Long>> getPlayerBestTimes(UUID uuid);

    CompletableFuture<List<LeaderboardEntry>> getParkourBestTimes(String id, int amount);

}
