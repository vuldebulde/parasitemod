package com.parasitemod.item;

import com.parasitemod.core.init.ModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

public class InfestedSwordItem extends SwordItem {
    public InfestedSwordItem() {
        super(INFESTED_TIER, 5, -2.4F, new Properties());
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        // Apply poison effect
        target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1)); // 5 seconds poison II

        // 30% chance to apply weakness
        if (attacker.getRandom().nextFloat() < 0.3F) {
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
        }

        return super.hurtEnemy(stack, target, attacker);
    }

    public static final Tier INFESTED_TIER = new Tier() {
        @Override
        public int getUses() {
            return 800;
        }

        @Override
        public float getSpeed() {
            return 7.0F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 3.0F;
        }

        @Override
        public int getLevel() {
            return 3;
        }

        @Override
        public int getEnchantmentValue() {
            return 15;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(ModItems.INFESTED_INGOT.get());
        }
    };
}
