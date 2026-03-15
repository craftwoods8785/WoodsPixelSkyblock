package com.woodspixel.skyblockcore.island;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Island {
    private final UUID owner;
    private final List<UUID> members;
    private int islandLevel;
    private Location islandLocation;
    private int islandUpgrades;

    public Island(UUID owner, Location islandLocation) {
        this.owner = owner;
        this.islandLocation = islandLocation;
        this.members = new ArrayList<>();
        this.islandLevel = 1;
        this.islandUpgrades = 0;
    }

    public UUID getOwner() {
        return owner;
    }

    public List<UUID> getMembers() {
        return members;
    }

    public int getIslandLevel() {
        return islandLevel;
    }

    public void setIslandLevel(int islandLevel) {
        this.islandLevel = Math.max(1, islandLevel);
    }

    public Location getIslandLocation() {
        return islandLocation;
    }

    public void setIslandLocation(Location islandLocation) {
        this.islandLocation = islandLocation;
    }

    public int getIslandUpgrades() {
        return islandUpgrades;
    }

    public void setIslandUpgrades(int islandUpgrades) {
        this.islandUpgrades = Math.max(0, islandUpgrades);
    }

    public boolean addMember(UUID uuid) {
        if (uuid == null || members.contains(uuid) || owner.equals(uuid)) {
            return false;
        }
        return members.add(uuid);
    }

    public boolean removeMember(UUID uuid) {
        return members.remove(uuid);
    }

    public String serializeLocation() {
        if (islandLocation == null || islandLocation.getWorld() == null) {
            return "";
        }
        return islandLocation.getWorld().getName() + ";"
                + islandLocation.getX() + ";"
                + islandLocation.getY() + ";"
                + islandLocation.getZ() + ";"
                + islandLocation.getYaw() + ";"
                + islandLocation.getPitch();
    }

    public static Location deserializeLocation(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }

        String[] split = raw.split(";");
        if (split.length != 6) {
            return null;
        }

        World world = Bukkit.getWorld(split[0]);
        if (world == null) {
            return null;
        }

        try {
            double x = Double.parseDouble(split[1]);
            double y = Double.parseDouble(split[2]);
            double z = Double.parseDouble(split[3]);
            float yaw = Float.parseFloat(split[4]);
            float pitch = Float.parseFloat(split[5]);
            return new Location(world, x, y, z, yaw, pitch);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
