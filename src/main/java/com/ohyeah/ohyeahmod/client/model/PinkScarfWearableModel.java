package com.ohyeah.ohyeahmod.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.ohyeah.ohyeahmod.OhYeah;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** 玩家颈部区肠围巾模型；坐标以 PlayerModel.body 顶部 pivot 为原点。 */
public final class PinkScarfWearableModel extends EntityModel<AbstractClientPlayer> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(OhYeah.MODID, "pink_scarf_warm_scarf"),
            "main"
    );

    private final ModelPart root;
    private final ModelPart shortTail;
    private final ModelPart shortTailLower;
    private final ModelPart longTail;
    private final ModelPart longTailLower;

    public PinkScarfWearableModel(ModelPart bakedRoot) {
        this.root = bakedRoot.getChild("scarf_root");
        this.shortTail = this.root.getChild("short_tail");
        this.shortTailLower = this.shortTail.getChild("short_tail_lower");
        this.longTail = this.root.getChild("long_tail");
        this.longTailLower = this.longTail.getChild("long_tail_lower");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition modelRoot = mesh.getRoot();
        PartDefinition scarf = modelRoot.addOrReplaceChild(
                "scarf_root",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -1.0F, -3.0F, 10.0F, 2.0F, 1.0F, CubeDeformation.NONE)
                        .texOffs(0, 6).addBox(-5.0F, -1.0F, 2.0F, 10.0F, 2.0F, 1.0F, CubeDeformation.NONE)
                        .texOffs(24, 8).addBox(-5.0F, -1.0F, -2.0F, 1.0F, 2.0F, 4.0F, CubeDeformation.NONE)
                        .texOffs(24, 0).addBox(4.0F, -1.0F, -2.0F, 1.0F, 2.0F, 4.0F, CubeDeformation.NONE)
                        .texOffs(0, 12).addBox(-4.0F, 0.0F, -4.0F, 3.0F, 3.0F, 2.0F, CubeDeformation.NONE),
                PartPose.ZERO
        );

        PartDefinition shortTail = scarf.addOrReplaceChild(
                "short_tail",
                CubeListBuilder.create()
                        .texOffs(16, 12).addBox(-3.0F, 0.0F, 0.0F, 3.0F, 4.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(-1.0F, 3.0F, -3.0F)
        );
        PartDefinition shortLower = shortTail.addOrReplaceChild(
                "short_tail_lower",
                CubeListBuilder.create()
                        .texOffs(28, 12).addBox(-2.0F, 0.0F, 0.0F, 2.0F, 4.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(-1.0F, 4.0F, 0.0F)
        );
        shortLower.addOrReplaceChild(
                "short_fringe_left",
                CubeListBuilder.create().texOffs(38, 12).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 4.0F, 0.0F)
        );
        shortLower.addOrReplaceChild(
                "short_fringe_right",
                CubeListBuilder.create().texOffs(42, 12).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(-1.0F, 4.0F, 0.0F)
        );

        PartDefinition longTail = scarf.addOrReplaceChild(
                "long_tail",
                CubeListBuilder.create()
                        .texOffs(0, 24).addBox(-3.0F, 0.0F, 0.0F, 3.0F, 5.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(-3.0F, 2.0F, 2.0F)
        );
        PartDefinition longLower = longTail.addOrReplaceChild(
                "long_tail_lower",
                CubeListBuilder.create()
                        .texOffs(16, 24).addBox(-2.0F, 0.0F, 0.0F, 2.0F, 5.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(-1.0F, 5.0F, 0.0F)
        );
        longLower.addOrReplaceChild(
                "long_fringe_left",
                CubeListBuilder.create().texOffs(28, 24).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 5.0F, 0.0F)
        );
        longLower.addOrReplaceChild(
                "long_fringe_right",
                CubeListBuilder.create().texOffs(32, 24).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(-1.0F, 5.0F, 0.0F)
        );

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(
            AbstractClientPlayer player,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        float walk = Mth.sin(limbSwing * 0.6662F) * Math.min(1.0F, limbSwingAmount);
        float idle = Mth.sin(ageInTicks * 0.08F) * 0.025F;

        this.shortTail.xRot = 0.04F + walk * 0.10F + idle;
        this.shortTailLower.xRot = 0.03F + walk * 0.08F + idle;
        this.longTail.xRot = 0.08F + walk * 0.16F + idle;
        this.longTailLower.xRot = 0.05F + walk * 0.12F + idle;
        this.shortTail.zRot = walk * 0.035F;
        this.longTail.zRot = -walk * 0.05F;

        if (player.isCrouching()) {
            this.shortTail.xRot += 0.18F;
            this.longTail.xRot += 0.22F;
        }
        if (player.isFallFlying()) {
            this.shortTail.xRot -= 0.30F;
            this.longTail.xRot -= 0.38F;
            this.shortTailLower.xRot -= 0.12F;
            this.longTailLower.xRot -= 0.18F;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, consumer, packedLight, packedOverlay, color);
    }
}