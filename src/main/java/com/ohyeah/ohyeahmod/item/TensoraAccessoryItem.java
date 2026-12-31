package com.ohyeah.ohyeahmod.item;

import com.ohyeah.ohyeahmod.advancement.ModAdvancementIds;
import com.ohyeah.ohyeahmod.advancement.ModAdvancementTracker;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraEntity;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraForm;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** 给新天素罗装配围巾或猫耳的道具。 */
public class TensoraAccessoryItem extends Item {
    private final boolean catEars;

    public TensoraAccessoryItem(boolean catEars) {
        super(new Item.Properties().stacksTo(16));
        this.catEars = catEars;
    }

    @Override
    public InteractionResult interactLivingEntity(
            ItemStack stack,
            Player player,
            LivingEntity target,
            InteractionHand hand
    ) {
        if (!(target instanceof TensoraEntity tensora)) {
            return InteractionResult.PASS;
        }
        TensoraForm form = tensora.getForm();
        if (form == TensoraForm.EGG || form == TensoraForm.LUANLUAN) {
            return InteractionResult.PASS;
        }
        if (this.catEars) {
            if (tensora.hasCatEars()) {
                return InteractionResult.PASS;
            }
            if (!player.level().isClientSide) {
                tensora.setCatEars(true);
                stack.shrink(1);
                player.level().playSound(
                        null,
                        tensora,
                        SoundEvents.ARMOR_EQUIP_LEATHER.value(),
                        SoundSource.PLAYERS,
                        0.8F,
                        1.1F
                );
            }
            return InteractionResult.sidedSuccess(player.level().isClientSide);
        }
        if (tensora.hasScarf()) {
            return InteractionResult.PASS;
        }
        if (!player.level().isClientSide) {
            tensora.setScarf(true);
            stack.shrink(1);
            player.level().playSound(
                    null,
                    tensora,
                    SoundEvents.ARMOR_EQUIP_LEATHER.value(),
                    SoundSource.PLAYERS,
                    0.8F,
                    0.9F
            );
            if (player instanceof ServerPlayer serverPlayer) {
                ModAdvancementTracker.trigger(serverPlayer, ModAdvancementIds.TENSORA_ROOT);
                ModAdvancementTracker.trigger(serverPlayer, ModAdvancementIds.TENSORA_SCARF_FORM);
            }
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }
}
