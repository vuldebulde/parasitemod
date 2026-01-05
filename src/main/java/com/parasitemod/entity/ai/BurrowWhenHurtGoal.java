package com.parasitemod.entity.ai;

import com.parasitemod.entity.BurrowerEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Makes Burrower escape underground when HP is low
 */
public class BurrowWhenHurtGoal extends Goal {

    private final BurrowerEntity burrower;
    private final double healthThreshold;
    private int burrowCooldown = 0;

    public BurrowWhenHurtGoal(BurrowerEntity burrower, double healthThreshold) {
        this.burrower = burrower;
        this.healthThreshold = healthThreshold;
        setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (burrowCooldown > 0) {
            burrowCooldown--;
            return false;
        }

        // Low health and not already burrowed
        double healthPercent = burrower.getHealth() / burrower.getMaxHealth();
        return healthPercent < healthThreshold && !burrower.isBurrowed();
    }

    @Override
    public boolean canContinueToUse() {
        return !burrower.isBurrowed();
    }

    @Override
    public void start() {
        // Burrow immediately
        burrower.burrowUnderground();
        burrowCooldown = 200; // 10 second cooldown
    }

    @Override
    public void tick() {
        // Keep trying to burrow if failed
        if (!burrower.isBurrowed()) {
            burrower.burrowUnderground();
        }
    }
}
