package com.parasitemod.sounds;

import com.parasitemod.atmosphere.InfectionPhase;
import com.parasitemod.atmosphere.WorldInfectionTracker;
import com.parasitemod.infection.InfectionHelper;
import com.parasitemod.infection.MutationTier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Handles atmospheric horror sound playback
 * Whispers, breathing, and distorted ambient sounds
 */
public class WhisperSoundHandler {
    private static final Random RANDOM = new Random();

    // Track last sound time per player
    private static final Map<UUID, Long> lastWhisperTime = new HashMap<>();
    private static final Map<UUID, Long> lastBreathingTime = new HashMap<>();
    private static final Map<UUID, Long> lastAmbientTime = new HashMap<>();

    // Sound intervals (in ticks)
    private static final int WHISPER_MIN_INTERVAL = 600;   // 30 seconds
    private static final int WHISPER_MAX_INTERVAL = 2400;  // 2 minutes

    private static final int BREATHING_MIN_INTERVAL = 1200; // 1 minute
    private static final int BREATHING_MAX_INTERVAL = 3600; // 3 minutes

    private static final int AMBIENT_MIN_INTERVAL = 800;    // 40 seconds
    private static final int AMBIENT_MAX_INTERVAL = 2000;   // 1 minute 40 seconds

    /**
     * Tick sound handler for a player
     * Called from player tick event
     */
    public static void tick(ServerPlayer player, ServerLevel level, long currentTime) {
        WorldInfectionTracker tracker = WorldInfectionTracker.get(level);
        InfectionPhase phase = tracker.getCurrentPhase();
        MutationTier playerTier = InfectionHelper.getMutationTier(player);

        UUID playerId = player.getUUID();

        // Phase 0: Environmental corruption sounds (whispers, ambient)
        if (phase.getTierEquivalent() == 0 && phase != InfectionPhase.CLEAN) {
            tryPlayWhisper(player, playerId, currentTime, phase);
            tryPlayAmbient(player, playerId, currentTime, phase);
        }

        // Phase 1+: Player infection sounds (breathing, heartbeat)
        if (playerTier.ordinal() >= MutationTier.EXPOSED.ordinal()) {
            tryPlayBreathing(player, playerId, currentTime, playerTier);
            tryPlayInfectionSounds(player, currentTime, playerTier);
        }

        // Phase 3+: Hive mind sounds
        if (phase.ordinal() >= InfectionPhase.MOB_TRANSFORMATION.ordinal()) {
            tryPlayHiveMindSounds(player, currentTime, phase);
        }
    }

    /**
     * Play whisper sounds randomly
     */
    private static void tryPlayWhisper(ServerPlayer player, UUID playerId, long currentTime, InfectionPhase phase) {
        Long lastTime = lastWhisperTime.get(playerId);
        int randomInterval = WHISPER_MIN_INTERVAL + RANDOM.nextInt(WHISPER_MAX_INTERVAL - WHISPER_MIN_INTERVAL);

        if (lastTime != null && currentTime - lastTime < randomInterval) {
            return;
        }

        // Probability based on phase
        double probability = phase.getEffectProbability() * 0.3; // 3-27% chance when checked

        if (RANDOM.nextDouble() < probability) {
            // Play whisper from random direction
            playPositionalSound(player, ModSounds.getRandomWhisper(), SoundSource.AMBIENT);
            lastWhisperTime.put(playerId, currentTime);
        }
    }

    /**
     * Play breathing sounds for infected players
     */
    private static void tryPlayBreathing(ServerPlayer player, UUID playerId, long currentTime, MutationTier tier) {
        Long lastTime = lastBreathingTime.get(playerId);
        int randomInterval = BREATHING_MIN_INTERVAL + RANDOM.nextInt(BREATHING_MAX_INTERVAL - BREATHING_MIN_INTERVAL);

        if (lastTime != null && currentTime - lastTime < randomInterval) {
            return;
        }

        // Higher tier = more frequent breathing sounds
        double probability = tier.ordinal() * 0.15; // 15-75% chance

        if (RANDOM.nextDouble() < probability) {
            // Play breathing sound directly to player (no position, feels internal)
            player.playNotifySound(ModSounds.getRandomBreathing(), SoundSource.PLAYERS, 0.5f, 1.0f);
            lastBreathingTime.put(playerId, currentTime);
        }
    }

    /**
     * Play ambient horror sounds
     */
    private static void tryPlayAmbient(ServerPlayer player, UUID playerId, long currentTime, InfectionPhase phase) {
        Long lastTime = lastAmbientTime.get(playerId);
        int randomInterval = AMBIENT_MIN_INTERVAL + RANDOM.nextInt(AMBIENT_MAX_INTERVAL - AMBIENT_MIN_INTERVAL);

        if (lastTime != null && currentTime - lastTime < randomInterval) {
            return;
        }

        // Probability based on phase
        double probability = phase.getEffectProbability() * 0.2; // 2-18% chance

        if (RANDOM.nextDouble() < probability) {
            // Play ambient sound from random direction
            playPositionalSound(player, ModSounds.getRandomAmbient(), SoundSource.AMBIENT);
            lastAmbientTime.put(playerId, currentTime);
        }
    }

