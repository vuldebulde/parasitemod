package com.parasitemod.item;

import com.parasitemod.core.init.ModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ChitinousArmorItem extends ArmorItem {
    public ChitinousArmorItem(Type type) {
        super(ModArmorMaterials.CHITINOUS, type, new Properties());
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide && entity instanceof Player player) {
            // Check if player is wearing full set
            if (hasFullSet(player)) {
                // Grant resistance
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0, false, false));
                // Grant thorns-like effect (damage reflection)
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 100, 0, false, false));
            }
        }
        super.inventoryTick(stack, level, entity, slotId, isSelected);
    }

    private boolean hasFullSet(Player player) {
        ItemStack helmet = player.getInventory().armor.get(3);
        ItemStack chestplate = player.getInventory().armor.get(2);
        ItemStack leggings = player.getInventory().armor.get(1);
        ItemStack boots = player.getInventory().armor.get(0);

        return !helmet.isEmpty() && helmet.getItem() == ModItems.CHITINOUS_HELMET.get() &&
               !chestplate.isEmpty() && chestplate.getItem() == ModItems.CHITINOUS_CHESTPLATE.get() &&
               !leggings.isEmpty() && leggings.getItem() == ModItems.CHITINOUS_LEGGINGS.get() &&
               !boots.isEmpty() && boots.getItem() == ModItems.CHITINOUS_BOOTS.get();
    }
}
