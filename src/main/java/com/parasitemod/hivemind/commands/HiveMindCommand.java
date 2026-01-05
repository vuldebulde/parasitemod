package com.parasitemod.hivemind.commands;

import net.minecraft.world.entity.Mob;

/**
 * Base interface for commands sent from Hive Mind to infected mobs
 * Allows central AI to control and coordinate mob behavior
 */
public interface HiveMindCommand {

    /**
     * Execute this command on the given mob
     * @param mob The infected mob to command
     */
    void execute(Mob mob);

    /**
     * Check if this command is still valid
     * @param mob The mob executing the command
     * @return true if command should continue, false if expired/completed
     */
    boolean isValid(Mob mob);

    /**
     * Get priority level of this command
     * Higher priority commands override lower priority ones
     * @return Priority level (0-10, 10 = highest)
     */
    default int getPriority() {
        return 5; // Medium priority by default
    }

    /**
     * Get command type name for debugging
     */
    String getCommandType();

    /**
     * Called when command is cancelled or completed
     */
    default void onComplete(Mob mob) {
        // Optional cleanup
    }
}
