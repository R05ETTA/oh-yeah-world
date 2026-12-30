# 独立 Tensora 模型系统

这套系统与旧的围巾罗、战斗脸实体完全分开，统一使用四个阶段名称：

| 阶段标识 | 中文名称 | 外部模型 |
| --- | --- | --- |
| `LUANLUAN` | 栾栾 | 外部 `Tensora_Egg.bbmodel`；运行时 `luanluan_shell.json` |
| `EGG` | 欧耶蛋 | 外部 `Tensora_Baby.bbmodel`；运行时 `egg.json`、`egg.png` |
| `TENSORA` | 天素罗 | 外部 `Tensora_Adult.bbmodel`；运行时 `tensora.json`、`tensora.png` / `tensora_e2.png` |
| `KING` | 肥肥天素罗大王 | 外部 `Tensora_Strong.bbmodel`；运行时 `tensora.json` 的 `strong` 覆盖、`king.png` / `king_e2.png` |

代码与运行时资源统一使用 `LUANLUAN` / `EGG` / `TENSORA` / `KING`，不再使用 `BABY` / `ADULT` / `STRONG` 命名；只有导入的参考工程（`models/`、`previews/`、`docs/`）保留模型库原始文件名。

运行时资源位于：

```text
assets/ohyeah/tensora/runtime/rc2/
├─ tensora/
│  ├─ tensora.json
│  ├─ egg.json
│  ├─ luanluan_shell.json
│  └─ tensora_lod.bin
└─ textures/entities/
   ├─ tensora.png / tensora_e2.png
   ├─ king.png / king_e2.png
   ├─ egg.png
   └─ amber.png
```

模型层为 `ohyeah:tensora`、`ohyeah:tensora_egg`、`ohyeah:tensora_king`。

## 实体与生命周期

实体 ID：`ohyeah:tensora`，生成蛋 `ohyeah:tensora_spawn_egg`（生成成年野生天素罗）。

```mcfunction
/summon ohyeah:tensora ~ ~ ~ {TensoraForm:"luanluan"}
/summon ohyeah:tensora ~ ~ ~ {TensoraForm:"egg"}
/summon ohyeah:tensora ~ ~ ~ {TensoraForm:"tensora"}
/summon ohyeah:tensora ~ ~ ~ {TensoraForm:"king",TensoraKingVariant:1}
```

### 生命周期

```text
栾栾 LUANLUAN（活卵实体，可滚动移动，约 2400 tick 孵化）
        ↓
欧耶蛋 EGG（幼体，默认 24000 tick 成年，可喂食加速）
        ↓
天素罗 TENSORA（成年，可驯服、可繁殖）
        ↓ 喂食进入繁殖状态
栾栾 LUANLUAN（继承主人，猫耳基因遗传）

肥肥天素罗大王 KING（仅野生首领，不参与成长链与繁殖）
   └─ 具名 Boss「战斗脸」（KING 变体，可重复随机出现）
```

- 栾栾：活卵实体，可在地面滚动移动（会自然游荡，受物理推动）；孵化后变成欧耶蛋。空手右键可抓取为 `tensora_luanluan` 道具，保留孵化倒计时与实体状态，右键释放。
- 欧耶蛋：幼体，继承成年后的碰撞箱变化；喂食或等待成长为天素罗。
- 天素罗：仅最爱食物（薯片 / 虾米糊糊）可尝试驯服（33% 概率/次），普通食物（小麦/胡萝卜/甜菜根/土豆）不能驯服野生成年体；已驯服可用空手右键命令坐下/起身；可繁殖产下栾栾。
- 食物：普通食物喂 EGG 推进 6000 tick 成长，最爱食物直接催熟；已驯服个体普通食物回复 2 血，最爱食物回复 4 血。薯片可由烤马铃薯合成，虾米糊糊可由 `tensora_luanluan` 熏制/熔炼/营火烹饪获得。
- 每位玩家同时只能携带一只自己的成年天素罗（跟随/随行），其余会自动坐下。
- 肥肥天素罗大王：只自然生成的野生首领，不可驯服、不参与繁殖；未受攻击约 80 tick 后每 20 tick 回复 1 点生命，直到满血。
- 自然生成：平原/向日葵平原/雪原/草甸/森林/繁花森林/白桦森林/黑森林/针叶林/积雪针叶林/樱花林/热带草原，权重 6，每个刷新点生成 1 个群落种子（3–7 只）：必含栾栾、欧耶蛋、成年天素罗；25% 概率由 1 只 `KING` 领队（其中 25% 为具名 Boss「战斗脸」，120 生命、9 攻击、固定名称）。群落成员随机姿态（站/坐、躺卧 `lay`、啃食 `nibble`、幼体待机变体、表情、猫耳、围巾），但脚球默认完整；受击后 25% 概率逐个掉落脚球（生成可拾取的脚球物品，右键装回），不会作为正常生成状态缺失。每缺一只脚球移动速度 -10%，两只脚球均缺失时无法使用冲撞。
- 持续补充刷新：原版被动生物主要在区块生成时出现，旧存档/常驻区块看不到新群落。服务端每 60 tick 调用 `TensoraWildSpawner`：玩家处于上述群系、24 格内没有天素罗、64 格内总数未达 24 时，在 18–42 格的已加载草方块表面放置自然群落种子，下一 tick 展开为完整群落。
- 群体行为：幼体/未成年会跟随同群成年或 KING 领队；成年/KING 会主动攻击附近怪物，也会受击反击与保护主人。
- 围巾状态语音：拥有围巾的个体切换为围巾罗语音；KING 打残驯服仍暂缓。
- 睡醒彩蛋：自然睡醒且床位仍是床、16 格内没有存活的任何阶段天素罗、床边存在 2 个安全落点时，生成 1 只围巾形态的成年 TENSORA 与 1 只普通形态的小小 EGG（EGG 没有围巾、使用普通语音）；醒来后围巾成年体会播放一次 `tensora.notice_who_are_you`（你是谁啊）。脚球完整、无 KING，16 格内已有天素罗时不会重复触发。

