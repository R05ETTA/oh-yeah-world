package com.ohyeah.ohyeahmod.advancement;

import com.ohyeah.ohyeahmod.OhYeah;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

/** 新天素罗进度 ID 定义。 */
public final class ModAdvancementIds {
    public static final String TENSORA_ROOT = "tensora_root";
    public static final String TENSORA_FEED_GROW = "tensora_feed_grow";
    public static final String TENSORA_TAME = "tensora_tame";
    public static final String TENSORA_BREED = "tensora_breed";
    public static final String TENSORA_LUANLUAN_STORAGE = "tensora_luanluan_storage";
    public static final String TENSORA_SCARF_FORM = "tensora_scarf_form";
    public static final String TENSORA_BEDSIDE_PAIR = "tensora_bedside_pair";
    public static final String TENSORA_FOOT_BALL = "tensora_foot_ball";
    public static final String TENSORA_DEFEAT_KING = "tensora_defeat_king";
    public static final String TENSORA_SHEAR_CAT_EARS = "tensora_shear_cat_ears";
    public static final String TENSORA_SCARF_DROP = "tensora_scarf_drop";
    public static final String TENSORA_RIDE = "tensora_ride";
    public static final String TENSORA_RAM_HIT = "tensora_ram_hit";
    public static final String TENSORA_LUANLUAN_HIT = "tensora_luanluan_hit";

    private ModAdvancementIds() {
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(OhYeah.MODID, path);
    }

    /** 进度树中的直接父进度；根进度返回空。 */
    public static Optional<String> parentOf(String advancementId) {
        return switch (advancementId) {
            case TENSORA_FEED_GROW, TENSORA_TAME, TENSORA_LUANLUAN_STORAGE, TENSORA_SCARF_FORM,
                    TENSORA_BEDSIDE_PAIR, TENSORA_SHEAR_CAT_EARS, TENSORA_SCARF_DROP -> Optional.of(TENSORA_ROOT);
            case TENSORA_BREED, TENSORA_FOOT_BALL, TENSORA_DEFEAT_KING, TENSORA_RIDE,
                    TENSORA_RAM_HIT, TENSORA_LUANLUAN_HIT -> Optional.of(TENSORA_TAME);
            default -> Optional.empty();
        };
    }
}
