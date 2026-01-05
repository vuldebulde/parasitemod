package com.parasitemod.infection;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

/**
 * Utility class for working with infection data on entities
 */
public class InfectionHelper {

    /**
     * Get infection data from an entity
     * Returns empty if entity doesn't have infection capability
     */
    public static Optional<InfectionData> getInfectionData(LivingEntity entity) {
        if (entity == null) {
            return Optional.empty();
        }

        return entity.getCapability(InfectionDataProvider.INFECTION_DATA)
                .resolve();
    }

    /**
     * Infect an entity with the given source
     */
    public static boolean infectEntity(LivingEntity entity, InfectionSource source) {
        if (entity == null) {
            return false;
        }

        Optional<InfectionData> dataOpt = getInfectionData(entity);
        if (dataOpt.isPresent()) {
            InfectionData data = dataOpt.get();
            if (!data.isInfected() && !data.isImmune()) {
                data.infect(source);
                return true;
            }
        }

        return false;
    }

    /**
     * Check if an entity is infected
     */
    public static boolean isInfected(LivingEntity entity) {
        return getInfectionData(entity)
                .map(InfectionData::isInfected)
                .orElse(false);
    }

    /**
     * Get the mutation tier of an entity
     */
    public static MutationTier getMutationTier(LivingEntity entity) {
        return getInfectionData(entity)
                .map(InfectionData::getMutationTier)
                .orElse(MutationTier.HEALTHY);
    }

    /**
     * Get the tier level (0-5) of an entity
     */
    public static int getTierLevel(LivingEntity entity) {
        return getMutationTier(entity).getTier();
    }

    /**
     * Cure an entity's infection
     */
    public static boolean cureEntity(LivingEntity entity) {
        Optional<InfectionData> dataOpt = getInfectionData(entity);
        if (dataOpt.isPresent()) {
            dataOpt.get().cure();
            return true;
        }
        return false;
    }

    /**
     * Reduce infection tier by a specified amount
     */
    public static boolean reduceTier(LivingEntity entity, int amount) {
        Optional<InfectionData> dataOpt = getInfectionData(entity);
        if (dataOpt.isPresent() && dataOpt.get().isInfected()) {
            dataOpt.get().reduceTier(amount);
            return true;
        }
        return false;
    }

    /**
     * Make an entity immune to infection
     */
    public static void setImmune(LivingEntity entity, boolean immune) {
        getInfectionData(entity).ifPresent(data -> data.setImmune(immune));
    }

    /**
     * Check if an entity is immune to infection
     */
    public static boolean isImmune(LivingEntity entity) {
        return getInfectionData(entity)
                .map(InfectionData::isImmune)
                .orElse(false);
    }

    /**
     * Get the progress percentage towards next tier
     */
    public static float getProgressPercent(LivingEntity entity) {
        return getInfectionData(entity)
                .map(InfectionData::getProgressPercent)
                .orElse(0.0f);
    }

    /**
     * Check if entity can spread infection (tier 3+)
     */
    public static boolean canSpreadInfection(LivingEntity entity) {
        MutationTier tier = getMutationTier(entity);
        return tier.canSpreadInfection();
    }

    /**
     * Check if entity should be converted to hostile (tier 4+)
     */
    public static boolean shouldBeHostile(LivingEntity entity) {
        MutationTier tier = getMutationTier(entity);
        return tier.shouldConvertToHostile();
    }

    /**
     * Apply stat multipliers based on mutation tier
     */
    public static float getDamageMultiplier(LivingEntity entity) {
        return getMutationTier(entity).getDamageMultiplier();
    }

    public static float getSpeedMultiplier(LivingEntity entity) {
        return getMutationTier(entity).getSpeedMultiplier();
    }

    public static float getHealthMultiplier(LivingEntity entity) {
        return getMutationTier(entity).getHealthMultiplier();
    }

    /**
     * Tick infection data for an entity
     * Should be called every tick
     */
    public static void tickInfection(LivingEntity entity) {
        getInfectionData(entity).ifPresent(data -> data.tick(entity));
    }

    /**
     * Check if entity type should be immune to infection
     * (e.g., Ender Dragon, Wither, etc.)
     */
    public static boolean shouldBeImmune(LivingEntity entity) {
        // Check if it's a boss mob
        if (entity.getType().getCategory().isFriendly()) {
            // Friendly mobs can be infected
            return false;
        }

        // Make boss mobs immune
        String entityId = entity.getType().toString();
        return entityId.contains("ender_dragon") ||
               entityId.contains("wither") ||
               entity.isInvulnerable();
    }
}
