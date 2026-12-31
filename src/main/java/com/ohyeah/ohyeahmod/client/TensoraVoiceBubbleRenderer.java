package com.ohyeah.ohyeahmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.List;

/** 在实体头顶绘制纯文字语音气泡：静止供阅读，随后上升淡出，不绘制底框。 */
public final class TensoraVoiceBubbleRenderer {
    private static final float WORLD_SCALE = TensoraVoiceBubbleManager.WORLD_SCALE;
    private static final double MAX_DISTANCE = TensoraVoiceBubbleManager.MAX_DISTANCE;
    private static final double FADE_START = TensoraVoiceBubbleManager.FADE_START;
    private static final double MAX_RISE_BLOCKS = TensoraVoiceBubbleManager.MAX_RISE_BLOCKS;
    private static final int MAX_RENDERED_BUBBLES = 64;
    private static final int TEXT_COLOR = 0xFFFFF2;

    private TensoraVoiceBubbleRenderer() {
    }

    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        long gameTime = minecraft.level.getGameTime();
        ResourceKey<Level> dimension = minecraft.level.dimension();
        TensoraVoiceBubbleManager.prune(gameTime, dimension);
        List<TensoraVoiceBubbleManager.Bubble> bubbles = TensoraVoiceBubbleManager.bubbles();
        if (bubbles.isEmpty()) {
            return;
        }
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Camera camera = event.getCamera();
        Vec3 cameraPos = camera.getPosition();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();
        Font font = minecraft.font;

        int rendered = 0;
        for (TensoraVoiceBubbleManager.Bubble bubble : bubbles) {
            if (rendered >= MAX_RENDERED_BUBBLES) {
                break;
            }
            float age = (float) (gameTime - bubble.startGameTime) + partialTick;
            float alpha = bubbleAlpha(bubble, age, cameraPos);
            if (alpha <= 0.01F) {
                continue;
            }
            rendered++;
            applyTransform(poseStack, bubble, age, camera, cameraPos);
            drawBubbleText(bufferSource, poseStack.last().pose(), font, bubble, alpha);
            poseStack.popPose();
        }
        bufferSource.endBatch();
    }

    /** 前 65% 时间完全静止供阅读，之后匀速上升并淡出；无水平抖动，避免文字闪烁。 */
    private static double riseOffset(TensoraVoiceBubbleManager.Bubble bubble, float age) {
        if (age <= 0.0F) {
            return 0.0D;
        }
        float holdTicks = bubble.lifetimeTicks * TensoraVoiceBubbleManager.HOLD_FRACTION;
        if (age <= holdTicks) {
            return 0.0D;
        }
        float riseTicks = Math.max(1.0F, bubble.lifetimeTicks - holdTicks);
        double progress = Mth.clamp((double) (age - holdTicks) / riseTicks, 0.0D, 1.0D);
        return MAX_RISE_BLOCKS * progress;
    }

    private static float bubbleAlpha(TensoraVoiceBubbleManager.Bubble bubble, float age, Vec3 cameraPos) {
        if (age < 0.0F || age >= bubble.lifetimeTicks) {
            return 0.0F;
        }
        double dx = cameraPos.x - bubble.x;
        double dy = cameraPos.y - (bubble.y + riseOffset(bubble, age));
        double dz = cameraPos.z - bubble.z;
        double distanceSq = dx * dx + dy * dy + dz * dz;
        if (distanceSq >= MAX_DISTANCE * MAX_DISTANCE) {
            return 0.0F;
        }
        float fadeInTicks = Math.min(4.0F, bubble.lifetimeTicks * 0.15F);
        float fadeOutTicks = Math.min(12.0F, bubble.lifetimeTicks * 0.25F);
        float fadeIn = Mth.clamp(age / fadeInTicks, 0.0F, 1.0F);
        float fadeOut = Mth.clamp((bubble.lifetimeTicks - age) / fadeOutTicks, 0.0F, 1.0F);
        float distanceFade = Mth.clamp(
                (float) ((MAX_DISTANCE - Math.sqrt(distanceSq)) / (MAX_DISTANCE - FADE_START)),
                0.0F,
                1.0F
        );
        return Mth.clamp(Math.min(fadeIn, fadeOut) * distanceFade, 0.0F, 1.0F);
    }

    private static void applyTransform(
            PoseStack poseStack,
            TensoraVoiceBubbleManager.Bubble bubble,
            float age,
            Camera camera,
            Vec3 cameraPos
    ) {
        poseStack.pushPose();
        poseStack.translate(
                bubble.x - cameraPos.x,
                bubble.y + riseOffset(bubble, age) - cameraPos.y,
                bubble.z - cameraPos.z
        );
        poseStack.mulPose(camera.rotation());
        float pop = 0.72F + 0.28F * Mth.clamp(age / 3.0F, 0.0F, 1.0F);
        float scale = WORLD_SCALE * pop;
        poseStack.scale(scale, -scale, scale);
    }

    private static void drawBubbleText(
            MultiBufferSource bufferSource,
            Matrix4f matrix,
            Font font,
            TensoraVoiceBubbleManager.Bubble bubble,
            float alpha
    ) {
        float top = -bubble.textHeightPx;
        int color = withAlpha(TEXT_COLOR, alpha);
        List<FormattedCharSequence> lines = bubble.lines;
        for (int index = 0; index < lines.size(); index++) {
            FormattedCharSequence line = lines.get(index);
            font.drawInBatch(
                    line,
                    -bubble.lineWidths[index] / 2.0F,
                    top + index * font.lineHeight,
                    color,
                    true,
                    matrix,
                    bufferSource,
                    Font.DisplayMode.NORMAL,
                    0,
                    LightTexture.FULL_BRIGHT
            );
        }
    }

    private static int withAlpha(int rgb, float alpha) {
        int alphaByte = Mth.clamp((int) (alpha * 255.0F), 0, 255);
        return (alphaByte << 24) | (rgb & 0xFFFFFF);
    }
}
