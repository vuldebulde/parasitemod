package com.parasitemod.sounds;

import com.parasitemod.ParasiteMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Registry for all custom sound events
 * Atmospheric horror sounds for infection phases
 */
public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
        DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ParasiteMod.MOD_ID);

    // Whispers - creepy, hard to hear
    public static final RegistryObject<SoundEvent> WHISPER_1 = registerSound("whisper_1");
    public static final RegistryObject<SoundEvent> WHISPER_2 = registerSound("whisper_2");
    public static final RegistryObject<SoundEvent> WHISPER_3 = registerSound("whisper_3");
    public static final RegistryObject<SoundEvent> WHISPER_4 = registerSound("whisper_4");
    public static final RegistryObject<SoundEvent> WHISPER_5 = registerSound("whisper_5");

    // Breathing sounds - ominous, slow
    public static final RegistryObject<SoundEvent> BREATHING_SLOW = registerSound("breathing_slow");
    public static final RegistryObject<SoundEvent> BREATHING_HEAVY = registerSound("breathing_heavy");

    // Ambient horror - environmental distortion
    public static final RegistryObject<SoundEvent> AMBIENT_DRONE = registerSound("ambient_drone");
    public static final RegistryObject<SoundEvent> AMBIENT_STATIC = registerSound("ambient_static");
    public static final RegistryObject<SoundEvent> AMBIENT_ECHO = registerSound("ambient_echo");

    // Distorted natural sounds
    public static final RegistryObject<SoundEvent> RAIN_DISTORTED = registerSound("rain_distorted");
    public static final RegistryObject<SoundEvent> WIND_DISTORTED = registerSound("wind_distorted");

    // Infection sounds - player-specific
    public static final RegistryObject<SoundEvent> INFECTION_HEARTBEAT = registerSound("infection_heartbeat");
    public static final RegistryObject<SoundEvent> INFECTION_PULSE = registerSound("infection_pulse");
    public static final RegistryObject<SoundEvent> MUTATION_SQUELCH = registerSound("mutation_squelch");

    // Hive mind sounds
    public static final RegistryObject<SoundEvent> HIVE_MIND_CALL = registerSound("hive_mind_call");
    public static final RegistryObject<SoundEvent> HIVE_MIND_WHISPER = registerSound("hive_mind_whisper");

    // Tentacle sounds (Phase 4-5)
    public static final RegistryObject<SoundEvent> TENTACLE_EMERGE = registerSound("tentacle_emerge");
    public static final RegistryObject<SoundEvent> TENTACLE_WRITHE = registerSound("tentacle_writhe");
    public static final RegistryObject<SoundEvent> TENTACLE_ATTACK = registerSound("tentacle_attack");

    // Biome conversion sounds (Phase 4)
    public static final RegistryObject<SoundEvent> CHUNK_CORRUPTION_START = registerSound("chunk_corruption_start");
    public static final RegistryObject<SoundEvent> CHUNK_CORRUPTION_COMPLETE = registerSound("chunk_corruption_complete");
    public static final RegistryObject<SoundEvent> WASTELAND_AMBIENT = registerSound("wasteland_ambient");

    // Block infection sounds (Phase 4)
    public static final RegistryObject<SoundEvent> BLOCK_INFECT = registerSound("block_infect");
    public static final RegistryObject<SoundEvent> SPORE_BURST = registerSound("spore_burst");
    public static final RegistryObject<SoundEvent> PLANT_DEATH = registerSound("plant_death");

    // Apocalypse sound (Phase 5)
    public static final RegistryObject<SoundEvent> WORLD_SCREAM = registerSound("world_scream");

    /**
     * Helper method to register a sound event
     */
    private static RegistryObject<SoundEvent> registerSound(String name) {
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(ParasiteMod.MOD_ID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(location));
    }

    /**
     * Register sound events to the event bus
     */
    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }

    /**
     * Get a random whisper sound
     */
    public static SoundEvent getRandomWhisper() {
        SoundEvent[] whispers = {
            WHISPER_1.get(),
            WHISPER_2.get(),
            WHISPER_3.get(),
            WHISPER_4.get(),
            WHISPER_5.get()
        };
        return whispers[(int) (Math.random() * whispers.length)];
    }

    /**
     * Get a random breathing sound
     */
    public static SoundEvent getRandomBreathing() {
        return Math.random() < 0.5 ? BREATHING_SLOW.get() : BREATHING_HEAVY.get();
    }

    /**
     * Get a random ambient horror sound
     */
    public static SoundEvent getRandomAmbient() {
        SoundEvent[] ambients = {
            AMBIENT_DRONE.get(),
            AMBIENT_STATIC.get(),
            AMBIENT_ECHO.get()
        };
        return ambients[(int) (Math.random() * ambients.length)];
    }

    /**
     * Get a random tentacle sound (ambient)
     */
    public static SoundEvent getRandomTentacleAmbient() {
        return TENTACLE_WRITHE.get();
    }

    /**
     * Get tentacle emerge sound
     */
    public static SoundEvent getTentacleEmerge() {
        return TENTACLE_EMERGE.get();
    }

    /**
     * Get tentacle attack sound
     */
    public static SoundEvent getTentacleAttack() {
        return TENTACLE_ATTACK.get();
    }
}
