package de.smp.stats.data;

import de.smp.stats.SmpStatsPlugin;
import de.smp.stats.model.PlayerStats;
import de.smp.stats.model.Rank;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

/**
 * Laedt/speichert die Spielerdaten als eine YAML-Datei pro Spieler unter
 * plugins/SmpStats/playerdata/<uuid>.yml. Alles wird im RAM gecacht
 * (ConcurrentHashMap), damit das Scoreboard jede Sekunde ohne Festplattenzugriff
 * aktualisiert werden kann.
 */
public class StatsManager {

    private final SmpStatsPlugin plugin;
    private final Map<UUID, PlayerStats> cache = new ConcurrentHashMap<>();
    private final File folder;

    public StatsManager(SmpStatsPlugin plugin) {
        this.plugin = plugin;
        this.folder = new File(plugin.getDataFolder(), "playerdata");
        if (!folder.exists()) {
            folder.mkdirs();
        }
    }

    private File fileFor(UUID uuid) {
        return new File(folder, uuid.toString() + ".yml");
    }

    /** Laedt (synchron, wird vom Aufrufer per BukkitScheduler async ausgefuehrt) oder legt neu an. */
    public PlayerStats loadOrCreate(UUID uuid, String name) {
        PlayerStats cached = cache.get(uuid);
        if (cached != null) {
            cached.setName(name);
            return cached;
        }

        PlayerStats stats = new PlayerStats(uuid, name);
        File file = fileFor(uuid);
        if (file.exists()) {
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
            stats.setRank(Rank.fromString(yaml.getString("rank", "PLAYER")));
            stats.setMoney(yaml.getLong("money", 0));
            stats.setSaft(yaml.getLong("saft", 0));
            // addKill()/addDeath() gibt es absichtlich nicht als "setter" - hier direkt ueber Reflection
            // vermeiden wir und nutzen stattdessen package-private Zugriff via Setter-Methoden unten.
            applyCounts(stats, yaml.getInt("kills", 0), yaml.getInt("deaths", 0), yaml.getInt("keys", 0));
            stats.setClanTag(yaml.getString("clan", ""));
            stats.setLastKeyTimestamp(yaml.getLong("last-key-timestamp", System.currentTimeMillis()));
            stats.loadStoredPlaytimeSeconds(yaml.getLong("playtime-seconds", 0));
        }

        cache.put(uuid, stats);
        return stats;
    }

    private void applyCounts(PlayerStats stats, int kills, int deaths, int keys) {
        for (int i = 0; i < kills; i++) stats.addKill();
        for (int i = 0; i < deaths; i++) stats.addDeath();
        for (int i = 0; i < keys; i++) stats.addKey();
    }

    public PlayerStats get(UUID uuid) {
        return cache.get(uuid);
    }

    public PlayerStats get(Player player) {
        return cache.get(player.getUniqueId());
    }

    /** Speichert synchron - Aufrufer sollte das in einen async Task packen (ausser beim Server-Shutdown). */
    public void save(PlayerStats stats) {
        if (stats == null) {
            return;
        }
        // Bucht die seit dem letzten Speichern vergangene Session-Zeit ein, BEVOR gespeichert wird.
        stats.commitPlaytime();

        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("name", stats.getName());
        yaml.set("rank", stats.getRank().name());
        yaml.set("kills", stats.getKills());
        yaml.set("deaths", stats.getDeaths());
        yaml.set("money", stats.getMoney());
        yaml.set("saft", stats.getSaft());
        yaml.set("keys", stats.getKeys());
        yaml.set("clan", stats.getClanTag());
        yaml.set("last-key-timestamp", stats.getLastKeyTimestamp());
        yaml.set("playtime-seconds", stats.getStoredPlaytimeSeconds());
        try {
            yaml.save(fileFor(stats.getUuid()));
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING, "Konnte Spielerdaten von " + stats.getName() + " nicht speichern", e);
        }
    }

    public void saveAll() {
        for (PlayerStats stats : cache.values()) {
            save(stats);
        }
    }

    public void unload(UUID uuid) {
        cache.remove(uuid);
    }

    public Map<UUID, PlayerStats> getCache() {
        return cache;
    }
}
