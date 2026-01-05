package com.parasitemod.core.init;

import com.parasitemod.ParasiteMod;
import com.parasitemod.world.biome.ParasiticWastelandBiome;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * Biome registration for the Parasite Mod
 */
public class ModBiomes {
    public static final DeferredRegister<Biome> BIOMES =
        DeferredRegister.create(Registries.BIOME, ParasiteMod.MOD_ID);

    // Parasitic Wasteland - Phase 4-5 corrupted biome
    public static final RegistryObject<Biome> PARASITIC_WASTELAND = BIOMES.register(
        "parasitic_wasteland",
        ParasiticWastelandBiome::createBiome
    );

    // Resource key for biome identification
    public static final ResourceKey<Biome> PARASITIC_WASTELAND_KEY =
        ResourceKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(ParasiteMod.MOD_ID, "parasitic_wasteland"));
}
