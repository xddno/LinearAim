# LinearAim

[![build](https://github.com/xddno/LinearAim/actions/workflows/build.yml/badge.svg)](https://github.com/xddno/LinearAim/actions/workflows/build.yml)
[![license](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![release](https://img.shields.io/github/v/release/xddno/LinearAim)](https://github.com/xddno/LinearAim/releases/latest)

[English](README.md) | **简体中文**

把 Minecraft 的鼠标灵敏度变**线性**，参数体系对齐主流 FPS。

原版的鼠标灵敏度是三次曲线：滑块值先映射成 `f = 滑块 * 0.6 + 0.2`，最终转向速度是 `8 * f³`。
所以滑块前段很肉、后段突然变快，很难和其他 FPS 保持一致的肌肉记忆。

针对 Minecraft 1.8.9，LinearAim 内置一个小型 Forge coremod，替换
`EntityRenderer#updateCameraAndRender` 读取的灵敏度，并缩放 Y 轴鼠标增量。转向速度与配置的
灵敏度数值成**严格正比**，启用时原版灵敏度滑块完全失效。不需要任何外部 coremod 或前置模组。

## 参数

| 参数 | 默认 | 范围 / 步进 | 说明 |
| --- | --- | --- | --- |
| `sensitivity` | `6.820` | `0.05 ~ 30.00`，步进 `0.005` | 主流 FPS 的灵敏度数值，直接填你在其他游戏里的数 |
| `sensitivity_y_scale` | `1.00` | `0.10 ~ 3.00`，步进 `0.01` | 垂直方向额外倍率 |
| `m_yaw` | `0.022` | `0.001 ~ 0.100`，步进 `0.001` | 水平角度系数，单位：度/计数 |
| `m_pitch` | `0.022` | `0.001 ~ 0.100`，步进 `0.001` | 垂直角度系数，单位：度/计数 |
| `invertY` | `false` | 开关 | 反转 Y 轴（接管原版的「反转鼠标」） |
| `enabled` | `true` | 开关 | 总开关，关掉后完全回到原版 |

角度换算是经典 FPS 那套：

```
每计数转角(水平) = sensitivity × m_yaw
每计数转角(垂直) = sensitivity × m_pitch × sensitivity_y_scale
```

所以 `sensitivity 6.25` + `m_yaw 0.022` 就是每计数 0.1375 度，和你在其他游戏里完全一致。
Minecraft 的鼠标转向输入会乘以 0.15 得到度数，模组内部按 `0.15 / 0.022` 换算过去。

原版默认手感（原版滑块 50%，即 0.15 度/计数）对应 **6.818**，所以默认值取 `6.820`。
DPI 不影响这个换算，它只决定 eDPI，两边口径相同。

补充：

- 首次运行（没有配置文件时）自动把原版灵敏度换算成等效线性数值，装上模组不会有手感突变
- 平滑视角（Smooth Camera）使用同一套线性水平缩放
- 配置文件：`config/linearaim.json`

## 游戏内命令（客户端）

```
/linearaim                        查看全部参数
/linearaim sensitivity 6.25
/linearaim y_scale 1.0
/linearaim m_yaw 0.022
/linearaim m_pitch 0.022
/linearaim invertY true
/linearaim enabled false
/linearaim reset
```

## 图形界面

- 游戏内按 **F10**，或使用 `/linearaim` 命令

界面分两页：

- **灵敏度**：滑块（`−`/`+` 每次 0.005）、精确输入框（可直接敲 `1.625`）
- **高级**：`m_yaw`、`m_pitch`、`sensitivity_y_scale`、反转 Y、总开关

在灵敏度页面按 `←` / `→` 可以按 1 step 微调。

## 运行环境

- Minecraft **1.8.9**
- Forge **11.15.1.2318**
- 不需要其他模组、Mixin、Fabric API 或 Mod Menu

## 构建

ForgeGradle 2.1 和 Gradle 2.7 需要 **JDK 8**。

```bash
export JAVA_HOME="/path/to/jdk-8"
./gradlew build
```

Windows：

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-8.0.504.1-hotspot"
.\gradlew.bat build
```

产物：`build/libs/linearaim-1.2.0-mc1.8.9-forge.jar`。把它放进 Forge 1.8.9 的 `mods` 目录即可。

所有依赖都来自官方源：`services.gradle.org`（Gradle 分发）、Maven Central、Forge Maven。
coremod 已经内置在这个 jar 里，不需要第三方模组或 coremod。

中国大陆网络访问较慢时，可以自行替换成本地镜像：

- `gradle/wrapper/gradle-wrapper.properties` 里的 `distributionUrl` 换成 `https://mirrors.cloud.tencent.com/gradle/gradle-2.7-bin.zip`
- 在 `build.gradle` 的 `repositories` 里加 `https://maven.aliyun.com/repository/public`

## 贡献与分支策略

`main` 分支受保护：

- 禁止直接 push，所有改动走 Pull Request
- 禁止 force push，禁止删除分支
- 代码类改动会自动跑 `build`；纯文档改动（`*.md`、`LICENSE`、`.gitignore` 等）不触发 CI

仓库自带 `pre-push` 钩子，本地启用一次即可在推送阶段提前拦截：

```bash
git config core.hooksPath .githooks
```

## 许可与合规

- 本项目**自己的代码**采用 [MIT 许可证](LICENSE)，版权归 xddno。
- 本项目**不包含** Minecraft 的任何代码、资源或反编译产物。Minecraft 及其相关权利归 Mojang / Microsoft 所有，其使用受 [Minecraft EULA](https://account.mojang.com/documents/minecraft_eula) 约束。MIT 仅覆盖本仓库的原创代码，不覆盖 Minecraft。
- 构建使用 ForgeGradle 2.1 和 MCP `stable_20` 映射；构建时把映射数据下载到本地 Gradle 缓存，本项目**不随仓库分发任何映射文件**。
- `reobfJar` 会把发布 jar 中的游戏引用转换为 Forge SRG 名称；仓库和发布 jar 都不包含 Minecraft 代码或反编译输出。
- 本项目部分代码由 AI 辅助生成。
