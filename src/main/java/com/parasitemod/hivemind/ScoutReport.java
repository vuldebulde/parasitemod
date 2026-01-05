package com.parasitemod.hivemind;

import net.minecraft.core.BlockPos;

import java.util.UUID;

/**
 * Report submitted by scout mobs to the hive mind
 * Contains intelligence about player behavior
 */
public class ScoutReport {
    private final UUID targetPlayer;
    private final UUID scoutId;
    private final BlockPos playerPosition;
    private final long timestamp;
    private final long observationDuration; // How long scout watched

    // Observed data
    private boolean isInBase;
    private boolean hasWalls;
    private int reinforcedBlockCount;
    private String playerActivity; // "mining", "farming", "building", "combat", "idle"

    // Environmental data
    private int nearbyHostileMobs;
    private int nearbyPassiveMobs;
    private boolean isUnderground;
    private boolean isInDanger;

    public ScoutReport(UUID targetPlayer, UUID scoutId, BlockPos playerPosition, long timestamp) {
        this.targetPlayer = targetPlayer;
        this.scoutId = scoutId;
        this.playerPosition = playerPosition;
        this.timestamp = timestamp;
        this.observationDuration = 100; // Default 5 seconds
    }

    // Builder pattern for creating reports

    public ScoutReport withObservationDuration(long ticks) {
        return this; // Simplified - would set field
    }

    public ScoutReport inBase(boolean inBase) {
        this.isInBase = inBase;
        return this;
    }

    public ScoutReport withWalls(boolean walls) {
        this.hasWalls = walls;
        return this;
    }

    public ScoutReport withReinforcedBlocks(int count) {
        this.reinforcedBlockCount = count;
        return this;
    }

    public ScoutReport withActivity(String activity) {
        this.playerActivity = activity;
        return this;
    }

    public ScoutReport withNearbyMobs(int hostile, int passive) {
        this.nearbyHostileMobs = hostile;
        this.nearbyPassiveMobs = passive;
        return this;
    }

    public ScoutReport underground(boolean underground) {
        this.isUnderground = underground;
        return this;
    }

    public ScoutReport inDanger(boolean danger) {
        this.isInDanger = danger;
        return this;
    }

    // Getters

    public UUID getTargetPlayer() {
        return targetPlayer;
    }

    public UUID getScoutId() {
        return scoutId;
    }

    public BlockPos getPlayerPosition() {
        return playerPosition;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public long getObservationDuration() {
        return observationDuration;
    }

    public boolean isInBase() {
        return isInBase;
    }

    public boolean hasWalls() {
        return hasWalls;
    }

    public int getReinforcedBlockCount() {
        return reinforcedBlockCount;
    }

    public String getPlayerActivity() {
        return playerActivity != null ? playerActivity : "unknown";
    }

    public int getNearbyHostileMobs() {
        return nearbyHostileMobs;
    }

    public boolean isUnderground() {
        return isUnderground;
    }

    public boolean isInDanger() {
        return isInDanger;
    }

    /**
     * Get priority level of this report
     */
    public ReportPriority getPriority() {
        if (isInDanger) return ReportPriority.URGENT;
        if (isInBase && hasWalls) return ReportPriority.HIGH;
        if (reinforcedBlockCount > 10) return ReportPriority.HIGH;
        if (isInBase) return ReportPriority.MEDIUM;
        return ReportPriority.LOW;
    }

    public enum ReportPriority {
        LOW, MEDIUM, HIGH, URGENT
    }
}
