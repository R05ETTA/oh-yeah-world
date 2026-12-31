package com.ohyeah.ohyeahmod;

import com.ohyeah.ohyeahmod.client.ClientEntityRenderers;
import com.ohyeah.ohyeahmod.client.TensoraClientKeys;
import com.ohyeah.ohyeahmod.client.TensoraRidingHud;
import com.ohyeah.ohyeahmod.client.TensoraVoiceBubbleRenderer;
import com.ohyeah.ohyeahmod.client.model.tensora.TensoraLod;
import com.ohyeah.ohyeahmod.client.model.tensora.TensoraRuntimeModel;
import com.ohyeah.ohyeahmod.client.sound.TensoraClientFeedback;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraEntity;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * 客户端专属入口点 (Client Entry Point)。
 */
@Mod(value = OhYeah.MODID, dist = Dist.CLIENT)
public class OhYeahClient {

    public OhYeahClient(IEventBus modEventBus, ModContainer container) {
        TensoraClientHooks.setHandler(new TensoraClientHooks.Handler() {
            @Override
            public void tickClient(TensoraEntity entity) {
                TensoraClientFeedback.tickClient(entity);
            }

            @Override
            public void handleEntityEvent(TensoraEntity entity, byte status) {
                TensoraClientFeedback.handleClientEntityEvent(entity, status);
            }
        });
        modEventBus.addListener(OhYeahClient::registerReloadListeners);
        modEventBus.addListener(ClientEntityRenderers::onRegisterLayerDefinitions);
        modEventBus.addListener(ClientEntityRenderers::onRegisterRenderers);
        modEventBus.addListener(TensoraClientKeys::registerKeyMappings);
        modEventBus.addListener(TensoraRidingHud::registerLayers);
        NeoForge.EVENT_BUS.addListener(TensoraClientKeys::onClientTick);
        NeoForge.EVENT_BUS.addListener(TensoraVoiceBubbleRenderer::onRenderLevelStage);
    }

    private static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) resourceManager -> {
            TensoraRuntimeModel.reload(resourceManager);
            TensoraLod.reload(resourceManager);
        });
    }
}
