package com.parasitemod.hivemind.commands;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;

/**
 * Command to guard/block a specific area
 * Mob will patrol around the position and prevent entities from passing
 */
public class BlockAreaCommand implements HiveMindCommand {
    private final BlockPos blockPosition;
    private final int patrolRadius;
    private final long expirationTime;
    private BlockPos currentPatrolTarget;

    public BlockAreaCommand(BlockPos blockPosition, int patrolRadius, long creationTime) {
        this.blockPosition = blockPosition;
        this.patrolRadius = patrolRadius;
        this.expirationTime = creationTime + 12000; // 10 minutes
        this.currentPatrolTarget = blockPosition;
    }

    @Override
    public void execute(Mob mob) {
        if (!isValid(mob)) {
            return;
        }

        PathNavigation navigation = mob.getNavigation();

        // Check if reached current patrol point
        if (mob.blockPosition().distSqr(currentPatrolTarget) < 4.0) {
            // Pick new patrol point within radius
            int offsetX = mob.getRandom().nextInt(patrolRadius * 2 + 1) - patrolRadius;
            int offsetZ = mob.getRandom().nextInt(patrolRadius * 2 + 1) - patrolRadius;
            currentPatrolTarget = blockPosition.offset(offsetX, 0, offsetZ);
        }

        // Move to current patrol target
        navigation.moveTo(
            currentPatrolTarget.getX() + 0.5,
            currentPatrolTarget.getY(),
            currentPatrolTarget.getZ() + 0.5,
            1.0
        );

        // Set aggressive to attack anything that comes near
        mob.setAggressive(true);
    }

    @Override
    public boolean isValid(Mob mob) {
        long currentTime = mob.level().getGameTime();
        return currentTime < expirationTime;
    }

    @Override
    public int getPriority() {
        return 8; // Very high priority - blocking is strategic
    }

    @Override
    public String getCommandType() {
        return "BLOCK_AREA";
    }

    public BlockPos getBlockPosition() {
        return blockPosition;
    }

    @Override
    public void onComplete(Mob mob) {
        mob.setAggressive(false);
        mob.getNavigation().stop();
    }
}
