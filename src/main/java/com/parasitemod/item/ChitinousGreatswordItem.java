package com.parasitemod.item;

import com.parasitemod.core.init.ModItems;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;

public class ChitinousGreatswordItem extends SwordItem {
    private static final ForgeTier CHITINOUS_TIER = new ForgeTier(
        3,                                           // Mining level
        2500,                                        // Durability
        10.0F,                                       // Mining speed
        6,                                           // Attack damage bonus
        20,                                          // Enchantability
        null,                                        // Tag
        () -> Ingredient.of(ModItems.PARASITIC_INGOT.get())
    );

    public ChitinousGreatswordItem() {
        super(CHITINOUS_TIER, new Properties().attributes(SwordItem.createAttributes(CHITINOUS_TIER, 6, -2.6F)));
    }
}
