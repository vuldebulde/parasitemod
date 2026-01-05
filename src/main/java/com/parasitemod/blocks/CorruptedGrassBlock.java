package com.parasitemod.blocks;

import com.parasitemod.atmosphere.WorldInfectionTracker;
import com.parasitemod.core.init.ModBlocks;
import com.parasitemod.sounds.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Corrupted grass block - dead purple grass
 * Spreads faster than infected dirt
 * Kills plants above it
 */
public class CorruptedGrassBlock extends Block {

    private static final int SPREAD_CHANCE = 80;   // 1.25% - faster than dirt
    private static final int PLANT_KILL_CHANCE = 50;  // 2% chance to kill plants

    public CorruptedGrassBlock() {
        super(BlockBehaviour.Properties.of()
            .strength(0.6f)
            .sound(SoundType.GRASS)
            .randomTicks()
        );
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);

        // Convert to infected dirt if no light (like normal grass)
        if (level.getMaxLocalRawBrightness(pos.above()) < 4) {
            level.setBlock(pos, ModBlocks.INFECTED_DIRT.get().defaultBlockState(), 3);
            return;
        }

        // Try to spread infection
        if (random.nextInt(SPREAD_CHANCE) == 0) {
            trySpreadInfection(level, pos, random);
        }

        // Kill plants above
        if (random.nextInt(PLANT_KILL_CHANCE) == 0) {
            killPlantAbove(level, pos);
        }

        // Spawn particles
        if (random.nextDouble() < 0.15) {
            spawnCorruptionParticles(level, pos);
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

            // Purple burst
            level.sendParticles(
                ParticleTypes.CRIMSON_SPORE,
                target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5,
                15,
                0.3, 0.3, 0.3,
                0.05
            );
        }
    }

    /**
     * Kill plant growing above this block
     */
    private void killPlantAbove(ServerLevel level, BlockPos pos) {
        BlockPos above = pos.above();
        BlockState plantState = level.getBlockState(above);

        // Check if it's a plant
        if (plantState.getBlock() instanceof net.minecraft.world.level.block.BushBlock ||
            plantState.is(Blocks.SHORT_GRASS) ||
            plantState.is(Blocks.TALL_GRASS) ||
            plantState.is(Blocks.FERN)) {

            // Kill it
            level.setBlock(above, Blocks.AIR.defaultBlockState(), 3);

            // Play plant death sound
            level.playSound(
                null,
                above,
                ModSounds.PLANT_DEATH.get(),
                net.minecraft.sounds.SoundSource.BLOCKS,
                0.3f,
                0.8f
            );

            // Death particles
            level.sendParticles(
                ParticleTypes.SMOKE,
                above.getX() + 0.5, above.getY() + 0.3, above.getZ() + 0.5,
                5,
                0.2, 0.2, 0.2,
                0.02
            );
        }
    }

    /**
     * Spawn corruption particles
     */
    private void spawnCorruptionParticles(ServerLevel level, BlockPos pos) {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 1.0;
        double z = pos.getZ() + 0.5;

        // Purple witch particles
        level.sendParticles(
            ParticleTypes.WITCH,
            x, y, z,
            1,
            0.3, 0.1, 0.3,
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

        // More frequent particles than dirt
        if (random.nextDouble() < 0.08) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + 1.0;
            double z = pos.getZ() + random.nextDouble();

            level.addParticle(
                ParticleTypes.WITCH,
                x, y, z,
                0, 0.03, 0
            );
        }
    }
}
