package com.ohyeah.ohyeahmod.client;

import com.ohyeah.ohyeahmod.data.TensoraVoiceLines;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 语音字幕气泡的客户端状态管理。
 *
 * <p>每次天素罗语音真正开始播放时生成一个气泡，气泡在头顶升起并淡出；
 * 同一实体的多条语音会按当前存活气泡数量向上堆叠。</p>
 */
public final class TensoraVoiceBubbleManager {
    private static final int MIN_LIFETIME_TICKS = 32;
    private static final int MAX_LIFETIME_TICKS = 700;
    private static final int READING_BASE_TICKS = 30;
    private static final float READING_TICKS_PER_PIXEL = 0.5F;
    private static final int AUDIO_TAIL_TICKS = 12;
    static final float WORLD_SCALE = 0.026F;
    static final int MAX_TEXT_WIDTH = 140;
    static final double MAX_DISTANCE = 32.0D;
    static final double FADE_START = 24.0D;
    static final double MAX_RISE_BLOCKS = 0.9D;
    static final float HOLD_FRACTION = 0.65F;
    private static final int MAX_BUBBLES = 64;
    private static final int MAX_STACK_PER_ANCHOR = 8;
    private static final double STACK_GAP = 0.14D;
    private static final double HEAD_OFFSET = 0.30D;
    private static final List<Bubble> BUBBLES = new ArrayList<>();

    private TensoraVoiceBubbleManager() {
    }

    static List<Bubble> bubbles() {
        return BUBBLES;
    }

    public static void onVoicePlayed(LivingEntity entity, SoundEvent sound) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || entity == null || sound == null) {
            return;
        }
        if (minecraft.player != null
                && minecraft.player.distanceToSqr(entity) > MAX_DISTANCE * MAX_DISTANCE) {
            return;
        }
        long gameTime = minecraft.level.getGameTime();
        ResourceKey<Level> dimension = minecraft.level.dimension();
        prune(gameTime, dimension);

        Component text = dialogueFor(sound);
        int lifetimeTicks = lifetimeTicks(minecraft, text, sound);
        List<FormattedCharSequence> lines = List.copyOf(minecraft.font.split(text, MAX_TEXT_WIDTH));
        int[] lineWidths = new int[lines.size()];
        for (int index = 0; index < lines.size(); index++) {
            lineWidths[index] = minecraft.font.width(lines.get(index));
        }
        int textHeightPx = lines.size() * minecraft.font.lineHeight;
        double heightBlocks = textHeightPx * WORLD_SCALE;

        int activeOnAnchor = 0;
        for (Bubble bubble : BUBBLES) {
            if (bubble.dimension.equals(dimension) && bubble.anchorId == entity.getId()) {
                activeOnAnchor++;
            }
        }
        if (activeOnAnchor >= MAX_STACK_PER_ANCHOR) {
            for (int index = 0; index < BUBBLES.size(); index++) {
                Bubble old = BUBBLES.get(index);
                if (old.dimension.equals(dimension) && old.anchorId == entity.getId()) {
                    BUBBLES.remove(index);
                    break;
                }
            }
        }

        double y = entity.getY() + entity.getBbHeight() + HEAD_OFFSET;
        for (Bubble bubble : BUBBLES) {
            if (bubble.dimension.equals(dimension) && bubble.anchorId == entity.getId()) {
                // 为新气泡预留旧气泡整个上升区间，两者不会交叉叠加
                double top = bubble.y + MAX_RISE_BLOCKS + bubble.heightBlocks + STACK_GAP;
                if (top > y) {
                    y = top;
                }
            }
        }
        BUBBLES.add(new Bubble(
                lines,
                lineWidths,
                textHeightPx,
                heightBlocks,
                dimension,
                entity.getId(),
                entity.getX(),
                y,
                entity.getZ(),
                gameTime,
                lifetimeTicks
        ));
        while (BUBBLES.size() > MAX_BUBBLES) {
            BUBBLES.remove(0);
        }
    }

    static void prune(long gameTime, ResourceKey<Level> dimension) {
        Iterator<Bubble> iterator = BUBBLES.iterator();
        while (iterator.hasNext()) {
            Bubble bubble = iterator.next();
            if (!bubble.dimension.equals(dimension) || gameTime - bubble.startGameTime >= bubble.lifetimeTicks) {
                iterator.remove();
            }
        }
    }

    public static void clear() {
        BUBBLES.clear();
    }

    private static Component dialogueFor(SoundEvent sound) {
        ResourceLocation id = sound.getLocation();
        return Component.translatable(TensoraVoiceLines.KEY_PREFIX + id.getPath());
    }

    /** 气泡存在时间同时参考台词阅读量与语音真实时长。 */
    private static int lifetimeTicks(Minecraft minecraft, Component text, SoundEvent sound) {
        int readingTicks = READING_BASE_TICKS
                + Math.round(minecraft.font.width(text) * READING_TICKS_PER_PIXEL);
        int audioTicks = (int) Math.ceil(TensoraVoiceDuration.secondsFor(sound) * 20.0D) + AUDIO_TAIL_TICKS;
        return Mth.clamp(Math.max(readingTicks, audioTicks), MIN_LIFETIME_TICKS, MAX_LIFETIME_TICKS);
    }

    static final class Bubble {
        final List<FormattedCharSequence> lines;
        final int[] lineWidths;
        final int textHeightPx;
        final double heightBlocks;
        final ResourceKey<Level> dimension;
        final int anchorId;
        final double x;
        final double y;
        final double z;
        final long startGameTime;
        final int lifetimeTicks;

        Bubble(
                List<FormattedCharSequence> lines,
                int[] lineWidths,
                int textHeightPx,
                double heightBlocks,
                ResourceKey<Level> dimension,
                int anchorId,
                double x,
                double y,
                double z,
                long startGameTime,
                int lifetimeTicks
        ) {
            this.lines = lines;
            this.lineWidths = lineWidths;
            this.textHeightPx = textHeightPx;
            this.heightBlocks = heightBlocks;
            this.dimension = dimension;
            this.anchorId = anchorId;
            this.x = x;
            this.y = y;
            this.z = z;
            this.startGameTime = startGameTime;
            this.lifetimeTicks = lifetimeTicks;
        }
    }
}
