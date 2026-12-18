package dev.carrionwake;

public final class CarrionConfig {
    public static final int DEFAULT_HARVEST_SECONDS = 30;
    public static final double DEFAULT_FERAL_ZOMBIE_SPEED = 0.32;
    public static final int DEFAULT_BLIGHTED_SECONDS = 10;

    public int harvestSeconds = DEFAULT_HARVEST_SECONDS;
    public double feralZombieSpeed = DEFAULT_FERAL_ZOMBIE_SPEED;
    public boolean babyAnimalsLeaveCorpses = true;
    public boolean tamedAnimalsLeaveCorpses = false;
    public boolean fireCooksCorpses = true;
    public boolean showCountdown = true;
    public boolean feralsHuntAnimals = true;
    public int blightedSeconds = DEFAULT_BLIGHTED_SECONDS;

    public static CarrionConfig defaults() {
        return new CarrionConfig();
    }

    public void normalize() {
        harvestSeconds = CarrionRules.clampInt(harvestSeconds, 1, 600);
        blightedSeconds = CarrionRules.clampInt(blightedSeconds, 1, 600);
        if (!Double.isFinite(feralZombieSpeed)) {
            feralZombieSpeed = DEFAULT_FERAL_ZOMBIE_SPEED;
        }
        feralZombieSpeed = CarrionRules.clampDouble(feralZombieSpeed, 0.1, 0.6);
    }
}
