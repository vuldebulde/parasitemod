package com.parasitemod.entity;

import com.parasitemod.entity.ai.CallForHelpGoal;
import com.parasitemod.entity.ai.CoordinatedAttackGoal;
import com.parasitemod.infection.InfectionHelper;
import com.parasitemod.infection.InfectionSource;
import com.parasitemod.infection.MutationTier;
import com.parasitemod.sounds.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Infected Humanoid - Former villagers/zombies mutated by parasite
 *
 * Features:
 * - 4 mutation tiers with visual changes
 * - Adaptive AI that learns player patterns
 * - Can infect players and mobs on hit
 * - Calls for help at Tier 3+
 * - Leap attack at Tier 4
 * - Cannot be cured at Tier 4+
 *
 * Tiers:
 * - Tier 1 (EXPOSED): Health 25, Damage 4, Confused/slow
 * - Tier 2 (INFECTED): Health 35, Damage 6, Erratic movement
 * - Tier 3 (MUTATING): Health 50, Damage 10, Intelligent tactics
 * - Tier 4 (TRANSFORMED): Health 70, Damage 15, Coordinated attacks
 */
public class InfectedHumanoidEntity extends Monster {

    // Data trackers
    private static final EntityDataAccessor<Integer> MUTATION_TIER =
        SynchedEntityData.defineId(InfectedHumanoidEntity.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Boolean> WAS_VILLAGER =
        SynchedEntityData.defineId(InfectedHumanoidEntity.class, EntityDataSerializers.BOOLEAN);

    // Behavior state
    private int helpCallCooldown = 0;
    private int leapCooldown = 0;
    private BlockPos lastPlayerPos = null;
    private int playerPatternCounter = 0;

    // Constants
    private static final int HELP_CALL_RANGE = 16;
    private static final int HELP_CALL_COOLDOWN = 200; // 10 seconds
    private static final int LEAP_COOLDOWN = 100; // 5 seconds
    private static final double LEAP_DISTANCE = 8.0;

    public InfectedHumanoidEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 25.0D) // Base Tier 1
            .add(Attributes.MOVEMENT_SPEED, 0.20D) // Slow when confused
            .add(Attributes.ATTACK_DAMAGE, 4.0D)
            .add(Attributes.FOLLOW_RANGE, 24.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D);
    }

    @Override
    protected void registerGoals() {
        // Behavior varies by tier
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new LeapAtTargetGoal(this, 0.4F)); // Tier 4 only
        this.goalSelector.addGoal(2, new CallForHelpGoal(this, HELP_CALL_RANGE)); // Tier 3+
        this.goalSelector.addGoal(3, new CoordinatedAttackGoal(this)); // Tier 3+
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        // Targeting
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Villager.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MUTATION_TIER, 1); // Start at Tier 1 (EXPOSED)
        builder.define(WAS_VILLAGER, false);
    }

    @Override
    public void tick() {
        super.tick();

        if (!level().isClientSide) {
            // Update cooldowns
            if (helpCallCooldown > 0) helpCallCooldown--;
            if (leapCooldown > 0) leapCooldown--;

            // Tier-specific behavior
            MutationTier tier = getMutationTier();

            // Tier 1: Confused behavior
            if (tier == MutationTier.EXPOSED) {
                if (random.nextFloat() < 0.02) { // 2% chance per tick
                    // Stand still, confused
                    getNavigation().stop();
                }
            }

            // Tier 2: Erratic movement
            if (tier == MutationTier.INFECTED) {
                if (random.nextFloat() < 0.01) {
                    // Sudden direction change
                    setYRot(random.nextFloat() * 360);
                }
            }

            // Track player patterns (Tier 3+)
            if (tier.ordinal() >= MutationTier.MUTATING.ordinal()) {
                trackPlayerBehavior();
            }
        }
    }

    /**
     * Track player behavior for adaptive AI
     */
    private void trackPlayerBehavior() {
        if (getTarget() instanceof Player player) {
            BlockPos currentPos = player.blockPosition();

            if (lastPlayerPos != null) {
                // Check if player is retreating (moving away)
                double lastDist = distanceToSqr(lastPlayerPos.getX(), lastPlayerPos.getY(), lastPlayerPos.getZ());
                double currentDist = distanceToSqr(currentPos.getX(), currentPos.getY(), currentPos.getZ());

                if (currentDist > lastDist) {
                    playerPatternCounter++;

                    // Player retreating consistently - predict and cut off
                    if (playerPatternCounter > 20) {
                        // TODO: Integrate with hive mind for strategic positioning
                        playerPatternCounter = 0;
                    }
                } else {
                    playerPatternCounter = 0;
                }
            }

            lastPlayerPos = currentPos.immutable();
        }
    }

    /**
     * Call for help (Tier 3+)
     */
    public void callForHelp() {
        if (getMutationTier().ordinal() < MutationTier.MUTATING.ordinal()) {
            return; // Only Tier 3+
        }

        if (helpCallCooldown > 0) {
            return;
        }

        // Play call sound
        playSound(ModSounds.HIVE_MIND_CALL.get(), 1.0F, 1.0F);

        // Alert nearby infected
        if (level() instanceof ServerLevel serverLevel) {
            for (InfectedHumanoidEntity nearby : serverLevel.getEntitiesOfClass(
                InfectedHumanoidEntity.class,
                getBoundingBox().inflate(HELP_CALL_RANGE)
            )) {
                if (nearby != this && nearby.getTarget() == null) {
                    nearby.setTarget(getTarget());
                }
            }
        }

        helpCallCooldown = HELP_CALL_COOLDOWN;
    }

    /**
     * Leap at target (Tier 4)
     */
    public boolean tryLeapAttack() {
        if (getMutationTier() != MutationTier.TRANSFORMED) {
            return false;
        }

        if (leapCooldown > 0) {
            return false;
        }

        LivingEntity target = getTarget();
        if (target == null) {
            return false;
        }

        double distance = distanceTo(target);
        if (distance < 3.0 || distance > LEAP_DISTANCE) {
            return false; // Too close or too far
        }

        // Calculate leap vector
        double dx = target.getX() - getX();
        double dy = target.getY() - getY();
        double dz = target.getZ() - getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);

        // Leap!
        setDeltaMovement(
            dx / horizontal * 0.8,
            0.4 + dy * 0.2,
            dz / horizontal * 0.8
        );

        playSound(SoundEvents.RAVAGER_ATTACK, 1.0F, 1.2F);
        leapCooldown = LEAP_COOLDOWN;

        return true;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean success = super.doHurtTarget(target);

        if (success && target instanceof LivingEntity living) {
            // Infect on hit
            InfectionHelper.infectEntity(living, InfectionSource.PARASITIC_ATTACK);

            // Tier 3+: Call for help when attacking
            if (getMutationTier().ordinal() >= MutationTier.MUTATING.ordinal()) {
                callForHelp();
            }
        }

        return success;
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

    public boolean wasVillager() {
        return entityData.get(WAS_VILLAGER);
    }

    public void setWasVillager(boolean wasVillager) {
        entityData.set(WAS_VILLAGER, wasVillager);
    }

    /**
     * Update stats based on mutation tier
     */
    private void updateAttributesForTier(MutationTier tier) {
        switch (tier) {
            case EXPOSED -> { // Tier 1
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(25.0D);
                getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(4.0D);
                getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.20D);
                getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(0.0D);
            }
            case INFECTED -> { // Tier 2
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(35.0D);
                getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(6.0D);
                getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.23D);
                getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(0.1D);
            }
            case MUTATING -> { // Tier 3
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(50.0D);
                getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(10.0D);
                getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.25D);
                getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(0.2D);
            }
            case TRANSFORMED -> { // Tier 4
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(70.0D);
                getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(15.0D);
                getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.28D);
                getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(0.4D);
            }
        }

        // Heal to new max HP
        setHealth(getMaxHealth());
    }

    /**
     * Can this humanoid be cured?
     */
    public boolean canBeCured() {
        return getMutationTier().ordinal() < MutationTier.TRANSFORMED.ordinal();
    }

    /**
     * Attempt to cure infection
     * Returns true if successful
     */
    public boolean cure() {
        if (!canBeCured()) {
            return false;
        }

        if (level() instanceof ServerLevel serverLevel) {
            // Spawn particles
            serverLevel.sendParticles(
                net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER,
                getX(), getY() + 1, getZ(),
                20,
                0.5, 0.5, 0.5,
                0.1
            );

            // If was villager, convert back
            if (wasVillager()) {
                Villager villager = EntityType.VILLAGER.create(serverLevel);
                if (villager != null) {
                    villager.moveTo(getX(), getY(), getZ(), getYRot(), getXRot());
                    serverLevel.addFreshEntity(villager);
                    discard();
                    return true;
                }
            } else {
                // Just remove infection
                discard();
                return true;
            }
        }

        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("MutationTier", getMutationTier().ordinal());
        tag.putBoolean("WasVillager", wasVillager());
        tag.putInt("HelpCallCooldown", helpCallCooldown);
        tag.putInt("LeapCooldown", leapCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        int tier = tag.getInt("MutationTier");
        if (tier > 0 && tier < MutationTier.values().length) {
            setMutationTier(MutationTier.values()[tier]);
        }

        setWasVillager(tag.getBoolean("WasVillager"));
        helpCallCooldown = tag.getInt("HelpCallCooldown");
        leapCooldown = tag.getInt("LeapCooldown");
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        // TODO: Add tier-based drops (parasitic essence, infected flesh, etc.)
    }

    @Override
    protected SoundEvent getAmbientSound() {
        // Tier-based sounds
        return switch (getMutationTier()) {
            case EXPOSED -> SoundEvents.ZOMBIE_AMBIENT; // Confused groans
            case INFECTED -> SoundEvents.DROWNED_AMBIENT; // Wet, corrupted
            case MUTATING, TRANSFORMED -> SoundEvents.WITHER_SKELETON_AMBIENT; // Alien
            default -> SoundEvents.ZOMBIE_AMBIENT;
        };
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ZOMBIE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_DEATH;
    }

    @Override
    public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance effect) {
        // Tier 4 immune to poison (fully adapted)
        if (getMutationTier() == MutationTier.TRANSFORMED) {
            if (effect.getEffect() == net.minecraft.world.effect.MobEffects.POISON) {
                return false;
            }
        }
        return super.canBeAffected(effect);
    }
}
