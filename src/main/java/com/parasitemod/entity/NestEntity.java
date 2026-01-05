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
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Nest Entity - Living fortress structure
 *
 * Features:
 * - Immobile defensive structure
 * - 3 hearts/cores that must be destroyed
 * - Spawns defenders when attacked
 * - Tentacle attacks
 * - Regenerates HP slowly
 * - Each destroyed heart reduces max HP by 1/3
 *
 * Tiers:
 * - Tier 2 (INFECTED): 150 HP, basic defenders
 * - Tier 3 (MUTATING): 300 HP, stronger defenders
 * - Tier 4 (TRANSFORMED): 500 HP, elite defenders
 */
public class NestEntity extends LivingEntity {

    // Data trackers
    private static final EntityDataAccessor<Integer> MUTATION_TIER =
        SynchedEntityData.defineId(NestEntity.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Integer> HEARTS_REMAINING =
        SynchedEntityData.defineId(NestEntity.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Float> PULSE_PHASE =
        SynchedEntityData.defineId(NestEntity.class, EntityDataSerializers.FLOAT);

    // State
    private int spawnTimer = 0;
    private int regenerationTimer = 0;
    private int tentacleAttackCooldown = 0;

    // Constants
    private static final int MAX_HEARTS = 3;
    private static final int SPAWN_INTERVAL = 400; // Every 20 seconds
    private static final int REGEN_INTERVAL = 100; // Regen every 5 seconds
    private static final float REGEN_AMOUNT = 5.0f;
    private static final int TENTACLE_COOLDOWN = 60; // 3 seconds
    private static final double TENTACLE_RANGE = 10.0;
    private static final int MAX_DEFENDERS = 6;
    private static final double DEFENDER_RANGE = 24.0;

    public NestEntity(EntityType<? extends NestEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = false;
        this.setNoGravity(false);
        this.xpReward = 50; // Valuable target
    }

    public static AttributeSupplier.Builder createAttributes() {
        return LivingEntity.createLivingAttributes()
            .add(Attributes.MAX_HEALTH, 150.0D) // Base Tier 2
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D) // Immovable
            .add(Attributes.MOVEMENT_SPEED, 0.0D) // Cannot move
            .add(Attributes.FOLLOW_RANGE, 24.0D)
            .add(Attributes.ARMOR, 10.0D); // Heavily armored
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MUTATION_TIER, 2); // Start at Tier 2 (INFECTED)
        builder.define(HEARTS_REMAINING, MAX_HEARTS);
        builder.define(PULSE_PHASE, 0.0f);
    }

    @Override
    public void tick() {
        super.tick();

        if (!level().isClientSide) {
            // Update timers
            spawnTimer++;
            regenerationTimer++;
            if (tentacleAttackCooldown > 0) tentacleAttackCooldown--;

            // Pulse animation
            float pulse = entityData.get(PULSE_PHASE);
            pulse = (pulse + 0.03f) % (float)(Math.PI * 2);
            entityData.set(PULSE_PHASE, pulse);

            // Regeneration
            if (regenerationTimer >= REGEN_INTERVAL) {
                regenerate();
                regenerationTimer = 0;
            }

            // Spawn defenders
            if (spawnTimer >= SPAWN_INTERVAL) {
                spawnDefender();
                spawnTimer = 0;
            }

            // Tentacle attacks
            if (tentacleAttackCooldown <= 0) {
                tentacleAttack();
            }

            // Prevent movement
            setDeltaMovement(0, getDeltaMovement().y, 0);

            // Ambient particles
            if (random.nextFloat() < 0.1f) {
                spawnAmbientParticles();
            }
        }
    }

