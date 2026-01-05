package com.parasitemod.item;

import com.parasitemod.core.init.ModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class ChitinousGreatswordItem extends SwordItem {
    public ChitinousGreatswordItem() {
        super(CHITINOUS_TIER, 6, -2.8F, new Properties()); // Slower but more powerful
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        // Apply slowness to target
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));

        // Sweeping attack - damage nearby enemies
        if (!attacker.level().isClientSide) {
            Vec3 attackerPos = attacker.position();
            AABB searchBox = new AABB(attackerPos.add(-3, -1, -3), attackerPos.add(3, 2, 3));

            List<LivingEntity> nearbyEntities = attacker.level().getEntitiesOfClass(
                LivingEntity.class, searchBox,
                entity -> entity != attacker && entity != target && entity.isAlive()
            );

            for (LivingEntity nearbyEntity : nearbyEntities) {
                // Deal 50% damage to nearby enemies
                nearbyEntity.hurt(attacker.damageSources().mobAttack(attacker), 4.0F);
                nearbyEntity.knockback(0.4F,
                    attacker.getX() - nearbyEntity.getX(),
                    attacker.getZ() - nearbyEntity.getZ());
            }
        }

        return super.hurtEnemy(stack, target, attacker);
    }

    public static final Tier CHITINOUS_TIER = new Tier() {
        @Override
        public int getUses() {
            return 1400;
        }

        @Override
        public float getSpeed() {
            return 8.0F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 4.0F;
        }

        @Override
        public int getLevel() {
            return 4;
        }

        @Override
        public int getEnchantmentValue() {
            return 18;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(ModItems.CHITINOUS_PLATE.get());
        }
    };
}
