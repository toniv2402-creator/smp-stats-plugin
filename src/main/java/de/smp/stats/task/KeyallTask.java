package de.smp.stats.task;

import de.smp.stats.SmpStatsPlugin;
import de.smp.stats.model.PlayerStats;
import de.smp.stats.util.Text;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.concurrent.TimeUnit;

/**
 * Prueft jede Sekunde, ob fuer einen Online-Spieler das Keyall-Intervall
 * (Standard 30 Minuten, siehe config.yml) abgelaufen ist, und gibt ihm
 * dann einen "Key" - bewusst KEIN Item, nur ein unsichtbarer Zaehler
 * (PlayerStats#getKeys()), auf dem spaeter das eigentliche Key-System
 * aufbauen kann (z.B. eine Kiste zum Oeffnen).
 */
public class KeyallTask extends BukkitRunnable {

    private final SmpStatsPlugin plugin;

    public KeyallTask(SmpStatsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        long intervalMillis = TimeUnit.MINUTES.toMillis(plugin.getConfig().getLong("keyall-interval-minutes", 30));
        long now = System.currentTimeMillis();

        for (Player player : plugin.getServer().getOnlinePlayers()) {
            PlayerStats stats = plugin.getStatsManager().get(player);
            if (stats == null) {
                continue;
            }
            if (now - stats.getLastKeyTimestamp() >= intervalMillis) {
                stats.addKey();
                stats.setLastKeyTimestamp(now);
                player.sendMessage(Text.parse(plugin.getConfig().getString("messages.keyall-broadcast")));
            }
        }
    }
}
