package com.parasitemod.world.biome;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.*;

/**
 * Parasitic Wasteland - The corrupted biome
 * Created when 80%+ of a chunk becomes infected
 *
 * Features:
 * - Purple fog and sky
 * - Reduced light levels
 * - 300% hostile mob spawn rate
 * - No passive mobs
 * - Constant purple particle effects
 * - Eerie ambient sounds
 */
public class ParasiticWastelandBiome {

    /**
     * Create the Parasitic Wasteland biome
     */
    public static Biome createBiome() {
        // Mob spawns - 300% hostile increase, no passive mobs
        MobSpawnSettings.Builder spawnBuilder = new MobSpawnSettings.Builder();

        // Hostile mobs spawn 3x more frequently
        spawnBuilder.addSpawn(MobCategory.MONSTER,
            new MobSpawnSettings.SpawnerData(EntityType.ZOMBIE, 300, 4, 8));
        spawnBuilder.addSpawn(MobCategory.MONSTER,
            new MobSpawnSettings.SpawnerData(EntityType.SKELETON, 300, 4, 8));
        spawnBuilder.addSpawn(MobCategory.MONSTER,
            new MobSpawnSettings.SpawnerData(EntityType.SPIDER, 300, 4, 8));
        spawnBuilder.addSpawn(MobCategory.MONSTER,
            new MobSpawnSettings.SpawnerData(EntityType.CREEPER, 200, 4, 6));
        spawnBuilder.addSpawn(MobCategory.MONSTER,
            new MobSpawnSettings.SpawnerData(EntityType.ENDERMAN, 50, 1, 4));

        // No passive mobs spawn naturally
        // No water creatures
        // No ambient creatures

        MobSpawnSettings spawnSettings = spawnBuilder.build();

        // Biome generation settings - minimal features
        BiomeGenerationSettings.Builder generationBuilder = new BiomeGenerationSettings.Builder();

        // Only add basic underground features
        BiomeDefaultFeatures.addDefaultCarversAndLakes(generationBuilder);
        BiomeDefaultFeatures.addDefaultOres(generationBuilder);

        // No trees, no flowers, no grass - dead wasteland
        // No vegetation features added

        BiomeGenerationSettings generationSettings = generationBuilder.build();

        // Special effects - purple fog and particles
        BiomeSpecialEffects.Builder effectsBuilder = new BiomeSpecialEffects.Builder()
            // Sky color - deep purple
            .skyColor(0x4a004a)

            // Fog color - purple mist
            .fogColor(0x660066)

            // Water color - corrupted purple
            .waterColor(0x330033)
            .waterFogColor(0x220022)

            // Foliage/grass colors - dead purple/gray
            .grassColorOverride(0x3a2a3a)
            .foliageColorOverride(0x4a3a4a)

            // Ambient particle effects - purple spores everywhere
            .ambientParticle(new AmbientParticleSettings(
                ParticleTypes.WITCH, // Purple particles
                0.01f // 1% chance per tick - constant spores
            ))

            // Ambient mood sound - eerie
            .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS)

            // Ambient additions - extra creepy sounds
            .ambientAdditionsSound(new AmbientAdditionsSettings(
                SoundEvents.AMBIENT_SOUL_SAND_VALLEY_MOOD,
                0.01 // Occasional creepy sounds
            ))

            // Music - ominous
            .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_NETHER_SOUL_SAND_VALLEY));

        BiomeSpecialEffects specialEffects = effectsBuilder.build();

        // Biome climate settings
        return new Biome.BiomeBuilder()
            .hasPrecipitation(false) // No rain in wasteland
            .temperature(0.3f) // Cool and dead
            .downfall(0.0f) // No precipitation
            .specialEffects(specialEffects)
            .mobSpawnSettings(spawnSettings)
            .generationSettings(generationSettings)
            .temperatureAdjustment(Biome.TemperatureModifier.NONE)
            .build();
    }

    /**
     * Get wasteland sky color for rendering
     */
    public static int getSkyColor() {
        return 0x4a004a; // Deep purple
    }

    /**
     * Get wasteland fog color for rendering
     */
    public static int getFogColor() {
        return 0x660066; // Purple mist
    }

    /**
     * Check if this biome should have reduced light levels
     * Used by rendering system to darken the wasteland
     */
    public static float getLightLevelMultiplier() {
        return 0.7f; // 30% darker than normal
    }

    /**
     * Get hostile spawn rate multiplier
     */
    public static float getHostileSpawnMultiplier() {
        return 3.0f; // 300% increase
    }
}
