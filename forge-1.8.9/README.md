# LinearAim

[![build](https://github.com/xddno/LinearAim/actions/workflows/build.yml/badge.svg)](https://github.com/xddno/LinearAim/actions/workflows/build.yml)
[![license](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![release](https://img.shields.io/github/v/release/xddno/LinearAim)](https://github.com/xddno/LinearAim/releases/latest)

**English** | [简体中文](README_zh-CN.md)

Turns Minecraft's mouse sensitivity into a **linear** scale, with a parameter set modelled on
mainstream FPS games.

Vanilla uses a cubic curve: the slider value is mapped to `f = slider * 0.6 + 0.2`, and the final
turn speed is `8 * f³`. The low end feels mushy while the high end suddenly becomes twitchy, which
makes it hard to keep the same muscle memory across games.

For Minecraft 1.8.9, LinearAim embeds a small Forge coremod that replaces the sensitivity value
read by `EntityRenderer#updateCameraAndRender` and scales the Y mouse delta. Turn speed is
**strictly proportional** to the configured sensitivity, and the vanilla slider has no effect
while the mod is enabled. No external coremod or companion mod is used.

## Parameters

| Parameter | Default | Range / step | Description |
| --- | --- | --- | --- |
| `sensitivity` | `6.820` | `0.05 ~ 30.00`, step `0.005` | Sensitivity value from mainstream FPS games; enter your own number |
| `sensitivity_y_scale` | `1.00` | `0.10 ~ 3.00`, step `0.01` | Extra multiplier for vertical movement |
| `m_yaw` | `0.022` | `0.001 ~ 0.100`, step `0.001` | Horizontal angle factor, in degrees per count |
| `m_pitch` | `0.022` | `0.001 ~ 0.100`, step `0.001` | Vertical angle factor, in degrees per count |
| `invertY` | `false` | toggle | Invert the Y axis (overrides vanilla "Invert Mouse") |
| `enabled` | `true` | toggle | Master switch; turn off to restore vanilla behaviour |

Angle conversion follows the classic FPS convention:

```
degrees per count (horizontal) = sensitivity × m_yaw
degrees per count (vertical)   = sensitivity × m_pitch × sensitivity_y_scale
```

So `sensitivity 6.25` with `m_yaw 0.022` gives 0.1375° per count — identical to what the same
numbers produce elsewhere. Minecraft multiplies the mouse turn input by 0.15 to obtain degrees,
so the mod converts using `0.15 / 0.022`.

Vanilla's default feel (slider at 50%, i.e. 0.15° per count) corresponds to **6.818**, which is why
the default is `6.820`. DPI does not affect this conversion — it only determines eDPI, and the unit
is the same on both sides.

Notes:

- On first launch (no config file yet) the vanilla sensitivity is converted into an equivalent
  linear value, so installing the mod does not change how the game feels
- Smooth camera mode uses the same linear horizontal scaling
- Config file: `config/linearaim.json`

## In-game commands (client)

```
/linearaim                        show all parameters
/linearaim sensitivity 6.25
/linearaim y_scale 1.0
/linearaim m_yaw 0.022
/linearaim m_pitch 0.022
/linearaim invertY true
/linearaim enabled false
/linearaim reset
```

## GUI

- Press **F10** in game, or use `/linearaim`

Two pages:

- **Sensitivity**: slider (`−` / `+` in 0.005 steps) and an exact input box (type `1.625` directly)
- **Advanced**: `m_yaw`, `m_pitch`, `sensitivity_y_scale`, invert Y, master switch

On the Sensitivity page, `←` / `→` adjusts sensitivity by one step.

## Requirements

- Minecraft **1.8.9**
- Forge **11.15.1.2318**
- No other mods, Mixin, Fabric API or Mod Menu

## Building

ForgeGradle 2.1 and Gradle 2.7 require **JDK 8**.

```bash
export JAVA_HOME="/path/to/jdk-8"
./gradlew build
```

On Windows:

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-8.0.504.1-hotspot"
.\gradlew.bat build
```

Output: `build/libs/linearaim-1.2.0-mc1.8.9-forge.jar`. Put that jar in the `mods` folder of a Forge 1.8.9
installation.

All dependencies come from official sources: `services.gradle.org` (Gradle distribution),
Maven Central and Forge Maven. The embedded coremod ships inside this jar, so no third-party mod
or coremod is required.

If you are on a slow connection in mainland China, you can point them at a local mirror:

- Replace `distributionUrl` in `gradle/wrapper/gradle-wrapper.properties` with
  `https://mirrors.cloud.tencent.com/gradle/gradle-2.7-bin.zip`
- Add `https://maven.aliyun.com/repository/public` to the repositories in `build.gradle`

## Contributing and branch policy

`main` is protected:

- Direct pushes are rejected; every change goes through a pull request
- Force pushes and branch deletion are disabled
- Code changes automatically run `build`; documentation-only changes (`*.md`, `LICENSE`,
  `.gitignore`, etc.) do not trigger CI

The repository ships a `pre-push` hook. Enable it once locally to catch mistakes before they reach
the remote:

```bash
git config core.hooksPath .githooks
```

## License and compliance

- The project's **own code** is licensed under [MIT](LICENSE), copyright xddno.
- This project **contains no** Minecraft code, assets or decompiled output. Minecraft and related
  rights belong to Mojang / Microsoft and are governed by the
  [Minecraft EULA](https://account.mojang.com/documents/minecraft_eula). MIT covers only the
  original code in this repository, not Minecraft itself.
- Builds use ForgeGradle 2.1 and the MCP `stable_20` mappings. The build downloads mapping data
  into the local Gradle cache; this project **does not distribute any mapping files**.
- `reobfJar` turns the published jar's game references into Forge SRG names. Minecraft code and
  decompiled output are not included in the repository or in the release jar.
- Parts of this project's code were generated with the assistance of AI.
