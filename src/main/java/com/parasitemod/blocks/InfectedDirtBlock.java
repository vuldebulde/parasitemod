package com.parasitemod.blocks;

import com.parasitemod.atmosphere.WorldInfectionTracker;
import com.parasitemod.sounds.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Infected variant of dirt block
 * Spreads infection to adjacent blocks
 * Part of Phase 4 world corruption
 */
public class InfectedDirtBlock extends Block {

    // Configuration
    private static final int SPREAD_CHANCE = 100;  // 1% chance per tick
    private static final int SPREAD_RADIUS = 1;    // Only adjacent blocks

    public InfectedDirtBlock() {
        super(BlockBehaviour.Properties.of()
            .strength(0.5f)  // Same as dirt
            .sound(SoundType.GRAVEL)  // Slightly different sound
            .randomTicks()  // Enable random tick for spreading
        );
    }

    /**
     * Random tick for spreading infection
     */
    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);

        // Check if should spread this tick
        if (random.nextInt(SPREAD_CHANCE) != 0) {
            return;
        }

        // Try to spread to adjacent block
        trySpreadInfection(level, pos, random);

        // Spawn occasional particles
        if (random.nextDouble() < 0.1) {
            spawnInfectionParticles(level, pos);
        }
    }

    /**
     * Try to spread infection to adjacent blocks
     */
    private void trySpreadInfection(ServerLevel level, BlockPos pos, RandomSource random) {
        // Pick random adjacent position
        BlockPos[] adjacents = {
            pos.north(),
            pos.south(),
            pos.east(),
            pos.west(),
            pos.above(),
            pos.below()
        };

        BlockPos target = adjacents[random.nextInt(adjacents.length)];
        BlockState targetState = level.getBlockState(target);

        // Check if target can be infected
        BlockState infectedVersion = BlockInfectionHelper.getInfectedVersion(targetState);
        if (infectedVersion != null) {
            level.setBlock(target, infectedVersion, 3);

            // Increment infected block count
            WorldInfectionTracker tracker = WorldInfectionTracker.get(level);
            tracker.incrementInfectedBlocks(1);

            // Play infection sounds
            level.playSound(
                null,
                target,
                ModSounds.BLOCK_INFECT.get(),
                net.minecraft.sounds.SoundSource.BLOCKS,
                0.4f,
                0.8f + random.nextFloat() * 0.4f
            );

            level.playSound(
                null,
                target,
                ModSounds.SPORE_BURST.get(),
                net.minecraft.sounds.SoundSource.BLOCKS,
                0.5f,
                1.0f + random.nextFloat() * 0.2f
            );

            // Spawn spread particles
            spawnSpreadParticles(level, target);
        }
    }

    /**
     * Spawn infection particles above block
     */
    private void spawnInfectionParticles(ServerLevel level, BlockPos pos) {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 1.0;
        double z = pos.getZ() + 0.5;

        // Purple spore particles
        level.sendParticles(
            ParticleTypes.SPORE_BLOSSOM_AIR,
            x, y, z,
            2,
            0.3, 0.1, 0.3,
            0.01
        );
    }

    /**
     * Spawn particles when infection spreads
     */
    private void spawnSpreadParticles(ServerLevel level, BlockPos pos) {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.5;
        double z = pos.getZ() + 0.5;

        // Burst of crimson spores
        level.sendParticles(
            ParticleTypes.CRIMSON_SPORE,
            x, y, z,
            10,
            0.3, 0.3, 0.3,
            0.05
        );
    }

    /**
     * Called when block is placed
     */
    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);

        if (level instanceof ServerLevel serverLevel) {
            // Increment infection counter
            WorldInfectionTracker tracker = WorldInfectionTracker.get(serverLevel);
            tracker.incrementInfectedBlocks(1);
        }
    }

    /**
     * Called when block is removed/destroyed
     */
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        super.onRemove(state, level, pos, newState, isMoving);

        if (level instanceof ServerLevel serverLevel && !state.is(newState.getBlock())) {
            // Decrement infection counter
            WorldInfectionTracker tracker = WorldInfectionTracker.get(serverLevel);
            tracker.decrementInfectedBlocks(1);
        }
    }

    /**
     * Animate particles on client side
     */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);

        // Occasional purple particles
        if (random.nextDouble() < 0.05) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + 1.0;
            double z = pos.getZ() + random.nextDouble();

            level.addParticle(
                ParticleTypes.WITCH,
                x, y, z,
                0, 0.02, 0
            );
        }
    }
}
