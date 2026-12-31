package com.ohyeah.ohyeahmod.data;

import com.ohyeah.ohyeahmod.OhYeah;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraScarfSounds;
import com.ohyeah.ohyeahmod.registry.ModSoundEvents;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.SoundDefinitionsProvider;

/**
 * 声音定义文件生成器 (sounds.json)
 */
public final class ModSoundDefinitionsProvider extends SoundDefinitionsProvider {
    public ModSoundDefinitionsProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, OhYeah.MODID, existingFileHelper);
    }

    @Override
    public void registerSounds() {
        // --- Independent Tensora ---
        add(ModSoundEvents.TENSORA_AMBIENT_OH_YEAH, definition().subtitle("subtitles.ohyeah.tensora.ambient_oh_yeah").with(sound("ohyeah:entity/tensora/ambient_oh_yeah")));
        add(ModSoundEvents.TENSORA_HURT_OW_OW, definition().subtitle("subtitles.ohyeah.tensora.hurt_ow_ow").with(sound("ohyeah:entity/tensora/hurt_ow_ow")));
        add(ModSoundEvents.TENSORA_HURT_BAD_HUMAN_KNOCK, definition().subtitle("subtitles.ohyeah.tensora.hurt_bad_human_knock").with(sound("ohyeah:entity/tensora/hurt_bad_human_knock")));
        add(ModSoundEvents.TENSORA_DEATH_SLEEPY, definition().subtitle("subtitles.ohyeah.tensora.death_sleepy").with(sound("ohyeah:entity/tensora/death_sleepy")));
        add(ModSoundEvents.TENSORA_EAT_EAT_EAT, definition().subtitle("subtitles.ohyeah.tensora.eat_eat_eat").with(sound("ohyeah:entity/tensora/eat_eat_eat")));
        add(ModSoundEvents.TENSORA_EAT_HUNGRY_BABY, definition().subtitle("subtitles.ohyeah.tensora.eat_hungry_baby").with(sound("ohyeah:entity/tensora/eat_hungry_baby")));
        add(ModSoundEvents.TENSORA_EAT_FAVORITE_CHIPS, definition().subtitle("subtitles.ohyeah.tensora.eat_favorite_chips").with(sound("ohyeah:entity/tensora/eat_favorite_chips")));
        add(ModSoundEvents.TENSORA_BREED_FOOD_GROWS, definition().subtitle("subtitles.ohyeah.tensora.breed_food_grows").with(sound("ohyeah:entity/tensora/breed_food_grows")));
        add(ModSoundEvents.TENSORA_GROW_UP_FOOD_GROWS, definition().subtitle("subtitles.ohyeah.tensora.grow_up_food_grows").with(sound("ohyeah:entity/tensora/breed_food_grows"))); // 复用
        add(ModSoundEvents.TENSORA_ATTACK_DECLARE_CURSE, definition().subtitle("subtitles.ohyeah.tensora.attack_declare_curse").with(sound("ohyeah:entity/tensora/attack_declare_curse")));
        add(ModSoundEvents.TENSORA_ATTACK_SINGLE_SHOT, definition().subtitle("subtitles.ohyeah.tensora.attack_single_shot").with(sound("ohyeah:entity/tensora/attack_single_shot")));
        add(ModSoundEvents.TENSORA_ATTACK_END_GRUNT, definition().subtitle("subtitles.ohyeah.tensora.attack_end_grunt").with(sound("ohyeah:entity/tensora/attack_end_grunt")));
        add(ModSoundEvents.TENSORA_NOTICE_WHO_ARE_YOU, definition().subtitle("subtitles.ohyeah.tensora.notice_who_are_you").with(sound("ohyeah:entity/tensora/notice_who_are_you")));
        add(ModSoundEvents.TENSORA_NOTICE_LONELY, definition().subtitle("subtitles.ohyeah.tensora.notice_lonely").with(sound("ohyeah:entity/tensora/notice_lonely")));
        add(ModSoundEvents.TENSORA_STARTLE_SORRY, definition().subtitle("subtitles.ohyeah.tensora.startle_sorry").with(sound("ohyeah:entity/tensora/startle_sorry")));
        add(ModSoundEvents.TENSORA_HATCH_OH_YEAH, definition().subtitle("subtitles.ohyeah.tensora.hatch_oh_yeah").with(sound("ohyeah:entity/tensora/hatch_oh_yeah")));
        add(ModSoundEvents.TENSORA_ATTACK_RAPID_BURST_SHOTS, definition().subtitle("subtitles.ohyeah.tensora.attack_rapid_burst_shots").with(sound("ohyeah:entity/tensora/attack_rapid_burst_shots")));
        add(ModSoundEvents.TENSORA_STARTLE_CRY_SOB, definition().subtitle("subtitles.ohyeah.tensora.startle_cry_sob").with(sound("ohyeah:entity/tensora/startle_cry_sob")));
        add(ModSoundEvents.TENSORA_DASH_START, definition().subtitle("subtitles.ohyeah.tensora.dash_start").with(sound("ohyeah:entity/tensora/dash_start")));
        add(ModSoundEvents.TENSORA_SIT_DOWN, definition().subtitle("subtitles.ohyeah.tensora.sit_down").with(sound("ohyeah:entity/tensora/sit_down")));

        // --- Independent Tensora: Scarf Luo voices ---
        for (int index = 0; index < ModSoundEvents.TENSORA_SCARF_AMBIENT_VARIANTS.size(); index++) {
            TensoraScarfSounds.AmbientVoice voice = TensoraScarfSounds.AMBIENT.get(index);
            add(
                    ModSoundEvents.TENSORA_SCARF_AMBIENT_VARIANTS.get(index),
                    definition()
                            .subtitle("subtitles.ohyeah.tensora.scarf_ambient")
                            .with(sound("ohyeah:" + voice.soundPath()))
            );
        }
        add(ModSoundEvents.TENSORA_SCARF_HURT_CHIPS_FIRST_FOR_YOU, definition().subtitle("subtitles.ohyeah.tensora.scarf_hurt").with(sound(scarfSound(TensoraScarfSounds.HURT_CHIPS_FIRST_FOR_YOU))));
        add(ModSoundEvents.TENSORA_SCARF_HURT_DONT_GRAB_ME_CRY, definition().subtitle("subtitles.ohyeah.tensora.scarf_hurt").with(sound(scarfSound(TensoraScarfSounds.HURT_DONT_GRAB_ME_CRY))));
        add(ModSoundEvents.TENSORA_SCARF_HURT_CUTEST_FEET, definition().subtitle("subtitles.ohyeah.tensora.scarf_hurt").with(sound(scarfSound(TensoraScarfSounds.HURT_CUTEST_FEET))));
        add(ModSoundEvents.TENSORA_SCARF_HURT_QUICK_ESCAPE, definition().subtitle("subtitles.ohyeah.tensora.scarf_hurt").with(sound(scarfSound(TensoraScarfSounds.HURT_QUICK_ESCAPE))));
        add(ModSoundEvents.TENSORA_SCARF_HURT_BABY_UNCOMFORTABLE, definition().subtitle("subtitles.ohyeah.tensora.scarf_hurt").with(sound(scarfSound(TensoraScarfSounds.HURT_BABY_UNCOMFORTABLE))));
        add(ModSoundEvents.TENSORA_SCARF_HURT_LYING_DOWN_PAIN, definition().subtitle("subtitles.ohyeah.tensora.scarf_hurt").with(sound(scarfSound(TensoraScarfSounds.HURT_LYING_DOWN_PAIN))));
        add(ModSoundEvents.TENSORA_SCARF_HURT_SCARED_PLEASE_DONT, definition().subtitle("subtitles.ohyeah.tensora.scarf_hurt").with(sound(scarfSound(TensoraScarfSounds.HURT_SCARED_PLEASE_DONT))));
        add(ModSoundEvents.TENSORA_SCARF_HURT_BULLIED_LET_GO, definition().subtitle("subtitles.ohyeah.tensora.scarf_hurt").with(sound(scarfSound(TensoraScarfSounds.HURT_BULLIED_LET_GO))));
        add(ModSoundEvents.TENSORA_SCARF_HURT_BELLY_ACHE, definition().subtitle("subtitles.ohyeah.tensora.scarf_hurt").with(sound(scarfSound(TensoraScarfSounds.HURT_BELLY_ACHE))));
        add(ModSoundEvents.TENSORA_SCARF_DEATH_BAD_HUMAN_LEFT, definition().subtitle("subtitles.ohyeah.tensora.scarf_death").with(sound(scarfSound(TensoraScarfSounds.DEATH_BAD_HUMAN_LEFT))));
        add(ModSoundEvents.TENSORA_SCARF_EAT_NANANA_YUMMY, definition().subtitle("subtitles.ohyeah.tensora.scarf_eat").with(sound(scarfSound(TensoraScarfSounds.EAT_NANANA_YUMMY))));
        add(ModSoundEvents.TENSORA_SCARF_BREED_ALL_MY_BABIES, definition().subtitle("subtitles.ohyeah.tensora.scarf_breed_success").with(sound(scarfSound(TensoraScarfSounds.BREED_ALL_MY_BABIES))));
        add(ModSoundEvents.TENSORA_SCARF_GROW_UP_WAKING_UP, definition().subtitle("subtitles.ohyeah.tensora.scarf_grow_up").with(sound(scarfSound(TensoraScarfSounds.GROW_UP_WAKING_UP))));
        add(ModSoundEvents.TENSORA_SCARF_NOTICE_WHO_ARE_YOU, definition().subtitle("subtitles.ohyeah.tensora.scarf_notice").with(sound(scarfSound(TensoraScarfSounds.NOTICE_WHO_ARE_YOU))));
        add(ModSoundEvents.TENSORA_SCARF_EAT_FAVORITE_CAKE, definition().subtitle("subtitles.ohyeah.tensora.scarf_eat_favorite").with(sound(scarfSound(TensoraScarfSounds.EAT_FAVORITE_CAKE))));
        add(ModSoundEvents.TENSORA_SCARF_TAME_THANKS_FOR_CAKE, definition().subtitle("subtitles.ohyeah.tensora.scarf_tame").with(sound(scarfSound(TensoraScarfSounds.TAME_THANKS_FOR_CAKE))));
    }

    private static String scarfSound(String contentKey) {
        return "ohyeah:entity/tensora/scarf/" + contentKey;
    }
}
