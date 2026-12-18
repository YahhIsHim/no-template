# NoTemplateNetherite (Paper 26.2)

Upgrade diamond gear to netherite with only a netherite ingot. No upgrade template needed.

- Diamond item in the base slot + netherite ingot in the addition slot, template slot left empty -> netherite item.
- Enchantments, durability, name and armor trim carry over, same as the vanilla upgrade.
- Using the netherite upgrade template still works exactly as normal.
- Armor trimming is untouched. Trims are a different recipe type, and the new recipes only match an empty template slot.

The plugin copies every vanilla netherite upgrade recipe the server has at startup, so any new diamond-to-netherite
upgrade in the game is covered automatically.

## Build

Needs JDK 25 and Gradle (or run `gradle wrapper` once to generate the wrapper).

    gradle build

The jar is at `build/libs/NoTemplateNetherite-1.0.0.jar`. Drop it in your server's `plugins` folder.
