# Barely Tethered

[![Discord](https://img.shields.io/badge/Discord-Join-5865F2?logo=discord&logoColor=white)](https://discord.gg/SVTxTvAJaa)

![Barely Tethered](branding/banners/banner.png)

**Non-invasive block tethering across worlds and dimensions — no wrapper blocks, no broken machine GUIs.**

Barely Tethered lets players attach a glowing **Tether Frame** overlay directly onto any block or machine without replacing it. Every vanilla and modded BlockEntity, native GUI, and interaction stays 100% intact. Right-clicking with a **Tethering Card** opens the Tether Settings GUI, while right-clicking in the air opens the Network Manager.

## Supported Targets
- **Loaders**: Fabric, NeoForge, Forge
- **Minecraft Versions**: `1.21.1`, `26.1.2`, `26.2`, `26.3`, `26.4`

## Features
- **True Overlay Architecture**: World `SavedData` + client wireframe overlay renderer (`Gizmos` on 26.2+, `RenderType.lines` on 1.21.1/26.1.2).
- **Named Networks**: Private, Team, and Public networks with color coding and node counts.
- **4 Channels**: Independent `Import / Export / Both / Disabled` per block for **Items**, **Fluids**, **Power (FE)**, and **Redstone**, plus selectable **Target Face** (`All`, `Up`, `Down`, `North`, `South`, `East`, `West`) and **Priority**.
- **4 Upgrades**:
  - **Dimensional Upgrade** (`dimensional_upgrade`): Cross-dimension & unlimited-range tethering.
  - **Speed Upgrade** (`speed_upgrade`): 4x throughput & 2-tick interval.
  - **Filter Upgrade** (`filter_upgrade`): Whitelist/Blacklist by item/fluid ID or `#tag`.
  - **Chunk-Loader Upgrade** (`chunk_loader_upgrade`): Keeps the tethered chunk force-loaded while active.
- **Native Loader Configs**: `ModConfigSpec` (NeoForge), `ForgeConfigSpec` (Forge), `barelytethered.properties` (Fabric).

## Build
```bash
./gradlew :core:test buildCombinedJars
```
Combined loader JARs are output to `build/libs/`.
