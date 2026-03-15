package com.woodspixel.skyblockcore.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class WPCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(ChatColor.DARK_GREEN + "==== WoodsPixel Core ====");
        sender.sendMessage(ChatColor.GREEN + "/island create" + ChatColor.GRAY + " - Create your SkyBlock island");
        sender.sendMessage(ChatColor.GREEN + "/island home" + ChatColor.GRAY + " - Teleport to your island");
        sender.sendMessage(ChatColor.GREEN + "/player stats" + ChatColor.GRAY + " - View your combat profile");
        sender.sendMessage(ChatColor.GREEN + "/minion list" + ChatColor.GRAY + " - View your minions");
        return true;
    }
}
