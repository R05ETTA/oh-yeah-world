package com.ohyeah.ohyeahmod.advancement;

import com.ohyeah.ohyeahmod.OhYeah;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 模组自定义进度触发器注册中心。 */
public final class ModCriteriaTriggers {
    private static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
            DeferredRegister.create(Registries.TRIGGER_TYPE, OhYeah.MODID);

    /** 单例触发器，同时供数据生成与运行时触发使用。 */
    public static final TensoraEventTrigger TENSORA_EVENT = new TensoraEventTrigger();

    public static final DeferredHolder<CriterionTrigger<?>, TensoraEventTrigger> TENSORA_EVENT_HOLDER =
            TRIGGERS.register("tensora_event", () -> TENSORA_EVENT);

    private ModCriteriaTriggers() {
    }

    public static void register(IEventBus modEventBus) {
        TRIGGERS.register(modEventBus);
    }

    public static void trigger(ServerPlayer player, String event) {
        TENSORA_EVENT.trigger(player, event);
    }
}
