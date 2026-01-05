package com.parasitemod.world.structure;

import com.parasitemod.core.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class BossArenaBuilder {
    private static final int ARENA_RADIUS = 20;
    private static final int ARENA_HEIGHT = 10;
    private static final int PILLAR_HEIGHT = 8;

    /**
     * Builds an epic boss arena at the specified location
     * @param level The server level
     * @param center The center position of the arena
     */
    public static void buildArena(ServerLevel level, BlockPos center) {
        // Clear the area first
        clearArea(level, center);

        // Build the floor
        buildFloor(level, center);

        // Build the walls
        buildWalls(level, center);

        // Build pillars
        buildPillars(level, center);

        // Build central boss platform
        buildCentralPlatform(level, center);

        // Add decorative elements
        addDecoration(level, center);

        // Create entrance
        createEntrance(level, center);
    }

    private static void clearArea(ServerLevel level, BlockPos center) {
        for (int x = -ARENA_RADIUS - 5; x <= ARENA_RADIUS + 5; x++) {
            for (int z = -ARENA_RADIUS - 5; z <= ARENA_RADIUS + 5; z++) {
                for (int y = 0; y <= ARENA_HEIGHT + 5; y++) {
                    BlockPos pos = center.offset(x, y, z);
                    if (isInCircle(x, z, ARENA_RADIUS + 5)) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
    }

    private static void buildFloor(ServerLevel level, BlockPos center) {
        BlockState parasitticStone = ModBlocks.PARASITIC_STONE.get().defaultBlockState();
        BlockState infectedDirt = ModBlocks.INFECTED_DIRT.get().defaultBlockState();

        for (int x = -ARENA_RADIUS; x <= ARENA_RADIUS; x++) {
            for (int z = -ARENA_RADIUS; z <= ARENA_RADIUS; z++) {
                if (isInCircle(x, z, ARENA_RADIUS)) {
                    BlockPos pos = center.offset(x, -1, z);

                    // Create a pattern with parasitic stone and infected dirt
                    if ((x + z) % 3 == 0) {
                        level.setBlock(pos, infectedDirt, 3);
                    } else {
                        level.setBlock(pos, parasitticStone, 3);
                    }

                    // Add base layer
                    level.setBlock(pos.below(), parasitticStone, 3);
                    level.setBlock(pos.below(2), parasitticStone, 3);
                }
            }
        }
    }

    private static void buildWalls(ServerLevel level, BlockPos center) {
        BlockState parasitticStone = ModBlocks.PARASITIC_STONE.get().defaultBlockState();
        BlockState barrier = Blocks.BARRIER.defaultBlockState();

        for (int angle = 0; angle < 360; angle += 5) {
            double radians = Math.toRadians(angle);
            int x = (int) (Math.cos(radians) * ARENA_RADIUS);
            int z = (int) (Math.sin(radians) * ARENA_RADIUS);

            for (int y = 0; y < ARENA_HEIGHT; y++) {
                BlockPos pos = center.offset(x, y, z);

                // Visible wall (parasitic stone)
                if (y < 4) {
                    level.setBlock(pos, parasitticStone, 3);
                } else {
                    // Invisible barrier above
                    level.setBlock(pos, barrier, 3);
                }
            }
        }
    }

    private static void buildPillars(ServerLevel level, BlockPos center) {
        BlockState parasitticStone = ModBlocks.PARASITIC_STONE.get().defaultBlockState();
        BlockState corruptedGrass = ModBlocks.CORRUPTED_GRASS.get().defaultBlockState();

        // Build 8 pillars around the arena
        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(i * 45);
            int x = (int) (Math.cos(angle) * (ARENA_RADIUS - 5));
            int z = (int) (Math.sin(angle) * (ARENA_RADIUS - 5));

            BlockPos pillarBase = center.offset(x, 0, z);

            // Build pillar
            for (int y = 0; y < PILLAR_HEIGHT; y++) {
                // 2x2 pillar
                for (int dx = 0; dx <= 1; dx++) {
                    for (int dz = 0; dz <= 1; dz++) {
                        BlockPos pos = pillarBase.offset(dx, y, dz);
                        level.setBlock(pos, parasitticStone, 3);
                    }
                }
            }

            // Add corrupted grass on top
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    BlockPos pos = pillarBase.offset(dx, PILLAR_HEIGHT, dz);
                    level.setBlock(pos, corruptedGrass, 3);
                }
            }
        }
    }

    private static void buildCentralPlatform(ServerLevel level, BlockPos center) {
        BlockState parasitticStone = ModBlocks.PARASITIC_STONE.get().defaultBlockState();

        // Elevated circular platform in the center (radius 5, height 3)
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                if (isInCircle(x, z, 5)) {
                    for (int y = 0; y < 3; y++) {
                        BlockPos pos = center.offset(x, y, z);
                        level.setBlock(pos, parasitticStone, 3);
                    }
                }
            }
        }
    }

    private static void addDecoration(ServerLevel level, BlockPos center) {
        BlockState glowstone = Blocks.GLOWSTONE.defaultBlockState();
        BlockState redstoneBlock = Blocks.REDSTONE_BLOCK.defaultBlockState();

        // Add glowing decoration around the arena
        for (int i = 0; i < 16; i++) {
            double angle = Math.toRadians(i * 22.5);
            int x = (int) (Math.cos(angle) * (ARENA_RADIUS - 2));
            int z = (int) (Math.sin(angle) * (ARENA_RADIUS - 2));

            BlockPos pos = center.offset(x, 0, z);
            level.setBlock(pos, glowstone, 3);

            // Add redstone blocks for ominous effect
            if (i % 2 == 0) {
                level.setBlock(pos.above(), redstoneBlock, 3);
            }
        }
    }

    private static void createEntrance(ServerLevel level, BlockPos center) {
        BlockState air = Blocks.AIR.defaultBlockState();

        // Create an entrance on the north side
        for (int x = -2; x <= 2; x++) {
            for (int y = 0; y < 4; y++) {
                BlockPos pos = center.offset(x, y, -ARENA_RADIUS);
                level.setBlock(pos, air, 3);
            }
        }

        // Add stairs leading to entrance
        BlockState parasitticStone = ModBlocks.PARASITIC_STONE.get().defaultBlockState();
        for (int z = 0; z < 5; z++) {
            for (int x = -2; x <= 2; x++) {
                BlockPos pos = center.offset(x, -1, -(ARENA_RADIUS + z + 1));
                level.setBlock(pos, parasitticStone, 3);
            }
        }
    }

    private static boolean isInCircle(int x, int z, int radius) {
        return (x * x + z * z) <= (radius * radius);
    }
}
