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

/** 天素罗骑乘快捷键：栾栾喷射 R，dash V。 */
public final class TensoraClientKeys {
    public static final KeyMapping RIDING_SHOT = new KeyMapping(
            "key.ohyeah.tensora_shot",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "key.categories.ohyeah"
    );
    public static final KeyMapping RIDING_DASH = new KeyMapping(
            "key.ohyeah.tensora_dash",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "key.categories.ohyeah"
    );

    private TensoraClientKeys() {
    }

    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(RIDING_SHOT);
        event.register(RIDING_DASH);
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        while (RIDING_SHOT.consumeClick()) {
            send(minecraft, TensoraRidingAbilityPayload.SHOT);
        }
        while (RIDING_DASH.consumeClick()) {
            send(minecraft, TensoraRidingAbilityPayload.DASH);
        }
    }

    private static void send(Minecraft minecraft, TensoraRidingAbilityPayload payload) {
        if (minecraft.player != null && minecraft.player.getVehicle() instanceof TensoraEntity) {
            PacketDistributor.sendToServer(payload);
        }
    }
}
