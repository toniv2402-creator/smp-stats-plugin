package de.smp.stats.command;

import de.smp.stats.SmpStatsPlugin;
import de.smp.stats.model.PlayerStats;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * Deckt /setsaft, /addsaft und /removesaft ab - gleiche Logik wie MoneyCommand,
 * aber fuer den Saft-Wert (ersetzt die "Shards" aus anderen SMPs). Saft wird
 * NUR im Scoreboard angezeigt, nicht als Below-Name.
 */
public class SaftCommand extends OwnerCommand {

    public enum Mode { SET, ADD, REMOVE }

    private final Mode mode;

    public SaftCommand(SmpStatsPlugin plugin, Mode mode) {
        super(plugin);
        this.mode = mode;
    }

    @Override
    protected boolean runAsOwner(Player owner, String[] args) {
        if (args.length < 2) {
            owner.sendMessage("§c§l✖ §cNutzung: /" + mode.name().toLowerCase() + "saft <spieler> <betrag>");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            msg(owner, "messages.player-not-found");
            return true;
        }

        long betrag;
        try {
            betrag = Long.parseLong(args[1]);
        } catch (NumberFormatException e) {
            msg(owner, "messages.invalid-number");
            return true;
        }

        PlayerStats targetStats = plugin.getStatsManager().get(target);
        if (targetStats == null) {
            msg(owner, "messages.player-not-found");
            return true;
        }

        switch (mode) {
            case SET -> {
                targetStats.setSaft(betrag);
                msg(owner, "messages.saft-set", "%spieler%", target.getName(), "%betrag%", String.valueOf(betrag));
            }
            case ADD -> {
                targetStats.addSaft(betrag);
                msg(owner, "messages.saft-added", "%spieler%", target.getName(), "%betrag%", String.valueOf(betrag));
            }
            case REMOVE -> {
                targetStats.removeSaft(betrag);
                msg(owner, "messages.saft-removed", "%spieler%", target.getName(), "%betrag%", String.valueOf(betrag));
            }
        }

        plugin.getSmpScoreboard().update(target);
        return true;
    }
}
