package com.seuusuario.nightsforest;

import com.mojang.logging.LogUtils;
import com.seuusuario.nightsforest.network.NightsForestNetwork;
import com.seuusuario.nightsforest.registry.ModBlockEntities;
import com.seuusuario.nightsforest.registry.ModBlocks;
import com.seuusuario.nightsforest.registry.ModCreativeTabs;
import com.seuusuario.nightsforest.registry.ModEntities;
import com.seuusuario.nightsforest.registry.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(NightsForestMod.MODID)
public class NightsForestMod {
    public static final String MODID = "nightsforest";
    public static final Logger LOGGER = LogUtils.getLogger();

    public NightsForestMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.BLOCKS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITY_TYPES.register(modBus);
        ModCreativeTabs.TABS.register(modBus);

        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(NightsForestNetwork::register);
    }
}