### 交互

| 操作 | 效果 |
| --- | --- |
| 用普通食物（小麦/胡萝卜/甜菜根/土豆）右键 EGG | 推进 6000 tick 成长 |
| 用最爱食物（薯片/虾米糊糊）右键 EGG | 直接催熟到成年 |
| 用最爱食物右键野生 TENSORA | 33% 概率驯服并认主，失败冒烟 |
| 空手右键 LUANLUAN | 抓取为 `tensora_luanluan` 道具（保留孵化倒计时/状态），右键释放；该道具也可烹饪成虾米糊糊 |
| 用食物右键已驯服 TENSORA | 未满血时回复 2 点（最爱食物 4 点）；成年且可繁殖时进入繁殖状态 |
| 空手右键已驯服 TENSORA | 骑乘（仅主人） |
| Shift + 空手右键已驯服 TENSORA | 切换坐下 / 起身 |
| 用围巾/猫耳物品右键天素罗 | 装配围巾/猫耳（EGG/栾栾不可用） |
| 用剪刀对带猫耳/围巾的天素罗使用 | 优先剪下猫耳并返回猫耳物品；无猫耳时手动取下围巾并返回围巾物品 |
| 骑乘时按 R（可改键）或攻击目标 | 触发骑乘技能（近距冲撞/远距栾栾喷射） |
| 骑乘时按 V（可改键） | 骑乘 dash：独立充能/冷却，自动恢复；无充能时消耗 1 发栾栾弹药强行 dash，可撞击造成伤害 |
| 用脚球物品右键天素罗 | 装回缺失的脚球 |
| 拴绳 / 命名牌 | 原版牵引与命名行为可用 |
| 食物右键 KING、其他交互 | 不生效 |

#### 战斗系统

- **冲撞**：成年 `TENSORA` 与 `KING` 对中距离目标（约 2–6 格）发起冲撞，播放 `ram` 动画；冲撞期间其它移动类 AI 暂停、每 tick 将水平速度对准目标并保持 0.95 格/tick，命中用碰撞箱扫掠判定，造成 1.15 倍攻击伤害并击退后停下；冷却 80 tick。
- **骑乘 dash（独立于冲撞）**：持续 8 tick、速度衰减、总位移约 5 格；独立状态与同步字段（`DASH_TICKS` / `DASH_TARGET_ID` / `DASH_DIR_X/Z`），不共用冲撞状态。充能上限 3 格、每 30 tick 自动恢复 1 格；无充能时消耗 1 发栾栾弹药强行 dash 并将充能补满（1 发栾栾≈可换算成多次 dash）。有准星目标时锁定冲刺，否则沿准星水平方向；撞击任意非友方生物造成 1.15 倍攻击伤害并击退，命中即停。HUD 在栾栾弹药图标下方显示 dash 条。
- **栾栾喷射**：仅成年 `TENSORA` 与 `KING` 可用；弹匣 18 发，未满时每 10 tick 恢复 1 发；每次喷射 3 连发（间隔 4 tick、喷射间隔 25 tick），从身体下方（贴地下腹）以高抛抛物线砸向准星处敌人（无目标时砸准星落点），弹体带轻度锁定追踪修正（每 tick 转向 8%，最多 100 tick），不消耗栾栾实体/道具；骑乘时在跳跃条上方、玩家血量行左侧用 6 个栾栾贴图显示弹匣与恢复进度。
- **用物体攻击**：
  - 叼起附近掉落物（`carry` 动画 + `mouth_hold` 挂点显示），近战命中时附加伤害并消耗 1 个叼着的物体；
  - 叼着物体面对较远目标时会将物体作为投掷物射出；
  - 无叼物时可在 `mobGriefing` 允许下抓起附近可破坏方块投掷（冷却 100 tick）。

### 物品与掉落

- 战利品：已改为数据包 loot table（`data/ohyeah/loot_table/entities/tensora.json`）；`EGG`/`TENSORA` 掉落 1–2 薯片；`KING` 掉落 3–5 薯片；战斗脸额外掉落 1 虾米糊糊；栾栾死亡掉落 1 个 `tensora_luanluan` 道具；死亡时若带围巾会掉落 `tensora_scarf`。
- 新物品：`tensora_scarf`（围巾）、`tensora_cat_ears`（猫耳，可剪刀取回）、`tensora_foot_ball`（脚球，可装回）；`tensora_luanluan`、围巾、猫耳、脚球贴图均由模型离线渲染生成（64×64 RGBA）：栾栾取自 `previews/egg.png`，围巾/猫耳/脚球用 `viewer/data.js` 的同款 WebGL 渲染器隔离对应骨骼输出；刷怪蛋 `tensora_spawn_egg` 复用现有 16×16 贴图。
- 新进度树：基础 9 个（root/feed_grow/tame/breed/luanluan_storage/scarf_form/bedside_pair/foot_ball/defeat_king）以及补充 5 个（shear_cat_ears/scarf_drop/ride/ram_hit/luanluan_hit）。

