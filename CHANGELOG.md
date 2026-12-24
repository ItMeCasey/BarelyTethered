# Changelog

## 2026.12.5

- Fixed: on Fabric, items were deleted when the destination was full or nearly full.
- Fixed: with about 100 tethers in a world, all networks, tethers and installed upgrades were lost at the next restart.
- Fixed: a tether stayed behind, with its upgrades, when its block was removed by an explosion, a command or a machine, and on NeoForge 26.x also when it was broken in creative.
- Fixed: on Forge 26.1.2, 26.2, 26.3 and 26.4, a tether was removed when the game refused to break its block.
- Fixed: Pulse mode missed most redstone pulses.
- Fixed: filter entries with a # tag did not work for fluids.
- Fixed: chunks could stay loaded after their Chunk Loader tether was gone.
- Fixed: on Forge, and on NeoForge 1.21.1, items, fluid or energy were lost when a block took less than it had offered to; the rest now goes back to the source when it accepts it, and items it refuses drop above it.
- Fixed: moving a world from Minecraft 1.21.1 to 26.x left its networks and tethers behind. Worlds already opened on 26.x with an older version of the mod are not changed.
- Fixed: a modified client could change tethers from any distance.
- Fixed: on NeoForge and Fabric 1.21.1, a dedicated server crashed while loading the mod.
- Fixed: on Forge 26.1.2, 26.2, 26.3 and 26.4, opening Tether Settings on a chest also opened the chest over it.
- Fixed: a modified client could make a server run out of memory.
- Replaced a deprecated Minecraft call for reading fluid tags.
- Forge 26.2 servers need Forge 65.1.10 or newer; Forge 65.1.7 itself crashes on a dedicated server.

## 2026.12.4

- Fixed: on Forge 1.21.1, a dedicated server crashed while loading the mod.

## 2026.12.3

- Fixed: the combined jars did not work on most Minecraft versions. There is now one jar for each mod loader and Minecraft version.
- Fixed: on Forge, the mod's textures, models and other files were not loaded.
- Fixed: on Minecraft 26.3 and later, clicking the filter slots did not work.
- Added: energy transfer on Fabric.
