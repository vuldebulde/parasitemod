package com.parasitemod.item;

import com.parasitemod.ParasiteMod;
import com.parasitemod.core.init.ModItems;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

public class ModArmorMaterials {
    public static final Holder<ArmorMaterial> PARASITIC = register("parasitic",
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 3);
            map.put(ArmorItem.Type.LEGGINGS, 6);
            map.put(ArmorItem.Type.CHESTPLATE, 8);
            map.put(ArmorItem.Type.HELMET, 3);
            map.put(ArmorItem.Type.BODY, 11);
        }),
        15,
        SoundEvents.ARMOR_EQUIP_NETHERITE,
        3.0F,
        0.1F,
        () -> Ingredient.of(ModItems.PARASITIC_INGOT.get()));

    public static final Holder<ArmorMaterial> INFESTED = register("infested",
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 3);
            map.put(ArmorItem.Type.LEGGINGS, 6);
            map.put(ArmorItem.Type.CHESTPLATE, 8);
            map.put(ArmorItem.Type.HELMET, 3);
            map.put(ArmorItem.Type.BODY, 11);
        }),
        18,
        SoundEvents.ARMOR_EQUIP_NETHERITE,
        3.5F,
        0.15F,
        () -> Ingredient.of(ModItems.PARASITIC_INGOT.get()));

    public static final Holder<ArmorMaterial> CHITINOUS = register("chitinous",
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 4);
            map.put(ArmorItem.Type.LEGGINGS, 7);
            map.put(ArmorItem.Type.CHESTPLATE, 9);
            map.put(ArmorItem.Type.HELMET, 4);
            map.put(ArmorItem.Type.BODY, 12);
        }),
        20,
        SoundEvents.ARMOR_EQUIP_NETHERITE,
        4.0F,
        0.2F,
        () -> Ingredient.of(ModItems.PARASITIC_INGOT.get()));

    public static final Holder<ArmorMaterial> OVERMIND = register("overmind",
        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, 5);
            map.put(ArmorItem.Type.LEGGINGS, 8);
            map.put(ArmorItem.Type.CHESTPLATE, 10);
            map.put(ArmorItem.Type.HELMET, 5);
            map.put(ArmorItem.Type.BODY, 13);
        }),
        25,
        SoundEvents.ARMOR_EQUIP_NETHERITE,
        5.0F,
        0.3F,
        () -> Ingredient.of(ModItems.PARASITIC_INGOT.get()));

    private static Holder<ArmorMaterial> register(String name, EnumMap<ArmorItem.Type, Integer> defense,
                                                   int enchantmentValue, Holder<SoundEvent> equipSound,
                                                   float toughness, float knockbackResistance,
                                                   Supplier<Ingredient> repairIngredient) {
        List<ArmorMaterial.Layer> layers = List.of(
            new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(ParasiteMod.MOD_ID, name))
        );

        EnumMap<ArmorItem.Type, Integer> typeMap = new EnumMap<>(ArmorItem.Type.class);
        for (ArmorItem.Type type : ArmorItem.Type.values()) {
            typeMap.put(type, defense.get(type));
        }

        return Registry.registerForHolder(BuiltInRegistries.ARMOR_MATERIAL,
            ResourceLocation.fromNamespaceAndPath(ParasiteMod.MOD_ID, name),
            new ArmorMaterial(typeMap, enchantmentValue, equipSound, repairIngredient, layers,
                toughness, knockbackResistance));
    }
}
