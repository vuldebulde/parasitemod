package com.parasitemod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * Crusher - Tank boss with enrage mechanic
 *
 * Massive HP pool, destroys terrain, gets stronger as HP drops
 */
public class CrusherEntity extends Monster {

    private final ServerBossEvent bossEvent =
        new ServerBossEvent(Component.literal("The Crusher"), BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.NOTCHED_20);

    private boolean enraged = false;
    private int smashCooldown = 0;

    public CrusherEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 200;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 600.0D) // Massive tank
            .add(Attributes.MOVEMENT_SPEED, 0.15D) // Very slow
            .add(Attributes.ATTACK_DAMAGE, 30.0D) // Devastating
            .add(Attributes.ARMOR, 25.0D) // Heavily armored
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    public void tick() {
        super.tick();

        if (!level().isClientSide) {
            bossEvent.setProgress(getHealth() / getMaxHealth());

            // Enrage at 30% HP
            if (getHealth() / getMaxHealth() < 0.3f && !enraged) {
                enrage();
            }

            if (smashCooldown > 0) {
                smashCooldown--;
            } else if (getTarget() != null && distanceTo(getTarget()) < 8.0) {
                groundSmash();
                smashCooldown = enraged ? 60 : 100;
            }
        }
    }

    private void enrage() {
        enraged = true;
        bossEvent.setColor(BossEvent.BossBarColor.RED);

        // Double speed and damage
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.30D);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(50.0D);

        playSound(SoundEvents.ENDER_DRAGON_GROWL, 3.0F, 0.3F);

        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                ParticleTypes.EXPLOSION_EMITTER,
                getX(), getY() + 2, getZ(),
                10, 2, 2, 2, 0
            );
        }
    }

    private void groundSmash() {
        playSound(SoundEvents.GENERIC_EXPLODE, 2.0F, 0.5F);

        if (!(level() instanceof ServerLevel serverLevel)) return;

        // Massive AOE
        double range = enraged ? 12.0 : 8.0;
        float damage = enraged ? 30.0f : 20.0f;

        for (LivingEntity entity : level().getEntitiesOfClass(
            LivingEntity.class,
            getBoundingBox().inflate(range)
        )) {
            if (entity != this) {
                entity.hurt(damageSources().mobAttack(this), damage);
                entity.setDeltaMovement(entity.getDeltaMovement().add(0, 1.0, 0));
            }
        }

        // Destroy blocks
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                BlockPos pos = blockPosition().offset(x, 0, z);
                if (random.nextFloat() < 0.5f) {
                    level().destroyBlock(pos, true);
                }
            }
        }

        serverLevel.sendParticles(
            ParticleTypes.EXPLOSION_EMITTER,
            getX(), getY(), getZ(),
            20, 5, 1, 5, 0
        );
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
}
