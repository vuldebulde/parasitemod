package com.parasitemod.hivemind.commands;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

/**
 * Command to attack a specific target entity
 * Mob will pursue and attack until target is dead or command expires
 */
public class AttackTargetCommand implements HiveMindCommand {
    private final UUID targetId;
    private final long expirationTime;

    public AttackTargetCommand(UUID targetId, long creationTime) {
        this.targetId = targetId;
        this.expirationTime = creationTime + 6000; // 5 minutes
    }

    @Override
    public void execute(Mob mob) {
        if (!isValid(mob)) {
            return;
        }

        // Find target entity
        LivingEntity target = findTarget(mob);
        if (target == null) {
            return;
        }

        // Set as attack target
        mob.setTarget(target);
        mob.setAggressive(true);

        // Move towards target
        mob.getNavigation().moveTo(target, 1.2);
    }

    @Override
    public boolean isValid(Mob mob) {
        long currentTime = mob.level().getGameTime();
        if (currentTime >= expirationTime) {
            return false;
        }

        // Check if target still exists
        LivingEntity target = findTarget(mob);
        return target != null && target.isAlive();
    }

    @Override
    public int getPriority() {
        return 9; // Highest priority - direct combat
    }

    @Override
    public String getCommandType() {
        return "ATTACK_TARGET";
    }

    /**
     * Find the target entity by UUID
     */
    private LivingEntity findTarget(Mob mob) {
        // Check players first
        for (Player player : mob.level().players()) {
            if (player.getUUID().equals(targetId)) {
                return player;
            }
        }

        // Check other living entities within range
        return mob.level().getEntitiesOfClass(LivingEntity.class,
                mob.getBoundingBox().inflate(32.0)).stream()
                .filter(entity -> entity.getUUID().equals(targetId))
                .findFirst()
                .orElse(null);
    }

    public UUID getTargetId() {
        return targetId;
    }

    @Override
    public void onComplete(Mob mob) {
        mob.setTarget(null);
        mob.setAggressive(false);
    }
}
