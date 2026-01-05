package com.parasitemod.client;

import com.parasitemod.ParasiteMod;
import com.parasitemod.infection.InfectionHelper;
import com.parasitemod.infection.MutationTier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Client-side rendering and effects for infected entities
 */
@Mod.EventBusSubscriber(modid = ParasiteMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class InfectionClientHandler {

    /**
     * Add particle effects to infected entities
     */
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused()) {
            return;
        }

        // Spawn particles around infected entities
        for (LivingEntity entity : mc.level.getEntitiesOfClass(LivingEntity.class,
                mc.player.getBoundingBox().inflate(32.0))) {

            MutationTier tier = InfectionHelper.getMutationTier(entity);

            if (tier.getTier() >= 2) {
                spawnInfectionParticles(entity, tier);
            }
        }
    }

    /**
     * Spawn particles based on mutation tier
     */
    private static void spawnInfectionParticles(LivingEntity entity, MutationTier tier) {
        if (entity.level().getRandom().nextFloat() > getParticleChance(tier)) {
            return;
        }

        double x = entity.getX() + (entity.getRandom().nextDouble() - 0.5) * entity.getBbWidth();
        double y = entity.getY() + entity.getRandom().nextDouble() * entity.getBbHeight();
        double z = entity.getZ() + (entity.getRandom().nextDouble() - 0.5) * entity.getBbWidth();

        // Different particles for different tiers
        switch (tier) {
            case INFECTED:
                // Subtle spore particles
                entity.level().addParticle(ParticleTypes.SPORE_BLOSSOM_AIR, x, y, z, 0, 0.01, 0);
                break;

            case MUTATING:
                // More frequent spores
                entity.level().addParticle(ParticleTypes.SPORE_BLOSSOM_AIR, x, y, z, 0, 0.02, 0);
                if (entity.getRandom().nextFloat() < 0.3f) {
                    entity.level().addParticle(ParticleTypes.MYCELIUM, x, y, z, 0, 0, 0);
                }
                break;

            case TRANSFORMED:
                // Heavy spore trail
                entity.level().addParticle(ParticleTypes.CRIMSON_SPORE, x, y, z, 0, 0.03, 0);
                entity.level().addParticle(ParticleTypes.MYCELIUM, x, y, z, 0, 0, 0);
                break;

            case FULLY_PARASITIC:
                // Intense particle aura
                entity.level().addParticle(ParticleTypes.CRIMSON_SPORE, x, y, z,
                        (entity.getRandom().nextDouble() - 0.5) * 0.1,
                        0.05,
                        (entity.getRandom().nextDouble() - 0.5) * 0.1);
                entity.level().addParticle(ParticleTypes.WARPED_SPORE, x, y, z, 0, 0.02, 0);

                // Dripping effect
                if (entity.getRandom().nextFloat() < 0.2f) {
                    entity.level().addParticle(ParticleTypes.DRIPPING_OBSIDIAN_TEAR, x, y, z, 0, 0, 0);
                }
                break;

            default:
                break;
        }
    }

    /**
     * Get particle spawn chance based on tier
     */
    private static float getParticleChance(MutationTier tier) {
        return switch (tier) {
            case INFECTED -> 0.05f;         // 5% chance
            case MUTATING -> 0.15f;         // 15% chance
            case TRANSFORMED -> 0.3f;       // 30% chance
            case FULLY_PARASITIC -> 0.5f;   // 50% chance
            default -> 0.0f;
        };
    }

    /**
     * Tint infected entities
     */
    @SubscribeEvent
    public static void onRenderLiving(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity entity = event.getEntity();
        MutationTier tier = InfectionHelper.getMutationTier(entity);

        if (tier.getTier() > 0) {
            // Apply color tint based on tier
            int color = tier.getColor();
            float r = ((color >> 16) & 0xFF) / 255.0f;
            float g = ((color >> 8) & 0xFF) / 255.0f;
            float b = (color & 0xFF) / 255.0f;

            // Mix with original color
            float mixAmount = tier.getTier() / 5.0f; // 0-100% based on tier

            event.getPoseStack().pushPose();
            // Note: Actual color tinting would need a custom render layer
            // This is a placeholder for the tinting system
            event.getPoseStack().popPose();
        }
    }
}
