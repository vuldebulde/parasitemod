package com.parasitemod.entity.ai;

import com.parasitemod.entity.BurrowerEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Makes Burrower randomly go underground to create tension
 * Player never knows where it will emerge!
 */
public class RandomBurrowGoal extends Goal {

    private final BurrowerEntity burrower;
    private int burrowTimer = 0;
    private int surfaceTimer = 0;
    private boolean wantsToBurrow = false;

    private static final int MIN_BURROW_INTERVAL = 400; // 20 seconds
    private static final int MAX_BURROW_INTERVAL = 800; // 40 seconds
    private static final int BURROW_DURATION = 200; // Stay underground for 10s

    public RandomBurrowGoal(BurrowerEntity burrower) {
        this.burrower = burrower;
        setFlags(EnumSet.of(Flag.MOVE));
        resetBurrowTimer();
    }

    @Override
    public boolean canUse() {
        // Don't interfere with combat or other goals
        if (burrower.getTarget() != null) {
            return false;
        }

        burrowTimer--;

        // Time to burrow?
        if (burrowTimer <= 0 && !burrower.isBurrowed()) {
            wantsToBurrow = true;
            return true;
        }

        // Time to surface?
        if (burrower.isBurrowed()) {
            surfaceTimer--;
            if (surfaceTimer <= 0) {
                wantsToBurrow = false;
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean canContinueToUse() {
        // Continue until state changes
        if (wantsToBurrow) {
            return !burrower.isBurrowed();
        } else {
            return burrower.isBurrowed();
        }
    }

    @Override
    public void start() {
        if (wantsToBurrow) {
            // Burrow down
            burrower.burrowUnderground();
            surfaceTimer = BURROW_DURATION;
        } else {
            // Surface
            burrower.setBurrowed(false);
            resetBurrowTimer();
        }
    }

    @Override
    public void tick() {
        if (wantsToBurrow && !burrower.isBurrowed()) {
            // Keep trying to burrow
            burrower.burrowUnderground();
        }
    }

    @Override
    public void stop() {
        wantsToBurrow = false;
    }

    private void resetBurrowTimer() {
        burrowTimer = MIN_BURROW_INTERVAL +
                     burrower.getRandom().nextInt(MAX_BURROW_INTERVAL - MIN_BURROW_INTERVAL);
    }
}
