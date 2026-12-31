package com.ohyeah.ohyeahmod.client.model.tensora;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.ohyeah.ohyeahmod.OhYeah;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 将独立 Tensora runtime JSON 转为原生 ModelPart 层级。 */
public final class TensoraRuntimeModel {
    public static final ResourceLocation TENSORA_RESOURCE = ResourceLocation.fromNamespaceAndPath(
            OhYeah.MODID,
            "tensora/runtime/rc2/tensora/tensora.json"
    );
    public static final ResourceLocation EGG_RESOURCE = ResourceLocation.fromNamespaceAndPath(
            OhYeah.MODID,
            "tensora/runtime/rc2/tensora/egg.json"
    );
    private static final Object CACHE_LOCK = new Object();
    private static volatile RigData tensoraCache;
    private static volatile RigData eggCache;

    private TensoraRuntimeModel() {
    }

    public static LayerDefinition createTensoraLayer() {
        return createLayer(loadFresh(TENSORA_RESOURCE), false, false);
    }

    public static LayerDefinition createKingLayer() {
        return createLayer(loadFresh(TENSORA_RESOURCE), true, false);
    }

    public static LayerDefinition createEggLayer() {
        return createLayer(loadFresh(EGG_RESOURCE), false, true);
    }

    public static RigData loadTensora() {
        RigData cached = tensoraCache;
        if (cached == null) {
            synchronized (CACHE_LOCK) {
                cached = tensoraCache;
                if (cached == null) {
                    cached = loadFresh(TENSORA_RESOURCE);
                    tensoraCache = cached;
                }
            }
        }
        return cached;
    }

    public static RigData loadEgg() {
        RigData cached = eggCache;
        if (cached == null) {
            synchronized (CACHE_LOCK) {
                cached = eggCache;
                if (cached == null) {
                    cached = loadFresh(EGG_RESOURCE);
                    eggCache = cached;
                }
            }
        }
        return cached;
    }

    /** 客户端资源重载时刷新缓存；此后重建模型时读取最新资源包内容。 */
    public static void reload(ResourceManager resourceManager) {
        RigData tensora = load(resourceManager, TENSORA_RESOURCE);
        RigData egg = load(resourceManager, EGG_RESOURCE);
        synchronized (CACHE_LOCK) {
            tensoraCache = tensora;
            eggCache = egg;
        }
    }

    private static RigData loadFresh(ResourceLocation resource) {
        return load(Minecraft.getInstance().getResourceManager(), resource);
    }

    /** 成年/强壮使用 E2 图集，UV 高度只覆盖上半部原色区。 */
    public static int layerTextureWidth(RigData rig) {
        return rig.width();
    }

    public static int layerTextureHeight(RigData rig, boolean egg) {
        return egg ? rig.height() : rig.height() * 2;
    }

