package de.smp.stats.task;

import de.smp.stats.SmpStatsPlugin;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

/** Aktualisiert jede Sekunde (standard) das Scoreboard aller Online-Spieler (z.B. fuer den Key-Timer). */
public class ScoreboardUpdateTask extends BukkitRunnable {

    private final SmpStatsPlugin plugin;

    public ScoreboardUpdateTask(SmpStatsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            plugin.getSmpScoreboard().update(player);
        }
    }
}
