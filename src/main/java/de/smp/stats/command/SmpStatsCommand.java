package de.smp.stats.command;

import de.smp.stats.SmpStatsPlugin;
import org.bukkit.entity.Player;

/** /smpstats reload - laedt die config.yml neu. */
public class SmpStatsCommand extends OwnerCommand {

    public SmpStatsCommand(SmpStatsPlugin plugin) {
        super(plugin);
    }

    @Override
    protected boolean runAsOwner(Player owner, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            plugin.reloadConfig();
            msg(owner, "messages.reloaded");
            return true;
        }
        owner.sendMessage("§c§l✖ §cNutzung: /smpstats reload");
        return true;
    }
}
