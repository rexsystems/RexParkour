package me.rexsystems.rexparkour.database;

import me.rexsystems.rexparkour.Main;
import me.rexsystems.rexparkour.database.types.Database;
import me.rexsystems.rexparkour.database.types.MySQL;
import me.rexsystems.rexparkour.database.types.SQLite;
import me.rexsystems.rexparkour.managers.ColorManager;

public class DatabaseHandler {

	private Database database;

	private final Main main;

	public DatabaseHandler(Main main) {
		this.main = main;
		if(main.getConfig().getBoolean("MySQL.Enabled")) {
			database = new MySQL(main);
		} else {
			database = new SQLite(main);
		}
	}

	public void openConnection() {
		Main.log.sendMessage(ColorManager.translate("  &eLoading database:"));
		database.open();
	}

	public void changeToSQLite() {
		database = new SQLite(main);
		database.open();
	}

	public Database getDatabase() { return database; }

}
