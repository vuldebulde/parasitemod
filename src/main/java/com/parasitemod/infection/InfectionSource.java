package com.parasitemod.infection;

public enum InfectionSource {
    PARASITIC_ATTACK("Parasitic Attack"),
    ORE_PROXIMITY("Ore Proximity"),
    SPORE_CLOUD("Spore Cloud"),
    PLAYER_WEAPON("Player Weapon"),
    UNKNOWN("Unknown");

    private final String displayName;

    InfectionSource(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
