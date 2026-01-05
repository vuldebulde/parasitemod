package com.parasitemod.core.init;

import com.parasitemod.ParasiteMod;
import com.parasitemod.block.ParasiticOreBlock;
import com.parasitemod.blocks.InfectedDirtBlock;
import com.parasitemod.blocks.CorruptedGrassBlock;
import com.parasitemod.blocks.ParasiticStoneBlock;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
        DeferredRegister.create(ForgeRegistries.BLOCKS, ParasiteMod.MOD_ID);

    // Ore Blocks
    public static final RegistryObject<Block> PARASITIC_ORE = BLOCKS.register("parasitic_ore",
        () -> new ParasiticOreBlock());

    public static final RegistryObject<Block> DEEPSLATE_PARASITIC_ORE = BLOCKS.register("deepslate_parasitic_ore",
        () -> new ParasiticOreBlock());

    // Infected Blocks (Phase 4)
    public static final RegistryObject<Block> INFECTED_DIRT = BLOCKS.register("infected_dirt",
        () -> new InfectedDirtBlock());

    public static final RegistryObject<Block> CORRUPTED_GRASS = BLOCKS.register("corrupted_grass",
        () -> new CorruptedGrassBlock());

    public static final RegistryObject<Block> PARASITIC_STONE = BLOCKS.register("parasitic_stone",
        () -> new ParasiticStoneBlock());
}
