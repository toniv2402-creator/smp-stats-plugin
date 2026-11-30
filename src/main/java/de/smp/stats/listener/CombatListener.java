package de.smp.stats.listener;

import de.smp.stats.SmpStatsPlugin;
import de.smp.stats.model.PlayerStats;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

/**
 * Zaehlt Kills (nur Spieler-gegen-Spieler) und Deaths (jeder Tod des Spielers,
 * egal wodurch - wie in der Beschreibung gewuenscht: "deaths = totes count von
 * dir selber").
 */
public class CombatListener implements Listener {

    private final SmpStatsPlugin plugin;

    public CombatListener(SmpStatsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        PlayerStats victimStats = plugin.getStatsManager().get(victim);
        if (victimStats != null) {
            victimStats.addDeath();
            plugin.getSmpScoreboard().update(victim);
        }

        Player killer = victim.getKiller();
        if (killer != null && !killer.getUniqueId().equals(victim.getUniqueId())) {
            PlayerStats killerStats = plugin.getStatsManager().get(killer);
            if (killerStats != null) {
                killerStats.addKill();
                plugin.getSmpScoreboard().update(killer);
            }
        }
    }
}
