package com.parasitemod.entity;

import com.parasitemod.infection.InfectionHelper;
import com.parasitemod.infection.InfectionSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class SporeCloudEntity extends Entity {

    private static final EntityDataAccessor<Float> DATA_RADIUS =
            SynchedEntityData.defineId(SporeCloudEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_DURATION =
            SynchedEntityData.defineId(SporeCloudEntity.class, EntityDataSerializers.INT);

    private static final float DEFAULT_RADIUS = 3.0F;
    private static final int DEFAULT_DURATION = 600; // 30 seconds

    public SporeCloudEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_RADIUS, DEFAULT_RADIUS);
        builder.define(DATA_DURATION, DEFAULT_DURATION);
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide()) {
            // Decrease duration
            int duration = this.getDuration();
            if (duration > 0) {
                this.setDuration(duration - 1);
            } else {
                // Remove when duration expires
                this.discard();
                return;
            }

            // Infect nearby entities every 10 ticks
            if (this.tickCount % 10 == 0) {
                infectNearbyEntities();
            }

            // Slowly expand radius over time
            if (this.tickCount % 20 == 0 && this.getRadius() < 5.0F) {
                this.setRadius(this.getRadius() + 0.1F);
            }
        } else {
            // Spawn particles on client
            spawnParticles();
        }
    }

    private void infectNearbyEntities() {
        float radius = this.getRadius();
        AABB searchBox = this.getBoundingBox().inflate(radius);

        List<LivingEntity> nearbyEntities = this.level().getEntitiesOfClass(
                LivingEntity.class,
                searchBox
        );

        for (LivingEntity entity : nearbyEntities) {
            if (entity.distanceTo(this) <= radius) {
                // 5% chance per tick to infect
                if (this.random.nextFloat() < 0.05f) {
                    InfectionHelper.infectEntity(entity, InfectionSource.SPORE_CLOUD);
                }
            }
        }
    }

    private void spawnParticles() {
        float radius = this.getRadius();

        for (int i = 0; i < 3; i++) {
            double offsetX = (this.random.nextDouble() - 0.5) * radius * 2;
            double offsetY = (this.random.nextDouble() - 0.5) * radius * 2;
            double offsetZ = (this.random.nextDouble() - 0.5) * radius * 2;

            this.level().addParticle(
                    ParticleTypes.SPORE_BLOSSOM_AIR,
                    this.getX() + offsetX,
                    this.getY() + offsetY,
                    this.getZ() + offsetZ,
                    0.0, 0.0, 0.0
            );
        }
    }

    public float getRadius() {
        return this.entityData.get(DATA_RADIUS);
    }

    public void setRadius(float radius) {
        this.entityData.set(DATA_RADIUS, radius);
    }

    public int getDuration() {
        return this.entityData.get(DATA_DURATION);
    }

    public void setDuration(int duration) {
        this.entityData.set(DATA_DURATION, duration);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("Radius")) {
            this.setRadius(tag.getFloat("Radius"));
        }
        if (tag.contains("Duration")) {
            this.setDuration(tag.getInt("Duration"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Radius", this.getRadius());
        tag.putInt("Duration", this.getDuration());
    }

    @Override
    protected AABB makeBoundingBox() {
        float radius = this.getRadius();
        return new AABB(
                this.getX() - radius,
                this.getY() - 0.5,
                this.getZ() - radius,
                this.getX() + radius,
                this.getY() + 0.5,
                this.getZ() + radius
        );
    }

    @Override
    public void refreshDimensions() {
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        super.refreshDimensions();
        this.setPos(x, y, z);
    }
}
