<img src="fabric/src/main/resources/assets/obs_overlay/icon.png" alt="Logo" height="128" />

# OBS Overlay
#### Hide things from OBS stream by making them an overlay.
**[Modrinth &nearr;](https://modrinth.com/mod/obs-overlay)** • **[CurseForge &nearr;](https://www.curseforge.com/minecraft/mc-mods/obs-overlay)** • **[Got an issue?](../../issues/new)**
<br><br>
<br/>

![Preview](.github/preview.png)

## Installation

This mod is **client-only** and currently supports **Windows** only.

The Minecraft 26.4 port targets **Fabric**:

- Minecraft `26.4.x`
- Fabric Loader `0.20.0+`
- Java `25+`

> [!IMPORTANT]
> OBS Overlay requires Minecraft's **OpenGL** renderer. Minecraft 26.4 may select Vulkan automatically. Open `Options > Video Settings > Graphics API`, select **OpenGL**, and restart the game before using the mod. When Vulkan is active, OBS Overlay disables its renderer and shows a toast explaining how to switch.

### Dependencies

- Cloth Config API
- Fabric API (Fabric only)
- Mod Menu (Optional, Fabric only)

### Building

On Windows with JDK 25 installed:

```powershell
.\build-26.4-fabric.cmd
```

The script uses the configured Maven mirrors (`Aliyun` and `Tencent`) for Maven Central artifacts, keeps a project-local Gradle cache under `.gradle/port-home`, and writes the full build output to `build-26.4-fabric.log`. The release JAR is written to `fabric/build/libs/obs_overlay-fabric-2.0.0-beta.3+26.4.jar`.

Optional environment variables:

- `OBS_GRADLE_TASK` — override the Gradle task (default `:fabric:build`)
- `OBS_PROXY_HOST` / `OBS_PROXY_PORT` — enable an HTTP proxy (disabled by default)
- `JAVA_HOME` — override the detected JDK 25 location

To run the development client with the supported renderer:

```powershell
.\gradlew.bat :fabric:runClient -PobsGraphicsBackend=opengl
```

The 26.4 target builds Fabric only. The legacy `neoforge` source directory remains in the repository for reference and is excluded from the Gradle build.

## Features

This mod lets you hide any combination of the following components:

### In-world elements

- Text on signs
- Maps
- Chests
- Banner patterns
- Beacon

### HUD elements

- Name tags
- Debug menu (F3)
- Chat (excluding input bar)
- Chat input bar
- Player list (TAB)
- Subtitles (accessibility)
- Scoreboard
- Title and Subtitle from /title
- Actionbar from /title
- Effect display
- Main HUD (health, hunger, armor, experience, hotbar)

Additionally this mod lets you hide any combination of the following *screens*:

- Survival inventory
- Creative inventory
- Pause menu
- Command block screen
- Any HandledScreen by it's ID (e.g. `minecraft:anvil`, `minecraft:furnace`)
- All ingame screens

By default only Debug menu (F3) is hidden.

> [!WARNING]
> There is a possibility OBS might capture the HUD if started before game. If you hide any confidential information, make sure to double-check that it's not visible in the stream.<br><br>
> For additional safety you can enable test icon, which is displayed all the time and should not be visible on stream. It should let you check if the mod is working correctly.<br><br>
> **I am not responsible for any confidential information accidentally shown on stream.**

## Usage

Mod settings can be accessed by:
- Clicking `Settings` -> `Video Settings` -> `OBS Overlay settings`
- Opening mod settings through ModMenu (Fabric only)
- Opening mod settings through Mods menu (Forge only)

![Settings](.github/settings.png)

## API

If you want to add support for your own HUD components you can use API provided by this mod.\
Check [API documentation](API.md) for more information.

## License

[MIT](LICENSE)
