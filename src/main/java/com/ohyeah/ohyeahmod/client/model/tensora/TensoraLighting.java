package com.ohyeah.ohyeahmod.client.model.tensora;

/** Tensora 实体的柔和光照参数：边缘法线柔化、腹底暖色、刘海额头阴影与相机柔光。 */
public final class TensoraLighting {
    /** 腹底暖色乘色。 */
    public static final float[] BELLY_WARM = {1.0F, 0.88F, 0.78F};
    public static final float BELLY_WARM_WEIGHT = 0.55F;

    /** 额头上部（刘海下）阴影强度：从顶部 0.74 渐隐到 1.0。 */
    public static final float FOREHEAD_SHADOW_TOP = 0.74F;
    /** 额头阴影向下覆盖头部高度的比例。 */
    public static final float FOREHEAD_SHADOW_DEPTH = 0.42F;

    /** 实心方块顶点法线向方块径向软化的权重。 */
    public static final float SMOOTH_NORMAL_WEIGHT = 0.35F;
    /** 判定为实心、需要柔化法线的最小方块尺寸。 */
    public static final float SMOOTH_NORMAL_MIN_SIZE = 1.5F;

    /** 相机方向柔光基础系数与增益。 */
    public static final float CAMERA_FILL_BASE = 0.92F;
    public static final float CAMERA_FILL_GAIN = 0.12F;

    private TensoraLighting() {
    }

    /**
     * Blockbench 坐标下（y 越小越靠上）某高度受到的刘海阴影系数。
     */
    public static float foreheadShadowFactor(double rawY, double headMinY, double headMaxY) {
        double height = Math.max(0.001D, headMaxY - headMinY);
        double t = (rawY - headMinY) / (height * FOREHEAD_SHADOW_DEPTH);
        t = Math.max(0.0D, Math.min(1.0D, t));
        return (float) (FOREHEAD_SHADOW_TOP + (1.0F - FOREHEAD_SHADOW_TOP) * t);
    }

    public static float clamp01(float value) {
        return value < 0.0F ? 0.0F : Math.min(1.0F, value);
    }
}
