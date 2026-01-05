package com.parasitemod.atmosphere;

/**
 * Represents the global infection phase of the world
 * Determines atmospheric effects and environmental corruption
 */
public enum InfectionPhase {
    // Phase 0: Pre-infection environmental corruption
    CLEAN(0, "Clean", 0, 0.0),
    CORRUPTION_RARE(0, "Subtle Corruption", 10, 0.10),
    CORRUPTION_UNCOMMON(0, "Growing Corruption", 50, 0.30),
    CORRUPTION_COMMON(0, "Widespread Corruption", 100, 0.60),
    CORRUPTION_SEVERE(0, "Severe Corruption", 200, 0.90),

    // Phase 1-2: Early infection (tied to player tiers 1-2)
    EARLY_INFECTION(1, "Early Infection", 300, 1.0),

    // Phase 3: Mob transformation (tier 3-4)
    MOB_TRANSFORMATION(3, "Mob Transformation", 500, 1.0),

    // Phase 4: World corruption (tier 4+)
    WORLD_CORRUPTION(4, "World Corruption", 1000, 1.0),

    // Phase 5: Total apocalypse (tier 5)
    APOCALYPSE(5, "Parasitic Apocalypse", 2000, 1.0);

    private final int tierEquivalent;
    private final String displayName;
    private final int requiredInfectedCount;
    private final double effectProbability;

    InfectionPhase(int tierEquivalent, String displayName, int requiredInfectedCount, double effectProbability) {
        this.tierEquivalent = tierEquivalent;
        this.displayName = displayName;
        this.requiredInfectedCount = requiredInfectedCount;
        this.effectProbability = effectProbability;
    }

    /**
     * Get the infection phase based on total infected entities
     */
    public static InfectionPhase fromInfectedCount(int totalInfected) {
        if (totalInfected >= APOCALYPSE.requiredInfectedCount) {
            return APOCALYPSE;
        } else if (totalInfected >= WORLD_CORRUPTION.requiredInfectedCount) {
            return WORLD_CORRUPTION;
        } else if (totalInfected >= MOB_TRANSFORMATION.requiredInfectedCount) {
            return MOB_TRANSFORMATION;
        } else if (totalInfected >= EARLY_INFECTION.requiredInfectedCount) {
            return EARLY_INFECTION;
        } else if (totalInfected >= CORRUPTION_SEVERE.requiredInfectedCount) {
            return CORRUPTION_SEVERE;
        } else if (totalInfected >= CORRUPTION_COMMON.requiredInfectedCount) {
            return CORRUPTION_COMMON;
        } else if (totalInfected >= CORRUPTION_UNCOMMON.requiredInfectedCount) {
            return CORRUPTION_UNCOMMON;
        } else if (totalInfected >= CORRUPTION_RARE.requiredInfectedCount) {
            return CORRUPTION_RARE;
        }
        return CLEAN;
    }

    /**
     * Check if environmental effects should trigger (based on probability)
     */
    public boolean shouldTriggerEffect() {
        return Math.random() < effectProbability;
    }

    /**
     * Check if this phase is at least as advanced as another phase
     */
    public boolean isAtLeast(InfectionPhase other) {
        return this.requiredInfectedCount >= other.requiredInfectedCount;
    }

    public int getTierEquivalent() {
        return tierEquivalent;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getRequiredInfectedCount() {
        return requiredInfectedCount;
    }

    public double getEffectProbability() {
        return effectProbability;
    }

    /**
     * Get color for this phase (for visual effects)
     */
    public int getColor() {
        return switch (this) {
            case CLEAN -> 0xFFFFFF;
            case CORRUPTION_RARE -> 0x1a0a1a;
            case CORRUPTION_UNCOMMON -> 0x2a1a2a;
            case CORRUPTION_COMMON -> 0x4a1a4a;
            case CORRUPTION_SEVERE -> 0x6a2a6a;
            case EARLY_INFECTION -> 0x7a3a7a;
            case MOB_TRANSFORMATION -> 0x8a4a8a;
            case WORLD_CORRUPTION -> 0xaa4aaa;
            case APOCALYPSE -> 0xff00ff;
        };
    }
}
