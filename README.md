<div align="center">

<img src="src/main/resources/runelink.png" width="112" alt="RuneLink icon: a glowing violet eye carved in dark stone">

# RuneLink

**Draw the circuit. Cast the factory.**

![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-3c8527)
![NeoForge 21.1.268+](https://img.shields.io/badge/NeoForge-21.1.268%2B-d7742f)
![Java 21](https://img.shields.io/badge/Java-21-437291)
![Status: prototype](https://img.shields.io/badge/status-prototype-c48cff)

**English** · [Português](README.pt-BR.md)

[Install](#install) · [Your first circle](#your-first-circle) · [Next steps](#next-steps)

<img src="docs/images/smelting.jpg" alt="A glowing chalk circle on the floor with three rune stones; below the crosshair, the Flame Rune says it is smelting raw iron into an iron ingot">

</div>

<br>

RuneLink is a mod about automating your base by drawing. Chalk lines connect rune stones on the floor, and a closed circle is a program: it runs on its own, in cycles, while the runes light up in turn.

This is the first prototype. It has the chalk, three runes and one thing to do with them: a circle that smelts ore from one chest into another.

## Features

- **Drawing is programming:** the blocks on the floor are the whole program, with no configuration screen.
- **Runes that explain themselves:** look at one to read what it is doing or why it stopped.
- **Nothing gets lost:** items only move at the moment of delivery, so breaking the circle or closing the game halfway is safe.
- **Works with other mods:** any block that stores items works as a chest, and any furnace recipe can be smelted.
- **English and Portuguese:** the mod follows the language you chose in Minecraft.

## Install

You need Minecraft 1.21.1 with [NeoForge](https://neoforged.net) 21.1.268 or newer in the 21.1 line.

There is no published version yet. To try it, build it from this repository with [JDK 21](https://adoptium.net/temurin/releases/?version=21):

```powershell
.\gradlew build
```

Then put the `.jar` from `build/libs` in the `mods` folder of your game or modpack. On Linux and macOS, use `./gradlew`.

## Your first circle

1. Use the **Runic Chalk** on the floor to draw a closed ring of any shape, with at least one free block inside.
2. Place an **Eye Rune**, a **Flame Rune** and a **Wind Rune** on the line, in this order, **clockwise as seen from above**.
3. Put a chest with ore beside the Eye, on a side without a line, and an empty chest beside the Wind.
4. Look at a rune to check the order: *Closed circle: Eye → Flame → Wind*.
5. Right-click any rune to start. Do it again to stop.

### The runes

| Rune | What it does |
|---|---|
| **Eye** | Looks into the chest beside it. The program starts here |
| **Flame** | Smelts the first item that has a furnace recipe, in the time a furnace takes |
| **Wind** | Carries the item to the chest beside it |

Without a Flame, the circle just moves items from one chest to the other.

### Rules of the drawing

- Each point of the circle connects to exactly two others, on the same level. Lines side by side connect to each other.
- The limits are 128 blocks of line and runes, and 16 runes, per circle.
- Each Eye and each Wind needs exactly one chest beside it.
- If a line breaks, the circle stops, says where, and continues on its own once repaired. Only breaking the rune you started it from turns it off.

### Recipes

All of them are shapeless.

| Item | Ingredients |
|---|---|
| Runic Chalk (64 uses) | Bone Meal, Clay Ball, Lapis Lazuli |
| Eye Rune | Smooth Stone Slab, Lapis Lazuli, Spider Eye |
| Flame Rune | Smooth Stone Slab, Lapis Lazuli, Furnace |
| Wind Rune | Smooth Stone Slab, Lapis Lazuli, Feather |

Everything is also in the creative inventory, in the RuneLink tab.

## Next steps

None of this exists yet:

- **Mana:** sources, flow and leaks in the lines, and spells that go funny when overloaded. Until then, the Flame costs nothing to run.
- **More runes:** Moon, Scale, Fork, Gate, Echo, Hand, Memory Stone, Root and Star.
- **Grimoire:** copy and paste drawings.
- **Rune book:** a tutorial inside the game.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md).

## License

RuneLink is available under the [MIT License](LICENSE). The project started from the NeoForge MDK, also under MIT: see [`TEMPLATE_LICENSE.txt`](TEMPLATE_LICENSE.txt).

RuneLink is not an official Minecraft product and is not affiliated with Mojang or Microsoft.
