package de.smp.stats.scoreboard;

import de.smp.stats.SmpStatsPlugin;
import de.smp.stats.model.PlayerStats;
import de.smp.stats.model.Rank;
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

import java.util.LinkedHashMap;
import java.util.Map;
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
                Text.parse(plugin.getConfig().getString("scoreboard.title", "&6&lSMP")));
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

        Map<String, String> lines = buildLines(stats);
        int score = lines.size();
        int index = 0;
        for (Map.Entry<String, String> entry : lines.entrySet()) {
            // Jede Zeile bekommt einen eigenen, unsichtbaren Entry-Namen als technische ID.
            // Der sichtbare Text kommt ausschliesslich ueber customName() (Paper-Feature).
            String fakeEntry = LINE_ENTRY_PREFIX + index;
            Score s = sidebar.getScore(fakeEntry);
            s.customName(Text.parse(entry.getValue()));
            s.numberFormat(NumberFormat.blank());
            s.setScore(score);
            score--;
            index++;
        }
    }

    private Map<String, String> buildLines(PlayerStats stats) {
        Map<String, String> lines = new LinkedHashMap<>();
        String rankDisplay = plugin.getConfig().getString("ranks." + stats.getRank().name() + ".scoreboard-display", stats.getRank().name());
        String clan = stats.hasClan() ? stats.getClanTag() : plugin.getConfig().getString("no-clan-text", "&7???");

        lines.put("tag", Text.replace(plugin.getConfig().getString("lines.tag"), "%tag%", rankDisplay));
        lines.put("blank1", "");
        lines.put("kills", Text.replace(plugin.getConfig().getString("lines.kills"), "%kills%", String.valueOf(stats.getKills())));
        lines.put("deaths", Text.replace(plugin.getConfig().getString("lines.deaths"), "%deaths%", String.valueOf(stats.getDeaths())));
        lines.put("blank2", " ");
        lines.put("saft", Text.replace(plugin.getConfig().getString("lines.saft"), "%saft%", String.valueOf(stats.getSaft())));
        lines.put("blank3", "  ");
        lines.put("key", Text.replace(plugin.getConfig().getString("lines.key-timer"), "%key_timer%", formatKeyTimer(stats)));
        lines.put("blank4", "   ");
        lines.put("clan", Text.replace(plugin.getConfig().getString("lines.clan"), "%clan%", clan));
        return lines;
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
        String format = plugin.getConfig().getString("belowname.money-format", "&a💰 %betrag%$");
        String text = Text.replace(format, "%betrag%", String.valueOf(stats.getMoney()));

        Score score = belowName.getScore(stats.getName());
        score.setScore((int) Math.min(Integer.MAX_VALUE, stats.getMoney()));
        score.numberFormat(NumberFormat.fixed(Text.parse(text)));
    }

    public void remove(Player player) {
        ScoreboardManager manager = plugin.getServer().getScoreboardManager();
        if (manager != null) {
            player.setScoreboard(manager.getMainScoreboard());
        }
    }
}
