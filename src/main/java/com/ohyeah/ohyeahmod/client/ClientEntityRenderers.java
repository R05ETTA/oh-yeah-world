package com.ohyeah.ohyeahmod.client;

import com.ohyeah.ohyeahmod.client.model.tensora.TensoraEntityModel;
import com.ohyeah.ohyeahmod.client.model.tensora.TensoraRuntimeModel;
import com.ohyeah.ohyeahmod.client.renderer.tensora.TensoraEntityRenderer;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraProjectileEntity;
import com.ohyeah.ohyeahmod.registry.ModEntityTypes;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** 客户端实体渲染器注册类。 */
public final class ClientEntityRenderers {

    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(TensoraEntityModel.TENSORA_LAYER, TensoraRuntimeModel::createTensoraLayer);
        event.registerLayerDefinition(TensoraEntityModel.KING_LAYER, TensoraRuntimeModel::createKingLayer);
        event.registerLayerDefinition(TensoraEntityModel.EGG_LAYER, TensoraRuntimeModel::createEggLayer);
    }

    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntityTypes.TENSORA.get(), TensoraEntityRenderer::new);
        event.registerEntityRenderer(
                ModEntityTypes.TENSORA_PROJECTILE.get(),
                context -> new ThrownItemRenderer<TensoraProjectileEntity>(context, 1.0F, true)
        );
    }
}
