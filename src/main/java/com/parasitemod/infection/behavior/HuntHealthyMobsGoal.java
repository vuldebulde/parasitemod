package com.parasitemod.infection.behavior;

import com.parasitemod.infection.InfectionHelper;
import com.parasitemod.infection.MutationTier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;

import java.util.function.Predicate;

/**
 * AI Goal for Tier 4-5 infected mobs
 * Makes them actively hunt and attack non-infected mobs
 */
public class HuntHealthyMobsGoal extends NearestAttackableTargetGoal<LivingEntity> {
    private final PathfinderMob mob;

    public HuntHealthyMobsGoal(PathfinderMob mob) {
        super(mob, LivingEntity.class, 10, true, false, createTargetSelector(mob));
        this.mob = mob;
    }

    private static Predicate<LivingEntity> createTargetSelector(PathfinderMob mob) {
        return (target) -> {
            // Don't target self
            if (target == mob) {
                return false;
            }

            // Don't target other fully infected mobs (tier 4+)
            if (InfectionHelper.getTierLevel(target) >= 4) {
                return false;
            }

            // Don't target immune mobs
            if (InfectionHelper.isImmune(target)) {
                return false;
            }

            // Target is valid if it's healthy or low-tier infected
            return true;
        };
    }

    @Override
    public boolean canUse() {
        // Only active for Tier 4-5
        MutationTier tier = InfectionHelper.getMutationTier(mob);
        if (tier.getTier() < 4) {
            return false;
        }

        return super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        // Only active for Tier 4-5
        MutationTier tier = InfectionHelper.getMutationTier(mob);
        if (tier.getTier() < 4) {
            return false;
        }

        return super.canContinueToUse();
    }
}
