package com.parasitemod.hivemind;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.*;

/**
 * Tracks behavior patterns for a specific player
 * Learning system for the hive mind
 */
public class PlayerBehaviorData {
    private final UUID playerId;

    // Position tracking
    private final List<PositionRecord> positionHistory = new ArrayList<>();
    private BlockPos lastPosition;
    private long lastSeen;

    // Escape route detection
    private final Map<BlockPos, Integer> escapeRouteUsage = new HashMap<>();

    // Base detection
    private final Map<BlockPos, Integer> frequentLocations = new HashMap<>();
    private BlockPos detectedBase;

    // Defensive structures
    private boolean hasWalls = false;
    private boolean hasReinforcedBlocks = false;
    private int reinforcedBlockCount = 0;

    // Behavior patterns
    private String primaryActivity = "unknown"; // "mining", "farming", "building", "exploring"
    private long totalObservationTime = 0;
    private int observationCount = 0;

    // Constants
    private static final int MAX_POSITION_HISTORY = 1000;
    private static final int ESCAPE_ROUTE_THRESHOLD = 5; // Times used to be considered a route
    private static final int BASE_THRESHOLD = 50; // Time spent to be considered base

    public PlayerBehaviorData(UUID playerId) {
        this.playerId = playerId;
        this.lastSeen = 0;
    }

    /**
     * Update player position
     */
    public void updatePosition(BlockPos pos, long gameTime) {
        if (lastPosition != null) {
            // Check if this is a significant movement
            double distance = Math.sqrt(lastPosition.distSqr(pos));

            if (distance > 5.0) {
                // Significant movement - might be an escape route
                detectEscapeRoute(lastPosition, pos);
            }

            // Track position for base detection
            trackLocation(pos);
        }

        // Add to history
        positionHistory.add(new PositionRecord(pos, gameTime));
        if (positionHistory.size() > MAX_POSITION_HISTORY) {
            positionHistory.remove(0);
        }

        lastPosition = pos;
        lastSeen = gameTime;
    }

    /**
     * Process a scout report
     */
    public void processReport(ScoutReport report) {
        observationCount++;
        totalObservationTime += report.getObservationDuration();

        // Update defensive structures info
        if (report.hasWalls()) {
            hasWalls = true;
        }

        if (report.getReinforcedBlockCount() > 0) {
            hasReinforcedBlocks = true;
            reinforcedBlockCount = Math.max(reinforcedBlockCount, report.getReinforcedBlockCount());
        }

        // Update activity pattern
        primaryActivity = report.getPlayerActivity();

        // Track reported location as potential base
        if (report.isInBase()) {
            BlockPos reportedPos = report.getPlayerPosition();
            trackLocation(reportedPos);
        }
    }

    /**
     * Detect escape routes based on repeated movement patterns
     */
    private void detectEscapeRoute(BlockPos from, BlockPos to) {
        // Normalize direction to detect routes regardless of exact position
        BlockPos direction = new BlockPos(
            Integer.signum(to.getX() - from.getX()) * 10,
            Integer.signum(to.getY() - from.getY()) * 10,
            Integer.signum(to.getZ() - from.getZ()) * 10
        );

        escapeRouteUsage.merge(direction, 1, Integer::sum);
    }

    /**
     * Track frequently visited locations
     */
    private void trackLocation(BlockPos pos) {
        // Round to chunk-like granularity (16 blocks)
        BlockPos roundedPos = new BlockPos(
            (pos.getX() >> 4) << 4,
            pos.getY(),
            (pos.getZ() >> 4) << 4
        );

        frequentLocations.merge(roundedPos, 1, Integer::sum);

        // Update base if this location is visited enough
        if (frequentLocations.get(roundedPos) >= BASE_THRESHOLD) {
            detectedBase = roundedPos;
        }
    }

    /**
     * Get most used escape route
     */
    public BlockPos getMostUsedEscapeRoute() {
        return escapeRouteUsage.entrySet().stream()
            .filter(e -> e.getValue() >= ESCAPE_ROUTE_THRESHOLD)
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse(null);
    }

    /**
     * Get all frequently used routes
     */
    public List<BlockPos> getFrequentRoutes() {
        return escapeRouteUsage.entrySet().stream()
            .filter(e -> e.getValue() >= ESCAPE_ROUTE_THRESHOLD)
            .sorted(Map.Entry.<BlockPos, Integer>comparingByValue().reversed())
            .map(Map.Entry::getKey)
            .limit(5)
            .toList();
    }

    /**
     * Get detected base location
     */
    public BlockPos getBaseLocation() {
        return detectedBase;
    }

