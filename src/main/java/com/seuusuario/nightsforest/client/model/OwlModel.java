package com.seuusuario.nightsforest.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.seuusuario.nightsforest.NightsForestMod;
import com.seuusuario.nightsforest.entity.OwlEntity;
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

/** Modelo da Coruja (textura 64x64). */
public class OwlModel extends EntityModel<OwlEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(NightsForestMod.MODID, "owl"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart leftWing;
    private final ModelPart rightWing;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public OwlModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.leftWing = root.getChild("left_wing");
        this.rightWing = root.getChild("right_wing");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition parts = mesh.getRoot();

        parts.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -9.0F, -2.0F, 6.0F, 9.0F, 4.0F),
                PartPose.offset(0.0F, 20.0F, 0.0F));

        parts.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 5.0F, 5.0F)
                        .texOffs(24, 16).addBox(-3.0F, -7.0F, -1.0F, 1.0F, 2.0F, 1.0F)   // tufo esquerdo
                        .texOffs(30, 16).addBox(2.0F, -7.0F, -1.0F, 1.0F, 2.0F, 1.0F)    // tufo direito
                        .texOffs(24, 22).addBox(-0.5F, -2.5F, -4.0F, 1.0F, 2.0F, 1.0F),  // bico
                PartPose.offset(0.0F, 11.0F, 0.0F));

        parts.addOrReplaceChild("left_wing",
                CubeListBuilder.create().texOffs(36, 0).addBox(0.0F, 0.0F, -2.0F, 1.0F, 7.0F, 4.0F),
                PartPose.offset(3.0F, 12.0F, 0.0F));
        parts.addOrReplaceChild("right_wing",
                CubeListBuilder.create().texOffs(48, 0).addBox(-1.0F, 0.0F, -2.0F, 1.0F, 7.0F, 4.0F),
                PartPose.offset(-3.0F, 12.0F, 0.0F));

        parts.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, 0.0F, 0.0F, 4.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 18.0F, 2.0F, 0.6F, 0.0F, 0.0F));

        parts.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(14, 32).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offset(1.5F, 20.0F, 0.0F));
        parts.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(20, 32).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offset(-1.5F, 20.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(OwlEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;

        if (entity.isFlying()) {
            float flap = Mth.sin(ageInTicks * 1.3F) * 0.6F;
            this.leftWing.zRot = -(1.0F + flap);
            this.rightWing.zRot = 1.0F + flap;
            this.leftLeg.xRot = 0.8F;
            this.rightLeg.xRot = 0.8F;
        } else {
            this.leftWing.zRot = -0.1F;
            this.rightWing.zRot = 0.1F;
            this.leftLeg.xRot = 0.0F;
            this.rightLeg.xRot = 0.0F;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay,
                               float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, light, overlay, red, green, blue, alpha);
    }
}
