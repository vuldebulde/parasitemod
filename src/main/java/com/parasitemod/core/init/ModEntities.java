package com.parasitemod.core.init;

import com.parasitemod.ParasiteMod;
import com.parasitemod.entity.BurrowerEntity;
import com.parasitemod.entity.CrusherEntity;
import com.parasitemod.entity.CulshersEntity;
import com.parasitemod.entity.InfectedHumanoidEntity;
import com.parasitemod.entity.NestEntity;
import com.parasitemod.entity.NestTitanEntity;
import com.parasitemod.entity.NightmareBurrowerEntity;
import com.parasitemod.entity.ObliteratorEntity;
import com.parasitemod.entity.OvermindEntity;
import com.parasitemod.entity.ParasiteEggEntity;
import com.parasitemod.entity.ParasiticZombieEntity;
import com.parasitemod.entity.ScoutEntity;
import com.parasitemod.entity.SoundHunterEntity;
import com.parasitemod.entity.SporeCloudEntity;
import com.parasitemod.entity.WhispererEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, ParasiteMod.MOD_ID);

    public static final RegistryObject<EntityType<ParasiticZombieEntity>> PARASITIC_ZOMBIE =
            ENTITIES.register("parasitic_zombie", () -> EntityType.Builder.of(
                    ParasiticZombieEntity::new,
                    MobCategory.MONSTER
            )
            .sized(0.6F, 1.95F)
            .clientTrackingRange(8)
            .build("parasitic_zombie"));

    public static final RegistryObject<EntityType<SporeCloudEntity>> SPORE_CLOUD =
            ENTITIES.register("spore_cloud", () -> EntityType.Builder.<SporeCloudEntity>of(
                    SporeCloudEntity::new,
                    MobCategory.MISC
            )
            .sized(6.0F, 1.0F)
            .clientTrackingRange(10)
            .updateInterval(10)
            .build("spore_cloud"));

    public static final RegistryObject<EntityType<ScoutEntity>> SCOUT =
            ENTITIES.register("scout", () -> EntityType.Builder.of(
                    ScoutEntity::new,
                    MobCategory.MONSTER
            )
            .sized(0.4F, 1.2F)  // Small and sneaky
            .clientTrackingRange(10)
            .build("scout"));

    public static final RegistryObject<EntityType<BurrowerEntity>> BURROWER =
            ENTITIES.register("burrower", () -> EntityType.Builder.of(
                    BurrowerEntity::new,
                    MobCategory.MONSTER
            )
            .sized(0.8F, 0.8F)  // Worm-like, compact
            .clientTrackingRange(10)
            .build("burrower"));

    public static final RegistryObject<EntityType<InfectedHumanoidEntity>> INFECTED_HUMANOID =
            ENTITIES.register("infected_humanoid", () -> EntityType.Builder.of(
                    InfectedHumanoidEntity::new,
                    MobCategory.MONSTER
            )
            .sized(0.6F, 1.95F)  // Human-sized
            .clientTrackingRange(8)
            .build("infected_humanoid"));

    public static final RegistryObject<EntityType<ParasiteEggEntity>> PARASITE_EGG =
            ENTITIES.register("parasite_egg", () -> EntityType.Builder.of(
                    ParasiteEggEntity::new,
                    MobCategory.MISC
            )
            .sized(1.0F, 1.5F)  // Egg-shaped, taller than wide
            .clientTrackingRange(10)
            .build("parasite_egg"));

    public static final RegistryObject<EntityType<WhispererEntity>> WHISPERER =
            ENTITIES.register("whisperer", () -> EntityType.Builder.of(
                    WhispererEntity::new,
                    MobCategory.MONSTER
            )
            .sized(0.6F, 1.8F)  // Human-like, slightly smaller
            .clientTrackingRange(12)
            .build("whisperer"));

    public static final RegistryObject<EntityType<NestEntity>> NEST =
            ENTITIES.register("nest", () -> EntityType.Builder.of(
                    NestEntity::new,
                    MobCategory.MONSTER
            )
            .sized(2.5F, 3.0F)  // Large fortress structure
            .clientTrackingRange(16)
            .build("nest"));

    public static final RegistryObject<EntityType<ObliteratorEntity>> OBLITERATOR =
            ENTITIES.register("obliterator", () -> EntityType.Builder.of(
                    ObliteratorEntity::new,
                    MobCategory.MONSTER
            )
            .sized(1.2F, 2.5F)  // Large, imposing
            .clientTrackingRange(10)
            .build("obliterator"));

    public static final RegistryObject<EntityType<NestTitanEntity>> NEST_TITAN =
            ENTITIES.register("nest_titan", () -> EntityType.Builder.of(
                    NestTitanEntity::new,
                    MobCategory.MONSTER
            )
            .sized(2.0F, 4.0F)  // Massive elite boss
            .clientTrackingRange(16)
            .build("nest_titan"));

    public static final RegistryObject<EntityType<CulshersEntity>> CULSHERS =
            ENTITIES.register("culshers", () -> EntityType.Builder.of(
                    CulshersEntity::new,
                    MobCategory.MONSTER
            )
            .sized(0.9F, 0.6F)  // Flying, compact
            .clientTrackingRange(12)
            .build("culshers"));

    public static final RegistryObject<EntityType<SoundHunterEntity>> SOUND_HUNTER =
            ENTITIES.register("sound_hunter", () -> EntityType.Builder.of(
                    SoundHunterEntity::new,
                    MobCategory.MONSTER
            )
            .sized(0.8F, 2.0F)  // Humanoid
            .clientTrackingRange(12)
            .build("sound_hunter"));

    public static final RegistryObject<EntityType<NightmareBurrowerEntity>> NIGHTMARE_BURROWER =
            ENTITIES.register("nightmare_burrower", () -> EntityType.Builder.of(
                    NightmareBurrowerEntity::new,
                    MobCategory.MONSTER
            )
            .sized(1.2F, 1.2F)  // Larger burrower
            .clientTrackingRange(16)
            .build("nightmare_burrower"));

    public static final RegistryObject<EntityType<CrusherEntity>> CRUSHER =
            ENTITIES.register("crusher", () -> EntityType.Builder.of(
                    CrusherEntity::new,
                    MobCategory.MONSTER
            )
            .sized(1.8F, 3.5F)  // Massive tank
            .clientTrackingRange(16)
            .build("crusher"));

    public static final RegistryObject<EntityType<OvermindEntity>> OVERMIND =
            ENTITIES.register("overmind", () -> EntityType.Builder.of(
                    OvermindEntity::new,
                    MobCategory.MONSTER
            )
            .sized(2.5F, 4.5F)  // Final boss size
            .clientTrackingRange(16)
            .build("overmind"));
}