## NBT 字段

| 字段 | 说明 |
| --- | --- |
| `TensoraForm` | `luanluan` / `egg` / `tensora` / `king` |
| `TensoraKingVariant` | `0` 普通野生首领，`1` 具名 Boss「战斗脸」 |
| `TensoraHatchTimer` | 栾栾孵化倒计时 tick |
| `TensoraAnimation` | `auto` 为自动，或强制指定循环片段名 |
| `TensoraExpression` | `auto` 或指定表情代号（见下方表情表） |
| `TensoraCatEars` | 猫耳开关（繁殖可继承） |
| `TensoraScarf` | 围巾开关 |
| `TensoraNoFeet` | 全部脚脚开关 |
| `TensoraNoLeftFoot` / `TensoraNoRightFoot` | 左/右脚脚独立开关 |
| `TensoraSitting` | 兼容字段，映射到 `Sitting` |
| `TensoraOneShot` / `TensoraOneShotStart` | 一次性动作名与起始 tick |
| `TensoraCarriedItem` | 当前叼着的物品/方块（用于叼物攻击与投掷） |

```mcfunction
/data merge entity @e[type=ohyeah:tensora,limit=1] {TensoraExpression:"joy",TensoraCatEars:1b}
```

## 表情

成年 / 强壮：

| 代号 | 表情 | 开启的组 |
| --- | --- | --- |
| `smile`（默认） | 微笑 | `expr_smile` |
| `joy` | 开心 | `expr_joy` |
| `cry` | 大哭 | `expr_cry` |
| `annoyed` | 不满 | `anger_common` + `expr_annoyed` |
| `angry` | 生气 | `anger_common` + `expr_angry` |
| `pout` | 委屈 | `sad_common` + `expr_pout` |
| `near_cry` | 快哭了 | `sad_common` + `expr_near_cry` |

欧耶蛋 / 栾栾：

| 代号 | 表情 | 开启的组 | 眨眼 |
| --- | --- | --- | --- |
| `default`（默认） | 默认 | `expr_cd_default` | 是 |
| `joy` | 开心 | `expr_ck_joy` | 否 |
| `pout` | 委屈 | `expr_cm_pout` | 是 |
| `near_cry` | 快哭了 | `expr_cn_near_cry` | 是 |
| `tears` | 含泪 | `expr_cn_near_cry` + `expr_co_tears` | 是 |
| `cry` | 大哭 | `expr_cf_cry` | 否 |

幼年支持眨眼时会自动叠加 `blink_idle`（相位按实体 ID 错开）。

## 动画

自动循环：移动权重 `clamp(limbDistance × 3, 0, 1)` 在待机与移动之间混合；坐下时播放 `sit`；`TensoraAnimation` 非 `auto` 时强制播放对应循环片段。

- 成年 / 强壮：`idle`、`walk`、`sit`、`sit_down`、`stand_up`、`lay`、`nibble`、`delight`、`carry`、`swipe`、`rock_40`；强壮额外有 `ram`、`sword_pair`、`axe_slam`。
- 欧耶蛋：`idle_bm`、`move_bm`、`idle_bn`、`move_bn`、`idle_bo`、`move_bo`、`blink_once`、`blink_pair`、`blink_idle`、`sit`、`sit_down`、`stand_up`、`hurt`、`hurt_sit`、`startle`、`soothe`、`soothe_sit`、`lay`、`rock`。
- 一次性动作以 `TensoraOneShot` 触发，首尾有淡入淡出并按权重叠加在循环动作上。
- 插值：`linear:true` 用线性，`linear:false` 用 smoothstep 近似。

## 挂点与骨骼

`TensoraEntityModel.getPart(name)` 可访问任意骨骼；`mouthHold()` 返回 `mouth_hold` 挂点（成年/强壮，位于 `all → non_foot → head` 下），供后续叼物层使用。

## 尺寸比例

- 碰撞箱：栾栾 `0.5×0.5`、欧耶蛋 `0.7×0.7`、天素罗 `1.0×1.6`、大王 `1.4×2.2`。
- 渲染缩放按碰撞箱高度反推，使模型头顶对齐碰撞箱顶部：活卵 `0.3774`（壳 0.5 格）、欧耶蛋 `0.692`（0.7 格）、天素罗 `1.185`（1.6 格）、大王 `1.628`（2.2 格）。

## 贴图与 LOD

