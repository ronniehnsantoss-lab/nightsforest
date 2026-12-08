package com.seuusuario.nightsforest.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.seuusuario.nightsforest.NightsForestMod;
import com.seuusuario.nightsforest.entity.CatAllyEntity;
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

/** Modelo do Gato (textura 64x64) com poses de caminhar, sentar e saltar (pounce). */
public class CatAllyModel extends EntityModel<CatAllyEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(NightsForestMod.MODID, "cat_ally"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;

    public CatAllyModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.tail = root.getChild("tail");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftFrontLeg = root.getChild("left_front_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition parts = mesh.getRoot();

        parts.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -2.5F, -5.0F, 5.0F, 5.0F, 10.0F),
                PartPose.offset(0.0F, 15.0F, 0.0F));

        parts.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-2.5F, -2.5F, -4.0F, 5.0F, 5.0F, 4.0F)
                        .texOffs(20, 16).addBox(-2.5F, -4.5F, -2.0F, 1.0F, 2.0F, 1.0F)   // orelha direita
                        .texOffs(26, 16).addBox(1.5F, -4.5F, -2.0F, 1.0F, 2.0F, 1.0F)    // orelha esquerda
                        .texOffs(32, 16).addBox(-1.0F, -0.5F, -5.0F, 2.0F, 1.0F, 1.0F),  // focinho
                PartPose.offset(0.0F, 13.5F, -5.0F));

        parts.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(0, 26).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 13.0F, 5.0F, 0.7F, 0.0F, 0.0F));

        parts.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create().texOffs(0, 36).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                PartPose.offset(-1.5F, 17.0F, 4.0F));
        parts.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(8, 36).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                PartPose.offset(1.5F, 17.0F, 4.0F));
        parts.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(16, 36).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                PartPose.offset(-1.5F, 17.0F, -4.0F));
        parts.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(24, 36).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                PartPose.offset(1.5F, 17.0F, -4.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(CatAllyEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        this.tail.yRot = Mth.sin(ageInTicks * 0.1F) * 0.2F;

        if (entity.isPouncing()) {
            this.root.y = 0.0F;
            this.rightFrontLeg.xRot = -1.2F;
            this.leftFrontLeg.xRot = -1.2F;
            this.rightHindLeg.xRot = 1.2F;
            this.leftHindLeg.xRot = 1.2F;
            this.tail.xRot = 0.1F;
        } else if (entity.isInSittingPose()) {
            this.root.y = 4.0F;
            this.rightFrontLeg.xRot = -1.3F;
            this.leftFrontLeg.xRot = -1.3F;
            this.rightHindLeg.xRot = -1.5F;
            this.leftHindLeg.xRot = -1.5F;
            this.tail.xRot = -0.8F;
        } else {
            this.root.y = 0.0F;
            float swing = limbSwing * 0.6662F;
            this.rightHindLeg.xRot = Mth.cos(swing) * 1.2F * limbSwingAmount;
            this.leftHindLeg.xRot = Mth.cos(swing + Mth.PI) * 1.2F * limbSwingAmount;
            this.rightFrontLeg.xRot = Mth.cos(swing + Mth.PI) * 1.2F * limbSwingAmount;
            this.leftFrontLeg.xRot = Mth.cos(swing) * 1.2F * limbSwingAmount;
            this.tail.xRot = 0.7F;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay,
                               float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, light, overlay, red, green, blue, alpha);
    }
}
