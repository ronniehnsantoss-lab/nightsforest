package com.seuusuario.nightsforest.registry;

import com.seuusuario.nightsforest.NightsForestMod;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, NightsForestMod.MODID);

    // ---- Blocos / utilitarios ----
    public static final RegistryObject<Item> FOREST_CAMPFIRE = ITEMS.register("forest_campfire",
            () -> new BlockItem(ModBlocks.FOREST_CAMPFIRE.get(), new Item.Properties()));

    /** Cura aliados (8 HP) e domestica qualquer aliado selvagem. */
    public static final RegistryObject<Item> BANDAGE = ITEMS.register("bandage",
            () -> new Item(new Item.Properties().stacksTo(16)));

    // ---- Spawn eggs (ETAPA 1) ----
    public static final RegistryObject<Item> DEER_SPAWN_EGG = ITEMS.register("deer_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.DEER, 0x8B5A2B, 0xE8D3A2, new Item.Properties()));
    public static final RegistryObject<Item> OWL_SPAWN_EGG = ITEMS.register("owl_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.OWL, 0x8A6F4D, 0xFFD23F, new Item.Properties()));
    public static final RegistryObject<Item> CULTIST_SPAWN_EGG = ITEMS.register("cultist_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CULTIST, 0x3B0F1A, 0xC82828, new Item.Properties()));

    // ---- Spawn eggs (ETAPA 2) ----
    public static final RegistryObject<Item> RAM_SPAWN_EGG = ITEMS.register("ram_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.RAM, 0xD8D0C0, 0x5A4630, new Item.Properties()));
    public static final RegistryObject<Item> BAT_SPAWN_EGG = ITEMS.register("bat_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.BAT, 0x2B2433, 0x7A5CA8, new Item.Properties()));
    public static final RegistryObject<Item> CAT_SPAWN_EGG = ITEMS.register("cat_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CAT, 0xC9A66B, 0x3A2A18, new Item.Properties()));

    private ModItems() {}
}
