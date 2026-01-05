package com.parasitemod.hivemind;

import com.parasitemod.hivemind.commands.*;
import com.parasitemod.core.init.ModEntities;
import com.parasitemod.infection.InfectionHelper;
import com.parasitemod.infection.MutationTier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

import java.util.*;

/**
 * Executes attack plans by spawning mobs and coordinating their actions
 * Bridges the gap between strategic planning and tactical execution
 */
public class AttackExecutor {
    private final MobCoordinator coordinator;

    // Track which mobs belong to which attack plans
    private final Map<UUID, Set<UUID>> planMobs = new HashMap<>(); // Target Player ID -> Mob UUIDs

    public AttackExecutor(MobCoordinator coordinator) {
        this.coordinator = coordinator;
    }

    /**
     * Execute an attack plan by spawning mobs and issuing commands
     */
    public void executeAttackPlan(AttackPlan plan, ServerLevel level) {
        if (plan.isExecuted()) {
            return;
        }

        UUID targetPlayerId = plan.getTargetPlayer();
        BlockPos targetLocation = plan.getTargetLocation();
        List<BlockPos> blockingPositions = plan.getBlockingPositions();

        if (targetLocation == null) {
            System.err.println("[AttackExecutor] Cannot execute plan - no target location");
            return;
        }

        // Create unique group ID for this attack
        String groupId = "attack_" + targetPlayerId.toString();
        List<Mob> spawnedMobs = new ArrayList<>();

        int totalMobsToSpawn = plan.getTotalMobCount();

        System.out.println("[AttackExecutor] Executing " + plan.getStrategy().getDisplayName() +
                           " with " + totalMobsToSpawn + " mobs");

        // Phase 1: Spawn blockers at strategic blocking positions
        for (BlockPos blockPos : blockingPositions) {
            if (spawnedMobs.size() >= totalMobsToSpawn) {
                break;
            }

            Mob mob = spawnParasiticMob(level, blockPos);
            if (mob != null) {
                spawnedMobs.add(mob);

                // Command this mob to block and patrol the area
                BlockAreaCommand blockCommand = new BlockAreaCommand(blockPos, 3, level.getGameTime());
                coordinator.sendCommand(mob, blockCommand);

                System.out.println("[AttackExecutor] Spawned blocker at " + blockPos);
            }
        }

        // Phase 2: Spawn remaining attackers in a circle around target
        int remainingMobs = totalMobsToSpawn - spawnedMobs.size();
        for (int i = 0; i < remainingMobs; i++) {
            // Find spawn position 15-25 blocks away from target
            BlockPos spawnPos = findSafeSpawnPosition(level, targetLocation, 15, 25);
            if (spawnPos != null) {
                Mob mob = spawnParasiticMob(level, spawnPos);
                if (mob != null) {
                    spawnedMobs.add(mob);
                }
            }
        }

        if (spawnedMobs.isEmpty()) {
            System.err.println("[AttackExecutor] Failed to spawn any mobs for attack plan");
            return;
        }

        // Create group for coordinated commands
        coordinator.createGroup(groupId, spawnedMobs);

        // Phase 3: Rally mobs to convergence point before attack
        BlockPos rallyPoint = targetLocation.offset(
            level.random.nextInt(10) - 5,
            0,
            level.random.nextInt(10) - 5
        );

        GroupUpCommand rallyCommand = new GroupUpCommand(rallyPoint, groupId, level.getGameTime());
        coordinator.sendGroupCommand(groupId, rallyCommand, level);

        // Track mobs for this plan
        Set<UUID> mobIds = new HashSet<>();
        for (Mob mob : spawnedMobs) {
            mobIds.add(mob.getUUID());
        }
        planMobs.put(targetPlayerId, mobIds);

        // Mark plan as executed
        plan.execute();

        System.out.println("[AttackExecutor] Successfully executed plan with " + spawnedMobs.size() +
                           " mobs, rallying at " + rallyPoint);
    }

    /**
     * Update ongoing attack - transition from rally to attack phase
     */
    public void updateAttack(AttackPlan plan, ServerLevel level) {
        if (!plan.isExecuted() || plan.getCurrentPhase() == AttackPlan.AttackPhase.COMPLETED) {
            return;
        }

        UUID targetPlayerId = plan.getTargetPlayer();
        Set<UUID> mobIds = planMobs.get(targetPlayerId);

        if (mobIds == null || mobIds.isEmpty()) {
            // No mobs left - complete the attack
            plan.advancePhase();
            plan.advancePhase(); // Move to COMPLETED
            cleanupPlan(targetPlayerId);
            return;
        }

        String groupId = "attack_" + targetPlayerId.toString();
        long currentTime = level.getGameTime();
        long timeSinceCreation = currentTime - plan.getCreationTime();

        // After 2.5 minutes (rally time), switch to attack phase
        if (timeSinceCreation > 3000 && plan.getCurrentPhase() == AttackPlan.AttackPhase.EXECUTING) {
            // Send attack command to entire group
            AttackTargetCommand attackCommand = new AttackTargetCommand(targetPlayerId, currentTime);
            coordinator.sendGroupCommand(groupId, attackCommand, level);

            System.out.println("[AttackExecutor] Rally complete - sending attack command to " + mobIds.size() + " mobs");
        }

        // Attack timeout after 10 minutes
        if (timeSinceCreation > 12000) {
            System.out.println("[AttackExecutor] Attack plan timed out");
            plan.advancePhase();
            plan.advancePhase(); // Move to COMPLETED
            cleanupPlan(targetPlayerId);
        }
    }

