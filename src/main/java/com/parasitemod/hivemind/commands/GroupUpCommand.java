package com.parasitemod.hivemind.commands;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;

/**
 * Command for multiple mobs to converge on a rally point
 * Used for coordinated group attacks
 */
public class GroupUpCommand implements HiveMindCommand {
    private final BlockPos rallyPoint;
    private final long expirationTime;
    private final String groupId;

    public GroupUpCommand(BlockPos rallyPoint, String groupId, long creationTime) {
        this.rallyPoint = rallyPoint;
        this.groupId = groupId;
        this.expirationTime = creationTime + 3000; // 2.5 minutes to rally
    }

    @Override
    public void execute(Mob mob) {
        if (!isValid(mob)) {
            return;
        }

        // Check if already at rally point
        double distance = mob.blockPosition().distSqr(rallyPoint);
        if (distance <= 9.0) { // Within 3 blocks
            // At rally point - wait for others
            mob.getNavigation().stop();
            return;
        }

        // Move to rally point
        mob.getNavigation().moveTo(
            rallyPoint.getX() + 0.5,
            rallyPoint.getY(),
            rallyPoint.getZ() + 0.5,
            1.3 // Faster movement for rallying
        );
    }

    @Override
    public boolean isValid(Mob mob) {
        long currentTime = mob.level().getGameTime();
        return currentTime < expirationTime;
    }

    @Override
    public int getPriority() {
        return 6; // Medium-high priority
    }

    @Override
    public String getCommandType() {
        return "GROUP_UP";
    }

    public BlockPos getRallyPoint() {
        return rallyPoint;
    }

    public String getGroupId() {
        return groupId;
    }

    @Override
    public void onComplete(Mob mob) {
        mob.getNavigation().stop();
    }
}
