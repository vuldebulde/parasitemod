package com.parasitemod.item;

import com.parasitemod.infection.InfectionHelper;
import com.parasitemod.infection.InfectionSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;

public class ParasiticSwordItem extends SwordItem {
    public ParasiticSwordItem() {
        super(ModTiers.PARASITIC, new Properties()
            .attributes(SwordItem.createAttributes(ModTiers.PARASITIC, 3, -2.4F)));
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        // Apply poison effect to simulate infection
        target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));

        // Lifesteal effect - heal attacker slightly
        if (attacker.getHealth() < attacker.getMaxHealth()) {
            attacker.heal(1.0F);
        }

        // Infect the target with parasites
        if (!target.level().isClientSide()) {
            InfectionHelper.infectEntity(target, InfectionSource.PLAYER_WEAPON);
        }

        return super.hurtEnemy(stack, target, attacker);
    }
}
