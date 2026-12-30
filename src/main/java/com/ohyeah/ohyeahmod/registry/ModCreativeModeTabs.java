package com.ohyeah.ohyeahmod.registry;

import com.ohyeah.ohyeahmod.OhYeah;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 模组创造模式标签页注册中心。
 */
public final class ModCreativeModeTabs {
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, OhYeah.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register(
            "main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.ohyeah.main"))
                    .icon(() -> new ItemStack(ModItems.TENSORA_SPAWN_EGG.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.TENSORA_SPAWN_EGG.get());
                        output.accept(ModItems.TENSORA_LUANLUAN.get());
                        output.accept(ModItems.TENSORA_SCARF.get());
                        output.accept(ModItems.TENSORA_CAT_EARS.get());
                        output.accept(ModItems.TENSORA_FOOT_BALL.get());
                        output.accept(ModItems.XIAMI_HUHU.get());
                        output.accept(ModItems.CHIPS.get());
                    })
                    .build()
    );

    private ModCreativeModeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        TABS.register(modEventBus);
    }
}
