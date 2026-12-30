package com.ohyeah.ohyeahmod.client.model.tensora;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tensora 自定义网格渲染器。
 *
 * <p>所有视距都走这里：中远景按可见面表（成年）或保守方向剔除（幼年）裁剪面片；
 * 同时应用 TensoraLighting 的暖色腹底、额头阴影、柔化法线与相机柔光。</p>
 */
public final class TensoraMeshRenderer {
    private static final float[][] FACE_DIRECTIONS = {
            {0, -1, 0}, {0, 1, 0}, {-1, 0, 0}, {0, 0, -1}, {1, 0, 0}, {0, 0, 1}
    };
    private static final int FACE_DOWN = 0;
    private static final int FACE_NORTH = 3;
    /** 幼年保守方向筛选只作用于封闭体积组；头发与五官薄片保持双向可见。 */
    private static final Set<String> CONSERVATIVE_EGG_BONES = Set.of("dome", "belly", "pad_l", "pad_r");
    private static final float CONSERVATIVE_DOT_LIMIT = -0.15F;

    private final ModelPart rootPart;
    private final Map<String, ModelPart> bones;
    private final Map<String, List<String>> childrenByBone;
    private final List<String> topLevelBones;
    private final Map<String, List<CompiledCube>> cubesByBone;
    private final boolean conservativeCull;
    private final boolean egg;
    private final float headMinY;
    private final float headMaxY;
    private final TensoraLod lod = TensoraLod.get();
    private final Matrix4f scratchMatrix = new Matrix4f();
    private final Vector3f scratchDir = new Vector3f();
    private final Quaternionf scratchQuat = new Quaternionf();

    public TensoraMeshRenderer(
            ModelPart rootPart,
            TensoraRuntimeModel.RigData rig,
            Map<String, ModelPart> bones,
            boolean king,
            int textureWidth,
            int textureHeight,
            boolean conservativeCull
    ) {
        this.rootPart = rootPart;
        this.bones = bones;
        this.conservativeCull = conservativeCull;
        this.egg = conservativeCull;
        this.childrenByBone = new HashMap<>();
        this.cubesByBone = new HashMap<>();
        Map<String, Integer> lodIndex = new HashMap<>();
        int counter = 0;
        List<String> top = new ArrayList<>();
        Map<String, List<TensoraRuntimeModel.CubeData>> rawCubes = new HashMap<>();
        float minHeadY = Float.MAX_VALUE;
        float maxHeadY = -Float.MAX_VALUE;
        for (TensoraRuntimeModel.BoneData bone : rig.bones()) {
            if ("root".equals(bone.parent())) {
                top.add(bone.name());
            }
            childrenByBone.computeIfAbsent(bone.parent(), ignored -> new ArrayList<>()).add(bone.name());
            rawCubes.put(bone.name(), bone.cubes());
            // tensora_lod.bin 按 Java 节点访问顺序排列：同组方块先于子组，即 JSON 的骨骼前序 + 方块顺序。
            for (int i = 0; i < bone.cubes().size(); i++) {
                lodIndex.put(bone.name() + "#" + i, counter++);
            }
            if ("head".equals(bone.name()) || "face".equals(bone.name())) {
                for (TensoraRuntimeModel.CubeData cube : bone.cubes()) {
                    JsonObject geometry = cube.geometry(king);
                    float[] from = array(geometry, "from");
                    float[] to = array(geometry, "to");
                    minHeadY = Math.min(minHeadY, Math.min(from[1], to[1]));
                    maxHeadY = Math.max(maxHeadY, Math.max(from[1], to[1]));
                }
            }
        }
        this.topLevelBones = top;
        this.headMinY = minHeadY == Float.MAX_VALUE ? 0.0F : minHeadY;
        this.headMaxY = maxHeadY == -Float.MAX_VALUE ? 1.0F : maxHeadY;
        for (TensoraRuntimeModel.BoneData bone : rig.bones()) {
            List<CompiledCube> compiled = new ArrayList<>();
            List<TensoraRuntimeModel.CubeData> cubes = rawCubes.getOrDefault(bone.name(), List.of());
            for (int i = 0; i < cubes.size(); i++) {
                Integer index = lodIndex.get(bone.name() + "#" + i);
                compiled.add(this.compileCube(
                        bone,
                        cubes.get(i),
                        king,
                        textureWidth,
                        textureHeight,
                        index == null ? -1 : index
                ));
            }
            if (!compiled.isEmpty()) {
                this.cubesByBone.put(bone.name(), compiled);
            }
        }
    }

