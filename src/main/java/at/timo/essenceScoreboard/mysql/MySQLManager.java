package at.timo.essenceScoreboard.mysql;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.sql.*;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MySQLManager {

    private final HikariDataSource dataSource;
    private final Logger logger;

    public MySQLManager(String jdbcUrl, String username, String password, Logger logger) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(jdbcUrl);
        config.setUsername(username);
        config.setPassword(password);
        config.setMaximumPoolSize(10);
        config.setConnectionTimeout(30000);

        this.dataSource = new HikariDataSource(config);
        this.logger = logger;

        createTableIfNotExists();
    }

    // Methode zum Erstellen der Tabelle, falls diese noch nicht existiert
    public void createTableIfNotExists() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS playtime_data (" +
                "uuid VARCHAR(36) PRIMARY KEY, " +
                "playtime BIGINT NOT NULL DEFAULT 0" +
                ")";
        try (Connection connection = dataSource.getConnection();
             Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(createTableSQL);
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Fehler beim Erstellen der Tabelle", e);
        }
    }

    // Methode, um die Spielzeit eines Spielers aus der Datenbank abzurufen
    public long getPlaytime(UUID uuid) {
        String query = "SELECT playtime FROM playtime_data WHERE uuid = ?";
        long playtime = 0;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, uuid.toString());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    playtime = resultSet.getLong("playtime");
                } else {
                    //logger.warning("Keine Spielzeit gefunden für UUID: " + uuid);
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Fehler beim Abrufen der Spielzeit für UUID: " + uuid, e);
        }

        return playtime;
    }



    // Methode, um die Spielzeit eines Spielers zu formatieren
    public String getFormattedPlaytime(UUID uuid) {
        long totalSeconds = getPlaytime(uuid); // Spielzeit in Sekunden aus der Datenbank


        // Berechnung der Stunden und Minuten
        long hours = totalSeconds / 3600; // 1 Stunde = 3600 Sekunden
        long minutes = (totalSeconds % 3600) / 60; // 1 Minute = 60 Sekunden


        // Formatierung der Zeit
        StringBuilder formattedTime = new StringBuilder();

        if (hours > 0) {
            formattedTime.append(hours).append(" Stunde").append(hours > 1 ? "n" : "").append(" ");
        }
        if (minutes > 0 || hours > 0) {
            formattedTime.append(minutes).append(" Minute").append(minutes > 1 ? "n" : "");
        }

        // Falls keine Stunden und Minuten vorhanden sind, auf 1 Minute setzen
        if (formattedTime.length() == 0) {
            formattedTime.append("1 Minute");
        }

        return formattedTime.toString().trim();
    }

    public List<Player> getVanishedPlayers() {
        List<Player> vanishedPlayers = new ArrayList<>();

        String query = "SELECT uuid FROM player_vanish WHERE isVanish = true";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                UUID uuid = UUID.fromString(rs.getString("uuid"));
                Player player = Bukkit.getPlayer(uuid);
                if (player != null) {
                    vanishedPlayers.add(player);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return vanishedPlayers;
    }

    public long getBalance(UUID playerUUID) {
        try (Connection connection = dataSource.getConnection()) {
            String selectSQL = "SELECT Balance FROM bank_data WHERE UUID = ?";
            try (PreparedStatement stmt = connection.prepareStatement(selectSQL)) {
                stmt.setString(1, playerUUID.toString());
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getLong("Balance");
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 5000; // Defaultwert, wenn kein Wert gefunden wird
    }

    public String getFormattedBalance(UUID playerUUID) {
        long balance = getBalance(playerUUID);  // Holt das Balance aus der Datenbank
        return formatCurrency(balance);
    }

    private String formatCurrency(long amount) {
        NumberFormat format = NumberFormat.getInstance(Locale.GERMANY);  // Deutsche Formatierung (1.000 statt 1,000)
        String formattedAmount = format.format(amount);  // Formatiert die Zahl
        return formattedAmount + "$";  // Fügt das Währungszeichen hinzu
    }
}
