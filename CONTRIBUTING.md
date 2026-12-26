# Contributing to RuneLink

Thank you for helping! Issues and pull requests are welcome in English or Portuguese.

## Report a bug or suggest an idea

[Open an issue](https://github.com/Rdinda/RuneLink/issues/new/choose) and pick a template. For bigger changes, open an issue before writing code, so we can agree on the idea first.

## What fits the project

In RuneLink, the drawing on the floor is the program. These rules do not change:

- The blocks in the world are the only source: no hidden configuration.
- A rune that stops says why, to anyone looking at it.
- Interrupting a circle at any point never loses or duplicates items.
- Circles run in spaced cycles and are only read again when the drawing changes.

## Set up the project

You need Git and [JDK 21](https://adoptium.net/temurin/releases/?version=21). On Windows, use `.\gradlew` instead of `./gradlew`.

| Command | What it does |
|---|---|
| `./gradlew build` | Builds the mod and runs the unit tests. The `.jar` goes to `build/libs` |
| `./gradlew runGameTestServer` | Runs the tests inside the game, without opening a window |
| `./gradlew runClient` | Opens the game with the mod |

The first run downloads Minecraft and NeoForge, so it takes longer.

## Where things are

| Folder | Contents |
|---|---|
| `src/main/java/dev/runelink/circle` | Reading a drawing: closed circle, order and faults |
| `src/main/java/dev/runelink/block` | Chalk, lines, rune stones and the running program |
| `src/main/java/dev/runelink/rune` | What each rune does |
| `src/main/java/dev/runelink/client` | The report below the crosshair |
| `src/main/java/dev/runelink/gametest` | Tests that run inside the game |
| `src/test` | Unit tests |
| `docs/superpowers` | Design and plans, in Portuguese |

## Send a pull request

1. Fork the repository and create a branch from `main`.
2. Keep each pull request about one thing.
3. Add or update tests when behavior changes. Tests that need a world go in `gametest`.
4. Run `./gradlew build runGameTestServer`.
5. Update every text in both languages: `en_us.json` and `pt_br.json`, and `README.md` and `README.pt-BR.md`.
6. Add screenshots when something changes on the screen. Textures must be your own work.

Leave `mod_version` as it is: the release workflow updates it.

GitHub builds every pull request. If it is your first one, the build waits for a maintainer to allow it. A maintainer reviews and merges.

By contributing, you agree that your work is available under the [MIT License](LICENSE).
