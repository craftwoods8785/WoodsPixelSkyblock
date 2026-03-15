package com.woodspixel.skyblockcore.player;

public class PlayerData {
    private double coins;
    private double health;
    private double defense;
    private double strength;
    private double intelligence;
    private double critChance;
    private double critDamage;
    private double speed;

    private int mining;
    private int farming;
    private int combat;
    private int foraging;
    private int fishing;
    private int alchemy;
    private int enchanting;

    public PlayerData() {
        this.coins = 0.0;
        this.health = 100.0;
        this.defense = 0.0;
        this.strength = 0.0;
        this.intelligence = 100.0;
        this.critChance = 30.0;
        this.critDamage = 50.0;
        this.speed = 100.0;
        this.mining = 1;
        this.farming = 1;
        this.combat = 1;
        this.foraging = 1;
        this.fishing = 1;
        this.alchemy = 1;
        this.enchanting = 1;
    }

    public double getCoins() {
        return coins;
    }

    public void setCoins(double coins) {
        this.coins = Math.max(0.0, coins);
    }

    public double getHealth() {
        return health;
    }

    public void setHealth(double health) {
        this.health = Math.max(1.0, health);
    }

    public double getDefense() {
        return defense;
    }

    public void setDefense(double defense) {
        this.defense = Math.max(0.0, defense);
    }

    public double getStrength() {
        return strength;
    }

    public void setStrength(double strength) {
        this.strength = Math.max(0.0, strength);
    }

    public double getIntelligence() {
        return intelligence;
    }

    public void setIntelligence(double intelligence) {
        this.intelligence = Math.max(0.0, intelligence);
    }

    public double getCritChance() {
        return critChance;
    }

    public void setCritChance(double critChance) {
        this.critChance = Math.max(0.0, critChance);
    }

    public double getCritDamage() {
        return critDamage;
    }

    public void setCritDamage(double critDamage) {
        this.critDamage = Math.max(0.0, critDamage);
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = Math.max(0.0, speed);
    }

    public int getMining() {
        return mining;
    }

    public void setMining(int mining) {
        this.mining = Math.max(1, mining);
    }

    public int getFarming() {
        return farming;
    }

    public void setFarming(int farming) {
        this.farming = Math.max(1, farming);
    }

    public int getCombat() {
        return combat;
    }

    public void setCombat(int combat) {
        this.combat = Math.max(1, combat);
    }

    public int getForaging() {
        return foraging;
    }

    public void setForaging(int foraging) {
        this.foraging = Math.max(1, foraging);
    }

    public int getFishing() {
        return fishing;
    }

    public void setFishing(int fishing) {
        this.fishing = Math.max(1, fishing);
    }

    public int getAlchemy() {
        return alchemy;
    }

    public void setAlchemy(int alchemy) {
        this.alchemy = Math.max(1, alchemy);
    }

    public int getEnchanting() {
        return enchanting;
    }

    public void setEnchanting(int enchanting) {
        this.enchanting = Math.max(1, enchanting);
    }
}
