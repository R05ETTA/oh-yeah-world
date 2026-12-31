# 文本数据字典（Text Dictionary）

本文件登记《欧耶世界》（`ohyeah`）模组中所有会出现在游戏内的文本：实体名称、物品名称、创造模式标签页、按键、提示消息、进度与声音字幕。

- **文本定义源**：`src/main/java/com/ohyeah/ohyeahmod/data/ModLangProvider.java`（`English` / `Chinese` 两个内部类），经数据生成写出 `src/generated/resources/assets/ohyeah/lang/en_us.json` 与 `zh_cn.json`。
- **数据生成**：`ModLangProvider` 由 `ModDataGenerators` 注册；执行 `./gradlew runData` 可重新生成语言文件。
- **校验脚本**：`node tools/check-text-dictionary.mjs`，校验中英 key 对齐、字典覆盖、空值、译文一致及代码/资源引用登记。
- **状态说明**：`已翻译` = 中英文齐全且通过校验（校验要求全部已登记 key 中英文均非空）。

## 分类统计

| 分类 | 说明 | 条目数 |
| --- | --- | --- |
| entity | 实体名称 | 2 |
| item | 物品名称 | 7 |
| itemGroup | 创造模式标签页 | 1 |
| key | 按键名称与分类 | 3 |
| message | 玩家提示消息 | 1 |
| advancement | 进度标题与描述 | 28 |
| subtitle | 声音字幕 | 29 |
| voice | 语音气泡台词 | 87 |
| 合计 | 全部语言 key | 158 |

## 实体（entity，2 条）

| Key | 类别 | 简体中文 (zh_cn) | English (en_us) | 用途 / 来源 | 状态 |
| --- | --- | --- | --- | --- | --- |
| `entity.ohyeah.tensora` | entity | 天素罗 | Tensora | `ModEntityTypes.TENSORA`：天素罗生物名称 | 已翻译 |
| `entity.ohyeah.tensora.battle_face` | entity | 战斗脸 | Battle Face | `TensoraEntity`：Boss「战斗脸」的自定义名称 | 已翻译 |

## 物品（item，7 条）

| Key | 类别 | 简体中文 (zh_cn) | English (en_us) | 用途 / 来源 | 状态 |
| --- | --- | --- | --- | --- | --- |
| `item.ohyeah.chips` | item | 薯片 | Potato Chips | `ModItems.CHIPS`：物品名称（最爱食物） | 已翻译 |
| `item.ohyeah.tensora_cat_ears` | item | 天素罗猫耳 | Tensora Cat Ears | `ModItems.TENSORA_CAT_EARS`：物品名称（可装配猫耳） | 已翻译 |
| `item.ohyeah.tensora_foot_ball` | item | 天素罗脚球 | Tensora Foot Ball | `ModItems.TENSORA_FOOT_BALL`：物品名称（可装回脚球） | 已翻译 |
| `item.ohyeah.tensora_luanluan` | item | 栾栾（活卵） | Luanluan (Living Egg) | `ModItems.TENSORA_LUANLUAN`：物品名称（可抓取/烹饪的活卵） | 已翻译 |
| `item.ohyeah.tensora_scarf` | item | 天素罗围巾 | Tensora Scarf | `ModItems.TENSORA_SCARF`：物品名称（可装配围巾） | 已翻译 |
| `item.ohyeah.tensora_spawn_egg` | item | 天素罗刷怪蛋 | Tensora Spawn Egg | `ModItems.TENSORA_SPAWN_EGG`：物品名称（刷怪蛋） | 已翻译 |
| `item.ohyeah.xiami_huhu` | item | 虾米糊糊 | Xiami Huhu | `ModItems.XIAMI_HUHU`：物品名称（熟食） | 已翻译 |

## 创造模式标签页（itemGroup，1 条）

| Key | 类别 | 简体中文 (zh_cn) | English (en_us) | 用途 / 来源 | 状态 |
| --- | --- | --- | --- | --- | --- |
| `itemGroup.ohyeah.main` | itemGroup | 欧耶世界 | Oh Yeah! World | `ModCreativeModeTabs`：创造模式物品栏标题 | 已翻译 |

## 按键（key，3 条）

