package com.parasitemod.entity;

import com.parasitemod.infection.InfectionHelper;
import com.parasitemod.infection.InfectionSource;
import com.parasitemod.infection.MutationTier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;

public class ParasiticZombieEntity extends Zombie {

    public ParasiticZombieEntity(EntityType<? extends Zombie> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes()
                .add(Attributes.MAX_HEALTH, 25.0D)  // 5 more HP than normal zombie
                .add(Attributes.ATTACK_DAMAGE, 5.0D)  // Slightly stronger
                .add(Attributes.MOVEMENT_SPEED, 0.25D)  // Slightly slower
                .add(Attributes.ARMOR, 2.0D);  // Natural armor
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
    }

    @Override
    public void tick() {
        super.tick();

        // Ensure this zombie is always fully parasitic
        if (!this.level().isClientSide()) {
            InfectionHelper.getInfectionData(this).ifPresent(data -> {
                if (data.getMutationTier() != MutationTier.FULLY_PARASITIC) {
                    data.setMutationTier(MutationTier.FULLY_PARASITIC);
                }
            });
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean result = super.doHurtTarget(target);

        // Infect the target when attacking
        if (result && target instanceof net.minecraft.world.entity.LivingEntity living) {
            if (!this.level().isClientSide()) {
                InfectionHelper.infectEntity(living, InfectionSource.PARASITIC_ATTACK);
            }
        }

        return result;
    }

    @Override
    protected boolean isSunSensitive() {
        // Parasitic zombies are not affected by sunlight
        return false;
    }
}
