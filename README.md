# 文明沙盒 · Civilization Sandbox

[下载 v1.5.0](https://github.com/zhaonanqiao/CivilizationSandbox-vibelab/releases/tag/v1.5.0) · [全部版本](https://github.com/zhaonanqiao/CivilizationSandbox-vibelab/releases) · [非商业许可](LICENSE)

给村子挖一条河，看看村民会在哪儿架桥。用「神眼关注」选中一位居民，跟随他的想法和经历，观察这座村庄如何应对一次洪水。

![文明沙盒的房间与河谷场景](docs/poster.jpg)

## 下载安装

| 平台 | 下载附件 | 开始体验 |
| --- | --- | --- |
| Windows 10/11 x64 | [PC 便携包](https://github.com/zhaonanqiao/CivilizationSandbox-vibelab/releases/download/v1.5.0/CivilizationSandbox-PC-v1.5.0-win-x64.zip) | 完整解压，运行 `CivilizationSandbox-PC/CivilizationSandbox.Host.exe`。浏览器打开启动日志中的本机地址，默认 `http://127.0.0.1:46080`。 |
| PICO ARM64 | [PICO APK](https://github.com/zhaonanqiao/CivilizationSandbox-vibelab/releases/download/v1.5.0/CivilizationSandbox-PICO-v1.5.0-arm64.apk) | 在兼容 PICO XR 的设备上安装，按提示完成房间设置与手眼授权。最低 Android API 29。 |

建议先备份重要世界。APK 使用 Android Debug 证书签名，覆盖安装需要签名一致。如遇签名冲突，请保留旧应用和存档。可用 [SHA256SUMS.txt](https://github.com/zhaonanqiao/CivilizationSandbox-vibelab/releases/download/v1.5.0/SHA256SUMS.txt) 核对两个附件。GitHub 自动生成的 Source code 压缩包供开发者构建 Android 工程。

## 本版变化

- **神眼关注**　选中一位居民后，头顶会出现带浅赤金火焰光晕的竖眼。切换关注时只保留一位居民的上下文。居民的想法和生平经历更丰富。
- **河谷与村落**　水体可见深浅变化，鱼群会巡游和繁殖。村民会避开水面选址，在合适的水域架桥，按损坏情况安排修缮。
- **房间里的操作**　改进视线预览、捏合确认和手指射线回退。系统返回后先松开捏合再操作，必要时在设置中使用「校准房间」。
- **PC 创作与同步**　支持导入生物和建筑、试跑脚本、在本地按世界记录脚本修改，并改进 PC 与 PICO 的同步和断线恢复。

PC 包自带 .NET 运行时和 Blender。使用 Agent 需要另行配置 pi 和模型服务，修改世界脚本还需安装 Git for Windows。世界脚本仓库仅保存在本机。

## 验证范围

完成了 Windows 便携包与 PICO 模拟器的功能验收，覆盖手眼交互、重复重定位、双端同步及恢复。实体头显上的眼动精度、遮挡、摘戴和空间对齐仍待验证。已知风险包括部分原生库的 16 KiB 页兼容性、启动图形告警、低内存回收，以及局部坑边草皮与角色穿地。

## PICO 操作

将非惯用手的手背朝向自己，看向「菜单」按钮，用惯用手的拇指和食指捏合，再松开。眼动不可用时可以使用手指射线。先在地形工具中挖出低洼地，再选天气工具降雨，观察水流和村民的反应。

## 工程与构建

本仓库提供 Unity 6000.3.27f1 导出的 Android Gradle 工程。可以学习和修改 Android 入口、资源及打包配置。游戏逻辑以预编译的 IL2CPP 库和对应元数据交付，本仓库不提供 Unity 编辑器工程、原始 C# 脚本或 PC 服务端源码。Windows 便携包见 Release 附件。

| 路径 | 内容 |
| --- | --- |
| [launcher/](launcher/) | Android 启动模块、应用图标、版本和签名配置 |
| [unityLibrary/](unityLibrary/) | Unity 运行时、PICO XR 依赖、游戏资源与原生库 |
| [.vibelab-prebuilt.json](.vibelab-prebuilt.json) | 预编译库和元数据的校验信息 |
| [vibelab.yaml](vibelab.yaml) | 应用与版本资料。平台素材和参与者信息另行管理 |

本仓库使用系统 Gradle。构建本次发布时请选择 `v1.5.0` 标签。完整工程已在下列两套工具链下验证。

| 构建环境 | Gradle | Android Gradle Plugin |
| --- | --- | --- |
| Vibe Lab 云端 | 8.11.1 | 8.10.0 |
| Unity 原始导出环境 | 9.3.1 | 9.1.1 |

[settings.gradle](settings.gradle) 仅在 Gradle 8.11.1 下为应用和库模块选择兼容插件。重新导出 Unity 工程时请保留这段配置。云端缺少 `gradlew` 时会直接执行系统 Gradle，单独修改 `gradle-wrapper.properties` 不会切换版本。

准备 JDK 17、上表中的 Gradle、Android SDK Platform 36、Build Tools 36.0.0、NDK 27.2.12479018 和 CMake 3.22.1。设置 `JAVA_HOME` 和 `ANDROID_HOME`，将 Gradle 加入 `PATH`。如果使用 Unity 自带的 NDK，可将 `ANDROID_NDK_HOME` 指向该目录。仓库未包含 Gradle Wrapper 启动脚本。

```sh
git clone https://github.com/zhaonanqiao/CivilizationSandbox-vibelab.git
cd CivilizationSandbox-vibelab
git switch --detach v1.5.0
gradle --version
gradle assembleRelease --no-parallel --max-workers=2 --no-configuration-cache -x lintVitalRelease
```

构建会跳过 IL2CPP 重编译。输出为 `launcher/build/outputs/apk/release/launcher-release.apk`。请配套使用同一版本的原生库、游戏资源和元数据。

部分第三方原生库的 ELF 段对齐为 4 KB，在要求 16 KB 对齐的设备上可能存在兼容性问题。

## 使用许可

允许非商业学习、运行、构建和修改。商业使用须事先取得书面许可。分享和第三方组件的条款见 [LICENSE](LICENSE)。
