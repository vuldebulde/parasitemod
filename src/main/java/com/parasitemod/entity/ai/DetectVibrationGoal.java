package com.parasitemod.entity.ai;

import com.parasitemod.entity.BurrowerEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;
import java.util.List;

/**
 * Makes Burrower detect vibrations from player movement
 * Senses: walking, sprinting, mining, jumping
 */
public class DetectVibrationGoal extends Goal {

    private final BurrowerEntity burrower;
    private int detectionCooldown = 0;

    private static final int DETECTION_INTERVAL = 10; // Check every 0.5s
    private static final double SPRINT_RANGE = 30.0;
    private static final double WALK_RANGE = 15.0;
    private static final double SNEAK_RANGE = 3.0;
    private static final double MINING_RANGE = 25.0;

    public DetectVibrationGoal(BurrowerEntity burrower) {
        this.burrower = burrower;
        setFlags(EnumSet.of(Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        return true; // Always listening
    }

    @Override
    public void tick() {
        detectionCooldown--;
        if (detectionCooldown > 0) {
            return;
        }

        detectionCooldown = DETECTION_INTERVAL;

        // Find nearby players
        List<Player> nearbyPlayers = burrower.level().getEntitiesOfClass(
            Player.class,
            burrower.getBoundingBox().inflate(SPRINT_RANGE),
            Player::isAlive
        );

        for (Player player : nearbyPlayers) {
            checkPlayerVibration(player);
        }
    }

    /**
     * Check if player is making detectable vibrations
     */
    private void checkPlayerVibration(Player player) {
        double distance = burrower.distanceTo(player);
        BlockPos playerPos = player.blockPosition();

        boolean detected = false;
        double detectionRange = 0;

        // Check different vibration types
        if (player.isSprinting()) {
            // Sprinting - loudest
            detectionRange = SPRINT_RANGE;
            detected = distance < SPRINT_RANGE;
        } else if (player.isVisuallyCrawling() || player.isCrouching()) {
            // Sneaking - very quiet
            detectionRange = SNEAK_RANGE;
            detected = distance < SNEAK_RANGE;
        } else if (isPlayerMoving(player)) {
            // Walking - medium
            detectionRange = WALK_RANGE;
            detected = distance < WALK_RANGE;
        }

        // Check if player is mining (breaking blocks)
        if (!detected && isPlayerMining(player)) {
            detectionRange = MINING_RANGE;
            detected = distance < MINING_RANGE;
        }

        // Check if player is jumping (impact vibration)
        if (!detected && player.getDeltaMovement().y < -0.3) { // Falling/landing
            detectionRange = WALK_RANGE;
            detected = distance < WALK_RANGE;
        }

        // Notify burrower of vibration
        if (detected) {
            burrower.detectVibration(playerPos, player);

            // If underground and no target, start hunting
            if (burrower.isBurrowed() && burrower.getTarget() == null) {
                burrower.setTarget(player);
            }
        }
    }

    /**
     * Check if player is moving significantly
     */
    private boolean isPlayerMoving(Player player) {
        double speed = player.getDeltaMovement().horizontalDistance();
        return speed > 0.05; // Moving threshold
    }

    /**
     * Check if player is currently mining
     * (Approximation based on arm swing animation)
     */
    private boolean isPlayerMining(Player player) {
        return player.swinging; // Mining/attacking animation
    }
}
