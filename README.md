# Animal Gear Stands

Show off your wolf armor, horse armor and saddles on wooden stands, looking just as they do on the animals.

Available for NeoForge, Forge and Fabric.

## Features

- **Wolf Armor Stand.** A wooden wolf on a smooth stone base. It holds one wolf armor.
- **Horse Armor Stand.** A full-size wooden horse on a two-block smooth stone base. It holds one horse armor: leather, copper, iron, golden, diamond or netherite.
- **Saddle Stand.** A wooden rack that holds one saddle.
- **Looks like the real thing.** Gear on a stand looks the same as on a live wolf or horse. Dyed wolf armor and dyed leather horse armor keep their color, and damaged wolf armor shows its cracks. With Wolf Gear Expanded, trims and the enchantment glint show on wolf armor too.
- **Complete items.** A stand keeps the whole item, with its name, dye, enchantments, trim and durability, and gives it back unchanged.
- **Wolf Gear Expanded tiers.** With Wolf Gear Expanded installed, the Wolf Armor Stand also holds its copper, chainmail, iron, gold, diamond and netherite wolf armor.
- **Simple recipes.** Each stand is crafted from planks and sticks, and the two armor stands also take a smooth stone slab.

## How it works

- **Putting gear on.** Right-click a stand with matching gear. The stand takes one item from your hand, even from a stack. In Creative, the stand gets a copy and the item stays in your hand.
- **Swapping.** Right-click an occupied stand with matching gear to swap. The old item goes into the hand you used if that hand is now empty, otherwise into your inventory. If your inventory is full, it drops next to you.
- **Taking gear off.** Right-click an occupied stand with an empty main hand. The item goes into your main hand.
- **Off-hand.** If your main hand is empty and your off-hand holds matching gear, the off-hand gear goes on the stand, or swaps with the item on it. To take gear off with an empty main hand, the off-hand must not hold matching gear.
- **Sneaking.** As with other blocks, sneaking while you hold an item uses the item instead of the stand.
- **Wrong items.** A stand does not take items it does not accept, and the item on it stays where it is.
- **Breaking a stand.** In Survival, a broken stand drops itself and the item on it. In Creative, it drops only the item on it, like other blocks.
- **Explosions.** An explosion always drops the item on the stand. The stand itself drops by the usual explosion rules, like other blocks.
- **`minecraft:block_drops`.** With the `minecraft:block_drops` game rule off, a broken stand drops nothing, and the item on it is lost.
- **Pistons.** Pistons cannot push or break a stand.
- **Horse Armor Stand base.** Only the front block holds the stand, but its base reaches one block further back. Place it with a free block behind it and keep that space free. Right-click the front part to use it.

## Recipes

Each recipe makes one stand. Any kind of planks works.

- **Wolf Armor Stand.** A stick in the middle of the top row, three planks across the middle row, and a smooth stone slab in the middle of the bottom row.
- **Horse Armor Stand.** A stick in each top corner, three planks across the middle row, and a smooth stone slab in the middle of the bottom row.
- **Saddle Stand.** Three planks across one row, and a stick under each end plank. The middle slot under the planks stays empty.

## Requirements

| | NeoForge | Forge | Fabric |
|---|---|---|---|
| Minecraft | 26.3 | 26.3 | 26.3 |
| Java | 25 | 25 | 25 |
| Loader | NeoForge 26.3.0.0-beta or newer | Forge 66.0.2 or newer | Fabric Loader 0.19.3 or newer |
| Other | | | Fabric API 0.160.5 or newer |
| Jar | `animalgearstands-neoforge-26.3-<version>.jar` | `animalgearstands-forge-26.3-<version>.jar` | `animalgearstands-fabric-26.3-<version>.jar` |

On Minecraft 26.3, NeoForge and Forge are separate loaders that do not run each other's mods, so each has its own jar. Pick the jar that matches your loader.

To upgrade a world from Minecraft 1.21.1, 1.21.11, 26.1 to 26.1.2 or 26.2, install the 26.3 version of Animal Gear Stands before you open it. If a stand holds armor from Wolf Gear Expanded, install the 26.3 version of that mod too.

### Client and server

The mod adds new blocks, so it must be installed on both the server and every client. Clients without the mod cannot join a server that has it.

In singleplayer, install it in your own game.

## Saved data

Each stand saves the complete item on it with the world, including its custom name, dye, enchantments, trim and durability.

## Removing the mod

The world still opens, but the stands are gone: the game removes them and leaves empty space. The gear on them is lost with them. Stand items in inventories and containers disappear too. Take your gear off the stands before you remove the mod.

On Fabric, a singleplayer world first shows a "Missing content detected!" screen that lists the stands. Choose "Create Backup and Load" or "I Know What I'm Doing!" to open the world.

## Compatibility

- **Vanilla equipment.** The Wolf Armor Stand holds vanilla wolf armor, the Horse Armor Stand holds all vanilla horse armor, and the Saddle Stand holds the vanilla saddle. Nautilus armor does not fit.
- **Wolf Gear Expanded.** With Wolf Gear Expanded for Minecraft 26.3, the Wolf Armor Stand also holds its six wolf armor tiers. Each one shows its own texture, its trim with the colors Wolf Gear Expanded uses on the wolf, the enchantment glint and its cracks.
- **Horse armor from other mods.** The Horse Armor Stand holds horse armor from other mods if the game lets horses wear it as body armor, and shows it with its own texture.
- **Other modded gear.** Wolf armor from mods other than Wolf Gear Expanded, and saddles from other mods, do not fit on the stands.

## Building from source

```
./gradlew build
```

Building needs JDK 25. The jars are written to `neoforge/build/libs/`, `forge/build/libs/` and `fabric/build/libs/`.

## License

All Rights Reserved. See [LICENSE](LICENSE).