    /**
     * Play infection-specific sounds (heartbeat, pulse, squelch)
     */
    private static void tryPlayInfectionSounds(ServerPlayer player, long currentTime, MutationTier tier) {
        // Heartbeat at Tier 2-3
        if (tier == MutationTier.INFECTED || tier == MutationTier.MUTATING) {
            if (RANDOM.nextDouble() < 0.05) { // 5% chance per check
                player.playNotifySound(ModSounds.INFECTION_HEARTBEAT.get(), SoundSource.PLAYERS, 0.6f, 0.9f);
            }
        }

        // Pulse at Tier 3-4
        if (tier == MutationTier.MUTATING || tier == MutationTier.TRANSFORMED) {
            if (RANDOM.nextDouble() < 0.04) { // 4% chance
                player.playNotifySound(ModSounds.INFECTION_PULSE.get(), SoundSource.PLAYERS, 0.5f, 1.0f);
            }
        }

        // Mutation squelch at Tier 3+
        if (tier.ordinal() >= MutationTier.MUTATING.ordinal()) {
            if (RANDOM.nextDouble() < 0.02) { // 2% chance (rare, disturbing)
                player.playNotifySound(ModSounds.MUTATION_SQUELCH.get(), SoundSource.PLAYERS, 0.7f, 0.8f);
            }
        }
    }

    /**
     * Play hive mind sounds during advanced phases
     */
    private static void tryPlayHiveMindSounds(ServerPlayer player, long currentTime, InfectionPhase phase) {
        // Hive mind call - rare, ominous
        if (RANDOM.nextDouble() < 0.01) { // 1% chance
            playPositionalSound(player, ModSounds.HIVE_MIND_CALL.get(), SoundSource.HOSTILE);
        }

        // Hive mind whisper - more common in apocalypse
        if (phase == InfectionPhase.APOCALYPSE && RANDOM.nextDouble() < 0.05) {
            playPositionalSound(player, ModSounds.HIVE_MIND_WHISPER.get(), SoundSource.AMBIENT);
        }
    }

    /**
     * Play sound from random direction around player
     * Creates 3D positional audio for immersion
     */
    private static void playPositionalSound(ServerPlayer player, SoundEvent sound, SoundSource source) {
        // Random position 5-15 blocks away
        double distance = 5.0 + RANDOM.nextDouble() * 10.0;
        double angle = RANDOM.nextDouble() * Math.PI * 2;
        double height = -2.0 + RANDOM.nextDouble() * 4.0; // -2 to +2 blocks

        Vec3 playerPos = player.position();
        double x = playerPos.x + Math.cos(angle) * distance;
        double y = playerPos.y + height;
        double z = playerPos.z + Math.sin(angle) * distance;

        // Play sound at calculated position
        player.level().playSound(
            null, // null = all nearby players hear it
            x, y, z,
            sound,
            source,
            0.4f, // volume
            0.8f + RANDOM.nextFloat() * 0.4f // pitch variation (0.8-1.2)
        );
    }

    /**
     * Play distorted ambient sound (rain, wind)
     * Used when weather is active
     */
    public static void playDistortedWeatherSound(ServerPlayer player, boolean isRaining) {
        if (!isRaining) {
            return;
        }

        if (RANDOM.nextDouble() < 0.02) { // 2% chance per check
            SoundEvent sound = RANDOM.nextBoolean() ?
                ModSounds.RAIN_DISTORTED.get() :
                ModSounds.WIND_DISTORTED.get();

            playPositionalSound(player, sound, SoundSource.WEATHER);
        }
    }

    /**
     * Clear cached data for player (on disconnect/death)
     */
    public static void clearPlayerData(UUID playerId) {
        lastWhisperTime.remove(playerId);
        lastBreathingTime.remove(playerId);
        lastAmbientTime.remove(playerId);
    }

    /**
     * Force play a specific sound for testing/debugging
     */
    public static void debugPlaySound(ServerPlayer player, String soundType) {
        SoundEvent sound = switch (soundType.toLowerCase()) {
            case "whisper" -> ModSounds.getRandomWhisper();
            case "breathing" -> ModSounds.getRandomBreathing();
            case "ambient" -> ModSounds.getRandomAmbient();
            case "heartbeat" -> ModSounds.INFECTION_HEARTBEAT.get();
            case "pulse" -> ModSounds.INFECTION_PULSE.get();
            case "squelch" -> ModSounds.MUTATION_SQUELCH.get();
            case "hive_call" -> ModSounds.HIVE_MIND_CALL.get();
            case "hive_whisper" -> ModSounds.HIVE_MIND_WHISPER.get();
            default -> null;
        };

        if (sound != null) {
            playPositionalSound(player, sound, SoundSource.MASTER);
        }
    }
}