- 成年 / 强壮默认使用 `tensora_e2.png` / `king_e2.png`（E2 图集上半部原色区，UV 高度按 2 倍图集归一化）。
- 幼年使用 `egg.png`。
- 有效距离 = 相机距离 × FOV zoom ÷ 实体比例；FOV zoom 在视场角 < 70° 时按 `tan(fov/2) / tan(35°)` 计算。
- 成年 / 强壮：首次按 8、16 分级，之后带迟滞（近↔中 8.5 / 7.5，中↔远 17 / 15）；近景原生全量、中景 3×3×3、远景 5×5×5，使用 `tensora_lod.bin` 逐面裁剪。
- 欧耶蛋与卵内核心：按 4、8 分级；不读成年二进制表，对 `dome`、`belly`、`pad_l`、`pad_r` 使用保守方向剔除（法线与视线夹角过大的背面才剔除），头发与五官薄片保持全可见。
- 栾栾：先画卵内欧耶蛋核心（幼年贴图），再画透明外壳（`entityTranslucent`）；外壳按 `luanluan_shell.json` 渲染，有效距离 ≥ 8 切换 `reduced` 144 面。运行时点表本身已按 Minecraft 模型空间转换（`x/16, (24-y)/16, z/16`），与卵内核心共用同一个原点，不可再额外做 y 偏移。每个顶点使用以外壳球心 `(0,1,0)` 为中心的平滑径向法线，再与 `viewer/render.js` 一样用相机右/上/视线基重建视空间法线 `vx/vy/vz`，逐顶点按 `peak()` 公式计算 `gold`、`shine`、红绿蓝与 alpha（`green = min(1, .635 + .196*gold + .416*shine)`、`blue = min(1, .102 + .231*gold + shine)`、`alpha = min(.97, .0627 + .608*r² + .353*gold + .843*shine)`），交给 GPU 在三角面内插值；完全背向的面（三个顶点 `vz ≤ -0.01`）跳过。外壳使用满亮光贴图，避免世界光照把预览器的高光和白边压暗。
- 渲染一致校验：成年、强壮、幼年三套网格在近景路径下与原生 `ModelPart` 的顶点位置与 UV 一致（误差 < 0.001）。

## TensoraLighting 光照

`TensoraLighting` 已接入自定义网格渲染，所有视距生效：

- **边缘法线柔化**：实心方块（三边 ≥ 1.5 像素）的顶点法线按 0.35 权重向方块径向混合，减少硬边。
- **腹底暖色**：`belly` 骨骼朝下的面按 55% 混入暖色 `(1.0, 0.88, 0.78)`。
- **刘海额头阴影**：`head` / `face` 骨骼的北向面按 Blockbench 高度做从 `0.74` 到 `1.0` 的渐变，覆盖头部上方 42% 高度。
- **相机方向柔光**：按顶点法线与相机方向夹角，顶点亮度在 `0.92 ~ 1.04` 之间变化。
- **E2 图集**：成年 / 强壮使用 `tensora_e2.png` / `king_e2.png` 上半部原色区；下半部为烘焙效果图、不与 UV 对齐，因此额头阴影改用上述程序化渐变实现。

## 待办 / 已知差异

- **E2 下半部阴影未真正使用**：已实测 E2 下半部是 128×128、90 色的烘焙渐变效果图，不是按 UV 排布的图集，无法按面 UV 直接采样。当前额头阴影是 `TensoraLighting` 的高度渐变近似，观感可能与原模组不同。可选后续方案：尝试平面投影采样 E2 下半部，或调 `FOREHEAD_SHADOW_TOP` / `FOREHEAD_SHADOW_DEPTH` 参数。

## 模型出处提示

玩家进入存档时，聊天栏会自动显示模型出处信息（语言键 `message.ohyeah.model_credits`）：

- 中文：模型出处：天素罗模型库 Tensora Models v1.0.1 · Infnunu · CC BY-NC-SA 4.0（已适配修改）
- English: Model credits: Tensora Models v1.0.1 by Infnunu, licensed under CC BY-NC-SA 4.0 (adapted for this mod).

## 独立声音

新物种 `tensora` 使用完全独立的声音注册、字幕与音频目录：

- 声音事件：`ohyeah:tensora.*`（如 `tensora.ambient_oh_yeah`、`tensora.hurt_ow_ow`）
- 音频目录：`assets/ohyeah/sounds/entity/tensora/`
- 客户端反馈：`TensoraClientFeedback`，通过 `ClientSoundManager` 调度环境音与动作优先级
- 不引用旧 `entity/tiansuluo/` 与 `entity/tiansuluo_pink_scarf/` 音频，也不修改旧实体行为

### 外部资源对应列表（均来自 `外部资源/声音/肥蛆游戏音效/`）

