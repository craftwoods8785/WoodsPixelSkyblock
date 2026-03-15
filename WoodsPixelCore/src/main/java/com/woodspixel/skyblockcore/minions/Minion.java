package com.woodspixel.skyblockcore.minions;

import java.util.UUID;

public class Minion {
    private final UUID owner;
    private final MinionType minionType;
    private int minionLevel;
    private int productionSpeed;
    private int resourceStorage;

    public Minion(UUID owner, MinionType minionType, int minionLevel, int productionSpeed, int resourceStorage) {
        this.owner = owner;
        this.minionType = minionType;
        this.minionLevel = Math.max(1, minionLevel);
        this.productionSpeed = Math.max(1, productionSpeed);
        this.resourceStorage = Math.max(0, resourceStorage);
    }

    public UUID getOwner() {
        return owner;
    }

    public MinionType getMinionType() {
        return minionType;
    }

    public int getMinionLevel() {
        return minionLevel;
    }

    public void setMinionLevel(int minionLevel) {
        this.minionLevel = Math.max(1, minionLevel);
    }

    public int getProductionSpeed() {
        return productionSpeed;
    }

    public void setProductionSpeed(int productionSpeed) {
        this.productionSpeed = Math.max(1, productionSpeed);
    }

    public int getResourceStorage() {
        return resourceStorage;
    }

    public void setResourceStorage(int resourceStorage) {
        this.resourceStorage = Math.max(0, resourceStorage);
    }
}
