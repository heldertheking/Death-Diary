# Death Diary

**Every death tells a story. Death Diary writes it down.**

Death Diary is a client-side NeoForge mod that keeps an illustrated journal of every time you die. Each entry records *how* you died, *where*, *when*, and exactly what you were carrying and wearing, so you can always find your way back to your gear.

![Tombstones overview](docs/modrinth/overview_tombstones.png)

## Features

- **Illustrated death journal:** every death gets a tombstone card. The icon reflects the cause of death, with 25+ designs, many animated.
- **3D player preview:** see your character as they were at death: skin, pose, facing direction, held items and armor.
- **Full inventory snapshots:** item counts, slots and components (enchantments, custom names, ...).
- **Coordinates and dimension:** click the coordinates to get a teleport command.
- **Timestamps and death messages:** the original death message is kept and re-rendered in your language.

## Usage

1. Play as normal. Deaths are recorded automatically.
2. Open the **Statistics** screen and click the **Death Diary** button next to the bottom row of buttons, or use the keys below.
3. Browse the tombstones and select one for details.

| Key  | Action                              |
|------|-------------------------------------|
| `F7` | Open the diary                      |
| `F8` | Open the details of your last death |

Both can be rebound under *Controls > Death Diary*.

## Compatibility

- NeoForge, Minecraft 26.3 (NeoForge 26.3.0.119)
- Client-side only: not needed on the server, works in singleplayer and multiplayer.
- Never changes gameplay, drops or death mechanics. It only observes and records.

## Where is my data?

- Singleplayer: `<world folder>/deathdiary.json`
- Multiplayer: `<game dir>/deathdiary/<server>-<hash>.json`

## Customizing tombstones

Tombstone icons are chosen from the death message translation key via `assets/deathdiary/tombstone/mappings.json`. You can add or override mappings and sprites with a resource pack, no code needed. See the wiki:

- [How it works](https://github.com/heldertheking/Death-Diary/wiki/How-It-Works)
- [Death message mapping](https://github.com/heldertheking/Death-Diary/wiki/Death-Message-Mapping)
- [Adding tombstones](https://github.com/heldertheking/Death-Diary/wiki/Adding-Tombstones)
- [Resource packs and modpacks](https://github.com/heldertheking/Death-Diary/wiki/Resource-Packs-and-Modpacks)

## Building

```
./gradlew build
```

The jar is written to `neoforge/build/libs` / `fabric/build/libs`. Use `./gradlew :neoforge:runClient` (or `:fabric:runClient`) to start a development client.

## Feedback

Found a bug or have an idea for a new tombstone? [Open an issue](https://github.com/heldertheking/Death-Diary/issues).

## License

Custom Non-Commercial. See [LICENSE](LICENSE).

## Credits

AI generation was partially used to create the animated tombstone variants. The original tombstones were made by hand, using AI generation as inspiration.
