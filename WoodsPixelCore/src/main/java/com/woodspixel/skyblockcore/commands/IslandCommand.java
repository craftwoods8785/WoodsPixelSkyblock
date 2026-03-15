package com.woodspixel.skyblockcore.commands;

import com.woodspixel.skyblockcore.island.Island;
import com.woodspixel.skyblockcore.island.IslandManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

public class IslandCommand implements CommandExecutor {
    private final IslandManager islandManager;

    public IslandCommand(IslandManager islandManager) {
        this.islandManager = islandManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use island commands.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.YELLOW + "Usage: /island <create|home|invite|kick>");
            return true;
        }

        String sub = args[0].toLowerCase();
        UUID owner = player.getUniqueId();

        switch (sub) {
            case "create" -> {
                Island island = islandManager.createIsland(owner);
                player.sendMessage(ChatColor.GREEN + "Island ready at level " + island.getIslandLevel() + "!");
                islandManager.teleportPlayerToIsland(player, owner);
            }
            case "home" -> {
                boolean teleported = islandManager.teleportPlayerToIsland(player, owner);
                if (!teleported) {
                    player.sendMessage(ChatColor.RED + "You do not have an island yet. Use /island create.");
                } else {
                    player.sendMessage(ChatColor.GREEN + "Teleported to your island.");
                }
            }
            case "invite" -> {
                if (args.length < 2) {
                    player.sendMessage(ChatColor.YELLOW + "Usage: /island invite <player>");
                    return true;
                }

                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    player.sendMessage(ChatColor.RED + "That player is not online.");
                    return true;
                }

                boolean invited = islandManager.invitePlayer(owner, target.getUniqueId());
                if (invited) {
                    player.sendMessage(ChatColor.GREEN + "Invited " + target.getName() + " to your island.");
                    target.sendMessage(ChatColor.AQUA + player.getName() + " invited you to their island.");
                } else {
                    player.sendMessage(ChatColor.RED + "Could not invite player. Create your island first or they are already invited.");
                }
            }
            case "kick" -> {
                if (args.length < 2) {
                    player.sendMessage(ChatColor.YELLOW + "Usage: /island kick <player>");
                    return true;
                }

                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    player.sendMessage(ChatColor.RED + "That player is not online.");
                    return true;
                }

                boolean removed = islandManager.removePlayer(owner, target.getUniqueId());
                if (removed) {
                    player.sendMessage(ChatColor.GREEN + "Removed " + target.getName() + " from island members.");
                    target.sendMessage(ChatColor.RED + "You were removed from " + player.getName() + "'s island.");
                } else {
                    player.sendMessage(ChatColor.RED + "Could not remove player from your island.");
                }
            }
            default -> player.sendMessage(ChatColor.YELLOW + "Usage: /island <create|home|invite|kick>");
        }

        return true;
    }
}
