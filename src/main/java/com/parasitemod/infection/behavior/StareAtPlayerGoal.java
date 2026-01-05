package com.parasitemod.infection.behavior;

import com.parasitemod.infection.InfectionHelper;
import com.parasitemod.infection.MutationTier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

/**
 * AI Goal for Tier 1-2 infected mobs
 * Makes passive mobs occasionally stop and stare at the player
 */
public class StareAtPlayerGoal extends Goal {
    private final LivingEntity mob;
    private Player targetPlayer;
    private int stareTime;
    private int stareCooldown;

    private static final int MIN_STARE_TIME = 40; // 2 seconds
    private static final int MAX_STARE_TIME = 80; // 4 seconds
    private static final int STARE_COOLDOWN = 600; // 30 seconds

    public StareAtPlayerGoal(LivingEntity mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        // Only active for Tier 1-2
        MutationTier tier = InfectionHelper.getMutationTier(mob);
        if (tier.getTier() < 1 || tier.getTier() > 2) {
            return false;
        }

        // Check cooldown
        if (stareCooldown > 0) {
            stareCooldown--;
            return false;
        }

        // Find nearest player within 8 blocks
        targetPlayer = mob.level().getNearestPlayer(mob, 8.0);
        if (targetPlayer == null) {
            return false;
        }

        // Random chance to start staring
        return mob.getRandom().nextFloat() < 0.02f; // 2% chance per tick
    }

    @Override
    public boolean canContinueToUse() {
        if (targetPlayer == null || !targetPlayer.isAlive()) {
            return false;
        }

        // Continue staring if still within range and stare time not expired
        return mob.distanceTo(targetPlayer) < 10.0 && stareTime > 0;
    }

    @Override
    public void start() {
        // Set random stare duration
        stareTime = MIN_STARE_TIME + mob.getRandom().nextInt(MAX_STARE_TIME - MIN_STARE_TIME);
        stareCooldown = STARE_COOLDOWN;
    }

    @Override
    public void tick() {
        if (targetPlayer != null) {
            // Look at the player
            mob.getLookControl().setLookAt(
                    targetPlayer.getX(),
                    targetPlayer.getEyeY(),
                    targetPlayer.getZ()
            );

            // Stop moving while staring
            mob.getNavigation().stop();

            stareTime--;
        }
    }

    @Override
    public void stop() {
        targetPlayer = null;
        stareTime = 0;
    }
}