| 声音事件 | 新音频文件（`entity/tensora/`） | 声音内容 / 外部源文件 |
| --- | --- | --- |
| `tensora.ambient_oh_yeah` | `ambient_oh_yeah.ogg` | 欧耶 — `欧耶.ogg` |
| `tensora.hurt_ow_ow` | `hurt_ow_ow.ogg` | 好痛痛 — `好痛痛好痛痛.ogg` |
| `tensora.hurt_bad_human_knock` | `hurt_bad_human_knock.ogg` | 坏人类敲你瓦 — `坏人类敲你瓦敲你瓦的.ogg` |
| `tensora.death_sleepy` | `death_sleepy.ogg` | 要睡着了 — `天素罗宝宝要睡着了.ogg` |
| `tensora.eat_eat_eat` | `eat_eat_eat.ogg` | 要吃吃 — `天素罗宝宝要吃吃.ogg` |
| `tensora.eat_hungry_baby` | `eat_hungry_baby.ogg` | 宝宝饿吃吃 — `宝宝饿吃吃.ogg` |
| `tensora.eat_favorite_chips` | `eat_favorite_chips.ogg` | 最爱的薯片片 — `欧耶是天素罗最喜欢的薯片片.ogg` |
| `tensora.breed_food_grows` / `tensora.grow_up_food_grows` | `breed_food_grows.ogg` | 宝宝的食物自己长出来了 — `欧耶天素罗宝宝的食物自己长出来了欧耶欧耶.ogg` |
| `tensora.attack_single_shot` | `attack_single_shot.ogg` | 单发射击音效 — `单发射击音效.ogg` |
| `tensora.attack_end_grunt` | `attack_end_grunt.ogg` | 欧齁 — `欧齁.ogg` |
| `tensora.attack_declare_curse` | `attack_declare_curse.ogg` | 脏话（敲你瓦） — `脏话（敲你瓦）.ogg` |
| `tensora.notice_who_are_you` | `notice_who_are_you.ogg` | 你是谁啊 — `你是谁啊.ogg` |
| `tensora.notice_lonely` | `notice_lonely.ogg` | 朋友天素罗真的好孤单不想要一个人 — `朋友天素罗真的好孤单不想要一个人.ogg` |
| `tensora.startle_sorry` | `startle_sorry.ogg` | 希望你不要生气哦 — `希望你不要生气哦2.ogg` |
| `tensora.hatch_oh_yeah` | `hatch_oh_yeah.ogg` | 欧耶2（破壳欢呼） — `欧耶2.ogg` |
| `tensora.attack_rapid_burst_shots` | `attack_rapid_burst_shots.ogg` | 连发射击音效 — `连发射击音效.ogg` |
| `tensora.startle_cry_sob` | `startle_cry_sob.ogg` | 天素罗唐哭 — `天素罗唐哭.mp3`（已转 Vorbis） |

- 旧战斗脸 `attack_declare_01.ogg` 与 `shear_react_01.ogg` 在外部资源中未匹配到来源，故新物种对应位置改用 `脏话（敲你瓦）.ogg` 与 `希望你不要生气哦2.ogg`。
- `外部资源/声音/肥蛆游戏音效/` 的 17 个素材现已全部使用。

### 生命周期触发

- 环境音：`tensora.ambient_oh_yeah`（`ClientSoundManager.playAmbient`）。
- 栾栾 → 欧耶蛋：`tensora.hatch_oh_yeah`。
- 欧耶蛋 → 天素罗：`tensora.grow_up_food_grows`（复用 `breed_food_grows.ogg`）。
- 进食 / 驯服 / 发情：`tensora.eat_eat_eat`、`tensora.eat_hungry_baby`（随机）；驯服成功与发情使用 `tensora.eat_favorite_chips`。
- 受击 / 死亡：欧耶蛋、天素罗、大王使用 `tensora.hurt_ow_ow` / `tensora.hurt_bad_human_knock`（随机）；栾栾受击使用 `tensora.startle_sorry`；死亡使用 `tensora.death_sleepy`。
- 注意玩家：首次发现 12 格内玩家时随机播放 `tensora.notice_who_are_you` / `tensora.notice_lonely`。
- 繁殖成功：`tensora.breed_food_grows`。
- 大王战斗：获得目标时 `tensora.attack_declare_curse`；近战命中时 `tensora.attack_single_shot`；目标结束时 `tensora.attack_end_grunt`。

### 围巾状态语音（仅 `hasScarf()` 时启用）

当 `TensoraEntity.hasScarf()` 为 true 时，客户端反馈切换到围巾罗语音；无围巾时保持上面的普通语音。围巾罗语音元数据记录在 `TensoraScarfSounds`，独立资源位于 `entity/tensora/scarf/`，仍不引用旧 `entity/tiansuluo_pink_scarf/` 路径。

- 环境音：`TensoraScarfAmbientCatalog`（51 条，沿用围巾罗按时长权重、长语音偏好、近期防重复与局部发言权调度）。
- 受击：9 条围巾罗受伤语音随机播放。
- 死亡：`tensora.scarf_death_bad_human_left`。
- 进食：`tensora.scarf_eat_nanana_yummy`。
- 繁殖成功：`tensora.scarf_breed_all_my_babies`。
- 成长：`tensora.scarf_grow_up_waking_up`。
- 首次注意玩家：`tensora.notice_who_are_you`（旧围巾罗共用战斗脸的同源“你是谁啊”语音）。
- 进食最爱食物、攻击、破壳、栾栾受击：沿用普通语音（旧围巾罗这些槽位本就复用战斗脸共享素材或无对应槽位）。

### 围巾罗语音对照（外部源：`外部资源/声音/围巾之声/天素罗/`）

旧围巾罗全部 65 个音频均可在 `外部资源/声音/围巾之声/天素罗/` 找到同波形来源（解码后 8kHz 单声道相关系数约 1.000）。旧 `ambient_19.ogg` 与 `ambient_20.ogg` 解码波形完全相同，对应 `什么为什么不给天书罗进去.ogg` 与 `摔倒到.ogg` 两条同内容源文件；新独立资源去重为 1 条，因此环境音共 51 条（旧为 52 条）。

#### 动作语音（13 条）

