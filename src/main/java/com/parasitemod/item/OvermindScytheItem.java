package com.parasitemod.item;

import com.parasitemod.core.init.ModEntities;
import com.parasitemod.core.init.ModItems;
import com.parasitemod.entity.InfectedHumanoidEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.BlockPos;

public class OvermindScytheItem extends SwordItem {
    public OvermindScytheItem() {
        super(OVERMIND_TIER, 7, -2.0F, new Properties().fireResistant());
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        // Life Steal: Heal 30% of damage dealt
        if (attacker instanceof Player player) {
            float healAmount = 3.0F; // Heal 1.5 hearts per hit
            player.heal(healAmount);
        }

        // Summon infected minion on kill
        if (target.getHealth() <= 0 && !target.level().isClientSide) {
            summonInfectedMinion(target, attacker);
        }

        return super.hurtEnemy(stack, target, attacker);
    }

    private void summonInfectedMinion(LivingEntity killedEntity, LivingEntity killer) {
        if (killer.level() instanceof ServerLevel serverLevel && killer.getRandom().nextFloat() < 0.3F) {
            BlockPos spawnPos = killedEntity.blockPosition();

            InfectedHumanoidEntity minion = ModEntities.INFECTED_HUMANOID.get().create(serverLevel);
            if (minion != null) {
                minion.moveTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, 0.0F, 0.0F);

                // Make minion friendly to killer
                if (killer instanceof Player) {
                    minion.setPersistenceRequired();
                }

                serverLevel.addFreshEntity(minion);
                serverLevel.playSound(null, spawnPos, SoundEvents.ZOMBIE_VILLAGER_CONVERTED,
                    SoundSource.HOSTILE, 1.0F, 0.7F);
            }
        }
    }

    public static final Tier OVERMIND_TIER = new Tier() {
        @Override
        public int getUses() {
            return 2500;
        }

        @Override
        public float getSpeed() {
            return 10.0F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 5.0F;
        }

        @Override
        public int getLevel() {
            return 5;
        }

        @Override
        public int getEnchantmentValue() {
            return 22;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(ModItems.OVERMIND_CORE.get());
        }
    };
}
