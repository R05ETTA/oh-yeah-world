package com.ohyeah.ohyeahmod;

import com.ohyeah.ohyeahmod.client.ClientEntityRenderers;
import com.ohyeah.ohyeahmod.client.TensoraClientKeys;
import com.ohyeah.ohyeahmod.client.TensoraRidingHud;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

/**
 * 客户端专属入口点 (Client Entry Point)。
 */
@Mod(value = OhYeah.MODID, dist = Dist.CLIENT)
public class OhYeahClient {

    public OhYeahClient(IEventBus modEventBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener(this::onClientSetup);
        modEventBus.addListener(ClientEntityRenderers::onRegisterLayerDefinitions);
        modEventBus.addListener(ClientEntityRenderers::onRegisterRenderers);
        modEventBus.addListener(TensoraClientKeys::registerKeyMappings);
        modEventBus.addListener(TensoraRidingHud::registerLayers);
        NeoForge.EVENT_BUS.addListener(TensoraClientKeys::onClientTick);
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
        });
    }
}
