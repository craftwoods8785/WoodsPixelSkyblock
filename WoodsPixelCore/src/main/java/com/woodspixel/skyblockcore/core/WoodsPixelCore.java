package com.woodspixel.skyblockcore.core;

import com.woodspixel.skyblockcore.commands.IslandCommand;
import com.woodspixel.skyblockcore.commands.MinionCommand;
import com.woodspixel.skyblockcore.commands.PlayerCommand;
import com.woodspixel.skyblockcore.commands.WPCommand;
import com.woodspixel.skyblockcore.database.DatabaseConnector;
import com.woodspixel.skyblockcore.database.DatabaseManager;
import com.woodspixel.skyblockcore.island.IslandManager;
import com.woodspixel.skyblockcore.minions.MinionManager;
import com.woodspixel.skyblockcore.player.PlayerManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.SQLException;

public class WoodsPixelCore extends JavaPlugin {
    private PlayerManager playerManager;
    private IslandManager islandManager;
    private MinionManager minionManager;
    private DatabaseConnector databaseConnector;
    private DatabaseManager databaseManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        databaseConnector = new DatabaseConnector(this);

        try {
            databaseConnector.connect();
            getLogger().info("Connected to MySQL database.");
        } catch (SQLException e) {
            getLogger().severe("Failed to connect to MySQL. Disabling plugin. Reason: " + e.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        databaseManager = new DatabaseManager(this, databaseConnector);
        databaseManager.initializeTables();

        playerManager = new PlayerManager(this, databaseManager);
        islandManager = new IslandManager(this, databaseManager);
        minionManager = new MinionManager(this, databaseManager);

        islandManager.loadIslands();
        minionManager.loadMinions();

        getServer().getPluginManager().registerEvents(playerManager, this);
        registerCommands();
        minionManager.startProductionTask();

        for (Player onlinePlayer : getServer().getOnlinePlayers()) {
            playerManager.loadPlayerData(onlinePlayer);
            minionManager.getMinions(onlinePlayer.getUniqueId());
        }

        getLogger().info("WoodsPixelCore enabled successfully.");
    }

    @Override
    public void onDisable() {
        if (playerManager != null) {
            playerManager.saveAll();
        }
        if (islandManager != null) {
            islandManager.saveIslands();
        }
        if (minionManager != null) {
            minionManager.stopProductionTask();
            minionManager.saveAllMinions();
        }
        if (databaseConnector != null) {
            databaseConnector.disconnect();
        }
        getLogger().info("WoodsPixelCore disabled.");
    }

    private void registerCommands() {
        PluginCommand wp = getCommand("wp");
        PluginCommand island = getCommand("island");
        PluginCommand player = getCommand("player");
        PluginCommand minion = getCommand("minion");

        if (wp != null) {
            wp.setExecutor(new WPCommand());
        }
        if (island != null) {
            island.setExecutor(new IslandCommand(islandManager));
        }
        if (player != null) {
            player.setExecutor(new PlayerCommand(playerManager));
        }
        if (minion != null) {
            minion.setExecutor(new MinionCommand(minionManager));
        }
    }

    public PlayerManager getPlayerManager() {
        return playerManager;
    }

    public IslandManager getIslandManager() {
        return islandManager;
    }

    public MinionManager getMinionManager() {
        return minionManager;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public DatabaseConnector getDatabaseConnector() {
        return databaseConnector;
    }
}
