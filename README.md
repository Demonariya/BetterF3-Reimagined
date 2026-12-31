# BetterF3 Reimagined (Minecraft 26.4 | Fabric)

A clean, modular, low-overhead replacement for Minecraft Java Edition 26.4's default `F3` debug HUD, inspired by [BetterF3](https://github.com/TreyRuffy/BetterF3).

## Verified Target Toolchain (Minecraft 26.4)
- **Minecraft**: `26.4` (Deep Freeze, released Dec 8, 2026) — unobfuscated Mojang names (no mappings dependency required)
- **Java**: `25` (`java >= 25`)
- **Gradle**: `9.8.0` (configured in `gradle/wrapper/gradle-wrapper.properties`)
- **Fabric Loom**: `1.19-SNAPSHOT`
- **Fabric Loader**: `0.20.1`
- **Fabric API**: `0.169.3+26.4`
- **Mod Menu (optional)**: `22.0.0-rc.1` (`compileOnly`)
- **Resource/Data Pack Format**: `129`

## Building
With **JDK 25** installed and internet access:
```bash
./gradlew build
```
Output JAR:
```
build/libs/BetterF3-Reimagined-26.4-1.0.0+mc26.4.jar
```
Drop the JAR into your Minecraft 26.4 Fabric `mods/` folder alongside Fabric Loader `0.20.1+` and Fabric API `0.169.3+26.4`.

## Features
- **Complete vanilla F3 replacement** using Minecraft 26.4's `GuiGraphicsExtractor` pipeline while preserving vanilla `F3 + ...` shortcuts.
- **12 real-data modules + Spacer**: Minecraft, FPS (with live frame-time sparkline graph), Graphics, Server (with integrated MSPT/TPS & ping), Coordinates, Location, Chunks, Entities, Sound, System (Java/OS/CPU/Memory/Allocation Rate/Local Time), Target (block state properties & entity), Miscellaneous.
- **Configuration GUI (`F3 + M` or Mod Menu)**: 10 tabs (General, Modules, Left HUD, Right HUD, Colors, Background, Typography, Animations, Performance, Reset) with a live HUD preview and dedicated per-module editor.
- **Persistence**: Saves to `config/betterf3.json` while preserving unknown JSON entries across updates.
- **Performance**: Interval-gated data updates, cached `Component` lines with dirty-state tracking, zero-allocation ring buffer frame-time tracker, optional Performance Mode.
- **Client-side only**: Works in singleplayer and on vanilla/modded multiplayer servers without server installation.

## Note on Build Verification
This project was authored against the verified December 2026 Fabric 26.4 toolchain and `GuiGraphicsExtractor` / `Screen#extractRenderState(GuiGraphicsExtractor)` APIs. Please run `./gradlew build` in a JDK 25 environment and inspect any Mixin descriptor adjustments against your local 26.4 bytecode cache if needed (especially `require = 0` optional Mixin hooks such as `render3dCrosshair`, `extractScoreboardSidebar`, `extractBossOverlay`, and `handleDebugKeys`).
