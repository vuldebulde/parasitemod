package com.parasitemod.atmosphere;

import com.parasitemod.infection.InfectionHelper;
import com.parasitemod.infection.MutationTier;
import com.parasitemod.network.ModNetworking;
import com.parasitemod.network.WorldInfectionSyncPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * Tracks global infection levels across the world
 * Determines current infection phase and atmospheric effects
 */
public class WorldInfectionTracker extends SavedData {
    private static final String DATA_NAME = "parasite_world_infection";

    // Singleton instance per dimension
    private static final Map<ServerLevel, WorldInfectionTracker> INSTANCES = new ConcurrentHashMap<>();

    private int totalInfectedMobs = 0;
    private int totalInfectedPlayers = 0;
    private int totalInfectedBlocks = 0;
    private int totalConvertedChunks = 0;

    private InfectionPhase currentPhase = InfectionPhase.CLEAN;
    private InfectionPhase previousPhase = InfectionPhase.CLEAN;

    private long lastUpdate = 0;
    private long lastPhaseChange = 0;

    public WorldInfectionTracker() {
        super();
    }

    /**
     * Get or create tracker instance for a level
     */
    public static WorldInfectionTracker get(ServerLevel level) {
        return INSTANCES.computeIfAbsent(level, k ->
            level.getDataStorage().computeIfAbsent(
                new Factory<>(WorldInfectionTracker::new, WorldInfectionTracker::load),
                DATA_NAME
            )
        );
    }

    /**
     * Update infection counts by scanning the world
     * Called every second
     */
    public void tick(ServerLevel level) {
        long currentTime = level.getGameTime();

        // Update every 20 ticks (1 second)
        if (currentTime - lastUpdate < 20) {
            return;
        }

        lastUpdate = currentTime;

        // Count infected entities
        countInfectedEntities(level);

        // Update phase
        updatePhase(currentTime);
    }

    /**
     * Count infected entities in the world
     */
    private void countInfectedEntities(ServerLevel level) {
        int mobCount = 0;
        int playerCount = 0;

        for (LivingEntity entity : level.getAllEntities()) {
            if (!(entity instanceof LivingEntity living)) {
                continue;
            }

            MutationTier tier = InfectionHelper.getMutationTier(living);
            if (tier != MutationTier.HEALTHY) {
                if (living instanceof Player) {
                    playerCount++;
                } else {
                    mobCount++;
                }
            }
        }

        // Update counts
        boolean changed = (mobCount != totalInfectedMobs || playerCount != totalInfectedPlayers);

        totalInfectedMobs = mobCount;
        totalInfectedPlayers = playerCount;

        if (changed) {
            setDirty();
        }
    }

    /**
     * Update the current infection phase
     */
    private void updatePhase(long currentTime) {
        // Calculate weighted total (players count 10x more than mobs)
        int weightedTotal = totalInfectedMobs + (totalInfectedPlayers * 10) + (totalInfectedBlocks / 100);

        InfectionPhase newPhase = InfectionPhase.fromInfectedCount(weightedTotal);

        if (newPhase != currentPhase) {
            previousPhase = currentPhase;
            currentPhase = newPhase;
            lastPhaseChange = currentTime;
            setDirty();

            System.out.println("[World Infection] Phase changed: " + previousPhase.getDisplayName() +
                             " → " + currentPhase.getDisplayName() +
                             " (Infected: " + weightedTotal + ")");

            // Sync to all clients
            broadcastInfectionData();
        }
    }

    /**
     * Manually increment infected block count
     * Called when blocks become infected
     */
    public void incrementInfectedBlocks(int amount) {
        totalInfectedBlocks += amount;
        setDirty();
    }

    /**
     * Manually decrement infected block count
     * Called when blocks are cured/destroyed
     */
    public void decrementInfectedBlocks(int amount) {
        totalInfectedBlocks = Math.max(0, totalInfectedBlocks - amount);
        setDirty();
    }

    /**
     * Called when a chunk is converted to Parasitic Wasteland
     * Used for tracking biome corruption progress
     */
    public void onChunkConverted(net.minecraft.world.level.ChunkPos pos) {
        totalConvertedChunks++;
        setDirty();

        System.out.println("[World Infection] Chunk converted to wasteland: " + pos +
                          " (Total: " + totalConvertedChunks + ")");
    }

    /**
     * Get number of converted chunks
     */
    public int getConvertedChunkCount() {
        return totalConvertedChunks;
    }

    /**
     * Get the current infection phase
     */
    public InfectionPhase getCurrentPhase() {
        return currentPhase;
    }

    /**
     * Get previous phase (for transition effects)
     */
    public InfectionPhase getPreviousPhase() {
        return previousPhase;
    }

