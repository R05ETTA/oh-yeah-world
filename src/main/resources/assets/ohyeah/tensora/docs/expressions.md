# 表情切换

[首页](../README.md) · [骨骼](bones.md) · [动作](animations.md) · [离线图鉴](../index.html)

![上排为成年七表情，下排为幼年六表情](../previews/expressions.png)

在图鉴中点表情名称即可切换。Blockbench 中先关闭旧表情及其共用组，再按表格打开目标组。父组与子元素都要可见。脸部衬底、刘海和鬓发保持原状。

## 成年和强壮

| 表情 | 开启的组 |
|---|---|
| 微笑 | `expr_smile` |
| 开心 | `expr_joy` |
| 大哭 | `expr_cry` |
| 不满 | `anger_common` ＋ `expr_annoyed` |
| 生气 | `anger_common` ＋ `expr_angry` |
| 委屈 | `sad_common` ＋ `expr_pout` |
| 快哭了 | `sad_common` ＋ `expr_near_cry` |

如果生气时只剩嘴和眉心，检查 `anger_common`。切回微笑时，两个共用组均需关闭。游戏中的短暂闭嘴帧使用开心眼与微笑嘴线的组合，属于运行时控制。

## 幼年与活卵

| 代号 | 表情 | 开启的组 | 眨眼 | 活卵 |
|---|---|---|---|---|
| CD | 默认 | `expr_cd_default` | 支持 | 默认 |
| CK | 开心 | `expr_ck_joy` | 跳过 | — |
| CM | 委屈 | `expr_cm_pout` | 支持 | 轻伤后 10 刻 |
| CN | 快哭了 | `expr_cn_near_cry` | 支持 | — |
| CO | 含泪 | `expr_cn_near_cry` ＋ `expr_co_tears` | 支持 | — |
| CF | 大哭 | `expr_cf_cry` | 跳过 | 生命值 ≤ 2 |

CO 只提供泪珠，眼睛和嘴来自 CN。切回其他表情时要把两组一起关闭。卵的大哭优先级高于短暂委屈。游戏按状态选择表情，工程中保留的是可自由切换的几何组合。
