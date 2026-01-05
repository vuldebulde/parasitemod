package com.parasitemod.item;

import net.minecraft.world.item.HoeItem;

public class ParasiticHoeItem extends HoeItem {
    public ParasiticHoeItem() {
        super(ModTiers.PARASITIC, new Properties()
            .attributes(HoeItem.createAttributes(ModTiers.PARASITIC, 0.0F, -3.0F)));
    }
}
