package com.woodspixel.skyblockcore.commands;

import com.woodspixel.skyblockcore.minions.Minion;
import com.woodspixel.skyblockcore.minions.MinionManager;
import com.woodspixel.skyblockcore.minions.MinionType;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class MinionCommand implements CommandExecutor {
    private final MinionManager minionManager;

    public MinionCommand(MinionManager minionManager) {
        this.minionManager = minionManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.YELLOW + "Usage: /minion <list|levels|storage>");
            return true;
        }

        List<Minion> minions = minionManager.getMinions(player.getUniqueId());

        if (minions.isEmpty()) {
            minionManager.registerMinion(player.getUniqueId(), MinionType.MINER);
            minions = minionManager.getMinions(player.getUniqueId());
            player.sendMessage(ChatColor.GREEN + "You had no minions, so a starter MINER minion was registered.");
        }

        switch (args[0].toLowerCase()) {
            case "list" -> {
                player.sendMessage(ChatColor.GOLD + "Your Minions:");
                for (int i = 0; i < minions.size(); i++) {
                    Minion minion = minions.get(i);
                    player.sendMessage(ChatColor.GRAY + "#" + (i + 1) + " " + ChatColor.GREEN + minion.getMinionType().name());
                }
            }
            case "levels" -> {
                player.sendMessage(ChatColor.AQUA + "Minion Levels:");
                for (Minion minion : minions) {
                    player.sendMessage(ChatColor.GRAY + minion.getMinionType().name() + ": " + ChatColor.GREEN + minion.getMinionLevel());
                }
            }
            case "storage" -> {
                player.sendMessage(ChatColor.YELLOW + "Minion Stored Resources:");
                for (Minion minion : minions) {
                    player.sendMessage(ChatColor.GRAY + minion.getMinionType().name() + ": " + ChatColor.GREEN + minion.getResourceStorage());
                }
            }
            default -> player.sendMessage(ChatColor.YELLOW + "Usage: /minion <list|levels|storage>");
        }

        return true;
    }
}
