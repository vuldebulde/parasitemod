package com.parasitemod.item;

import com.parasitemod.core.init.ModItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;

public class OvermindScytheItem extends SwordItem {
    private static final ForgeTier OVERMIND_TIER = new ForgeTier(
        4,                                           // Mining level (netherite+)
        3000,                                        // Durability
        12.0F,                                       // Mining speed
        8,                                           // Attack damage bonus
        25,                                          // Enchantability
        null,                                        // Tag
        () -> Ingredient.of(ModItems.PARASITIC_INGOT.get())
    );

    public OvermindScytheItem() {
        super(OVERMIND_TIER, new Properties()
            .attributes(SwordItem.createAttributes(OVERMIND_TIER, 8, -2.8F))
            .fireResistant());
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        // Life steal: heal attacker for 20% of max health damage
        if (attacker instanceof Player player) {
            float healAmount = 2.0F; // Heal 1 heart per hit
            player.heal(healAmount);
        }
        return super.hurtEnemy(stack, target, attacker);
    }
}
