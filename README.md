# Step Move Mod

A Fabric mod for Minecraft **26.2 and later** that adds quick movement tricks.

| Feature | How |
| --- | --- |
| **Step** | Double-tap a movement key (forward / left / back / right) to dash in that direction. Uses your key bindings, so it works on any keyboard layout. |
| **Book teleport** | Right-click with a book to teleport up to 100 blocks toward where you look. You hover where you land. |
| **Hover** | Sneak in mid-air to stop and float in place. Move one block sideways to drop. |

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

Settings are stored in `config/step_move_config.json`.

| Setting | Default | Range |
| --- | --- | --- |
| Step enabled (per direction) | on | |
| Step strength forward / left / back / right | 5 / 4 / 10 / 4 | 0–10 |
| Double tap timeout: longest gap between taps | 300 ms | 100–1000 |
| Minimum tap interval: shortest gap between taps | 100 ms | 50–500 |
| Disable while sneaking | on | |
| Disable in air | on | |
| Enable in creative | on | |

## Develop

Requires JDK 25.

```sh
./gradlew build                      # jar for the default target (26.4.1), unit tests and server game tests
./gradlew build -Pmc_target=26.2     # build for another Minecraft version
./gradlew runClientGameTest          # client game test (opens a game window)
./gradlew runClient                  # play in a development client
```

Each supported Minecraft version has a file in [`targets/`](targets) with its dependency versions. To support a new version, add a file there and add it to the CI matrix in [`.github/workflows/build.yml`](.github/workflows/build.yml).

### Layout

```
src/main    common + server: hover state (HoverManager), sneak trigger, book teleport
src/client  client: double-tap detection, step velocity, config file and screen
src/test    unit tests (JUnit)
src/gametest  in-game tests: server (hover, teleport) and client (double-tap step)
```

### Release

1. Set `mod_version` in `gradle.properties` and add a `## [x.y.z]` section to `CHANGELOG.md`.
2. Push a tag `vx.y.z`. The release workflow builds every target and publishes the jars to GitHub Releases.
