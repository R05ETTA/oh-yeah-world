package com.ohyeah.ohyeahmod.network;

import com.ohyeah.ohyeahmod.OhYeah;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 客户端骑乘快捷键触发天素罗技能的网络包。 */
public record TensoraRidingAbilityPayload() implements CustomPacketPayload {
    public static final TensoraRidingAbilityPayload INSTANCE = new TensoraRidingAbilityPayload();
    public static final CustomPacketPayload.Type<TensoraRidingAbilityPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(
                    OhYeah.MODID,
                    "tensora_riding_ability"
            ));
    public static final StreamCodec<RegistryFriendlyByteBuf, TensoraRidingAbilityPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TensoraRidingAbilityPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player
                    && player.getVehicle() instanceof TensoraEntity tensora) {
                tensora.triggerRidingAbility(player);
            }
        });
    }
}