    /**
     * Get threat level based on defenses
     */
    public ThreatLevel getThreatLevel() {
        int score = 0;

        if (hasWalls) score += 2;
        if (hasReinforcedBlocks) score += reinforcedBlockCount / 10;
        if (detectedBase != null) score += 1;

        if (score >= 5) return ThreatLevel.HIGH;
        if (score >= 3) return ThreatLevel.MEDIUM;
        if (score >= 1) return ThreatLevel.LOW;
        return ThreatLevel.MINIMAL;
    }

    // Getters

    public UUID getPlayerId() {
        return playerId;
    }

    public long getLastSeen() {
        return lastSeen;
    }

    public int getObservationCount() {
        return observationCount;
    }

    public boolean hasWalls() {
        return hasWalls;
    }

    public boolean hasReinforcedBlocks() {
        return hasReinforcedBlocks;
    }

    public String getPrimaryActivity() {
        return primaryActivity;
    }

    // NBT Serialization

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();

        tag.putUUID("PlayerId", playerId);
        tag.putLong("LastSeen", lastSeen);
        tag.putInt("ObservationCount", observationCount);
        tag.putLong("TotalObservationTime", totalObservationTime);

        // Save last position
        if (lastPosition != null) {
            CompoundTag posTag = new CompoundTag();
            posTag.putInt("x", lastPosition.getX());
            posTag.putInt("y", lastPosition.getY());
            posTag.putInt("z", lastPosition.getZ());
            tag.put("LastPosition", posTag);
        }

        // Save detected base
        if (detectedBase != null) {
            CompoundTag baseTag = new CompoundTag();
            baseTag.putInt("x", detectedBase.getX());
            baseTag.putInt("y", detectedBase.getY());
            baseTag.putInt("z", detectedBase.getZ());
            tag.put("DetectedBase", baseTag);
        }

        // Save escape routes
        ListTag routesList = new ListTag();
        for (Map.Entry<BlockPos, Integer> entry : escapeRouteUsage.entrySet()) {
            CompoundTag routeTag = new CompoundTag();
            routeTag.putInt("x", entry.getKey().getX());
            routeTag.putInt("y", entry.getKey().getY());
            routeTag.putInt("z", entry.getKey().getZ());
            routeTag.putInt("count", entry.getValue());
            routesList.add(routeTag);
        }
        tag.put("EscapeRoutes", routesList);

        // Save flags
        tag.putBoolean("HasWalls", hasWalls);
        tag.putBoolean("HasReinforcedBlocks", hasReinforcedBlocks);
        tag.putInt("ReinforcedBlockCount", reinforcedBlockCount);
        tag.putString("PrimaryActivity", primaryActivity);

        return tag;
    }

    public static PlayerBehaviorData deserializeNBT(CompoundTag tag) {
        UUID playerId = tag.getUUID("PlayerId");
        PlayerBehaviorData data = new PlayerBehaviorData(playerId);

        data.lastSeen = tag.getLong("LastSeen");
        data.observationCount = tag.getInt("ObservationCount");
        data.totalObservationTime = tag.getLong("TotalObservationTime");

        // Load last position
        if (tag.contains("LastPosition")) {
            CompoundTag posTag = tag.getCompound("LastPosition");
            data.lastPosition = new BlockPos(
                posTag.getInt("x"),
                posTag.getInt("y"),
                posTag.getInt("z")
            );
        }

        // Load detected base
        if (tag.contains("DetectedBase")) {
            CompoundTag baseTag = tag.getCompound("DetectedBase");
            data.detectedBase = new BlockPos(
                baseTag.getInt("x"),
                baseTag.getInt("y"),
                baseTag.getInt("z")
            );
        }

        // Load escape routes
        if (tag.contains("EscapeRoutes")) {
            ListTag routesList = tag.getList("EscapeRoutes", Tag.TAG_COMPOUND);
            for (Tag routeTag : routesList) {
                CompoundTag route = (CompoundTag) routeTag;
                BlockPos pos = new BlockPos(
                    route.getInt("x"),
                    route.getInt("y"),
                    route.getInt("z")
                );
                data.escapeRouteUsage.put(pos, route.getInt("count"));
            }
        }

        // Load flags
        data.hasWalls = tag.getBoolean("HasWalls");
        data.hasReinforcedBlocks = tag.getBoolean("HasReinforcedBlocks");
        data.reinforcedBlockCount = tag.getInt("ReinforcedBlockCount");
        data.primaryActivity = tag.getString("PrimaryActivity");

        return data;
    }

    // Helper classes

    private static class PositionRecord {
        final BlockPos position;
        final long timestamp;

        PositionRecord(BlockPos position, long timestamp) {
            this.position = position;
            this.timestamp = timestamp;
        }
    }

    public enum ThreatLevel {
        MINIMAL, LOW, MEDIUM, HIGH
    }
}
