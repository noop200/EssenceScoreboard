package at.timo.essenceScoreboard.scoreboards;

import at.timo.essenceScoreboard.EssenceScoreboard;
import at.timo.essenceScoreboard.mysql.MySQLManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

import io.papermc.paper.scoreboard.numbers.NumberFormat;
import org.bukkit.util.ChatPaginator;

import java.util.HashMap;
import java.util.Map;

public class ScoreboardData {

    private final Player player;
    private final Scoreboard scoreboard;
    private final Objective objective;
    private final Map<Integer, Score> scores = new HashMap<>();
    private boolean dirty = true;

    // Variablen die sich ändern können
    private String rank = "";
    private String money = "";
    private String playtime = "";
    private int online = 0;
    private int maxPlayers = 0;
    private String serverName = "";

    public ScoreboardData(Player player, Scoreboard scoreboard) {
        this.player = player;
        this.scoreboard = scoreboard;

        this.objective = scoreboard.registerNewObjective(
                "sb_" + player.getUniqueId().toString().substring(0, 8),
                Criteria.DUMMY,
                Component.text(ChatColor.BOLD.toString() + ChatColor.GOLD + "SurvivalServer.eu")
        );
        this.objective.setDisplaySlot(DisplaySlot.SIDEBAR);
        this.objective.numberFormat(NumberFormat.blank());

        for (int i = 1; i <= 15; i++) {
            Score s = objective.getScore(String.valueOf(i));
            s.setScore(i);
            scores.put(i, s);
        }

        updateDataFromMySQL();
        render();
    }

    public void markDirty() {
        this.dirty = true;
    }

    public boolean isDirty() {
        return dirty;
    }

    public void setRank(String rank) {
        if (!this.rank.equals(rank)) {
            this.rank = rank;
            setLine(4, Component.text(rank));
        }
    }

    public void setMoney(String money) {
        if (!this.money.equals(money)) {
            this.money = money;
            setLine(10, Component.text(ChatColor.YELLOW + money));
        }
    }

    public void setPlaytime(String playtime) {
        if (!this.playtime.equals(playtime)) {
            this.playtime = playtime;
            setLine(1, Component.text(ChatColor.YELLOW + playtime));
        }
    }

    public void setOnline(int online, int maxPlayers) {
        if (this.online != online || this.maxPlayers != maxPlayers) {
            this.online = online;
            this.maxPlayers = maxPlayers;
            setLine(7, Component.text("§7" + online + "/" + maxPlayers));
        }
    }

    public void setServerName(String serverName) {
        if (!this.serverName.equals(serverName)) {
            this.serverName = serverName;
            setLine(13, Component.text(ChatColor.YELLOW + serverName));
        }
    }

    private void setLine(int line, Component text) {
        Score s = scores.get(line);
        if (s != null) {
            s.customName(text);
            dirty = true;
        }
    }

    public void render() {
        // Fixe Zeilen
        setLine(15, Component.text(ChatColor.LIGHT_PURPLE + ""));
        setLine(14, Component.text("§3§l➔ Server"));
        setLine(12, Component.text(ChatColor.GREEN + ""));
        setLine(11, Component.text("§3§l➔ Kontostand"));
        setLine(9, Component.text(ChatColor.DARK_PURPLE + ""));
        setLine(8, Component.text("§3§l➔ Online"));
        setLine(6, Component.text(ChatColor.RED + ""));
        setLine(5, Component.text("§3§l➔ Rang"));
        setLine(3, Component.text(ChatColor.GOLD + ""));
        setLine(2, Component.text("§3§l➔ Spielzeit"));

        dirty = false;
    }

    public void updateDataFromMySQL() {
        MySQLManager mySQL = EssenceScoreboard.getInstance().getMySQLManager();
        setRank(getRank(player));
        setMoney(mySQL.getFormattedBalance(player.getUniqueId()));
        setPlaytime(mySQL.getFormattedPlaytime(player.getUniqueId()));
        setOnline(Bukkit.getOnlinePlayers().size() - mySQL.getVanishedPlayers().size(),
                Bukkit.getMaxPlayers());
        setServerName(EssenceScoreboard.getInstance().getConfig().getString("server", "§cerror"));
    }

    public static Scoreboard getScoreboard(Player player) {
        return player.getScoreboard();
    }

    @Deprecated
    public static String getRank(Player player) {
        if (player.hasPermission("prefix.owner")) return ChatColor.DARK_RED + ChatColor.BOLD.toString() + "Owner";
        if (player.hasPermission("prefix.admin")) return "§4§lAdmin";
        if (player.hasPermission("prefix.organisator")) return "§9§lOrganisator";
        if (player.hasPermission("prefix.moderator")) return "§2§lModerator";
        if (player.hasPermission("prefix.helper")) return "§a§lHelfer";
        if (player.hasPermission("prefix.survivor")) return "§3§lSurvivor";
        if (player.hasPermission("prefix.elite")) return "§6§lElite";
        if (player.hasPermission("prefix.master")) return "§4§lMaster";
        if (player.hasPermission("prefix.legende")) return "§e§lLegende";
        if (player.hasPermission("prefix.premium")) return "§b§lPremium";
        return "§7§lSpieler";
    }
}
