# 独立 Tensora 模型系统

这套系统统一使用四个阶段名称：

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
- 围巾状态语音：拥有围巾的个体切换为围巾语音；KING 打残驯服仍暂缓。
- 睡醒彩蛋：自然睡醒且床位仍是床、16 格内没有存活的任何阶段天素罗、床边存在 2 个安全落点时，生成 1 只围巾形态的成年 TENSORA 与 1 只普通形态的小小 EGG（EGG 没有围巾、使用普通语音）；醒来后围巾成年体会播放一次 `tensora.scarf_notice_who_are_you`（你是谁呀）。脚球完整、无 KING，16 格内已有天素罗时不会重复触发。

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
| 骑乘时按 R（可改键） | 栾栾喷射：自动锁定目标发射 3 连发栾栾弹；无目标时朝准星落点喷射 |
| 骑乘时按 V（可改键） | 骑乘 dash：独立充能/冷却，自动恢复；无充能时消耗 1 发栾栾弹药强行 dash，可撞击造成伤害 |
| 骑乘时鼠标左右键 | 不绑定骑乘技能，保持原版攻击/交互 |
| 手持最爱食物靠近欧耶蛋/未驯服天素罗 | 触发跟随并在开始被吸引时播放一次“天素罗宝宝要吃吃”（冷却 200 tick） |
| 用脚球物品右键天素罗 | 装回缺失的脚球 |
| 拴绳 / 命名牌 | 原版牵引与命名行为可用 |
| 食物右键 KING、其他交互 | 不生效 |
| 欧耶蛋受到攻击 | 只对攻击者反击：靠近后短距离扑击撞回（不主动索敌） |

#### 战斗系统

- **冲撞**：`EGG` / `TENSORA` / `KING` 均可冲撞，参考原版蜘蛛/狼的单次扑击（`LeapAtTargetGoal` 思路）：仅在着地时朝目标一次性给出弹道初速（水平初速按距离缩放、垂直初速 0.4），之后不再逐 tick 转向；最长 12 tick，命中、落地或超时即结束。命中用碰撞箱扫掠判定，造成 1.15 倍攻击伤害并击退；`TENSORA` / `KING` 对 2–6 格目标冷却 80 tick，欧耶蛋只在受击后反击攻击者（不主动索敌，冷却 80 tick）。脚球不完整时无法冲撞。
- **骑乘 dash（独立于冲撞）**：持续 8 tick、速度衰减（初速 1.845 格/tick）、总位移约 10 格；dash 期间屏幕四周显示径向速度线；独立状态与同步字段（`DASH_TICKS` / `DASH_TARGET_ID` / `DASH_DIR_X/Z`），不共用冲撞状态。充能上限 3 格、每 30 tick 自动恢复 1 格；无充能时消耗 1 发栾栾弹药强行 dash 并将充能补满（1 发栾栾≈可换算成多次 dash）。自动锁定前方怪物或野生 KING，否则沿准星水平方向；撞击任意非友方生物造成 1.15 倍攻击伤害并击退，命中即停。HUD 在栾栾弹药图标下方显示 dash 条。
- **骑乘按键边界**：R 只触发栾栾喷射、V 只触发 dash，两者不会互相降级或混用；鼠标左右键不绑定骑乘技能。骑乘时坐骑不自动索敌、不近战、不闲逛，上马会清除当前目标并停止导航。
- **栾栾喷射**：仅成年 `TENSORA` 与 `KING` 可用；弹匣 18 发，未满时每 10 tick 恢复 1 发；每次喷射 3 连发（间隔 4 tick、喷射间隔 25 tick），从身体下方（贴地下腹）以高抛抛物线砸向准星处敌人（无目标时砸准星落点），弹体带轻度锁定追踪修正（每 tick 转向 8%，最多 100 tick），不消耗栾栾实体/道具；骑乘时在跳跃条上方、玩家血量行左侧用 6 个栾栾贴图显示弹匣与恢复进度。
- **用物体攻击**：
  - 叼起附近掉落物（`carry` 动画 + `mouth_hold` 挂点显示），近战命中时附加伤害但**不消耗**叼着的物体；
  - 叼着物体面对较远目标时会将 1 个物体作为投掷物射出，投掷物命中或落地时在该位置掉落对应物品；
  - 无叼物时可在 `mobGriefing` 允许下抓起附近可破坏方块投掷（冷却 100 tick），方块投掷物同样会在命中/落地位置掉落。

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
- 一次性动作以 `TensoraOneShot` 触发，首尾有淡入淡出并按权重叠加在循环动作上；动作映射：坐下/起身 `sit_down`/`stand_up`，坐姿受击 `hurt_sit`，坐姿安抚 `soothe_sit`，蛋变体待机/移动 `idle_bn`/`idle_bo` + `move_bn`/`move_bo`，喂最爱食物 `delight`，栾栾移动叠加 `rock`。
- 近战攻击动画按叼物选择：叼着剑（`ItemTags.SWORDS`）时用 `sword_pair`，叼着斧（`ItemTags.AXES`）时用 `axe_slam`；未叼武器时 `TENSORA` 用 `swipe`，`KING` 在 `swipe` / `ram` 中随机。
- 幼年眨眼：`blink_once` / `blink_pair` 随机触发，`blink_idle` 以 12 秒为周期自动播放，相位按实体 ID 错开。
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

