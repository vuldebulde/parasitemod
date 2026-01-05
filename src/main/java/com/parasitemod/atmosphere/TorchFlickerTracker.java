package com.parasitemod.atmosphere;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks torches that are flickering or extinguished
 * Manages torch state for Phase 0 environmental corruption
 */
public class TorchFlickerTracker extends SavedData {
    private static final String DATA_NAME = "parasite_torch_flicker";

    // Singleton instance per dimension
    private static final Map<ServerLevel, TorchFlickerTracker> INSTANCES = new ConcurrentHashMap<>();

    // Torch states: BlockPos -> TorchState
    private final Map<BlockPos, TorchState> flickeringTorches = new HashMap<>();

    // Configuration
    private static final int RELIGHT_MIN_TIME = 100;  // 5 seconds
    private static final int RELIGHT_MAX_TIME = 200;  // 10 seconds

    public TorchFlickerTracker() {
        super();
    }

    /**
     * Get or create tracker instance for a level
     */
    public static TorchFlickerTracker get(ServerLevel level) {
        return INSTANCES.computeIfAbsent(level, k ->
            level.getDataStorage().computeIfAbsent(
                new Factory<>(TorchFlickerTracker::new, TorchFlickerTracker::load),
                DATA_NAME
            )
        );
    }

    /**
     * Mark a torch as extinguished
     */
    public void extinguishTorch(BlockPos pos, long currentTime) {
        int relightTime = RELIGHT_MIN_TIME + (int) (Math.random() * (RELIGHT_MAX_TIME - RELIGHT_MIN_TIME));
        TorchState state = new TorchState(currentTime, relightTime);
        flickeringTorches.put(pos.immutable(), state);
        setDirty();
    }

    /**
     * Check if a torch should be relit
     */
    public boolean shouldRelight(BlockPos pos, long currentTime) {
        TorchState state = flickeringTorches.get(pos);
        if (state == null) {
            return false;
        }

        return currentTime - state.extinguishTime >= state.relightDelay;
    }

    /**
     * Remove torch from tracking (after relighting)
     */
    public void removeTorch(BlockPos pos) {
        flickeringTorches.remove(pos);
        setDirty();
    }

    /**
     * Check if torch is currently extinguished
     */
    public boolean isExtinguished(BlockPos pos) {
        return flickeringTorches.containsKey(pos);
    }

    /**
     * Get time until relight
     */
    public int getTimeUntilRelight(BlockPos pos, long currentTime) {
        TorchState state = flickeringTorches.get(pos);
        if (state == null) {
            return 0;
        }

        int elapsed = (int) (currentTime - state.extinguishTime);
        return Math.max(0, state.relightDelay - elapsed);
    }

    /**
     * Cleanup old entries
     */
    public void cleanup(long currentTime) {
        Iterator<Map.Entry<BlockPos, TorchState>> it = flickeringTorches.entrySet().iterator();
        int removed = 0;

        while (it.hasNext()) {
            Map.Entry<BlockPos, TorchState> entry = it.next();
            TorchState state = entry.getValue();

            // Remove if torch has been extinguished for more than 30 seconds
            // (should have been relit by now)
            if (currentTime - state.extinguishTime > 600) {
                it.remove();
                removed++;
            }
        }

        if (removed > 0) {
            setDirty();
        }
    }

    /**
     * Get number of currently flickering torches
     */
    public int getFlickeringCount() {
        return flickeringTorches.size();
    }

    /**
     * Clear all tracked torches
     */
    public void clear() {
        flickeringTorches.clear();
        setDirty();
    }

    // NBT Serialization

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag torchList = new ListTag();

        for (Map.Entry<BlockPos, TorchState> entry : flickeringTorches.entrySet()) {
            CompoundTag torchTag = new CompoundTag();
            BlockPos pos = entry.getKey();
            TorchState state = entry.getValue();

            torchTag.putInt("x", pos.getX());
            torchTag.putInt("y", pos.getY());
            torchTag.putInt("z", pos.getZ());
            torchTag.putLong("extinguishTime", state.extinguishTime);
            torchTag.putInt("relightDelay", state.relightDelay);

            torchList.add(torchTag);
        }

        tag.put("Torches", torchList);
        return tag;
    }

    public static TorchFlickerTracker load(CompoundTag tag) {
        TorchFlickerTracker tracker = new TorchFlickerTracker();

        if (tag.contains("Torches")) {
            ListTag torchList = tag.getList("Torches", Tag.TAG_COMPOUND);

            for (Tag torchTag : torchList) {
                CompoundTag compound = (CompoundTag) torchTag;

                BlockPos pos = new BlockPos(
                    compound.getInt("x"),
                    compound.getInt("y"),
                    compound.getInt("z")
                );

                long extinguishTime = compound.getLong("extinguishTime");
                int relightDelay = compound.getInt("relightDelay");

                tracker.flickeringTorches.put(pos, new TorchState(extinguishTime, relightDelay));
            }
        }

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

    /**
     * Internal class to track torch state
     */
    private static class TorchState {
        final long extinguishTime;
        final int relightDelay;

        TorchState(long extinguishTime, int relightDelay) {
            this.extinguishTime = extinguishTime;
            this.relightDelay = relightDelay;
        }
    }
}
