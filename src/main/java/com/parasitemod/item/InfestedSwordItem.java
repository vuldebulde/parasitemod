package com.parasitemod.item;

import com.parasitemod.core.init.ModItems;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;

public class InfestedSwordItem extends SwordItem {
    private static final ForgeTier INFESTED_TIER = new ForgeTier(
        3,                                           // Mining level  
        2200,                                        // Durability
        9.5F,                                        // Mining speed
        5,                                           // Attack damage bonus
        18,                                          // Enchantability
        null,                                        // Tag
        () -> Ingredient.of(ModItems.PARASITIC_INGOT.get())
    );

    public InfestedSwordItem() {
        super(INFESTED_TIER, new Properties().attributes(SwordItem.createAttributes(INFESTED_TIER, 3, -2.4F)));
    }
}