    public void render(
            PoseStack poseStack,
            VertexConsumer consumer,
            int packedLight,
            int packedOverlay,
            int color,
            TensoraLod.Level level,
            float cameraDirX,
            float cameraDirY,
            float cameraDirZ
    ) {
        poseStack.pushPose();
        applyPartTransform(poseStack, this.rootPart);
        this.scratchMatrix.set(poseStack.last().pose()).invert();
        this.scratchDir.set(cameraDirX, cameraDirY, cameraDirZ);
        this.scratchMatrix.transformDirection(this.scratchDir);
        float rootX = this.scratchDir.x();
        float rootY = this.scratchDir.y();
        float rootZ = this.scratchDir.z();
        for (String name : this.topLevelBones) {
            this.renderBone(name, poseStack, consumer, packedLight, packedOverlay, color, level, rootX, rootY, rootZ);
        }
        poseStack.popPose();
    }

    private void renderBone(
            String name,
            PoseStack poseStack,
            VertexConsumer consumer,
            int packedLight,
            int packedOverlay,
            int color,
            TensoraLod.Level level,
            float parentX,
            float parentY,
            float parentZ
    ) {
        ModelPart part = this.bones.get(name);
        if (part == null || !part.visible) {
            return;
        }
        poseStack.pushPose();
        applyPartTransform(poseStack, part);
        float localX = parentX;
        float localY = parentY;
        float localZ = parentZ;
        if (part.xRot != 0.0F || part.yRot != 0.0F || part.zRot != 0.0F) {
            this.scratchQuat.rotationZYX(part.zRot, part.yRot, part.xRot).conjugate();
            this.scratchDir.set(parentX, parentY, parentZ);
            this.scratchQuat.transform(this.scratchDir).normalize();
            localX = this.scratchDir.x();
            localY = this.scratchDir.y();
            localZ = this.scratchDir.z();
        }
        this.renderCubes(name, poseStack, consumer, packedLight, packedOverlay, color, level, localX, localY, localZ);
        List<String> children = this.childrenByBone.getOrDefault(name, List.of());
        for (String child : children) {
            this.renderBone(child, poseStack, consumer, packedLight, packedOverlay, color, level, localX, localY, localZ);
        }
        poseStack.popPose();
    }

    private void renderCubes(
            String boneName,
            PoseStack poseStack,
            VertexConsumer consumer,
            int packedLight,
            int packedOverlay,
            int color,
            TensoraLod.Level level,
            float dirX,
            float dirY,
            float dirZ
    ) {
        List<CompiledCube> cubes = this.cubesByBone.get(boneName);
        if (cubes == null) {
            return;
        }
        float baseR = ((color >> 16) & 0xFF) / 255.0F;
        float baseG = ((color >> 8) & 0xFF) / 255.0F;
        float baseB = (color & 0xFF) / 255.0F;
        float baseA = ((color >>> 24) & 0xFF) / 255.0F;
        for (CompiledCube cube : cubes) {
            int mask = this.resolveMask(boneName, cube, level, dirX, dirY, dirZ);
            if (mask == 0) {
                continue;
            }
            poseStack.pushPose();
            poseStack.translate(cube.tx / 16.0F, cube.ty / 16.0F, cube.tz / 16.0F);
            if (cube.rotationQuaternion != null) {
                poseStack.mulPose(cube.rotationQuaternion);
            }
            PoseStack.Pose pose = poseStack.last();
            for (int face = 0; face < 6; face++) {
                if ((mask & (1 << face)) == 0) {
                    continue;
                }
                for (int vertex = 0; vertex < 4; vertex++) {
                    int index = face * 4 + vertex;
                    int posOffset = index * 3;
                    int uvOffset = index * 2;
                    float emitNx = cube.emitNormals[posOffset];
                    float emitNy = cube.emitNormals[posOffset + 1];
                    float emitNz = cube.emitNormals[posOffset + 2];
                    float lightNx = cube.lightNormals[posOffset];
                    float lightNy = cube.lightNormals[posOffset + 1];
                    float lightNz = cube.lightNormals[posOffset + 2];
                    float facing = TensoraLighting.clamp01(
                            lightNx * dirX + lightNy * dirY + lightNz * dirZ
                    );
                    float fill = TensoraLighting.CAMERA_FILL_BASE + TensoraLighting.CAMERA_FILL_GAIN * facing;
                    float r = clamp01(baseR * cube.tints[posOffset] * fill);
                    float g = clamp01(baseG * cube.tints[posOffset + 1] * fill);
                    float b = clamp01(baseB * cube.tints[posOffset + 2] * fill);
                    consumer.addVertex(
                                    pose,
                                    cube.positions[posOffset] / 16.0F,
                                    cube.positions[posOffset + 1] / 16.0F,
                                    cube.positions[posOffset + 2] / 16.0F
                            )
                            .setColor(r, g, b, baseA)
                            .setUv(cube.uvs[uvOffset], cube.uvs[uvOffset + 1])
                            .setUv1(packedOverlay & 0xFFFF, packedOverlay >>> 16)
                            .setUv2(packedLight & 0xFFFF, packedLight >>> 16)
                            .setNormal(pose, emitNx, emitNy, emitNz);
                }
            }
            poseStack.popPose();
        }
    }

