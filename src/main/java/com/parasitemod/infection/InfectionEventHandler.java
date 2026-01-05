package com.parasitemod.infection;

import com.parasitemod.ParasiteMod;
import com.parasitemod.core.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ParasiteMod.MOD_ID)
public class InfectionEventHandler {

    /**
     * Attach infection capability to all living entities
     */
    @SubscribeEvent
    public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof LivingEntity) {
            InfectionDataProvider provider = new InfectionDataProvider();
            event.addCapability(InfectionDataProvider.IDENTIFIER, provider);

            // Set immunity for certain entities
            LivingEntity entity = (LivingEntity) event.getObject();
            if (InfectionHelper.shouldBeImmune(entity)) {
                provider.getCapability(InfectionDataProvider.INFECTION_DATA)
                        .ifPresent(data -> data.setImmune(true));
            }
        }
    }

    /**
     * Tick infection data every tick
     * Also handles ore proximity infection
     */
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();

        if (!entity.level().isClientSide()) {
            // Tick mutation progression
            InfectionHelper.tickInfection(entity);

            // Check for ore proximity infection (every 20 ticks = 1 second)
            if (entity.tickCount % 20 == 0) {
                checkOreProximityInfection(entity);
            }
        }
    }

    /**
     * Check if entity is near parasitic ore and infect with low probability
     */
    private static void checkOreProximityInfection(LivingEntity entity) {
        // Don't check if already infected or immune
        if (InfectionHelper.isInfected(entity) || InfectionHelper.isImmune(entity)) {
            return;
        }

        BlockPos entityPos = entity.blockPosition();
        int searchRadius = 5;

        // Search for nearby parasitic ore
        for (BlockPos pos : BlockPos.betweenClosed(
                entityPos.offset(-searchRadius, -searchRadius, -searchRadius),
                entityPos.offset(searchRadius, searchRadius, searchRadius))) {

            Block block = entity.level().getBlockState(pos).getBlock();

            if (block == ModBlocks.PARASITIC_ORE.get() ||
                block == ModBlocks.DEEPSLATE_PARASITIC_ORE.get()) {

                // 0.1% chance per second (very low) when near ore
                if (entity.getRandom().nextFloat() < 0.001f) {
                    InfectionHelper.infectEntity(entity, InfectionSource.ORE_PROXIMITY);
                    return; // Only infect once
                }
            }
        }
    }

    /**
     * Clone infection data on player death/respawn
     */
    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.isWasDeath()) {
            // Get old and new player infection data
            event.getOriginal().getCapability(InfectionDataProvider.INFECTION_DATA).ifPresent(oldData -> {
                event.getEntity().getCapability(InfectionDataProvider.INFECTION_DATA).ifPresent(newData -> {
                    newData.copyFrom(oldData);
                });
            });
        }
    }
}