| Key | 类别 | 简体中文 (zh_cn) | English (en_us) | 用途 / 来源 | 状态 |
| --- | --- | --- | --- | --- | --- |
| `key.categories.ohyeah` | key | 欧耶世界 | Oh Yeah! World | `TensoraClientKeys`：按键分类名称 | 已翻译 |
| `key.ohyeah.tensora_shot` | key | 天素罗喷射 | Tensora Luanluan Shot | `TensoraClientKeys.RIDING_SHOT`：栾栾喷射按键（默认 R） | 已翻译 |
| `key.ohyeah.tensora_dash` | key | 天素罗冲刺 | Tensora Dash | `TensoraClientKeys.RIDING_DASH`：骑乘 dash 按键（默认 V） | 已翻译 |

## 提示消息（message，1 条）

| Key | 类别 | 简体中文 (zh_cn) | English (en_us) | 用途 / 来源 | 状态 |
| --- | --- | --- | --- | --- | --- |
| `message.ohyeah.model_credits` | message | 模型出处：天素罗模型库 Tensora Models v1.0.1 · Infnunu · CC BY-NC-SA 4.0（已适配修改） | Model credits: Tensora Models v1.0.1 by Infnunu, licensed under CC BY-NC-SA 4.0 (adapted for this mod). | `ModEvents`：进入世界时的模型署名提示 | 已翻译 |

## 进度（advancement，28 条）

| Key | 类别 | 简体中文 (zh_cn) | English (en_us) | 用途 / 来源 | 状态 |
| --- | --- | --- | --- | --- | --- |
| `advancements.ohyeah.tensora_root.title` | advancement | 新的天素罗 | New Tensora | `ModAdvancementIds.TENSORA_ROOT`：进度标题（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_root.description` | advancement | 遇见独立天素罗物种。 | Meet the independent Tensora species. | `ModAdvancementIds.TENSORA_ROOT`：进度描述（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_feed_grow.title` | advancement | 一起长大 | Growing Together | `ModAdvancementIds.TENSORA_FEED_GROW`：进度标题（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_feed_grow.description` | advancement | 喂养一只幼年天素罗。 | Feed a young Tensora. | `ModAdvancementIds.TENSORA_FEED_GROW`：进度描述（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_tame.title` | advancement | 新的伙伴 | A New Companion | `ModAdvancementIds.TENSORA_TAME`：进度标题（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_tame.description` | advancement | 用最爱食物驯服一只天素罗。 | Tame a Tensora with its favorite food. | `ModAdvancementIds.TENSORA_TAME`：进度描述（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_breed.title` | advancement | 栾栾的开始 | Luanluan Begins | `ModAdvancementIds.TENSORA_BREED`：进度标题（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_breed.description` | advancement | 让两只已驯服的天素罗繁殖。 | Breed two tamed Tensora. | `ModAdvancementIds.TENSORA_BREED`：进度描述（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_luanluan_storage.title` | advancement | 掌心活卵 | Living Egg in Hand | `ModAdvancementIds.TENSORA_LUANLUAN_STORAGE`：进度标题（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_luanluan_storage.description` | advancement | 把栾栾抓取收纳为道具。 | Pick up a Luanluan and store it as an item. | `ModAdvancementIds.TENSORA_LUANLUAN_STORAGE`：进度描述（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_scarf_form.title` | advancement | 围巾形态 | Scarf Form | `ModAdvancementIds.TENSORA_SCARF_FORM`：进度标题（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_scarf_form.description` | advancement | 给天素罗装上围巾。 | Give a Tensora a scarf. | `ModAdvancementIds.TENSORA_SCARF_FORM`：进度描述（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_bedside_pair.title` | advancement | 床边的新客人 | A Bedside Surprise | `ModAdvancementIds.TENSORA_BEDSIDE_PAIR`：进度标题（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_bedside_pair.description` | advancement | 醒来时发现围巾成年天素罗与小小欧耶蛋。 | Wake up to a scarf Tensora and a little egg. | `ModAdvancementIds.TENSORA_BEDSIDE_PAIR`：进度描述（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_foot_ball.title` | advancement | 哎呀，脚球 | Oops, My Foot Ball | `ModAdvancementIds.TENSORA_FOOT_BALL`：进度标题（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_foot_ball.description` | advancement | 打掉天素罗的一只脚球。 | Knock a foot ball off a Tensora. | `ModAdvancementIds.TENSORA_FOOT_BALL`：进度描述（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_defeat_king.title` | advancement | 大王倒下 | King Down | `ModAdvancementIds.TENSORA_DEFEAT_KING`：进度标题（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_defeat_king.description` | advancement | 击败一只野生的肥肥天素罗大王。 | Defeat a wild King Tensora. | `ModAdvancementIds.TENSORA_DEFEAT_KING`：进度描述（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_shear_cat_ears.title` | advancement | 猫耳剪下来 | Cat Ears Off | `ModAdvancementIds.TENSORA_SHEAR_CAT_EARS`：进度标题（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_shear_cat_ears.description` | advancement | 用剪刀剪下天素罗的猫耳。 | Shear the cat ears off a Tensora. | `ModAdvancementIds.TENSORA_SHEAR_CAT_EARS`：进度描述（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_scarf_drop.title` | advancement | 围巾留念 | Scarf Keepsake | `ModAdvancementIds.TENSORA_SCARF_DROP`：进度标题（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_scarf_drop.description` | advancement | 从倒下的天素罗身上获得围巾。 | Take a scarf from a defeated Tensora. | `ModAdvancementIds.TENSORA_SCARF_DROP`：进度描述（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_ride.title` | advancement | 一起兜风 | Ride Along | `ModAdvancementIds.TENSORA_RIDE`：进度标题（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_ride.description` | advancement | 骑乘一只已驯服的成年天素罗。 | Ride a tamed adult Tensora. | `ModAdvancementIds.TENSORA_RIDE`：进度描述（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_ram_hit.title` | advancement | 冲刺！ | Dash! | `ModAdvancementIds.TENSORA_RAM_HIT`：进度标题（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_ram_hit.description` | advancement | 骑乘时使用冲刺命中目标。 | Land a dash hit while riding. | `ModAdvancementIds.TENSORA_RAM_HIT`：进度描述（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_luanluan_hit.title` | advancement | 栾栾喷射命中 | Luanluan Shot | `ModAdvancementIds.TENSORA_LUANLUAN_HIT`：进度标题（ModAdvancementProvider 生成） | 已翻译 |
| `advancements.ohyeah.tensora_luanluan_hit.description` | advancement | 用栾栾喷射命中目标。 | Hit a target with a launched Luanluan. | `ModAdvancementIds.TENSORA_LUANLUAN_HIT`：进度描述（ModAdvancementProvider 生成） | 已翻译 |

