package com.parasitemod.entity;

import com.parasitemod.hivemind.ParasiteHiveMind;
import com.parasitemod.hivemind.ScoutReport;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.UUID;

/**
 * Scout mob - Stealthy intelligence gatherer for the hive mind
 * Does not attack, focuses on observation and reporting
 */
public class ScoutEntity extends Monster {

    private Player targetPlayer;
    private int observationTicks = 0;
    private int reportCooldown = 0;
    private UUID scoutId;

    // Scout behavior constants
    private static final int OBSERVATION_DISTANCE = 20; // Blocks
    private static final int MIN_OBSERVATION_TIME = 100; // 5 seconds
    private static final int REPORT_INTERVAL = 600; // 30 seconds
    private static final int STEALTH_DURATION = 200; // 10 seconds

    public ScoutEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.scoutId = UUID.randomUUID();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)  // Very fragile
                .add(Attributes.MOVEMENT_SPEED, 0.4D)  // Fast
                .add(Attributes.ATTACK_DAMAGE, 2.0D)  // Weak attack
                .add(Attributes.FOLLOW_RANGE, 32.0D)  // Long detection range
                .add(Attributes.ARMOR, 0.0D);  // No armor
    }

    @Override
    protected void registerGoals() {
        // Scouts flee from players if detected
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 6.0F, 1.5D, 1.8D));

        // Observe players from distance (custom goal would go here)
        // For now, using basic follow behavior

        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide()) {
            // Apply stealth (invisibility) periodically
            if (this.tickCount % STEALTH_DURATION == 0) {
                this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, STEALTH_DURATION, 0, false, false));
            }

            // Find nearby player to observe
            if (targetPlayer == null || !targetPlayer.isAlive() || targetPlayer.distanceTo(this) > OBSERVATION_DISTANCE) {
                targetPlayer = this.level().getNearestPlayer(this, OBSERVATION_DISTANCE);
            }

            // Observe player
            if (targetPlayer != null && targetPlayer.distanceTo(this) <= OBSERVATION_DISTANCE) {
                observationTicks++;

                // Submit report periodically
                if (reportCooldown <= 0 && observationTicks >= MIN_OBSERVATION_TIME) {
                    submitReport();
                    reportCooldown = REPORT_INTERVAL;
                    observationTicks = 0;
                }
            } else {
                observationTicks = 0;
            }

            // Decrease report cooldown
            if (reportCooldown > 0) {
                reportCooldown--;
            }
        }
    }

    /**
     * Submit intelligence report to hive mind
     */
    private void submitReport() {
        if (targetPlayer == null || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        ParasiteHiveMind hiveMind = ParasiteHiveMind.get(serverLevel);

        BlockPos playerPos = targetPlayer.blockPosition();

        // Gather intelligence
        ScoutReport report = new ScoutReport(
                targetPlayer.getUUID(),
                scoutId,
                playerPos,
                serverLevel.getGameTime()
        );

        // Detect if player is in a base (look for nearby player-placed blocks)
        boolean inBase = detectBase(playerPos);
        report.inBase(inBase);

        // Detect walls
        boolean hasWalls = detectWalls(playerPos);
        report.withWalls(hasWalls);

        // Count reinforced blocks (simplified - would check for actual reinforced blocks)
        int reinforcedCount = 0; // TODO: Actual detection
        report.withReinforcedBlocks(reinforcedCount);

        // Detect activity
        String activity = detectActivity();
        report.withActivity(activity);

        // Count nearby mobs
        long hostileMobs = this.level().getEntitiesOfClass(Monster.class,
                this.getBoundingBox().inflate(16.0)).size();
        long passiveMobs = this.level().getEntitiesOfClass(net.minecraft.world.entity.animal.Animal.class,
                this.getBoundingBox().inflate(16.0)).size();
        report.withNearbyMobs((int) hostileMobs, (int) passiveMobs);

        // Check if underground
        boolean underground = playerPos.getY() < 60;
        report.underground(underground);

        // Submit to hive mind
        hiveMind.submitScoutReport(report);

        // Debug log
        System.out.println("[Scout] Submitted report on player " + targetPlayer.getName().getString());
    }

    /**
     * Detect if player is in a base (has blocks around them)
     */
    private boolean detectBase(BlockPos playerPos) {
        int blockCount = 0;

        // Check 5x5 area around player
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                BlockPos checkPos = playerPos.offset(x, 0, z);
                if (!this.level().getBlockState(checkPos).isAir()) {
                    blockCount++;
                }
            }
        }

        // If more than 10 blocks, likely in a base
        return blockCount > 10;
    }

    /**
     * Detect if player has walls
     */
    private boolean detectWalls(BlockPos playerPos) {
        // Check for vertical structures nearby
        int wallBlocks = 0;

        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                // Check if there's a vertical column of blocks
                int verticalCount = 0;
                for (int y = 0; y <= 3; y++) {
                    BlockPos checkPos = playerPos.offset(x, y, z);
                    if (!this.level().getBlockState(checkPos).isAir()) {
                        verticalCount++;
                    }
                }
                if (verticalCount >= 3) {
                    wallBlocks++;
                }
            }
        }

        return wallBlocks >= 5;
    }

    /**
     * Detect what the player is doing
     */
    private String detectActivity() {
        if (targetPlayer == null) {
            return "unknown";
        }

        // Simplified detection
        if (targetPlayer.getY() < 50) {
            return "mining";
        }

        if (targetPlayer.isSprinting()) {
            return "exploring";
        }

        return "idle";
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        // Don't despawn - scouts are valuable
        return false;
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }
}
