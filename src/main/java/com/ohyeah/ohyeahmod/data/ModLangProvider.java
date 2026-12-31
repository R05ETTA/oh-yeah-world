package com.ohyeah.ohyeahmod.data;

import com.ohyeah.ohyeahmod.OhYeah;
import com.ohyeah.ohyeahmod.registry.ModEntityTypes;
import com.ohyeah.ohyeahmod.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

import java.util.Map;

/**
 * 语言文件生成器。
 */
public abstract class ModLangProvider extends LanguageProvider {

    public ModLangProvider(PackOutput output, String locale) {
        super(output, OhYeah.MODID, locale);
    }

    protected void addAdvancement(String id, String title, String description) {
        add("advancements." + OhYeah.MODID + "." + id + ".title", title);
        add("advancements." + OhYeah.MODID + "." + id + ".description", description);
    }

    public static class English extends ModLangProvider {
        public English(PackOutput output) {
            super(output, "en_us");
        }

        @Override
        protected void addTranslations() {
            addEntityType(ModEntityTypes.TENSORA, "Tensora");
            add("entity.ohyeah.tensora.battle_face", "Battle Face");

            addItem(ModItems.TENSORA_SPAWN_EGG, "Tensora Spawn Egg");
            addItem(ModItems.TENSORA_LUANLUAN, "Luanluan (Living Egg)");
            addItem(ModItems.TENSORA_SCARF, "Tensora Scarf");
            addItem(ModItems.TENSORA_CAT_EARS, "Tensora Cat Ears");
            addItem(ModItems.TENSORA_FOOT_BALL, "Tensora Foot Ball");
            addItem(ModItems.XIAMI_HUHU, "Xiami Huhu");
            addItem(ModItems.CHIPS, "Potato Chips");

            add("itemGroup.ohyeah.main", "Oh Yeah! World");
            add("message.ohyeah.model_credits", "Model credits: Tensora Models v1.0.1 by Infnunu, licensed under CC BY-NC-SA 4.0 (adapted for this mod).");
            add("key.categories.ohyeah", "Oh Yeah! World");
            add("key.ohyeah.tensora_shot", "Tensora Luanluan Shot");
            add("key.ohyeah.tensora_dash", "Tensora Dash");

            add("subtitles.ohyeah.tensora.ambient_oh_yeah", "Tensora coos happily");
            add("subtitles.ohyeah.tensora.hurt_ow_ow", "Tensora yelps in pain");
            add("subtitles.ohyeah.tensora.hurt_bad_human_knock", "Tensora protests being hit");
            add("subtitles.ohyeah.tensora.death_sleepy", "Tensora drifts off to sleep");
            add("subtitles.ohyeah.tensora.eat_eat_eat", "Tensora munches happily");
            add("subtitles.ohyeah.tensora.eat_hungry_baby", "Hungry Tensora begs for food");
            add("subtitles.ohyeah.tensora.eat_favorite_chips", "Tensora enjoys its favorite chips");
            add("subtitles.ohyeah.tensora.breed_food_grows", "Tensora celebrates its babies' food");
            add("subtitles.ohyeah.tensora.grow_up_food_grows", "Little Tensora grows up");
            add("subtitles.ohyeah.tensora.attack_declare_curse", "Tensora curses and declares battle");
            add("subtitles.ohyeah.tensora.attack_single_shot", "Tensora attacks sharply");
            add("subtitles.ohyeah.tensora.attack_end_grunt", "Tensora grunts and ends its attack");
            add("subtitles.ohyeah.tensora.notice_who_are_you", "Tensora asks who is there");
            add("subtitles.ohyeah.tensora.notice_lonely", "Lonely Tensora looks for a friend");
            add("subtitles.ohyeah.tensora.startle_sorry", "Startled Tensora apologizes");
            add("subtitles.ohyeah.tensora.hatch_oh_yeah", "Tensora hatches with a cheer");
            add("subtitles.ohyeah.tensora.attack_rapid_burst_shots", "Tensora fires rapid shots");
            add("subtitles.ohyeah.tensora.startle_cry_sob", "Tensora cries with a sob");
            add("subtitles.ohyeah.tensora.dash_start", "Tensora dashes forward");
            add("subtitles.ohyeah.tensora.sit_down", "Tensora sits down comfortably");
            add("subtitles.ohyeah.tensora.scarf_ambient", "Scarf Tensora murmurs softly");
            add("subtitles.ohyeah.tensora.scarf_hurt", "Scarf Tensora cries out");
            add("subtitles.ohyeah.tensora.scarf_death", "Scarf Tensora collapses");
            add("subtitles.ohyeah.tensora.scarf_eat", "Scarf Tensora is chewing");
            add("subtitles.ohyeah.tensora.scarf_breed_success", "Scarf Tensora chirps happily");
            add("subtitles.ohyeah.tensora.scarf_grow_up", "Little Scarf Tensora grows up");
            add("subtitles.ohyeah.tensora.scarf_notice", "Scarf Tensora asks who is there");
            add("subtitles.ohyeah.tensora.scarf_eat_favorite", "Scarf Tensora enjoys its favorite food");
            add("subtitles.ohyeah.tensora.scarf_tame", "Scarf Tensora is tamed");

            addAdvancement("tensora_root", "New Tensora", "Meet the independent Tensora species.");
            addAdvancement("tensora_feed_grow", "Growing Together", "Feed a young Tensora.");
            addAdvancement("tensora_tame", "A New Companion", "Tame a Tensora with its favorite food.");
            addAdvancement("tensora_breed", "Luanluan Begins", "Breed two tamed Tensora.");
            addAdvancement("tensora_luanluan_storage", "Living Egg in Hand", "Pick up a Luanluan and store it as an item.");
            addAdvancement("tensora_scarf_form", "Scarf Form", "Give a Tensora a scarf.");
            addAdvancement("tensora_bedside_pair", "A Bedside Surprise", "Wake up to a scarf Tensora and a little egg.");
            addAdvancement("tensora_foot_ball", "Oops, My Foot Ball", "Knock a foot ball off a Tensora.");
            addAdvancement("tensora_defeat_king", "King Down", "Defeat a wild King Tensora.");
            addAdvancement("tensora_shear_cat_ears", "Cat Ears Off", "Shear the cat ears off a Tensora.");
            addAdvancement("tensora_scarf_drop", "Scarf Keepsake", "Take a scarf from a defeated Tensora.");
            addAdvancement("tensora_ride", "Ride Along", "Ride a tamed adult Tensora.");
            addAdvancement("tensora_ram_hit", "Dash!", "Land a dash hit while riding.");
            addAdvancement("tensora_luanluan_hit", "Luanluan Shot", "Hit a target with a launched Luanluan.");

            for (Map.Entry<String, String> entry : TensoraVoiceLines.EN.entrySet()) {
                add(TensoraVoiceLines.KEY_PREFIX + entry.getKey(), entry.getValue());
            }
        }
    }

