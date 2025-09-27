package at.timo.essenceScoreboard;

import at.timo.essenceScoreboard.listeners.JoinQuit_listener;
import at.timo.essenceScoreboard.mysql.MySQLManager;
import at.timo.essenceScoreboard.tablist.TabListManager;
import at.timo.essenceScoreboard.utils.PREFIX;
import at.timo.essenceScoreboard.utils.ScoreboardManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Logger;

public final class EssenceScoreboard extends JavaPlugin {

    private static EssenceScoreboard instance;
    private MySQLManager mySQLManager;
    private TabListManager tabListManager;
    private ScoreboardManager scoreboardManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        Logger logger = Bukkit.getLogger();
        tabListManager = new TabListManager();

        String dbHost = getConfig().getString("database.host");
        int dbPort = getConfig().getInt("database.port");
        String dbUsername = getConfig().getString("database.username");
        String dbPassword = getConfig().getString("database.password");
        String dbName = getConfig().getString("database.database-name");

        try {
            mySQLManager = new MySQLManager(
                    "jdbc:mysql://" + dbHost + ":" + dbPort + "/" + dbName,
                    dbUsername,
                    dbPassword,
                    logger
            );
            Bukkit.getConsoleSender().sendMessage(PREFIX.MYSQL + "§aMySQL-Verbindung erfolgreich!");
        } catch (Exception e) {
            Bukkit.getConsoleSender().sendMessage(PREFIX.MYSQL + "§cFehler bei der MySQL-Verbindung: " + e.getMessage());
            getServer().getPluginManager().disablePlugin(this);
        }


        //Listener Register
        PluginManager plm = Bukkit.getPluginManager();
        plm.registerEvents(new JoinQuit_listener(), this);


        Bukkit.getConsoleSender().sendMessage(PREFIX.ESSENCESCOREBOARD + "§aDas Plugin wurde erfolgreich geladen!");
    }

    @Override
    public void onDisable() {
        Bukkit.getConsoleSender().sendMessage(PREFIX.ESSENCESCOREBOARD + "§cDas Plugin wurde erfolgreich entladen!");
    }


    public static EssenceScoreboard getInstance() {
        return instance;
    }

    public MySQLManager getMySQLManager() {
        return mySQLManager;
    }

    public TabListManager getTabListManager() {
        return tabListManager;
    }

    public ScoreboardManager getScoreboardManager() {
        return scoreboardManager;
    }
}
