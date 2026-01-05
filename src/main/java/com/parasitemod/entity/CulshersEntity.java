package com.parasitemod.entity;

import com.parasitemod.infection.MutationTier;
import com.parasitemod.sounds.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Culshers - Flying Elite
 *
 * Aerial attacker that dive-bombs targets
 */
public class CulshersEntity extends FlyingMob {

    private static final EntityDataAccessor<Integer> MUTATION_TIER =
        SynchedEntityData.defineId(CulshersEntity.class, EntityDataSerializers.INT);

    public CulshersEntity(EntityType<? extends FlyingMob> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.xpReward = 15;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return FlyingMob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 40.0D)
            .add(Attributes.FLYING_SPEED, 0.4D)
            .add(Attributes.MOVEMENT_SPEED, 0.2D)
            .add(Attributes.ATTACK_DAMAGE, 12.0D)
            .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        navigation.setCanPassDoors(true);
        return navigation;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new DiveBombGoal());
        this.goalSelector.addGoal(2, new CircleAroundTargetGoal());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MUTATION_TIER, 3);
    }

    private class DiveBombGoal extends Goal {
        private int cooldown = 0;

        public DiveBombGoal() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (cooldown > 0) {
                cooldown--;
                return false;
            }
            Player target = level().getNearestPlayer(CulshersEntity.this, 20.0);
            return target != null && target.getY() < getY() - 5;
        }

        @Override
        public void start() {
            Player target = level().getNearestPlayer(CulshersEntity.this, 20.0);
            if (target != null) {
                Vec3 direction = target.position().subtract(position()).normalize();
                setDeltaMovement(direction.scale(1.5));
                cooldown = 100;
            }
        }
    }

    private class CircleAroundTargetGoal extends Goal {
        public CircleAroundTargetGoal() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return level().getNearestPlayer(CulshersEntity.this, 32.0) != null;
        }

        @Override
        public void tick() {
            Player target = level().getNearestPlayer(CulshersEntity.this, 32.0);
            if (target == null) return;

            double dx = target.getX() - getX();
            double dz = target.getZ() - getZ();
            double angle = Math.atan2(dz, dx);
            double circleX = target.getX() + Math.cos(angle + Math.PI / 2) * 8.0;
            double circleZ = target.getZ() + Math.sin(angle + Math.PI / 2) * 8.0;
            double targetY = target.getY() + 10.0;

            getMoveControl().setWantedPosition(circleX, targetY, circleZ, 1.0);
        }
    }

    public MutationTier getMutationTier() {
        return MutationTier.values()[entityData.get(MUTATION_TIER)];
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("MutationTier", getMutationTier().ordinal());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PHANTOM_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.PHANTOM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PHANTOM_DEATH;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, net.minecraft.world.level.block.state.BlockState state, BlockPos pos) {
        // No fall damage
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }
}
