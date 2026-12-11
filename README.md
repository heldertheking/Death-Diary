# Death Diary

**Every death tells a story. Death Diary writes it down.**

Death Diary is a client-side mod for **NeoForge** and **Fabric** that keeps an illustrated journal of every time you die. Each entry records *how* you died, *where*, *when*, and exactly what you were carrying and wearing, so you can always find your way back to your gear.

| Loader   | Minecraft | Loader version        | Requires                  |
|----------|-----------|-----------------------|---------------------------|
| NeoForge | 26.3      | NeoForge 26.3.0.119+  | -                         |
| Fabric   | 26.3      | Fabric Loader 0.19.5+ | Fabric API (0.160.6+26.3) |

Both loaders ship the same features and the same save format, so a diary written with one loader can be read by the other.

![Tombstones overview](docs/modrinth/overview_tombstones.png)

## Features

- **Illustrated death journal:** every death gets a tombstone card. The icon reflects the cause of death, with 25+ designs, many animated.
- **3D player preview:** see your character as they were at death: skin, pose, facing direction, held items and armor.
- **Full inventory snapshots:** item counts, slots and components (enchantments, custom names, ...).
- **Coordinates and dimension:** click the coordinates to get a teleport command.
- **Timestamps and death messages:** the original death message is kept and re-rendered in your language.

## Installation

1. Install [NeoForge](https://neoforged.net) **or** [Fabric Loader](https://fabricmc.net/use/) for Minecraft 26.3.
2. On Fabric, also install [Fabric API](https://modrinth.com/mod/fabric-api).
3. Download the jar for your loader and drop it into your `mods` folder:
   - `deathdiary-neoforge-<mc_version>-<mod_version>.jar`
   - `deathdiary-fabric-<mc_version>-<mod_version>.jar`

Releases are published on [Modrinth](https://modrinth.com/mod/death-diary) and as [GitHub releases](https://github.com/heldertheking/Death-Diary/releases).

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

- **NeoForge** and **Fabric** on Minecraft 26.3.
- Client-side only: not needed on the server, works in singleplayer and multiplayer.
- Never changes gameplay, drops or death mechanics. It only observes and records.

## Where is my data?

The location is the same on both loaders.

- Singleplayer: `<world folder>/data/deathdiary/entries.json`
- Multiplayer: `<game dir>/deathdiary/<server>-<hash>.json`

## Customizing tombstones

Tombstone icons are chosen from the death message translation key via `assets/deathdiary/tombstone/mappings.json`. You can add or override mappings and sprites with a resource pack, no code needed, on both loaders. See the wiki:

- [How it works](https://github.com/heldertheking/Death-Diary/wiki/How-It-Works)
- [Death message mapping](https://github.com/heldertheking/Death-Diary/wiki/Death-Message-Mapping)
- [Adding tombstones](https://github.com/heldertheking/Death-Diary/wiki/Adding-Tombstones)
- [Resource packs and modpacks](https://github.com/heldertheking/Death-Diary/wiki/Resource-Packs-and-Modpacks)

## Project layout

The project is a multi-loader Gradle build:

| Module     | Contents                                                                 |
|------------|--------------------------------------------------------------------------|
| `common`   | All shared code: screens, widgets, recorders, diary store, mixins, assets |
| `neoforge` | NeoForge entrypoint, event wiring and `neoforge.mods.toml`                |
| `fabric`   | Fabric entrypoint, event wiring and `fabric.mod.json`                     |

## Building

```
./gradlew build
```

Both loaders are built. The jars are written to `neoforge/build/libs` and `fabric/build/libs`. Use `./gradlew :neoforge:runClient` or `./gradlew :fabric:runClient` to start a development client for the loader you want.

### Releases

Pushing a tag `vX.X.X`, `vX.X.X-BETA.Y` or `vX.X.X-ALPHA.Y` on `master` builds both loaders and publishes a GitHub release. Jars are named `<modid>-<loader>-<mc_version>-<mod_version>-<prerelease>.<build>.jar`, for example `deathdiary-fabric-26.3-0.1.0-BETA.1.jar`. Tags on any other branch are rejected.

## Feedback

Found a bug or have an idea for a new tombstone? [Open an issue](https://github.com/heldertheking/Death-Diary/issues) and mention which loader you use.

## License

[PolyForm Noncommercial 1.0.0](https://polyformproject.org/licenses/noncommercial/1.0.0). The source is available, but commercial use is not permitted. See [LICENSE](LICENSE).

## Credits

AI generation was partially used to create the animated tombstone variants. The original tombstones were made by hand, using AI generation as inspiration.
