# Linux Battery Display (for Minecraft)
This is a small utility mod for Minecraft versions `26.1`, `26.2`, `26.3` and `26.4`. When you enter any world, you can see a little display in the bottom right corner of your screen that shows the battery icon and percentage, with optional toggle of estimated time remaining until the system's battery completely depletes or charges, depending on the current battery state.
<img width="984" height="638" alt="Screenshot_20261128_142246" src="https://github.com/user-attachments/assets/0b52b984-99b6-4049-8883-a10590041f11" />

## Building from source

### Requirements
- Linux (the mod reads `/sys/class/power_supply`)
- A **Java 25 JDK**
- An internet connection for the first build

You don't need to install Gradle. The included wrapper (`./gradlew`) downloads the right version itself. If it says Java 25 is missing, set `JAVA_HOME` to your Java 25 JDK, for example `export JAVA_HOME=/usr/lib/jvm/java-25-openjdk`.

### Project layout
- `common/` — shared logic, config, rendering, textures, language files, and tests, plus Minecraft-version shims.
- `fabric/` — Fabric entrypoint, `fabric.mod.json`, Mod Menu integration, and HUD compatibility.
- `neoforge/` — NeoForge `@Mod` entrypoint, `neoforge.mods.toml`, config screen integration, and HUD compatibility.
- `build-logic/` — Gradle convention plugins shared by the subprojects.

### Build
```sh
git clone https://github.com/xy0acer/linux-battery-display
cd linux-battery-display
./gradlew build
```

Every build produces both loader jars for the selected Minecraft version. For the default **Minecraft 26.4** build they are:

- `fabric/build/libs/batterydisplay-fabric-26.4-0.4.5.jar`
- `neoforge/build/libs/batterydisplay-neoforge-26.4-0.4.5.jar`

Don't use the `-sources.jar` files, which only contain source code. The first build downloads Minecraft, Fabric, and NeoForge and takes several minutes. Later builds are much faster.

### Other Minecraft versions
The same code builds for all supported versions. Pass the Minecraft version on the command line and the matching Fabric, NeoForge, mod, and compatibility settings are selected automatically:

| Minecraft | Fabric jar | NeoForge jar | Command |
| --- | --- | --- | --- |
| 26.1 | `batterydisplay-fabric-26.1-0.4.5.jar` | `batterydisplay-neoforge-26.1-0.4.5.jar` | `./gradlew clean build -Pminecraft_version=26.1` |
| 26.2 | `batterydisplay-fabric-26.2-0.4.5.jar` | `batterydisplay-neoforge-26.2-0.4.5.jar` | `./gradlew clean build -Pminecraft_version=26.2` |
| 26.3 | `batterydisplay-fabric-26.3-0.4.5.jar` | `batterydisplay-neoforge-26.3-0.4.5.jar` | `./gradlew clean build -Pminecraft_version=26.3` |
| 26.4 | `batterydisplay-fabric-26.4-0.4.5.jar` | `batterydisplay-neoforge-26.4-0.4.5.jar` | `./gradlew clean build` |

The version matrix lives in the root `build.gradle` (`minecraftProfiles`); it keeps loader, API, NeoForge, NeoForm, and compatibility source sets matched. Add a new entry there to support another version. Keep `clean` in the command whenever you switch versions.

### Install

**Fabric**
1. Install the matching **Fabric Loader** (0.18.4+ for 26.1, 0.19.3+ for 26.2, 0.19.5+ for 26.3, 0.20.1+ for 26.4).
2. Put the built `batterydisplay-fabric-<mc>-0.4.5.jar` and the matching **[Fabric API](https://modrinth.com/mod/fabric-api)** into your instance's `mods` folder.
3. Optional: add **[Mod Menu](https://modrinth.com/mod/modmenu)** to change settings in-game. Without it, edit `config/batterydisplay.json`.

**NeoForge**
1. Install the matching **NeoForge** (26.1.0.19-beta+ for 26.1, 26.2.0.95+ for 26.2, 26.3.0.119+ for 26.3, 26.4.0.34-beta+ for 26.4).
2. Put the built `batterydisplay-neoforge-<mc>-0.4.5.jar` into your instance's `mods` folder.
3. Settings are available from the **Mods** screen; the config file is `config/batterydisplay.json`.

### Try it without installing
```sh
./gradlew :fabric:runClient
./gradlew :neoforge:runClient
```
Each command starts a separate development copy of Minecraft with the mod and its loader loaded. Development files are stored in `fabric/runs/` and `neoforge/runs/`.
