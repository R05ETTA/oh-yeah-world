package com.ohyeah.ohyeahmod.client.sound;

import com.ohyeah.ohyeahmod.entity.tensora.TensoraEntity;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraProfile;
import com.ohyeah.ohyeahmod.registry.ModSoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.List;

/** 独立天素罗客户端声音反馈：普通语音与围巾语音按 hasScarf() 切换。 */
public final class TensoraClientFeedback {
    private TensoraClientFeedback() {
    }

    public static void tickClient(TensoraEntity entity) {
        if (entity.hasScarf()) {
            ClientSoundManager.playAmbient(entity, TensoraScarfAmbientCatalog.get());
        } else {
            ClientSoundManager.playAmbient(entity, ModSoundEvents.TENSORA_AMBIENT_OH_YEAH.get());
        }
    }

    public static void handleClientEntityEvent(TensoraEntity entity, byte status) {
        switch (status) {
            case TensoraProfile.EVENT_HATCH -> play(
                    entity,
                    ModSoundEvents.TENSORA_HATCH_OH_YEAH.get(),
                    ClientSoundManager.PRIORITY_GROW_UP,
                    false
            );
            case TensoraProfile.EVENT_GROW_UP -> play(
                    entity,
                    entity.hasScarf()
                            ? ModSoundEvents.TENSORA_SCARF_GROW_UP_WAKING_UP.get()
                            : ModSoundEvents.TENSORA_GROW_UP_FOOD_GROWS.get(),
                    ClientSoundManager.PRIORITY_GROW_UP,
                    false
            );
            case TensoraProfile.EVENT_NOTICE_PLAYER -> {
                if (entity.hasScarf()) {
                    play(
                            entity,
                            ModSoundEvents.TENSORA_SCARF_NOTICE_WHO_ARE_YOU.get(),
                            ClientSoundManager.PRIORITY_NOTICE_PLAYER,
                            false
                    );
                } else {
                    playRandom(
                            entity,
                            ModSoundEvents.TENSORA_NOTICE_WHO_ARE_YOU.get(),
                            ModSoundEvents.TENSORA_NOTICE_LONELY.get(),
                            ClientSoundManager.PRIORITY_NOTICE_PLAYER,
                            false,
                            false
                    );
                }
            }
            case TensoraProfile.EVENT_EAT -> {
                if (entity.hasScarf()) {
                    play(
                            entity,
                            ModSoundEvents.TENSORA_SCARF_EAT_NANANA_YUMMY.get(),
                            ClientSoundManager.PRIORITY_EAT,
                            true
                    );
                } else {
                    playRandom(
                            entity,
                            ModSoundEvents.TENSORA_EAT_EAT_EAT.get(),
                            ModSoundEvents.TENSORA_EAT_HUNGRY_BABY.get(),
                            ClientSoundManager.PRIORITY_EAT,
                            true,
                            false
                    );
                }
            }
            case TensoraProfile.EVENT_EAT_FAVORITE -> play(
                    entity,
                    entity.hasScarf()
                            ? ModSoundEvents.TENSORA_SCARF_EAT_FAVORITE_CAKE.get()
                            : ModSoundEvents.TENSORA_EAT_FAVORITE_CHIPS.get(),
                    ClientSoundManager.PRIORITY_EAT_FAVORITE,
                    true
            );
            case TensoraProfile.EVENT_TAME_SUCCESS -> play(
                    entity,
                    entity.hasScarf()
                            ? ModSoundEvents.TENSORA_SCARF_TAME_THANKS_FOR_CAKE.get()
                            : ModSoundEvents.TENSORA_EAT_FAVORITE_CHIPS.get(),
                    ClientSoundManager.PRIORITY_TAME_SUCCESS,
                    true
            );
            case TensoraProfile.EVENT_DASH_START -> play(
                    entity,
                    ModSoundEvents.TENSORA_DASH_START.get(),
                    ClientSoundManager.PRIORITY_DASH_START,
                    false
            );
            case TensoraProfile.EVENT_RAM_START -> play(
                    entity,
                    ModSoundEvents.TENSORA_ATTACK_DECLARE_CURSE.get(),
                    ClientSoundManager.PRIORITY_ATTACK_DECLARE,
                    false
            );
            case TensoraProfile.EVENT_SIT -> play(
                    entity,
                    ModSoundEvents.TENSORA_SIT_DOWN.get(),
                    ClientSoundManager.PRIORITY_POSE,
                    false
            );
            case TensoraProfile.EVENT_STAND_UP -> play(
                    entity,
                    ModSoundEvents.TENSORA_ATTACK_END_GRUNT.get(),
                    ClientSoundManager.PRIORITY_POSE,
                    false
            );
            case TensoraProfile.EVENT_TEMPTED -> play(
                    entity,
                    ModSoundEvents.TENSORA_EAT_EAT_EAT.get(),
                    ClientSoundManager.PRIORITY_TEMPTED,
                    false
            );
            case TensoraProfile.EVENT_BREED_SUCCESS -> play(
                    entity,
                    entity.hasScarf()
                            ? ModSoundEvents.TENSORA_SCARF_BREED_ALL_MY_BABIES.get()
                            : ModSoundEvents.TENSORA_BREED_FOOD_GROWS.get(),
                    ClientSoundManager.PRIORITY_BREED_SUCCESS,
                    false
            );
            case TensoraProfile.EVENT_ATTACK_RAPID_BURST_SHOTS -> play(
                    entity,
                    ModSoundEvents.TENSORA_ATTACK_RAPID_BURST_SHOTS.get(),
                    ClientSoundManager.PRIORITY_ATTACK_SHOT,
                    false
            );
            case TensoraProfile.EVENT_ATTACK_DECLARE -> play(
                    entity,
                    ModSoundEvents.TENSORA_ATTACK_DECLARE_CURSE.get(),
                    ClientSoundManager.PRIORITY_ATTACK_DECLARE,
                    false
            );
            case TensoraProfile.EVENT_ATTACK_SINGLE_SHOT -> play(
                    entity,
                    ModSoundEvents.TENSORA_ATTACK_SINGLE_SHOT.get(),
                    ClientSoundManager.PRIORITY_ATTACK_SHOT,
                    false
            );
            case TensoraProfile.EVENT_ATTACK_END -> play(
                    entity,
                    ModSoundEvents.TENSORA_ATTACK_END_GRUNT.get(),
                    ClientSoundManager.PRIORITY_ATTACK_END,
                    false
            );
            case TensoraProfile.EVENT_HURT -> {
                if (entity.hasScarf()) {
                    playScarfHurt(entity);
                } else {
                    playRandom(
                            entity,
                            ModSoundEvents.TENSORA_HURT_OW_OW.get(),
                            ModSoundEvents.TENSORA_HURT_BAD_HUMAN_KNOCK.get(),
                            ClientSoundManager.PRIORITY_HURT,
                            true,
                            true
                    );
                }
            }
            case TensoraProfile.EVENT_STARTLE -> playRandom(
                    entity,
                    ModSoundEvents.TENSORA_STARTLE_SORRY.get(),
                    ModSoundEvents.TENSORA_STARTLE_CRY_SOB.get(),
                    ClientSoundManager.PRIORITY_HURT,
                    true,
                    true
            );
            case TensoraProfile.EVENT_DEATH -> ClientSoundManager.playDetachedAction(
                    entity,
                    entity.hasScarf()
                            ? ModSoundEvents.TENSORA_SCARF_DEATH_BAD_HUMAN_LEFT.get()
                            : ModSoundEvents.TENSORA_DEATH_SLEEPY.get(),
                    SoundSource.NEUTRAL,
                    ClientSoundManager.PRIORITY_DEATH,
                    false
            );
            default -> {
            }
        }
    }

