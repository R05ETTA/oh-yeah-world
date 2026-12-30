# 天素罗模型库 · Tensora Models

[English](README_EN.md) · [模型图鉴](index.html) · [模组渲染说明](docs/rendering.md) · [更新记录](CHANGELOG.md) · [署名与许可](CREDITS.md) · [视频创作](VIDEO-PERMISSION.md)

![强壮、成年、幼年和活卵的同框预览](previews/family.png)

这里收录 [TensoraPlushies 1.0.3（CurseForge）](https://www.curseforge.com/minecraft/mc-mods/tensoraplushies/files/10710627) 使用的四款天素罗，包含可编辑的 Blockbench 工程、PNG 图集、表情组和动作关键帧。模型库独立编号，当前为 **v1.0.1**。模组发布时仅更改了文件名，包内版本仍为 [1.0.2-rc.2](docs/rendering.md)。

**可以用模型制作有收益的视频。** 实况、教程、动画等成片可获得平台广告分成、创作激励和观众打赏。请按[视频创作收益许可](VIDEO-PERMISSION.md)署名。

**模型和改模禁止出售。** 欢迎非商业学习、改模、移植和分享。不得收费下载或将模型作为付费福利分发。分享素材时请署名、注明修改并遵守[相同方式共享等许可条件](CREDITS.md)。

## 先看效果

下载整个仓库，解压后双击根目录的 [index.html](index.html)。图鉴使用本地数据，可离线运行。拖动旋转，滚轮缩放，双击复位。点击「同框看比例」后，仍可分别切换各只的表情和动作。GitHub 的文件页面只展示 HTML 源码。

只想看静态比例时，可以直接打开 [Tensora_Lineup.bbmodel](previews/Tensora_Lineup.bbmodel)。这份工程把四款放在同一地面上，保留可见几何和原色图集。要改表情或动作，请用下面的单体工程。

## 选一份工程

| 主工程 | 结构 | 表情 | 动作 | 贴图 |
|---|---|---:|---:|---|
| [成年](models/adult/Tensora_Adult.bbmodel) | 959 方块 · 64 组 | 7 | 11 | [128 × 128](models/adult/textures/Tensora_Adult.png) |
| [强壮](models/strong/Tensora_Strong.bbmodel) | 959 方块 · 64 组 | 7 | 14 | [128 × 128](models/strong/textures/Tensora_Strong.png) |
| [幼年](models/baby/Tensora_Baby.bbmodel) | 796 方块 · 63 组 | 6 | 19 | [512 × 512](models/baby/textures/Tensora_Baby.png) |
| [活卵](models/egg/Tensora_Egg.bbmodel) | 661 方块 ＋ 1 个网格壳 · 46 组 | 3 | 2 | [核心与壳](models/egg/textures/) |

- **编辑。** 在 Blockbench 中打开单体工程即可，贴图已内嵌。测试版本为 5.2.4。成年、强壮和幼年使用 Modded Entity，活卵和同框工程使用 Generic Model。
- **形态。** 成年和强壮使用同一套骨架单位，强壮版在同框与游戏中放大到 1.5 倍。卵提供[独立网格壳](models/egg/parts/Tensora_Shell.bbmodel)。
- **表情。** 有些表情需要组合两个组。比如幼年含泪需要同时打开 CN 和 CO。大纲操作见[表情切换表](docs/expressions.md)。
- **动作。** 进入动画模式，按[动作名称表](docs/animations.md)选择。动画数量包括共用片段。物品、发声、状态触发和攻击判定由游戏处理。
- **配饰。** 开启围巾时要同步切换发尾，具体见[骨骼与挂点](docs/bones.md)。

![成年七表情与幼年六表情](previews/expressions.png)

## 移植与维护

[从 Blockbench 到游戏画面](docs/rendering.md) 解释七份制作工程如何打包、姿态与坐标换算、固定旋转预烘焙、E2 阴影、LOD 和透明卵壳。[runtime/rc2](runtime/rc2/) 是实际打包的渲染资源快照，供对照数据格式。这里没有游戏的安装包或完整模组源码。

图鉴按全精度工程演示单段动作，使用近似光照。编辑工程后，保持外置 PNG 与工程内嵌贴图一致，在仓库根目录运行 `python tools/prepare.py` 可更新 `viewer/data.js`。脚本仅用 Python 3.9 及以上版本的标准库，固定的 RC2 快照会保持原样。详情见[维护说明](docs/maintenance.md)。

## 授权

由 **Infnunu** 按 [CC BY-NC-SA 4.0](LICENSE) 共享，另授予[视频创作收益许可](VIDEO-PERMISSION.md)。其他商业用途须另获许可。详见[署名示例与适用范围](CREDITS.md)。
