package de.smp.stats.scoreboard;

import de.smp.stats.SmpStatsPlugin;
import de.smp.stats.model.PlayerStats;
import de.smp.stats.model.Rank;
import de.smp.stats.util.NumberFormatter;
import de.smp.stats.util.Text;
import io.papermc.paper.scoreboard.numbers.NumberFormat;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;
import org.bukkit.scoreboard.Team;
import org.bukkit.scoreboard.Criteria;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Baut pro Spieler ein eigenes Scoreboard:
 *  - Sidebar rechts (vanilla Standardposition - echtes Verschieben in die
 *    Bildschirmmitte geht nur per Resourcepack, siehe README)
 *  - Tag/Rang als Prefix in Tab-Liste + Nametag ueber dem Kopf (Team-Prefix)
 *  - Geld als "Below Name" Anzeige (nur im Spiel unter dem Namen, NICHT in Tab)
 */
public class SmpScoreboard {

    private static final String SIDEBAR_OBJECTIVE = "smp_sidebar";
    private static final String BELOWNAME_OBJECTIVE = "smp_money";

    private final SmpStatsPlugin plugin;

    public SmpScoreboard(SmpStatsPlugin plugin) {
        this.plugin = plugin;
    }

    /** Wird beim Join aufgerufen: erstellt ein frisches, eigenes Scoreboard fuer den Spieler. */
    public void setup(Player player) {
        ScoreboardManager manager = plugin.getServer().getScoreboardManager();
        if (manager == null) {
            return;
        }
        Scoreboard board = manager.getNewScoreboard();

        Objective sidebar = board.registerNewObjective(SIDEBAR_OBJECTIVE, Criteria.DUMMY,
                Text.parseWithIcons(plugin.getConfig().getString("scoreboard.title", "&6&lSMP")));
        sidebar.setDisplaySlot(DisplaySlot.SIDEBAR);

        Objective belowName = board.registerNewObjective(BELOWNAME_OBJECTIVE, Criteria.DUMMY,
                Component.text("Geld"));
        belowName.setDisplaySlot(DisplaySlot.BELOW_NAME);

        createRankTeams(board);

        player.setScoreboard(board);
        update(player);
    }

