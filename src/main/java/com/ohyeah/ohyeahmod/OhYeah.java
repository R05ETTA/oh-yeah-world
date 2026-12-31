package com.ohyeah.ohyeahmod;

import com.mojang.logging.LogUtils;
import com.ohyeah.ohyeahmod.advancement.ModCriteriaTriggers;
import com.ohyeah.ohyeahmod.network.TensoraRidingAbilityPayload;
import com.ohyeah.ohyeahmod.registry.ModCreativeModeTabs;
import com.ohyeah.ohyeahmod.registry.ModDataComponents;
import com.ohyeah.ohyeahmod.registry.ModEntityTypes;
import com.ohyeah.ohyeahmod.registry.ModItems;
import com.ohyeah.ohyeahmod.registry.ModSoundEvents;
import com.ohyeah.ohyeahmod.worldgen.ModEntityBiomeModifiers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;

@Mod(OhYeah.MODID)
public class OhYeah {
    public static final String MODID = "ohyeah";
    public static final Logger LOGGER = LogUtils.getLogger();

    public OhYeah(IEventBus modEventBus, ModContainer modContainer) {
        ModItems.register(modEventBus);
        ModDataComponents.register(modEventBus);
        ModEntityTypes.register(modEventBus);
        ModSoundEvents.register(modEventBus);
        ModCreativeModeTabs.register(modEventBus);
        ModCriteriaTriggers.register(modEventBus);
        modEventBus.addListener(OhYeah::registerPayloads);

        LOGGER.info("已初始化 {} 模组核心", MODID);
        LOGGER.info("自然生成方案：{}", ModEntityBiomeModifiers.summary());
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(
                TensoraRidingAbilityPayload.TYPE,
                TensoraRidingAbilityPayload.STREAM_CODEC,
                TensoraRidingAbilityPayload::handle
        );
    }
}
