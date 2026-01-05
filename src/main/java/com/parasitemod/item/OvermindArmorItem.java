package com.parasitemod.item;

import com.parasitemod.core.init.ModEntities;
import com.parasitemod.core.init.ModItems;
import com.parasitemod.entity.InfectedHumanoidEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;

public class OvermindArmorItem extends ArmorItem {
    private static final int SUMMON_COOLDOWN = 600; // 30 seconds
    private static int summonTimer = 0;

    public OvermindArmorItem(Type type) {
        super(OVERMIND_ARMOR_MATERIAL, type, new Properties().fireResistant());
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide && entity instanceof Player player) {
            // Check if player is wearing full set
            if (hasFullSet(player)) {
                // Grant powerful effects
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 1, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 100, 0, false, false));

                // Hive Mind: Summon minions when in combat
                summonTimer++;
                if (summonTimer >= SUMMON_COOLDOWN && player.getLastHurtByMob() != null) {
                    summonMinion(player, (ServerLevel) level);
                    summonTimer = 0;
                }
            }
        }
        super.inventoryTick(stack, level, entity, slotId, isSelected);
    }

    /**
     * Life Steal: Heal player when they deal damage
     */
    public static void applyLifeSteal(Player player, float damageDealt) {
        if (hasFullSet(player)) {
            float healAmount = damageDealt * 0.3F; // Heal 30% of damage dealt
            player.heal(healAmount);
        }
    }

    /**
     * Damage Reflection: Reflect damage back to attacker
     */
    public static void applyDamageReflection(LivingEntity wearer, Entity attacker, float damageReceived) {
        if (attacker instanceof LivingEntity livingAttacker && wearer instanceof Player player) {
            if (hasFullSet(player)) {
                // Reflect 40% of damage back
                float reflectedDamage = damageReceived * 0.4F;
                livingAttacker.hurt(wearer.damageSources().thorns(wearer), reflectedDamage);

                // Visual effect
                wearer.level().playSound(null, wearer.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE,
                    net.minecraft.sounds.SoundSource.PLAYERS, 0.5F, 1.5F);
            }
        }
    }

    /**
     * Hive Mind: Summon an infected minion to help in combat
     */
    private void summonMinion(Player player, ServerLevel level) {
        BlockPos spawnPos = player.blockPosition().offset(
            player.getRandom().nextInt(5) - 2,
            0,
            player.getRandom().nextInt(5) - 2
        );

        InfectedHumanoidEntity minion = ModEntities.INFECTED_HUMANOID.get().create(level);
        if (minion != null) {
            minion.moveTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5,
                0.0F, 0.0F);

            // Set the minion to help the player
            if (player.getLastHurtByMob() != null) {
                minion.setTarget(player.getLastHurtByMob());
            }

            // Make minion friendly to player (won't attack player)
            minion.setPersistenceRequired();

            level.addFreshEntity(minion);
            level.playSound(null, spawnPos, SoundEvents.WITHER_SPAWN,
                net.minecraft.sounds.SoundSource.PLAYERS, 0.3F, 2.0F);
        }
    }

    private static boolean hasFullSet(Player player) {
        ItemStack helmet = player.getInventory().armor.get(3);
        ItemStack chestplate = player.getInventory().armor.get(2);
        ItemStack leggings = player.getInventory().armor.get(1);
        ItemStack boots = player.getInventory().armor.get(0);

        return !helmet.isEmpty() && helmet.getItem() == ModItems.OVERMIND_HELMET.get() &&
               !chestplate.isEmpty() && chestplate.getItem() == ModItems.OVERMIND_CHESTPLATE.get() &&
               !leggings.isEmpty() && leggings.getItem() == ModItems.OVERMIND_LEGGINGS.get() &&
               !boots.isEmpty() && boots.getItem() == ModItems.OVERMIND_BOOTS.get();
    }

    public static final ArmorMaterial OVERMIND_ARMOR_MATERIAL = new ArmorMaterial() {
        @Override
        public int getDurabilityForType(ArmorItem.Type type) {
            return switch (type) {
                case BOOTS -> 700;
                case LEGGINGS -> 750;
                case CHESTPLATE -> 800;
                case HELMET -> 680;
                default -> 0;
            };
        }

        @Override
        public int getDefenseForType(ArmorItem.Type type) {
            return switch (type) {
                case BOOTS -> 5;
                case LEGGINGS -> 8;
                case CHESTPLATE -> 10;
                case HELMET -> 5;
                default -> 0;
            };
        }

        @Override
        public int getEnchantmentValue() {
            return 22;
        }

        @Override
        public SoundEvent getEquipSound() {
            return SoundEvents.ARMOR_EQUIP_NETHERITE;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(ModItems.OVERMIND_CORE.get());
        }

        @Override
        public String getName() {
            return "overmind";
        }

        @Override
        public float getToughness() {
            return 6.0F;
        }

        @Override
        public float getKnockbackResistance() {
            return 0.3F;
        }
    };
}
