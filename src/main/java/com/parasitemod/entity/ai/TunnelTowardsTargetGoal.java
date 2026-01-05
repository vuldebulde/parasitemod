package com.parasitemod.entity.ai;

import com.parasitemod.entity.BurrowerEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.Path;

import java.util.EnumSet;

/**
 * Makes Burrower tunnel underground toward its target
 */
public class TunnelTowardsTargetGoal extends Goal {

    private final BurrowerEntity burrower;
    private LivingEntity target;
    private int digCooldown = 0;
    private int stuckCounter = 0;
    private BlockPos lastPos;

    private static final int DIG_INTERVAL = 5; // Ticks between digging blocks

    public TunnelTowardsTargetGoal(BurrowerEntity burrower) {
        this.burrower = burrower;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        // Must be burrowed and have target
        if (!burrower.isBurrowed()) {
            return false;
        }

        target = burrower.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }

        // Not too close (switch to ambush)
        double distance = burrower.distanceTo(target);
        return distance > 3.0;
    }

    @Override
    public boolean canContinueToUse() {
        return burrower.isBurrowed() && target != null && target.isAlive();
    }

    @Override
    public void start() {
        digCooldown = 0;
        stuckCounter = 0;
        lastPos = burrower.blockPosition();
    }

    @Override
    public void tick() {
        if (target == null) return;

        BlockPos burrowerPos = burrower.blockPosition();

        // Check if stuck
        if (burrowerPos.equals(lastPos)) {
            stuckCounter++;
            if (stuckCounter > 40) { // Stuck for 2 seconds
                // Try to surface
                burrower.setBurrowed(false);
                stop();
                return;
            }
        } else {
            stuckCounter = 0;
            lastPos = burrowerPos;
        }

        // Calculate direction to target
        BlockPos targetPos = target.blockPosition();
        int dx = Integer.compare(targetPos.getX(), burrowerPos.getX());
        int dy = Integer.compare(targetPos.getY(), burrowerPos.getY());
        int dz = Integer.compare(targetPos.getZ(), burrowerPos.getZ());

        // Prioritize horizontal movement, but can go up/down
        BlockPos nextPos;
        if (Math.abs(targetPos.getX() - burrowerPos.getX()) > Math.abs(targetPos.getZ() - burrowerPos.getZ())) {
            nextPos = burrowerPos.offset(dx, 0, 0);
        } else {
            nextPos = burrowerPos.offset(0, 0, dz);
        }

        // Add vertical movement if needed
        if (Math.abs(targetPos.getY() - burrowerPos.getY()) > 2) {
            nextPos = nextPos.offset(0, dy, 0);
        }

        // Dig toward target
        if (digCooldown <= 0) {
            if (burrower.digBlock(nextPos)) {
                // Successfully dug - move into space
                burrower.teleportTo(nextPos.getX() + 0.5, nextPos.getY(), nextPos.getZ() + 0.5);
                digCooldown = DIG_INTERVAL;
            } else {
                // Can't dig this block - try going around or surface
                stuckCounter += 5;
            }
        }

        digCooldown--;
    }

    @Override
    public void stop() {
        target = null;
        digCooldown = 0;
        stuckCounter = 0;
    }
}