    /**
     * Regenerate health slowly
     */
    private void regenerate() {
        if (getHealth() < getMaxHealth()) {
            heal(REGEN_AMOUNT);

            // Particles
            if (level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                    ParticleTypes.HEART,
                    getX(), getY() + 1.5, getZ(),
                    2,
                    0.5, 0.5, 0.5,
                    0.1
                );
            }
        }
    }

    /**
     * Spawn a defender mob
     */
    private void spawnDefender() {
        if (!(level() instanceof ServerLevel serverLevel)) {
            return;
        }

        // Check for overcrowding
        long defenderCount = serverLevel.getEntitiesOfClass(
            Monster.class,
            getBoundingBox().inflate(DEFENDER_RANGE)
        ).stream().filter(mob ->
            mob instanceof ParasiticZombieEntity ||
            mob instanceof InfectedHumanoidEntity
        ).count();

        if (defenderCount >= MAX_DEFENDERS) {
            return; // Too many defenders already
        }

        // Find spawn position
        BlockPos spawnPos = findSpawnPosition(serverLevel);
        if (spawnPos == null) {
            return;
        }

        // Choose defender type based on tier
        LivingEntity defender = chooseDefenderType(serverLevel);
        if (defender == null) {
            return;
        }

        // Spawn
        defender.moveTo(
            spawnPos.getX() + 0.5,
            spawnPos.getY(),
            spawnPos.getZ() + 0.5,
            random.nextFloat() * 360,
            0
        );

        serverLevel.addFreshEntity(defender);

        // Effects
        playSound(ModSounds.SPORE_BURST.get(), 1.0F, 0.8F);
        serverLevel.sendParticles(
            ParticleTypes.EXPLOSION,
            spawnPos.getX(), spawnPos.getY() + 1, spawnPos.getZ(),
            5,
            0.5, 0.5, 0.5,
            0.1
        );
    }

    /**
     * Choose what type of defender to spawn
     */
    private LivingEntity chooseDefenderType(ServerLevel level) {
        MutationTier tier = getMutationTier();

        EntityType<?> entityType;

        if (tier == MutationTier.INFECTED) {
            // Tier 2: Basic zombies
            entityType = ModEntities.PARASITIC_ZOMBIE.get();
        } else if (tier == MutationTier.MUTATING) {
            // Tier 3: Mix of zombies and humanoids
            entityType = random.nextBoolean() ?
                ModEntities.PARASITIC_ZOMBIE.get() :
                ModEntities.INFECTED_HUMANOID.get();
        } else {
            // Tier 4: All types including scouts
            float roll = random.nextFloat();
            if (roll < 0.4f) {
                entityType = ModEntities.INFECTED_HUMANOID.get();
            } else if (roll < 0.7f) {
                entityType = ModEntities.PARASITIC_ZOMBIE.get();
            } else {
                entityType = ModEntities.SCOUT.get();
            }
        }

        if (!(entityType.create(level) instanceof LivingEntity spawned)) {
            return null;
        }

        // Set tier
        int spawnTier = Math.max(2, getMutationTier().ordinal());
        if (spawned instanceof ParasiticZombieEntity parasitic) {
            parasitic.setMutationTier(MutationTier.values()[spawnTier]);
        } else if (spawned instanceof InfectedHumanoidEntity infected) {
            infected.setMutationTier(MutationTier.values()[spawnTier]);
        } else if (spawned instanceof ScoutEntity scout) {
            scout.setMutationTier(MutationTier.values()[spawnTier]);
        }

        return spawned;
    }

    /**
     * Find valid spawn position around nest
     */
    private BlockPos findSpawnPosition(ServerLevel level) {
        for (int attempt = 0; attempt < 10; attempt++) {
            int xOffset = random.nextInt(11) - 5; // -5 to +5
            int zOffset = random.nextInt(11) - 5;
            BlockPos candidate = blockPosition().offset(xOffset, 0, zOffset);

            // Find ground
            while (candidate.getY() > level.getMinBuildHeight() &&
                   level.getBlockState(candidate).isAir()) {
                candidate = candidate.below();
            }
            candidate = candidate.above();

            // Validate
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
     * Tentacle attack - damage nearby enemies
     */
    private void tentacleAttack() {
        List<Player> nearbyPlayers = level().getEntitiesOfClass(
            Player.class,
            new AABB(blockPosition()).inflate(TENTACLE_RANGE)
        );

        if (nearbyPlayers.isEmpty()) {
            return;
        }

        Player target = nearbyPlayers.get(random.nextInt(nearbyPlayers.size()));

        // Damage
        float damage = 8.0f;
        if (getMutationTier() == MutationTier.TRANSFORMED) {
            damage = 12.0f;
        }

        target.hurt(damageSources().mobAttack(this), damage);

        // Effects
        playSound(ModSounds.TENTACLE_ATTACK.get(), 1.0F, 1.0F);

        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                ParticleTypes.DAMAGE_INDICATOR,
                target.getX(), target.getY() + 1, target.getZ(),
                5,
                0.3, 0.3, 0.3,
                0.1
            );

            serverLevel.sendParticles(
                ParticleTypes.CRIMSON_SPORE,
                getX(), getY() + 1, getZ(),
                10,
                0.5, 0.5, 0.5,
                0.1
            );
        }

        tentacleAttackCooldown = TENTACLE_COOLDOWN;
    }

    /**
     * Spawn ambient particles
     */
    private void spawnAmbientParticles() {
        if (!(level() instanceof ServerLevel serverLevel)) {
            return;
        }

        int heartCount = getHeartsRemaining();

        serverLevel.sendParticles(
            ParticleTypes.CRIMSON_SPORE,
            getX(), getY() + 1.5, getZ(),
            heartCount,
            1.0, 1.0, 1.0,
            0.02
        );

        if (getMutationTier() == MutationTier.TRANSFORMED) {
            serverLevel.sendParticles(
                ParticleTypes.WITCH,
                getX(), getY() + 1.5, getZ(),
                2,
                0.5, 0.5, 0.5,
                0.01
            );
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);

        if (hurt && !level().isClientSide) {
            // Check if a heart was destroyed
            checkHeartDestruction();

            // Spawn defenders when attacked
            if (random.nextFloat() < 0.3f) {
                spawnDefender();
            }

            // Tentacle thrash
            if (tentacleAttackCooldown <= 0 && random.nextFloat() < 0.5f) {
                tentacleAttack();
            }
        }

        return hurt;
    }

    /**
     * Check if enough damage has been dealt to destroy a heart
     */
    private void checkHeartDestruction() {
        float healthPercent = getHealth() / getMaxHealth();
        int hearts = getHeartsRemaining();

        // Destroy heart at 66%, 33%, 0%
        if (hearts == 3 && healthPercent < 0.66f) {
            destroyHeart();
        } else if (hearts == 2 && healthPercent < 0.33f) {
            destroyHeart();
        } else if (hearts == 1 && healthPercent <= 0.0f) {
            destroyHeart();
        }
    }

    /**
     * Destroy one heart/core
     */
    private void destroyHeart() {
        int hearts = getHeartsRemaining();
        if (hearts <= 0) {
            return;
        }

        hearts--;
        setHeartsRemaining(hearts);

        // Effects
        playSound(ModSounds.WORLD_SCREAM.get(), 1.5F, 0.7F);

        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                ParticleTypes.EXPLOSION_EMITTER,
                getX(), getY() + 1.5, getZ(),
                1,
                0, 0, 0,
                0
            );

            serverLevel.sendParticles(
                ParticleTypes.LARGE_SMOKE,
                getX(), getY() + 1.5, getZ(),
                20,
                1.0, 1.0, 1.0,
                0.1
            );
        }

        // Spawn emergency defenders
        for (int i = 0; i < 2; i++) {
            spawnDefender();
        }

        if (hearts <= 0) {
            // All hearts destroyed - die
            kill();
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

    public int getHeartsRemaining() {
        return entityData.get(HEARTS_REMAINING);
    }

    public void setHeartsRemaining(int hearts) {
        entityData.set(HEARTS_REMAINING, Math.max(0, Math.min(hearts, MAX_HEARTS)));
    }

    public float getPulsePhase() {
        return entityData.get(PULSE_PHASE);
    }

    /**
     * Update stats based on mutation tier
     */
    private void updateAttributesForTier(MutationTier tier) {
        switch (tier) {
            case INFECTED -> { // Tier 2
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(150.0D);
                getAttribute(Attributes.ARMOR).setBaseValue(10.0D);
            }
            case MUTATING -> { // Tier 3
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(300.0D);
                getAttribute(Attributes.ARMOR).setBaseValue(15.0D);
            }
            case TRANSFORMED -> { // Tier 4
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(500.0D);
                getAttribute(Attributes.ARMOR).setBaseValue(20.0D);
            }
            default -> {
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(150.0D);
                getAttribute(Attributes.ARMOR).setBaseValue(10.0D);
            }
        }

        setHealth(getMaxHealth());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("MutationTier", getMutationTier().ordinal());
        tag.putInt("HeartsRemaining", getHeartsRemaining());
        tag.putInt("SpawnTimer", spawnTimer);
        tag.putInt("RegenerationTimer", regenerationTimer);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        int tier = tag.getInt("MutationTier");
        if (tier >= 2 && tier < MutationTier.values().length) {
            setMutationTier(MutationTier.values()[tier]);
        }

        setHeartsRemaining(tag.getInt("HeartsRemaining"));
        spawnTimer = tag.getInt("SpawnTimer");
        regenerationTimer = tag.getInt("RegenerationTimer");
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);

        // Massive explosion on death
        if (!level().isClientSide && level() instanceof ServerLevel serverLevel) {
            playSound(SoundEvents.GENERIC_EXPLODE, 2.0F, 0.5F);

            serverLevel.sendParticles(
                ParticleTypes.EXPLOSION_EMITTER,
                getX(), getY() + 1.5, getZ(),
                5,
                1.0, 1.0, 1.0,
                0.2
            );

            serverLevel.sendParticles(
                ParticleTypes.LAVA,
                getX(), getY() + 1.5, getZ(),
                30,
                2.0, 2.0, 2.0,
                0.1
            );
        }
    }

    // Immobility

    @Override
    public void travel(net.minecraft.world.phys.Vec3 travelVector) {
        super.travel(new net.minecraft.world.phys.Vec3(0, travelVector.y, 0));
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushEntities() {
        // Does not push
    }

    // Sounds

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.TENTACLE_WRITHE.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.WORLD_SCREAM.get();
    }

    @Override
    public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance effect) {
        // Immune to all effects (it's a building)
        return false;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }
}
