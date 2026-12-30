package com.ohyeah.ohyeahmod.network;

import com.ohyeah.ohyeahmod.OhYeah;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 客户端骑乘快捷键触发天素罗技能的网络包：0=技能（自动冲撞/喷射），1=冲撞。 */
public record TensoraRidingAbilityPayload(int action) implements CustomPacketPayload {
    public static final int ACTION_ABILITY = 0;
    public static final int ACTION_RAM = 1;
    public static final TensoraRidingAbilityPayload ABILITY = new TensoraRidingAbilityPayload(ACTION_ABILITY);
    public static final TensoraRidingAbilityPayload RAM = new TensoraRidingAbilityPayload(ACTION_RAM);
    public static final CustomPacketPayload.Type<TensoraRidingAbilityPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(
                    OhYeah.MODID,
                    "tensora_riding_ability"
            ));
    public static final StreamCodec<ByteBuf, TensoraRidingAbilityPayload> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(TensoraRidingAbilityPayload::new, TensoraRidingAbilityPayload::action);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TensoraRidingAbilityPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player
                    && player.getVehicle() instanceof TensoraEntity tensora) {
                if (payload.action() == ACTION_RAM) {
                    tensora.triggerRidingDash(player);
                } else {
                    tensora.triggerRidingAbility(player);
                }
            }
        });
    }
}
