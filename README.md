# Animal Gear Stands

Display wolf armor, horse armor, and saddles on placeable wooden stands.

## Features

- **Wolf Armor Stand** holds wolf armor and displays its dye and wear.
- **Horse Armor Stand** holds horse armor, including dyed leather horse armor.
- **Saddle Stand** holds one saddle.

## How it works

Place a stand, then right-click it with matching equipment to display or swap one item. Right-click with an empty main hand to take the display item. If your off-hand holds compatible gear, it can supply the item instead. In Survival, breaking the stand drops the stand and its contents. Creative players keep the held item when mounting a copy.

Breaking a stand in Creative drops only its contents. Explosions release the display item and apply the usual explosion loot rules to the stand. Destruction drops follow the `minecraft:block_drops` game rule.

The Horse Armor Stand has a two-block-long stone base. Leave room behind the placement block and use the front block to interact with the stand.

Each shaped recipe makes one stand. Use any planks for `P`, sticks for `S`, and a smooth stone slab for `A`. A dot marks an empty slot.

| Stand | Top | Middle | Bottom |
| --- | --- | --- | --- |
| Wolf Armor Stand | `.S.` | `PPP` | `.A.` |
| Horse Armor Stand | `S.S` | `PPP` | `.A.` |
| Saddle Stand | `PPP` | `S.S` | `...` |

## Requirements

| Component | Required version |
| --- | --- |
| Minecraft Java Edition | 26.1–26.1.2 |
| Java | 25 |
| NeoForge | 26.1.0.1-beta for Minecraft 26.1, 26.1.1.0-beta for 26.1.1, or 26.1.2.0-beta for 26.1.2 (or a newer build for the same Minecraft version) |
| Forge | 62.0.0 or newer for Minecraft 26.1, 63.0.0 or newer for 26.1.1, or 64.0.0 or newer for 26.1.2 |
| Fabric | Fabric Loader 0.18.4 or newer and Fabric API 0.144.0+26.1 or newer for the selected Minecraft version |

Choose the `animalgearstands-<loader>-26.1-26.1.2-1.0.0.jar` for your loader.

## Client and server

Install Animal Gear Stands on the client and the server. It also works in singleplayer.

## Configuration

There are no configuration options.

## Saved data

Each stand saves the complete displayed item with the world, including its custom name, dye, enchantments, trim, and durability.

When upgrading a world from Minecraft 1.21.1 or 1.21.11, install the 26.1–26.1.2 version of Animal Gear Stands before opening it. If a stand holds armor from Wolf Gear Expanded, install its version for 26.1–26.1.2 as well.

## Compatibility

The stands work with vanilla equipment. With Wolf Gear Expanded installed for Minecraft 26.1–26.1.2, the Wolf Armor Stand also accepts its copper, chainmail, iron, golden, diamond, and netherite wolf armor. The display shows the tier's texture and its applicable trim, glint, and wear.

## Building

Run `./gradlew build` or `.\gradlew.bat build` with JDK 25. Find the loader jars in `neoforge/build/libs`, `forge/build/libs`, and `fabric/build/libs`.

## License

[All Rights Reserved](LICENSE)
