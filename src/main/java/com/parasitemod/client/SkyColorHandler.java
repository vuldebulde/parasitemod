package com.parasitemod.client;

import com.parasitemod.atmosphere.InfectionPhase;
import com.parasitemod.network.ClientInfectionData;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Handles sky color modifications based on infection phase
 * Makes sky gradually turn purple/pink as infection spreads
 * Client-side only
 */
@OnlyIn(Dist.CLIENT)
public class SkyColorHandler {

    // Purple/pink color progression
    private static final int[] PHASE_COLORS = {
        0xFFFFFF, // CLEAN - Normal white
        0xFFE6F0, // RARE - Barely noticeable pink tint (2%)
        0xFFCCE0, // UNCOMMON - Slight pink (5%)
        0xFFAAD0, // COMMON - Noticeable purple-pink (10%)
        0xFF88C0, // SEVERE - Strong purple (20%)
        0xFF66B0, // EARLY_INFECTION - Very purple (30%)
        0xFF44A0, // MOB_TRANSFORMATION - Deep purple (40%)
        0xFF2290, // WORLD_CORRUPTION - Intense purple (50%)
        0xFF00FF  // APOCALYPSE - Full magenta (100%)
    };

    /**
     * Modify sky color based on infection phase
     * Called from client rendering
     */
    public static int modifySkyColor(int originalColor, Level level) {
        if (!(level instanceof ClientLevel clientLevel)) {
            return originalColor;
        }

        // Get infection phase (client needs to sync from server)
        InfectionPhase phase = getClientInfectionPhase(clientLevel);

        if (phase == InfectionPhase.CLEAN) {
            return originalColor; // No modification
        }

        // Get phase color tint
        int phaseColor = PHASE_COLORS[phase.ordinal()];

        // Blend original sky color with phase tint
        return blendColors(originalColor, phaseColor, getBlendStrength(phase));
    }

    /**
     * Modify fog color for infected atmosphere
     */
    public static int modifyFogColor(int originalColor, Level level) {
        if (!(level instanceof ClientLevel clientLevel)) {
            return originalColor;
        }

        InfectionPhase phase = getClientInfectionPhase(clientLevel);

        if (phase == InfectionPhase.CLEAN) {
            return originalColor;
        }

        // Purple fog tint
        int purpleTint = 0xFF44AA;
        return blendColors(originalColor, purpleTint, getBlendStrength(phase) * 0.5f);
    }

    /**
     * Get blend strength based on phase
     */
    private static float getBlendStrength(InfectionPhase phase) {
        return switch (phase) {
            case CLEAN -> 0.0f;
            case CORRUPTION_RARE -> 0.02f;        // 2% blend
            case CORRUPTION_UNCOMMON -> 0.05f;    // 5% blend
            case CORRUPTION_COMMON -> 0.10f;      // 10% blend
            case CORRUPTION_SEVERE -> 0.20f;      // 20% blend
            case EARLY_INFECTION -> 0.30f;        // 30% blend
            case MOB_TRANSFORMATION -> 0.40f;     // 40% blend
            case WORLD_CORRUPTION -> 0.50f;       // 50% blend
            case APOCALYPSE -> 0.80f;             // 80% blend
        };
    }

    /**
     * Blend two colors with given strength
     */
    private static int blendColors(int color1, int color2, float blend) {
        if (blend <= 0) return color1;
        if (blend >= 1) return color2;

        int r1 = (color1 >> 16) & 0xFF;
        int g1 = (color1 >> 8) & 0xFF;
        int b1 = color1 & 0xFF;

        int r2 = (color2 >> 16) & 0xFF;
        int g2 = (color2 >> 8) & 0xFF;
        int b2 = color2 & 0xFF;

        int r = (int) (r1 * (1 - blend) + r2 * blend);
        int g = (int) (g1 * (1 - blend) + g2 * blend);
        int b = (int) (b1 * (1 - blend) + b2 * blend);

        return (r << 16) | (g << 8) | b;
    }

    /**
     * Get infection phase on client
     * Synced from server via WorldInfectionSyncPacket
     */
    private static InfectionPhase getClientInfectionPhase(ClientLevel level) {
        // Use synced data from server
        return ClientInfectionData.getCurrentPhase();
    }

    /**
     * Apply brightness flicker effect
     * Makes sky briefly darken
     */
    public static float modifyBrightness(float originalBrightness, Level level) {
        if (!(level instanceof ClientLevel)) {
            return originalBrightness;
        }

        InfectionPhase phase = getClientInfectionPhase((ClientLevel) level);

        if (phase.ordinal() < InfectionPhase.CORRUPTION_COMMON.ordinal()) {
            return originalBrightness; // No flicker until Common phase
        }

        // Random brief darkness pulses
        long time = level.getGameTime();
        if (time % 200 == 0 && Math.random() < 0.1) { // 10% chance every 10 seconds
            return originalBrightness * 0.5f; // 50% darker briefly
        }

        // Gradual brightness reduction at higher phases
        float reduction = switch (phase) {
            case CORRUPTION_COMMON -> 0.95f;
            case CORRUPTION_SEVERE -> 0.90f;
            case EARLY_INFECTION -> 0.85f;
            case MOB_TRANSFORMATION -> 0.80f;
            case WORLD_CORRUPTION -> 0.70f;
            case APOCALYPSE -> 0.50f;
            default -> 1.0f;
        };

        return originalBrightness * reduction;
    }
}