| 旧围巾罗音频 | 新音频文件（`entity/tensora/scarf/`） | 新声音事件 | 声音内容 / 外部源文件 |
| --- | --- | --- | --- |
| `hurt_01.ogg` | `hurt_chips_first_for_you.ogg` | `tensora.scarf_hurt_chips_first_for_you` | 不要不要不要不要朋友我保证薯片片先给你吃 — `不要不要不要不要朋友我保证薯片片先给你吃.ogg` |
| `hurt_02.ogg` | `hurt_dont_grab_me_cry.ogg` | `tensora.scarf_hurt_dont_grab_me_cry` | 你要干嘛坏人类不要抓小天素罗痛痛啦 — `你要干嘛坏人类不要抓小天素罗痛痛啦.ogg` |
| `hurt_03.ogg` | `hurt_cutest_feet.ogg` | `tensora.scarf_hurt_cutest_feet` | 听说了最可爱的脚脚 — `听说了最可爱的脚脚.ogg` |
| `hurt_05.ogg` | `hurt_quick_escape.ogg` | `tensora.scarf_hurt_quick_escape` | 块逃跑 — `块逃跑.ogg` |
| `hurt_08.ogg` | `hurt_baby_uncomfortable.ogg` | `tensora.scarf_hurt_baby_uncomfortable` | 天素罗宝宝好难受 — `天素罗宝宝好难受.ogg` |
| `hurt_09.ogg` | `hurt_lying_down_pain.ogg` | `tensora.scarf_hurt_lying_down_pain` | 天素罗好躺躺姑姑痛痛难受 — `天素罗好躺躺姑姑痛痛难受.ogg` |
| `hurt_10.ogg` | `hurt_scared_please_dont.ogg` | `tensora.scarf_hurt_scared_please_dont` | 我怕他打我求你不要让我去不要不要不要不要 — `我怕他打我求你不要让我去不要不要不要不要.ogg` |
| `hurt_11.ogg` | `hurt_bullied_let_go.ogg` | `tensora.scarf_hurt_bullied_let_go` | 欺负小天素罗宝宝甜心龙宝宝好难受呜呜呜好难受好痛痛快点放开小天素罗宝宝痛痛啦 — `欺负小天素罗宝宝甜心龙宝宝好难受呜呜呜好难受好痛痛快点放开小天素罗宝宝痛痛啦.ogg` |
| `hurt_12.ogg` | `hurt_belly_ache.ogg` | `tensora.scarf_hurt_belly_ache` | 肚肚痛痛啊哼哼哼哼哼咕咕嘎嘎 — `肚肚痛痛啊哼哼哼哼哼咕咕嘎嘎.ogg` |
| `death_01.ogg` | `death_bad_human_left.ogg` | `tensora.scarf_death_bad_human_left` | oh yeah坏人类终于走了 — `oh yeah坏人类终于走了.ogg` |
| `eat_01.ogg` | `eat_nanana_yummy.ogg` | `tensora.scarf_eat_nanana_yummy` | nanana好好吃 — `nanana好好吃.ogg` |
| `breed_success_01.ogg` | `breed_all_my_babies.ogg` | `tensora.scarf_breed_all_my_babies` | 这些都是小天素罗宝宝哦 — `这些都是小天素罗宝宝哦.ogg` |
| `grow_up_01.ogg` | `grow_up_waking_up.ogg` | `tensora.scarf_grow_up_waking_up` | 哦耶小天素罗宝宝起床了 — `哦耶小天素罗宝宝起床了.ogg` |

#### 环境语音（51 条）

