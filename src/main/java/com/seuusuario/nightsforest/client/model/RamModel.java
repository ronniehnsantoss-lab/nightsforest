package com.seuusuario.nightsforest.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.seuusuario.nightsforest.NightsForestMod;
import com.seuusuario.nightsforest.entity.RamEntity;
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

/** Modelo do Carneiro (textura 64x64): corpo robusto, cabeca com chifres, abaixa a cabeca ao investir. */
public class RamModel extends EntityModel<RamEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(NightsForestMod.MODID, "ram"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;

    public RamModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftFrontLeg = root.getChild("left_front_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition parts = mesh.getRoot();

        parts.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -4.5F, -8.0F, 9.0F, 9.0F, 16.0F),
                PartPose.offset(0.0F, 11.0F, 0.0F));

        parts.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 26).addBox(-3.5F, -4.0F, -6.0F, 7.0F, 7.0F, 6.0F)
                        .texOffs(28, 26).addBox(-5.5F, -4.5F, -2.0F, 2.0F, 3.0F, 4.0F)   // chifre direito
                        .texOffs(42, 26).addBox(3.5F, -4.5F, -2.0F, 2.0F, 3.0F, 4.0F),   // chifre esquerdo
                PartPose.offset(0.0F, 8.0F, -8.0F));

        parts.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(0, 54).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 8.0F, 0.3F, 0.0F, 0.0F));

        parts.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create().texOffs(0, 40).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F),
                PartPose.offset(-3.0F, 16.0F, 5.5F));
        parts.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(16, 40).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F),
                PartPose.offset(3.0F, 16.0F, 5.5F));
        parts.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(32, 40).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F),
                PartPose.offset(-3.0F, 16.0F, -5.5F));
        parts.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(48, 40).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F),
                PartPose.offset(3.0F, 16.0F, -5.5F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(RamEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.xRot = headPitch * Mth.DEG_TO_RAD + (entity.isCharging() ? 0.55F : 0.0F);
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;

        if (entity.isInSittingPose()) {
            this.root.y = 6.0F;
            this.rightHindLeg.xRot = 1.5F;
            this.leftHindLeg.xRot = 1.5F;
            this.rightFrontLeg.xRot = -1.5F;
            this.leftFrontLeg.xRot = -1.5F;
        } else {
            this.root.y = 0.0F;
            float swing = limbSwing * 0.6662F;
            this.rightHindLeg.xRot = Mth.cos(swing) * 1.4F * limbSwingAmount;
            this.leftHindLeg.xRot = Mth.cos(swing + Mth.PI) * 1.4F * limbSwingAmount;
            this.rightFrontLeg.xRot = Mth.cos(swing + Mth.PI) * 1.4F * limbSwingAmount;
            this.leftFrontLeg.xRot = Mth.cos(swing) * 1.4F * limbSwingAmount;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay,
                               float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, light, overlay, red, green, blue, alpha);
    }
}