    public static class Chinese extends ModLangProvider {
        public Chinese(PackOutput output) {
            super(output, "zh_cn");
        }

        @Override
        protected void addTranslations() {
            addEntityType(ModEntityTypes.TENSORA, "天素罗");
            add("entity.ohyeah.tensora.battle_face", "战斗脸");

            addItem(ModItems.TENSORA_SPAWN_EGG, "天素罗刷怪蛋");
            addItem(ModItems.TENSORA_LUANLUAN, "栾栾（活卵）");
            addItem(ModItems.TENSORA_SCARF, "天素罗围巾");
            addItem(ModItems.TENSORA_CAT_EARS, "天素罗猫耳");
            addItem(ModItems.TENSORA_FOOT_BALL, "天素罗脚球");
            addItem(ModItems.XIAMI_HUHU, "虾米糊糊");
            addItem(ModItems.CHIPS, "薯片");

            add("itemGroup.ohyeah.main", "欧耶世界");
            add("message.ohyeah.model_credits", "模型出处：天素罗模型库 Tensora Models v1.0.1 · Infnunu · CC BY-NC-SA 4.0（已适配修改）");
            add("key.categories.ohyeah", "欧耶世界");
            add("key.ohyeah.tensora_shot", "天素罗喷射");
            add("key.ohyeah.tensora_dash", "天素罗冲刺");

            add("subtitles.ohyeah.tensora.ambient_oh_yeah", "天素罗开心地轻叫");
            add("subtitles.ohyeah.tensora.hurt_ow_ow", "天素罗痛得直叫");
            add("subtitles.ohyeah.tensora.hurt_bad_human_knock", "天素罗抗议被敲打");
            add("subtitles.ohyeah.tensora.death_sleepy", "天素罗睡着了");
            add("subtitles.ohyeah.tensora.eat_eat_eat", "天素罗开心地吃吃");
            add("subtitles.ohyeah.tensora.eat_hungry_baby", "饥饿的天素罗讨食");
            add("subtitles.ohyeah.tensora.eat_favorite_chips", "天素罗享用最爱的薯片");
            add("subtitles.ohyeah.tensora.breed_food_grows", "天素罗为宝宝的食物欢呼");
            add("subtitles.ohyeah.tensora.grow_up_food_grows", "小天素罗长大了");
            add("subtitles.ohyeah.tensora.attack_declare_curse", "天素罗怒骂着发出战斗宣言");
            add("subtitles.ohyeah.tensora.attack_single_shot", "天素罗发起凌厉攻击");
            add("subtitles.ohyeah.tensora.attack_end_grunt", "天素罗闷哼着结束攻击");
            add("subtitles.ohyeah.tensora.notice_who_are_you", "天素罗询问来者是谁");
            add("subtitles.ohyeah.tensora.notice_lonely", "孤单的天素罗想找个朋友");
            add("subtitles.ohyeah.tensora.startle_sorry", "受惊的天素罗连忙道歉");
            add("subtitles.ohyeah.tensora.hatch_oh_yeah", "天素罗欢呼着破壳");
            add("subtitles.ohyeah.tensora.attack_rapid_burst_shots", "天素罗连发喷射");
            add("subtitles.ohyeah.tensora.startle_cry_sob", "天素罗吓得哭哭");
            add("subtitles.ohyeah.tensora.dash_start", "天素罗快速冲刺");
            add("subtitles.ohyeah.tensora.sit_down", "天素罗舒服地坐下");
            add("subtitles.ohyeah.tensora.scarf_ambient", "围巾天素罗轻声呢喃");
            add("subtitles.ohyeah.tensora.scarf_hurt", "围巾天素罗发出痛叫");
            add("subtitles.ohyeah.tensora.scarf_death", "围巾天素罗瘫软倒下");
            add("subtitles.ohyeah.tensora.scarf_eat", "围巾天素罗在咀嚼");
            add("subtitles.ohyeah.tensora.scarf_breed_success", "围巾天素罗发出欢快叫声");
            add("subtitles.ohyeah.tensora.scarf_grow_up", "小围巾天素罗长大了");
            add("subtitles.ohyeah.tensora.scarf_notice", "围巾天素罗询问来者是谁");
            add("subtitles.ohyeah.tensora.scarf_eat_favorite", "围巾天素罗享用最爱的食物");
            add("subtitles.ohyeah.tensora.scarf_tame", "围巾天素罗被驯服");

            addAdvancement("tensora_root", "新的天素罗", "遇见独立天素罗物种。");
            addAdvancement("tensora_feed_grow", "一起长大", "喂养一只幼年天素罗。");
            addAdvancement("tensora_tame", "新的伙伴", "用最爱食物驯服一只天素罗。");
            addAdvancement("tensora_breed", "栾栾的开始", "让两只已驯服的天素罗繁殖。");
            addAdvancement("tensora_luanluan_storage", "掌心活卵", "把栾栾抓取收纳为道具。");
            addAdvancement("tensora_scarf_form", "围巾形态", "给天素罗装上围巾。");
            addAdvancement("tensora_bedside_pair", "床边的新客人", "醒来时发现围巾成年天素罗与小小欧耶蛋。");
            addAdvancement("tensora_foot_ball", "哎呀，脚球", "打掉天素罗的一只脚球。");
            addAdvancement("tensora_defeat_king", "大王倒下", "击败一只野生的肥肥天素罗大王。");
            addAdvancement("tensora_shear_cat_ears", "猫耳剪下来", "用剪刀剪下天素罗的猫耳。");
            addAdvancement("tensora_scarf_drop", "围巾留念", "从倒下的天素罗身上获得围巾。");
            addAdvancement("tensora_ride", "一起兜风", "骑乘一只已驯服的成年天素罗。");
            addAdvancement("tensora_ram_hit", "冲刺！", "骑乘时使用冲刺命中目标。");
            addAdvancement("tensora_luanluan_hit", "栾栾喷射命中", "用栾栾喷射命中目标。");

            for (Map.Entry<String, String> entry : TensoraVoiceLines.ZH.entrySet()) {
                add(TensoraVoiceLines.KEY_PREFIX + entry.getKey(), entry.getValue());
            }
        }
    }
}
