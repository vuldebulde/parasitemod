package com.parasitemod.hivemind;

/**
 * Different attack strategies the hive mind can employ
 */
public enum AttackStrategy {
    /**
     * Block known escape routes with hordes
     */
    BLOCK_ESCAPE("Block Escape Routes", 3),

    /**
     * Surround and siege player's base
     */
    SIEGE_BASE("Siege Base", 5),

    /**
     * Ambush player at predicted location
     */
    AMBUSH("Ambush", 2),

    /**
     * Frontal assault with overwhelming force
     */
    FRONTAL_ASSAULT("Frontal Assault", 4),

    /**
     * Multi-directional coordinated attack
     */
    COORDINATED_STRIKE("Coordinated Strike", 5),

    /**
     * Wear down player over time with persistent attacks
     */
    ATTRITION("War of Attrition", 3),

    /**
     * Send scouts to gather more intel before attacking
     */
    RECONNAISSANCE("Reconnaissance", 1);

    private final String displayName;
    private final int mobCountMultiplier; // How many mobs to spawn

    AttackStrategy(String displayName, int mobCountMultiplier) {
        this.displayName = displayName;
        this.mobCountMultiplier = mobCountMultiplier;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getMobCountMultiplier() {
        return mobCountMultiplier;
    }

    /**
     * Calculate how many mobs should be spawned for this strategy
     */
    public int calculateMobCount(int baseMobCount) {
        return baseMobCount * mobCountMultiplier;
    }
}
