package com.parasitemod.entity;

import com.parasitemod.core.init.ModEntities;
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
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * Parasite Egg - Organic spawner structure
 *
 * Features:
 * - Pulsing organic egg that spawns infected mobs
 * - 3 tiers of growth (EXPOSED, INFECTED, MUTATING)
 * - Spawns more frequently and stronger mobs as it grows
 * - Can be destroyed to stop spawning
 * - Immobile, defensive structure
 *
 * Tiers:
 * - Tier 1 (EXPOSED): 20 HP, spawns every 60s, basic mobs
 * - Tier 2 (INFECTED): 40 HP, spawns every 45s, stronger mobs
 * - Tier 3 (MUTATING): 60 HP, spawns every 30s, elite mobs
 */
public class ParasiteEggEntity extends LivingEntity {

    // Data trackers
    private static final EntityDataAccessor<Integer> MUTATION_TIER =
        SynchedEntityData.defineId(ParasiteEggEntity.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Float> PULSE_PHASE =
        SynchedEntityData.defineId(ParasiteEggEntity.class, EntityDataSerializers.FLOAT);

    // Spawning state
    private int spawnTimer = 0;
    private int growthTimer = 0;
    private int particleCooldown = 0;

    // Constants
    private static final int[] SPAWN_INTERVALS = {1200, 900, 600}; // 60s, 45s, 30s in ticks
    private static final int GROWTH_TIME = 6000; // 5 minutes per tier
    private static final int MAX_SPAWN_RANGE = 16; // Check for overcrowding
    private static final int MAX_NEARBY_MOBS = 8; // Don't spawn if too many already exist

    public ParasiteEggEntity(EntityType<? extends ParasiteEggEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = false; // Egg has collision
        this.setNoGravity(false); // Falls like normal
    }

    public static AttributeSupplier.Builder createAttributes() {
        return LivingEntity.createLivingAttributes()
            .add(Attributes.MAX_HEALTH, 20.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D) // Immovable
            .add(Attributes.MOVEMENT_SPEED, 0.0D) // Cannot move
            .add(Attributes.FOLLOW_RANGE, 0.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MUTATION_TIER, 1); // Start at Tier 1 (EXPOSED)
        builder.define(PULSE_PHASE, 0.0f);
    }

    @Override
    public void tick() {
        super.tick();

        if (!level().isClientSide) {
            // Update timers
            spawnTimer++;
            growthTimer++;
            particleCooldown--;

            // Pulse animation
            float pulse = entityData.get(PULSE_PHASE);
            pulse = (pulse + 0.05f) % (float)(Math.PI * 2);
            entityData.set(PULSE_PHASE, pulse);

            // Growth progression
            MutationTier currentTier = getMutationTier();
            if (currentTier.ordinal() < MutationTier.MUTATING.ordinal() && growthTimer >= GROWTH_TIME) {
                growToNextTier();
                growthTimer = 0;
            }

            // Spawn infected mobs
            int tierIndex = Math.min(currentTier.ordinal() - 1, SPAWN_INTERVALS.length - 1);
            if (tierIndex >= 0 && spawnTimer >= SPAWN_INTERVALS[tierIndex]) {
                attemptSpawn();
                spawnTimer = 0;
            }

            // Particles
            if (particleCooldown <= 0) {
                spawnParticles();
                particleCooldown = 20;
            }

            // Prevent movement
            setDeltaMovement(0, getDeltaMovement().y, 0);
        }
    }

    /**
     * Attempt to spawn an infected mob
     */
    private void attemptSpawn() {
        if (!(level() instanceof ServerLevel serverLevel)) {
            return;
        }

        // Check for overcrowding
        long nearbyCount = serverLevel.getEntitiesOfClass(
            Monster.class,
            getBoundingBox().inflate(MAX_SPAWN_RANGE)
        ).stream().filter(mob ->
            mob instanceof ParasiticZombieEntity ||
            mob instanceof InfectedHumanoidEntity ||
            mob instanceof BurrowerEntity
        ).count();

        if (nearbyCount >= MAX_NEARBY_MOBS) {
            return; // Too many mobs already
        }

        // Determine what to spawn based on tier
        EntityType<?> entityType = chooseSpawnType();
        if (entityType == null) {
            return;
        }

        // Find spawn position
        BlockPos spawnPos = findSpawnPosition(serverLevel);
        if (spawnPos == null) {
            return;
        }

        // Spawn the mob
        if (entityType.create(serverLevel) instanceof LivingEntity spawned) {
            spawned.moveTo(
                spawnPos.getX() + 0.5,
                spawnPos.getY(),
                spawnPos.getZ() + 0.5,
                random.nextFloat() * 360,
                0
            );

            // Set tier if applicable
            if (spawned instanceof ParasiticZombieEntity parasitic) {
                int spawnTier = Math.min(getMutationTier().ordinal(), MutationTier.MUTATING.ordinal());
                parasitic.setMutationTier(MutationTier.values()[spawnTier]);
            } else if (spawned instanceof InfectedHumanoidEntity infected) {
                int spawnTier = Math.min(getMutationTier().ordinal(), MutationTier.MUTATING.ordinal());
                infected.setMutationTier(MutationTier.values()[spawnTier]);
            } else if (spawned instanceof BurrowerEntity burrower) {
                int spawnTier = Math.max(2, Math.min(getMutationTier().ordinal(), MutationTier.MUTATING.ordinal()));
                burrower.setMutationTier(MutationTier.values()[spawnTier]);
            }

            serverLevel.addFreshEntity(spawned);

            // Effects
            playSound(ModSounds.SPORE_BURST.get(), 1.0F, 0.8F);
            serverLevel.sendParticles(
                ParticleTypes.EXPLOSION,
                getX(), getY() + 1, getZ(),
                5,
                0.5, 0.5, 0.5,
                0.1
            );
        }
    }

    /**
     * Choose which mob type to spawn based on tier
     */
    private EntityType<?> chooseSpawnType() {
        MutationTier tier = getMutationTier();

        // Tier 1: Only basic parasitic zombies
        if (tier == MutationTier.EXPOSED) {
            return ModEntities.PARASITIC_ZOMBIE.get();
        }

        // Tier 2: Mix of zombies and infected humanoids
        if (tier == MutationTier.INFECTED) {
            return random.nextBoolean() ?
                ModEntities.PARASITIC_ZOMBIE.get() :
                ModEntities.INFECTED_HUMANOID.get();
        }

        // Tier 3: All types including burrower
        float roll = random.nextFloat();
        if (roll < 0.3f) {
            return ModEntities.BURROWER.get();
        } else if (roll < 0.6f) {
            return ModEntities.INFECTED_HUMANOID.get();
        } else {
            return ModEntities.PARASITIC_ZOMBIE.get();
        }
    }

    /**
     * Find a valid spawn position near the egg
     */
    private BlockPos findSpawnPosition(ServerLevel level) {
        for (int attempt = 0; attempt < 10; attempt++) {
            int xOffset = random.nextInt(9) - 4; // -4 to +4
            int zOffset = random.nextInt(9) - 4;
            BlockPos candidate = blockPosition().offset(xOffset, 0, zOffset);

            // Find ground level
            while (candidate.getY() > level.getMinBuildHeight() &&
                   level.getBlockState(candidate).isAir()) {
                candidate = candidate.below();
            }
            candidate = candidate.above(); // One above ground

            // Check if valid spawn position
            BlockPos above = candidate.above();
            if (level.getBlockState(candidate).isAir() &&
                level.getBlockState(above).isAir() &&
                !level.getBlockState(candidate.below()).isAir()) {
                return candidate;
            }
        }

        return null;
    }

    /**
     * Grow to next mutation tier
     */
    private void growToNextTier() {
        MutationTier current = getMutationTier();
        if (current.ordinal() >= MutationTier.MUTATING.ordinal()) {
            return; // Max tier
        }

        MutationTier next = MutationTier.values()[current.ordinal() + 1];
        setMutationTier(next);

        // Effects
        playSound(ModSounds.MUTATION.get(), 1.5F, 0.7F);

        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                ParticleTypes.WITCH,
                getX(), getY() + 0.5, getZ(),
                30,
                0.5, 0.5, 0.5,
                0.2
            );
        }
    }

    /**
     * Spawn ambient particles
     */
    private void spawnParticles() {
        if (!(level() instanceof ServerLevel serverLevel)) {
            return;
        }

        MutationTier tier = getMutationTier();

        // More particles at higher tiers
        int count = tier.ordinal() * 2;

        serverLevel.sendParticles(
            ParticleTypes.SPORE_BLOSSOM_AIR,
            getX(), getY() + 0.5, getZ(),
            count,
            0.3, 0.3, 0.3,
            0.02
        );

        // Purple particles at Tier 3
        if (tier == MutationTier.MUTATING) {
            serverLevel.sendParticles(
                ParticleTypes.WITCH,
                getX(), getY() + 0.5, getZ(),
                2,
                0.2, 0.2, 0.2,
                0.01
            );
        }
    }

    // Getters and setters

    public MutationTier getMutationTier() {
        int tier = entityData.get(MUTATION_TIER);
        return MutationTier.values()[Math.min(tier, MutationTier.values().length - 1)];
    }

    public void setMutationTier(MutationTier tier) {
        entityData.set(MUTATION_TIER, tier.ordinal());
        updateAttributesForTier(tier);
    }

    public float getPulsePhase() {
        return entityData.get(PULSE_PHASE);
    }

    /**
     * Update stats based on mutation tier
     */
    private void updateAttributesForTier(MutationTier tier) {
        switch (tier) {
            case EXPOSED -> { // Tier 1
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(20.0D);
            }
            case INFECTED -> { // Tier 2
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(40.0D);
            }
            case MUTATING -> { // Tier 3
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(60.0D);
            }
            default -> {
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(20.0D);
            }
        }

        // Heal to new max HP
        setHealth(getMaxHealth());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("MutationTier", getMutationTier().ordinal());
        tag.putInt("SpawnTimer", spawnTimer);
        tag.putInt("GrowthTimer", growthTimer);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        int tier = tag.getInt("MutationTier");
        if (tier > 0 && tier < MutationTier.values().length) {
            setMutationTier(MutationTier.values()[tier]);
        }

        spawnTimer = tag.getInt("SpawnTimer");
        growthTimer = tag.getInt("GrowthTimer");
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) {
            amount *= 1.5f; // Vulnerable to fire
        }
        return super.hurt(source, amount);
    }

    @Override
    protected void actuallyHurt(DamageSource damageSource, float damageAmount) {
        super.actuallyHurt(damageSource, damageAmount);

        // Spawn defensive particles when hit
        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                ParticleTypes.DAMAGE_INDICATOR,
                getX(), getY() + 0.5, getZ(),
                (int)damageAmount,
                0.2, 0.2, 0.2,
                0.1
            );
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);

        // Explosion effect on death
        if (!level().isClientSide && level() instanceof ServerLevel serverLevel) {
            playSound(SoundEvents.SLIME_SQUISH_SMALL, 1.0F, 0.5F);

            serverLevel.sendParticles(
                ParticleTypes.EXPLOSION,
                getX(), getY() + 0.5, getZ(),
                10,
                0.5, 0.5, 0.5,
                0.2
            );

            serverLevel.sendParticles(
                ParticleTypes.ITEM_SLIME,
                getX(), getY() + 0.5, getZ(),
                20,
                0.5, 0.5, 0.5,
                0.1
            );
        }
    }

    // Immobility

    @Override
    public void travel(net.minecraft.world.phys.Vec3 travelVector) {
        // Cannot move
        super.travel(new net.minecraft.world.phys.Vec3(0, travelVector.y, 0));
    }

    @Override
    public boolean isPushable() {
        return false; // Cannot be pushed
    }

    @Override
    protected void pushEntities() {
        // Does not push others
    }

    // Sounds

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.SLIME_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SLIME_DEATH;
    }

    @Override
    public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance effect) {
        // Immune to all potion effects (it's an egg)
        return false;
    }

    @Override
    public net.minecraft.world.entity.HumanoidArm getMainArm() {
        return net.minecraft.world.entity.HumanoidArm.RIGHT; // Not relevant for eggs
    }
}
