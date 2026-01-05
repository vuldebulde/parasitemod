package com.parasitemod.item;

import com.parasitemod.core.init.ModItems;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;

public class ChitinousArmorItem extends ArmorItem {
    public ChitinousArmorItem(Type type) {
        super(CHITINOUS_ARMOR_MATERIAL, type, new Properties());
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide && entity instanceof Player player) {
            // Check if player is wearing full set
            if (hasFullSet(player)) {
                // Grant resistance (extra protection)
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0, false, false));
            }
        }
        super.inventoryTick(stack, level, entity, slotId, isSelected);
    }

    /**
     * Called when the armor takes damage on behalf of the player
     * This is where we implement the thorns effect
     */
    public static void applyThornsEffect(LivingEntity wearer, Entity attacker) {
        if (attacker instanceof LivingEntity livingAttacker && wearer instanceof Player player) {
            if (hasFullSet(player)) {
                // Deal thorns damage back to attacker (2.5 hearts)
                livingAttacker.hurt(wearer.damageSources().thorns(wearer), 5.0F);
            }
        }
    }

    private static boolean hasFullSet(Player player) {
        ItemStack helmet = player.getInventory().armor.get(3);
        ItemStack chestplate = player.getInventory().armor.get(2);
        ItemStack leggings = player.getInventory().armor.get(1);
        ItemStack boots = player.getInventory().armor.get(0);

        return !helmet.isEmpty() && helmet.getItem() == ModItems.CHITINOUS_HELMET.get() &&
               !chestplate.isEmpty() && chestplate.getItem() == ModItems.CHITINOUS_CHESTPLATE.get() &&
               !leggings.isEmpty() && leggings.getItem() == ModItems.CHITINOUS_LEGGINGS.get() &&
               !boots.isEmpty() && boots.getItem() == ModItems.CHITINOUS_BOOTS.get();
    }

    public static final ArmorMaterial CHITINOUS_ARMOR_MATERIAL = new ArmorMaterial() {
        @Override
        public int getDurabilityForType(ArmorItem.Type type) {
            return switch (type) {
                case BOOTS -> 500;
                case LEGGINGS -> 550;
                case CHESTPLATE -> 600;
                case HELMET -> 480;
                default -> 0;
            };
        }

        @Override
        public int getDefenseForType(ArmorItem.Type type) {
            return switch (type) {
                case BOOTS -> 4;
                case LEGGINGS -> 7;
                case CHESTPLATE -> 9;
                case HELMET -> 4;
                default -> 0;
            };
        }

        @Override
        public int getEnchantmentValue() {
            return 18;
        }

        @Override
        public SoundEvent getEquipSound() {
            return SoundEvents.ARMOR_EQUIP_TURTLE;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(ModItems.CHITINOUS_PLATE.get());
        }

        @Override
        public String getName() {
            return "chitinous";
        }

        @Override
        public float getToughness() {
            return 4.0F;
        }

        @Override
        public float getKnockbackResistance() {
            return 0.2F;
        }
    };
}
