package com.ohyeah.ohyeahmod.client.model.tensora;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 栾栾透明外壳网格：与 previewer（viewer/render.js）一致的平滑法线玻璃壳着色。
 *
 * <p>运行时点表已经处于 Minecraft 模型空间（原始 Blockbench 点经 x/16、y=(24-y)/16 转换），
 * 与卵内核心共用同一原点，不再额外偏移；每个顶点使用以外壳中心为球心的平滑径向法线，
 * 逐顶点计算颜色后由 GPU 插值，避免逐面纯色造成的棱面感。</p>
 */
public final class TensoraLuanluanShellMesh {
    private static final String RESOURCE = "assets/ohyeah/tensora/runtime/rc2/tensora/luanluan_shell.json";
    private static final TensoraLuanluanShellMesh INSTANCE = load();
    /** 原始 viewer 外壳球心 [0,8,0] 映射到运行时模型空间后的坐标。 */
    private static final float SHELL_CENTER_X = 0.0F;
    private static final float SHELL_CENTER_Y = 1.0F;
    private static final float SHELL_CENTER_Z = 0.0F;
    private static final int FULL_BRIGHT = 0xF0;

    private final List<float[]> points;
    private final List<Face> faces;
    private final List<Face> reducedFaces;
    private final Matrix4f scratchMatrix = new Matrix4f();
    private final Vector3f scratchView = new Vector3f();
    private final Vector3f scratchRight = new Vector3f();
    private final Vector3f scratchUp = new Vector3f();
    private final float[] cornerNx = new float[3];
    private final float[] cornerNy = new float[3];
    private final float[] cornerNz = new float[3];
    private final float[] cornerVx = new float[3];
    private final float[] cornerVy = new float[3];
    private final float[] cornerVz = new float[3];

    private TensoraLuanluanShellMesh(List<float[]> points, List<Face> faces, List<Face> reducedFaces) {
        this.points = points;
        this.faces = faces;
        this.reducedFaces = reducedFaces;
    }

    public static TensoraLuanluanShellMesh get() {
        return INSTANCE;
    }

    /**
     * @param far 远景使用 144 面简化表，近景使用 576 面完整表
     * @param camDirX 世界空间下实体指向相机的方向
     * @param camRightX 世界空间下相机右方向
     * @param camUpX 世界空间下相机上方向
     */
    public void render(
            PoseStack poseStack,
            VertexConsumer consumer,
            int packedLight,
            boolean far,
            float camDirX,
            float camDirY,
            float camDirZ,
            float camRightX,
            float camRightY,
            float camRightZ,
            float camUpX,
            float camUpY,
            float camUpZ
    ) {
        PoseStack.Pose pose = poseStack.last();
        this.scratchMatrix.set(pose.pose()).invert();
        this.scratchView.set(camDirX, camDirY, camDirZ);
        this.scratchMatrix.transformDirection(this.scratchView);
        this.scratchView.normalize();
        this.scratchRight.set(camRightX, camRightY, camRightZ);
        this.scratchMatrix.transformDirection(this.scratchRight);
        this.scratchRight.normalize();
        this.scratchUp.set(camUpX, camUpY, camUpZ);
        this.scratchMatrix.transformDirection(this.scratchUp);
        this.scratchUp.normalize();
        Vector3f view = this.scratchView;
        Vector3f right = this.scratchRight;
        Vector3f up = this.scratchUp;
        List<Face> chosen = far ? this.reducedFaces : this.faces;
        int overlayU = OverlayTexture.NO_OVERLAY & 0xFFFF;
        int overlayV = OverlayTexture.NO_OVERLAY >>> 16;
        for (Face face : chosen) {
            int[] indices = {face.a, face.b, face.c};
            boolean anyFront = false;
            for (int i = 0; i < 3; i++) {
                float[] point = this.points.get(indices[i]);
                float nx = point[0] - SHELL_CENTER_X;
                float ny = point[1] - SHELL_CENTER_Y;
                float nz = point[2] - SHELL_CENTER_Z;
                float length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
                if (length > 0.0001F) {
                    nx /= length;
                    ny /= length;
                    nz /= length;
                }
                this.cornerNx[i] = nx;
                this.cornerNy[i] = ny;
                this.cornerNz[i] = nz;
                this.cornerVx[i] = nx * right.x + ny * right.y + nz * right.z;
                this.cornerVy[i] = nx * up.x + ny * up.y + nz * up.z;
                this.cornerVz[i] = nx * view.x + ny * view.y + nz * view.z;
                if (this.cornerVz[i] > -0.01F) {
                    anyFront = true;
                }
            }
            if (!anyFront) {
                continue;
            }
            // 实体渲染类型按 QUADS 组织顶点，每个三角形补一个退化顶点凑成四边形，
            // 否则 3 顶点一组会与相邻面错位、被拼成乱序四边形。
            for (int i = 0; i < 4; i++) {
                int corner = i < 3 ? i : 2;
                float vx = this.cornerVx[corner];
                float vy = this.cornerVy[corner];
                float vz = this.cornerVz[corner];
                float d = Math.max(0.0F, vz);
                float rim = 1.0F - d;
                float shine = Math.max(
                        peak((d - 0.43F) * 7.0F)
                                * peak((vx + 0.37F) * 1.8F)
                                * Mth.clamp(vy * 3.0F, 0.0F, 1.0F),
                        peak((vx - 0.54F) * 5.5F)
                                * peak((vy - 0.49F + 0.55F * (vx - 0.54F)) * 8.0F)
                );
                float gold = Math.max(peak(d * 5.0F), peak((vy + 0.86F) * 9.0F) * rim);
                float red = 1.0F;
                float green = Math.min(1.0F, 0.635F + 0.196F * gold + 0.416F * shine);
                float blue = Math.min(1.0F, 0.102F + 0.231F * gold + shine);
                float alpha = Math.min(
                        0.97F,
                        0.0627F + 0.608F * rim * rim + 0.353F * gold + 0.843F * shine
                );
                this.emit(
                        consumer,
                        pose,
                        indices[corner],
                        this.cornerNx[corner],
                        this.cornerNy[corner],
                        this.cornerNz[corner],
                        red,
                        green,
                        blue,
                        alpha,
                        overlayU,
                        overlayV
                );
            }
        }
    }

