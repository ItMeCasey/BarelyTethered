![Barely Tethered](https://raw.githubusercontent.com/ItMeCasey/BarelyTethered/main/branding/banners/banner.png)

[![Discord](https://img.shields.io/badge/Discord-Join-5865F2?logo=discord&logoColor=white)](https://discord.gg/SVTxTvAJaa) [![Wiki](https://img.shields.io/badge/Wiki-Read-2ea44f)](https://itmecasey.com/wiki/barelytethered/)

**Non-invasive block tethering across worlds and dimensions — no wrapper blocks, no broken machine GUIs.**

Attach a glowing **Tether Frame** overlay directly onto any chest, furnace, tank, battery, or modded machine. Normal clicks still open the machine's native GUI, while right-clicking with a **Tethering Card** opens your Tether Settings!

![Features](https://raw.githubusercontent.com/ItMeCasey/BarelyTethered/main/branding/banners/h_features.png)

- **True Overlay Architecture**: Never replaces or wraps the host block. Every vanilla and modded BlockEntity, native GUI, and redstone behavior remains 100% intact.
- **Named Networks**: Create, rename, color-code, and share networks (**Private**, **Team**, or **Public**) directly from the Tethering Card's Network Manager GUI.
- **4 Transfer Channels**: Independent **Import / Export / Both / Disabled** controls for **Items**, **Fluids**, **Power (FE)**, and **Channel-Based Redstone**, plus selectable **Target Face** (`All`, `Up`, `Down`, `North`, `South`, `East`, `West`) and **Priority**.
- **Ghost Item Filters (BEI / JEI / EMI)**: Drag items directly from BEI, JEI, or EMI into 8 visual Ghost Filter Slots, or type `#tags` (e.g. `#c:ingots`) and fluid IDs.

![Upgrades](https://raw.githubusercontent.com/ItMeCasey/BarelyTethered/main/branding/banners/h_upgrades.png)

- **Dimensional Upgrade**: Unlocks cross-dimension and unlimited-range tethering.
- **Speed Upgrade**: 4× transfer throughput and 2-tick operation interval.
- **Filter Upgrade**: Enables Whitelist / Blacklist item, fluid, and `#tag` filtering.
- **Chunk-Loader Upgrade**: Keeps the tethered block's chunk force-loaded while active.

![How It Works](https://raw.githubusercontent.com/ItMeCasey/BarelyTethered/main/branding/banners/h_usage.png)

1. Craft a **Tether Frame** and right-click any block to attach the glowing overlay.
2. Right-click the air with a **Tethering Card** to create or select a network.
3. Right-click any tethered block with your **Tethering Card** to configure channels, face, priority, redstone gating, and filters.
4. Normal empty-hand or tool right-clicks pass straight through to the underlying machine!

![Configuration](https://raw.githubusercontent.com/ItMeCasey/BarelyTethered/main/branding/banners/h_config.png)

Uses each loader's native config system (`ModConfigSpec` on NeoForge, `ForgeConfigSpec` on Forge, `barelytethered.properties` on Fabric) to tune range, transfer rates, tick intervals, network/chunk-loader limits, and overlay opacity.

![FAQ](https://raw.githubusercontent.com/ItMeCasey/BarelyTethered/main/branding/banners/h_faq.png)

- **Wiki & Documentation**: https://itmecasey.com/wiki/barelytethered/
- **Source & Issues**: https://github.com/ItMeCasey/BarelyTethered
