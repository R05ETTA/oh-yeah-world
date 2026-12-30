package com.ohyeah.ohyeahmod.worldgen;

import com.ohyeah.ohyeahmod.entity.tensora.TensoraProfile;

import java.util.List;

/**
 * 集中管理所有生物群系修改（如自然生成规则）。
 */
public final class ModEntityBiomeModifiers {
    private ModEntityBiomeModifiers() {
    }

    public static List<NaturalSpawnPlan> naturalSpawns() {
        return List.of(
                new NaturalSpawnPlan(
                        "tensora_spawn",
                        TensoraProfile.SPECIES_ID,
                        TensoraProfile.SPAWN_WEIGHT,
                        TensoraProfile.SPAWN_MIN_GROUP,
                        TensoraProfile.SPAWN_MAX_GROUP,
                        TensoraProfile.SPAWN_BIOMES
                )
        );
    }

    public static String summary() {
        return "已配置 " + naturalSpawns().size() + " 个生成计划";
    }

    public record NaturalSpawnPlan(
            String planId,
            String speciesId,
            int weight,
            int minGroup,
            int maxGroup,
            List<String> biomes
    ) {
        @Override
        public String toString() {
            return "计划：" + planId + "（物种：" + speciesId
                    + "，权重：" + weight
                    + "，群组 " + minGroup + "-" + maxGroup
                    + "，群系 " + String.join(", ", biomes) + "）";
        }
    }
}