    private static float peak(float value) {
        return Math.max(0.0F, 1.0F - value * value);
    }

    private void emit(
            VertexConsumer consumer,
            PoseStack.Pose pose,
            int pointIndex,
            float nx,
            float ny,
            float nz,
            float red,
            float green,
            float blue,
            float alpha,
            int overlayU,
            int overlayV
    ) {
        float[] point = this.points.get(pointIndex);
        consumer.addVertex(pose, point[0], point[1], point[2])
                .setColor(red, green, blue, alpha)
                .setUv(0.5F, 0.5F)
                .setUv1(overlayU, overlayV)
                .setUv2(FULL_BRIGHT, FULL_BRIGHT)
                .setNormal(pose, nx, ny, nz);
    }

    private static TensoraLuanluanShellMesh load() {
        try (InputStream stream = TensoraLuanluanShellMesh.class.getClassLoader().getResourceAsStream(RESOURCE)) {
            if (stream == null) {
                throw new IllegalStateException("Missing Tensora egg shell resource: " + RESOURCE);
            }
            String json = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            List<float[]> points = new ArrayList<>();
            for (JsonElement element : root.getAsJsonArray("points")) {
                JsonArray point = element.getAsJsonArray();
                points.add(new float[]{point.get(0).getAsFloat(), point.get(1).getAsFloat(), point.get(2).getAsFloat()});
            }
            List<Face> faces = readFaces(root.getAsJsonArray("faces"));
            List<Face> reduced = root.has("reduced")
                    ? readFaces(root.getAsJsonArray("reduced"))
                    : faces;
            return new TensoraLuanluanShellMesh(points, faces, reduced);
        } catch (IOException | RuntimeException exception) {
            throw new IllegalStateException("Unable to read Tensora egg shell resource", exception);
        }
    }

    private static List<Face> readFaces(JsonArray array) {
        List<Face> faces = new ArrayList<>();
        for (JsonElement element : array) {
            JsonArray face = element.getAsJsonArray();
            faces.add(new Face(
                    face.get(0).getAsInt(),
                    face.get(1).getAsInt(),
                    face.get(2).getAsInt()
            ));
        }
        return faces;
    }

    private record Face(int a, int b, int c) {
    }
}
