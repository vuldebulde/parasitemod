package com.parasitemod.entity.ai;

import com.parasitemod.entity.BurrowerEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

/**
 * Makes Burrower emerge beneath players for ambush attacks
 */
public class AmbushPlayerGoal extends Goal {

    private final BurrowerEntity burrower;
    private Player targetPlayer;
    private int ambushTimer = 0;

    public AmbushPlayerGoal(BurrowerEntity burrower) {
        this.burrower = burrower;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        // Must be burrowed and have a target
        if (!burrower.isBurrowed()) {
            return false;
        }

        LivingEntity target = burrower.getTarget();
        if (!(target instanceof Player player)) {
            return false;
        }

        // Close enough for ambush
        double distance = burrower.distanceTo(player);
        if (distance > 5.0 && distance < 0.5) {
            return false;
        }

        targetPlayer = player;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return burrower.isBurrowed() && targetPlayer != null && targetPlayer.isAlive();
    }

    @Override
    public void start() {
        ambushTimer = 20; // Wait 1 second before ambush
    }

    @Override
    public void tick() {
        if (targetPlayer == null) return;

        ambushTimer--;

        if (ambushTimer <= 0) {
            // Attempt ambush!
            if (burrower.attemptAmbush(targetPlayer)) {
                // Success - stop goal
                stop();
            } else {
                // Failed - try moving closer
                ambushTimer = 10; // Try again soon
            }
        }
    }

    @Override
    public void stop() {
        targetPlayer = null;
        ambushTimer = 0;
    }
}
