package com.parasitemod.hivemind;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central intelligence system for the parasite infection
 * Tracks player behavior, coordinates infected mobs, plans strategic attacks
 */
public class ParasiteHiveMind extends SavedData {
    private static final String DATA_NAME = "parasite_hive_mind";

    // Singleton instance per dimension
    private static final Map<ServerLevel, ParasiteHiveMind> INSTANCES = new ConcurrentHashMap<>();

    // Player behavior data
    private final Map<UUID, PlayerBehaviorData> playerData = new HashMap<>();

    // Scout reports
    private final List<ScoutReport> recentReports = new ArrayList<>();

    // Strategic planning
    private final Map<UUID, AttackPlan> activePlans = new HashMap<>();

    // Nexus locations (hive mind nodes)
    private final Set<BlockPos> nexusLocations = new HashSet<>();

    // Global stats
    private int totalScouts = 0;
    private int totalInfectedMobs = 0;
    private long lastUpdate = 0;

    // Coordination systems
    private final MobCoordinator mobCoordinator;
    private final AttackExecutor attackExecutor;

    public ParasiteHiveMind() {
        super();
        this.mobCoordinator = new MobCoordinator();
        this.attackExecutor = new AttackExecutor(mobCoordinator);
    }

    /**
     * Get or create hive mind instance for a level
     */
    public static ParasiteHiveMind get(ServerLevel level) {
        return INSTANCES.computeIfAbsent(level, k ->
            level.getDataStorage().computeIfAbsent(
                new Factory<>(ParasiteHiveMind::new, ParasiteHiveMind::load),
                DATA_NAME
            )
        );
    }

    /**
     * Update hive mind logic - called every tick
     */
    public void tick(ServerLevel level) {
        long currentTime = level.getGameTime();

        // Update every second (20 ticks)
        if (currentTime - lastUpdate < 20) {
            return;
        }

        lastUpdate = currentTime;

        // Process scout reports
        processScoutReports();

        // Update player behavior patterns
        updatePlayerPatterns(level);

        // Plan and execute attacks
        planStrategicAttacks(level);

        // Coordinate infected mobs
        coordinateMobs(level);

        // Clean old data
        cleanOldData(currentTime);
    }

    /**
     * Process incoming scout reports
     */
    private void processScoutReports() {
        for (ScoutReport report : new ArrayList<>(recentReports)) {
            UUID playerId = report.getTargetPlayer();

            if (!playerData.containsKey(playerId)) {
                playerData.put(playerId, new PlayerBehaviorData(playerId));
            }

            PlayerBehaviorData data = playerData.get(playerId);
            data.processReport(report);
        }

        // Keep only last 100 reports
        if (recentReports.size() > 100) {
            recentReports.subList(0, recentReports.size() - 100).clear();
        }
    }

    /**
     * Update player movement patterns
     */
    private void updatePlayerPatterns(ServerLevel level) {
        for (Player player : level.players()) {
            if (!playerData.containsKey(player.getUUID())) {
                playerData.put(player.getUUID(), new PlayerBehaviorData(player.getUUID()));
            }

            PlayerBehaviorData data = playerData.get(player.getUUID());
            data.updatePosition(player.blockPosition(), level.getGameTime());
        }
    }

    /**
     * Plan strategic attacks based on collected intelligence
     */
    private void planStrategicAttacks(ServerLevel level) {
        for (Map.Entry<UUID, PlayerBehaviorData> entry : playerData.entrySet()) {
            UUID playerId = entry.getKey();
            PlayerBehaviorData data = entry.getValue();

            // Only plan if we have enough intelligence
            if (data.getObservationCount() < 50) {
                continue;
            }

            // Check if we already have an active plan
            if (activePlans.containsKey(playerId)) {
                AttackPlan existingPlan = activePlans.get(playerId);
                if (!existingPlan.isExpired(level.getGameTime())) {
                    continue; // Plan still active
                }
            }

            // Create new attack plan
            AttackPlan plan = createAttackPlan(data, level);
            if (plan != null) {
                activePlans.put(playerId, plan);
                System.out.println("[Hive Mind] New attack plan created for player: " + playerId);
            }
        }
    }

    /**
     * Create an attack plan based on player behavior
     */
    private AttackPlan createAttackPlan(PlayerBehaviorData data, ServerLevel level) {
        AttackPlan plan = new AttackPlan(data.getPlayerId(), level.getGameTime());

        // Identify most used escape route
        BlockPos mostUsedRoute = data.getMostUsedEscapeRoute();
        if (mostUsedRoute != null) {
            plan.addBlockingPosition(mostUsedRoute);
            plan.setStrategy(AttackStrategy.BLOCK_ESCAPE);
        }

        // Identify base location
        BlockPos baseLocation = data.getBaseLocation();
        if (baseLocation != null) {
            plan.setTargetLocation(baseLocation);
            plan.setStrategy(AttackStrategy.SIEGE_BASE);
        }

        // If we don't have a specific location yet, use last known position
        if (plan.getTargetLocation() == null) {
            BlockPos lastPos = data.getLastKnownPosition();
            if (lastPos != null) {
                plan.setTargetLocation(lastPos);
            }
        }

        // Choose mob types based on player's defenses
        if (data.hasWalls()) {
            plan.addMobType("scout"); // Climbers
            plan.addMobType("parasitic_zombie"); // Standard
        } else {
            plan.addMobType("parasitic_zombie"); // Standard horde
        }

        // Advance to PREPARING phase so it gets executed
        plan.advancePhase();

        return plan;
    }