    private static float clamp01(float value) {
        return value < 0.0F ? 0.0F : Math.min(1.0F, value);
    }

    private int resolveMask(String boneName, CompiledCube cube, TensoraLod.Level level, float dirX, float dirY, float dirZ) {
        if (this.conservativeCull && level != TensoraLod.Level.NEAR) {
            if (!CONSERVATIVE_EGG_BONES.contains(boneName)) {
                return TensoraLod.ALL_FACES;
            }
            int mask = 0;
            for (int face = 0; face < 6; face++) {
                float nx = cube.faceNormalsBone[face * 3];
                float ny = cube.faceNormalsBone[face * 3 + 1];
                float nz = cube.faceNormalsBone[face * 3 + 2];
                if (nx * dirX + ny * dirY + nz * dirZ > CONSERVATIVE_DOT_LIMIT) {
                    mask |= 1 << face;
                }
            }
            return mask;
        }
        return this.lod.mask(cube.lodIndex, level, dirX, dirY, dirZ);
    }

    private void applyPartTransform(PoseStack poseStack, ModelPart part) {
        poseStack.translate(part.x / 16.0F, part.y / 16.0F, part.z / 16.0F);
        if (part.xRot != 0.0F || part.yRot != 0.0F || part.zRot != 0.0F) {
            this.scratchQuat.rotationZYX(part.zRot, part.yRot, part.xRot);
            poseStack.mulPose(this.scratchQuat);
        }
        if (part.xScale != 1.0F || part.yScale != 1.0F || part.zScale != 1.0F) {
            poseStack.scale(part.xScale, part.yScale, part.zScale);
        }
    }

