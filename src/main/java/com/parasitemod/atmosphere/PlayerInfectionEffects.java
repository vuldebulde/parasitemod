package com.parasitemod.atmosphere;

import com.parasitemod.infection.InfectionHelper;
import com.parasitemod.infection.MutationTier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Handles player-specific infection effects
 * Phase 2: Food and regeneration nerfs
 * Phase 3+: Physical symptoms and debuffs
 */
public class PlayerInfectionEffects {
    // Track last effect application time per player
    private static final Map<UUID, Long> lastEffectTime = new HashMap<>();
    private static final Map<UUID, Long> lastMessageTime = new HashMap<>();

    // Configuration
    private static final int EFFECT_CHECK_INTERVAL = 100; // 5 seconds
    private static final int MESSAGE_COOLDOWN = 2400; // 2 minutes

    // Food saturation multipliers by tier
    private static final Map<MutationTier, Double> FOOD_MULTIPLIERS = Map.of(
        MutationTier.HEALTHY, 1.0,
        MutationTier.EXPOSED, 0.9,        // 10% reduction
        MutationTier.INFECTED, 0.7,       // 30% reduction
        MutationTier.MUTATING, 0.5,       // 50% reduction
        MutationTier.TRANSFORMED, 0.3,    // 70% reduction
        MutationTier.FULLY_PARASITIC, 0.1 // 90% reduction
    );

    // Regeneration multipliers by tier
    private static final Map<MutationTier, Double> REGEN_MULTIPLIERS = Map.of(
        MutationTier.HEALTHY, 1.0,
        MutationTier.EXPOSED, 0.9,
        MutationTier.INFECTED, 0.7,
        MutationTier.MUTATING, 0.5,
        MutationTier.TRANSFORMED, 0.3,
        MutationTier.FULLY_PARASITIC, 0.2
    );

    /**
     * Apply periodic infection effects to player
     * Called from tick event
     */
    public static void tick(ServerPlayer player, long currentTime) {
        UUID playerId = player.getUUID();

        // Check if enough time has passed
        Long lastCheck = lastEffectTime.get(playerId);
        if (lastCheck != null && currentTime - lastCheck < EFFECT_CHECK_INTERVAL) {
            return;
        }

        lastEffectTime.put(playerId, currentTime);

        MutationTier tier = InfectionHelper.getMutationTier(player);

        // Apply effects based on tier
        switch (tier) {
            case INFECTED -> applyEarlySymptoms(player);
            case MUTATING -> applyMutationSymptoms(player);
            case TRANSFORMED, FULLY_PARASITIC -> applyAdvancedSymptoms(player);
        }

        // Send periodic message
        sendPeriodicMessage(player, tier, currentTime);
    }

    /**
     * Modify food saturation when player eats
     * Called from LivingEntityUseItemEvent.Finish
     */
    public static FoodProperties modifyFoodProperties(Player player, FoodProperties original) {
        if (original == null) {
            return null;
        }

        MutationTier tier = InfectionHelper.getMutationTier(player);
        double multiplier = FOOD_MULTIPLIERS.getOrDefault(tier, 1.0);

        if (multiplier >= 1.0) {
            return original;
        }

        // Create modified food properties with reduced saturation
        int modifiedNutrition = (int) (original.nutrition() * multiplier);
        float modifiedSaturation = (float) (original.saturation() * multiplier);

        // Ensure at least 1 nutrition
        modifiedNutrition = Math.max(1, modifiedNutrition);
        modifiedSaturation = Math.max(0.1f, modifiedSaturation);

        return new FoodProperties.Builder()
            .nutrition(modifiedNutrition)
            .saturationModifier(modifiedSaturation)
            .build();
    }

    /**
     * Modify healing amount
     * Called from LivingHealEvent
     */
    public static float modifyHealAmount(Player player, float originalAmount) {
        MutationTier tier = InfectionHelper.getMutationTier(player);
        double multiplier = REGEN_MULTIPLIERS.getOrDefault(tier, 1.0);

        return (float) (originalAmount * multiplier);
    }

