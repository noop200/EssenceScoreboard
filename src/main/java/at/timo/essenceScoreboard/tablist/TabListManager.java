package at.timo.essenceScoreboard.tablist;

import at.timo.essenceScoreboard.EssenceScoreboard;
import at.timo.essenceScoreboard.scoreboards.ScoreboardData;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;
import org.bukkit.scoreboard.Team;

import java.util.*;

public class TabListManager {

    private final Map<String, PrefixConfig> rankPrefixes;
    private static final List<Player> updateDelay = new ArrayList<>();
    private static final List<Player> updateQueue = new ArrayList<>();

    public TabListManager() {
        rankPrefixes = new LinkedHashMap<>();

        rankPrefixes.put("prefix.owner", new PrefixConfig(
                "001operator",
                "§4§lOwner §8| ",
                Arrays.asList("§4§l", "§c§l"),
                ChatColor.DARK_RED
        ));
        rankPrefixes.put("prefix.admin", new PrefixConfig(
                "002admin",
                "§4Admin §8| ",
                Arrays.asList("§4", "§c", "§6"),
                ChatColor.DARK_RED
        ));
        rankPrefixes.put("prefix.organisator", new PrefixConfig(
                "003orga",
                "§c§lOrga §8| ",
                Arrays.asList("§c§l"),
                ChatColor.RED
        ));
        rankPrefixes.put("prefix.moderator", new PrefixConfig(
                "004moderator",
                "§2Mod §8| ",
                Arrays.asList("§2"),
                ChatColor.DARK_GREEN
        ));
        rankPrefixes.put("prefix.helper", new PrefixConfig(
                "005helper",
                "§aHelper §8| ",
                Arrays.asList("§a"),
                ChatColor.GREEN
        ));
        rankPrefixes.put("prefix.survivor", new PrefixConfig(
                "006survivor",
                "§3Survivor §8| ",
                Arrays.asList("§3", "§5"),
                ChatColor.DARK_AQUA
        ));
        rankPrefixes.put("prefix.elite", new PrefixConfig(
                "007elite",
                "§6Elite §8| ",
                Arrays.asList("§6", "§e", "§f"),
                ChatColor.GOLD
        ));
        rankPrefixes.put("prefix.master", new PrefixConfig(
                "008master",
                "§4Master §8| ",
                Arrays.asList("§4", "§c"),
                ChatColor.DARK_RED
        ));
        rankPrefixes.put("prefix.legende", new PrefixConfig(
                "009legende",
                "§eLegende §8| ",
                Arrays.asList("§e", "§6"),
                ChatColor.YELLOW
        ));
        rankPrefixes.put("prefix.premium", new PrefixConfig(
                "010premium",
                "§bPremium §8| ",
                Arrays.asList("§b", "§f"),
                ChatColor.AQUA
        ));
        rankPrefixes.put("prefix.spectator", new PrefixConfig(
                "012spec",
                "§7Spectator §8| ",
                Arrays.asList("§7", "§8"),
                ChatColor.GRAY
        ));
        rankPrefixes.put("prefix.default", new PrefixConfig(
                "011default",
                "§7Spieler §8| ",
                Arrays.asList("§7", "§f"),
                ChatColor.GRAY
        ));
    }

    // ===== TABLIST HEADER/FOOTER =====
    public void setTablist(Player player) {
        String installed_server = (String) EssenceScoreboard.getInstance().getConfig().get("installed-server");
        player.setPlayerListHeaderFooter(ChatColor.DARK_GRAY.toString() + ChatColor.STRIKETHROUGH + "                                        \n" +
                "§6SurvivalServer.eu\n" +
                "\n", "\n§7Server: §6" + installed_server + "\n" +
                ChatColor.DARK_GRAY.toString() + ChatColor.STRIKETHROUGH + "                                        ");
    }

    // ====== TEAM SETUP ======
    public void setAllPlayerTeams() {
        Bukkit.getOnlinePlayers().forEach(this::setPlayerTeams);
    }

