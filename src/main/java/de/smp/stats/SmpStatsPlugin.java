package de.smp.stats;

import de.smp.stats.command.ClanCommand;
import de.smp.stats.command.MoneyCommand;
import de.smp.stats.command.RankCommand;
import de.smp.stats.command.SaftCommand;
import de.smp.stats.command.SmpStatsCommand;
import de.smp.stats.data.StatsManager;
import de.smp.stats.listener.CombatListener;
import de.smp.stats.listener.PlayerConnectionListener;
import de.smp.stats.scoreboard.SmpScoreboard;
import de.smp.stats.task.KeyallTask;
import de.smp.stats.task.ScoreboardUpdateTask;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class SmpStatsPlugin extends JavaPlugin {

    private StatsManager statsManager;
    private SmpScoreboard smpScoreboard;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.statsManager = new StatsManager(this);
        this.smpScoreboard = new SmpScoreboard(this);

        registerListeners();
        registerCommands();
        registerTasks();

        // Falls das Plugin per /reload oder Plugin-Reload neu gestartet wird,
        // waehrend schon Spieler online sind: fuer alle schon online Spieler
        // Stats laden + Scoreboard aufbauen.
        for (Player player : getServer().getOnlinePlayers()) {
            statsManager.loadOrCreate(player.getUniqueId(), player.getName());
            smpScoreboard.setup(player);
        }

        getLogger().info("SmpStats wurde aktiviert.");
    }

    @Override
    public void onDisable() {
        statsManager.saveAll();
        getLogger().info("SmpStats wurde deaktiviert, alle Spielerdaten gespeichert.");
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new PlayerConnectionListener(this), this);
        getServer().getPluginManager().registerEvents(new CombatListener(this), this);
    }

    private void registerCommands() {
        getCommand("setmoney").setExecutor(new MoneyCommand(this, MoneyCommand.Mode.SET));
        getCommand("addmoney").setExecutor(new MoneyCommand(this, MoneyCommand.Mode.ADD));
        getCommand("removemoney").setExecutor(new MoneyCommand(this, MoneyCommand.Mode.REMOVE));

        getCommand("setsaft").setExecutor(new SaftCommand(this, SaftCommand.Mode.SET));
        getCommand("addsaft").setExecutor(new SaftCommand(this, SaftCommand.Mode.ADD));
        getCommand("removesaft").setExecutor(new SaftCommand(this, SaftCommand.Mode.REMOVE));

        getCommand("setrank").setExecutor(new RankCommand(this));
        getCommand("setclan").setExecutor(new ClanCommand(this));
        getCommand("smpstats").setExecutor(new SmpStatsCommand(this));
    }

    private void registerTasks() {
        long updateInterval = getConfig().getLong("scoreboard.update-interval-ticks", 20);
        new ScoreboardUpdateTask(this).runTaskTimer(this, 0L, updateInterval);

        // Keyall-Pruefung laeuft jede Sekunde (20 Ticks), unabhaengig vom Scoreboard-Intervall
        new KeyallTask(this).runTaskTimer(this, 0L, 20L);

        // Periodisches Autosave alle 30 Sekunden. Wichtig fuer die Spielzeit (%playtime%):
        // sie wird nur beim Speichern "fest eingebucht" (siehe PlayerStats#commitPlaytime()).
        // Bei einem SAUBEREN Stop/Restart greift onDisable() und speichert sofort final.
        // Bei einem HARTEN Absturz/Kill (z.B. durch den Hoster) greift onDisable() NICHT -
        // dann geht hoechstens der kurze Zeitraum seit dem letzten Autosave verloren,
        // statt der gesamten Spielzeit.
        getServer().getScheduler().runTaskTimerAsynchronously(this, () -> statsManager.saveAll(), 600L, 600L);
    }

    public StatsManager getStatsManager() {
        return statsManager;
    }

    public SmpScoreboard getSmpScoreboard() {
        return smpScoreboard;
    }
}
