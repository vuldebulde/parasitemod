package com.parasitemod.entity.ai;

import com.parasitemod.entity.InfectedHumanoidEntity;
import com.parasitemod.infection.MutationTier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;

/**
 * AI Goal for coordinated pack tactics
 * Infected Humanoids at Tier 3+ will coordinate attacks to surround targets
 */
public class CoordinatedAttackGoal extends Goal {
    private final InfectedHumanoidEntity entity;
    private LivingEntity target;
    private int repositionTimer = 0;
    private static final int REPOSITION_INTERVAL = 60; // Reposition every 3 seconds
    private static final double COORDINATION_RANGE = 16.0;
    private static final double OPTIMAL_DISTANCE = 3.0; // Ideal distance from target

    public CoordinatedAttackGoal(InfectedHumanoidEntity entity) {
        this.entity = entity;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        // Only Tier 3+ can coordinate
        if (entity.getMutationTier().ordinal() < MutationTier.MUTATING.ordinal()) {
            return false;
        }

        LivingEntity currentTarget = entity.getTarget();
        if (currentTarget == null || !currentTarget.isAlive()) {
            return false;
        }

        this.target = currentTarget;

        // Only activate if there are nearby allies
        if (!(entity.level() instanceof ServerLevel serverLevel)) {
            return false;
        }

        List<InfectedHumanoidEntity> allies = serverLevel.getEntitiesOfClass(
            InfectedHumanoidEntity.class,
            entity.getBoundingBox().inflate(COORDINATION_RANGE),
            ally -> ally != entity && ally.getTarget() == target
        );

        return !allies.isEmpty();
    }

    @Override
    public boolean canContinueToUse() {
        return target != null && target.isAlive() &&
               entity.getMutationTier().ordinal() >= MutationTier.MUTATING.ordinal();
    }

    @Override
    public void tick() {
        if (target == null || !(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        repositionTimer--;

        if (repositionTimer <= 0) {
            // Find optimal flanking position
            BlockPos optimalPos = calculateFlankingPosition(serverLevel);

            if (optimalPos != null && !entity.getNavigation().isInProgress()) {
                entity.getNavigation().moveTo(
                    optimalPos.getX() + 0.5,
                    optimalPos.getY(),
                    optimalPos.getZ() + 0.5,
                    1.0
                );
            }

            repositionTimer = REPOSITION_INTERVAL;
        }
    }

    /**
     * Calculate a flanking position around the target
     * Avoids clustering with other infected
     */
    private BlockPos calculateFlankingPosition(ServerLevel serverLevel) {
        Vec3 targetPos = target.position();

        // Get positions of allied infected
        List<InfectedHumanoidEntity> allies = serverLevel.getEntitiesOfClass(
            InfectedHumanoidEntity.class,
            entity.getBoundingBox().inflate(COORDINATION_RANGE),
            ally -> ally != entity && ally.getTarget() == target
        );

        // Try multiple angles around the target
        double bestScore = Double.NEGATIVE_INFINITY;
        BlockPos bestPos = null;

        for (int angle = 0; angle < 360; angle += 45) {
            double radians = Math.toRadians(angle);
            double x = targetPos.x + Math.cos(radians) * OPTIMAL_DISTANCE;
            double z = targetPos.z + Math.sin(radians) * OPTIMAL_DISTANCE;
            BlockPos candidatePos = new BlockPos((int)x, (int)targetPos.y, (int)z);

            // Score this position
            double score = scorePosition(candidatePos, allies, targetPos);

            if (score > bestScore) {
                bestScore = score;
                bestPos = candidatePos;
            }
        }

        return bestPos;
    }

    /**
     * Score a position based on:
     * - Distance from allies (want to spread out)
     * - Distance from target (want optimal range)
     * - Pathfinding viability
     */
    private double scorePosition(BlockPos pos, List<InfectedHumanoidEntity> allies, Vec3 targetPos) {
        double score = 0.0;

        // Penalty for being too close to allies
        for (InfectedHumanoidEntity ally : allies) {
            double dist = ally.position().distanceTo(new Vec3(pos.getX(), pos.getY(), pos.getZ()));
            if (dist < 3.0) {
                score -= (3.0 - dist) * 10; // Big penalty for clustering
            }
        }

        // Prefer optimal distance from target
        double targetDist = Math.sqrt(pos.distSqr(BlockPos.containing(targetPos)));
        score -= Math.abs(targetDist - OPTIMAL_DISTANCE) * 2;

        // Penalty if position is not walkable
        if (!entity.level().getBlockState(pos).isPathfindable(entity.level(), pos, net.minecraft.world.level.pathfinder.PathComputationType.LAND)) {
            score -= 100;
        }

        return score;
    }

    @Override
    public void stop() {
        target = null;
        repositionTimer = 0;
    }
}
