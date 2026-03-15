package com.woodspixel.skyblockcore.database;

import com.woodspixel.skyblockcore.island.Island;
import com.woodspixel.skyblockcore.minions.Minion;
import com.woodspixel.skyblockcore.minions.MinionType;
import com.woodspixel.skyblockcore.player.PlayerData;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DatabaseManager {
    private final JavaPlugin plugin;
    private final DatabaseConnector connector;

    public DatabaseManager(JavaPlugin plugin, DatabaseConnector connector) {
        this.plugin = plugin;
        this.connector = connector;
    }

    public void initializeTables() {
        String players = "CREATE TABLE IF NOT EXISTS wp_players ("
                + "uuid VARCHAR(36) PRIMARY KEY,"
                + "coins DOUBLE NOT NULL,"
                + "health DOUBLE NOT NULL,"
                + "defense DOUBLE NOT NULL,"
                + "strength DOUBLE NOT NULL,"
                + "intelligence DOUBLE NOT NULL,"
                + "crit_chance DOUBLE NOT NULL,"
                + "crit_damage DOUBLE NOT NULL,"
                + "speed DOUBLE NOT NULL,"
                + "mining INT NOT NULL,"
                + "farming INT NOT NULL,"
                + "combat INT NOT NULL,"
                + "foraging INT NOT NULL,"
                + "fishing INT NOT NULL,"
                + "alchemy INT NOT NULL,"
                + "enchanting INT NOT NULL"
                + ")";

        String islands = "CREATE TABLE IF NOT EXISTS wp_islands ("
                + "owner_uuid VARCHAR(36) PRIMARY KEY,"
                + "members TEXT NOT NULL,"
                + "island_level INT NOT NULL,"
                + "location TEXT NOT NULL,"
                + "upgrades INT NOT NULL"
                + ")";

        String minions = "CREATE TABLE IF NOT EXISTS wp_minions ("
                + "id INT AUTO_INCREMENT PRIMARY KEY,"
                + "owner_uuid VARCHAR(36) NOT NULL,"
                + "minion_type VARCHAR(32) NOT NULL,"
                + "minion_level INT NOT NULL,"
                + "production_speed INT NOT NULL,"
                + "resource_storage INT NOT NULL"
                + ")";

        try (Connection connection = connector.getConnection();
             PreparedStatement playersSt = connection.prepareStatement(players);
             PreparedStatement islandsSt = connection.prepareStatement(islands);
             PreparedStatement minionsSt = connection.prepareStatement(minions)) {
            playersSt.executeUpdate();
            islandsSt.executeUpdate();
            minionsSt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().severe("Could not initialize database tables: " + e.getMessage());
        }
    }

    public void savePlayerData(UUID uuid, PlayerData data) {
        String sql = "INSERT INTO wp_players (uuid, coins, health, defense, strength, intelligence, crit_chance, crit_damage, speed, "
                + "mining, farming, combat, foraging, fishing, alchemy, enchanting) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE coins=VALUES(coins), health=VALUES(health), defense=VALUES(defense), "
                + "strength=VALUES(strength), intelligence=VALUES(intelligence), crit_chance=VALUES(crit_chance), "
                + "crit_damage=VALUES(crit_damage), speed=VALUES(speed), mining=VALUES(mining), farming=VALUES(farming), "
                + "combat=VALUES(combat), foraging=VALUES(foraging), fishing=VALUES(fishing), alchemy=VALUES(alchemy), enchanting=VALUES(enchanting)";

        try (Connection connection = connector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, uuid.toString());
            statement.setDouble(2, data.getCoins());
            statement.setDouble(3, data.getHealth());
            statement.setDouble(4, data.getDefense());
            statement.setDouble(5, data.getStrength());
            statement.setDouble(6, data.getIntelligence());
            statement.setDouble(7, data.getCritChance());
            statement.setDouble(8, data.getCritDamage());
            statement.setDouble(9, data.getSpeed());
            statement.setInt(10, data.getMining());
            statement.setInt(11, data.getFarming());
            statement.setInt(12, data.getCombat());
            statement.setInt(13, data.getForaging());
            statement.setInt(14, data.getFishing());
            statement.setInt(15, data.getAlchemy());
            statement.setInt(16, data.getEnchanting());
            statement.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("Failed saving player data for " + uuid + ": " + e.getMessage());
        }
    }

    public PlayerData loadPlayerData(UUID uuid) {
        String sql = "SELECT * FROM wp_players WHERE uuid = ?";

        try (Connection connection = connector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, uuid.toString());
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                PlayerData data = new PlayerData();
                data.setCoins(rs.getDouble("coins"));
                data.setHealth(rs.getDouble("health"));
                data.setDefense(rs.getDouble("defense"));
                data.setStrength(rs.getDouble("strength"));
                data.setIntelligence(rs.getDouble("intelligence"));
                data.setCritChance(rs.getDouble("crit_chance"));
                data.setCritDamage(rs.getDouble("crit_damage"));
                data.setSpeed(rs.getDouble("speed"));
                data.setMining(rs.getInt("mining"));
                data.setFarming(rs.getInt("farming"));
                data.setCombat(rs.getInt("combat"));
                data.setForaging(rs.getInt("foraging"));
                data.setFishing(rs.getInt("fishing"));
                data.setAlchemy(rs.getInt("alchemy"));
                data.setEnchanting(rs.getInt("enchanting"));
                return data;
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Failed loading player data for " + uuid + ": " + e.getMessage());
            return null;
        }
    }

    public void saveIsland(Island island) {
        String sql = "INSERT INTO wp_islands (owner_uuid, members, island_level, location, upgrades) VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE members=VALUES(members), island_level=VALUES(island_level), location=VALUES(location), upgrades=VALUES(upgrades)";

        String members = island.getMembers().stream().map(UUID::toString).reduce((a, b) -> a + "," + b).orElse("");

        try (Connection connection = connector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, island.getOwner().toString());
            statement.setString(2, members);
            statement.setInt(3, island.getIslandLevel());
            statement.setString(4, island.serializeLocation());
            statement.setInt(5, island.getIslandUpgrades());
            statement.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("Failed saving island for " + island.getOwner() + ": " + e.getMessage());
        }
    }

    public List<Island> loadIslands() {
        List<Island> islands = new ArrayList<>();
        String sql = "SELECT * FROM wp_islands";

        try (Connection connection = connector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                UUID owner = UUID.fromString(rs.getString("owner_uuid"));
                Island island = new Island(owner, Island.deserializeLocation(rs.getString("location")));
                island.setIslandLevel(rs.getInt("island_level"));
                island.setIslandUpgrades(rs.getInt("upgrades"));

                String membersRaw = rs.getString("members");
                if (membersRaw != null && !membersRaw.isBlank()) {
                    String[] memberSplit = membersRaw.split(",");
                    for (String member : memberSplit) {
                        try {
                            island.addMember(UUID.fromString(member));
                        } catch (IllegalArgumentException ignored) {
                            plugin.getLogger().warning("Skipping malformed island member UUID: " + member);
                        }
                    }
                }
                islands.add(island);
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Failed loading islands: " + e.getMessage());
        }

        return islands;
    }

    public void deleteIsland(UUID ownerUuid) {
        String sql = "DELETE FROM wp_islands WHERE owner_uuid = ?";

        try (Connection connection = connector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, ownerUuid.toString());
            statement.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("Failed deleting island for " + ownerUuid + ": " + e.getMessage());
        }
    }

    public void saveMinions(UUID owner, List<Minion> minions) {
        String deleteSql = "DELETE FROM wp_minions WHERE owner_uuid = ?";
        String insertSql = "INSERT INTO wp_minions (owner_uuid, minion_type, minion_level, production_speed, resource_storage) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = connector.getConnection();
             PreparedStatement deleteStatement = connection.prepareStatement(deleteSql);
             PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {
            deleteStatement.setString(1, owner.toString());
            deleteStatement.executeUpdate();

            for (Minion minion : minions) {
                insertStatement.setString(1, owner.toString());
                insertStatement.setString(2, minion.getMinionType().name());
                insertStatement.setInt(3, minion.getMinionLevel());
                insertStatement.setInt(4, minion.getProductionSpeed());
                insertStatement.setInt(5, minion.getResourceStorage());
                insertStatement.addBatch();
            }
            insertStatement.executeBatch();
        } catch (SQLException e) {
            plugin.getLogger().warning("Failed saving minions for " + owner + ": " + e.getMessage());
        }
    }

    public List<Minion> loadMinions(UUID owner) {
        List<Minion> minions = new ArrayList<>();
        String sql = "SELECT * FROM wp_minions WHERE owner_uuid = ?";

        try (Connection connection = connector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, owner.toString());

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    MinionType type;
                    try {
                        type = MinionType.valueOf(rs.getString("minion_type"));
                    } catch (IllegalArgumentException ex) {
                        plugin.getLogger().warning("Unknown minion type for " + owner + ", skipping row.");
                        continue;
                    }
                    Minion minion = new Minion(
                            owner,
                            type,
                            rs.getInt("minion_level"),
                            rs.getInt("production_speed"),
                            rs.getInt("resource_storage")
                    );
                    minions.add(minion);
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Failed loading minions for " + owner + ": " + e.getMessage());
        }

        return minions;
    }
}
