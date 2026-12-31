package com.ohyeah.ohyeahmod.client.model.tensora;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Tensora runtime 动画控制器：支持多段动画按权重混合、平滑插值与通道累积。 */
public final class TensoraAnimationController {
    private static final float[] SAMPLE = new float[3];

    private TensoraAnimationController() {
    }

    /** 单段待播放动画。time 为秒，权重按片段累加。 */
    public record Play(String clip, float weight, float time) {
    }

    public static Map<String, ModelPart> indexBones(ModelPart root, TensoraRuntimeModel.RigData rig) {
        Map<String, ModelPart> result = new HashMap<>();
        Map<String, ModelPart> parents = new HashMap<>();
        parents.put("root", root);
        for (TensoraRuntimeModel.BoneData bone : rig.bones()) {
            ModelPart parent = parents.get(bone.parent());
            if (parent == null) {
                continue;
            }
            ModelPart part = parent.getChild(bone.name());
            parents.put(bone.name(), part);
            result.put(bone.name(), part);
        }
        return result;
    }

    public static void apply(
            ModelPart root,
            Map<String, ModelPart> bones,
            List<ModelPart> allParts,
            TensoraRuntimeModel.RigData rig,
            List<Play> plays
    ) {
        for (ModelPart part : allParts) {
            part.resetPose();
        }
        if (plays.isEmpty()) {
            return;
        }

        for (Play play : plays) {
            float weight = play.weight();
            if (weight <= 0.0F) {
                continue;
            }
            TensoraRuntimeModel.ClipData clip = rig.clips().get(play.clip());
            if (clip == null || clip.duration() <= 0.0F) {
                continue;
            }
            float time = play.time();
            boolean ambientLoop = "lay".equals(play.clip()) || "nibble".equals(play.clip()) || "rock".equals(play.clip());
            if (clip.loop() || ambientLoop) {
                time = time % clip.duration();
                if (time < 0.0F) {
                    time += clip.duration();
                }
            } else {
                time = Mth.clamp(time, 0.0F, clip.duration());
            }
            for (TensoraRuntimeModel.ChannelData channel : clip.channels()) {
                if (channel.keys().isEmpty()) {
                    continue;
                }
                ModelPart part = bones.get(channel.bone());
                if (part == null) {
                    continue;
                }
                sample(channel.keys(), time);
                float x = SAMPLE[0];
                float y = SAMPLE[1];
                float z = SAMPLE[2];
                if (channel.rotation()) {
                    part.xRot += -x * weight * Mth.DEG_TO_RAD;
                    part.yRot += -y * weight * Mth.DEG_TO_RAD;
                    part.zRot += z * weight * Mth.DEG_TO_RAD;
                } else if (channel.scale()) {
                    part.xScale *= 1.0F + weight * (x - 1.0F);
                    part.yScale *= 1.0F + weight * (y - 1.0F);
                    part.zScale *= 1.0F + weight * (z - 1.0F);
                } else {
                    part.x += -x * weight;
                    part.y += -y * weight;
                    part.z += z * weight;
                }
            }
        }
    }

    private static void sample(List<TensoraRuntimeModel.KeyData> keys, float time) {
        TensoraRuntimeModel.KeyData first = keys.get(0);
        if (time <= first.time()) {
            SAMPLE[0] = first.x();
            SAMPLE[1] = first.y();
            SAMPLE[2] = first.z();
            return;
        }
        for (int index = 1; index < keys.size(); index++) {
            TensoraRuntimeModel.KeyData next = keys.get(index);
            if (time <= next.time()) {
                TensoraRuntimeModel.KeyData previous = keys.get(index - 1);
                float span = Math.max(0.0001F, next.time() - previous.time());
                float weight = Mth.clamp((time - previous.time()) / span, 0.0F, 1.0F);
                if (!next.linear()) {
                    weight = weight * weight * (3.0F - 2.0F * weight);
                }
                SAMPLE[0] = Mth.lerp(weight, previous.x(), next.x());
                SAMPLE[1] = Mth.lerp(weight, previous.y(), next.y());
                SAMPLE[2] = Mth.lerp(weight, previous.z(), next.z());
                return;
            }
        }
        TensoraRuntimeModel.KeyData last = keys.get(keys.size() - 1);
        SAMPLE[0] = last.x();
        SAMPLE[1] = last.y();
        SAMPLE[2] = last.z();
    }
}
