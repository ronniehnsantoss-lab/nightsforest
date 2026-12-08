package com.seuusuario.nightsforest.client.renderer;

import com.seuusuario.nightsforest.NightsForestMod;
import com.seuusuario.nightsforest.client.model.RamModel;
import com.seuusuario.nightsforest.entity.RamEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class RamRenderer extends MobRenderer<RamEntity, RamModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(NightsForestMod.MODID, "textures/entity/ram.png");

    public RamRenderer(EntityRendererProvider.Context context) {
        super(context, new RamModel(context.bakeLayer(RamModel.LAYER_LOCATION)), 0.6F);
    }

    @Override
    public ResourceLocation getTextureLocation(RamEntity entity) {
        return TEXTURE;
    }
}
