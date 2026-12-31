package com.ohyeah.ohyeahmod.client.model.tensora;

import com.ohyeah.ohyeahmod.OhYeah;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.io.InputStream;

/** 成年/强壮的可见面表（tensora_lod.bin）读取与方向采样。 */
public final class TensoraLod {
    public enum Level {
        NEAR,
        MID,
        FAR
    }

    /** 低六位顺序：DOWN、UP、WEST、NORTH、EAST、SOUTH。 */
    public static final int ALL_FACES = 0x3F;
    private static final ResourceLocation LOD_RESOURCE = ResourceLocation.fromNamespaceAndPath(
            OhYeah.MODID,
            "tensora/runtime/rc2/tensora/tensora_lod.bin"
    );
    private static final int CUBE_STRIDE = 152;
    private static final int MID_OFFSET = 0;
    private static final int FAR_OFFSET = 27;
    private static volatile TensoraLod instance;

    private volatile byte[] data;

    private TensoraLod(byte[] data) {
        this.data = data;
    }

    public static TensoraLod get() {
        TensoraLod local = instance;
        if (local == null) {
            synchronized (TensoraLod.class) {
                local = instance;
                if (local == null) {
                    local = new TensoraLod(load(Minecraft.getInstance().getResourceManager()));
                    instance = local;
                }
            }
        }
        return local;
    }

    /** 资源重载时原地替换数据，已有网格渲染器持有的单例引用立即生效。 */
    public static void reload(ResourceManager resourceManager) {
        byte[] loaded = load(resourceManager);
        TensoraLod local = instance;
        if (local == null) {
            instance = new TensoraLod(loaded);
        } else {
            local.data = loaded;
        }
    }

    /**
     * 取某个方块在给定视距与视线方向下的可见面掩码。
     *
     * @param cubeIndex 方块在模型访问顺序中的序号
     * @param level 视距等级
     * @param dirX 相机方向（实体指向相机）在骨骼局部空间的分量，需为单位向量
     */
    public int mask(int cubeIndex, Level level, float dirX, float dirY, float dirZ) {
        byte[] bytes = this.data;
        if (level == Level.NEAR || cubeIndex < 0 || cubeIndex >= bytes.length / CUBE_STRIDE) {
            return ALL_FACES;
        }
        int base = cubeIndex * CUBE_STRIDE;
        if ((bytes[base] & 0x40) != 0) {
            return ALL_FACES;
        }
        int size = level == Level.MID ? 3 : 5;
        int offset = level == Level.MID ? MID_OFFSET : FAR_OFFSET;
        int bx = bin(1.0F - dirX, size);
        int by = bin(1.0F - dirY, size);
        int bz = bin(1.0F + dirZ, size);
        return bytes[base + offset + (bx * size + by) * size + bz] & 0x3F;
    }

    private static int bin(float value, int size) {
        int bin = (int) Math.floor(value * 0.5F * size);
        return Math.max(0, Math.min(size - 1, bin));
    }

    private static byte[] load(ResourceManager resourceManager) {
        Resource resource = resourceManager.getResource(LOD_RESOURCE)
                .orElseThrow(() -> new IllegalStateException("Missing Tensora LOD resource: " + LOD_RESOURCE));
        try (InputStream stream = resource.open()) {
            byte[] bytes = stream.readAllBytes();
            if (bytes.length == 0 || bytes.length % CUBE_STRIDE != 0) {
                throw new IllegalStateException("Unexpected Tensora LOD size: " + bytes.length);
            }
            return bytes;
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read Tensora LOD resource: " + LOD_RESOURCE, exception);
        }
    }
}
