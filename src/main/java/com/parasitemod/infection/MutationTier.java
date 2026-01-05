package com.parasitemod.infection;

public enum MutationTier {
    HEALTHY(0, "Healthy", 0x000000,
            0.0f, 0.0f, 0.0f, false, false),

    EXPOSED(1, "Exposed", 0x1a1a1a,
            0.0f, 0.0f, 0.0f, false, false),

    INFECTED(2, "Infected", 0x4a4a4a,
            0.1f, -0.1f, 0.0f, false, false),

    MUTATING(3, "Mutating", 0x7a4a7a,
            0.2f, 0.1f, 0.0f, false, true),

    TRANSFORMED(4, "Transformed", 0xaa4aaa,
            0.4f, 0.2f, 0.5f, true, true),

    FULLY_PARASITIC(5, "Fully Parasitic", 0xff00ff,
            1.0f, 0.4f, 1.0f, true, true);

    private final int tier;
    private final String name;
    private final int color;
    private final float damageMultiplier;
    private final float speedMultiplier;
    private final float healthMultiplier;
    private final boolean convertToHostile;
    private final boolean canSpreadInfection;

    MutationTier(int tier, String name, int color,
                 float damageMultiplier, float speedMultiplier, float healthMultiplier,
                 boolean convertToHostile, boolean canSpreadInfection) {
        this.tier = tier;
        this.name = name;
        this.color = color;
        this.damageMultiplier = damageMultiplier;
        this.speedMultiplier = speedMultiplier;
        this.healthMultiplier = healthMultiplier;
        this.convertToHostile = convertToHostile;
        this.canSpreadInfection = canSpreadInfection;
    }

    public int getTier() {
        return tier;
    }

    public String getName() {
        return name;
    }

    public int getColor() {
        return color;
    }

    public float getDamageMultiplier() {
        return damageMultiplier;
    }

    public float getSpeedMultiplier() {
        return speedMultiplier;
    }

    public float getHealthMultiplier() {
        return healthMultiplier;
    }

    public boolean shouldConvertToHostile() {
        return convertToHostile;
    }

    public boolean canSpreadInfection() {
        return canSpreadInfection;
    }

    public MutationTier next() {
        return tier < 5 ? values()[tier + 1] : this;
    }

    public MutationTier previous() {
        return tier > 0 ? values()[tier - 1] : this;
    }

    public static MutationTier fromTier(int tier) {
        if (tier < 0) return HEALTHY;
        if (tier > 5) return FULLY_PARASITIC;
        return values()[tier];
    }
}
