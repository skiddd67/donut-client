# DONUT Client — Fabric 1.21.11

A client-side starter project based on the supplied dark DONUT-style click GUI reference.

## Included
- **StorageFinder**: chests, trapped chests, barrels, all 17 shulker-box colors, droppers and dispensers.
- **SpawnerFinder**: mob spawners.
- **BlockFinder**: custom comma-separated block IDs, e.g. `minecraft:diamond_ore,minecraft:ancient_debris`.
- Per-module enabled state, RGB color, opacity, render mode (`OUTLINE`, `FILLED`, `BOTH`), line width setting, and scan range.
- Config saved to `.minecraft/config/donut-client.json`.
- Right Shift opens the click GUI.

## Build
Requires JDK 21 and Gradle:
```bash
gradle build
```
The remapped mod jar will be in `build/libs/`.

## Important implementation notes
This is a starter implementation, not a tested release. Minecraft 1.21.11 changed the world-render pipeline to extraction/drawing events. The highlighter is registered on Fabric's `BEFORE_DEBUG_RENDER` event and uses camera-relative coordinates. Verify the rendering method signatures against your exact Fabric API patch and test with other rendering mods.

The current GUI is a visual starter: module rows toggle on click. Detailed per-module controls (color picker, opacity/range sliders, mode selector, and editable block-ID field) are the next UI pass; the settings are already represented in the module model and persisted in config.
