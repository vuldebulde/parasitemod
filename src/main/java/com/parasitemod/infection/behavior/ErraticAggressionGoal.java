package com.parasitemod.infection.behavior;

import com.parasitemod.infection.InfectionHelper;
import com.parasitemod.infection.MutationTier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

/**
 * AI Goal for Tier 3 infected mobs
 * Causes random aggression bursts - attack player briefly then flee
 */
public class ErraticAggressionGoal extends Goal {
    private final PathfinderMob mob;
    private Player targetPlayer;
    private int aggressionTime;
    private int aggressionCooldown;
    private boolean inAggressionMode;

    private static final int AGGRESSION_DURATION = 100; // 5 seconds of attacking
    private static final int FLEE_DURATION = 60; // 3 seconds of fleeing
    private static final int AGGRESSION_COOLDOWN = 400; // 20 seconds between bursts

    public ErraticAggressionGoal(PathfinderMob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        // Only active for Tier 3
        MutationTier tier = InfectionHelper.getMutationTier(mob);
        if (tier.getTier() != 3) {
            return false;
        }

        // Check cooldown
        if (aggressionCooldown > 0) {
            aggressionCooldown--;
            return false;
        }

        // Find nearest player within 10 blocks
        targetPlayer = mob.level().getNearestPlayer(mob, 10.0);
        if (targetPlayer == null) {
            return false;
        }

        // Random chance to trigger aggression burst
        return mob.getRandom().nextFloat() < 0.01f; // 1% chance per tick
    }

    @Override
    public boolean canContinueToUse() {
        if (targetPlayer == null || !targetPlayer.isAlive()) {
            return false;
        }

        return aggressionTime > 0;
    }

    @Override
    public void start() {
        inAggressionMode = true;
        aggressionTime = AGGRESSION_DURATION + FLEE_DURATION;
        aggressionCooldown = AGGRESSION_COOLDOWN;
    }

    @Override
    public void tick() {
        if (targetPlayer != null) {
            aggressionTime--;

            if (aggressionTime > FLEE_DURATION) {
                // Aggression phase - attack player
                if (inAggressionMode) {
                    mob.getNavigation().moveTo(targetPlayer, 1.2);
                    mob.setAggressive(true);

                    // Try to attack if close enough
                    if (mob.distanceTo(targetPlayer) < 2.0) {
                        mob.doHurtTarget(targetPlayer);
                    }
                }
            } else {
                // Flee phase - run away
                if (inAggressionMode) {
                    inAggressionMode = false;
                    mob.setAggressive(false);
                }

                // Flee away from player
                double dx = mob.getX() - targetPlayer.getX();
                double dz = mob.getZ() - targetPlayer.getZ();
                double length = Math.sqrt(dx * dx + dz * dz);

                if (length > 0) {
                    dx /= length;
                    dz /= length;

                    double fleeX = mob.getX() + dx * 5.0;
                    double fleeZ = mob.getZ() + dz * 5.0;

                    mob.getNavigation().moveTo(fleeX, mob.getY(), fleeZ, 1.3);
                }
            }
        }
    }

    @Override
    public void stop() {
        targetPlayer = null;
        aggressionTime = 0;
        inAggressionMode = false;
        mob.setAggressive(false);
    }
}
