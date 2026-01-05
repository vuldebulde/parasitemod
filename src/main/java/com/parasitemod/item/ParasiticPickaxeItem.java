package com.parasitemod.item;

import net.minecraft.world.item.PickaxeItem;

public class ParasiticPickaxeItem extends PickaxeItem {
    public ParasiticPickaxeItem() {
        super(ModTiers.PARASITIC, new Properties()
            .attributes(PickaxeItem.createAttributes(ModTiers.PARASITIC, 1.0F, -2.8F)));
    }
}
