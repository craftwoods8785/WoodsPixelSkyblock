package com.woodspixel.skyblockcore.commands;

import com.woodspixel.skyblockcore.player.PlayerData;
import com.woodspixel.skyblockcore.player.PlayerManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PlayerCommand implements CommandExecutor {
    private final PlayerManager playerManager;

    public PlayerCommand(PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.YELLOW + "Usage: /player <stats|skills|coins> [player]");
            return true;
        }

        Player target = player;
        if (args.length >= 2) {
            Player requested = Bukkit.getPlayerExact(args[1]);
            if (requested == null) {
                player.sendMessage(ChatColor.RED + "Target player is not online.");
                return true;
            }
            target = requested;
        }

        PlayerData data = playerManager.getOrCreatePlayerData(target.getUniqueId());
        String sub = args[0].toLowerCase();

        switch (sub) {
            case "stats" -> {
                player.sendMessage(ChatColor.GOLD + "Stats for " + target.getName() + ":");
                player.sendMessage(ChatColor.GRAY + "Health: " + ChatColor.GREEN + data.getHealth());
                player.sendMessage(ChatColor.GRAY + "Defense: " + ChatColor.GREEN + data.getDefense());
                player.sendMessage(ChatColor.GRAY + "Strength: " + ChatColor.GREEN + data.getStrength());
                player.sendMessage(ChatColor.GRAY + "Intelligence: " + ChatColor.GREEN + data.getIntelligence());
                player.sendMessage(ChatColor.GRAY + "Crit Chance: " + ChatColor.GREEN + data.getCritChance());
                player.sendMessage(ChatColor.GRAY + "Crit Damage: " + ChatColor.GREEN + data.getCritDamage());
                player.sendMessage(ChatColor.GRAY + "Speed: " + ChatColor.GREEN + data.getSpeed());
            }
            case "skills" -> {
                player.sendMessage(ChatColor.AQUA + "Skills for " + target.getName() + ":");
                player.sendMessage(ChatColor.GRAY + "Mining: " + ChatColor.GREEN + data.getMining());
                player.sendMessage(ChatColor.GRAY + "Farming: " + ChatColor.GREEN + data.getFarming());
                player.sendMessage(ChatColor.GRAY + "Combat: " + ChatColor.GREEN + data.getCombat());
                player.sendMessage(ChatColor.GRAY + "Foraging: " + ChatColor.GREEN + data.getForaging());
                player.sendMessage(ChatColor.GRAY + "Fishing: " + ChatColor.GREEN + data.getFishing());
                player.sendMessage(ChatColor.GRAY + "Alchemy: " + ChatColor.GREEN + data.getAlchemy());
                player.sendMessage(ChatColor.GRAY + "Enchanting: " + ChatColor.GREEN + data.getEnchanting());
            }
            case "coins" -> player.sendMessage(ChatColor.YELLOW + target.getName() + " has " + data.getCoins() + " coins.");
            default -> player.sendMessage(ChatColor.YELLOW + "Usage: /player <stats|skills|coins> [player]");
        }

        return true;
    }
}
