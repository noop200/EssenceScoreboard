package at.timo.essenceScoreboard.listeners;

import at.timo.essenceScoreboard.EssenceScoreboard;
import at.timo.essenceScoreboard.scoreboards.ScoreboardData;
import at.timo.essenceScoreboard.tablist.TabListManager;
import at.timo.essenceScoreboard.utils.ScoreboardManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class JoinQuit_listener implements Listener {

    ScoreboardManager scoreboardManager = EssenceScoreboard.getInstance().getScoreboardManager();

    @EventHandler
    public void onJoinSetScoreboard(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        ScoreboardData data = ScoreboardManager.getData(player);

        //data.updateDataFromMySQL();
        data.render();


        Bukkit.getConsoleSender().sendMessage("Nr 1 §aSpieler:" + player.getDisplayName() + ", §cScoreboard:" + player.getScoreboard());

        TabListManager tabListManager = EssenceScoreboard.getInstance().getTabListManager();

        tabListManager.setTablist(player);
        tabListManager.setAllPlayerTeams();
        Bukkit.getConsoleSender().sendMessage("Nr 2 §aSpieler:" + player.getDisplayName() + ", §cScoreboard:" + player.getScoreboard());
    }

    @EventHandler
    public void onLeaveDeleteScoreboard(PlayerQuitEvent event) {
        scoreboardManager.remove(event.getPlayer());
    }
}
