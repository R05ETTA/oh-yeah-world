package com.ohyeah.ohyeahmod.registry;

import com.ohyeah.ohyeahmod.OhYeah;
import com.ohyeah.ohyeahmod.item.ChipsItem;
import com.ohyeah.ohyeahmod.item.TensoraAccessoryItem;
import com.ohyeah.ohyeahmod.item.TensoraFootBallItem;
import com.ohyeah.ohyeahmod.item.TensoraLuanluanItem;
import com.ohyeah.ohyeahmod.item.XiamiHuhuItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 模组所有物品的统一注册中心。
 */
public final class ModItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(OhYeah.MODID);

    public static final DeferredItem<Item> TENSORA_SPAWN_EGG = ITEMS.register(
            "tensora_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntityTypes.TENSORA, 0xF3D7A6, 0x9D6E52, new Item.Properties())
    );

    public static final DeferredItem<Item> TENSORA_LUANLUAN = ITEMS.register("tensora_luanluan", TensoraLuanluanItem::new);
    public static final DeferredItem<Item> TENSORA_SCARF = ITEMS.register("tensora_scarf", () -> new TensoraAccessoryItem(false));
    public static final DeferredItem<Item> TENSORA_CAT_EARS = ITEMS.register("tensora_cat_ears", () -> new TensoraAccessoryItem(true));
    public static final DeferredItem<Item> TENSORA_FOOT_BALL = ITEMS.register("tensora_foot_ball", TensoraFootBallItem::new);
    public static final DeferredItem<Item> XIAMI_HUHU = ITEMS.register("xiami_huhu", XiamiHuhuItem::new);
    public static final DeferredItem<Item> CHIPS = ITEMS.register("chips", ChipsItem::new);

    private ModItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
