package com.seuusuario.nightsforest.client.renderer;

import com.seuusuario.nightsforest.NightsForestMod;
import com.seuusuario.nightsforest.client.model.OwlModel;
import com.seuusuario.nightsforest.entity.OwlEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class OwlRenderer extends MobRenderer<OwlEntity, OwlModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(NightsForestMod.MODID, "textures/entity/owl.png");

    public OwlRenderer(EntityRendererProvider.Context context) {
        super(context, new OwlModel(context.bakeLayer(OwlModel.LAYER_LOCATION)), 0.3F);
    }

    @Override
    public ResourceLocation getTextureLocation(OwlEntity entity) {
        return TEXTURE;
    }
}
