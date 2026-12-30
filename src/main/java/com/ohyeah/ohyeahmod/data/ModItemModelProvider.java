package com.ohyeah.ohyeahmod.data;

import com.ohyeah.ohyeahmod.OhYeah;
import com.ohyeah.ohyeahmod.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 物品模型生成器。
 */
public class ModItemModelProvider extends ItemModelProvider {

    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, OhYeah.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        simpleItem(ModItems.TENSORA_SPAWN_EGG);
        simpleItem(ModItems.TENSORA_LUANLUAN);
        simpleItem(ModItems.TENSORA_SCARF);
        simpleItem(ModItems.TENSORA_CAT_EARS);
        simpleItem(ModItems.TENSORA_FOOT_BALL);
        simpleItem(ModItems.XIAMI_HUHU);
        simpleItem(ModItems.CHIPS);
    }

    private void simpleItem(DeferredItem<? extends Item> item) {
        String name = item.getId().getPath();
        withExistingParent(name, mcLoc("item/generated"))
                .texture("layer0", modLoc("item/" + name));
    }
}
