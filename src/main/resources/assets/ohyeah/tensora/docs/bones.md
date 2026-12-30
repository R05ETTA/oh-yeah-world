# 骨骼、配饰与挂点

[首页](../README.md) · [表情](expressions.md) · [动作](animations.md) · [渲染](rendering.md)

工程在 Blockbench 5.2.4 中检查。用「文件 → 打开模型」打开 `models` 中的主工程。贴图已内嵌，可以只复制一个工程。旁边的 `textures` 是方便外部绘制的 PNG 副本，修改后需要手动替换对应的内嵌贴图。

## 成年与强壮

两份工程均用 Modded Entity，64 个命名组，959 个方块。默认显示微笑和双脚，不戴配饰。以下为常用节点，完整层级见工程大纲。

| 节点 | 用途 |
|---|---|
| `all` | 整体根节点，翻倒、移动时保留 |
| `non_foot` | 脚球以上的身体 |
| `head`、`face`、`chin` | 头罩、脸部衬底和下颌 |
| `hair`、`hair_left`、`hair_right` | 刘海与两侧发片 |
| `belly` | 腹部外壳 |
| `foot`、`left_foot`、`right_foot` | 双脚总开关与两个独立脚球 |
| `mouth_hold` | 无几何的叼物挂点，位于 `all → non_foot → head` 下 |
| `cat_ears` | 猫耳总开关 |
| `scarf`、`scarf_tail`、`scarf_hem` | 围巾总开关、垂尾和下摆 |

### 试戴配饰

在大纲中操作组的眼睛按钮。切换时要连同组内元素一起显示或隐藏。

1. 猫耳只需要开关 `cat_ears`。
2. 戴围巾时开启 `scarf` 和 `lock_draped`，关闭 `ends_free_left` 与 `ends_free_right`。取下围巾时反向操作。这能避免额外一对发尾穿过围巾。
3. 演示无脚球受击时隐藏 `foot`，播放 `rock_40`。某些姿势的贴地高度由游戏运行时补偿。
4. 将自制物品连接到 `mouth_hold` 后，再校正握点和方向。这里没有附带游戏物品模型。

强壮版采用红眼与局部眼部几何。编辑单位和普通成年版相同，以便共用动作。目标引擎按 1.5 倍显示，勿在导出和载入两个步骤重复缩放。如需在 Blockbench 中直观看尺寸，打开[静态同框工程](../previews/Tensora_Lineup.bbmodel)。

## 幼年

Modded Entity，63 个命名组、796 个方块。采用 256 × 256 的逻辑 UV 和 512 × 512 的内嵌图集。贴图有大量透明区域。开启不透明材质、填满透明像素或统一翻转镜像 UV 都会改变外形。

| 节点 | 用途 |
|---|---|
| `baby_f` | 整体根节点 |
| `coat`、`dome`、`belly` | 身体动作与上下外壳 |
| `face`、`features` | 面部与表情 |
| `fringe`、`part_l`、`part_r` | 刘海和两侧分发 |
| `bob_l`、`bob_r` | 短鬓发 |
| `pad_l`、`pad_r` | 两个脚球，无脚姿态要同时隐藏 |
| 含 `_blink_` 的组 | 睫毛、上眼睑、下眼睑，保留原枢轴与倾角 |

## 卵

[Tensora_Egg.bbmodel](../models/egg/Tensora_Egg.bbmodel) 为 Generic Model，可以同时编辑网格壳和方块幼崽。大纲中的 `honey_shell` 是外壳。隐藏它即可修改内部幼崽。壳上使用半透明纯色示意，游戏会根据角度生成高光。

只需要网格时使用 [Tensora_Shell.bbmodel](../models/egg/parts/Tensora_Shell.bbmodel)。这是无材质的原始几何，保持 546 个顶点和 576 个面。内部幼崽的图集与 Baby 相同，但两者是独立文件。