    private static void playScarfHurt(TensoraEntity entity) {
        List<DeferredHolder<SoundEvent, SoundEvent>> variants = ModSoundEvents.TENSORA_SCARF_HURT_VARIANTS;
        SoundEvent chosen = variants.get(entity.getRandom().nextInt(variants.size())).get();
        play(entity, chosen, ClientSoundManager.PRIORITY_HURT, true, true);
    }

    private static void play(TensoraEntity entity, SoundEvent sound, int priority, boolean allowWhenSilenced) {
        ClientSoundManager.playAction(entity, sound, SoundSource.NEUTRAL, priority, allowWhenSilenced);
    }

    private static void play(
            TensoraEntity entity,
            SoundEvent sound,
            int priority,
            boolean allowWhenSilenced,
            boolean restartIfSameSound
    ) {
        ClientSoundManager.playAction(
                entity,
                sound,
                SoundSource.NEUTRAL,
                priority,
                allowWhenSilenced,
                restartIfSameSound
        );
    }

    private static void playRandom(
            TensoraEntity entity,
            SoundEvent first,
            SoundEvent second,
            int priority,
            boolean allowWhenSilenced,
            boolean restartIfSameSound
    ) {
        SoundEvent chosen = entity.getRandom().nextBoolean() ? first : second;
        play(entity, chosen, priority, allowWhenSilenced, restartIfSameSound);
    }
}
