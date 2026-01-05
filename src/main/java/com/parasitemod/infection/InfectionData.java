package com.parasitemod.infection;

import com.parasitemod.infection.behavior.MutationBehaviorManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.util.INBTSerializable;

public class InfectionData implements INBTSerializable<CompoundTag> {
    private MutationTier mutationTier = MutationTier.HEALTHY;
    private int mutationProgress = 0;
    private InfectionSource source = InfectionSource.UNKNOWN;
    private boolean isImmune = false;

    // Constants
    public static final int TICKS_PER_TIER = 24000; // 1 Minecraft day (20 minutes)

    // Empty constructor for capability system
    public InfectionData() {
    }

    /**
     * Tick method called every game tick to progress mutation
     */
    public void tick(LivingEntity entity) {
        if (isImmune || mutationTier == MutationTier.FULLY_PARASITIC) {
            return;
        }

        // Increment mutation progress if infected
        if (mutationTier != MutationTier.HEALTHY) {
            mutationProgress++;

            // Check if ready to advance to next tier
            if (mutationProgress >= TICKS_PER_TIER) {
                progressMutation(entity);
            }
        }
    }

    /**
     * Progress to the next mutation tier
     */
    public void progressMutation(LivingEntity entity) {
        if (mutationTier == MutationTier.FULLY_PARASITIC) {
            return;
        }

        mutationTier = mutationTier.next();
        mutationProgress = 0;

        // Apply tier effects when advancing
        applyTierEffects(entity);
    }

    /**
     * Infect the entity (set to tier 1 if healthy)
     */
    public void infect(InfectionSource source) {
        if (isImmune || mutationTier != MutationTier.HEALTHY) {
            return;
        }

        this.mutationTier = MutationTier.EXPOSED;
        this.source = source;
        this.mutationProgress = 0;
    }

    /**
     * Cure/reduce infection tier
     */
    public void reduceTier(int amount) {
        for (int i = 0; i < amount; i++) {
            if (mutationTier == MutationTier.HEALTHY) {
                break;
            }
            mutationTier = mutationTier.previous();
        }
        mutationProgress = 0;
    }

    /**
     * Completely cure the entity
     */
    public void cure() {
        this.mutationTier = MutationTier.HEALTHY;
        this.mutationProgress = 0;
        this.source = InfectionSource.UNKNOWN;
    }

    /**
     * Apply effects based on current mutation tier
     */
    private void applyTierEffects(LivingEntity entity) {
        if (entity.level().isClientSide) {
            return; // Only apply on server
        }

        // Debug log
        System.out.println(entity.getName().getString() + " mutated to " + mutationTier.getName());

        // Apply behavior changes based on tier
        MutationBehaviorManager.applyBehaviorForTier(entity, mutationTier);

        // Apply stat modifiers (health, damage, speed)
        applyStatModifiers(entity);
    }

    /**
     * Apply stat multipliers based on mutation tier
     */
    private void applyStatModifiers(LivingEntity entity) {
        // Note: Stat modifications are complex in Minecraft and typically done via attributes
        // For now, we handle this in a simplified way
        // Proper implementation would use AttributeModifiers

        float healthMult = mutationTier.getHealthMultiplier();
        if (healthMult > 0) {
            float newMaxHealth = entity.getMaxHealth() * (1.0f + healthMult);
            // Note: Actual attribute modification would be better here
            // This is a simplified approach
        }

        // Speed and damage multipliers are handled in attack/movement code
        // See InfectionHelper.getDamageMultiplier() and getSpeedMultiplier()
    }

    // Getters and Setters

    public MutationTier getMutationTier() {
        return mutationTier;
    }

    public void setMutationTier(MutationTier tier) {
        this.mutationTier = tier;
    }

    public int getMutationProgress() {
        return mutationProgress;
    }

    public void setMutationProgress(int progress) {
        this.mutationProgress = progress;
    }

    public InfectionSource getSource() {
        return source;
    }

    public void setSource(InfectionSource source) {
        this.source = source;
    }

    public boolean isImmune() {
        return isImmune;
    }

    public void setImmune(boolean immune) {
        this.isImmune = immune;
    }

    public boolean isInfected() {
        return mutationTier != MutationTier.HEALTHY;
    }

    public int getTierLevel() {
        return mutationTier.getTier();
    }

    public float getProgressPercent() {
        if (mutationTier == MutationTier.FULLY_PARASITIC) {
            return 100.0f;
        }
        return (mutationProgress / (float) TICKS_PER_TIER) * 100.0f;
    }

    // NBT Serialization for saving/loading

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("mutationTier", mutationTier.getTier());
        tag.putInt("mutationProgress", mutationProgress);
        tag.putString("source", source.name());
        tag.putBoolean("isImmune", isImmune);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        this.mutationTier = MutationTier.fromTier(tag.getInt("mutationTier"));
        this.mutationProgress = tag.getInt("mutationProgress");
        this.source = InfectionSource.valueOf(tag.getString("source"));
        this.isImmune = tag.getBoolean("isImmune");
    }

    // Copy method for respawn/dimension change
    public void copyFrom(InfectionData other) {
        this.mutationTier = other.mutationTier;
        this.mutationProgress = other.mutationProgress;
        this.source = other.source;
        this.isImmune = other.isImmune;
    }
}
