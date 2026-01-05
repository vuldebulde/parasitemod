package com.parasitemod.atmosphere;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.WallTorchBlock;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Handles torch flickering and extinguishing logic
 * Part of Phase 0 environmental corruption effects
 */
public class TorchFlickerHandler {
    private static final Random RANDOM = new Random();

    // Configuration
    private static final double BASE_FLICKER_CHANCE = 0.01;  // 1% base chance per check
    private static final int TORCH_SEARCH_RADIUS = 32;       // Blocks around players
    private static final int MAX_TORCHES_PER_TICK = 5;       // Limit torch updates per tick

    /**
     * Main tick method - find and flicker torches
     */
    public static void tick(ServerLevel level, InfectionPhase phase, long currentTime) {
        if (phase == InfectionPhase.CLEAN) {
            return; // No flickering when clean
        }

        TorchFlickerTracker tracker = TorchFlickerTracker.get(level);

        // Cleanup old entries every 10 seconds
        if (currentTime % 200 == 0) {
            tracker.cleanup(currentTime);
        }

        // Relight torches that should be relit
        relightTorches(level, tracker, currentTime);

        // Try to extinguish new torches
        if (phase.shouldTriggerEffect()) {
            extinguishRandomTorches(level, tracker, phase, currentTime);
        }
    }

    /**
     * Find and extinguish random torches
     */
    private static void extinguishRandomTorches(ServerLevel level, TorchFlickerTracker tracker,
                                                InfectionPhase phase, long currentTime) {
        // Find all torches near players
        List<BlockPos> torches = findNearbyTorches(level);

        if (torches.isEmpty()) {
            return;
        }

        // Calculate flicker chance based on phase
        double flickerChance = BASE_FLICKER_CHANCE * phase.getEffectProbability();

        int flickered = 0;
        for (BlockPos torchPos : torches) {
            if (flickered >= MAX_TORCHES_PER_TICK) {
                break; // Don't process too many at once
            }

            // Skip if already extinguished
            if (tracker.isExtinguished(torchPos)) {
                continue;
            }

            // Random chance to flicker this torch
            if (RANDOM.nextDouble() < flickerChance) {
                extinguishTorch(level, tracker, torchPos, currentTime);
                flickered++;
            }
        }
    }

    /**
     * Extinguish a single torch
     */
    private static void extinguishTorch(ServerLevel level, TorchFlickerTracker tracker,
                                       BlockPos pos, long currentTime) {
        BlockState state = level.getBlockState(pos);

        if (!isTorch(state)) {
            return;
        }

        // Spawn smoke particles before extinguishing
        spawnExtinguishParticles(level, pos);

        // Replace torch with air
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);

        // Track for relighting
        tracker.extinguishTorch(pos, currentTime);

