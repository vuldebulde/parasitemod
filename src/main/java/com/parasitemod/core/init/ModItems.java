package com.parasitemod.core.init;

import com.parasitemod.ParasiteMod;
import com.parasitemod.item.*;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, ParasiteMod.MOD_ID);

    // Block Items
    public static final RegistryObject<Item> PARASITIC_ORE = ITEMS.register("parasitic_ore",
        () -> new BlockItem(ModBlocks.PARASITIC_ORE.get(), new Item.Properties()));

    public static final RegistryObject<Item> DEEPSLATE_PARASITIC_ORE = ITEMS.register("deepslate_parasitic_ore",
        () -> new BlockItem(ModBlocks.DEEPSLATE_PARASITIC_ORE.get(), new Item.Properties()));

    // Materials
    public static final RegistryObject<Item> PARASITIC_INGOT = ITEMS.register("parasitic_ingot",
        () -> new ParasiticIngotItem());

    public static final RegistryObject<Item> RAW_PARASITIC_ORE = ITEMS.register("raw_parasitic_ore",
        () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> PARASITIC_ESSENCE = ITEMS.register("parasitic_essence",
        () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> PARASITIC_FLESH = ITEMS.register("parasitic_flesh",
        () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> PARASITIC_CHITIN = ITEMS.register("parasitic_chitin",
        () -> new Item(new Item.Properties()));

    // Advanced Tier Materials
    public static final RegistryObject<Item> INFESTED_INGOT = ITEMS.register("infested_ingot",
        () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> CHITINOUS_PLATE = ITEMS.register("chitinous_plate",
        () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> OVERMIND_CORE = ITEMS.register("overmind_core",
        () -> new Item(new Item.Properties()));

    // Special Items - Cures
    public static final RegistryObject<Item> CURE_SERUM = ITEMS.register("cure_serum",
        () -> new CureSerumItem());

    public static final RegistryObject<Item> EXPERIMENTAL_CURE = ITEMS.register("experimental_cure",
        () -> new ExperimentalCureItem());

    public static final RegistryObject<Item> SYMBIOTIC_CURE = ITEMS.register("symbiotic_cure",
        () -> new SymbioticCureItem());

    public static final RegistryObject<Item> PURGING_SERUM = ITEMS.register("purging_serum",
        () -> new PurgingSerumItem());

    public static final RegistryObject<Item> DOMINATION_SERUM = ITEMS.register("domination_serum",
        () -> new DominationSerumItem());

    // Boss Summoning Altars
    public static final RegistryObject<Item> NEST_TITAN_ALTAR = ITEMS.register("nest_titan_altar",
        () -> new BossSummoningAltarItem(BossSummoningAltarItem.BossType.NEST_TITAN));

    public static final RegistryObject<Item> NIGHTMARE_BURROWER_ALTAR = ITEMS.register("nightmare_burrower_altar",
        () -> new BossSummoningAltarItem(BossSummoningAltarItem.BossType.NIGHTMARE_BURROWER));

    public static final RegistryObject<Item> CRUSHER_ALTAR = ITEMS.register("crusher_altar",
        () -> new BossSummoningAltarItem(BossSummoningAltarItem.BossType.CRUSHER));

    public static final RegistryObject<Item> OVERMIND_ALTAR = ITEMS.register("overmind_altar",
        () -> new BossSummoningAltarItem(BossSummoningAltarItem.BossType.OVERMIND));

    // Tier 1 Tools (Parasitic)
    public static final RegistryObject<Item> PARASITIC_SWORD = ITEMS.register("parasitic_sword",
        () -> new ParasiticSwordItem());

    // Tier 2 Weapons (Infested)
    public static final RegistryObject<Item> INFESTED_SWORD = ITEMS.register("infested_sword",
        () -> new InfestedSwordItem());

    // Tier 3 Weapons (Chitinous)
    public static final RegistryObject<Item> CHITINOUS_GREATSWORD = ITEMS.register("chitinous_greatsword",
        () -> new ChitinousGreatswordItem());

    // Tier 4 Weapons (Overmind)
    public static final RegistryObject<Item> OVERMIND_SCYTHE = ITEMS.register("overmind_scythe",
        () -> new OvermindScytheItem());

    // Other Tools

    public static final RegistryObject<Item> PARASITIC_PICKAXE = ITEMS.register("parasitic_pickaxe",
        () -> new ParasiticPickaxeItem());

    public static final RegistryObject<Item> PARASITIC_AXE = ITEMS.register("parasitic_axe",
        () -> new ParasiticAxeItem());

    public static final RegistryObject<Item> PARASITIC_SHOVEL = ITEMS.register("parasitic_shovel",
        () -> new ParasiticShovelItem());

    public static final RegistryObject<Item> PARASITIC_HOE = ITEMS.register("parasitic_hoe",
        () -> new ParasiticHoeItem());

    // Armor
    public static final RegistryObject<Item> PARASITIC_HELMET = ITEMS.register("parasitic_helmet",
        () -> new ParasiticArmorItem(ArmorItem.Type.HELMET));

    public static final RegistryObject<Item> PARASITIC_CHESTPLATE = ITEMS.register("parasitic_chestplate",
        () -> new ParasiticArmorItem(ArmorItem.Type.CHESTPLATE));

    public static final RegistryObject<Item> PARASITIC_LEGGINGS = ITEMS.register("parasitic_leggings",
        () -> new ParasiticArmorItem(ArmorItem.Type.LEGGINGS));

    public static final RegistryObject<Item> PARASITIC_BOOTS = ITEMS.register("parasitic_boots",
        () -> new ParasiticArmorItem(ArmorItem.Type.BOOTS));

    // Tier 2: Infested Armor
    public static final RegistryObject<Item> INFESTED_HELMET = ITEMS.register("infested_helmet",
        () -> new InfestedArmorItem(ArmorItem.Type.HELMET));

    public static final RegistryObject<Item> INFESTED_CHESTPLATE = ITEMS.register("infested_chestplate",
        () -> new InfestedArmorItem(ArmorItem.Type.CHESTPLATE));

    public static final RegistryObject<Item> INFESTED_LEGGINGS = ITEMS.register("infested_leggings",
        () -> new InfestedArmorItem(ArmorItem.Type.LEGGINGS));

    public static final RegistryObject<Item> INFESTED_BOOTS = ITEMS.register("infested_boots",
        () -> new InfestedArmorItem(ArmorItem.Type.BOOTS));

    // Tier 3: Chitinous Armor
    public static final RegistryObject<Item> CHITINOUS_HELMET = ITEMS.register("chitinous_helmet",
        () -> new ChitinousArmorItem(ArmorItem.Type.HELMET));

    public static final RegistryObject<Item> CHITINOUS_CHESTPLATE = ITEMS.register("chitinous_chestplate",
        () -> new ChitinousArmorItem(ArmorItem.Type.CHESTPLATE));

    public static final RegistryObject<Item> CHITINOUS_LEGGINGS = ITEMS.register("chitinous_leggings",
        () -> new ChitinousArmorItem(ArmorItem.Type.LEGGINGS));

    public static final RegistryObject<Item> CHITINOUS_BOOTS = ITEMS.register("chitinous_boots",
        () -> new ChitinousArmorItem(ArmorItem.Type.BOOTS));

    // Tier 4: Overmind Armor
    public static final RegistryObject<Item> OVERMIND_HELMET = ITEMS.register("overmind_helmet",
        () -> new OvermindArmorItem(ArmorItem.Type.HELMET));

    public static final RegistryObject<Item> OVERMIND_CHESTPLATE = ITEMS.register("overmind_chestplate",
        () -> new OvermindArmorItem(ArmorItem.Type.CHESTPLATE));

    public static final RegistryObject<Item> OVERMIND_LEGGINGS = ITEMS.register("overmind_leggings",
        () -> new OvermindArmorItem(ArmorItem.Type.LEGGINGS));

    public static final RegistryObject<Item> OVERMIND_BOOTS = ITEMS.register("overmind_boots",
        () -> new OvermindArmorItem(ArmorItem.Type.BOOTS));

    // Spawn Eggs
    public static final RegistryObject<Item> PARASITIC_ZOMBIE_SPAWN_EGG = ITEMS.register("parasitic_zombie_spawn_egg",
        () -> new ForgeSpawnEggItem(ModEntities.PARASITIC_ZOMBIE, 0x44aa44, 0xaa44aa, new Item.Properties()));

    public static final RegistryObject<Item> SCOUT_SPAWN_EGG = ITEMS.register("scout_spawn_egg",
        () -> new ForgeSpawnEggItem(ModEntities.SCOUT, 0x2a2a2a, 0x6a4a6a, new Item.Properties()));

    public static final RegistryObject<Item> BURROWER_SPAWN_EGG = ITEMS.register("burrower_spawn_egg",
        () -> new ForgeSpawnEggItem(ModEntities.BURROWER, 0x3a2a1a, 0x6a3a2a, new Item.Properties()));

    public static final RegistryObject<Item> INFECTED_HUMANOID_SPAWN_EGG = ITEMS.register("infected_humanoid_spawn_egg",
        () -> new ForgeSpawnEggItem(ModEntities.INFECTED_HUMANOID, 0x8a7a6a, 0x6a2a6a, new Item.Properties()));

    public static final RegistryObject<Item> PARASITE_EGG_SPAWN_EGG = ITEMS.register("parasite_egg_spawn_egg",
        () -> new ForgeSpawnEggItem(ModEntities.PARASITE_EGG, 0x4a3a2a, 0x8a4a6a, new Item.Properties()));

    public static final RegistryObject<Item> WHISPERER_SPAWN_EGG = ITEMS.register("whisperer_spawn_egg",
        () -> new ForgeSpawnEggItem(ModEntities.WHISPERER, 0x1a1a1a, 0x4a2a4a, new Item.Properties()));

    public static final RegistryObject<Item> NEST_SPAWN_EGG = ITEMS.register("nest_spawn_egg",
        () -> new ForgeSpawnEggItem(ModEntities.NEST, 0x3a2a2a, 0x7a3a4a, new Item.Properties()));

    public static final RegistryObject<Item> OBLITERATOR_SPAWN_EGG = ITEMS.register("obliterator_spawn_egg",
        () -> new ForgeSpawnEggItem(ModEntities.OBLITERATOR, 0x4a4a4a, 0x8a2a2a, new Item.Properties()));

    public static final RegistryObject<Item> NEST_TITAN_SPAWN_EGG = ITEMS.register("nest_titan_spawn_egg",
        () -> new ForgeSpawnEggItem(ModEntities.NEST_TITAN, 0x5a2a5a, 0x9a3a7a, new Item.Properties()));

    public static final RegistryObject<Item> CULSHERS_SPAWN_EGG = ITEMS.register("culshers_spawn_egg",
        () -> new ForgeSpawnEggItem(ModEntities.CULSHERS, 0x2a2a4a, 0x6a5a7a, new Item.Properties()));

    public static final RegistryObject<Item> SOUND_HUNTER_SPAWN_EGG = ITEMS.register("sound_hunter_spawn_egg",
        () -> new ForgeSpawnEggItem(ModEntities.SOUND_HUNTER, 0x3a3a3a, 0x6a4a4a, new Item.Properties()));

    public static final RegistryObject<Item> NIGHTMARE_BURROWER_SPAWN_EGG = ITEMS.register("nightmare_burrower_spawn_egg",
        () -> new ForgeSpawnEggItem(ModEntities.NIGHTMARE_BURROWER, 0x5a1a1a, 0x8a3a3a, new Item.Properties()));

    public static final RegistryObject<Item> CRUSHER_SPAWN_EGG = ITEMS.register("crusher_spawn_egg",
        () -> new ForgeSpawnEggItem(ModEntities.CRUSHER, 0x4a4a4a, 0x2a6a2a, new Item.Properties()));

    public static final RegistryObject<Item> OVERMIND_SPAWN_EGG = ITEMS.register("overmind_spawn_egg",
        () -> new ForgeSpawnEggItem(ModEntities.OVERMIND, 0x6a2a6a, 0xaa4aaa, new Item.Properties()));
}
