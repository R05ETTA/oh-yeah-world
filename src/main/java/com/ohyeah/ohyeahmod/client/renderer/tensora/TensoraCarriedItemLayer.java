package com.ohyeah.ohyeahmod.client.renderer.tensora;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.ohyeah.ohyeahmod.client.model.tensora.TensoraEntityModel;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraEntity;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraForm;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** 在 mouth_hold 挂点显示天素罗叼着的物品/方块。 */
public final class TensoraCarriedItemLayer extends RenderLayer<TensoraEntity, TensoraEntityModel> {
    private static final String[] MOUTH_CHAIN = {"all", "non_foot", "head", "mouth_hold"};

    public TensoraCarriedItemLayer(RenderLayerParent<TensoraEntity, TensoraEntityModel> parent) {
        super(parent);
    }

    @Override
    public void render(
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            TensoraEntity entity,
            float limbSwing,
            float limbSwingAmount,
            float partialTick,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        if (entity.getForm() == TensoraForm.EGG || entity.getForm() == TensoraForm.LUANLUAN) {
            return;
        }
        ItemStack stack = entity.getCarriedItem();
        if (stack.isEmpty()) {
            return;
        }
        TensoraEntityModel model = this.getParentModel();
        ModelPart mouthHold = model.getPart("mouth_hold");
        if (mouthHold == null) {
            return;
        }
        poseStack.pushPose();
        // 根骨骼在烘焙模型里带有 (0, 24, 0) 的基座平移，不先应用的话叼物会整体悬在头顶上方。
        model.root().translateAndRotate(poseStack);
        boolean applied = false;
        for (String bone : MOUTH_CHAIN) {
            ModelPart part = model.getPart(bone);
            if (part != null) {
                part.translateAndRotate(poseStack);
                applied = true;
            }
        }
        if (applied) {
            boolean block = stack.getItem() instanceof BlockItem;
            float scale = block ? 0.34F : 0.42F;
            float halfDepth = block ? 0.5F * scale : (scale / 32.0F);
            // 嘴部（下颌/嘴唇）前缘约在模型空间 z=-0.333，把物品推到嘴前，避开脸部模型。
            float mouthZ = -5.035F / 16.0F;
            float centerZ = -0.333F - halfDepth - 0.01F;
            poseStack.translate(0.0D, 0.02D, centerZ - mouthZ);
            poseStack.scale(scale, scale, scale);
            if (!block) {
                // 模型空间 y 向下，绕 Z 转 180° 让贴图竖直朝上并面向观察者。
                poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
            }
            Minecraft.getInstance().getItemRenderer().renderStatic(
                    stack,
                    ItemDisplayContext.NONE,
                    packedLight,
                    OverlayTexture.NO_OVERLAY,
                    poseStack,
                    buffer,
                    entity.level(),
                    entity.getId()
            );
        }
        poseStack.popPose();
    }
}