    /**
     * Spawn a parasitic mob at the given position
     * Returns variety of infected mob types
     */
    private Mob spawnParasiticMob(ServerLevel level, BlockPos pos) {
        // 40% Parasitic Zombie (custom), 60% infected vanilla mobs
        EntityType<?> chosenType;

        if (level.random.nextFloat() < 0.4f) {
            chosenType = ModEntities.PARASITIC_ZOMBIE.get();
        } else {
            EntityType<?>[] vanillaMobs = {
                EntityType.ZOMBIE,
                EntityType.SKELETON,
                EntityType.SPIDER,
                EntityType.CAVE_SPIDER
            };
            chosenType = vanillaMobs[level.random.nextInt(vanillaMobs.length)];
        }

        try {
            Mob mob = (Mob) chosenType.create(level);
            if (mob != null) {
                mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);

                // Infect vanilla mobs to Tier 5 (Fully Parasitic)
                if (chosenType != ModEntities.PARASITIC_ZOMBIE.get()) {
                    InfectionHelper.setMutationTier(mob, MutationTier.FULLY_PARASITIC);
                }

                level.addFreshEntity(mob);
                return mob;
            }
        } catch (Exception e) {
            System.err.println("[AttackExecutor] Failed to spawn mob: " + e.getMessage());
        }

        return null;
    }

    /**
     * Find a safe position to spawn a mob within distance range from center
     * Uses circular distribution and ground-level detection
     */
    private BlockPos findSafeSpawnPosition(ServerLevel level, BlockPos center, int minDistance, int maxDistance) {
        for (int attempt = 0; attempt < 10; attempt++) {
            // Random distance within range
            int distance = minDistance + level.random.nextInt(maxDistance - minDistance);

            // Random angle for circular distribution
            double angle = level.random.nextDouble() * Math.PI * 2;

            int x = center.getX() + (int) (Math.cos(angle) * distance);
            int z = center.getZ() + (int) (Math.sin(angle) * distance);

            // Find ground level by scanning vertically
            BlockPos.MutableBlockPos checkPos = new BlockPos.MutableBlockPos(x, center.getY() + 10, z);

            for (int y = center.getY() + 10; y > center.getY() - 10; y--) {
                checkPos.setY(y);

                // Check if this is a valid spawn location (solid ground, air above)
                if (level.getBlockState(checkPos).isSolidRender(level, checkPos) &&
                    level.getBlockState(checkPos.above()).isAir() &&
                    level.getBlockState(checkPos.above(2)).isAir()) {
                    return checkPos.above();
                }
            }
        }

        // Fallback: spawn at center if no valid position found
        return center;
    }

    /**
     * Cleanup data for completed attack plan
     */
    private void cleanupPlan(UUID targetPlayerId) {
        planMobs.remove(targetPlayerId);
        System.out.println("[AttackExecutor] Cleaned up attack plan for player " + targetPlayerId);
    }

    /**
     * Cancel an attack plan and stop all associated mobs
     */
    public void cancelAttack(UUID targetPlayerId, ServerLevel level) {
        Set<UUID> mobIds = planMobs.get(targetPlayerId);
        if (mobIds == null) {
            return;
        }

        int cancelledCount = 0;
        for (UUID mobId : mobIds) {
            Mob mob = findMobById(mobId, level);
            if (mob != null) {
                coordinator.cancelCommands(mob);
                cancelledCount++;
            }
        }

        cleanupPlan(targetPlayerId);
        System.out.println("[AttackExecutor] Cancelled attack, stopped " + cancelledCount + " mobs");
    }

    /**
     * Find mob by UUID in the world
     */
    private Mob findMobById(UUID mobId, ServerLevel level) {
        for (net.minecraft.world.entity.Entity entity : level.getAllEntities()) {
            if (entity.getUUID().equals(mobId) && entity instanceof Mob mob) {
                return mob;
            }
        }
        return null;
    }

    /**
     * Get number of active attacks being executed
     */
    public int getActiveAttackCount() {
        return planMobs.size();
    }

    /**
     * Check if a specific player is currently under attack
     */
    public boolean isPlayerUnderAttack(UUID playerId) {
        return planMobs.containsKey(playerId);
    }
}