| 旧围巾罗音频 | 新音频文件（`entity/tensora/scarf/`） | 新声音事件 | 外部源文件 |
| --- | --- | --- | --- |
| `ambient_01.ogg` | `ambient_like_like_like.ogg` | `tensora.scarf_ambient_like_like_like` | `喜欢喜欢喜欢.ogg` |
| `ambient_02.ogg` | `ambient_like_playing_here.ogg` | `tensora.scarf_ambient_like_playing_here` | `喜欢在这玩.ogg` |
| `ambient_03.ogg` | `ambient_love_this_world.ogg` | `tensora.scarf_ambient_love_this_world` | `天素罗宝宝们都热爱这个世界哦.ogg` |
| `ambient_04.ogg` | `ambient_dont_understand.ogg` | `tensora.scarf_ambient_dont_understand` | `天素罗宝宝听不懂.ogg` |
| `ambient_05.ogg` | `ambient_likes_being_petted.ogg` | `tensora.scarf_ambient_likes_being_petted` | `好舒服好舒服天素罗喜欢摸摸.ogg` |
| `ambient_06.ogg` | `ambient_sorry_about_to_cry.ogg` | `tensora.scarf_ambient_sorry_about_to_cry` | `对不起朋友要哭哭了.ogg` |
| `ambient_07.ogg` | `ambient_wants_to_play_with_you.ogg` | `tensora.scarf_ambient_wants_to_play_with_you` | `小天素罗想和你玩.ogg` |
| `ambient_08.ogg` | `ambient_good_meow.ogg` | `tensora.scarf_ambient_good_meow` | `小天素罗会乖乖的喵.ogg` |
| `ambient_09.ogg` | `ambient_not_for_sale.ogg` | `tensora.scarf_ambient_not_for_sale` | `小天素罗宝宝不是卖的.ogg` |
| `ambient_10.ogg` | `ambient_hope_not_angry.ogg` | `tensora.scarf_ambient_hope_not_angry` | `希望你不要生气哦.ogg` |
| `ambient_11.ogg` | `ambient_wants_to_sing_with_friend.ogg` | `tensora.scarf_ambient_wants_to_sing_with_friend` | `想和朋友玩歌.ogg` |
| `ambient_12.ogg` | `ambient_cute_belly_sunbathing.ogg` | `tensora.scarf_ambient_cute_belly_sunbathing` | `天素罗宝宝最可爱的嘟嘟在晒太阳 .ogg` |
| `ambient_13.ogg` | `ambient_cutest_belly.ogg` | `tensora.scarf_ambient_cutest_belly` | `这是天素罗宝宝最可爱的肚肚哦.ogg` |
| `ambient_14.ogg` | `ambient_you_are_here.ogg` | `tensora.scarf_ambient_you_are_here` | `你在这里.ogg` |
| `ambient_15.ogg` | `ambient_here_to_see_cute_me.ogg` | `tensora.scarf_ambient_here_to_see_cute_me` | `你是来看这可爱的天素罗宝宝的吗.ogg` |
| `ambient_16.ogg` | `ambient_scared_of_chips_blame.ogg` | `tensora.scarf_ambient_scared_of_chips_blame` | `oh yeah今天还是先打小天素罗小小天书楼薯片吗哇哇哇天书楼害怕害怕害怕害怕明明是你给我的薯片不.ogg` |
| `ambient_17.ogg` | `ambient_climbing_stairs.ogg` | `tensora.scarf_ambient_climbing_stairs` | `上楼梯欧内个.ogg` |
| `ambient_18.ogg` | `ambient_dont_scroll_like_and_comment.ogg` | `tensora.scarf_ambient_dont_scroll_like_and_comment` | `不要划走请你右边给小天素罗点赞在评论区给小天素罗评论给小天素罗投币.ogg` |
| `ambient_19.ogg` | `ambient_why_not_let_me_in.ogg` | `tensora.scarf_ambient_why_not_let_me_in` | `什么为什么不给天书罗进去.ogg` |
| `ambient_21.ogg` | `ambient_begging_for_one_chip.ogg` | `tensora.scarf_ambient_begging_for_one_chip` | `你好啊男孩可求求求你给小天树一个薯片天树罗一天没有吃东西了好饿我是肥黄菊可可以给肥黄菊一个薯片吗一片.ogg` |
| `ambient_22.ogg` | `ambient_are_you_owner_chips_please.ogg` | `tensora.scarf_ambient_are_you_owner_chips_please` | `你是主人吗我是小天素罗宝宝你好啊可以给我薯片吃吗.ogg` |
| `ambient_23.ogg` | `ambient_more_tensora_here.ogg` | `tensora.scarf_ambient_more_tensora_here` | `哇这里也有天素罗.ogg` |
| `ambient_24.ogg` | `ambient_friend_is_this_your_home.ogg` | `tensora.scarf_ambient_friend_is_this_your_home` | `哦耶朋友这是你家吗惊喜会是什么呢.ogg` |
| `ambient_25.ogg` | `ambient_cold_floor_unhappy.ogg` | `tensora.scarf_ambient_cold_floor_unhappy` | `地板凉了天书罗不开心了.ogg` |
| `ambient_26.ogg` | `ambient_longs_to_play.ogg` | `tensora.scarf_ambient_longs_to_play` | `天书楼想跟你玩.ogg` |
| `ambient_27.ogg` | `ambient_starts_to_cry.ogg` | `tensora.scarf_ambient_starts_to_cry` | `天书龙就哭哭了.ogg` |
| `ambient_28.ogg` | `ambient_i_can_fly.ogg` | `tensora.scarf_ambient_i_can_fly` | `天素罗宝宝会飞了.ogg` |
| `ambient_29.ogg` | `ambient_cant_move_lonely_bored.ogg` | `tensora.scarf_ambient_cant_move_lonely_bored` | `天素罗动不了好无聊不开心哦孤单单孤单单 .ogg` |
| `ambient_30.ogg` | `ambient_glad_friend_is_fine.ogg` | `tensora.scarf_ambient_glad_friend_is_fine` | `太好了朋友没事.ogg` |
| `ambient_31.ogg` | `ambient_sorry_no_hands.ogg` | `tensora.scarf_ambient_sorry_no_hands` | `对不起朋友天素罗没有手.ogg` |
| `ambient_32.ogg` | `ambient_defeated_snow_golem.ogg` | `tensora.scarf_ambient_defeated_snow_golem` | `小冰人被天素罗打败了.ogg` |
| `ambient_33.ogg` | `ambient_please_stay_friends.ogg` | `tensora.scarf_ambient_please_stay_friends` | `小天素罗去了你一定要跟天天素罗当朋友哦.ogg` |
| `ambient_34.ogg` | `ambient_happy_likes_meat_comfy.ogg` | `tensora.scarf_ambient_happy_likes_meat_comfy` | `开心 喜欢肉肉的好舒服.ogg` |
| `ambient_35.ogg` | `ambient_why_stop_hitting_me.ogg` | `tensora.scarf_ambient_why_stop_hitting_me` | `怎么不打天素罗了.ogg` |
| `ambient_36.ogg` | `ambient_found_chips_here.ogg` | `tensora.scarf_ambient_found_chips_here` | `我在这里找到薯片了.ogg` |
| `ambient_37.ogg` | `ambient_skipping_class_friend_dies.ogg` | `tensora.scarf_ambient_skipping_class_friend_dies` | `旷课的话朋友会死吗.ogg` |
| `ambient_38.ogg` | `ambient_cutest_belly_bath.ogg` | `tensora.scarf_ambient_cutest_belly_bath` | `最可爱的嘟嘟洗澡.ogg` |
| `ambient_39.ogg` | `ambient_will_you_leave_me.ogg` | `tensora.scarf_ambient_will_you_leave_me` | `朋友你会不要天素罗吗.ogg` |
| `ambient_40.ogg` | `ambient_sorry_late_coming_now.ogg` | `tensora.scarf_ambient_sorry_late_coming_now` | `朋友天素罗迟到了希望你不要生气哦现在就去找你.ogg` |
| `ambient_41.ogg` | `ambient_sorry_for_trouble.ogg` | `tensora.scarf_ambient_sorry_for_trouble` | `朋友真是麻烦你了.ogg` |
| `ambient_42.ogg` | `ambient_wait_for_me_friend.ogg` | `tensora.scarf_ambient_wait_for_me_friend` | `朋友等等我求求你了朋友.ogg` |
| `ambient_43.ogg` | `ambient_this_is_my_home.ogg` | `tensora.scarf_ambient_this_is_my_home` | `这里是天素罗的家哦.ogg` |
| `ambient_44.ogg` | `ambient_waiting_for_friend_here.ogg` | `tensora.scarf_ambient_waiting_for_friend_here` | `那天素罗在这里等朋友.ogg` |
| `ambient_45.ogg` | `ambient_sneaking_into_classroom.ogg` | `tensora.scarf_ambient_sneaking_into_classroom` | `偷偷从后面进来教室喽.ogg` |
| `ambient_46.ogg` | `ambient_chips_crispy_yummy.ogg` | `tensora.scarf_ambient_chips_crispy_yummy` | `吃薯片车甜酥萝香真好.ogg` |
| `ambient_47.ogg` | `ambient_where_are_the_chips.ogg` | `tensora.scarf_ambient_where_are_the_chips` | `哦耶薯片片你在哪里呀.ogg` |
| `ambient_48.ogg` | `ambient_wants_cake.ogg` | `tensora.scarf_ambient_wants_cake` | `天素罗要吃蛋糕哦.ogg` |
| `ambient_49.ogg` | `ambient_cute_belly_saved.ogg` | `tensora.scarf_ambient_cute_belly_saved` | `天素罗宝宝最可爱的肚肚要有救了.ogg` |
| `ambient_50.ogg` | `ambient_hungry_wants_food.ogg` | `tensora.scarf_ambient_hungry_wants_food` | `小天素罗想吃.ogg` |
| `ambient_51.ogg` | `ambient_i_will_eat_you.ogg` | `tensora.scarf_ambient_i_will_eat_you` | `我要吃你.ogg` |
| `ambient_52.ogg` | `ambient_found_friend_wants_one_chip.ogg` | `tensora.scarf_ambient_found_friend_wants_one_chip` | `欧耶朋友终于找到你了小天素罗好久没吃东西了小天素罗想吃薯片1偏就好.ogg` |

