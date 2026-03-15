package com.woodspixel.skyblockcore.minions;

import com.woodspixel.skyblockcore.database.DatabaseManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class MinionManager {
    private final JavaPlugin plugin;
    private final DatabaseManager databaseManager;
    private final Map<UUID, List<Minion>> playerMinions;
    private BukkitTask productionTask;

    public MinionManager(JavaPlugin plugin, DatabaseManager databaseManager) {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
        this.playerMinions = new HashMap<>();
    }

    public Minion registerMinion(UUID owner, MinionType type) {
        int defaultInterval = plugin.getConfig().getInt("minion.production-interval", 60);
        Minion minion = new Minion(owner, type, 1, defaultInterval, 0);
        playerMinions.computeIfAbsent(owner, ignored -> new ArrayList<>()).add(minion);
        databaseManager.saveMinions(owner, playerMinions.get(owner));
        return minion;
    }

    public List<Minion> getMinions(UUID owner) {
        return playerMinions.computeIfAbsent(owner, databaseManager::loadMinions);
    }

    public void saveMinions(UUID owner) {
        List<Minion> minions = playerMinions.get(owner);
        if (minions != null) {
            databaseManager.saveMinions(owner, minions);
        }
    }

    public void saveAllMinions() {
        for (UUID owner : playerMinions.keySet()) {
            saveMinions(owner);
        }
    }

    public void loadMinions() {
        playerMinions.clear();
    }

    public Map<UUID, List<Minion>> getPlayerMinions() {
        return playerMinions;
    }

    public void startProductionTask() {
        int intervalSeconds = Math.max(1, plugin.getConfig().getInt("minion.production-interval", 60));
        long intervalTicks = intervalSeconds * 20L;

        productionTask = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            for (List<Minion> minions : playerMinions.values()) {
                for (Minion minion : minions) {
                    int generated = Math.max(1, minion.getMinionLevel());
                    minion.setResourceStorage(minion.getResourceStorage() + generated);
                }
            }
        }, intervalTicks, intervalTicks);
    }

    public void stopProductionTask() {
        if (productionTask != null) {
            productionTask.cancel();
            productionTask = null;
        }
    }
}
