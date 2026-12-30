package com.ohyeah.ohyeahmod.client.model.tensora;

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
    private static final String RESOURCE = "assets/ohyeah/tensora/runtime/rc2/tensora/tensora_lod.bin";
    private static final int CUBE_STRIDE = 152;
    private static final int MID_OFFSET = 0;
    private static final int FAR_OFFSET = 27;
    private static volatile TensoraLod instance;

    private final byte[] data;

    private TensoraLod(byte[] data) {
        this.data = data;
    }

    public static TensoraLod get() {
        TensoraLod local = instance;
        if (local == null) {
            synchronized (TensoraLod.class) {
                local = instance;
                if (local == null) {
                    local = new TensoraLod(load());
                    instance = local;
                }
            }
        }
        return local;
    }

    /**
     * 取某个方块在给定视距与视线方向下的可见面掩码。
     *
     * @param cubeIndex 方块在模型访问顺序中的序号
     * @param level 视距等级
     * @param dirX 相机方向（实体指向相机）在骨骼局部空间的分量，需为单位向量
     */
    public int mask(int cubeIndex, Level level, float dirX, float dirY, float dirZ) {
        if (level == Level.NEAR || cubeIndex < 0 || cubeIndex >= this.data.length / CUBE_STRIDE) {
            return ALL_FACES;
        }
        int base = cubeIndex * CUBE_STRIDE;
        if ((this.data[base] & 0x40) != 0) {
            return ALL_FACES;
        }
        int size = level == Level.MID ? 3 : 5;
        int offset = level == Level.MID ? MID_OFFSET : FAR_OFFSET;
        int bx = bin(1.0F - dirX, size);
        int by = bin(1.0F - dirY, size);
        int bz = bin(1.0F + dirZ, size);
        return this.data[base + offset + (bx * size + by) * size + bz] & 0x3F;
    }

    private static int bin(float value, int size) {
        int bin = (int) Math.floor(value * 0.5F * size);
        return Math.max(0, Math.min(size - 1, bin));
    }

    private static byte[] load() {
        try (InputStream stream = TensoraLod.class.getClassLoader().getResourceAsStream(RESOURCE)) {
            if (stream == null) {
                throw new IllegalStateException("Missing Tensora LOD resource: " + RESOURCE);
            }
            byte[] data = stream.readAllBytes();
            if (data.length == 0 || data.length % CUBE_STRIDE != 0) {
                throw new IllegalStateException("Unexpected Tensora LOD size: " + data.length);
            }
            return data;
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read Tensora LOD resource: " + RESOURCE, exception);
        }
    }
}
