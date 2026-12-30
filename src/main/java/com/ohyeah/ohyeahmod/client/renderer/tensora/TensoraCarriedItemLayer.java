package com.ohyeah.ohyeahmod.client.renderer.tensora;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ohyeah.ohyeahmod.client.model.tensora.TensoraEntityModel;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraEntity;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraForm;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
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
        boolean applied = false;
        for (String bone : MOUTH_CHAIN) {
            ModelPart part = model.getPart(bone);
            if (part != null) {
                part.translateAndRotate(poseStack);
                applied = true;
            }
        }
        if (applied) {
            poseStack.translate(0.0D, 0.04D, 0.0D);
            poseStack.scale(0.42F, 0.42F, 0.42F);
            Minecraft.getInstance().getItemRenderer().renderStatic(
                    stack,
                    ItemDisplayContext.GROUND,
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
