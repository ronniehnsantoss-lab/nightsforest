package com.seuusuario.nightsforest.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.seuusuario.nightsforest.NightsForestMod;
import com.seuusuario.nightsforest.entity.DeerEntity;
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

/** Modelo do Cervo (textura 64x64). Pescoco inclinado + cabeca com galhada. */
public class DeerModel extends EntityModel<DeerEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(NightsForestMod.MODID, "deer"), "main");

    private final ModelPart root;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;

    public DeerModel(ModelPart root) {
        this.root = root;
        this.neck = root.getChild("neck");
        this.head = this.neck.getChild("head");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftFrontLeg = root.getChild("left_front_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition parts = mesh.getRoot();

        parts.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -9.0F, 8.0F, 8.0F, 18.0F),
                PartPose.offset(0.0F, 8.0F, 0.0F));

        PartDefinition neck = parts.addOrReplaceChild("neck",
                CubeListBuilder.create().texOffs(28, 28).addBox(-2.0F, -9.0F, -2.0F, 4.0F, 10.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, -8.0F, 0.4F, 0.0F, 0.0F));

        neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 28).addBox(-2.5F, -3.5F, -6.0F, 5.0F, 5.0F, 8.0F)
                        .texOffs(46, 28).addBox(-2.2F, -8.5F, -1.0F, 1.0F, 5.0F, 1.0F)   // haste direita
                        .texOffs(52, 28).addBox(1.2F, -8.5F, -1.0F, 1.0F, 5.0F, 1.0F)    // haste esquerda
                        .texOffs(46, 36).addBox(-4.2F, -7.5F, -1.0F, 2.0F, 1.0F, 1.0F)   // ponta direita
                        .texOffs(52, 36).addBox(2.2F, -7.5F, -1.0F, 2.0F, 1.0F, 1.0F),   // ponta esquerda
                PartPose.offset(0.0F, -9.0F, 0.0F));

        parts.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(50, 44).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 9.0F, 0.5F, 0.0F, 0.0F));

        parts.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create().texOffs(0, 44).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F),
                PartPose.offset(-2.5F, 12.0F, 6.5F));
        parts.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(12, 44).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F),
                PartPose.offset(2.5F, 12.0F, 6.5F));
        parts.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(24, 44).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F),
                PartPose.offset(-2.5F, 12.0F, -6.5F));
        parts.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(36, 44).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F),
                PartPose.offset(2.5F, 12.0F, -6.5F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(DeerEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float pitch = headPitch * Mth.DEG_TO_RAD;
        float yaw = netHeadYaw * Mth.DEG_TO_RAD;

        this.neck.yRot = yaw * 0.6F;
        this.neck.xRot = 0.4F + pitch * 0.4F;
        this.head.xRot = -0.4F + pitch * 0.6F;
        this.head.yRot = yaw * 0.4F;

        if (entity.isInSittingPose()) {
            this.root.y = 10.0F;                 // abaixa o corpo todo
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