        // Debug message
        if (RANDOM.nextDouble() < 0.1) { // 10% chance to log
            System.out.println("[TorchFlicker] Extinguished torch at " + pos);
        }
    }

    /**
     * Relight torches that should be relit
     */
    private static void relightTorches(ServerLevel level, TorchFlickerTracker tracker, long currentTime) {
        List<BlockPos> toRelight = new ArrayList<>();

        // Find torches ready to relight
        // Note: We can't modify the map while iterating, so collect positions first
        for (BlockPos pos : new ArrayList<>(tracker.flickeringTorches.keySet())) {
            if (tracker.shouldRelight(pos, currentTime)) {
                toRelight.add(pos);
            } else {
                // Spawn flicker particles while waiting to relight
                int timeLeft = tracker.getTimeUntilRelight(pos, currentTime);
                if (timeLeft > 0 && timeLeft < 40 && RANDOM.nextDouble() < 0.3) {
                    spawnFlickerParticles(level, pos);
                }
            }
        }

        // Relight collected torches
        for (BlockPos pos : toRelight) {
            relightTorch(level, tracker, pos);
        }
    }

    /**
     * Relight a single torch
     */
    private static void relightTorch(ServerLevel level, TorchFlickerTracker tracker, BlockPos pos) {
        // Check if position is still air
        BlockState currentState = level.getBlockState(pos);
        if (!currentState.isAir()) {
            // Something else was placed here, don't relight
            tracker.removeTorch(pos);
            return;
        }

        // Check if wall torch or standing torch by looking at surrounding blocks
        BlockState torchState = determineTorchType(level, pos);

        if (torchState != null) {
            // Spawn relight particles
            spawnRelightParticles(level, pos);

            // Place torch
            level.setBlock(pos, torchState, 3);

            // Remove from tracking
            tracker.removeTorch(pos);

            // Debug message
            if (RANDOM.nextDouble() < 0.1) {
                System.out.println("[TorchFlicker] Relit torch at " + pos);
            }
        } else {
            // Can't place torch here anymore, remove from tracking
            tracker.removeTorch(pos);
        }
    }

    /**
     * Determine whether to place standing or wall torch
     */
    private static BlockState determineTorchType(ServerLevel level, BlockPos pos) {
        // Check if there's a block below (standing torch)
        if (level.getBlockState(pos.below()).isSolidRender(level, pos.below())) {
            return Blocks.TORCH.defaultBlockState();
        }

        // Check cardinal directions for wall torch
        BlockPos[] neighbors = {
            pos.north(),
            pos.south(),
            pos.east(),
            pos.west()
        };

        for (BlockPos neighbor : neighbors) {
            if (level.getBlockState(neighbor).isSolidRender(level, neighbor)) {
                // Found a wall - use wall torch
                return Blocks.WALL_TORCH.defaultBlockState();
            }
        }

        // Can't place torch
        return null;
    }

    /**
     * Find all torches near players
     */
    private static List<BlockPos> findNearbyTorches(ServerLevel level) {
        List<BlockPos> torches = new ArrayList<>();

        level.players().forEach(player -> {
            BlockPos playerPos = player.blockPosition();

            // Search in radius around player
            for (int x = -TORCH_SEARCH_RADIUS; x <= TORCH_SEARCH_RADIUS; x += 4) {
                for (int y = -16; y <= 16; y += 4) {
                    for (int z = -TORCH_SEARCH_RADIUS; z <= TORCH_SEARCH_RADIUS; z += 4) {
                        BlockPos checkPos = playerPos.offset(x, y, z);
                        BlockState state = level.getBlockState(checkPos);

                        if (isTorch(state)) {
                            torches.add(checkPos.immutable());
                        }
                    }
                }
            }
        });

        return torches;
    }

    /**
     * Check if block is a torch
     */
    private static boolean isTorch(BlockState state) {
        Block block = state.getBlock();
        return block instanceof TorchBlock || block instanceof WallTorchBlock;
    }

    /**
     * Spawn particles when torch extinguishes
     */
    private static void spawnExtinguishParticles(ServerLevel level, BlockPos pos) {
        // Large smoke puff
        for (int i = 0; i < 10; i++) {
            double xOffset = (RANDOM.nextDouble() - 0.5) * 0.3;
            double yOffset = RANDOM.nextDouble() * 0.3;
            double zOffset = (RANDOM.nextDouble() - 0.5) * 0.3;

            level.sendParticles(
                ParticleTypes.LARGE_SMOKE,
                pos.getX() + 0.5 + xOffset,
                pos.getY() + 0.3 + yOffset,
                pos.getZ() + 0.5 + zOffset,
                1,
                0, 0.05, 0,
                0.02
            );
        }

        // Small flame particles (dying flame)
        for (int i = 0; i < 3; i++) {
            level.sendParticles(
                ParticleTypes.FLAME,
                pos.getX() + 0.5,
                pos.getY() + 0.3,
                pos.getZ() + 0.5,
                1,
                0, 0, 0,
                0
            );
        }
    }

    /**
     * Spawn particles when torch is flickering (about to relight)
     */
    private static void spawnFlickerParticles(ServerLevel level, BlockPos pos) {
        // Occasional flame sparks
        if (RANDOM.nextDouble() < 0.5) {
            level.sendParticles(
                ParticleTypes.FLAME,
                pos.getX() + 0.5,
                pos.getY() + 0.3,
                pos.getZ() + 0.5,
                1,
                (RANDOM.nextDouble() - 0.5) * 0.1,
                RANDOM.nextDouble() * 0.1,
                (RANDOM.nextDouble() - 0.5) * 0.1,
                0.01
            );
        }

        // Small smoke
        level.sendParticles(
            ParticleTypes.SMOKE,
            pos.getX() + 0.5,
            pos.getY() + 0.3,
            pos.getZ() + 0.5,
            1,
            0, 0.02, 0,
            0.01
        );
    }

    /**
     * Spawn particles when torch relights
     */
    private static void spawnRelightParticles(ServerLevel level, BlockPos pos) {
        // Burst of flames
        for (int i = 0; i < 5; i++) {
            double xOffset = (RANDOM.nextDouble() - 0.5) * 0.2;
            double yOffset = RANDOM.nextDouble() * 0.2;
            double zOffset = (RANDOM.nextDouble() - 0.5) * 0.2;

            level.sendParticles(
                ParticleTypes.FLAME,
                pos.getX() + 0.5 + xOffset,
                pos.getY() + 0.3 + yOffset,
                pos.getZ() + 0.5 + zOffset,
                1,
                0, 0.05, 0,
                0.02
            );
        }

        // Small smoke clear
        level.sendParticles(
            ParticleTypes.SMOKE,
            pos.getX() + 0.5,
            pos.getY() + 0.3,
            pos.getZ() + 0.5,
            3,
            0, 0.02, 0,
            0.01
        );
    }

    /**
     * Debug method to force flicker a torch
     */
    public static void debugFlickerTorch(ServerLevel level, BlockPos pos) {
        TorchFlickerTracker tracker = TorchFlickerTracker.get(level);
        long currentTime = level.getGameTime();

        BlockState state = level.getBlockState(pos);
        if (isTorch(state)) {
            extinguishTorch(level, tracker, pos, currentTime);
            System.out.println("[TorchFlicker] Debug: Manually extinguished torch at " + pos);
        }
    }
}
