package com.ohyeah.ohyeahmod.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraEntity;
import com.ohyeah.ohyeahmod.network.TensoraRidingAbilityPayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** 天素罗骑乘技能快捷键（默认 R）。 */
public final class TensoraClientKeys {
    public static final KeyMapping RIDING_ABILITY = new KeyMapping(
            "key.ohyeah.tensora_ability",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "key.categories.ohyeah"
    );

    private TensoraClientKeys() {
    }

    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(RIDING_ABILITY);
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        while (RIDING_ABILITY.consumeClick()) {
            if (minecraft.player != null && minecraft.player.getVehicle() instanceof TensoraEntity) {
                PacketDistributor.sendToServer(TensoraRidingAbilityPayload.INSTANCE);
            }
        }
    }
}
