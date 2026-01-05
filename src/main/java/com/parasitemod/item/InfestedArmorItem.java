package com.parasitemod.item;

import com.parasitemod.core.init.ModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;

public class InfestedArmorItem extends ArmorItem {
    public InfestedArmorItem(Type type) {
        super(INFESTED_ARMOR_MATERIAL, type, new Properties());
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide && entity instanceof Player player) {
            // Check if player is wearing full set
            if (hasFullSet(player)) {
                // Grant regeneration
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, false, false));
                // Grant poison resistance
                player.addEffect(new MobEffectInstance(MobEffects.POISON, 100, -1, false, false));
            }
        }
        super.inventoryTick(stack, level, entity, slotId, isSelected);
    }

    private boolean hasFullSet(Player player) {
        ItemStack helmet = player.getInventory().armor.get(3);
        ItemStack chestplate = player.getInventory().armor.get(2);
        ItemStack leggings = player.getInventory().armor.get(1);
        ItemStack boots = player.getInventory().armor.get(0);

        return !helmet.isEmpty() && helmet.getItem() == ModItems.INFESTED_HELMET.get() &&
               !chestplate.isEmpty() && chestplate.getItem() == ModItems.INFESTED_CHESTPLATE.get() &&
               !leggings.isEmpty() && leggings.getItem() == ModItems.INFESTED_LEGGINGS.get() &&
               !boots.isEmpty() && boots.getItem() == ModItems.INFESTED_BOOTS.get();
    }

    public static final ArmorMaterial INFESTED_ARMOR_MATERIAL = new ArmorMaterial() {
        @Override
        public int getDurabilityForType(ArmorItem.Type type) {
            return switch (type) {
                case BOOTS -> 350;
                case LEGGINGS -> 400;
                case CHESTPLATE -> 420;
                case HELMET -> 330;
                default -> 0;
            };
        }

        @Override
        public int getDefenseForType(ArmorItem.Type type) {
            return switch (type) {
                case BOOTS -> 3;
                case LEGGINGS -> 6;
                case CHESTPLATE -> 8;
                case HELMET -> 3;
                default -> 0;
            };
        }

        @Override
        public int getEnchantmentValue() {
            return 15;
        }

        @Override
        public SoundEvent getEquipSound() {
            return SoundEvents.ARMOR_EQUIP_LEATHER;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(ModItems.INFESTED_INGOT.get());
        }

        @Override
        public String getName() {
            return "infested";
        }

        @Override
        public float getToughness() {
            return 2.0F;
        }

        @Override
        public float getKnockbackResistance() {
            return 0.1F;
        }
    };
}
