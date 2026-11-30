package de.smp.stats.command;

import de.smp.stats.SmpStatsPlugin;
import de.smp.stats.model.PlayerStats;
import de.smp.stats.model.Rank;
import de.smp.stats.util.Text;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Basisklasse fuer alle Befehle, die NUR Spieler mit dem Tag "OWNER" ausfuehren
 * duerfen (so wie in der Anfrage gewuenscht: "nur der owner" darf Geld/Saft
 * setzen). Das ist absichtlich UNABHAENGIG vom Bukkit-Permission-System /
 * OP-Status - es wird einzig und allein der im Scoreboard-System gespeicherte
 * Rang geprueft.
 */
public abstract class OwnerCommand implements CommandExecutor {

    protected final SmpStatsPlugin plugin;

    protected OwnerCommand(SmpStatsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public final boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Nur Spieler koennen diesen Befehl nutzen.");
            return true;
        }

        PlayerStats stats = plugin.getStatsManager().get(player);
        if (stats == null || stats.getRank() != Rank.OWNER) {
            player.sendMessage(Text.parse(plugin.getConfig().getString("messages.no-permission")));
            return true;
        }

        return runAsOwner(player, args);
    }

    protected abstract boolean runAsOwner(Player owner, String[] args);

    protected void msg(Player player, String path) {
        player.sendMessage(Text.parse(plugin.getConfig().getString(path)));
    }

    protected void msg(Player player, String path, String... placeholdersAndValues) {
        String raw = plugin.getConfig().getString(path);
        for (int i = 0; i + 1 < placeholdersAndValues.length; i += 2) {
            raw = Text.replace(raw, placeholdersAndValues[i], placeholdersAndValues[i + 1]);
        }
        player.sendMessage(Text.parse(raw));
    }
}
