package com.seuusuario.nightsforest.registry;

import com.seuusuario.nightsforest.NightsForestMod;
import com.seuusuario.nightsforest.block.entity.ForestCampfireBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, NightsForestMod.MODID);

    public static final RegistryObject<BlockEntityType<ForestCampfireBlockEntity>> FOREST_CAMPFIRE =
            BLOCK_ENTITIES.register("forest_campfire", () ->
                    BlockEntityType.Builder.of(ForestCampfireBlockEntity::new, ModBlocks.FOREST_CAMPFIRE.get()).build(null));

    private ModBlockEntities() {}
}
