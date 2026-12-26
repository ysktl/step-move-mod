# Step Move Mod

A Fabric mod for Minecraft **26.2 and later** that adds quick movement tricks.

| Feature | How |
| --- | --- |
| **Step** | Double-tap a movement key (forward / left / back / right) to dash in that direction. Uses your key bindings, so it works on any keyboard layout. |
| **Book teleport** | Right-click with a book to teleport up to 100 blocks toward where you look. You hover where you land, never inside a block. |
| **Hover** | Sneak in mid-air to stop and float in place. Move one block sideways to drop. |

| Step | Book teleport | Hover |
| --- | --- | --- |
| ![Double-tapping movement keys dashes forward, sideways and back](docs/step.gif) | ![Right-clicking a book teleports along the floor, then high into the sky](docs/teleport.gif) | ![Sneaking after walking off a ledge stops the fall; moving sideways drops](docs/hover.gif) |

Holding a movement key never steps: only a real release and press counts as a tap, even at low frame rates.

Step runs on the client. Book teleport and hover run on the server, so on a multiplayer server they need the mod installed there too.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) 0.20.1 or later and [Fabric API](https://modrinth.com/mod/fabric-api).
2. Download the jar for your Minecraft version from the [latest release](https://github.com/ysktl/step-move-mod/releases/latest):

   | Minecraft | Jar |
   | --- | --- |
   | 26.4.x | `step-move-mod-<version>+26.4.1.jar` |
   | 26.3.x | `step-move-mod-<version>+26.3.jar` |
   | 26.2.x | `step-move-mod-<version>+26.2.jar` |

3. Put the jar in your `mods` folder.

Optional: install [Mod Menu](https://modrinth.com/mod/modmenu) and [Cloth Config](https://modrinth.com/mod/cloth-config) to change settings in game.

## Settings

Settings are stored in `config/stepmove.json`.

| Setting | JSON key | Default | Range |
| --- | --- | --- | --- |
| Step enabled, per direction | `forward` / `left` / `back` / `right` → `enabled` | on | |
| Step strength, per direction | `forward` / `left` / `back` / `right` → `strength` | 5 / 4 / 10 / 4 | 0–10 |
| Maximum tap interval: longest gap between taps | `maxTapIntervalMs` | 300 ms | 100–1000, at least the minimum |
| Minimum tap interval: shortest gap between taps | `minTapIntervalMs` | 100 ms | 50–500 |
| Disable while sneaking | `disableWhileSneaking` | on | |
| Disable in air | `disableInAir` | on | |
| Enable in creative | `enableInCreative` | on | |

```json
{
  "forward": { "enabled": true, "strength": 5.0 },
  "left": { "enabled": true, "strength": 4.0 },
  "back": { "enabled": true, "strength": 10.0 },
  "right": { "enabled": true, "strength": 4.0 },
  "maxTapIntervalMs": 300,
  "minTapIntervalMs": 100,
  "disableWhileSneaking": true,
  "disableInAir": true,
  "enableInCreative": true
}
```

Missing keys take their defaults, and out-of-range values are clamped.

## Develop

Requires JDK 25.

```sh
./gradlew build                      # jar for the default target (26.4.1), unit tests and server game tests
./gradlew build -Pmc_target=26.2     # build for another Minecraft version
./gradlew runClientGameTest          # client game test (opens a game window)
./gradlew runClient                  # play in a development client
```

To re-record the GIFs in [`docs/`](docs), run `scripts/record-demo.sh` (needs a display and `ffmpeg`). It plays the scripted scenes in `DemoRecorder` and saves a screenshot every tick.

Each supported Minecraft version has a file in [`targets/`](targets) with its dependency versions. To support a new version, add a file there and add it to the CI matrix in [`.github/workflows/build.yml`](.github/workflows/build.yml).

### Layout

```
src/main      common + server
  hover/HoverManager      who hovers and where; zero gravity via a transient attribute modifier
  hover/SneakHoverTrigger starts hovering when a player begins sneaking in mid-air
  hover/BookTeleport      book use: ray cast, then LandingSearch for a spot the body fits
src/client    client
  mixin/KeyMappingMixin   reports key mapping up-to-down transitions
  StepController          transitions -> DoubleTapDetector -> step velocity (StepDirection)
  config/                 config file and Cloth Config screen
src/test      unit tests (JUnit)
src/gametest  in-game tests: server (hover, teleport) and client (step, key repeat, hover sync),
              plus DemoRecorder for the README GIFs
```

### Release

1. Set `mod_version` in `gradle.properties` and add a `## [x.y.z]` section to `CHANGELOG.md`.
2. Push a tag `vx.y.z`. The release workflow builds every target and publishes the jars to GitHub Releases.