    /**
     * Check if phase just changed recently (within last 5 seconds)
     */
    public boolean isPhaseTransitioning(long currentTime) {
        return (currentTime - lastPhaseChange) < 100;
    }

    /**
     * Get total infected entities (weighted)
     */
    public int getTotalInfectedWeighted() {
        return totalInfectedMobs + (totalInfectedPlayers * 10) + (totalInfectedBlocks / 100);
    }

    /**
     * Get individual counts
     */
    public int getInfectedMobCount() {
        return totalInfectedMobs;
    }

    public int getInfectedPlayerCount() {
        return totalInfectedPlayers;
    }

    public int getInfectedBlockCount() {
        return totalInfectedBlocks;
    }

    /**
     * Get infection percentage (0.0 to 1.0)
     * Based on how far we are to the next phase
     */
    public double getInfectionPercentage() {
        int current = getTotalInfectedWeighted();
        int currentThreshold = currentPhase.getRequiredInfectedCount();

        // Find next phase threshold
        InfectionPhase nextPhase = null;
        for (InfectionPhase phase : InfectionPhase.values()) {
            if (phase.getRequiredInfectedCount() > currentThreshold) {
                nextPhase = phase;
                break;
            }
        }

        if (nextPhase == null) {
            return 1.0; // Already at max phase
        }

        int nextThreshold = nextPhase.getRequiredInfectedCount();
        int range = nextThreshold - currentThreshold;

        if (range == 0) {
            return 1.0;
        }

        return Math.min(1.0, (double) (current - currentThreshold) / range);
    }

    // Network Synchronization

    /**
     * Broadcast infection data to all players
     * Called when phase changes
     */
    private void broadcastInfectionData() {
        WorldInfectionSyncPacket packet = createSyncPacket();
        ModNetworking.sendToAllPlayers(packet);
    }

    /**
     * Send infection data to a specific player
     * Called when player joins or changes dimensions
     */
    public void syncToPlayer(net.minecraft.server.level.ServerPlayer player) {
        WorldInfectionSyncPacket packet = createSyncPacket();
        ModNetworking.sendToPlayer(packet, player);
    }

    /**
     * Create sync packet with current infection data
     */
    private WorldInfectionSyncPacket createSyncPacket() {
        return new WorldInfectionSyncPacket(
            currentPhase,
            totalInfectedMobs,
            totalInfectedPlayers,
            totalInfectedBlocks,
            totalConvertedChunks,
            getInfectionPercentage()
        );
    }

    // NBT Serialization

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("InfectedMobs", totalInfectedMobs);
        tag.putInt("InfectedPlayers", totalInfectedPlayers);
        tag.putInt("InfectedBlocks", totalInfectedBlocks);
        tag.putInt("ConvertedChunks", totalConvertedChunks);
        tag.putInt("CurrentPhase", currentPhase.ordinal());
        tag.putInt("PreviousPhase", previousPhase.ordinal());
        tag.putLong("LastUpdate", lastUpdate);
        tag.putLong("LastPhaseChange", lastPhaseChange);
        return tag;
    }

    public static WorldInfectionTracker load(CompoundTag tag) {
        WorldInfectionTracker tracker = new WorldInfectionTracker();

        tracker.totalInfectedMobs = tag.getInt("InfectedMobs");
        tracker.totalInfectedPlayers = tag.getInt("InfectedPlayers");
        tracker.totalInfectedBlocks = tag.getInt("InfectedBlocks");
        tracker.totalConvertedChunks = tag.getInt("ConvertedChunks");

        int phaseOrdinal = tag.getInt("CurrentPhase");
        if (phaseOrdinal >= 0 && phaseOrdinal < InfectionPhase.values().length) {
            tracker.currentPhase = InfectionPhase.values()[phaseOrdinal];
        }

        int prevPhaseOrdinal = tag.getInt("PreviousPhase");
        if (prevPhaseOrdinal >= 0 && prevPhaseOrdinal < InfectionPhase.values().length) {
            tracker.previousPhase = InfectionPhase.values()[prevPhaseOrdinal];
        }

        tracker.lastUpdate = tag.getLong("LastUpdate");
        tracker.lastPhaseChange = tag.getLong("LastPhaseChange");

        return tracker;
    }

    // Factory for SavedData
    public static class Factory<T extends SavedData> implements SavedData.Factory<T> {
        private final java.util.function.Supplier<T> constructor;
        private final java.util.function.Function<CompoundTag, T> deserializer;

        public Factory(java.util.function.Supplier<T> constructor,
                      java.util.function.Function<CompoundTag, T> deserializer) {
            this.constructor = constructor;
            this.deserializer = deserializer;
        }

        @Override
        public T load(CompoundTag tag) {
            return deserializer.apply(tag);
        }
    }
}
