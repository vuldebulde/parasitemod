package com.parasitemod.network;

import com.parasitemod.atmosphere.InfectionPhase;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Client-side storage for infection data synced from server
 * Used by rendering systems (sky color, fog, etc.)
 */
@OnlyIn(Dist.CLIENT)
public class ClientInfectionData {

    private static InfectionPhase currentPhase = InfectionPhase.CLEAN;
    private static int infectedMobs = 0;
    private static int infectedPlayers = 0;
    private static int infectedBlocks = 0;
    private static int convertedChunks = 0;
    private static double infectionPercentage = 0.0;

    /**
     * Set current infection phase (called by sync packet)
     */
    public static void setCurrentPhase(InfectionPhase phase) {
        currentPhase = phase;
    }

    /**
     * Get current infection phase
     */
    public static InfectionPhase getCurrentPhase() {
        return currentPhase;
    }

    /**
     * Set infected mob count
     */
    public static void setInfectedMobs(int count) {
        infectedMobs = count;
    }

    /**
     * Get infected mob count
     */
    public static int getInfectedMobs() {
        return infectedMobs;
    }

    /**
     * Set infected player count
     */
    public static void setInfectedPlayers(int count) {
        infectedPlayers = count;
    }

    /**
     * Get infected player count
     */
    public static int getInfectedPlayers() {
        return infectedPlayers;
    }

    /**
     * Set infected block count
     */
    public static void setInfectedBlocks(int count) {
        infectedBlocks = count;
    }

    /**
     * Get infected block count
     */
    public static int getInfectedBlocks() {
        return infectedBlocks;
    }

    /**
     * Set converted chunk count
     */
    public static void setConvertedChunks(int count) {
        convertedChunks = count;
    }

    /**
     * Get converted chunk count
     */
    public static int getConvertedChunks() {
        return convertedChunks;
    }

    /**
     * Set infection percentage (0.0 to 1.0)
     */
    public static void setInfectionPercentage(double percentage) {
        infectionPercentage = percentage;
    }

    /**
     * Get infection percentage (0.0 to 1.0)
     */
    public static double getInfectionPercentage() {
        return infectionPercentage;
    }

    /**
     * Get total infected (weighted)
     */
    public static int getTotalInfectedWeighted() {
        return infectedMobs + (infectedPlayers * 10) + (infectedBlocks / 100);
    }

    /**
     * Reset to clean state (for disconnecting from server)
     */
    public static void reset() {
        currentPhase = InfectionPhase.CLEAN;
        infectedMobs = 0;
        infectedPlayers = 0;
        infectedBlocks = 0;
        convertedChunks = 0;
        infectionPercentage = 0.0;
    }
}
