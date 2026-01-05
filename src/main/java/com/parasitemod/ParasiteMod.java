package com.parasitemod;

import com.parasitemod.blocks.BlockInfectionHelper;
import com.parasitemod.core.init.ModBlocks;
import com.parasitemod.core.init.ModItems;
import com.parasitemod.core.init.ModCreativeTabs;
import com.parasitemod.core.init.ModEntities;
import com.parasitemod.core.init.ModBiomes;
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
import com.parasitemod.entity.WhispererEntity;
import com.parasitemod.infection.InfectionData;
import com.parasitemod.network.ModNetworking;
import com.parasitemod.sounds.ModSounds;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(ParasiteMod.MOD_ID)
public class ParasiteMod {
    public static final String MOD_ID = "parasitemod";
    public static final Logger LOGGER = LogManager.getLogger();

    public ParasiteMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // Register deferred registers
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        ModBiomes.BIOMES.register(modEventBus);
        ModSounds.register(modEventBus);

        // Register capabilities
        modEventBus.addListener(this::registerCapabilities);

        // Register entity attributes
        modEventBus.addListener(this::registerEntityAttributes);

        // Register common setup
        modEventBus.addListener(this::commonSetup);

        LOGGER.info("Parasite Mod initialized! The infection begins...");
    }

    @SubscribeEvent
    public void commonSetup(net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // Initialize block infection mappings
            BlockInfectionHelper.initializeInfectionMap();
            LOGGER.info("Initialized block infection system");

            // Register network packets
            ModNetworking.registerPackets();
            LOGGER.info("Initialized network communication");
        });
    }

    @SubscribeEvent
    public void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(InfectionData.class);
        LOGGER.info("Registered infection capability system");
    }

    @SubscribeEvent
    public void registerEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.PARASITIC_ZOMBIE.get(), ParasiticZombieEntity.createAttributes().build());
        event.put(ModEntities.SCOUT.get(), ScoutEntity.createAttributes().build());
        event.put(ModEntities.BURROWER.get(), BurrowerEntity.createAttributes().build());
        event.put(ModEntities.INFECTED_HUMANOID.get(), InfectedHumanoidEntity.createAttributes().build());
        event.put(ModEntities.PARASITE_EGG.get(), ParasiteEggEntity.createAttributes().build());
        event.put(ModEntities.WHISPERER.get(), WhispererEntity.createAttributes().build());
        event.put(ModEntities.NEST.get(), NestEntity.createAttributes().build());
        event.put(ModEntities.OBLITERATOR.get(), ObliteratorEntity.createAttributes().build());
        event.put(ModEntities.NEST_TITAN.get(), NestTitanEntity.createAttributes().build());
        event.put(ModEntities.CULSHERS.get(), CulshersEntity.createAttributes().build());
        event.put(ModEntities.SOUND_HUNTER.get(), SoundHunterEntity.createAttributes().build());
        event.put(ModEntities.NIGHTMARE_BURROWER.get(), NightmareBurrowerEntity.createAttributes().build());
        event.put(ModEntities.CRUSHER.get(), CrusherEntity.createAttributes().build());
        event.put(ModEntities.OVERMIND.get(), OvermindEntity.createAttributes().build());
        LOGGER.info("Registered entity attributes");
    }
}
