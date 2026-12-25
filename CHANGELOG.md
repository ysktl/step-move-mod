# CHANGELOG

## [2.0.1] - 2026-12-26

### Fixed
- The mod metadata (`fabric.mod.json`) declared the license as MIT. It now says CC0-1.0, matching the `LICENSE` file shipped in the jar.

## [2.0.0] - 2026-12-26

### Breaking
- The config file is now `config/stepmove.json` with new keys: `forward` / `left` / `back` / `right` (each `enabled`, `strength`), `maxTapIntervalMs` and `minTapIntervalMs`. The old `step_move_config.json` is no longer read; set your values again in the new file or the config screen.
- Book teleport now moves your eye, not your feet, along the line of sight. Looking straight ahead no longer lifts you 1.6 blocks.
- Using a book with no room to land (for example facing a wall up close) does nothing instead of teleporting into the wall.

### Changed
- Taps are read from key press events instead of being sampled once per tick, so their timing is exact.
- Hover uses a temporary gravity attribute modifier instead of the `NoGravity` flag. It is never saved with the player, and a `NoGravity` set by commands or other mods is left alone.
- Book teleport dismounts you first if you are riding.
- Sneaking in water or lava no longer starts hovering.
- The server only visits hovering players each tick, instead of every player.

### Fixed
- Holding a movement key could step on its own at low frame rates, because key-repeat events looked like taps.
- On the client, hovering players slowly sank after starting to hover, because the gravity change reached the client one tick after the stop.
- Book teleport put your head inside the ceiling when looking up, and your feet inside the floor when looking down.
- An autosave or crash while hovering could save the player with gravity off.
- A minimum tap interval above the maximum made steps impossible. The maximum is now raised to match.
- Hover kept going after moving to another dimension at the same coordinates.
- A crash while saving the config could leave a truncated file.

## [1.4.0] - 2026-12-25

### Changed
- Supports Minecraft 26.2, 26.3 and 26.4 (one jar per version). Requires Java 25 and Fabric Loader 0.20.1.
- Ported from Yarn to Mojang names, and updated Fabric API, Cloth Config, Mod Menu, Loom and Gradle to the latest versions.
- Step uses your movement key bindings instead of the physical W/A/S/D keys.
- Step direction uses only where you face horizontally, so looking up or down no longer weakens or breaks the step.
- Cloth Config and Mod Menu are now optional. Without them the mod still works; edit `config/step_move_config.json` instead.
- Config screen is translated (English, Japanese).
- Redesigned the server side into three small parts (`HoverManager`, `SneakHoverTrigger`, `BookTeleport`).

### Fixed
- Leaving the game while hovering could save the player with gravity turned off, so they floated forever after rejoining.
- Hover was processed once per loaded dimension each tick, and particles could spawn in the wrong dimension.
- Using a book before the player was tracked could crash with a `NullPointerException`.
- A quick double tap could be missed when the key was released and pressed again within one game tick.
- Steps fired while riding a boat, horse or minecart.
- Default values in the config screen did not match the real defaults.
- A broken or empty config file crashed the game on start. It now falls back to defaults.
- The config file path depended on the working directory.
- Hover particles were blue instead of fading from magenta to cyan.


### [v1.0.0] - 2025-06-13
- #### Added
  - Initial setup of the project structure.
  - MVP release with basic functionality.

### [v1.1.2a] - 2025-06-14
- #### Added
  - Made it compatible with modmenu so that settings can be customized.
- #### Dependencies
  - Added `modmenu` as a dependency.
  - Added `clotch-config-api` as a dependency.
- #### Not yet implemented
  - Saving, loading, and initializing settings are not yet implemented.

### [v1.1.2b] - 2025-06-14
- #### Added
  - Implemented saving, loading, and initializing settings.
- #### Dependencies
  - Added `gson` as a dependency.

### [v1.2.0] - 2025-06-14
- #### Added
  - Implemented processing to assign individual settings to each WASD key.
    - Speed Control
    - Toggle Step Move
    - Add Mode Menu Setting Panel

### [v1.3.0] - 2025-06-19
- #### Added
  - ##### PlayerTeleportUseItemBookHandler
    - Add a feature that allows you to move 50 blocks forward when you right-click on a book.

### [v1.3.1] - 2025-06-19
- #### Changed
  - ##### PlayerTeleportUseItemBookHandler
    - Change the number of moves from 50 to 100 blocks.
- #### Added
  - ##### PlayerTeleportTracker
    - Wait indefinitely in midair after jumping.
    - It will be canceled if you move or sneak.

### [v1.3.2] - 2025-06-19
- #### Changed
  - ##### PlayerTeleportUseItemBookHandler
    - Removed the trigger for floating cancellation caused by sneaking and landing on the ground.
- #### Added
  - ##### PlayerTeleportUseItemBookHandler
    - Add floating particle effects.
- #### Fixed
  - ##### PlayerTeleportUseItemBookHandler
    - Fixed a bug where teleportation would not stop properly in midair.

### [v1.3.2-2] - 2025-06-19
- #### Refactored
  - ##### `PlayerTeleportTracker` -> `HoverTracker`
    - Changed confusing class names.
    - Separate the `HoverState class` from `HoverTracker`.
  - ##### `PlayerTeleportUseItemBookHandler` -> `BookTeleportHandler`
    - Changed to a shorter class name.

### [v1.3.9] - 2025-06-25
- #### Refactored
  - ##### Moderately renovated.
- #### Fixed
  - Fixed the all bugs.