物种 `tensora` 使用独立声音注册、字幕与音频目录：事件前缀 `ohyeah:tensora.*`，音频位于 `assets/ohyeah/sounds/entity/tensora/`，客户端由 `TensoraClientFeedback` + `ClientSoundManager` 统一调度。

### 环境音分配

- **普通环境音**：无围巾的所有形态（栾栾、欧耶蛋/小小、天素罗、肥肥天素罗大王）共用同一个环境音事件 `ohyeah:tensora.ambient_oh_yeah`（单条音频 `ambient_oh_yeah.ogg`，由 `ClientSoundManager` 按姿态/间隔调度）。欧耶蛋与栾栾目前**没有专属环境音**，与普通成年共用成年语音。
- **围巾环境音**：仅 `hasScarf()` 的成年/大王启用（栾栾与欧耶蛋不可装配围巾），使用 `TensoraScarfAmbientCatalog` 的 51 条 `tensora.scarf_ambient_*` 语音；元数据见 `TensoraScarfSounds.AMBIENT`，音频位于 `entity/tensora/scarf/`。

### 语音气泡与字幕

- 所有通过 `ClientSoundManager` 真正播放的语音都会触发 `TensoraVoiceBubbleManager.onVoicePlayed`，在实体头顶显示具体台词；台词由 `TensoraVoiceLines` 定义并写入 `ModLangProvider`，语言键前缀 `voice.ohyeah.`。
- 气泡只绘制带阴影文字（`Font.DisplayMode.NORMAL`），无底框/描边/尾巴/方块阴影；前 65% 时间静止，后 35% 匀速上升约 0.9 格并淡出，无水平抖动。
- 距离：播放与生成气泡均限制 32 格，24 格开始淡出；每实体最多 8 条（满了替换该实体最早一条），全局缓存 64 条，每帧最多绘制 64 条。
- 持续时间由 `TensoraVoiceDuration` 读取音频真实时长，与台词阅读时间取较大值并限制在 32–700 tick；`ModSoundDefinitionsProvider` 中每个声音事件都必须有对应 `voice.ohyeah.<事件路径>` 台词。
- 环境音调度：不再使用全局环境音冷却；每条具体语音播放后独立休息 600 tick，实体首次环境音延迟 100–500 tick，16 格内局部环境音互斥，并避免最近 3 条重复。

### 动作语音

- 破壳（栾栾→欧耶蛋）：`tensora.hatch_oh_yeah`。
- 成长（欧耶蛋→天素罗）：`tensora.grow_up_food_grows`；围巾分支 `tensora.scarf_grow_up_waking_up`（正常玩法蛋不可装围巾）。
- 进食 / 发情：`tensora.eat_eat_eat`、`tensora.eat_hungry_baby` 随机；最爱食物 `tensora.eat_favorite_chips`；围巾进食 `tensora.scarf_eat_nanana_yummy`，围巾最爱食物 `tensora.scarf_eat_favorite_cake`。
- 驯服成功：`tensora.eat_favorite_chips`（普通）或 `tensora.scarf_tame_thanks_for_cake`（围巾）；驯服失败仍播 `tensora.eat_favorite_chips`。
- 被食物吸引：欧耶蛋或未驯服成年天素罗开始跟随手持最爱食物的玩家时，统一播放 `tensora.eat_eat_eat`（冷却 200 tick）。
- 受击：欧耶蛋/天素罗/大王随机 `tensora.hurt_ow_ow` / `tensora.hurt_bad_human_knock`；栾栾 `tensora.startle_sorry` / `tensora.startle_cry_sob`；围巾状态使用 9 条 `tensora.scarf_hurt_*` 随机。
- 死亡：`tensora.death_sleepy`；围巾状态 `tensora.scarf_death_bad_human_left`。
- 注意玩家：首次发现 12 格内玩家时普通 `tensora.notice_who_are_you` / `tensora.notice_lonely` 随机；围巾状态 `tensora.scarf_notice_who_are_you`。
- 繁殖成功：`tensora.breed_food_grows`；围巾状态 `tensora.scarf_breed_all_my_babies`。
- 骑乘动作：dash 启动 `tensora.dash_start`；坐下 `tensora.sit_down`；起身 `tensora.attack_end_grunt`。
- 大王战斗：获得目标 `tensora.attack_declare_curse`（AI 冲撞启动也复用此语音），近战/冲撞命中 `tensora.attack_single_shot`，结束 `tensora.attack_end_grunt`；栾栾连发 `tensora.attack_rapid_burst_shots`。
- 音频格式：内部所有 OGG 均为标准 Ogg Vorbis（避免 Minecraft 无法解码 Ogg FLAC 导致静音）。

## 文本字典与校验

- 游戏内全部文本 key（实体、物品、标签页、按键、提示、进度、字幕、语音台词）集中登记在 [`docs/TEXT_DICTIONARY.md`](TEXT_DICTIONARY.md)。
- 修改文本后先执行 `./gradlew runData` 重新生成语言与声音定义，再执行 `node tools/check-text-dictionary.mjs` 校验中英对齐、字典覆盖、译文一致及代码/资源引用登记。
