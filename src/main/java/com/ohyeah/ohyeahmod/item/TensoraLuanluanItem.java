package com.ohyeah.ohyeahmod.item;

import com.ohyeah.ohyeahmod.entity.tensora.TensoraEntity;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraForm;
import com.ohyeah.ohyeahmod.registry.ModEntityTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 可收纳活体栾栾的道具。
 *
 * <p>空手抓取栾栾时保存实体状态（孵化倒计时、驯服/主人、姿态与配饰等），
 * 右键释放回世界；生命周期与实体完全一致。</p>
 */
public class TensoraLuanluanItem extends Item {
    public TensoraLuanluanItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResultHolder.pass(stack);
        }
        Vec3 look = player.getLookAngle();
        double x = player.getX() + look.x * 1.3D;
        double z = player.getZ() + look.z * 1.3D;
        double y = player.getY() + 0.15D;
        TensoraEntity entity = ModEntityTypes.TENSORA.get().create(serverLevel);
        if (entity == null) {
            return InteractionResultHolder.fail(stack);
        }
        entity.moveTo(x, y, z, player.getYRot() + 180.0F, 0.0F);
        entity.setForm(TensoraForm.LUANLUAN);
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data != null && !data.isEmpty()) {
            CompoundTag tag = data.copyTag();
            entity.readAdditionalSaveData(tag);
            if (entity.getForm() != TensoraForm.LUANLUAN) {
                entity.setForm(TensoraForm.LUANLUAN);
            }
        }
        if (!serverLevel.addFreshEntity(entity)) {
            return InteractionResultHolder.fail(stack);
        }
        serverLevel.playSound(
                null,
                entity.getX(),
                entity.getY(),
                entity.getZ(),
                SoundEvents.ITEM_PICKUP,
                SoundSource.NEUTRAL,
                0.6F,
                1.2F
        );
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResultHolder.success(stack);
    }
}
