package com.ohyeah.ohyeahmod.entity.tensora;

import java.util.List;

/**
 * 围巾罗语音元数据：外部来源、内容命名与时长。
 *
 * <p>这些语音仅当 {@link TensoraEntity#hasScarf()} 为 true 时由客户端反馈启用。
 * 源素材来自 `外部资源/声音/围巾之声/天素罗/`；旧围巾罗`ambient_20.ogg` 与
 * `ambient_19.ogg` 解码波形完全相同（同源 `摔倒到.ogg` 与 `什么为什么不给天书罗进去.ogg`），
 * 新独立资源只保留一条，避免重复播放。</p>
 */
public final class TensoraScarfSounds {
    public record AmbientVoice(String contentKey, int legacyIndex, String sourceFile, double durationSeconds) {
        public String eventPath() {
            return "tensora.scarf_" + this.contentKey;
        }

        public String soundPath() {
            return "entity/tensora/scarf/" + this.contentKey;
        }
    }

    public static final String HURT_CHIPS_FIRST_FOR_YOU = "hurt_chips_first_for_you";
    public static final String HURT_DONT_GRAB_ME_CRY = "hurt_dont_grab_me_cry";
    public static final String HURT_CUTEST_FEET = "hurt_cutest_feet";
    public static final String HURT_QUICK_ESCAPE = "hurt_quick_escape";
    public static final String HURT_BABY_UNCOMFORTABLE = "hurt_baby_uncomfortable";
    public static final String HURT_LYING_DOWN_PAIN = "hurt_lying_down_pain";
    public static final String HURT_SCARED_PLEASE_DONT = "hurt_scared_please_dont";
    public static final String HURT_BULLIED_LET_GO = "hurt_bullied_let_go";
    public static final String HURT_BELLY_ACHE = "hurt_belly_ache";
    public static final String DEATH_BAD_HUMAN_LEFT = "death_bad_human_left";
    public static final String EAT_NANANA_YUMMY = "eat_nanana_yummy";
    public static final String BREED_ALL_MY_BABIES = "breed_all_my_babies";
    public static final String GROW_UP_WAKING_UP = "grow_up_waking_up";

