package com.ohyeah.ohyeahmod.registry;

import com.ohyeah.ohyeahmod.OhYeah;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraScarfSounds;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public final class ModSoundEvents {
    private static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, OhYeah.MODID);

    // --- Independent Tensora ---
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_AMBIENT_OH_YEAH = register("tensora.ambient_oh_yeah");
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_HURT_OW_OW = register("tensora.hurt_ow_ow");
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_HURT_BAD_HUMAN_KNOCK = register("tensora.hurt_bad_human_knock");
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_DEATH_SLEEPY = register("tensora.death_sleepy");
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_EAT_EAT_EAT = register("tensora.eat_eat_eat");
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_EAT_HUNGRY_BABY = register("tensora.eat_hungry_baby");
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_EAT_FAVORITE_CHIPS = register("tensora.eat_favorite_chips");
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_BREED_FOOD_GROWS = register("tensora.breed_food_grows");
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_GROW_UP_FOOD_GROWS = register("tensora.grow_up_food_grows");
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_ATTACK_DECLARE_CURSE = register("tensora.attack_declare_curse");
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_ATTACK_SINGLE_SHOT = register("tensora.attack_single_shot");
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_ATTACK_END_GRUNT = register("tensora.attack_end_grunt");
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_NOTICE_WHO_ARE_YOU = register("tensora.notice_who_are_you");
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_NOTICE_LONELY = register("tensora.notice_lonely");
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_STARTLE_SORRY = register("tensora.startle_sorry");
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_HATCH_OH_YEAH = register("tensora.hatch_oh_yeah");
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_ATTACK_RAPID_BURST_SHOTS = register("tensora.attack_rapid_burst_shots");
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_STARTLE_CRY_SOB = register("tensora.startle_cry_sob");
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_DASH_START = register("tensora.dash_start");
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_SIT_DOWN = register("tensora.sit_down");

    // --- Independent Tensora: Scarf Luo voices (only when hasScarf()) ---
    public static final List<DeferredHolder<SoundEvent, SoundEvent>> TENSORA_SCARF_AMBIENT_VARIANTS =
            TensoraScarfSounds.AMBIENT.stream()
                    .map(voice -> register("tensora.scarf_" + voice.contentKey()))
                    .toList();
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_SCARF_HURT_CHIPS_FIRST_FOR_YOU =
            register("tensora.scarf_" + TensoraScarfSounds.HURT_CHIPS_FIRST_FOR_YOU);
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_SCARF_HURT_DONT_GRAB_ME_CRY =
            register("tensora.scarf_" + TensoraScarfSounds.HURT_DONT_GRAB_ME_CRY);
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_SCARF_HURT_CUTEST_FEET =
            register("tensora.scarf_" + TensoraScarfSounds.HURT_CUTEST_FEET);
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_SCARF_HURT_QUICK_ESCAPE =
            register("tensora.scarf_" + TensoraScarfSounds.HURT_QUICK_ESCAPE);
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_SCARF_HURT_BABY_UNCOMFORTABLE =
            register("tensora.scarf_" + TensoraScarfSounds.HURT_BABY_UNCOMFORTABLE);
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_SCARF_HURT_LYING_DOWN_PAIN =
            register("tensora.scarf_" + TensoraScarfSounds.HURT_LYING_DOWN_PAIN);
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_SCARF_HURT_SCARED_PLEASE_DONT =
            register("tensora.scarf_" + TensoraScarfSounds.HURT_SCARED_PLEASE_DONT);
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_SCARF_HURT_BULLIED_LET_GO =
            register("tensora.scarf_" + TensoraScarfSounds.HURT_BULLIED_LET_GO);
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_SCARF_HURT_BELLY_ACHE =
            register("tensora.scarf_" + TensoraScarfSounds.HURT_BELLY_ACHE);
    public static final List<DeferredHolder<SoundEvent, SoundEvent>> TENSORA_SCARF_HURT_VARIANTS = List.of(
            TENSORA_SCARF_HURT_CHIPS_FIRST_FOR_YOU,
            TENSORA_SCARF_HURT_DONT_GRAB_ME_CRY,
            TENSORA_SCARF_HURT_CUTEST_FEET,
            TENSORA_SCARF_HURT_QUICK_ESCAPE,
            TENSORA_SCARF_HURT_BABY_UNCOMFORTABLE,
            TENSORA_SCARF_HURT_LYING_DOWN_PAIN,
            TENSORA_SCARF_HURT_SCARED_PLEASE_DONT,
            TENSORA_SCARF_HURT_BULLIED_LET_GO,
            TENSORA_SCARF_HURT_BELLY_ACHE
    );
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_SCARF_DEATH_BAD_HUMAN_LEFT =
            register("tensora.scarf_" + TensoraScarfSounds.DEATH_BAD_HUMAN_LEFT);
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_SCARF_EAT_NANANA_YUMMY =
            register("tensora.scarf_" + TensoraScarfSounds.EAT_NANANA_YUMMY);
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_SCARF_BREED_ALL_MY_BABIES =
            register("tensora.scarf_" + TensoraScarfSounds.BREED_ALL_MY_BABIES);
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_SCARF_GROW_UP_WAKING_UP =
            register("tensora.scarf_" + TensoraScarfSounds.GROW_UP_WAKING_UP);
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_SCARF_NOTICE_WHO_ARE_YOU =
            register("tensora.scarf_" + TensoraScarfSounds.NOTICE_WHO_ARE_YOU);
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_SCARF_EAT_FAVORITE_CAKE =
            register("tensora.scarf_" + TensoraScarfSounds.EAT_FAVORITE_CAKE);
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSORA_SCARF_TAME_THANKS_FOR_CAKE =
            register("tensora.scarf_" + TensoraScarfSounds.TAME_THANKS_FOR_CAKE);

    private ModSoundEvents() {
    }

    public static void register(IEventBus modEventBus) {
        SOUND_EVENTS.register(modEventBus);
    }

    private static DeferredHolder<SoundEvent, SoundEvent> register(String path) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(OhYeah.MODID, path);
        return SOUND_EVENTS.register(path, () -> SoundEvent.createVariableRangeEvent(id));
    }
}
