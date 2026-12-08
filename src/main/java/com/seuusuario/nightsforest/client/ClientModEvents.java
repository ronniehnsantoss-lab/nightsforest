package com.seuusuario.nightsforest.client;

import com.seuusuario.nightsforest.NightsForestMod;
import com.seuusuario.nightsforest.client.model.DeerModel;
import com.seuusuario.nightsforest.client.model.BatAllyModel;
import com.seuusuario.nightsforest.client.model.CatAllyModel;
import com.seuusuario.nightsforest.client.model.OwlModel;
import com.seuusuario.nightsforest.client.model.RamModel;
import com.seuusuario.nightsforest.client.renderer.BatAllyRenderer;
import com.seuusuario.nightsforest.client.renderer.CatAllyRenderer;
import com.seuusuario.nightsforest.client.renderer.CultistRenderer;
import com.seuusuario.nightsforest.client.renderer.DeerRenderer;
import com.seuusuario.nightsforest.client.renderer.OwlRenderer;
import com.seuusuario.nightsforest.client.renderer.RamRenderer;
import com.seuusuario.nightsforest.registry.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NightsForestMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.DEER.get(), DeerRenderer::new);
        event.registerEntityRenderer(ModEntities.OWL.get(), OwlRenderer::new);
        event.registerEntityRenderer(ModEntities.CULTIST.get(), CultistRenderer::new);
        event.registerEntityRenderer(ModEntities.RAM.get(), RamRenderer::new);
        event.registerEntityRenderer(ModEntities.BAT.get(), BatAllyRenderer::new);
        event.registerEntityRenderer(ModEntities.CAT.get(), CatAllyRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(DeerModel.LAYER_LOCATION, DeerModel::createBodyLayer);
        event.registerLayerDefinition(OwlModel.LAYER_LOCATION, OwlModel::createBodyLayer);
        event.registerLayerDefinition(RamModel.LAYER_LOCATION, RamModel::createBodyLayer);
        event.registerLayerDefinition(BatAllyModel.LAYER_LOCATION, BatAllyModel::createBodyLayer);
        event.registerLayerDefinition(CatAllyModel.LAYER_LOCATION, CatAllyModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("night_counter", NightHudOverlay.NIGHT_COUNTER);
    }

    private ClientModEvents() {}
}
