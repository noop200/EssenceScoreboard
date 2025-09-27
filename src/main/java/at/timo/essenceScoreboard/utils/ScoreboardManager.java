package at.timo.essenceScoreboard.utils;

import at.timo.essenceScoreboard.EssenceScoreboard;
import at.timo.essenceScoreboard.scoreboards.ScoreboardData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ScoreboardManager {

    private static final Map<UUID, ScoreboardData> dataMap = new ConcurrentHashMap<>();


    public ScoreboardManager() {
        Bukkit.getScheduler().runTaskTimerAsynchronously(
                EssenceScoreboard.getInstance(),
                () -> Bukkit.getOnlinePlayers().forEach(this::update),
                0,
                20L
        );
    }

    public static ScoreboardData getData(Player player) {
        return dataMap.computeIfAbsent(player.getUniqueId(), uuid -> {
            var sb = player.getScoreboard();
            if (sb == Bukkit.getScoreboardManager().getMainScoreboard()) {
                sb = Bukkit.getScoreboardManager().getNewScoreboard();
                player.setScoreboard(sb);
            }
            
            return new ScoreboardData(player, sb);
        });
    }


    public void remove(Player player) {
        dataMap.remove(player.getUniqueId());
        player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
    }

    public void update(Player player) {
        for (UUID uuid : new ArrayList<>(dataMap.keySet())) {
            //Player player = Bukkit.getPlayer(uuid);
            if (player == null || !player.isOnline()) {
                dataMap.remove(uuid);
                continue;
            }

            if (player.getScoreboard() == Bukkit.getScoreboardManager().getMainScoreboard()) {
                continue;
            }

            ScoreboardData d = dataMap.get(uuid);
            if (d != null && d.isDirty()) {
                d.updateDataFromMySQL();
                d.render();
            }
        }
    }
}
