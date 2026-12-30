# Tensora Models

[中文](README.md) · [Offline viewer](index.html) · [Credits](CREDITS.md) · [License](LICENSE) · [Monetized videos](VIDEO-PERMISSION.md)

![Four Tensora models at relative scale](previews/family.png)

Editable Blockbench models used in [TensoraPlushies 1.0.3 on CurseForge](https://www.curseforge.com/minecraft/mc-mods/tensoraplushies/files/10710627). Only the JAR filename changed for publication. The internal build version remains [1.0.2-rc.2](docs/rendering.md). The model collection uses its own version number, **v1.0.1**.

**You may monetize videos featuring the models.** Gameplay, tutorials, animations and similar videos may earn ad revenue, creator rewards and tips. See the [video permission and sample credit](VIDEO-PERMISSION.md).

**Do not sell the models or adaptations.** This includes paid downloads and paid membership perks. For noncommercial reuse under [CC BY-NC-SA 4.0](LICENSE), credit Infnunu, retain the license information and source link where supplied, and identify changes. Share adaptations under the same or a compatible license. Other commercial uses require separate permission.

## Open the collection

Download and extract the whole repository, then open [index.html](index.html) locally in a WebGL-enabled browser. The viewer works offline. Drag to orbit, scroll to zoom and double-click to reset. The top-right button toggles the four models at their relative sizes. The interface and detailed technical guides are in Chinese.

| Editable project | Elements | Expressions | Clips |
|---|---|---:|---:|
| [Adult](models/adult/Tensora_Adult.bbmodel) | 959 cubes | 7 | 11 |
| [Strong](models/strong/Tensora_Strong.bbmodel) | 959 cubes | 7 | 14 |
| [Baby](models/baby/Tensora_Baby.bbmodel) | 796 cubes | 6 | 19 |
| [Egg](models/egg/Tensora_Egg.bbmodel) | 661 cubes and a mesh | 3 | 2 |

All four projects include embedded textures and were checked with Blockbench 5.2.4. The egg uses Generic Model. The other three use Modded Entity. Open the [static lineup](previews/Tensora_Lineup.bbmodel) for size comparisons. The standalone strong rig uses the same units as the adult. Apply a uniform scale of 1.5 once when placing the strong variant in a scene.

![Adult and baby expressions](previews/expressions.png)

## Working with the rigs

- Use the [expression table](docs/expressions.md) to toggle complete groups. The baby's watery eyes combine CN with the CO tear overlay.
- For a scarf, show `scarf` and `lock_draped` and hide `ends_free_left` and `ends_free_right`. The empty `mouth_hold` bone is the item socket. See the [bone map](docs/bones.md).
- In Animate mode, search for a [clip suffix](docs/animations.md). The preview plays the rig tracks. Gameplay triggers, held items and sound are handled in the mod.
- The [shell mesh](models/egg/parts/Tensora_Shell.bbmodel) is available separately. Its amber rim lighting is view-dependent in the game.
- The [rendering guide](docs/rendering.md) follows the asset pipeline through pose blending, fixed transforms, E2 lighting and distance culling. [RC2 data](runtime/rc2/) is a frozen snapshot in the mod's own format. It requires the corresponding renderer.
- To refresh the viewer after editing, sync each embedded PNG with its copy in the adjacent `textures` directory. Run `python tools/prepare.py` from the repository root with Python 3.9 or later. This leaves the RC2 data untouched.
