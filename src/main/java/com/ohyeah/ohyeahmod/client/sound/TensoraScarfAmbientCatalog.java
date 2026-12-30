package com.ohyeah.ohyeahmod.client.sound;

import com.ohyeah.ohyeahmod.entity.tensora.TensoraScarfSounds;
import com.ohyeah.ohyeahmod.registry.ModSoundEvents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;

/** 天素罗围巾状态下的围巾罗语音环境音池；仅在 hasScarf() 时启用。 */
@OnlyIn(Dist.CLIENT)
public final class TensoraScarfAmbientCatalog {
    private static ClientSoundManager.AmbientCatalog catalog;

    public static ClientSoundManager.AmbientCatalog get() {
        if (catalog == null) {
            catalog = create();
        }
        return catalog;
    }

    private static ClientSoundManager.AmbientCatalog create() {
        if (ModSoundEvents.TENSORA_SCARF_AMBIENT_VARIANTS.size() != TensoraScarfSounds.AMBIENT.size()) {
            throw new IllegalStateException("Tensora scarf ambient event and metadata counts differ");
        }

        List<ClientSoundManager.AmbientVoice> voices = new ArrayList<>(TensoraScarfSounds.AMBIENT.size());
        for (int index = 0; index < TensoraScarfSounds.AMBIENT.size(); index++) {
            TensoraScarfSounds.AmbientVoice voice = TensoraScarfSounds.AMBIENT.get(index);
            double duration = voice.durationSeconds();
            double weight = duration <= 6.0D ? 6.0D : duration <= 12.0D ? 3.0D : 1.0D;
            voices.add(new ClientSoundManager.AmbientVoice(
                    "tensora_scarf:" + voice.contentKey(),
                    ModSoundEvents.TENSORA_SCARF_AMBIENT_VARIANTS.get(index).get(),
                    weight,
                    duration > 12.0D
            ));
        }
        return new ClientSoundManager.AmbientCatalog("tensora_scarf:ambient", voices);
    }

    private TensoraScarfAmbientCatalog() {
    }
}
