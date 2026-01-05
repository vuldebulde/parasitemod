package com.parasitemod.entity;

import com.parasitemod.infection.MutationTier;
import com.parasitemod.sounds.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Sound Hunter - Blind predator that hunts by sound
 *
 * Features:
 * - Blind but has extreme hearing
 * - Detects movement, mining, combat sounds
 * - Very fast when tracking sound
 * - Vulnerable when player is silent/sneaking
 * - Perfect for stealth gameplay
 */
public class SoundHunterEntity extends Monster {

    private static final EntityDataAccessor<Integer> MUTATION_TIER =
        SynchedEntityData.defineId(SoundHunterEntity.class, EntityDataSerializers.INT);

    private int soundCooldown = 0;
    private double lastSoundX = 0;
    private double lastSoundZ = 0;

    public SoundHunterEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 12;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 50.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.35D) // Very fast
            .add(Attributes.ATTACK_DAMAGE, 10.0D)
            .add(Attributes.FOLLOW_RANGE, 48.0D); // Long hearing range
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D, false));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
            player -> !player.isCrouching() && player.walkDist > player.walkDistO));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MUTATION_TIER, 3);
    }

    @Override
    public void tick() {
        super.tick();

        if (!level().isClientSide && soundCooldown > 0) {
            soundCooldown--;
        }

        // Hunt by sound
        if (!level().isClientSide && getTarget() == null && soundCooldown <= 0) {
            detectNearbySound();
        }
    }

    private void detectNearbySound() {
        Player nearest = level().getNearestPlayer(this, 48.0);
        if (nearest == null) return;

        double detectionRange = 0;

        // Calculate detection based on player activity
        if (nearest.isSprinting()) {
            detectionRange = 40.0; // Very loud
        } else if (nearest.isInWater()) {
            detectionRange = 30.0; // Splashing
        } else if (nearest.walkDist > nearest.walkDistO && !nearest.isCrouching()) {
            detectionRange = 25.0; // Walking
        } else if (nearest.isCrouching()) {
            detectionRange = 0; // SILENT - can't detect!
        } else if (!nearest.onGround()) {
            detectionRange = 20.0; // Jumping/falling
        }

        double distance = distanceTo(nearest);
        if (distance <= detectionRange) {
            setTarget(nearest);
            lastSoundX = nearest.getX();
            lastSoundZ = nearest.getZ();
            soundCooldown = 20;

            // Play detection sound
            playSound(ModSounds.AMBIENT_HORROR.get(), 0.8F, 1.5F);
        }
    }

    public MutationTier getMutationTier() {
        return MutationTier.values()[entityData.get(MUTATION_TIER)];
    }

    public void setMutationTier(MutationTier tier) {
        entityData.set(MUTATION_TIER, tier.ordinal());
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
        return SoundEvents.WARDEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.WARDEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WARDEN_DEATH;
    }
}
