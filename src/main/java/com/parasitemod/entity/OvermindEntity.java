package com.parasitemod.entity;

import com.parasitemod.core.init.ModEntities;
import com.parasitemod.sounds.ModSounds;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/**
 * Overmind - Final Boss
 *
 * 3-phase ultimate challenge
 * Controls all parasites, corrupts environment, summons reinforcements
 */
public class OvermindEntity extends Monster {

    private final ServerBossEvent bossEvent =
        new ServerBossEvent(Component.literal("THE OVERMIND"), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_12);

    private int phase = 1;
    private int summonCooldown = 0;
    private int corruptionCooldown = 0;
    private int controlPulseCooldown = 0;

    public OvermindEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 500; // Massive reward
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 1000.0D) // Final boss HP
            .add(Attributes.MOVEMENT_SPEED, 0.2D)
            .add(Attributes.ATTACK_DAMAGE, 25.0D)
            .add(Attributes.ARMOR, 30.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
            .add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    public void tick() {
        super.tick();

        if (!level().isClientSide) {
            bossEvent.setProgress(getHealth() / getMaxHealth());
            updatePhase();

            if (summonCooldown > 0) summonCooldown--;
            if (corruptionCooldown > 0) corruptionCooldown--;
            if (controlPulseCooldown > 0) controlPulseCooldown--;

            // Phase 1: Summon minions
            if (phase == 1 && summonCooldown <= 0) {
                summonElites();
                summonCooldown = 150;
            }

            // Phase 2: Environmental corruption
            if (phase == 2 && corruptionCooldown <= 0) {
                corruptEnvironment();
                corruptionCooldown = 100;
            }

            // Phase 3: Full power - control all nearby infected
            if (phase == 3 && controlPulseCooldown <= 0) {
                hiveMindPulse();
                controlPulseCooldown = 80;
            }
        }
    }

    private void updatePhase() {
        float healthPercent = getHealth() / getMaxHealth();

        if (healthPercent < 0.25f && phase < 3) {
            enterPhase3();
        } else if (healthPercent < 0.60f && phase < 2) {
            enterPhase2();
        }
    }

    private void enterPhase2() {
        phase = 2;
        bossEvent.setColor(BossEvent.BossBarColor.RED);
        playSound(ModSounds.WORLD_SCREAM.get(), 3.0F, 0.5F);

        // Increase speed and damage
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.25D);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(35.0D);

        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                ParticleTypes.EXPLOSION_EMITTER,
                getX(), getY() + 2, getZ(),
                20, 3, 3, 3, 0
            );
        }
    }

    private void enterPhase3() {
        phase = 3;
        bossEvent.setColor(BossEvent.BossBarColor.PURPLE);
        bossEvent.setName(Component.literal("THE OVERMIND - FINAL FORM"));
        playSound(ModSounds.WORLD_SCREAM.get(), 5.0F, 0.3F);

        // Maximum power
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.30D);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(50.0D);

        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                ParticleTypes.EXPLOSION_EMITTER,
                getX(), getY() + 2, getZ(),
                50, 5, 5, 5, 0
            );
        }
    }

    private void summonElites() {
        if (!(level() instanceof ServerLevel serverLevel)) return;

        playSound(ModSounds.HIVE_MIND_CALL.get(), 2.0F, 0.7F);

        // Summon elite infected
        for (int i = 0; i < 3; i++) {
            EntityType<?> type = switch (random.nextInt(4)) {
                case 0 -> ModEntities.INFECTED_HUMANOID.get();
                case 1 -> ModEntities.OBLITERATOR.get();
                case 2 -> ModEntities.BURROWER.get();
                default -> ModEntities.CULSHERS.get();
            };

            if (type.create(serverLevel) instanceof Monster elite) {
                BlockPos spawnPos = blockPosition().offset(
                    random.nextInt(15) - 7,
                    0,
                    random.nextInt(15) - 7
                );

                elite.moveTo(spawnPos.getX(), spawnPos.getY(), spawnPos.getZ(), 0, 0);
                serverLevel.addFreshEntity(elite);

                serverLevel.sendParticles(
                    ParticleTypes.PORTAL,
                    spawnPos.getX(), spawnPos.getY() + 1, spawnPos.getZ(),
                    20, 0.5, 0.5, 0.5, 0.1
                );
            }
        }
    }

    private void corruptEnvironment() {
        if (!(level() instanceof ServerLevel serverLevel)) return;

        playSound(ModSounds.CHUNK_CORRUPTION_START.get(), 1.5F, 0.6F);

        // Corrupt blocks in radius
        for (int x = -8; x <= 8; x++) {
            for (int z = -8; z <= 8; z++) {
                for (int y = -2; y <= 2; y++) {
                    if (random.nextFloat() < 0.1f) {
                        BlockPos pos = blockPosition().offset(x, y, z);

                        if (level().getBlockState(pos).is(Blocks.GRASS_BLOCK)) {
                            level().setBlock(pos, com.parasitemod.core.init.ModBlocks.CORRUPTED_GRASS.get().defaultBlockState(), 3);
                        } else if (level().getBlockState(pos).is(Blocks.DIRT)) {
                            level().setBlock(pos, com.parasitemod.core.init.ModBlocks.INFECTED_DIRT.get().defaultBlockState(), 3);
                        }
                    }
                }
            }
        }
    }

    private void hiveMindPulse() {
        if (!(level() instanceof ServerLevel serverLevel)) return;

        playSound(ModSounds.HIVE_MIND_CALL.get(), 3.0F, 0.5F);

        // Heal and empower all nearby infected
        for (Monster infected : serverLevel.getEntitiesOfClass(
            Monster.class,
            getBoundingBox().inflate(32.0)
        )) {
            if (infected != this && (
                infected instanceof InfectedHumanoidEntity ||
                infected instanceof ParasiticZombieEntity ||
                infected instanceof BurrowerEntity
            )) {
                infected.heal(10.0f);
                infected.setTarget(getTarget());

                serverLevel.sendParticles(
                    ParticleTypes.WITCH,
                    infected.getX(), infected.getY() + 1, infected.getZ(),
                    5, 0.3, 0.3, 0.3, 0.1
                );
            }
        }

        // AOE damage to players
        for (LivingEntity entity : level().getEntitiesOfClass(
            LivingEntity.class,
            getBoundingBox().inflate(16.0)
        )) {
            if (entity != this && entity instanceof net.minecraft.world.entity.player.Player) {
                entity.hurt(damageSources().magic(), 15.0f);
            }
        }

        serverLevel.sendParticles(
            ParticleTypes.SONIC_BOOM,
            getX(), getY() + 2, getZ(),
            1, 0, 0, 0, 0
        );
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // Phase 3: Reduced damage taken
        if (phase == 3) {
            amount *= 0.7f;
        }
        return super.hurt(source, amount);
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);

        // Epic death sequence
        if (!level().isClientSide && level() instanceof ServerLevel serverLevel) {
            playSound(ModSounds.WORLD_SCREAM.get(), 5.0F, 0.1F);

            serverLevel.sendParticles(
                ParticleTypes.EXPLOSION_EMITTER,
                getX(), getY() + 2, getZ(),
                100, 10, 10, 10, 0.5
            );

            // Clear all infected in radius
            for (Monster infected : serverLevel.getEntitiesOfClass(
                Monster.class,
                getBoundingBox().inflate(64.0)
            )) {
                if (infected instanceof InfectedHumanoidEntity ||
                    infected instanceof ParasiticZombieEntity ||
                    infected instanceof BurrowerEntity) {
                    infected.hurt(damageSources().magic(), 1000.0f);
                }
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
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return ModSounds.HIVE_MIND_CALL.get();
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.WORLD_SCREAM.get();
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return ModSounds.WORLD_SCREAM.get();
    }
}
