package com.parasitemod.entity.ai;

import com.parasitemod.entity.InfectedHumanoidEntity;
import com.parasitemod.infection.MutationTier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * AI Goal for Infected Humanoid to call for help when engaged in combat
 * Only activates at Tier 3+ (MUTATING and TRANSFORMED)
 */
public class CallForHelpGoal extends Goal {
    private final InfectedHumanoidEntity entity;
    private final double callRange;
    private int checkInterval = 0;
    private static final int CHECK_COOLDOWN = 40; // Check every 2 seconds

    public CallForHelpGoal(InfectedHumanoidEntity entity, double callRange) {
        this.entity = entity;
        this.callRange = callRange;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        // Only Tier 3+ can call for help
        if (entity.getMutationTier().ordinal() < MutationTier.MUTATING.ordinal()) {
            return false;
        }

        // Must have a target
        LivingEntity target = entity.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }

        // Check interval to avoid calling too often
        if (checkInterval > 0) {
            checkInterval--;
            return false;
        }

        // Only call if taking damage or fighting
        return entity.getLastHurtByMob() != null || entity.isAggressive();
    }

    @Override
    public boolean canContinueToUse() {
        return false; // One-shot goal
    }

    @Override
    public void start() {
        entity.callForHelp();
        checkInterval = CHECK_COOLDOWN;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return false;
    }
}
