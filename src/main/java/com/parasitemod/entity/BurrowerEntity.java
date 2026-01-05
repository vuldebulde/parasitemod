package com.parasitemod.entity;

import com.parasitemod.entity.ai.*;
import com.parasitemod.infection.InfectionHelper;
import com.parasitemod.infection.MutationTier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Burrower - Underground predator that tunnels through terrain
 *
 * Features:
 * - Digs through dirt, gravel, sand, stone
 * - Leaves 1x1 tunnel trail (air blocks)
 * - Detects player vibrations (walking, mining)
 * - Ambush attacks from below
 * - Heals while underground
 * - Escapes underground when low HP
 *
 * Tiers:
 * - Tier 2: Health 40, Damage 8, Speed 0.25
 * - Tier 3: Health 60, Damage 12, Speed 0.28
 * - Tier 4: Health 80, Damage 16, Speed 0.30
 */
public class BurrowerEntity extends Monster {

    // Data trackers
    private static final EntityDataAccessor<Boolean> BURROWED =
        SynchedEntityData.defineId(BurrowerEntity.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Integer> MUTATION_TIER =
        SynchedEntityData.defineId(BurrowerEntity.class, EntityDataSerializers.INT);

    // Burrowing state
    private boolean isBurrowing = false;
    private int ticksSinceSurface = 0;
    private int healCooldown = 0;
    private BlockPos targetDigPos = null;

    // Vibration detection
    private BlockPos lastVibrationPos = null;
    private int vibrationAge = 0;

    // Constants
    private static final int HEAL_RATE = 20; // Heal every second when underground
    private static final int VIBRATION_RANGE = 30;
    private static final int TUNNEL_SPEED = 5; // Ticks per block
    private static final double EMERGENCE_DISTANCE = 3.0;

    public BurrowerEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 40.0D) // Base Tier 2
            .add(Attributes.MOVEMENT_SPEED, 0.25D)
            .add(Attributes.ATTACK_DAMAGE, 8.0D)
            .add(Attributes.FOLLOW_RANGE, 32.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.3D);
    }

    @Override
    protected void registerGoals() {
        // Burrowing AI
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new BurrowWhenHurtGoal(this, 0.5)); // Escape at 50% HP
        this.goalSelector.addGoal(2, new AmbushPlayerGoal(this));
        this.goalSelector.addGoal(3, new TunnelTowardsTargetGoal(this));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(5, new DetectVibrationGoal(this));
        this.goalSelector.addGoal(6, new RandomBurrowGoal(this));
        this.goalSelector.addGoal(7, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));

        // Targeting
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BURROWED, false);
        builder.define(MUTATION_TIER, 2); // Start at Tier 2
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide) {
            // Update burrowed state
            updateBurrowedState();

            // Heal when underground
            if (isBurrowed() && healCooldown <= 0) {
                heal(1.0F);
                healCooldown = HEAL_RATE;
            }
            healCooldown--;

            // Age vibrations
            if (vibrationAge > 0) {
                vibrationAge--;
                if (vibrationAge <= 0) {
                    lastVibrationPos = null;
                }
            }

            // Spawn particles when burrowing
            if (isBurrowing) {
                spawnBurrowingParticles();
            }
        }
    }

    /**
     * Update whether entity is considered underground
     */
    private void updateBurrowedState() {
        boolean wasUnderground = isBurrowed();

        // Check if surrounded by blocks
        BlockPos pos = blockPosition();
        boolean underground = !level().getBlockState(pos).isAir() ||
                             !level().getBlockState(pos.above()).isAir();

        setBurrowed(underground);

        // Sound when emerging/submerging
        if (wasUnderground && !underground) {
            playSound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.0F, 0.8F);
        } else if (!wasUnderground && underground) {
            playSound(SoundEvents.GRAVEL_BREAK, 1.0F, 0.7F);
        }
    }

    /**
     * Spawn dirt/stone particles while burrowing
     */
    private void spawnBurrowingParticles() {
        if (!(level() instanceof ServerLevel serverLevel)) return;

        BlockPos pos = blockPosition();
        BlockState blockState = level().getBlockState(pos);

        if (!blockState.isAir()) {
            serverLevel.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, blockState),
                getX(), getY() + 0.5, getZ(),
                10,
                0.3, 0.3, 0.3,
                0.1
            );
        }
    }

    /**
     * Dig through a block (called by AI goals)
     * Returns true if successfully dug
     */
    public boolean digBlock(BlockPos pos) {
        if (level().isClientSide) return false;

        BlockState state = level().getBlockState(pos);

        // Check if can dig this block
        if (!canDigThroughBlock(state)) {
            return false;
        }

        // Break the block (create tunnel)
        level().setBlock(pos, Blocks.AIR.defaultBlockState(), 3);

        // Spawn break particles
        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, state),
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                20,
                0.4, 0.4, 0.4,
                0.15
            );
        }

        // Play digging sound
        playSound(SoundEvents.GRAVEL_HIT, 1.0F, 0.8F);

        isBurrowing = true;
        return true;
    }

    /**
     * Check if burrower can dig through this block type
     */
    public boolean canDigThroughBlock(BlockState state) {
        Block block = state.getBlock();

        // Easy blocks (instant)
        if (block == Blocks.DIRT || block == Blocks.COARSE_DIRT ||
            block == Blocks.GRASS_BLOCK || block == Blocks.SAND ||
            block == Blocks.GRAVEL || block == Blocks.CLAY) {
            return true;
        }

        // Medium blocks (can dig but slower)
        if (block == Blocks.STONE || block == Blocks.COBBLESTONE ||
            block == Blocks.DEEPSLATE || block == Blocks.ANDESITE ||
            block == Blocks.DIORITE || block == Blocks.GRANITE) {
            return getMutationTier().ordinal() >= 3; // Tier 3+ can dig stone
        }

        // Cannot dig through (stops burrower)
        // Obsidian, bedrock, water, lava, etc.
        return false;
    }

    /**
     * Detect vibrations from player movement
     */
    public void detectVibration(BlockPos pos, Player player) {
        double distance = distanceToSqr(pos.getX(), pos.getY(), pos.getZ());

        if (distance < VIBRATION_RANGE * VIBRATION_RANGE) {
            lastVibrationPos = pos.immutable();
            vibrationAge = 100; // 5 seconds

            // Set as target if close enough
            if (getTarget() == null) {
                setTarget(player);
            }
        }
    }

    /**
     * Get last detected vibration position
     */
    public BlockPos getLastVibrationPos() {
        return lastVibrationPos;
    }

    /**
     * Check if has recent vibration to track
     */
    public boolean hasRecentVibration() {
        return lastVibrationPos != null && vibrationAge > 0;
    }

    /**
     * Ambush attack - emerge beneath player
     */
    public boolean attemptAmbush(Player player) {
        if (!isBurrowed()) return false;

        double distanceToPlayer = distanceTo(player);

        if (distanceToPlayer < EMERGENCE_DISTANCE) {
            // Emerge!
            BlockPos abovePos = blockPosition().above();
            if (level().getBlockState(abovePos).isAir()) {
                teleportTo(abovePos.getX() + 0.5, abovePos.getY(), abovePos.getZ() + 0.5);
                setBurrowed(false);

                // Play emergence sound
                playSound(SoundEvents.RAVAGER_ROAR, 1.0F, 1.2F);

                // Spawn burst particles
                if (level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(
                        ParticleTypes.EXPLOSION,
                        getX(), getY(), getZ(),
                        5,
                        0.5, 0.1, 0.5,
                        0.1
                    );
                }

                // Immediate attack
                doHurtTarget(player);
                return true;
            }
        }

        return false;
    }

    /**
     * Burrow underground (called by AI)
     */
    public void burrowUnderground() {
        BlockPos belowPos = blockPosition().below();
        BlockState belowState = level().getBlockState(belowPos);

        if (canDigThroughBlock(belowState)) {
            digBlock(belowPos);
            teleportTo(belowPos.getX() + 0.5, belowPos.getY(), belowPos.getZ() + 0.5);
            setBurrowed(true);
        }
    }

    // Getters and setters

    public boolean isBurrowed() {
        return entityData.get(BURROWED);
    }

    public void setBurrowed(boolean burrowed) {
        entityData.set(BURROWED, burrowed);
    }

    public MutationTier getMutationTier() {
        int tier = entityData.get(MUTATION_TIER);
        return MutationTier.values()[Math.min(tier, MutationTier.values().length - 1)];
    }

    public void setMutationTier(MutationTier tier) {
        entityData.set(MUTATION_TIER, tier.ordinal());
        updateAttributesForTier(tier);
    }

    /**
     * Update stats based on mutation tier
     */
    private void updateAttributesForTier(MutationTier tier) {
        switch (tier) {
            case INFECTED -> { // Tier 2
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(40.0D);
                getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(8.0D);
                getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.25D);
            }
            case MUTATING -> { // Tier 3
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(60.0D);
                getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(12.0D);
                getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.28D);
            }
            case TRANSFORMED -> { // Tier 4
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(80.0D);
                getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(16.0D);
                getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.30D);
            }
        }

        // Heal to new max HP
        setHealth(getMaxHealth());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Burrowed", isBurrowed());
        tag.putInt("MutationTier", getMutationTier().ordinal());
        tag.putInt("VibrationAge", vibrationAge);

        if (lastVibrationPos != null) {
            tag.putInt("VibX", lastVibrationPos.getX());
            tag.putInt("VibY", lastVibrationPos.getY());
            tag.putInt("VibZ", lastVibrationPos.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setBurrowed(tag.getBoolean("Burrowed"));

        int tier = tag.getInt("MutationTier");
        if (tier > 0 && tier < MutationTier.values().length) {
            setMutationTier(MutationTier.values()[tier]);
        }

        vibrationAge = tag.getInt("VibrationAge");

        if (tag.contains("VibX")) {
            lastVibrationPos = new BlockPos(
                tag.getInt("VibX"),
                tag.getInt("VibY"),
                tag.getInt("VibZ")
            );
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        // TODO: Add custom drops (burrower scales, drill parts, etc.)
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true; // Can "breathe" while underground
    }

    @Override
    public boolean isPushedByFluid() {
        return false; // Water doesn't push burrower
    }
}
