# Liquid 2.0.2 Standalone

Client-side performance controls for Minecraft Java 26.4.1.

## Install

Use Java 25 and Fabric Loader 0.20.1 or newer for Minecraft 26.4.1.
Remove older Liquid JARs and place the new JAR in the instance's `mods`
folder. Fabric API and Sodium are not required. Press L to open the menu.
The key can be changed in Controls.

## Features

- FPS display with a rolling 100-tick graph, average, minimum and maximum.
  Values use Minecraft's reported FPS and refresh each client tick.
- FPS, Balanced and Quality presets. Save up to 20 named custom profiles,
  apply them or delete them. Saving an existing name replaces that profile.
- Open the **Saves** tab to browse saved profiles, apply them or delete them.
  New saves open in the list automatically. Replacing and deleting require confirmation.
- Edit render distance, entity distance, FPS cap, particles, clouds, biome
  blend and preferred graphics API. Choose Default, OpenGL or Vulkan.
  Restart Minecraft after changing the graphics API. Availability depends
  on the game, hardware, drivers and other mods.
- Adjust the cosmetic particle budget and weather particles in Liquid.

Profiles and Liquid settings are stored in the instance's config directory.
Built-in presets preserve the selected graphics API. Custom profiles include it.

## Build from source

Install JDK 25, then run `gradlew.bat assemble` on Windows or
`./gradlew assemble` on macOS/Linux. The JAR is in `build/libs`.
Gradle downloads the Minecraft and Fabric Loader build dependencies.
