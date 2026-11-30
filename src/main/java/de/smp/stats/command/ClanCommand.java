package de.smp.stats.command;

import de.smp.stats.SmpStatsPlugin;
import de.smp.stats.model.PlayerStats;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * Platzhalter-Befehl, bis das richtige Clan-System existiert:
 * /setclan <spieler> <tag>   - setzt ein Clan-Tag
 * /setclan <spieler> clear   - entfernt den Clan-Tag wieder (Anzeige: "???")
 */
public class ClanCommand extends OwnerCommand {

    public ClanCommand(SmpStatsPlugin plugin) {
        super(plugin);
    }

    @Override
    protected boolean runAsOwner(Player owner, String[] args) {
        if (args.length < 2) {
            owner.sendMessage("§c§l✖ §cNutzung: /setclan <spieler> <tag|clear>");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            msg(owner, "messages.player-not-found");
            return true;
        }

        PlayerStats targetStats = plugin.getStatsManager().get(target);
        if (targetStats == null) {
            msg(owner, "messages.player-not-found");
            return true;
        }

        if (args[1].equalsIgnoreCase("clear")) {
            targetStats.setClanTag("");
            msg(owner, "messages.clan-cleared", "%spieler%", target.getName());
        } else {
            targetStats.setClanTag(args[1]);
            msg(owner, "messages.clan-set", "%spieler%", target.getName(), "%clan%", args[1]);
        }

        plugin.getSmpScoreboard().update(target);
        return true;
    }
}
