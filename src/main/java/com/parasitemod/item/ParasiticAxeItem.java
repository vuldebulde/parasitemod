package com.parasitemod.item;

import net.minecraft.world.item.AxeItem;

public class ParasiticAxeItem extends AxeItem {
    public ParasiticAxeItem() {
        super(ModTiers.PARASITIC, new Properties()
            .attributes(AxeItem.createAttributes(ModTiers.PARASITIC, 5.0F, -3.0F)));
    }
}
