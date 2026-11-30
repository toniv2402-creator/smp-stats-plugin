package de.smp.stats.command;

import de.smp.stats.SmpStatsPlugin;
import de.smp.stats.model.PlayerStats;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * Deckt /setmoney, /addmoney und /removemoney in einer Klasse ab (Mode steuert
 * welcher der drei Befehle das ist). Syntax jeweils: /<cmd> <spieler> <betrag>
 */
public class MoneyCommand extends OwnerCommand {

    public enum Mode { SET, ADD, REMOVE }

    private final Mode mode;

    public MoneyCommand(SmpStatsPlugin plugin, Mode mode) {
        super(plugin);
        this.mode = mode;
    }

    @Override
    protected boolean runAsOwner(Player owner, String[] args) {
        if (args.length < 2) {
            owner.sendMessage("§c§l✖ §cNutzung: /" + mode.name().toLowerCase() + "money <spieler> <betrag>");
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
                targetStats.setMoney(betrag);
                msg(owner, "messages.money-set", "%spieler%", target.getName(), "%betrag%", String.valueOf(betrag));
            }
            case ADD -> {
                targetStats.addMoney(betrag);
                msg(owner, "messages.money-added", "%spieler%", target.getName(), "%betrag%", String.valueOf(betrag));
            }
            case REMOVE -> {
                targetStats.removeMoney(betrag);
                msg(owner, "messages.money-removed", "%spieler%", target.getName(), "%betrag%", String.valueOf(betrag));
            }
        }

        plugin.getSmpScoreboard().update(target);
        return true;
    }
}
