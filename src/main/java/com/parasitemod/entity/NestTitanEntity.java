package com.parasitemod.entity;

import com.parasitemod.core.init.ModEntities;
import com.parasitemod.infection.MutationTier;
import com.parasitemod.sounds.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Nest Titan - World Elite Boss
 *
 * Features:
 * - Massive health pool (500 HP)
 * - Boss health bar
 * - Summons minions
 * - Area attacks
 * - Regeneration ability
 * - Only spawns in Phase 4+
 */
public class NestTitanEntity extends Monster {

    private static final EntityDataAccessor<Integer> MUTATION_TIER =
        SynchedEntityData.defineId(NestTitanEntity.class, EntityDataSerializers.INT);

    private final ServerBossEvent bossEvent =
        new ServerBossEvent(Component.literal("Nest Titan"), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);

    private int summonCooldown = 0;
    private int regenerationTimer = 0;
    private int aoeAttackCooldown = 0;

    private static final int SUMMON_INTERVAL = 300; // Every 15 seconds
    private static final int REGEN_INTERVAL = 40; // Every 2 seconds
    private static final int AOE_COOLDOWN = 100; // Every 5 seconds
    private static final float REGEN_AMOUNT = 2.0f;

    public NestTitanEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 100;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 500.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.25D)
            .add(Attributes.ATTACK_DAMAGE, 20.0D)
            .add(Attributes.FOLLOW_RANGE, 48.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
            .add(Attributes.ARMOR, 20.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MUTATION_TIER, 4); // Tier 4 only
    }

    @Override
    public void tick() {
        super.tick();

        if (!level().isClientSide) {
            if (summonCooldown > 0) summonCooldown--;
            if (aoeAttackCooldown > 0) aoeAttackCooldown--;
            regenerationTimer++;

            // Regeneration
            if (regenerationTimer >= REGEN_INTERVAL) {
                if (getHealth() < getMaxHealth()) {
                    heal(REGEN_AMOUNT);
                }
                regenerationTimer = 0;
            }

            // Summon minions
            if (summonCooldown <= 0 && getTarget() != null) {
                summonMinion();
                summonCooldown = SUMMON_INTERVAL;
            }

            // AOE attack
            if (aoeAttackCooldown <= 0 && getTarget() != null && distanceTo(getTarget()) < 8.0) {
                performAOEAttack();
                aoeAttackCooldown = AOE_COOLDOWN;
            }

            // Update boss bar
            bossEvent.setProgress(getHealth() / getMaxHealth());
        }
    }

    private void summonMinion() {
        if (!(level() instanceof ServerLevel serverLevel)) return;

        float roll = random.nextFloat();
        EntityType<?> type;

        if (roll < 0.5f) {
            type = ModEntities.INFECTED_HUMANOID.get();
        } else {
            type = ModEntities.PARASITIC_ZOMBIE.get();
        }

        if (!(type.create(serverLevel) instanceof LivingEntity minion)) return;

        BlockPos spawnPos = blockPosition().offset(
            random.nextInt(7) - 3,
            0,
            random.nextInt(7) - 3
        );

        minion.moveTo(spawnPos.getX(), spawnPos.getY(), spawnPos.getZ(), random.nextFloat() * 360, 0);

        if (minion instanceof ParasiticZombieEntity zombie) {
            zombie.setMutationTier(MutationTier.TRANSFORMED);
        } else if (minion instanceof InfectedHumanoidEntity infected) {
            infected.setMutationTier(MutationTier.TRANSFORMED);
        }

        serverLevel.addFreshEntity(minion);

        playSound(ModSounds.SPORE_BURST.get(), 1.0F, 0.7F);
    }

    private void performAOEAttack() {
        playSound(ModSounds.TENTACLE_ATTACK.get(), 2.0F, 0.5F);

        if (!(level() instanceof ServerLevel serverLevel)) return;

        serverLevel.sendParticles(
            ParticleTypes.EXPLOSION_EMITTER,
            getX(), getY() + 1, getZ(),
            3,
            0, 0, 0,
            0
        );

        for (LivingEntity entity : level().getEntitiesOfClass(
            LivingEntity.class,
            getBoundingBox().inflate(8.0)
        )) {
            if (entity != this && entity instanceof Player) {
                entity.hurt(damageSources().mobAttack(this), 15.0f);
            }
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossEvent.removePlayer(player);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean success = super.doHurtTarget(target);
        if (success && target instanceof LivingEntity living) {
            living.setDeltaMovement(living.getDeltaMovement().add(0, 0.6, 0));
        }
        return success;
    }

    public MutationTier getMutationTier() {
        return MutationTier.TRANSFORMED;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (hasCustomName()) {
            bossEvent.setName(getDisplayName());
        }
    }

    @Override
    public void setCustomName(Component name) {
        super.setCustomName(name);
        bossEvent.setName(getDisplayName());
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.HIVE_MIND_CALL.get();
    }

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
        return effect.getEffect().isBeneficial();
    }
}
