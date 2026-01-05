package com.parasitemod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/**
 * Nightmare Burrower - Boss variant
 *
 * 3-phase underground boss fight
 */
public class NightmareBurrowerEntity extends Monster {

    private final ServerBossEvent bossEvent =
        new ServerBossEvent(Component.literal("Nightmare Burrower"), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);

    private int phase = 1;
    private int summonCooldown = 0;

    public NightmareBurrowerEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 150;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 300.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.3D)
            .add(Attributes.ATTACK_DAMAGE, 20.0D)
            .add(Attributes.ARMOR, 15.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    public void tick() {
        super.tick();

        if (!level().isClientSide) {
            bossEvent.setProgress(getHealth() / getMaxHealth());
            updatePhase();

            if (summonCooldown > 0) summonCooldown--;

            // Phase abilities
            if (phase == 2 && summonCooldown <= 0) {
                summonMinions();
                summonCooldown = 200;
            }

            if (phase == 3 && random.nextFloat() < 0.02f) {
                earthquakeAttack();
            }
        }
    }

    private void updatePhase() {
        float healthPercent = getHealth() / getMaxHealth();

        if (healthPercent < 0.33f && phase < 3) {
            phase = 3;
            playSound(SoundEvents.ENDER_DRAGON_GROWL, 2.0F, 0.5F);
        } else if (healthPercent < 0.66f && phase < 2) {
            phase = 2;
            playSound(SoundEvents.ENDER_DRAGON_GROWL, 2.0F, 0.7F);
        }
    }

    private void summonMinions() {
        if (!(level() instanceof ServerLevel serverLevel)) return;

        for (int i = 0; i < 3; i++) {
            BurrowerEntity burrower = new BurrowerEntity(
                com.parasitemod.core.init.ModEntities.BURROWER.get(),
                serverLevel
            );

            BlockPos spawnPos = blockPosition().offset(
                random.nextInt(11) - 5,
                0,
                random.nextInt(11) - 5
            );

            burrower.moveTo(spawnPos.getX(), spawnPos.getY(), spawnPos.getZ(), 0, 0);
            serverLevel.addFreshEntity(burrower);
        }
    }

    private void earthquakeAttack() {
        if (!(level() instanceof ServerLevel serverLevel)) return;

        // Create earthquake effect
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                BlockPos pos = blockPosition().offset(x, -1, z);
                if (random.nextFloat() < 0.3f && level().getBlockState(pos).is(Blocks.STONE)) {
                    serverLevel.sendParticles(
                        ParticleTypes.EXPLOSION,
                        pos.getX(), pos.getY() + 1, pos.getZ(),
                        1, 0, 0, 0, 0
                    );
                }
            }
        }

        playSound(SoundEvents.GENERIC_EXPLODE, 1.5F, 0.5F);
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
