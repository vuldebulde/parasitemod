package com.parasitemod.hivemind;

import net.minecraft.core.BlockPos;

import java.util.*;

/**
 * Strategic attack plan created by the hive mind
 * Coordinates infected mobs to achieve specific objectives
 */
public class AttackPlan {
    private final UUID targetPlayer;
    private final long creationTime;
    private final long expirationTime;

    private AttackStrategy strategy;
    private BlockPos targetLocation;
    private final List<BlockPos> blockingPositions = new ArrayList<>();
    private final List<String> mobTypes = new ArrayList<>();

    private AttackPhase currentPhase;
    private boolean executed;

    // Constants
    private static final long PLAN_DURATION = 6000; // 5 minutes

    public AttackPlan(UUID targetPlayer, long creationTime) {
        this.targetPlayer = targetPlayer;
        this.creationTime = creationTime;
        this.expirationTime = creationTime + PLAN_DURATION;
        this.strategy = AttackStrategy.FRONTAL_ASSAULT; // Default
        this.currentPhase = AttackPhase.PLANNING;
        this.executed = false;
    }

    /**
     * Check if this plan is expired
     */
    public boolean isExpired(long currentTime) {
        return currentTime >= expirationTime || currentPhase == AttackPhase.COMPLETED;
    }

    /**
     * Execute the attack plan
     */
    public void execute() {
        if (executed) {
            return;
        }

        executed = true;
        currentPhase = AttackPhase.EXECUTING;

        // Execution logic will be handled by the coordination system
        System.out.println("[Hive Mind] Executing attack plan: " + strategy.getDisplayName());
    }

    /**
     * Update plan phase
     */
    public void advancePhase() {
        switch (currentPhase) {
            case PLANNING -> currentPhase = AttackPhase.PREPARING;
            case PREPARING -> currentPhase = AttackPhase.EXECUTING;
            case EXECUTING -> currentPhase = AttackPhase.COMPLETED;
            case COMPLETED -> {} // No further phases
        }
    }

    // Builder-style setters

    public void setStrategy(AttackStrategy strategy) {
        this.strategy = strategy;
    }

    public void setTargetLocation(BlockPos location) {
        this.targetLocation = location;
    }

    public void addBlockingPosition(BlockPos pos) {
        this.blockingPositions.add(pos);
    }

    public void addMobType(String mobType) {
        this.mobTypes.add(mobType);
    }

    // Getters

    public UUID getTargetPlayer() {
        return targetPlayer;
    }

    public AttackStrategy getStrategy() {
        return strategy;
    }

    public BlockPos getTargetLocation() {
        return targetLocation;
    }

    public List<BlockPos> getBlockingPositions() {
        return Collections.unmodifiableList(blockingPositions);
    }

    public List<String> getMobTypes() {
        return Collections.unmodifiableList(mobTypes);
    }

    public AttackPhase getCurrentPhase() {
        return currentPhase;
    }

    public boolean isExecuted() {
        return executed;
    }

    public long getCreationTime() {
        return creationTime;
    }

    /**
     * Get total number of mobs to spawn
     */
    public int getTotalMobCount() {
        int baseMobCount = 5; // Base amount
        return strategy.calculateMobCount(baseMobCount);
    }

    /**
     * Get description of the plan for debugging
     */
    public String getDescription() {
        StringBuilder desc = new StringBuilder();
        desc.append("Strategy: ").append(strategy.getDisplayName()).append("\n");
        desc.append("Phase: ").append(currentPhase).append("\n");
        desc.append("Target: ").append(targetLocation).append("\n");
        desc.append("Blocking Positions: ").append(blockingPositions.size()).append("\n");
        desc.append("Mob Types: ").append(mobTypes).append("\n");
        desc.append("Total Mobs: ").append(getTotalMobCount()).append("\n");
        return desc.toString();
    }

    public enum AttackPhase {
        PLANNING,    // Gathering information, deciding strategy
        PREPARING,   // Spawning mobs, positioning
        EXECUTING,   // Active attack in progress
        COMPLETED    // Attack finished (success or failure)
    }
}
