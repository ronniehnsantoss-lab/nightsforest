package com.seuusuario.nightsforest.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.seuusuario.nightsforest.NightsForestMod;
import com.seuusuario.nightsforest.entity.BatAllyEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Modelo do Morcego aliado (textura 64x64): corpo, cabeca com orelhas e asas de dois segmentos. */
public class BatAllyModel extends EntityModel<BatAllyEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(NightsForestMod.MODID, "bat_ally"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart leftWing;
    private final ModelPart leftWingTip;
    private final ModelPart rightWing;
    private final ModelPart rightWingTip;

    public BatAllyModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.leftWing = root.getChild("left_wing");
        this.leftWingTip = this.leftWing.getChild("left_wing_tip");
        this.rightWing = root.getChild("right_wing");
        this.rightWingTip = this.rightWing.getChild("right_wing_tip");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition parts = mesh.getRoot();

        parts.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -4.0F, -1.5F, 4.0F, 6.0F, 3.0F),
                PartPose.offset(0.0F, 22.0F, 0.0F));

        parts.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(16, 0).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 3.0F, 4.0F)
                        .texOffs(34, 0).addBox(-2.0F, -5.0F, -1.0F, 1.0F, 2.0F, 1.0F)   // orelha direita
                        .texOffs(40, 0).addBox(1.0F, -5.0F, -1.0F, 1.0F, 2.0F, 1.0F),   // orelha esquerda
                PartPose.offset(0.0F, 18.0F, 0.0F));

        PartDefinition leftWing = parts.addOrReplaceChild("left_wing",
                CubeListBuilder.create().texOffs(0, 12).addBox(0.0F, -3.0F, -0.5F, 8.0F, 6.0F, 1.0F),
                PartPose.offset(2.0F, 19.0F, 0.0F));
        leftWing.addOrReplaceChild("left_wing_tip",
                CubeListBuilder.create().texOffs(0, 22).addBox(0.0F, -3.0F, -0.5F, 8.0F, 6.0F, 1.0F),
                PartPose.offset(8.0F, 0.0F, 0.0F));

        PartDefinition rightWing = parts.addOrReplaceChild("right_wing",
                CubeListBuilder.create().texOffs(20, 12).addBox(-8.0F, -3.0F, -0.5F, 8.0F, 6.0F, 1.0F),
                PartPose.offset(-2.0F, 19.0F, 0.0F));
        rightWing.addOrReplaceChild("right_wing_tip",
                CubeListBuilder.create().texOffs(20, 22).addBox(-8.0F, -3.0F, -0.5F, 8.0F, 6.0F, 1.0F),
                PartPose.offset(-8.0F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(BatAllyEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;

        if (entity.isFlying()) {
            float flap = Mth.sin(ageInTicks * 1.7F) * 0.9F;
            this.leftWing.zRot = flap;
            this.leftWingTip.zRot = flap * 0.6F;
            this.rightWing.zRot = -flap;
            this.rightWingTip.zRot = -flap * 0.6F;
        } else {
            // asas dobradas junto ao corpo
            this.leftWing.zRot = 1.3F;
            this.leftWingTip.zRot = 1.0F;
            this.rightWing.zRot = -1.3F;
            this.rightWingTip.zRot = -1.0F;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay,
                               float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, light, overlay, red, green, blue, alpha);
    }
}