    public static final List<AmbientVoice> AMBIENT = List.of(
            new AmbientVoice("ambient_like_like_like", 1, "喜欢喜欢喜欢.ogg", 1.920D),
            new AmbientVoice("ambient_like_playing_here", 2, "喜欢在这玩.ogg", 5.312D),
            new AmbientVoice("ambient_love_this_world", 3, "天素罗宝宝们都热爱这个世界哦.ogg", 3.669D),
            new AmbientVoice("ambient_dont_understand", 4, "天素罗宝宝听不懂.ogg", 3.541D),
            new AmbientVoice("ambient_likes_being_petted", 5, "好舒服好舒服天素罗喜欢摸摸.ogg", 4.245D),
            new AmbientVoice("ambient_sorry_about_to_cry", 6, "对不起朋友要哭哭了.ogg", 3.179D),
            new AmbientVoice("ambient_wants_to_play_with_you", 7, "小天素罗想和你玩.ogg", 9.237D),
            new AmbientVoice("ambient_good_meow", 8, "小天素罗会乖乖的喵.ogg", 4.053D),
            new AmbientVoice("ambient_not_for_sale", 9, "小天素罗宝宝不是卖的.ogg", 3.115D),
            new AmbientVoice("ambient_hope_not_angry", 10, "希望你不要生气哦.ogg", 2.368D),
            new AmbientVoice("ambient_wants_to_sing_with_friend", 11, "想和朋友玩歌.ogg", 5.717D),
            new AmbientVoice("ambient_cute_belly_sunbathing", 12, "天素罗宝宝最可爱的嘟嘟在晒太阳 .ogg", 6.507D),
            new AmbientVoice("ambient_cutest_belly", 13, "这是天素罗宝宝最可爱的肚肚哦.ogg", 3.584D),
            new AmbientVoice("ambient_you_are_here", 14, "你在这里.ogg", 5.205D),
            new AmbientVoice("ambient_here_to_see_cute_me", 15, "你是来看这可爱的天素罗宝宝的吗.ogg", 3.947D),
            new AmbientVoice("ambient_scared_of_chips_blame", 16, "oh yeah今天还是先打小天素罗小小天书楼薯片吗哇哇哇天书楼害怕害怕害怕害怕明明是你给我的薯片不.ogg", 27.904D),
            new AmbientVoice("ambient_climbing_stairs", 17, "上楼梯欧内个.ogg", 14.016D),
            new AmbientVoice("ambient_dont_scroll_like_and_comment", 18, "不要划走请你右边给小天素罗点赞在评论区给小天素罗评论给小天素罗投币.ogg", 14.485D),
            new AmbientVoice("ambient_why_not_let_me_in", 19, "什么为什么不给天书罗进去.ogg", 26.411D),
            new AmbientVoice("ambient_begging_for_one_chip", 21, "你好啊男孩可求求求你给小天树一个薯片天树罗一天没有吃东西了好饿我是肥黄菊可可以给肥黄菊一个薯片吗一片.ogg", 22.720D),
            new AmbientVoice("ambient_are_you_owner_chips_please", 22, "你是主人吗我是小天素罗宝宝你好啊可以给我薯片吃吗.ogg", 9.579D),
            new AmbientVoice("ambient_more_tensora_here", 23, "哇这里也有天素罗.ogg", 2.645D),
            new AmbientVoice("ambient_friend_is_this_your_home", 24, "哦耶朋友这是你家吗惊喜会是什么呢.ogg", 5.739D),
            new AmbientVoice("ambient_cold_floor_unhappy", 25, "地板凉了天书罗不开心了.ogg", 3.947D),
            new AmbientVoice("ambient_longs_to_play", 26, "天书楼想跟你玩.ogg", 15.915D),
            new AmbientVoice("ambient_starts_to_cry", 27, "天书龙就哭哭了.ogg", 11.904D),
            new AmbientVoice("ambient_i_can_fly", 28, "天素罗宝宝会飞了.ogg", 8.768D),
            new AmbientVoice("ambient_cant_move_lonely_bored", 29, "天素罗动不了好无聊不开心哦孤单单孤单单 .ogg", 9.408D),
            new AmbientVoice("ambient_glad_friend_is_fine", 30, "太好了朋友没事.ogg", 5.547D),
            new AmbientVoice("ambient_sorry_no_hands", 31, "对不起朋友天素罗没有手.ogg", 6.443D),
            new AmbientVoice("ambient_defeated_snow_golem", 32, "小冰人被天素罗打败了.ogg", 11.648D),
            new AmbientVoice("ambient_please_stay_friends", 33, "小天素罗去了你一定要跟天天素罗当朋友哦.ogg", 9.472D),
            new AmbientVoice("ambient_happy_likes_meat_comfy", 34, "开心 喜欢肉肉的好舒服.ogg", 16.640D),
            new AmbientVoice("ambient_why_stop_hitting_me", 35, "怎么不打天素罗了.ogg", 2.688D),
            new AmbientVoice("ambient_found_chips_here", 36, "我在这里找到薯片了.ogg", 8.747D),
            new AmbientVoice("ambient_skipping_class_friend_dies", 37, "旷课的话朋友会死吗.ogg", 9.152D),
            new AmbientVoice("ambient_cutest_belly_bath", 38, "最可爱的嘟嘟洗澡.ogg", 5.547D),
            new AmbientVoice("ambient_will_you_leave_me", 39, "朋友你会不要天素罗吗.ogg", 7.147D),
            new AmbientVoice("ambient_sorry_late_coming_now", 40, "朋友天素罗迟到了希望你不要生气哦现在就去找你.ogg", 10.005D),
            new AmbientVoice("ambient_sorry_for_trouble", 41, "朋友真是麻烦你了.ogg", 10.240D),
            new AmbientVoice("ambient_wait_for_me_friend", 42, "朋友等等我求求你了朋友.ogg", 13.440D),
            new AmbientVoice("ambient_this_is_my_home", 43, "这里是天素罗的家哦.ogg", 6.613D),
            new AmbientVoice("ambient_waiting_for_friend_here", 44, "那天素罗在这里等朋友.ogg", 14.101D),
            new AmbientVoice("ambient_sneaking_into_classroom", 45, "偷偷从后面进来教室喽.ogg", 10.240D),
            new AmbientVoice("ambient_chips_crispy_yummy", 46, "吃薯片车甜酥萝香真好.ogg", 10.645D),
            new AmbientVoice("ambient_where_are_the_chips", 47, "哦耶薯片片你在哪里呀.ogg", 3.840D),
            new AmbientVoice("ambient_wants_cake", 48, "天素罗要吃蛋糕哦.ogg", 2.603D),
            new AmbientVoice("ambient_cute_belly_saved", 49, "天素罗宝宝最可爱的肚肚要有救了.ogg", 9.813D),
            new AmbientVoice("ambient_hungry_wants_food", 50, "小天素罗想吃.ogg", 5.184D),
            new AmbientVoice("ambient_i_will_eat_you", 51, "我要吃你.ogg", 2.603D),
            new AmbientVoice("ambient_found_friend_wants_one_chip", 52, "欧耶朋友终于找到你了小天素罗好久没吃东西了小天素罗想吃薯片1偏就好.ogg", 13.141D)
    );

    private TensoraScarfSounds() {
    }
}
