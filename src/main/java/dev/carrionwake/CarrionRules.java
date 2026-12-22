package dev.carrionwake;

public final class CarrionRules {
    private CarrionRules() {
    }

    public static long deadline(long now, int harvestSeconds) {
        return now + harvestSeconds * 20L;
    }

    public static double feralZombieHealth(float width, float height) {
        double size = Math.max(0.0F, width) * Math.max(0.0F, height);
        int health = (int) Math.round(12.0 + 11.0 * size);
        return clampInt(health, 12, 32);
    }

    public static boolean shouldLeaveCorpse(boolean baby, boolean tamed, CarrionConfig config) {
        if (baby && !config.babyAnimalsLeaveCorpses) {
            return false;
        }
        return !tamed || config.tamedAnimalsLeaveCorpses;
    }

    public static boolean shouldEmitWarningParticles(long ticksRemaining) {
        return ticksRemaining > 0 && ticksRemaining <= 200 && ticksRemaining % 10 == 0;
    }

    public static int secondsLeft(long ticksRemaining) {
        return (int) Math.max(0L, (ticksRemaining + 19L) / 20L);
    }

    public static String countdownMessageKey(boolean peaceful) {
        return peaceful ? "message.carrionwake.decay" : "message.carrionwake.countdown";
    }

    public static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static double clampDouble(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
