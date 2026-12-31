package com.ohyeah.ohyeahmod.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.ohyeah.ohyeahmod.OhYeah;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraEntity;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraForm;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraProfile;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import org.joml.Quaternionf;

/**
 * 骑乘天素罗时的 HUD：在经验条上方用 6 个栾栾贴图显示 18 发弹匣与逐渐恢复进度。
 * 每 3 发对应 1 个图标，未满的图标按当前装填比例以透明度渐亮。
 */
public final class TensoraRidingHud {
    private static final ResourceLocation LUANLUAN_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OhYeah.MODID, "textures/item/tensora_luanluan.png");
    private static final int ICON_COUNT = 6;
    private static final int ICON_SIZE = 16;
    private static final int TEXTURE_SIZE = 64;
    /** 图标底透明度（空槽）与满格透明度。 */
    private static final float EMPTY_ALPHA = 0.15F;
    private static final float FULL_ALPHA = 1.0F;

    private TensoraRidingHud() {
    }

    public static void registerLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(
                ResourceLocation.fromNamespaceAndPath(OhYeah.MODID, "tensora_riding_ammo"),
                TensoraRidingHud::render
        );
    }

    private static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }
        if (!(minecraft.player.getVehicle() instanceof TensoraEntity tensora)
                || tensora.getForm() != TensoraForm.TENSORA) {
            return;
        }
        int ammo = tensora.getLuanluanAmmo();
        int max = TensoraProfile.LUANLUAN_MAGAZINE_SIZE;
        int perIcon = Math.max(1, max / ICON_COUNT);
        float regenFraction = ammo < max
                ? tensora.getLuanluanAmmoRegen() / (float) TensoraProfile.LUANLUAN_AMMO_REGEN_TICKS
                : 0.0F;

        int totalWidth = ICON_COUNT * ICON_SIZE;
        int centerX = graphics.guiWidth() / 2;
        // 放在跳跃条上方、玩家血量行左侧的空白区域，与血量行垂直居中；屏幕太窄时回到图标行居中
        int x0 = centerX - 91 - 4 - totalWidth;
        int y0;
        if (x0 >= 2) {
            y0 = graphics.guiHeight() - 43;
        } else {
            x0 = Math.max(2, (graphics.guiWidth() - totalWidth) / 2);
            int statusTop = Math.max(minecraft.gui.leftHeight, minecraft.gui.rightHeight);
            int topEdge = graphics.guiHeight() - statusTop + 10;
            y0 = topEdge - ICON_SIZE - 2;
        }

        RenderSystem.enableBlend();
        for (int i = 0; i < ICON_COUNT; i++) {
            float fill = Math.max(0.0F, Math.min(perIcon, ammo - i * perIcon));
            if (i == ammo / perIcon) {
                fill = Math.min(perIcon, fill + regenFraction);
            }
            float alpha = EMPTY_ALPHA + (FULL_ALPHA - EMPTY_ALPHA) * (fill / perIcon);
            graphics.setColor(1.0F, 1.0F, 1.0F, alpha);
            graphics.blit(
                    LUANLUAN_TEXTURE,
                    x0 + i * ICON_SIZE,
                    y0,
                    ICON_SIZE,
                    ICON_SIZE,
                    0.0F,
                    0.0F,
                    TEXTURE_SIZE,
                    TEXTURE_SIZE,
                    TEXTURE_SIZE,
                    TEXTURE_SIZE
            );
        }
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);

        // dash 充能条：在栾栾弹药图标下方，3 格自动恢复，也可消耗弹药强制 dash
        int maxCharges = Math.max(1, TensoraProfile.DASH_MAX_CHARGES);
        int charges = tensora.getDashCharges();
        int recharge = tensora.getDashRecharge();
        float rechargeFraction = charges < maxCharges
                ? recharge / (float) TensoraProfile.DASH_RECHARGE_TICKS
                : 0.0F;
        int dashY = y0 + ICON_SIZE + 2;
        int dashHeight = 4;
        int gap = 2;
        int segWidth = Math.max(4, (totalWidth - gap * (maxCharges - 1)) / maxCharges);
        for (int i = 0; i < maxCharges; i++) {
            int segX = x0 + i * (segWidth + gap);
            graphics.fill(segX - 1, dashY - 1, segX + segWidth + 1, dashY + dashHeight + 1, 0xB0000000);
            float segFill = charges - i + (i == charges ? rechargeFraction : 0.0F);
            segFill = Math.max(0.0F, Math.min(1.0F, segFill));
            if (segFill > 0.0F) {
                int fillWidth = Math.max(1, Math.round(segWidth * segFill));
                graphics.fill(segX, dashY, segX + fillWidth, dashY + dashHeight, 0xFF6FD3FF);
            }
        }

        renderDashSpeedLines(graphics, deltaTracker, tensora);
        RenderSystem.disableBlend();
    }

    /** dash 期间在屏幕四周绘制径向速度线；随剩余 tick 渐隐、按游戏时间约每 45ms 抖动一次。 */
    private static void renderDashSpeedLines(GuiGraphics graphics, DeltaTracker deltaTracker, TensoraEntity tensora) {
        int dashTicks = tensora.getDashTicks();
        if (dashTicks <= 0) {
            return;
        }
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        float progress = Mth.clamp(dashTicks / (float) TensoraProfile.DASH_DURATION_TICKS, 0.0F, 1.0F);
        int alpha = (int) (255.0F * (0.12F + 0.38F * progress));
        int color = (alpha << 24) | 0xC8ECFF;
        double centerX = width * 0.5D;
        double centerY = height * 0.5D;
        double radius = Math.hypot(width, height) * 0.5D;
        double gameTime = tensora.level().getGameTime()
                + deltaTracker.getGameTimeDeltaPartialTick(false);
        long frameSeed = (long) (gameTime / 0.9D);
        RandomSource random = RandomSource.create(0x7E3A1L + frameSeed);
        for (int i = 0; i < 22; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            float inner = (float) (radius * (0.62D + random.nextDouble() * 0.16D));
            float length = (float) (radius * (0.16D + random.nextDouble() * 0.22D));
            float halfThickness = 0.8F + random.nextFloat() * 1.0F;
            graphics.pose().pushPose();
            graphics.pose().translate((float) centerX, (float) centerY, 0.0F);
            graphics.pose().mulPose(new Quaternionf().rotateZ((float) angle));
            graphics.fill(
                    Math.round(inner),
                    Math.round(-halfThickness),
                    Math.round(inner + length),
                    Math.round(halfThickness),
                    color
            );
            graphics.pose().popPose();
        }
    }
}