    public void setPlayerTeams(Player player) {
        Scoreboard scoreboard = ScoreboardData.getScoreboard(player);

        for (PrefixConfig config : rankPrefixes.values()) {
            registerTeamIfNotExists(scoreboard, config.getTeamName());
            Bukkit.getConsoleSender().sendMessage("§aTeams regestriert");
        }

        PrefixConfig config = getPrefixConfigByPermissions(player);
        if (config != null) {
            Team team = scoreboard.getTeam(config.getTeamName());
            if (team != null) {
                String coloredName = getFormattedName(player.getName(), config.getNameColors());
                String prefix = config.getPrefix();
                ChatColor color = config.getColor();

                player.setPlayerListName(prefix + coloredName);
                player.setDisplayName(prefix + coloredName);

                team.setPrefix(prefix);
                team.setColor(color);
                team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.ALWAYS);
                team.addEntry(player.getName());
            }
            Bukkit.getConsoleSender().sendMessage("Scoreboard:" + scoreboard + ", §a" + config + ", §e" + config.getTeamName());
        }
        //player.setScoreboard(scoreboard);
    }

    public void updatePlayerRank(Player player, boolean queueIfDelayed) {
        if (updateDelay.contains(player)) {
            if (queueIfDelayed && !updateQueue.contains(player)) {
                updateQueue.add(player);
            }
            return;
        }

        delay(player, 20 * 3); // 3 Sekunden Cooldown

        setPlayerTeams(player);
    }

    public void startAutoUpdate() {
        int interval = EssenceScoreboard.getInstance().getConfig().getInt("tablist.update-interval", 2); // default 2 Minuten
        if (interval <= 0) return;

        int ticks = interval * 20 * 60;
        Bukkit.getScheduler().runTaskTimerAsynchronously(EssenceScoreboard.getInstance(), () -> {
            for (Player all : Bukkit.getOnlinePlayers()) {
                updatePlayerRank(all, false);
            }
        }, ticks, ticks);
    }

    private void delay(Player p, int ticks) {
        if (!updateDelay.contains(p)) updateDelay.add(p);

        Bukkit.getScheduler().runTaskLaterAsynchronously(EssenceScoreboard.getInstance(), () -> {
            updateDelay.remove(p);
            if (updateQueue.contains(p)) {
                updateQueue.remove(p);
                updatePlayerRank(p, false);
            }
        }, ticks);
    }

    // ====== UTILS ======
    private void registerTeamIfNotExists(Scoreboard scoreboard, String teamName) {
        Team team = scoreboard.getTeam(teamName);
        if (team == null) scoreboard.registerNewTeam(teamName);
    }

    private PrefixConfig getPrefixConfigByPermissions(Player player) {
        for (Map.Entry<String, PrefixConfig> entry : rankPrefixes.entrySet()) {
            if (player.hasPermission(entry.getKey())) {
                return entry.getValue();
            }
        }
        return rankPrefixes.get("prefix.default");
    }

    private String getFormattedName(String playerName, List<String> colors) {
        StringBuilder formattedName = new StringBuilder();
        int colorIndex = 0;
        for (char c : playerName.toCharArray()) {
            formattedName.append(colors.get(colorIndex)).append(c);
            colorIndex = (colorIndex + 1) % colors.size();
        }
        return ChatColor.translateAlternateColorCodes('&', formattedName.toString());
    }

    // ====== INNER CLASS ======
    private static class PrefixConfig {
        private final String teamName;
        private final String prefix;
        private final List<String> nameColors;
        private final ChatColor rankcolor;

        public PrefixConfig(String teamName, String prefix, List<String> nameColors, ChatColor rankcolor) {
            this.teamName = teamName;
            this.prefix = prefix;
            this.nameColors = nameColors;
            this.rankcolor = rankcolor;
        }

        public String getTeamName() { return teamName; }
        public String getPrefix() { return prefix; }
        public List<String> getNameColors() { return nameColors; }
        public ChatColor getColor() { return rankcolor; }
    }
}
