package com.ohyeah.ohyeahmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.ohyeah.ohyeahmod.registry.ModItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** 区肠围巾的客户端物品扩展；原版盔甲层不绘制头盔外壳。 */
public final class PinkScarfClientExtensions {
    private static final Model EMPTY_ARMOR_MODEL = new Model(RenderType::entityCutoutNoCull) {
        @Override
        public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        }
    };

    private static final IClientItemExtensions WARM_SCARF = new IClientItemExtensions() {
        @Override
        public Model getGenericArmorModel(
                LivingEntity livingEntity,
                ItemStack itemStack,
                EquipmentSlot equipmentSlot,
                HumanoidModel<?> original
        ) {
            return EMPTY_ARMOR_MODEL;
        }
    };

    private PinkScarfClientExtensions() {
    }

    public static void register(RegisterClientExtensionsEvent event) {
        event.registerItem(WARM_SCARF, ModItems.PINK_SCARF_WARM_SCARF.get());
    }
}
