package com.seuusuario.nightsforest.event;

import com.seuusuario.nightsforest.NightsForestMod;
import com.seuusuario.nightsforest.registry.ModEntities;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NightsForestMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModEventBusEvents {

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        ModEntities.registerAttributes(event);
    }

    @SubscribeEvent
    public static void onSpawnPlacements(SpawnPlacementRegisterEvent event) {
        ModEntities.registerSpawnPlacements(event);
    }

    private ModEventBusEvents() {}
}
