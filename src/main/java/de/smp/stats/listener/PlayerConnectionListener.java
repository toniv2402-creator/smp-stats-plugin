package de.smp.stats.listener;

import de.smp.stats.SmpStatsPlugin;
import de.smp.stats.model.PlayerStats;
import de.smp.stats.model.Rank;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Laedt/erzeugt beim Join die PlayerStats und baut das Scoreboard auf.
 * Speichert beim Quit synchron (Spieler ist in diesem Moment noch online,
 * also kein Problem mit async Bukkit-API-Zugriffen - wir speichern nur
 * primitive Werte).
 */
public class PlayerConnectionListener implements Listener {

    private final SmpStatsPlugin plugin;

    public PlayerConnectionListener(SmpStatsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        PlayerStats stats = plugin.getStatsManager().loadOrCreate(player.getUniqueId(), player.getName());

        // Bootstrap: in der config.yml gelistete Spieler bekommen beim allerersten
        // Join automatisch den Owner-Tag, falls sie noch keinen Rang haben.
        if (stats.getRank() == Rank.PLAYER) {
            for (String bootstrap : plugin.getConfig().getStringList("bootstrap-owners")) {
                if (bootstrap.equalsIgnoreCase(player.getName())) {
                    stats.setRank(Rank.OWNER);
                    break;
                }
            }
        }

        plugin.getSmpScoreboard().setup(player);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        var player = event.getPlayer();
        PlayerStats stats = plugin.getStatsManager().get(player);
        if (stats != null) {
            plugin.getStatsManager().save(stats);
            plugin.getStatsManager().unload(player.getUniqueId());
        }
    }
}