> 旧 `ambient_20.ogg` 与 `ambient_19.ogg` 同波形；外部 `摔倒到.ogg` 与 `什么为什么不给天书罗进去.ogg` 解码后同波形，故新资源只保留 `ambient_why_not_let_me_in.ogg`。

## 旧物种彻底清理记录

旧物种（围巾罗、战斗脸、素虾）的实体、AI、模型/渲染器、物品、旧声音事件与 77 个旧 OGG、旧战利品表、旧配方/进度、旧测试以及 `LegacySpecies` 开关已全部移除。JAR 体积由约 20 MB 降至约 11 MB。下方保留的旧围巾罗/战斗脸外部资源对照仅作历史对照记录，不再对应已移除的旧物种代码。

## 代码结构与打包整理记录

- 客户端反馈 `TensoraClientFeedback` 已移至 `client/sound/` 包，不再混在公共实体包中；公共实体只在 `isClientSide` 分支调用。
- NBT 字段名集中到 `TensoraNbt` 常量类，实体、战利品表生成器与 GameTest 共用，避免字符串重复。
- `TensoraGoals.KingMelee` 更名为 `TensoraGoals.AdultMelee`（它同时服务 TENSORA 与 KING）。
- 移除了 `ClientSoundManager` 中恒为 false 的 `isSilenced` 占位判断；客户端静音只保留原版 `isSilent()`。
- `ModLangProvider` 移除 28 参数的 `addAdvancements(...)` 包装，改为逐条调用 `addAdvancement(id, title, description)`。
- 将加载模型/资源生成用的 `assets/ohyeah/tensora/` 非运行时资料排除出 JAR：`models/`、`previews/`、`viewer/`、`docs/`、`tools/`、`index.html`、`LICENSE` 与顶层说明文件不打包，仅保留 `runtime/` 下的模型与贴图；`verifyJarResources` 会检查禁止文件是否回流。
- 移除空目录 `assets/ohyeah/textures/entity/`、`data/ohyeah/advancement/`；`.gitignore` 不再忽略仓库根 `docs/`，本文件随之纳入版本管理。
- GameTest 增至 15 项：新增 `wildSpawnSeedExpandsIntoHerd`，覆盖自然群落种子展开为含栾栾/欧耶蛋/成年或首领的群落且脚球完整。
- 资源生成校验：`verifySoundAssets` 仍为 82 个声音定义 / 81 个 OGG；`./gradlew build` 与 `./gradlew runGameTestServer` 通过。