    /**
     * Coordinate infected mobs to execute plans
     */
    private void coordinateMobs(ServerLevel level) {
        // Tick the mob coordinator to execute all active commands
        mobCoordinator.tick(level);

        // Execute new attack plans and update ongoing attacks
        for (Map.Entry<UUID, AttackPlan> entry : activePlans.entrySet()) {
            AttackPlan plan = entry.getValue();

            // Check if plan is ready to execute
            if (plan.getCurrentPhase() == AttackPlan.AttackPhase.PREPARING && !plan.isExecuted()) {
                // Execute the plan: spawn mobs and issue initial commands
                attackExecutor.executeAttackPlan(plan, level);
            }

            // Update ongoing attacks (transition from rally to attack phase)
            if (plan.isExecuted() && plan.getCurrentPhase() != AttackPlan.AttackPhase.COMPLETED) {
                attackExecutor.updateAttack(plan, level);
            }
        }
    }

    /**
     * Clean old data to prevent memory bloat
     */
    private void cleanOldData(long currentTime) {
        // Remove player data for players not seen in 1 hour (72000 ticks)
        playerData.entrySet().removeIf(entry ->
            currentTime - entry.getValue().getLastSeen() > 72000
        );

        // Remove expired attack plans
        activePlans.entrySet().removeIf(entry ->
            entry.getValue().isExpired(currentTime)
        );
    }

    /**
     * Register a scout report
     */
    public void submitScoutReport(ScoutReport report) {
        recentReports.add(report);
        totalScouts++;
        setDirty(); // Mark for saving
    }

    /**
     * Register a nexus location
     */
    public void registerNexus(BlockPos pos) {
        nexusLocations.add(pos);
        setDirty();
    }

    /**
     * Remove a nexus location
     */
    public void removeNexus(BlockPos pos) {
        nexusLocations.remove(pos);
        setDirty();
    }

    /**
     * Get attack plan for a player (if any)
     */
    public AttackPlan getAttackPlan(UUID playerId) {
        return activePlans.get(playerId);
    }

    /**
     * Get player behavior data (for debugging/display)
     */
    public PlayerBehaviorData getPlayerData(UUID playerId) {
        return playerData.get(playerId);
    }

    /**
     * Get all nexus locations
     */
    public Set<BlockPos> getNexusLocations() {
        return Collections.unmodifiableSet(nexusLocations);
    }

    // NBT Serialization

    @Override
    public CompoundTag save(CompoundTag tag) {
        // Save player data
        ListTag playerList = new ListTag();
        for (PlayerBehaviorData data : playerData.values()) {
            playerList.add(data.serializeNBT());
        }
        tag.put("PlayerData", playerList);

        // Save nexus locations
        ListTag nexusList = new ListTag();
        for (BlockPos pos : nexusLocations) {
            CompoundTag posTag = new CompoundTag();
            posTag.putInt("x", pos.getX());
            posTag.putInt("y", pos.getY());
            posTag.putInt("z", pos.getZ());
            nexusList.add(posTag);
        }
        tag.put("Nexuses", nexusList);

        // Save stats
        tag.putInt("TotalScouts", totalScouts);
        tag.putInt("TotalInfected", totalInfectedMobs);
        tag.putLong("LastUpdate", lastUpdate);

        return tag;
    }

    public static ParasiteHiveMind load(CompoundTag tag) {
        ParasiteHiveMind hiveMind = new ParasiteHiveMind();

        // Load player data
        if (tag.contains("PlayerData")) {
            ListTag playerList = tag.getList("PlayerData", Tag.TAG_COMPOUND);
            for (Tag playerTag : playerList) {
                PlayerBehaviorData data = PlayerBehaviorData.deserializeNBT((CompoundTag) playerTag);
                hiveMind.playerData.put(data.getPlayerId(), data);
            }
        }

        // Load nexus locations
        if (tag.contains("Nexuses")) {
            ListTag nexusList = tag.getList("Nexuses", Tag.TAG_COMPOUND);
            for (Tag nexusTag : nexusList) {
                CompoundTag posTag = (CompoundTag) nexusTag;
                BlockPos pos = new BlockPos(
                    posTag.getInt("x"),
                    posTag.getInt("y"),
                    posTag.getInt("z")
                );
                hiveMind.nexusLocations.add(pos);
            }
        }

        // Load stats
        hiveMind.totalScouts = tag.getInt("TotalScouts");
        hiveMind.totalInfectedMobs = tag.getInt("TotalInfected");
        hiveMind.lastUpdate = tag.getLong("LastUpdate");

        return hiveMind;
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