    private CompiledCube compileCube(
            TensoraRuntimeModel.BoneData bone,
            TensoraRuntimeModel.CubeData cubeData,
            boolean king,
            int textureWidth,
            int textureHeight,
            int lodIndex
    ) {
        JsonObject geometry = cubeData.geometry(king);
        float[] from = array(geometry, "from");
        float[] to = array(geometry, "to");
        float[] uv = array2(geometry, "uv");
        float inflate = number(geometry, "inflate", 0.0F);
        boolean mirror = geometry.has("mirror") && geometry.get("mirror").getAsBoolean();
        float[] boneOrigin = bone.origin();
        boolean hasRotation = geometry.has("rotation");
        float[] rotation = hasRotation ? array(geometry, "rotation") : new float[]{0F, 0F, 0F};
        float[] center = hasRotation ? array(geometry, "origin") : boneOrigin;

        float tx = boneOrigin[0] - center[0];
        float ty = boneOrigin[1] - center[1];
        float tz = center[2] - boneOrigin[2];
        float rotX = Mth.DEG_TO_RAD * -rotation[0];
        float rotY = Mth.DEG_TO_RAD * -rotation[1];
        float rotZ = Mth.DEG_TO_RAD * rotation[2];
        Quaternionf rotationQuaternion = new Quaternionf().rotationZYX(rotZ, rotY, rotX);

        float dx = to[0] - from[0];
        float dy = to[1] - from[1];
        float dz = to[2] - from[2];
        float x0 = center[0] - to[0] - inflate;
        float y0 = center[1] - to[1] - inflate;
        float z0 = from[2] - center[2] - inflate;
        float x1 = center[0] - from[0] + inflate;
        float y1 = center[1] - from[1] + inflate;
        float z1 = to[2] - center[2] + inflate;
        if (mirror) {
            float tmp = x0;
            x0 = x1;
            x1 = tmp;
        }

        float u0 = uv[0];
        float v0 = uv[1];
        float uA = u0;
        float uB = u0 + dz;
        float uC = u0 + dz + dx;
        float uD = u0 + dz + 2.0F * dx;
        float uE = u0 + dz + dx + dz;
        float uF = u0 + dz + dx + dz + dx;
        float vA = v0;
        float vB = v0 + dz;
        float vC = v0 + dz + dy;

        float[][] verts = {
                {x0, y0, z0}, {x1, y0, z0}, {x1, y1, z0}, {x0, y1, z0},
                {x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}, {x0, y1, z1}
        };
        int[][] faceVerts = {
                {5, 4, 0, 1},
                {2, 3, 7, 6},
                {0, 4, 7, 3},
                {1, 0, 3, 2},
                {5, 1, 2, 6},
                {4, 5, 6, 7}
        };
        float[][] faceRects = {
                {uB, vA, uC, vB},
                {uC, vB, uD, vA},
                {uA, vB, uB, vC},
                {uB, vB, uC, vC},
                {uC, vB, uE, vC},
                {uE, vB, uF, vC}
        };

        float boxCenterX = (x0 + x1) * 0.5F;
        float boxCenterY = (y0 + y1) * 0.5F;
        float boxCenterZ = (z0 + z1) * 0.5F;
        boolean solid = dx >= TensoraLighting.SMOOTH_NORMAL_MIN_SIZE
                && dy >= TensoraLighting.SMOOTH_NORMAL_MIN_SIZE
                && dz >= TensoraLighting.SMOOTH_NORMAL_MIN_SIZE;
        boolean headSkin = "head".equals(bone.name()) || "face".equals(bone.name());
        boolean belly = "belly".equals(bone.name());

        float[] positions = new float[6 * 4 * 3];
        float[] uvs = new float[6 * 4 * 2];
        float[] emitNormals = new float[6 * 4 * 3];
        float[] lightNormals = new float[6 * 4 * 3];
        float[] tints = new float[6 * 4 * 3];
        float[] faceNormalsBone = new float[6 * 3];
        for (int face = 0; face < 6; face++) {
            float p2 = faceRects[face][0];
            float p3 = faceRects[face][1];
            float p4 = faceRects[face][2];
            float p5 = faceRects[face][3];
            float[] cornerU = {p4, p2, p2, p4};
            float[] cornerV = {p3, p3, p5, p5};
            float[] dir = FACE_DIRECTIONS[face];
            float faceNx = mirror ? -dir[0] : dir[0];
            float faceNy = dir[1];
            float faceNz = dir[2];
            Vector3f faceNormalBone = rotationQuaternion.transform(new Vector3f(faceNx, faceNy, faceNz)).normalize();
            faceNormalsBone[face * 3] = faceNormalBone.x();
            faceNormalsBone[face * 3 + 1] = faceNormalBone.y();
            faceNormalsBone[face * 3 + 2] = faceNormalBone.z();
            for (int vertex = 0; vertex < 4; vertex++) {
                int sourceIndex = mirror ? 3 - vertex : vertex;
                int vertexIndex = faceVerts[face][sourceIndex];
                int index = face * 4 + vertex;
                int posOffset = index * 3;
                float px = verts[vertexIndex][0];
                float py = verts[vertexIndex][1];
                float pz = verts[vertexIndex][2];
                positions[posOffset] = px;
                positions[posOffset + 1] = py;
                positions[posOffset + 2] = pz;
                int uvOffset = index * 2;
                uvs[uvOffset] = cornerU[sourceIndex] / textureWidth;
                uvs[uvOffset + 1] = cornerV[sourceIndex] / textureHeight;

                float ex = faceNx;
                float ey = faceNy;
                float ez = faceNz;
                if (!this.egg && solid) {
                    float rx = px - boxCenterX;
                    float ry = py - boxCenterY;
                    float rz = pz - boxCenterZ;
                    float length = (float) Math.sqrt(rx * rx + ry * ry + rz * rz);
                    if (length > 0.0001F) {
                        float weight = TensoraLighting.SMOOTH_NORMAL_WEIGHT;
                        ex = faceNx * (1.0F - weight) + rx / length * weight;
                        ey = faceNy * (1.0F - weight) + ry / length * weight;
                        ez = faceNz * (1.0F - weight) + rz / length * weight;
                        float emitLength = (float) Math.sqrt(ex * ex + ey * ey + ez * ez);
                        if (emitLength > 0.0001F) {
                            ex /= emitLength;
                            ey /= emitLength;
                            ez /= emitLength;
                        }
                    }
                }
                emitNormals[posOffset] = ex;
                emitNormals[posOffset + 1] = ey;
                emitNormals[posOffset + 2] = ez;
                Vector3f lightNormal = rotationQuaternion.transform(new Vector3f(ex, ey, ez)).normalize();
                lightNormals[posOffset] = lightNormal.x();
                lightNormals[posOffset + 1] = lightNormal.y();
                lightNormals[posOffset + 2] = lightNormal.z();

                float tintR = 1.0F;
                float tintG = 1.0F;
                float tintB = 1.0F;
                if (belly && face == FACE_DOWN) {
                    float w = TensoraLighting.BELLY_WARM_WEIGHT;
                    tintR *= 1.0F * (1.0F - w) + TensoraLighting.BELLY_WARM[0] * w;
                    tintG *= 1.0F * (1.0F - w) + TensoraLighting.BELLY_WARM[1] * w;
                    tintB *= 1.0F * (1.0F - w) + TensoraLighting.BELLY_WARM[2] * w;
                }
                if (!this.egg && headSkin && face == FACE_NORTH) {
                    double rawY = (vertexIndex == 0 || vertexIndex == 1 || vertexIndex == 4 || vertexIndex == 5)
                            ? to[1]
                            : from[1];
                    float factor = TensoraLighting.foreheadShadowFactor(rawY, this.headMinY, this.headMaxY);
                    tintR *= factor;
                    tintG *= factor;
                    tintB *= factor;
                }
                tints[posOffset] = tintR;
                tints[posOffset + 1] = tintG;
                tints[posOffset + 2] = tintB;
            }
        }
        Quaternionf pathRotation = (rotX != 0.0F || rotY != 0.0F || rotZ != 0.0F)
                ? new Quaternionf().rotationZYX(rotZ, rotY, rotX)
                : null;
        return new CompiledCube(
                tx, ty, tz,
                pathRotation,
                positions, uvs, emitNormals, lightNormals, faceNormalsBone, tints, lodIndex
        );
    }

