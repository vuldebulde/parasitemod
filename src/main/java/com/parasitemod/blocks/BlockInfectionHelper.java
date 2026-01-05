package com.parasitemod.blocks;

import com.parasitemod.core.init.ModBlocks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;

/**
 * Helper class for block infection logic
 * Maps normal blocks to their infected versions
 */
public class BlockInfectionHelper {

    // Map of normal block -> infected block
    private static final Map<BlockState, BlockState> INFECTION_MAP = new HashMap<>();

    /**
     * Initialize the infection mapping
     * Call this after ModBlocks are registered
     */
    public static void initializeInfectionMap() {
        // Dirt -> Infected Dirt
        registerInfection(Blocks.DIRT.defaultBlockState(),
                         ModBlocks.INFECTED_DIRT.get().defaultBlockState());

        // Grass Block -> Corrupted Grass
        registerInfection(Blocks.GRASS_BLOCK.defaultBlockState(),
                         ModBlocks.CORRUPTED_GRASS.get().defaultBlockState());

        // Stone -> Parasitic Stone
        registerInfection(Blocks.STONE.defaultBlockState(),
                         ModBlocks.PARASITIC_STONE.get().defaultBlockState());

        // Cobblestone -> Parasitic Stone
        registerInfection(Blocks.COBBLESTONE.defaultBlockState(),
                         ModBlocks.PARASITIC_STONE.get().defaultBlockState());

        // Sand -> Infected Dirt (corrupts to dirt-like)
        registerInfection(Blocks.SAND.defaultBlockState(),
                         ModBlocks.INFECTED_DIRT.get().defaultBlockState());

        // Gravel -> Parasitic Stone (hardens)
        registerInfection(Blocks.GRAVEL.defaultBlockState(),
                         ModBlocks.PARASITIC_STONE.get().defaultBlockState());

        System.out.println("[BlockInfectionHelper] Initialized " + INFECTION_MAP.size() + " block infection mappings");
    }

    /**
     * Register a block infection mapping
     */
    private static void registerInfection(BlockState normal, BlockState infected) {
        INFECTION_MAP.put(normal, infected);
    }

    /**
     * Get the infected version of a block
     * Returns null if block cannot be infected
     */
    public static BlockState getInfectedVersion(BlockState normalBlock) {
        return INFECTION_MAP.get(normalBlock);
    }

    /**
     * Check if a block can be infected
     */
    public static boolean canBeInfected(BlockState block) {
        return INFECTION_MAP.containsKey(block);
    }

    /**
     * Check if a block is already infected
     */
    public static boolean isInfected(BlockState block) {
        return block.getBlock() instanceof InfectedDirtBlock ||
               block.getBlock() instanceof CorruptedGrassBlock ||
               block.getBlock() instanceof ParasiticStoneBlock;
    }

    /**
     * Get cure version (infected -> normal)
     * For future cure mechanics
     */
    public static BlockState getCuredVersion(BlockState infectedBlock) {
        if (infectedBlock.getBlock() instanceof InfectedDirtBlock) {
            return Blocks.DIRT.defaultBlockState();
        }
        if (infectedBlock.getBlock() instanceof CorruptedGrassBlock) {
            return Blocks.GRASS_BLOCK.defaultBlockState();
        }
        if (infectedBlock.getBlock() instanceof ParasiticStoneBlock) {
            return Blocks.STONE.defaultBlockState();
        }
        return null;
    }
}
