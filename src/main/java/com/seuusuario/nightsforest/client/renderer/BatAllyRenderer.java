package com.seuusuario.nightsforest.client.renderer;

import com.seuusuario.nightsforest.NightsForestMod;
import com.seuusuario.nightsforest.client.model.BatAllyModel;
import com.seuusuario.nightsforest.entity.BatAllyEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class BatAllyRenderer extends MobRenderer<BatAllyEntity, BatAllyModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(NightsForestMod.MODID, "textures/entity/bat.png");

    public BatAllyRenderer(EntityRendererProvider.Context context) {
        super(context, new BatAllyModel(context.bakeLayer(BatAllyModel.LAYER_LOCATION)), 0.2F);
    }

    @Override
    public ResourceLocation getTextureLocation(BatAllyEntity entity) {
        return TEXTURE;
    }
}
