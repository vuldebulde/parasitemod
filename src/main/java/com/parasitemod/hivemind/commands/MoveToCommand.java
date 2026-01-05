package com.parasitemod.hivemind.commands;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;

/**
 * Command to move a mob to a specific position
 */
public class MoveToCommand implements HiveMindCommand {
    private final BlockPos targetPosition;
    private final double speedModifier;
    private final double arrivalThreshold;
    private final long expirationTime;
    private final long creationTime;

    public MoveToCommand(BlockPos targetPosition, double speedModifier, long creationTime) {
        this.targetPosition = targetPosition;
        this.speedModifier = speedModifier;
        this.arrivalThreshold = 2.0; // Within 2 blocks = arrived
        this.creationTime = creationTime;
        this.expirationTime = creationTime + 6000; // 5 minutes
    }

    @Override
    public void execute(Mob mob) {
        if (!isValid(mob)) {
            return;
        }

        PathNavigation navigation = mob.getNavigation();

        // Navigate to target position
        navigation.moveTo(
            targetPosition.getX() + 0.5,
            targetPosition.getY(),
            targetPosition.getZ() + 0.5,
            speedModifier
        );
    }

    @Override
    public boolean isValid(Mob mob) {
        // Check if expired
        long currentTime = mob.level().getGameTime();
        if (currentTime >= expirationTime) {
            return false;
        }

        // Check if already arrived
        double distance = mob.blockPosition().distSqr(targetPosition);
        if (distance <= arrivalThreshold * arrivalThreshold) {
            return false; // Arrived
        }

        return true;
    }

    @Override
    public int getPriority() {
        return 7; // High priority - movement is important
    }

    @Override
    public String getCommandType() {
        return "MOVE_TO";
    }

    public BlockPos getTargetPosition() {
        return targetPosition;
    }

    @Override
    public void onComplete(Mob mob) {
        mob.getNavigation().stop();
    }
}
