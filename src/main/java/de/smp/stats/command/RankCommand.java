package de.smp.stats.command;

import de.smp.stats.SmpStatsPlugin;
import de.smp.stats.model.PlayerStats;
import de.smp.stats.model.Rank;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/** /setrank <spieler> <OWNER|ADMIN|DEV|FAMOUS|MEDIA|PLAYER> */
public class RankCommand extends OwnerCommand {

    public RankCommand(SmpStatsPlugin plugin) {
        super(plugin);
    }

    @Override
    protected boolean runAsOwner(Player owner, String[] args) {
        if (args.length < 2) {
            owner.sendMessage("§c§l✖ §cNutzung: /setrank <spieler> <OWNER|ADMIN|DEV|FAMOUS|MEDIA|PLAYER>");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            msg(owner, "messages.player-not-found");
            return true;
        }

        Rank rank = Rank.fromString(args[1]);
        if (rank == null) {
            msg(owner, "messages.invalid-rank");
            return true;
        }

        PlayerStats targetStats = plugin.getStatsManager().get(target);
        if (targetStats == null) {
            msg(owner, "messages.player-not-found");
            return true;
        }

        targetStats.setRank(rank);
        plugin.getSmpScoreboard().update(target);
        msg(owner, "messages.rank-set", "%spieler%", target.getName(), "%rang%", rank.name());
        return true;
    }
}