    private static float[] array(JsonObject object, String name) {
        var array = object.getAsJsonArray(name);
        return new float[]{array.get(0).getAsFloat(), array.get(1).getAsFloat(), array.get(2).getAsFloat()};
    }

    private static float[] array2(JsonObject object, String name) {
        var array = object.getAsJsonArray(name);
        return new float[]{array.get(0).getAsFloat(), array.get(1).getAsFloat()};
    }

    private static float number(JsonObject object, String name, float fallback) {
        return object.has(name) ? object.get(name).getAsFloat() : fallback;
    }

    private static final class CompiledCube {
        final float tx;
        final float ty;
        final float tz;
        final Quaternionf rotationQuaternion;
        final float[] positions;
        final float[] uvs;
        final float[] emitNormals;
        final float[] lightNormals;
        final float[] faceNormalsBone;
        final float[] tints;
        final int lodIndex;

        CompiledCube(
                float tx,
                float ty,
                float tz,
                Quaternionf rotationQuaternion,
                float[] positions,
                float[] uvs,
                float[] emitNormals,
                float[] lightNormals,
                float[] faceNormalsBone,
                float[] tints,
                int lodIndex
        ) {
            this.tx = tx;
            this.ty = ty;
            this.tz = tz;
            this.rotationQuaternion = rotationQuaternion;
            this.positions = positions;
            this.uvs = uvs;
            this.emitNormals = emitNormals;
            this.lightNormals = lightNormals;
            this.faceNormalsBone = faceNormalsBone;
            this.tints = tints;
            this.lodIndex = lodIndex;
        }
    }
}
