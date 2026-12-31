package com.ohyeah.ohyeahmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.sounds.SoundEvent;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 客户端语音时长探测：按需读取语音 OGG 文件头与尾页 granule position 计算真实时长。
 */
public final class TensoraVoiceDuration {
    private static final double FALLBACK_SECONDS = 2.0D;
    private static final Map<ResourceLocation, Double> CACHE = new ConcurrentHashMap<>();

    private TensoraVoiceDuration() {
    }

    public static double secondsFor(SoundEvent sound) {
        ResourceLocation eventId = sound.getLocation();
        String soundPath = soundPath(eventId.getPath());
        if (soundPath == null) {
            return FALLBACK_SECONDS;
        }
        ResourceLocation file = ResourceLocation.fromNamespaceAndPath(
                eventId.getNamespace(),
                "sounds/" + soundPath + ".ogg"
        );
        Double cached = CACHE.get(file);
        if (cached != null) {
            return cached;
        }
        double seconds = readDuration(file);
        CACHE.put(file, seconds);
        return seconds;
    }

    private static String soundPath(String eventPath) {
        if (eventPath.startsWith("tensora.scarf_")) {
            return "entity/tensora/scarf/" + eventPath.substring("tensora.scarf_".length());
        }
        if ("tensora.grow_up_food_grows".equals(eventPath)) {
            // 该声音事件复用 breed_food_grows 音频
            return "entity/tensora/breed_food_grows";
        }
        if (eventPath.startsWith("tensora.")) {
            return "entity/tensora/" + eventPath.substring("tensora.".length());
        }
        return null;
    }

    private static double readDuration(ResourceLocation file) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getResourceManager() == null) {
            return FALLBACK_SECONDS;
        }
        Optional<Resource> resource = minecraft.getResourceManager().getResource(file);
        if (resource.isEmpty()) {
            return FALLBACK_SECONDS;
        }
        try (InputStream stream = resource.get().open()) {
            byte[] data = stream.readAllBytes();
            double parsed = parseDuration(data);
            return parsed > 0.05D ? parsed : FALLBACK_SECONDS;
        } catch (IOException | RuntimeException exception) {
            return FALLBACK_SECONDS;
        }
    }

    /** 解析 OGG Vorbis 或 OGG FLAC：采样率来自编码头，总采样数来自最后一个 OggS 页的 granule position。 */
    static double parseDuration(byte[] data) {
        int sampleRate = sampleRate(data);
        if (sampleRate <= 0) {
            return 0.0D;
        }
        int lastOgg = lastIndexOf(data, new byte[]{'O', 'g', 'g', 'S'});
        if (lastOgg < 0 || lastOgg + 14 > data.length) {
            return 0.0D;
        }
        long granule = 0L;
        for (int index = 0; index < 8; index++) {
            granule |= ((long) data[lastOgg + 6 + index] & 0xFFL) << (8 * index);
        }
        if (granule <= 0L || granule > (1L << 48)) {
            return 0.0D;
        }
        return (double) granule / (double) sampleRate;
    }

    private static int sampleRate(byte[] data) {
        int vorbis = indexOf(data, "vorbis".getBytes(StandardCharsets.US_ASCII));
        if (vorbis >= 0 && vorbis + 15 <= data.length) {
            return readIntLE(data, vorbis + 11);
        }
        int flac = indexOf(data, "fLaC".getBytes(StandardCharsets.US_ASCII));
        if (flac >= 0 && flac + 8 + 18 <= data.length) {
            int streamInfo = flac + 8;
            long packed = 0L;
            for (int index = 0; index < 8; index++) {
                packed = (packed << 8) | ((long) data[streamInfo + 10 + index] & 0xFFL);
            }
            long rate = (packed >>> 44) & 0xFFFFFL;
            if (rate > 0L && rate <= 192000L) {
                return (int) rate;
            }
        }
        return 0;
    }

    private static int readIntLE(byte[] data, int offset) {
        return (data[offset] & 0xFF)
                | ((data[offset + 1] & 0xFF) << 8)
                | ((data[offset + 2] & 0xFF) << 16)
                | ((data[offset + 3] & 0xFF) << 24);
    }

    private static int indexOf(byte[] data, byte[] pattern) {
        int limit = Math.min(data.length, 4096);
        outer:
        for (int index = 0; index <= limit - pattern.length; index++) {
            for (int offset = 0; offset < pattern.length; offset++) {
                if (data[index + offset] != pattern[offset]) {
                    continue outer;
                }
            }
            return index;
        }
        return -1;
    }

    private static int lastIndexOf(byte[] data, byte[] pattern) {
        for (int index = data.length - pattern.length; index >= 0; index--) {
            boolean match = true;
            for (int offset = 0; offset < pattern.length; offset++) {
                if (data[index + offset] != pattern[offset]) {
                    match = false;
                    break;
                }
            }
            if (match) {
                return index;
            }
        }
        return -1;
    }
}
