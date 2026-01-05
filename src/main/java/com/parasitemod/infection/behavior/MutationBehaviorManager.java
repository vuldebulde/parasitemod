package com.parasitemod.infection.behavior;

import com.parasitemod.infection.InfectionHelper;
import com.parasitemod.infection.MutationTier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;

/**
 * Manages behavior changes for infected mobs based on mutation tier
 */
public class MutationBehaviorManager {

    /**
     * Apply appropriate AI goals based on mutation tier
     * Called when a mob's tier changes
     */
    public static void applyBehaviorForTier(LivingEntity entity, MutationTier tier) {
        if (!(entity instanceof Mob mob)) {
            return;
        }

        // Remove old mutation goals first
        removeMutationGoals(mob);

        // Add new goals based on tier
        switch (tier) {
            case EXPOSED:
            case INFECTED:
                // Tier 1-2: Staring behavior
                if (entity instanceof PathfinderMob pathfinder) {
                    mob.goalSelector.addGoal(1, new StareAtPlayerGoal(pathfinder));
                }
                break;

            case MUTATING:
                // Tier 3: Erratic aggression
                if (entity instanceof PathfinderMob pathfinder) {
                    mob.goalSelector.addGoal(1, new ErraticAggressionGoal(pathfinder));
                }
                break;

            case TRANSFORMED:
            case FULLY_PARASITIC:
                // Tier 4-5: Full hostility
                if (entity instanceof PathfinderMob pathfinder) {
                    // Hunt all non-infected mobs
                    mob.targetSelector.addGoal(1, new HuntHealthyMobsGoal(pathfinder));

                    // Also target players
                    mob.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                            mob, Player.class, true
                    ));
                }
                break;

            case HEALTHY:
            default:
                // No special behavior
                break;
        }
    }

    /**
     * Remove all mutation-related AI goals from a mob
     */
    private static void removeMutationGoals(Mob mob) {
        // Remove from goal selector
        mob.goalSelector.getAvailableGoals().removeIf(goal ->
                goal.getGoal() instanceof StareAtPlayerGoal ||
                goal.getGoal() instanceof ErraticAggressionGoal
        );

        // Remove from target selector
        mob.targetSelector.getAvailableGoals().removeIf(goal ->
                goal.getGoal() instanceof HuntHealthyMobsGoal
        );
    }

    /**
     * Check if a mob should be converted to hostile based on tier
     */
    public static void checkHostileConversion(LivingEntity entity) {
        if (!(entity instanceof Mob mob)) {
            return;
        }

        MutationTier tier = InfectionHelper.getMutationTier(entity);

        if (tier.shouldConvertToHostile()) {
            // Convert peaceful mobs to hostile
            // This is handled by the HuntHealthyMobsGoal being added
            applyBehaviorForTier(entity, tier);
        }
    }
}