    /**
     * Get maximum health for infected player
     * Tier 2+: Reduced max health
     */
    public static float getMaxHealth(Player player) {
        MutationTier tier = InfectionHelper.getMutationTier(player);

        return switch (tier) {
            case HEALTHY, EXPOSED -> 20.0f; // Normal
            case INFECTED -> 18.0f;          // -1 heart
            case MUTATING -> 16.0f;          // -2 hearts
            case TRANSFORMED -> 14.0f;       // -3 hearts
            case FULLY_PARASITIC -> 16.0f;   // -2 hearts (parasite sustains)
        };
    }

    /**
     * Check if player should have health capped
     * Phase 2: Health won't regenerate above 80%
     */
    public static boolean shouldCapHealth(Player player) {
        MutationTier tier = InfectionHelper.getMutationTier(player);
        return tier.ordinal() >= MutationTier.INFECTED.ordinal();
    }

    /**
     * Get health cap percentage
     */
    public static double getHealthCapPercentage(Player player) {
        MutationTier tier = InfectionHelper.getMutationTier(player);

        return switch (tier) {
            case HEALTHY, EXPOSED -> 1.0;
            case INFECTED -> 0.8;          // 80%
            case MUTATING -> 0.7;          // 70%
            case TRANSFORMED -> 0.6;       // 60%
            case FULLY_PARASITIC -> 0.8;   // 80% (parasite helps)
        };
    }

    /**
     * Apply early infection symptoms (Tier 2)
     */
    private static void applyEarlySymptoms(ServerPlayer player) {
        // 20% chance for brief nausea
        if (player.getRandom().nextFloat() < 0.2f) {
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 60, 0, false, false));
        }

        // Increased hunger depletion (handled by food modifier)
    }

    /**
     * Apply mutation symptoms (Tier 3)
     */
    private static void applyMutationSymptoms(ServerPlayer player) {
        // 30% chance for weakness
        if (player.getRandom().nextFloat() < 0.3f) {
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0, false, true));
        }

        // 20% chance for slowness
        if (player.getRandom().nextFloat() < 0.2f) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 0, false, true));
        }

        // 10% chance for mining fatigue
        if (player.getRandom().nextFloat() < 0.1f) {
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 100, 0, false, true));
        }
    }

    /**
     * Apply advanced symptoms (Tier 4-5)
     */
    private static void applyAdvancedSymptoms(ServerPlayer player) {
        // Constant minor debuffs
        player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0, false, false));

        // 40% chance for hunger
        if (player.getRandom().nextFloat() < 0.4f) {
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 1, false, false));
        }

        // BUT also some parasite bonuses
        if (InfectionHelper.getMutationTier(player) == MutationTier.FULLY_PARASITIC) {
            // Parasite grants some benefits
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 0, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 220, 0, false, false));
        }
    }

    /**
     * Send periodic infection message
     */
    private static void sendPeriodicMessage(ServerPlayer player, MutationTier tier, long currentTime) {
        if (tier == MutationTier.HEALTHY) {
            return;
        }

        UUID playerId = player.getUUID();
        Long lastMessage = lastMessageTime.get(playerId);

        // Check cooldown
        if (lastMessage != null && currentTime - lastMessage < MESSAGE_COOLDOWN) {
            return;
        }

        // Random chance to send message (30%)
        if (player.getRandom().nextFloat() < 0.3f) {
            InfectionMessages.sendPlayerInfectionMessage(player, tier);
            lastMessageTime.put(playerId, currentTime);
        }
    }

    /**
     * Clear cached data for player (on disconnect/death)
     */
    public static void clearPlayerData(UUID playerId) {
        lastEffectTime.remove(playerId);
        lastMessageTime.remove(playerId);
    }

    /**
     * Get food efficiency for display/debugging
     */
    public static double getFoodEfficiency(Player player) {
        MutationTier tier = InfectionHelper.getMutationTier(player);
        return FOOD_MULTIPLIERS.getOrDefault(tier, 1.0);
    }

    /**
     * Get regeneration efficiency for display/debugging
     */
    public static double getRegenEfficiency(Player player) {
        MutationTier tier = InfectionHelper.getMutationTier(player);
        return REGEN_MULTIPLIERS.getOrDefault(tier, 1.0);
    }
}
