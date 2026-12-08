package com.seuusuario.nightsforest.client.renderer;

import com.seuusuario.nightsforest.NightsForestMod;
import com.seuusuario.nightsforest.client.model.CatAllyModel;
import com.seuusuario.nightsforest.entity.CatAllyEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CatAllyRenderer extends MobRenderer<CatAllyEntity, CatAllyModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(NightsForestMod.MODID, "textures/entity/cat.png");

    public CatAllyRenderer(EntityRendererProvider.Context context) {
        super(context, new CatAllyModel(context.bakeLayer(CatAllyModel.LAYER_LOCATION)), 0.35F);
    }

    @Override
    public ResourceLocation getTextureLocation(CatAllyEntity entity) {
        return TEXTURE;
    }
}
