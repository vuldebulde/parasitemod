package com.parasitemod.item;

import net.minecraft.world.item.ShovelItem;

public class ParasiticShovelItem extends ShovelItem {
    public ParasiticShovelItem() {
        super(ModTiers.PARASITIC, new Properties()
            .attributes(ShovelItem.createAttributes(ModTiers.PARASITIC, 1.5F, -3.0F)));
    }
}
