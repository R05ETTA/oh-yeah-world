package com.ohyeah.ohyeahmod;

import com.ohyeah.ohyeahmod.entity.tensora.TensoraBedWakeSpawner;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraEntity;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraWildSpawner;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 模组公共事件入口。
 */
@EventBusSubscriber(modid = OhYeah.MODID)
public final class ModEvents {
    private ModEvents() {
    }

    /** 玩家持久化标签：模型署名提示只发送一次。 */
    private static final String MODEL_CREDITS_SHOWN_TAG = OhYeah.MODID + ":model_credits_shown";

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !player.getTags().contains(MODEL_CREDITS_SHOWN_TAG)) {
            player.sendSystemMessage(Component.translatable("message.ohyeah.model_credits"));
            player.getTags().add(MODEL_CREDITS_SHOWN_TAG);
        }
    }

    @SubscribeEvent
    public static void onPlayerWakeUp(PlayerWakeUpEvent event) {
        // wakeImmediately 为 true 表示断开连接、传送等强制唤醒，不属于自然睡醒
        if (!(event.getEntity() instanceof ServerPlayer player) || event.wakeImmediately()) {
            return;
        }
        player.getSleepingPos().ifPresent(pos -> TensoraBedWakeSpawner.trySpawnAfterWake(player, pos));
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 60 != 0) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.level().isLoaded(player.blockPosition())) {
                TensoraWildSpawner.trySpawnAround(player.serverLevel(), player);
            }
        }
    }
}