## 声音字幕（subtitle，29 条）

| Key | 类别 | 简体中文 (zh_cn) | English (en_us) | 用途 / 来源 | 状态 |
| --- | --- | --- | --- | --- | --- |
| `subtitles.ohyeah.tensora.ambient_oh_yeah` | subtitle | 天素罗开心地轻叫 | Tensora coos happily | `ModSoundDefinitionsProvider`：声音事件 `tensora.ambient_oh_yeah` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.hurt_ow_ow` | subtitle | 天素罗痛得直叫 | Tensora yelps in pain | `ModSoundDefinitionsProvider`：声音事件 `tensora.hurt_ow_ow` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.hurt_bad_human_knock` | subtitle | 天素罗抗议被敲打 | Tensora protests being hit | `ModSoundDefinitionsProvider`：声音事件 `tensora.hurt_bad_human_knock` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.death_sleepy` | subtitle | 天素罗睡着了 | Tensora drifts off to sleep | `ModSoundDefinitionsProvider`：声音事件 `tensora.death_sleepy` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.eat_eat_eat` | subtitle | 天素罗开心地吃吃 | Tensora munches happily | `ModSoundDefinitionsProvider`：声音事件 `tensora.eat_eat_eat` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.eat_hungry_baby` | subtitle | 饥饿的天素罗讨食 | Hungry Tensora begs for food | `ModSoundDefinitionsProvider`：声音事件 `tensora.eat_hungry_baby` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.eat_favorite_chips` | subtitle | 天素罗享用最爱的薯片 | Tensora enjoys its favorite chips | `ModSoundDefinitionsProvider`：声音事件 `tensora.eat_favorite_chips` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.breed_food_grows` | subtitle | 天素罗为宝宝的食物欢呼 | Tensora celebrates its babies' food | `ModSoundDefinitionsProvider`：声音事件 `tensora.breed_food_grows` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.grow_up_food_grows` | subtitle | 小天素罗长大了 | Little Tensora grows up | `ModSoundDefinitionsProvider`：声音事件 `tensora.grow_up_food_grows` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.attack_declare_curse` | subtitle | 天素罗怒骂着发出战斗宣言 | Tensora curses and declares battle | `ModSoundDefinitionsProvider`：声音事件 `tensora.attack_declare_curse` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.attack_single_shot` | subtitle | 天素罗发起凌厉攻击 | Tensora attacks sharply | `ModSoundDefinitionsProvider`：声音事件 `tensora.attack_single_shot` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.attack_end_grunt` | subtitle | 天素罗闷哼着结束攻击 | Tensora grunts and ends its attack | `ModSoundDefinitionsProvider`：声音事件 `tensora.attack_end_grunt` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.notice_who_are_you` | subtitle | 天素罗询问来者是谁 | Tensora asks who is there | `ModSoundDefinitionsProvider`：声音事件 `tensora.notice_who_are_you` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.notice_lonely` | subtitle | 孤单的天素罗想找个朋友 | Lonely Tensora looks for a friend | `ModSoundDefinitionsProvider`：声音事件 `tensora.notice_lonely` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.startle_sorry` | subtitle | 受惊的天素罗连忙道歉 | Startled Tensora apologizes | `ModSoundDefinitionsProvider`：声音事件 `tensora.startle_sorry` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.hatch_oh_yeah` | subtitle | 天素罗欢呼着破壳 | Tensora hatches with a cheer | `ModSoundDefinitionsProvider`：声音事件 `tensora.hatch_oh_yeah` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.attack_rapid_burst_shots` | subtitle | 天素罗连发喷射 | Tensora fires rapid shots | `ModSoundDefinitionsProvider`：声音事件 `tensora.attack_rapid_burst_shots` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.startle_cry_sob` | subtitle | 天素罗吓得哭哭 | Tensora cries with a sob | `ModSoundDefinitionsProvider`：声音事件 `tensora.startle_cry_sob` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.dash_start` | subtitle | 天素罗快速冲刺 | Tensora dashes forward | `ModSoundDefinitionsProvider`：声音事件 `tensora.dash_start` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.sit_down` | subtitle | 天素罗舒服地坐下 | Tensora sits down comfortably | `ModSoundDefinitionsProvider`：声音事件 `tensora.sit_down` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.scarf_ambient` | subtitle | 围巾天素罗轻声呢喃 | Scarf Tensora murmurs softly | `ModSoundDefinitionsProvider`：声音事件 `tensora.scarf_ambient_*` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.scarf_hurt` | subtitle | 围巾天素罗发出痛叫 | Scarf Tensora cries out | `ModSoundDefinitionsProvider`：声音事件 `tensora.scarf_hurt_*` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.scarf_death` | subtitle | 围巾天素罗瘫软倒下 | Scarf Tensora collapses | `ModSoundDefinitionsProvider`：声音事件 `tensora.scarf_death_bad_human_left` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.scarf_eat` | subtitle | 围巾天素罗在咀嚼 | Scarf Tensora is chewing | `ModSoundDefinitionsProvider`：声音事件 `tensora.scarf_eat_nanana_yummy` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.scarf_breed_success` | subtitle | 围巾天素罗发出欢快叫声 | Scarf Tensora chirps happily | `ModSoundDefinitionsProvider`：声音事件 `tensora.scarf_breed_all_my_babies` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.scarf_grow_up` | subtitle | 小围巾天素罗长大了 | Little Scarf Tensora grows up | `ModSoundDefinitionsProvider`：声音事件 `tensora.scarf_grow_up_waking_up` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.scarf_notice` | subtitle | 围巾天素罗询问来者是谁 | Scarf Tensora asks who is there | `ModSoundDefinitionsProvider`：声音事件 `tensora.scarf_notice_who_are_you` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.scarf_eat_favorite` | subtitle | 围巾天素罗享用最爱的食物 | Scarf Tensora enjoys its favorite food | `ModSoundDefinitionsProvider`：声音事件 `tensora.scarf_eat_favorite_cake` 字幕 | 已翻译 |
| `subtitles.ohyeah.tensora.scarf_tame` | subtitle | 围巾天素罗被驯服 | Scarf Tensora is tamed | `ModSoundDefinitionsProvider`：声音事件 `tensora.scarf_tame_thanks_for_cake` 字幕 | 已翻译 |

## 语音气泡台词（voice，87 条）

| Key | 类别 | 简体中文 (zh_cn) | English (en_us) | 用途 / 来源 | 状态 |
| --- | --- | --- | --- | --- | --- |
| `voice.ohyeah.tensora.ambient_oh_yeah` | voice | 欧耶 | Oh yeah | 语音台词：`tensora.ambient_oh_yeah` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.hurt_ow_ow` | voice | 好痛痛好痛痛 | Ow ow, it hurts so much! | 语音台词：`tensora.hurt_ow_ow` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.hurt_bad_human_knock` | voice | 坏人类敲你瓦敲你瓦的 | Bad human, knock-knock on you! | 语音台词：`tensora.hurt_bad_human_knock` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.death_sleepy` | voice | 天素罗宝宝要睡着了 | Tensora baby is getting sleepy... | 语音台词：`tensora.death_sleepy` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.eat_eat_eat` | voice | 天素罗宝宝要吃吃 | Tensora baby wants to eat-eat | 语音台词：`tensora.eat_eat_eat` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.eat_hungry_baby` | voice | 宝宝饿吃吃 | Baby is hungry, feed me | 语音台词：`tensora.eat_hungry_baby` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.eat_favorite_chips` | voice | 欧耶是天素罗最喜欢的薯片片 | Oh yeah, Tensora's favorite chips! | 语音台词：`tensora.eat_favorite_chips` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.breed_food_grows` | voice | 欧耶天素罗宝宝的食物自己长出来了欧耶欧耶 | Oh yeah, Tensora babies' food grew by itself, oh yeah oh yeah! | 语音台词：`tensora.breed_food_grows` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.grow_up_food_grows` | voice | 欧耶天素罗宝宝的食物自己长出来了欧耶欧耶 | Oh yeah, Tensora babies' food grew by itself, oh yeah oh yeah! | 语音台词：`tensora.grow_up_food_grows` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.attack_declare_curse` | voice | 敲你瓦！ | Knock you! | 语音台词：`tensora.attack_declare_curse` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.attack_single_shot` | voice | 单发射击！ | Single shot! | 语音台词：`tensora.attack_single_shot` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.attack_end_grunt` | voice | 欧齁…… | Oof... | 语音台词：`tensora.attack_end_grunt` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.notice_who_are_you` | voice | 你是谁啊 | Who are you | 语音台词：`tensora.notice_who_are_you` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.notice_lonely` | voice | 朋友天素罗真的好孤单不想要一个人 | Friend, Tensora is so lonely, I don't want to be alone | 语音台词：`tensora.notice_lonely` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.startle_sorry` | voice | 希望你不要生气哦 | Hope you're not angry! | 语音台词：`tensora.startle_sorry` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.hatch_oh_yeah` | voice | 欧耶！ | Oh yeah! | 语音台词：`tensora.hatch_oh_yeah` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.attack_rapid_burst_shots` | voice | 连发射击！ | Rapid fire! | 语音台词：`tensora.attack_rapid_burst_shots` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.startle_cry_sob` | voice | 呜哇——好可怕！ | Waaah! So scary! | 语音台词：`tensora.startle_cry_sob` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.dash_start` | voice | Oh yeah，小天素罗飞起来了！ | Oh yeah, little Tensora is flying! | 语音台词：`tensora.dash_start` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.sit_down` | voice | 有肚肚舒服欧耶 | Tummy feels so comfy, oh yeah! | 语音台词：`tensora.sit_down` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_like_like_like` | voice | 喜欢喜欢喜欢～ | Like, like, like it~ | 语音台词：`tensora.scarf_ambient_like_like_like` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_like_playing_here` | voice | 喜欢在这里玩～ | I love playing here~ | 语音台词：`tensora.scarf_ambient_like_playing_here` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_love_this_world` | voice | 天素罗宝宝们都热爱这个世界哦。 | All Tensora babies love this world! | 语音台词：`tensora.scarf_ambient_love_this_world` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_dont_understand` | voice | 天素罗宝宝听不懂…… | Tensora baby doesn't understand... | 语音台词：`tensora.scarf_ambient_dont_understand` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_likes_being_petted` | voice | 好舒服好舒服，天素罗喜欢摸摸。 | So comfy! Tensora loves being petted. | 语音台词：`tensora.scarf_ambient_likes_being_petted` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_sorry_about_to_cry` | voice | 对不起，朋友要哭哭了…… | Sorry, friend is about to cry... | 语音台词：`tensora.scarf_ambient_sorry_about_to_cry` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_wants_to_play_with_you` | voice | 小天素罗想和你玩！ | Little Tensora wants to play with you! | 语音台词：`tensora.scarf_ambient_wants_to_play_with_you` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_good_meow` | voice | 小天素罗会乖乖的喵～ | Little Tensora will be a good kitty, meow~ | 语音台词：`tensora.scarf_ambient_good_meow` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_not_for_sale` | voice | 小天素罗宝宝不是卖的！ | Little Tensora is not for sale! | 语音台词：`tensora.scarf_ambient_not_for_sale` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_hope_not_angry` | voice | 希望你不要生气哦。 | Hope you're not angry. | 语音台词：`tensora.scarf_ambient_hope_not_angry` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_wants_to_sing_with_friend` | voice | 想和朋友一起唱歌～ | Want to sing with a friend~ | 语音台词：`tensora.scarf_ambient_wants_to_sing_with_friend` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_cute_belly_sunbathing` | voice | 天素罗宝宝最可爱的肚肚在晒太阳～ | Tensora baby's cutest tummy is sunbathing~ | 语音台词：`tensora.scarf_ambient_cute_belly_sunbathing` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_cutest_belly` | voice | 这是天素罗宝宝最可爱的肚肚哦！ | This is Tensora baby's cutest tummy! | 语音台词：`tensora.scarf_ambient_cutest_belly` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_you_are_here` | voice | 你在这里呀。 | Oh, you're here. | 语音台词：`tensora.scarf_ambient_you_are_here` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_here_to_see_cute_me` | voice | 你是来看可爱的天素罗宝宝的吗？ | Are you here to see cute little Tensora? | 语音台词：`tensora.scarf_ambient_here_to_see_cute_me` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_scared_of_chips_blame` | voice | 哦耶……今天还是先放过小天素罗吧！明明是你给我的薯片，天素罗好害怕好害怕！ | Oh yeah... maybe spare little Tensora today! You gave me those chips, Tensora is so scared! | 语音台词：`tensora.scarf_ambient_scared_of_chips_blame` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_climbing_stairs` | voice | 上楼梯……嘿咻…… | Climbing the stairs... hup... | 语音台词：`tensora.scarf_ambient_climbing_stairs` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_dont_scroll_like_and_comment` | voice | 不要划走！请给小天素罗点赞、评论、投币吧！ | Don't scroll away! Please like, comment, and tip little Tensora! | 语音台词：`tensora.scarf_ambient_dont_scroll_like_and_comment` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_why_not_let_me_in` | voice | 什么？为什么不让我进去！ | What? Why won't you let Tensora in? | 语音台词：`tensora.scarf_ambient_why_not_let_me_in` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_begging_for_one_chip` | voice | 你好啊！求求你给我一片薯片吧，天素罗一天没吃东西了，好饿呀…… | Hello! Please give Tensora a chip, Tensora hasn't eaten all day and is so hungry... | 语音台词：`tensora.scarf_ambient_begging_for_one_chip` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_are_you_owner_chips_please` | voice | 你是主人吗？我是小天素罗宝宝，可以给我薯片吃吗？ | Are you my owner? I'm little Tensora, may I have some chips? | 语音台词：`tensora.scarf_ambient_are_you_owner_chips_please` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_more_tensora_here` | voice | 哇，这里也有天素罗！ | Wow, there are Tensora here too! | 语音台词：`tensora.scarf_ambient_more_tensora_here` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_friend_is_this_your_home` | voice | 哦耶朋友，这是你家吗？惊喜会是什么呢？ | Oh yeah friend, is this your home? What's the surprise? | 语音台词：`tensora.scarf_ambient_friend_is_this_your_home` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_cold_floor_unhappy` | voice | 地板好凉，天素罗不开心了。 | The floor is cold, Tensora is unhappy. | 语音台词：`tensora.scarf_ambient_cold_floor_unhappy` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_longs_to_play` | voice | 天素罗好想跟你玩呀！ | Tensora really wants to play with you! | 语音台词：`tensora.scarf_ambient_longs_to_play` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_starts_to_cry` | voice | 天素罗要哭哭了…… | Tensora is about to cry... | 语音台词：`tensora.scarf_ambient_starts_to_cry` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_i_can_fly` | voice | 天素罗宝宝会飞啦！ | Little Tensora can fly! | 语音台词：`tensora.scarf_ambient_i_can_fly` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_cant_move_lonely_bored` | voice | 天素罗动不了，好无聊，好孤单呀…… | Tensora can't move, so bored and lonely... | 语音台词：`tensora.scarf_ambient_cant_move_lonely_bored` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_glad_friend_is_fine` | voice | 太好了，朋友没事！ | Thank goodness, friend is okay! | 语音台词：`tensora.scarf_ambient_glad_friend_is_fine` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_sorry_no_hands` | voice | 对不起朋友，天素罗没有手。 | Sorry friend, Tensora has no hands. | 语音台词：`tensora.scarf_ambient_sorry_no_hands` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_defeated_snow_golem` | voice | 小天素罗把雪人打败了！ | Little Tensora defeated the snow golem! | 语音台词：`tensora.scarf_ambient_defeated_snow_golem` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_please_stay_friends` | voice | 小天素罗走了，你一定要跟天素罗当朋友哦！ | Little Tensora is leaving, you must stay friends with Tensora! | 语音台词：`tensora.scarf_ambient_please_stay_friends` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_happy_likes_meat_comfy` | voice | 开心！喜欢肉肉，好舒服呀～ | Yay! Tensora loves meat, so comfy~ | 语音台词：`tensora.scarf_ambient_happy_likes_meat_comfy` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_why_stop_hitting_me` | voice | 怎么不打天素罗了？ | Why did you stop hitting Tensora? | 语音台词：`tensora.scarf_ambient_why_stop_hitting_me` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_found_chips_here` | voice | 我在这里找到薯片了！ | I found chips here! | 语音台词：`tensora.scarf_ambient_found_chips_here` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_skipping_class_friend_dies` | voice | 旷课的话，朋友会死掉吗？ | If I skip class, will my friend die? | 语音台词：`tensora.scarf_ambient_skipping_class_friend_dies` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_cutest_belly_bath` | voice | 最可爱的肚肚在洗澡～ | Cutest tummy is taking a bath~ | 语音台词：`tensora.scarf_ambient_cutest_belly_bath` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_will_you_leave_me` | voice | 朋友，你会不要天素罗吗？ | Friend, will you leave Tensora? | 语音台词：`tensora.scarf_ambient_will_you_leave_me` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_sorry_late_coming_now` | voice | 朋友，天素罗迟到了，希望你不要生气，现在就去找你！ | Sorry I'm late, friend! Hope you're not angry, I'm coming now! | 语音台词：`tensora.scarf_ambient_sorry_late_coming_now` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_sorry_for_trouble` | voice | 朋友，真是麻烦你了。 | Friend, sorry for the trouble. | 语音台词：`tensora.scarf_ambient_sorry_for_trouble` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_wait_for_me_friend` | voice | 朋友等等我，求求你了！ | Wait for me, friend, please! | 语音台词：`tensora.scarf_ambient_wait_for_me_friend` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_this_is_my_home` | voice | 这里是天素罗的家哦。 | This is Tensora's home. | 语音台词：`tensora.scarf_ambient_this_is_my_home` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_waiting_for_friend_here` | voice | 那天素罗就在这里等朋友吧。 | Tensora will wait for friend here. | 语音台词：`tensora.scarf_ambient_waiting_for_friend_here` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_sneaking_into_classroom` | voice | 偷偷从后面溜进教室～ | Sneaking into the classroom from behind~ | 语音台词：`tensora.scarf_ambient_sneaking_into_classroom` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_chips_crispy_yummy` | voice | 吃薯片！脆脆的，好香呀～ | Chips! Crispy and yummy~ | 语音台词：`tensora.scarf_ambient_chips_crispy_yummy` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_where_are_the_chips` | voice | 薯片，你在哪里呀？ | Chips, where are you? | 语音台词：`tensora.scarf_ambient_where_are_the_chips` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_wants_cake` | voice | 天素罗想吃蛋糕！ | Tensora wants cake! | 语音台词：`tensora.scarf_ambient_wants_cake` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_cute_belly_saved` | voice | 天素罗宝宝最可爱的肚肚有救啦！ | Tensora baby's cutest tummy is saved! | 语音台词：`tensora.scarf_ambient_cute_belly_saved` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_hungry_wants_food` | voice | 小天素罗想吃东西～ | Little Tensora wants to eat~ | 语音台词：`tensora.scarf_ambient_hungry_wants_food` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_i_will_eat_you` | voice | 我要吃掉你！ | I'm going to eat you! | 语音台词：`tensora.scarf_ambient_i_will_eat_you` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_ambient_found_friend_wants_one_chip` | voice | 哦耶朋友，终于找到你了！小天素罗好久没吃东西了，想吃薯片，一片就好～ | Oh yeah friend, finally found you! Little Tensora hasn't eaten for so long, just one chip, please~ | 语音台词：`tensora.scarf_ambient_found_friend_wants_one_chip` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_hurt_chips_first_for_you` | voice | 不要不要不要不要朋友我保证薯片片先给你吃 | No no no no, friend, I promise the chips are yours first | 语音台词：`tensora.scarf_hurt_chips_first_for_you` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_hurt_dont_grab_me_cry` | voice | 你要干嘛坏人类不要抓小天素罗痛痛啦 | Hey, bad human, don't grab little Tensora, it hurts | 语音台词：`tensora.scarf_hurt_dont_grab_me_cry` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_hurt_cutest_feet` | voice | 听说了最可爱的脚脚 | Heard about the cutest feet | 语音台词：`tensora.scarf_hurt_cutest_feet` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_hurt_quick_escape` | voice | 块逃跑 | Quick, run | 语音台词：`tensora.scarf_hurt_quick_escape` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_hurt_baby_uncomfortable` | voice | 天素罗宝宝好难受 | Tensora baby feels so bad | 语音台词：`tensora.scarf_hurt_baby_uncomfortable` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_hurt_lying_down_pain` | voice | 天素罗好躺躺姑姑痛痛难受 | Tensora lies down, ouch, it hurts so much | 语音台词：`tensora.scarf_hurt_lying_down_pain` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_hurt_scared_please_dont` | voice | 我怕他打我求你不要让我去不要不要不要不要 | I'm scared he'll hit me, please don't make me go, no no no no | 语音台词：`tensora.scarf_hurt_scared_please_dont` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_hurt_bullied_let_go` | voice | 欺负小天素罗宝宝甜心龙宝宝好难受呜呜呜好难受好痛痛快点放开小天素罗宝宝痛痛啦 | Bullying little Tensora, sweetie baby feels awful, waaah, it hurts, let go of little Tensora! | 语音台词：`tensora.scarf_hurt_bullied_let_go` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_hurt_belly_ache` | voice | 肚肚痛痛啊哼哼哼哼哼咕咕嘎嘎 | Tummy hurts, ooh ooh ooh, gu gu ga ga | 语音台词：`tensora.scarf_hurt_belly_ache` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_death_bad_human_left` | voice | oh yeah坏人类终于走了 | Oh yeah, the bad human is finally gone | 语音台词：`tensora.scarf_death_bad_human_left` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_eat_nanana_yummy` | voice | nanana好好吃 | Nanana so yummy | 语音台词：`tensora.scarf_eat_nanana_yummy` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_breed_all_my_babies` | voice | 这些都是小天素罗宝宝哦 | These are all little Tensora babies | 语音台词：`tensora.scarf_breed_all_my_babies` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_grow_up_waking_up` | voice | 哦耶小天素罗宝宝起床了 | Oh yeah, little Tensora baby woke up | 语音台词：`tensora.scarf_grow_up_waking_up` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_notice_who_are_you` | voice | 你是谁呀 | Who are you? | 语音台词：`tensora.scarf_notice_who_are_you` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_eat_favorite_cake` | voice | 哇好多蛋糕 | Wow, so much cake! | 语音台词：`tensora.scarf_eat_favorite_cake` 气泡 | 已翻译 |
| `voice.ohyeah.tensora.scarf_tame_thanks_for_cake` | voice | 谢谢你喂我吃蛋糕喵 | Thank you for feeding me cake, meow! | 语音台词：`tensora.scarf_tame_thanks_for_cake` 气泡 | 已翻译 |

## 维护流程

1. 在 `ModLangProvider.English` 与 `ModLangProvider.Chinese` 中同步新增或修改文本（`add`、`addItem`、`addEntityType`、`addAdvancement`）。
2. 在本文件对应分类的表格中登记该 key，填写类别、中英文译文、用途 / 来源与状态。
3. 执行 `./gradlew runData` 重新生成 `en_us.json` 与 `zh_cn.json`。
4. 执行 `node tools/check-text-dictionary.mjs`，确认校验通过后再提交。
