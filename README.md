# 文明沙盒 · Civilization Sandbox

把一座河谷村落放进房间。你可以挖一条河、让雨落在山坡上，或靠近村庄，观察村民耕种、建造和守卫家园。

[下载 v1.0.1](https://github.com/zhaonanqiao/CivilizationSandbox-vibelab/releases/tag/v1.0.1) · [全部版本](https://github.com/zhaonanqiao/CivilizationSandbox-vibelab/releases) · [非商业许可](LICENSE)

![文明沙盒在 PICO 模拟器中的房间与河谷场景](docs/poster.jpg)

## 开始体验

1. 在支持混合现实和手部追踪的 PICO 设备或兼容模拟器上，安装 Release 附件中的 APK。使用 ADB 时可运行 `adb install -r CivilizationSandbox-v1.0.1-arm64.apk`。
2. 根据系统提示完成房间设置，允许应用使用所需的空间感知与手部追踪功能。
3. 将非惯用手的手背朝向自己。看向「菜单」按钮，用惯用手的拇指和食指捏合，再松开。眼动追踪不可用时，可用手指射线指向按钮。
4. 选择地形、天气或生物工具，在沙盘上选定位置。试试先把地形挖低，再观察坡面上的草木和房屋。

APK 面向 ARM64，最低 Android API 29，需要兼容的 PICO XR 运行环境。发布包使用 Unity 默认调试证书签名。覆盖安装需要签名一致，换包前请备份重要存档。

## v1.0.1 修复

- 下挖地形时，草木和建筑按当前地形网格重新定位，避免悬在房间地基上。
- 手背菜单关闭后，当前捏合由菜单继续占用，松手后才恢复世界操作。
- 左右手切换时，菜单按钮跟随非惯用手的手背，掌心朝向自己时隐藏。
- 房间与存档使用不同坐标原点时，生物放置、抓取和元素交互按同一格网定位。

## 工程与构建

本仓库提供 Unity 6000.3.27f1 导出的 Android Gradle 工程。可以学习和修改 Android 入口、资源及打包配置。游戏逻辑以预编译的 IL2CPP 库和对应元数据交付，仓库不包含 Unity 编辑器工程、原始 C# 脚本或 PC 服务端。

| 路径 | 内容 |
| --- | --- |
| [launcher/](launcher/) | Android 启动模块、应用图标、版本和签名配置 |
| [unityLibrary/](unityLibrary/) | Unity 运行时、PICO XR 依赖、游戏资源与原生库 |
| [.vibelab-prebuilt.json](.vibelab-prebuilt.json) | 预编译库和元数据的校验信息 |
| [vibelab.yaml](vibelab.yaml) | 应用与版本资料，平台上传素材另行管理 |

本仓库使用系统 Gradle。请从 `main` 构建，最初的 `v1.0.1` 标签尚未包含 Vibe Lab 构建兼容修复。

| 构建环境 | Gradle | Android Gradle Plugin |
| --- | --- | --- |
| Vibe Lab 云端 | 8.11.1 | 8.10.0 |
| Unity 原始导出环境 | 9.3.1 | 9.1.1 |

[settings.gradle](settings.gradle) 仅在 Gradle 8.11.1 下为应用和库模块选择兼容插件。重新导出 Unity 工程时请保留这段配置。云端缺少 `gradlew` 时会直接执行系统 Gradle，单独修改 `gradle-wrapper.properties` 不会切换版本。

准备 JDK 17、上表中的 Gradle、Android SDK Platform 36、Build Tools 36.0.0、NDK 27.2.12479018 和 CMake 3.22.1。设置 `JAVA_HOME` 和 `ANDROID_HOME`，将 Gradle 加入 `PATH`。如果使用 Unity 自带的 NDK，可将 `ANDROID_NDK_HOME` 指向该目录。仓库未包含 Gradle Wrapper 启动脚本。

```sh
git clone https://github.com/zhaonanqiao/CivilizationSandbox-vibelab.git
cd CivilizationSandbox-vibelab
gradle --version
gradle assembleRelease --no-parallel --max-workers=2 --no-configuration-cache -x lintVitalRelease
```

构建会跳过 IL2CPP 重编译。输出为 `launcher/build/outputs/apk/release/launcher-release.apk`。请配套使用同一版本的原生库、游戏资源和元数据。

部分第三方原生库的 ELF 段对齐为 4 KB，在要求 16 KB 对齐的设备上可能存在兼容性问题。

## 使用许可

允许非商业学习、运行、构建和修改。商业使用须事先取得书面许可。分享和第三方组件的条款见 [LICENSE](LICENSE)。
