package com.parasitemod.core.init;

import com.parasitemod.ParasiteMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ParasiteMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> PARASITE_TAB = CREATIVE_MODE_TABS.register("parasite_tab",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + ParasiteMod.MOD_ID + ".parasite_tab"))
            .icon(() -> ModItems.PARASITIC_INGOT.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                // Ores
                output.accept(ModItems.PARASITIC_ORE.get());
                output.accept(ModItems.DEEPSLATE_PARASITIC_ORE.get());

                // Materials
                output.accept(ModItems.RAW_PARASITIC_ORE.get());
                output.accept(ModItems.PARASITIC_INGOT.get());

                // Tools
                output.accept(ModItems.PARASITIC_SWORD.get());
                output.accept(ModItems.PARASITIC_PICKAXE.get());
                output.accept(ModItems.PARASITIC_AXE.get());
                output.accept(ModItems.PARASITIC_SHOVEL.get());
                output.accept(ModItems.PARASITIC_HOE.get());

                // Armor
                output.accept(ModItems.PARASITIC_HELMET.get());
                output.accept(ModItems.PARASITIC_CHESTPLATE.get());
                output.accept(ModItems.PARASITIC_LEGGINGS.get());
                output.accept(ModItems.PARASITIC_BOOTS.get());

                // Spawn Eggs
                output.accept(ModItems.PARASITIC_ZOMBIE_SPAWN_EGG.get());
                output.accept(ModItems.SCOUT_SPAWN_EGG.get());
            })
            .build());
}
