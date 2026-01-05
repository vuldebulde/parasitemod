package com.parasitemod.blocks;

import com.parasitemod.atmosphere.WorldInfectionTracker;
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
 * Parasitic stone - infected stone with veiny texture
 * Slowest spreading but most durable
 * Harder to mine than normal stone
 */
public class ParasiticStoneBlock extends Block {

    private static final int SPREAD_CHANCE = 150;  // 0.67% - slowest spread

    public ParasiticStoneBlock() {
        super(BlockBehaviour.Properties.of()
            .strength(2.0f, 6.0f)  // Slightly harder than stone
            .sound(SoundType.STONE)
            .requiresCorrectToolForDrops()
            .randomTicks()
        );
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);

        // Spread infection (slower than dirt/grass)
        if (random.nextInt(SPREAD_CHANCE) == 0) {
            trySpreadInfection(level, pos, random);
        }

        // Rare particles
        if (random.nextDouble() < 0.03) {
            spawnStoneParticles(level, pos);
        }
    }

    /**
     * Spread infection to adjacent blocks
     */
    private void trySpreadInfection(ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos[] adjacents = {
            pos.north(), pos.south(), pos.east(), pos.west(),
            pos.above(), pos.below()
        };

        BlockPos target = adjacents[random.nextInt(adjacents.length)];
        BlockState targetState = level.getBlockState(target);

        BlockState infectedVersion = BlockInfectionHelper.getInfectedVersion(targetState);
        if (infectedVersion != null) {
            level.setBlock(target, infectedVersion, 3);

            WorldInfectionTracker tracker = WorldInfectionTracker.get(level);
            tracker.incrementInfectedBlocks(1);

            // Dark crimson burst
            level.sendParticles(
                ParticleTypes.CRIMSON_SPORE,
                target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5,
                8,
                0.2, 0.2, 0.2,
                0.03
            );
        }
    }

    /**
     * Spawn stone-specific particles
     */
    private void spawnStoneParticles(ServerLevel level, BlockPos pos) {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.5;
        double z = pos.getZ() + 0.5;

        // Dark smoke (like stone is decaying)
        level.sendParticles(
            ParticleTypes.LARGE_SMOKE,
            x, y, z,
            1,
            0.2, 0.2, 0.2,
            0.01
        );
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (level instanceof ServerLevel serverLevel) {
            WorldInfectionTracker.get(serverLevel).incrementInfectedBlocks(1);
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        super.onRemove(state, level, pos, newState, isMoving);
        if (level instanceof ServerLevel serverLevel && !state.is(newState.getBlock())) {
            WorldInfectionTracker.get(serverLevel).decrementInfectedBlocks(1);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);

        // Very occasional dark particles
        if (random.nextDouble() < 0.02) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + random.nextDouble();
            double z = pos.getZ() + random.nextDouble();

            level.addParticle(
                ParticleTypes.SMOKE,
                x, y, z,
                0, 0.01, 0
            );
        }
    }
}