    /** Erstellt fuer jeden Rang ein eigenes Team mit sortiertem Namen, damit die Tab-Liste nach Rang geordnet ist. */
    private void createRankTeams(Scoreboard board) {
        int i = 0;
        for (Rank rank : Rank.values()) {
            String teamName = i + "_" + rank.name().toLowerCase();
            Team team = board.getTeam(teamName);
            if (team == null) {
                team = board.registerNewTeam(teamName);
            }
            String prefixRaw = plugin.getConfig().getString("ranks." + rank.name() + ".prefix", "&7");
            team.prefix(Text.parse(prefixRaw));
            team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.ALWAYS);
            i++;
        }
    }

    /** Aktualisiert Sidebar-Zeilen, Tab/Nametag-Tag und die Geldanzeige fuer genau diesen Spieler. */
    public void update(Player player) {
        PlayerStats stats = plugin.getStatsManager().get(player);
        if (stats == null) {
            return;
        }
        Scoreboard board = player.getScoreboard();
        if (board == null || board == plugin.getServer().getScoreboardManager().getMainScoreboard()) {
            setup(player);
            board = player.getScoreboard();
        }

        updateTag(player, board, stats);
        updateSidebar(board, stats);
        updateBelowName(board, stats);
    }

    private void updateTag(Player player, Scoreboard board, PlayerStats stats) {
        // Spieler ggf. aus allen Rang-Teams entfernen und dem richtigen Team hinzufuegen
        for (Team team : board.getTeams()) {
            if (team.hasEntry(player.getName())) {
                team.removeEntry(player.getName());
            }
        }
        int index = stats.getRank().ordinal();
        String teamName = index + "_" + stats.getRank().name().toLowerCase();
        Team team = board.getTeam(teamName);
        if (team == null) {
            createRankTeams(board);
            team = board.getTeam(teamName);
        }
        if (team != null) {
            team.addEntry(player.getName());
        }
    }

    private static final String LINE_ENTRY_PREFIX = "smpline_";

    private void updateSidebar(Scoreboard board, PlayerStats stats) {
        Objective sidebar = board.getObjective(SIDEBAR_OBJECTIVE);
        if (sidebar == null) {
            return;
        }
        // Alte, von uns erzeugte Zeilen-Eintraege entfernen, bevor wir neu schreiben
        for (String entry : board.getEntries()) {
            if (entry.startsWith(LINE_ENTRY_PREFIX)) {
                board.resetScores(entry);
            }
        }

        List<String> lines = buildLines(stats);
        int score = lines.size();
        int index = 0;
        for (String line : lines) {
            // Jede Zeile bekommt einen eigenen, unsichtbaren Entry-Namen als technische ID.
            // Der sichtbare Text kommt ausschliesslich ueber customName() (Paper-Feature).
            // Da die Entries ueber den Index eindeutig sind, duerfen mehrere Zeilen (z.B.
            // mehrere Leerzeilen) problemlos denselben Text haben.
            String fakeEntry = LINE_ENTRY_PREFIX + index;
            Score s = sidebar.getScore(fakeEntry);
            s.customName(Text.parseWithIcons(line));
            s.numberFormat(NumberFormat.blank());
            s.setScore(score);
            score--;
            index++;
        }
    }

    /**
     * Liest die frei konfigurierbare Zeilenliste aus "scoreboard.lines" in der config.yml
     * und ersetzt in JEDER Zeile alle bekannten Platzhalter. Reihenfolge, Text, Farben und
     * sogar ob eine Zeile ueberhaupt existiert, ist dadurch komplett in der config.yml anpassbar.
     */
    private List<String> buildLines(PlayerStats stats) {
        String rankDisplay = plugin.getConfig().getString("ranks." + stats.getRank().name() + ".scoreboard-display", stats.getRank().name());
        String clan = stats.hasClan() ? stats.getClanTag() : plugin.getConfig().getString("no-clan-text", "&7???");

        List<String> result = new ArrayList<>();
        for (String raw : plugin.getConfig().getStringList("scoreboard.lines")) {
            String line = raw;
            line = Text.replace(line, "%tag%", rankDisplay);
            line = Text.replace(line, "%kills%", String.valueOf(stats.getKills()));
            line = Text.replace(line, "%deaths%", String.valueOf(stats.getDeaths()));
            line = Text.replace(line, "%money%", NumberFormatter.format(stats.getMoney(), plugin.getConfig()));
            line = Text.replace(line, "%saft%", NumberFormatter.format(stats.getSaft(), plugin.getConfig()));
            line = Text.replace(line, "%key_timer%", formatKeyTimer(stats));
            line = Text.replace(line, "%clan%", clan);
            line = Text.replace(line, "%playtime%", formatPlaytime(stats.getPlaytimeSeconds()));
            line = Text.replace(line, "%online%", String.valueOf(plugin.getServer().getOnlinePlayers().size()));
            line = Text.replace(line, "%max_online%", String.valueOf(plugin.getServer().getMaxPlayers()));
            result.add(line);
        }
        return result;
    }

    private String formatPlaytime(long totalSeconds) {
        long days = totalSeconds / 86400;
        long hours = (totalSeconds % 86400) / 3600;
        long minutes = (totalSeconds % 3600) / 60;

        String format = plugin.getConfig().getString("formats.playtime", "&f%days%&7T &f%hours%&7h &f%minutes%&7m");
        format = Text.replace(format, "%days%", String.valueOf(days));
        format = Text.replace(format, "%hours%", String.valueOf(hours));
        format = Text.replace(format, "%minutes%", String.valueOf(minutes));
        return format;
    }

    private String formatKeyTimer(PlayerStats stats) {
        long intervalMillis = TimeUnit.MINUTES.toMillis(plugin.getConfig().getLong("keyall-interval-minutes", 30));
        long elapsed = System.currentTimeMillis() - stats.getLastKeyTimestamp();
        long remaining = Math.max(0, intervalMillis - elapsed);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(remaining);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(remaining) % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    private void updateBelowName(Scoreboard board, PlayerStats stats) {
        Objective belowName = board.getObjective(BELOWNAME_OBJECTIVE);
        if (belowName == null) {
            return;
        }
        String format = plugin.getConfig().getString("belowname.money-format", "&a&l %betrag%$");
        String text = Text.replace(format, "%betrag%", NumberFormatter.format(stats.getMoney(), plugin.getConfig()));

        Score score = belowName.getScore(stats.getName());
        score.setScore((int) Math.min(Integer.MAX_VALUE, stats.getMoney()));
        score.numberFormat(NumberFormat.fixed(Text.parseWithIcons(text)));
    }

    public void remove(Player player) {
        ScoreboardManager manager = plugin.getServer().getScoreboardManager();
        if (manager != null) {
            player.setScoreboard(manager.getMainScoreboard());
        }
    }
}
