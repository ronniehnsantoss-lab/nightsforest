package com.seuusuario.nightsforest.client.renderer;

import com.seuusuario.nightsforest.NightsForestMod;
import com.seuusuario.nightsforest.entity.CultistEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Humanoide com o esqueleto do jogador (textura 64x64 no layout de skin). */
public class CultistRenderer extends HumanoidMobRenderer<CultistEntity, HumanoidModel<CultistEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(NightsForestMod.MODID, "textures/entity/cultist.png");

    public CultistRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(CultistEntity entity) {
        return TEXTURE;
    }
}
