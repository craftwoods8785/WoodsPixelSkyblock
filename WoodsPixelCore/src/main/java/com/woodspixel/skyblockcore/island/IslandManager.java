package com.woodspixel.skyblockcore.island;

import com.woodspixel.skyblockcore.database.DatabaseManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class IslandManager {
    private final JavaPlugin plugin;
    private final DatabaseManager databaseManager;
    private final Map<UUID, Island> islands;

    public IslandManager(JavaPlugin plugin, DatabaseManager databaseManager) {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
        this.islands = new HashMap<>();
    }

    public Island createIsland(UUID owner) {
        if (islands.containsKey(owner)) {
            return islands.get(owner);
        }

        World world = Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().get(0);
        Location spawn = world != null ? world.getSpawnLocation().clone().add(0.5, 1.0, 0.5) : null;
        Island island = new Island(owner, spawn);
        islands.put(owner, island);
        databaseManager.saveIsland(island);
        return island;
    }

    public boolean deleteIsland(UUID owner) {
        Island removed = islands.remove(owner);
        if (removed == null) {
            return false;
        }
        databaseManager.deleteIsland(owner);
        return true;
    }

    public boolean invitePlayer(UUID owner, UUID target) {
        Island island = islands.get(owner);
        if (island == null) {
            return false;
        }
        boolean result = island.addMember(target);
        if (result) {
            databaseManager.saveIsland(island);
        }
        return result;
    }

    public boolean removePlayer(UUID owner, UUID target) {
        Island island = islands.get(owner);
        if (island == null) {
            return false;
        }
        boolean result = island.removeMember(target);
        if (result) {
            databaseManager.saveIsland(island);
        }
        return result;
    }

    public boolean teleportPlayerToIsland(Player player, UUID owner) {
        Island island = islands.get(owner);
        if (island == null || island.getIslandLocation() == null) {
            return false;
        }
        return player.teleport(island.getIslandLocation());
    }

    public void saveIslands() {
        for (Island island : islands.values()) {
            databaseManager.saveIsland(island);
        }
    }

    public void loadIslands() {
        islands.clear();
        for (Island island : databaseManager.loadIslands()) {
            islands.put(island.getOwner(), island);
        }
        plugin.getLogger().info("Loaded " + islands.size() + " islands.");
    }

    public Island getIsland(UUID owner) {
        return islands.get(owner);
    }

    public Map<UUID, Island> getIslands() {
        return islands;
    }
}
