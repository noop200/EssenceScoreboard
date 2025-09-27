package at.timo.essenceScoreboard.scoreboards;

//import at.timo.essenceScoreboard.EssenceScoreboard;
import at.timo.essenceScoreboard.EssenceScoreboard;
import at.timo.essenceScoreboard.mysql.MySQLManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
/*/
public class ServerScoreboard {

    private int socialID;

    public ServerScoreboard(Player player) {
        super(player, "§6§lSurvivalServer.eu"); // Anzeige-Name im Sidebar setzen
        this.socialID = 0; // Start-ID
        runScoreboardUpdater();
    }

    public void update() {
        updateScoreboardData();
    }

    private void runScoreboardUpdater() {
        new BukkitRunnable() {
            @Override
            public void run() {
                updateScoreboardData();
                socialID = (socialID + 1) % 4; // SocialID zwischen 0 und 3
            }
        }.runTaskTimerAsynchronously(EssenceScoreboard.getInstance(), 0, 20); // Alle 20 Ticks aktualisieren
    }

    private void updateScoreboardData() {
        for (String entry : scoreboard.getEntries()) {
            scoreboard.resetScores(entry);
        }

        MySQLManager mySQLManager = EssenceScoreboard.getInstance().getMySQLManager();
        String rank = getRank(player);
        String formattedMoney = mySQLManager.getFormattedBalance(player.getUniqueId());
        String formattedPlaytime = mySQLManager.getFormattedPlaytime(player.getUniqueId());

        int online = getOnlinePlayersWithVanished(mySQLManager);
        int maxPlayers = Bukkit.getMaxPlayers();
        String serverName = EssenceScoreboard.getInstance().getConfig().getString("server", "§cerror");

        objective.getScore(ChatColor.LIGHT_PURPLE.toString()).setScore(14);
        objective.getScore("§3§l➔ Server").setScore(13);
        objective.getScore("§e" + serverName).setScore(12);
        objective.getScore(ChatColor.GREEN.toString()).setScore(11);
        objective.getScore("§3§l➔ Kontostand").setScore(10);
        objective.getScore("§e" + formattedMoney).setScore(9);
        objective.getScore(ChatColor.DARK_PURPLE.toString()).setScore(8);
        objective.getScore("§3§l➔ Online").setScore(7);
        objective.getScore("§7" + online + "/" + maxPlayers).setScore(6);
        objective.getScore(ChatColor.RED.toString()).setScore(5);
        objective.getScore("§3§l➔ Rang").setScore(4);
        objective.getScore(rank).setScore(3);
        objective.getScore(ChatColor.GOLD.toString()).setScore(2);
        objective.getScore("§3§l➔ Spielzeit").setScore(1);
        objective.getScore("§e" + formattedPlaytime).setScore(0);
    }


    private int getOnlinePlayersWithVanished(MySQLManager mySQLManager) {
        return Bukkit.getOnlinePlayers().size() - mySQLManager.getVanishedPlayersOnline().size();
    }

    public static String getRank(Player player) {
        if (player.hasPermission("prefix.owner")) return "§4§lOwner";
        if (player.hasPermission("prefix.admin")) return "§4§lAdmin";
        if (player.hasPermission("prefix.organisator")) return "§9§lOrganisator";
        if (player.hasPermission("prefix.moderator")) return "§2§lModerator";
        if (player.hasPermission("prefix.helper")) return "§a§lHelfer";
        if (player.hasPermission("prefix.survivor")) return "§3§lSurvivor";
        if (player.hasPermission("prefix.elite")) return "§6§lElite";
        if (player.hasPermission("prefix.master")) return "§4§lMaster";
        if (player.hasPermission("prefix.legende")) return "§e§lLegende";
        if (player.hasPermission("prefix.premium")) return "§b§lPremium";
        return "§7§lSpieler"; // Standard
    }

    @Override
    public void createScoreboard() {

    }
}


 */