package com.parasitemod.item;

import com.parasitemod.core.init.ModItems;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;

public class ModTiers {
    public static final Tier PARASITIC = new ForgeTier(
        3,                                           // Mining level (3 = diamond level)
        2000,                                        // Durability
        9.0F,                                        // Mining speed
        4.0F,                                        // Attack damage bonus
        15,                                          // Enchantability
        null,                                        // Tag
        () -> Ingredient.of(ModItems.PARASITIC_INGOT.get())
    );
}
