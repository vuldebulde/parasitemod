package com.parasitemod.entity;

import com.parasitemod.infection.MutationTier;
import com.parasitemod.sounds.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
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
 * Obliterator - Heavy siege unit
 *
 * Features:
 * - Destroys blocks to reach targets
 * - Heavily armored, slow
 * - Powerful melee attacks
 * - Ground slam AOE attack
 * - Immune to knockback
 * - Breaks through player defenses
 *
 * Tiers:
 * - Tier 3 (MUTATING): 100 HP, 15 damage
 * - Tier 4 (TRANSFORMED): 150 HP, 25 damage
 */
public class ObliteratorEntity extends Monster {

    private static final EntityDataAccessor<Integer> MUTATION_TIER =
        SynchedEntityData.defineId(ObliteratorEntity.class, EntityDataSerializers.INT);

    private int blockBreakCooldown = 0;
    private int slamCooldown = 0;
    private BlockPos targetBlock = null;

    private static final int BLOCK_BREAK_INTERVAL = 20; // Break block every second
    private static final int SLAM_COOLDOWN = 200; // Slam every 10 seconds
    private static final double SLAM_RANGE = 6.0;
    private static final float SLAM_DAMAGE = 10.0f;

    public ObliteratorEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 100.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.18D) // Very slow
            .add(Attributes.ATTACK_DAMAGE, 15.0D)
            .add(Attributes.FOLLOW_RANGE, 32.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D) // Immune to knockback
            .add(Attributes.ARMOR, 15.0D); // Heavy armor
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MUTATION_TIER, 3); // Start at Tier 3
    }

    @Override
    public void tick() {
        super.tick();

        if (!level().isClientSide) {
            if (blockBreakCooldown > 0) blockBreakCooldown--;
            if (slamCooldown > 0) slamCooldown--;

            // Break blocks in path
            if (blockBreakCooldown <= 0 && getTarget() != null) {
                breakBlocksInPath();
                blockBreakCooldown = BLOCK_BREAK_INTERVAL;
            }

            // Ground slam
            if (slamCooldown <= 0 && getTarget() != null && distanceTo(getTarget()) < SLAM_RANGE) {
                performGroundSlam();
                slamCooldown = SLAM_COOLDOWN;
            }
        }
    }

    private void breakBlocksInPath() {
        if (getNavigation().getPath() == null) return;

        BlockPos ahead = blockPosition().offset(
            (int)Math.signum(getDeltaMovement().x),
            0,
            (int)Math.signum(getDeltaMovement().z)
        );

        for (int y = 0; y <= 2; y++) {
            BlockPos checkPos = ahead.above(y);
            BlockState state = level().getBlockState(checkPos);

            if (canBreakBlock(state)) {
                level().destroyBlock(checkPos, true);
                playSound(SoundEvents.STONE_BREAK, 1.0F, 0.8F);

                if (level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(
                        ParticleTypes.EXPLOSION,
                        checkPos.getX() + 0.5, checkPos.getY() + 0.5, checkPos.getZ() + 0.5,
                        3,
                        0.2, 0.2, 0.2,
                        0.1
                    );
                }
                break;
            }
        }
    }

    private boolean canBreakBlock(BlockState state) {
        Block block = state.getBlock();

        // Cannot break indestructible blocks
        if (state.is(Blocks.BEDROCK) || state.is(Blocks.END_PORTAL_FRAME)) {
            return false;
        }

        // Can break most solid blocks
        return !state.isAir() && state.getDestroySpeed(level(), BlockPos.ZERO) >= 0;
    }

    private void performGroundSlam() {
        playSound(ModSounds.TENTACLE_ATTACK.get(), 1.5F, 0.5F);

        if (level() instanceof ServerLevel serverLevel) {
            // Particles
            serverLevel.sendParticles(
                ParticleTypes.EXPLOSION_EMITTER,
                getX(), getY(), getZ(),
                1,
                0, 0, 0,
                0
            );

            serverLevel.sendParticles(
                ParticleTypes.LARGE_SMOKE,
                getX(), getY(), getZ(),
                20,
                3.0, 0.5, 3.0,
                0.1
            );

            // Damage nearby entities
            for (LivingEntity entity : level().getEntitiesOfClass(
                LivingEntity.class,
                getBoundingBox().inflate(SLAM_RANGE)
            )) {
                if (entity != this && entity instanceof Player) {
                    entity.hurt(damageSources().mobAttack(this), SLAM_DAMAGE);
                    entity.setDeltaMovement(entity.getDeltaMovement().add(0, 0.5, 0)); // Knock up
                }
            }
        }
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        boolean success = super.doHurtTarget(target);

        if (success) {
            // Strong knockback
            if (target instanceof LivingEntity living) {
                double dx = living.getX() - getX();
                double dz = living.getZ() - getZ();
                double dist = Math.sqrt(dx * dx + dz * dz);
                living.setDeltaMovement(
                    dx / dist * 1.5,
                    0.4,
                    dz / dist * 1.5
                );
            }
        }

        return success;
    }

    public MutationTier getMutationTier() {
        int tier = entityData.get(MUTATION_TIER);
        return MutationTier.values()[Math.min(tier, MutationTier.values().length - 1)];
    }

    public void setMutationTier(MutationTier tier) {
        entityData.set(MUTATION_TIER, tier.ordinal());
        updateAttributesForTier(tier);
    }

    private void updateAttributesForTier(MutationTier tier) {
        switch (tier) {
            case MUTATING -> {
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(100.0D);
                getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(15.0D);
                getAttribute(Attributes.ARMOR).setBaseValue(15.0D);
            }
            case TRANSFORMED -> {
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(150.0D);
                getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(25.0D);
                getAttribute(Attributes.ARMOR).setBaseValue(20.0D);
            }
            default -> {
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(100.0D);
                getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(15.0D);
                getAttribute(Attributes.ARMOR).setBaseValue(15.0D);
            }
        }
        setHealth(getMaxHealth());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("MutationTier", getMutationTier().ordinal());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        int tier = tag.getInt("MutationTier");
        if (tier >= 3 && tier < MutationTier.values().length) {
            setMutationTier(MutationTier.values()[tier]);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.RAVAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }
}
