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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Whisperer - Psychological horror entity
 *
 * Features:
 * - Invisible/translucent stalker
 * - Doesn't physically attack
 * - Plays disturbing whispers and sounds
 * - Inflicts status effects (blindness, nausea, weakness)
 * - Teleports to avoid damage
 * - Creates paranoia and fear
 *
 * Tiers:
 * - Tier 3 (MUTATING): 30 HP, minor effects
 * - Tier 4 (TRANSFORMED): 50 HP, major effects
 */
public class WhispererEntity extends Monster {

    // Data trackers
    private static final EntityDataAccessor<Integer> MUTATION_TIER =
        SynchedEntityData.defineId(WhispererEntity.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Boolean> IS_VISIBLE =
        SynchedEntityData.defineId(WhispererEntity.class, EntityDataSerializers.BOOLEAN);

    // Behavior state
    private int whisperCooldown = 0;
    private int effectCooldown = 0;
    private int teleportCooldown = 0;
    private int visibilityTimer = 0;

    // Constants
    private static final int WHISPER_INTERVAL = 100; // Every 5 seconds
    private static final int EFFECT_INTERVAL = 200; // Every 10 seconds
    private static final int TELEPORT_COOLDOWN = 60; // 3 seconds
    private static final double STALKING_DISTANCE = 12.0; // Preferred distance
    private static final double MIN_DISTANCE = 8.0; // Don't get too close
    private static final double MAX_DISTANCE = 24.0; // Don't get too far

    public WhispererEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 15;
        this.setInvisible(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 30.0D) // Base Tier 3
            .add(Attributes.MOVEMENT_SPEED, 0.28D) // Fast stalker
            .add(Attributes.ATTACK_DAMAGE, 0.0D) // No physical attack
            .add(Attributes.FOLLOW_RANGE, 32.0D) // Long stalking range
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D); // Hard to knock back
    }

    @Override
    protected void registerGoals() {
        // Whisperer AI: Stay at distance, avoid player, apply effects
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.5D)); // Flee when hurt
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, (float)MIN_DISTANCE, 1.3D, 1.5D)); // Keep distance
        this.goalSelector.addGoal(3, new FollowTargetGoal()); // Custom: maintain stalking distance
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        // Targeting
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /**
     * Custom AI goal to maintain stalking distance
     */
    private class FollowTargetGoal extends Goal {
        public FollowTargetGoal() {
            this.setFlags(java.util.EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = getTarget();
            if (target == null || !target.isAlive()) {
                return false;
            }

            double distance = distanceTo(target);
            return distance > MAX_DISTANCE || distance < MIN_DISTANCE;
        }

        @Override
        public void tick() {
            LivingEntity target = getTarget();
            if (target == null) {
                return;
            }

            double distance = distanceTo(target);

            if (distance > MAX_DISTANCE) {
                // Too far - move closer
                getNavigation().moveTo(target, 1.0);
            } else if (distance < MIN_DISTANCE) {
                // Too close - back away
                Vec3 away = position().subtract(target.position()).normalize();
                BlockPos retreatPos = blockPosition().offset(
                    (int)(away.x * 3),
                    0,
                    (int)(away.z * 3)
                );
                getNavigation().moveTo(retreatPos.getX(), retreatPos.getY(), retreatPos.getZ(), 1.2);
            }

            getLookControl().setLookAt(target, 30.0F, 30.0F);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MUTATION_TIER, 3); // Start at Tier 3 (MUTATING)
        builder.define(IS_VISIBLE, false);
    }

    @Override
    public void tick() {
        super.tick();

        if (!level().isClientSide) {
            // Update cooldowns
            if (whisperCooldown > 0) whisperCooldown--;
            if (effectCooldown > 0) effectCooldown--;
            if (teleportCooldown > 0) teleportCooldown--;

            // Visibility flicker
            if (visibilityTimer > 0) {
                visibilityTimer--;
                if (visibilityTimer == 0) {
                    setIsVisible(false);
                    setInvisible(true);
                }
            }

            // Psychological harassment
            LivingEntity target = getTarget();
            if (target instanceof Player player) {
                double distance = distanceTo(player);

                // Whisper
                if (whisperCooldown <= 0 && distance < STALKING_DISTANCE) {
                    whisperToPlayer(player);
                    whisperCooldown = WHISPER_INTERVAL;
                }

                // Apply effects
                if (effectCooldown <= 0 && distance < STALKING_DISTANCE) {
                    applyPsychologicalEffects(player);
                    effectCooldown = EFFECT_INTERVAL;
                }

                // Spawn particles around player
                if (random.nextFloat() < 0.05f && distance < STALKING_DISTANCE) {
                    spawnHauntingParticles(player);
                }
            }
        } else {
            // Client-side particles
            if (random.nextFloat() < 0.3f) {
                level().addParticle(
                    ParticleTypes.SMOKE,
                    getX() + (random.nextDouble() - 0.5) * 0.5,
                    getY() + random.nextDouble() * 1.5,
                    getZ() + (random.nextDouble() - 0.5) * 0.5,
                    0, 0.01, 0
                );
            }
        }
    }

    /**
     * Whisper disturbing message to player
     */
    private void whisperToPlayer(Player player) {
        // Play whisper sound
        playSound(ModSounds.WHISPER.get(), 0.8F, 0.7F + random.nextFloat() * 0.6F);

        // Also play other creepy sounds randomly
        if (random.nextFloat() < 0.3f) {
            playSound(ModSounds.BREATHING.get(), 0.5F, 0.8F);
        }

        // Brief visibility flicker
        if (random.nextFloat() < 0.2f) {
            becomeVisibleBriefly();
        }
    }

    /**
     * Apply negative status effects to player
     */
    private void applyPsychologicalEffects(Player player) {
        MutationTier tier = getMutationTier();

        // Tier 3: Minor effects
        if (tier == MutationTier.MUTATING) {
            // Nausea
            if (random.nextFloat() < 0.5f) {
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
            }

            // Weakness
            if (random.nextFloat() < 0.3f) {
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
            }
        }

        // Tier 4: Major effects
        if (tier == MutationTier.TRANSFORMED) {
            // Blindness
            if (random.nextFloat() < 0.4f) {
                player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
            }

            // Darkness
            if (random.nextFloat() < 0.5f) {
                player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0));
            }

            // Slowness
            if (random.nextFloat() < 0.3f) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 0));
            }

            // Mining fatigue
            if (random.nextFloat() < 0.2f) {
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 100, 1));
            }
        }

        // Play effect sound
        playSound(ModSounds.PULSE.get(), 0.6F, 1.0F);

        // Become briefly visible when applying effects
        becomeVisibleBriefly();
    }

    /**
     * Spawn haunting particles around player
     */
    private void spawnHauntingParticles(Player player) {
        if (!(level() instanceof ServerLevel serverLevel)) {
            return;
        }

        // Circle of particles around player
        for (int i = 0; i < 8; i++) {
            double angle = (i / 8.0) * Math.PI * 2;
            double x = player.getX() + Math.cos(angle) * 2.0;
            double z = player.getZ() + Math.sin(angle) * 2.0;

            serverLevel.sendParticles(
                ParticleTypes.SMOKE,
                x, player.getY() + 1, z,
                1,
                0, 0, 0,
                0
            );
        }
    }

    /**
     * Become visible briefly (scare tactic)
     */
    private void becomeVisibleBriefly() {
        setIsVisible(true);
        setInvisible(false);
        visibilityTimer = 20; // Visible for 1 second
    }

    /**
     * Teleport to safety when hurt
     */
    private void teleportToSafety() {
        if (teleportCooldown > 0) {
            return;
        }

        if (!(level() instanceof ServerLevel serverLevel)) {
            return;
        }

        LivingEntity target = getTarget();
        if (target == null) {
            return;
        }

        // Try to teleport away from target
        Vec3 awayVector = position().subtract(target.position()).normalize();

        for (int attempt = 0; attempt < 16; attempt++) {
            double distance = 8.0 + random.nextDouble() * 8.0;
            double xOffset = awayVector.x * distance + (random.nextDouble() - 0.5) * 4.0;
            double zOffset = awayVector.z * distance + (random.nextDouble() - 0.5) * 4.0;

            BlockPos teleportPos = blockPosition().offset((int)xOffset, 0, (int)zOffset);

            // Find ground
            while (teleportPos.getY() > serverLevel.getMinBuildHeight() &&
                   serverLevel.getBlockState(teleportPos).isAir()) {
                teleportPos = teleportPos.below();
            }
            teleportPos = teleportPos.above();

            // Check if valid
            BlockPos above = teleportPos.above();
            if (serverLevel.getBlockState(teleportPos).isAir() &&
                serverLevel.getBlockState(above).isAir() &&
                !serverLevel.getBlockState(teleportPos.below()).isAir()) {

                // Teleport!
                teleportTo(teleportPos.getX() + 0.5, teleportPos.getY(), teleportPos.getZ() + 0.5);

                // Effects
                playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);

                serverLevel.sendParticles(
                    ParticleTypes.PORTAL,
                    getX(), getY() + 1, getZ(),
                    20,
                    0.5, 0.5, 0.5,
                    0.1
                );

                teleportCooldown = TELEPORT_COOLDOWN;
                return;
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);

        if (hurt && !level().isClientSide) {
            // Become visible when hurt
            becomeVisibleBriefly();

            // Teleport away
            if (random.nextFloat() < 0.7f) {
                teleportToSafety();
            }

            // Play creepy sound
            playSound(ModSounds.AMBIENT_HORROR.get(), 1.0F, 0.7F);
        }

        return hurt;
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

    public boolean isVisibleEntity() {
        return entityData.get(IS_VISIBLE);
    }

    public void setIsVisible(boolean visible) {
        entityData.set(IS_VISIBLE, visible);
    }

    /**
     * Update stats based on mutation tier
     */
    private void updateAttributesForTier(MutationTier tier) {
        switch (tier) {
            case MUTATING -> { // Tier 3
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(30.0D);
                getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.28D);
            }
            case TRANSFORMED -> { // Tier 4
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(50.0D);
                getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.30D);
            }
            default -> {
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(30.0D);
                getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.28D);
            }
        }

        setHealth(getMaxHealth());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("MutationTier", getMutationTier().ordinal());
        tag.putInt("WhisperCooldown", whisperCooldown);
        tag.putInt("EffectCooldown", effectCooldown);
        tag.putInt("TeleportCooldown", teleportCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        int tier = tag.getInt("MutationTier");
        if (tier >= MutationTier.MUTATING.ordinal() && tier < MutationTier.values().length) {
            setMutationTier(MutationTier.values()[tier]);
        }

        whisperCooldown = tag.getInt("WhisperCooldown");
        effectCooldown = tag.getInt("EffectCooldown");
        teleportCooldown = tag.getInt("TeleportCooldown");
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.WHISPER.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.DISTORTED_AMBIENT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.WORLD_SCREAM.get();
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        // Immune to negative effects (it's a ghost-like entity)
        return effect.getEffect().isBeneficial();
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        // Immune to suffocation, drowning (it's ethereal)
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_DROWNING) ||
            source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return true;
        }
        return super.isInvulnerableTo(source);
    }
}
