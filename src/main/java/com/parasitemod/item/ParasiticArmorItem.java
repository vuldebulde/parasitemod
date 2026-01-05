package com.parasitemod.item;

import net.minecraft.world.item.ArmorItem;

public class ParasiticArmorItem extends ArmorItem {
    public ParasiticArmorItem(Type type) {
        super(ModArmorMaterials.PARASITIC, type, new Properties().durability(type.getDurability(37)));
    }
}
