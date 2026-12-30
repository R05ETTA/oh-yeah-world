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

/** 天素罗骑乘技能快捷键：技能 R（自动冲撞/喷射），冲撞 V。 */
public final class TensoraClientKeys {
    public static final KeyMapping RIDING_ABILITY = new KeyMapping(
            "key.ohyeah.tensora_ability",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "key.categories.ohyeah"
    );
    public static final KeyMapping RIDING_RAM = new KeyMapping(
            "key.ohyeah.tensora_ram",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "key.categories.ohyeah"
    );

    private TensoraClientKeys() {
    }

    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(RIDING_ABILITY);
        event.register(RIDING_RAM);
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        while (RIDING_ABILITY.consumeClick()) {
            send(minecraft, TensoraRidingAbilityPayload.ABILITY);
        }
        while (RIDING_RAM.consumeClick()) {
            send(minecraft, TensoraRidingAbilityPayload.RAM);
        }
    }

    private static void send(Minecraft minecraft, TensoraRidingAbilityPayload payload) {
        if (minecraft.player != null && minecraft.player.getVehicle() instanceof TensoraEntity) {
            PacketDistributor.sendToServer(payload);
        }
    }
}
