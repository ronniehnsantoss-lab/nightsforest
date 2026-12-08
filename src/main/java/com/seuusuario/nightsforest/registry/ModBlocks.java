package com.seuusuario.nightsforest.registry;

import com.seuusuario.nightsforest.NightsForestMod;
import com.seuusuario.nightsforest.block.ForestCampfireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, NightsForestMod.MODID);

    public static final RegistryObject<ForestCampfireBlock> FOREST_CAMPFIRE = BLOCKS.register("forest_campfire",
            () -> new ForestCampfireBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PODZOL)
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(ForestCampfireBlock.LIT) ? 15 : 0)));

    private ModBlocks() {}
}