    private static LayerDefinition createLayer(RigData rig, boolean king, boolean egg) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild(
                "root",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F)
        );
        Map<String, List<BoneData>> children = new HashMap<>();
        for (BoneData bone : rig.bones()) {
            children.computeIfAbsent(bone.parent(), ignored -> new ArrayList<>()).add(bone);
        }
        addBones(root, new float[]{0.0F, 0.0F, 0.0F}, children.getOrDefault("root", List.of()), children, king);
        return LayerDefinition.create(mesh, rig.width(), layerTextureHeight(rig, egg));
    }

    private static void addBones(
            PartDefinition parentPart,
            float[] parentOrigin,
            List<BoneData> bones,
            Map<String, List<BoneData>> children,
            boolean king
    ) {
        for (BoneData bone : bones) {
            float[] origin = bone.origin();
            PartPose pose = PartPose.offset(
                    parentOrigin[0] - origin[0],
                    parentOrigin[1] - origin[1],
                    origin[2] - parentOrigin[2]
            );
            PartDefinition part = parentPart.addOrReplaceChild(bone.name(), CubeListBuilder.create(), pose);
            for (int index = 0; index < bone.cubes().size(); index++) {
                CubeData cube = bone.cubes().get(index);
                JsonObject geometry = cube.geometry(king);
                float[] from = array(geometry.getAsJsonArray("from"));
                float[] to = array(geometry.getAsJsonArray("to"));
                float[] center = geometry.has("rotation")
                        ? arrayOr(geometry, "origin", midpoint(from, to))
                        : origin;
                float rotationX = 0.0F;
                float rotationY = 0.0F;
                float rotationZ = 0.0F;
                if (geometry.has("rotation")) {
                    float[] rotation = array(geometry.getAsJsonArray("rotation"));
                    rotationX = Mth.DEG_TO_RAD * -rotation[0];
                    rotationY = Mth.DEG_TO_RAD * -rotation[1];
                    rotationZ = Mth.DEG_TO_RAD * rotation[2];
                }
                CubeListBuilder builder = CubeListBuilder.create();
                if (geometry.has("mirror") && geometry.get("mirror").getAsBoolean()) {
                    builder.mirror();
                }
                JsonArray uv = geometry.getAsJsonArray("uv");
                builder.texOffs(uv.get(0).getAsInt(), uv.get(1).getAsInt()).addBox(
                        center[0] - to[0],
                        center[1] - to[1],
                        from[2] - center[2],
                        to[0] - from[0],
                        to[1] - from[1],
                        to[2] - from[2],
                        new CubeDeformation(number(geometry, "inflate", 0.0F))
                );
                part.addOrReplaceChild(
                        "cube_" + index,
                        builder,
                        PartPose.offsetAndRotation(
                                origin[0] - center[0],
                                origin[1] - center[1],
                                center[2] - origin[2],
                                rotationX,
                                rotationY,
                                rotationZ
                        )
                );
            }
            addBones(part, origin, children.getOrDefault(bone.name(), List.of()), children, king);
        }
    }

    private static RigData load(ResourceManager resourceManager, ResourceLocation resource) {
        Resource packed = resourceManager.getResource(resource)
                .orElseThrow(() -> new IllegalStateException("Missing Tensora runtime resource: " + resource));
        try (InputStream stream = packed.open()) {
            String json = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            List<BoneData> bones = new ArrayList<>();
            for (JsonElement element : root.getAsJsonArray("bones")) {
                JsonObject bone = element.getAsJsonObject();
                List<CubeData> cubes = new ArrayList<>();
                if (bone.has("cubes")) {
                    for (JsonElement cube : bone.getAsJsonArray("cubes")) {
                        cubes.add(new CubeData(cube.getAsJsonObject()));
                    }
                }
                bones.add(new BoneData(
                        bone.get("name").getAsString(),
                        bone.get("parent").getAsString(),
                        array(bone.getAsJsonArray("origin")),
                        cubes
                ));
            }
            Map<String, ClipData> clips = new HashMap<>();
            if (root.has("clips")) {
                JsonElement clipsElement = root.get("clips");
                Iterable<JsonElement> clipElements = clipsElement.isJsonArray()
                        ? clipsElement.getAsJsonArray()
                        : clipsElement.getAsJsonObject().entrySet().stream().map(Map.Entry::getValue).toList();
                for (JsonElement element : clipElements) {
                    JsonObject clip = element.getAsJsonObject();
                    List<ChannelData> channels = new ArrayList<>();
                    for (JsonElement channelElement : clip.getAsJsonArray("channels")) {
                        JsonObject channel = channelElement.getAsJsonObject();
                        List<KeyData> keys = new ArrayList<>();
                        for (JsonElement keyElement : channel.getAsJsonArray("keys")) {
                            JsonObject key = keyElement.getAsJsonObject();
                            keys.add(new KeyData(
                                    number(key, "time", 0.0F),
                                    key.has("linear") && key.get("linear").getAsBoolean(),
                                    number(key, "x", 0.0F),
                                    number(key, "y", 0.0F),
                                    number(key, "z", 0.0F)
                            ));
                        }
                        channels.add(new ChannelData(
                                channel.get("bone").getAsString(),
                                channel.has("rotation") && channel.get("rotation").getAsBoolean(),
                                channel.has("scale") && channel.get("scale").getAsBoolean(),
                                keys
                        ));
                    }
                    clips.put(
                            clip.get("name").getAsString(),
                            new ClipData(
                                    clip.get("name").getAsString(),
                                    number(clip, "duration", 0.0F),
                                    clip.has("loop") && clip.get("loop").getAsBoolean(),
                                    channels
                            )
                    );
                }
            }
            if (bones.isEmpty()) {
                throw new IllegalStateException("Tensora runtime resource has no bones: " + resource);
            }
            return new RigData(
                    root.get("width").getAsInt(),
                    root.get("height").getAsInt(),
                    bones,
                    clips
            );
        } catch (IOException | RuntimeException exception) {
            throw new IllegalStateException("Unable to read Tensora runtime resource: " + resource, exception);
        }
    }

    private static float[] array(JsonArray array) {
        return new float[]{array.get(0).getAsFloat(), array.get(1).getAsFloat(), array.get(2).getAsFloat()};
    }

    private static float[] arrayOr(JsonObject object, String name, float[] fallback) {
        return object.has(name) ? array(object.getAsJsonArray(name)) : fallback;
    }

    private static float[] midpoint(float[] from, float[] to) {
        return new float[]{
                (from[0] + to[0]) * 0.5F,
                (from[1] + to[1]) * 0.5F,
                (from[2] + to[2]) * 0.5F
        };
    }

    private static float number(JsonObject object, String name, float fallback) {
        return object.has(name) ? object.get(name).getAsFloat() : fallback;
    }

    public record RigData(int width, int height, List<BoneData> bones, Map<String, ClipData> clips) {
    }

    public record BoneData(String name, String parent, float[] origin, List<CubeData> cubes) {
    }

    public record CubeData(JsonObject source) {
        public JsonObject geometry(boolean king) {
            if (king && source.has("strong")) {
                JsonObject merged = source.deepCopy();
                JsonObject strongOverride = source.getAsJsonObject("strong");
                for (Map.Entry<String, JsonElement> entry : strongOverride.entrySet()) {
                    merged.add(entry.getKey(), entry.getValue());
                }
                return merged;
            }
            return source;
        }
    }

    public record ClipData(String name, float duration, boolean loop, List<ChannelData> channels) {
    }

    public record ChannelData(String bone, boolean rotation, boolean scale, List<KeyData> keys) {
    }

    public record KeyData(float time, boolean linear, float x, float y, float z) {
    }
}
