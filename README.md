# 本地视频播放器（原生 Android）

[中文](README.md) | [English](README.en.md)

Kotlin + Jetpack Compose 实现的本地视频播放器 App，支持硬解 / 软解引擎切换、双击左右分区快退快进（5 秒 / 10 秒可设）、多档倍速、自适应全屏、MediaStore 本地视频扫描。

## 截图（待补充）

真实应用截图尚待补充，此处先预留位置，不使用示意图冒充实机画面。计划补齐：

- 视频列表页：本地视频列表（标题、时长、分辨率 / 大小、缩略图）
- 播放页：播放画面与控制层（进度、倍速、全屏）
- 设置页：默认解码器、双击跳转秒数、默认倍速

待补清单与拍摄建议见 [docs/screenshots/README.md](docs/screenshots/README.md)，
补图后图片将放在 `docs/screenshots/` 并在此处引用。

## Release 安装包

| 版本 | 说明 | APK |
| --- | --- | --- |
| [v1.2](https://github.com/weapon111/android-video-player-public/releases/tag/v1.2) | Media3 硬解 + libVLC 软解最终版；ABI：arm64-v8a、armeabi-v7a；96,519,063 字节 | `android-video-player-final.apk` |
| [v1.2-arm64](https://github.com/weapon111/android-video-player-public/releases/tag/v1.2-arm64) | 精简版，仅 arm64-v8a，移除 32 位 libVLC；63,324,934 字节；32 位机型不兼容 | `android-video-player-arm64.apk` |
| [v1.1](https://github.com/weapon111/android-video-player-public/releases/tag/v1.1) | 历史版，仅 Media3 硬解，未打包 libVLC；20,698,940 字节 | `VideoPlayerApp-debug.apk` |

## 一、功能清单

| 需求 | 实现位置 |
| --- | --- |
| 硬解 / 软解可选，界面切换 | `player/DecoderType.kt`、`player/PlayerEngineFactory.kt`，设置页选择默认解码器 |
| 双击左半屏后退、右半屏前进；跳转秒数 5 / 10 可设 | `ui/player/PlayerScreen.kt` 手势层；设置页 `ui/settings/SettingsScreen.kt` |
| 倍速菜单 0.5 / 0.75 / 1 / 1.25 / 1.5 / 2 | `util/PlayerConstants.kt`、播放页倍速下拉菜单 |
| 自适应宽高比 + 全屏切换（横竖屏、系统栏） | `PlayerView` `RESIZE_MODE_FIT`；全屏状态切换方向与系统栏 |
| 扫描本地视频：标题、时长、分辨率 / 大小、缩略图 | `data/VideoRepository.kt`（MediaStore.Video） |
| 播放 / 暂停、进度拖动、当前 / 总时长、全屏按钮、手势 | 播放页自定义控制层 |
| 设置持久化 | `data/SettingsRepository.kt`（Jetpack DataStore Preferences） |

## 二、技术栈

- 语言：Kotlin 2.1.0，JVM Target 17
- UI：Jetpack Compose（Material3、Compose BOM 2024.12.01）
- 播放器：AndroidX Media3 ExoPlayer 1.5.1（硬解走 Android MediaCodec）
- 导航：Navigation Compose 2.8.5
- 存储：DataStore Preferences 1.1.1
- 最低 SDK 26，compileSdk / targetSdk = 36（Android 16 / API 36）

## 三、目录结构

```
VideoPlayerApp/
├── settings.gradle.kts              # 仓库与工程包含配置
├── build.gradle.kts                 # 根工程插件声明（apply false）
├── gradle.properties
├── gradle/wrapper/gradle-wrapper.properties
├── app/
│   ├── build.gradle.kts             # 模块依赖、SDK 版本、Compose 开关
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/videoplayer/
│       │   ├── MainActivity.kt              # Compose 入口 Activity
│       │   ├── VideoPlayerApp.kt            # Application
│       │   ├── data/                        # 数据层
│       │   │   ├── VideoItem.kt             # 视频条目模型
│       │   │   ├── VideoRepository.kt       # MediaStore 扫描 + 缩略图
│       │   │   ├── SettingsState.kt        # 设置状态模型
│       │   │   └── SettingsRepository.kt  # DataStore 持久化
│       │   ├── player/                      # 播放器引擎层
│       │   │   ├── DecoderType.kt           # 硬解 / 软解枚举
│       │   │   ├── PlayerEngine.kt          # 统一引擎接口
│       │   │   ├── PlaybackState.kt         # 统一播放状态
│       │   │   ├── Media3ExoEngine.kt      # 硬解引擎（ExoPlayer + MediaCodec）
│       │   │   ├── SoftDecoderEngine.kt     # 软解引擎（libVLC / CPU 解码）
│       │   │   └── PlayerEngineFactory.kt   # 按解码方式创建引擎
│       │   ├── viewmodel/                   # List / Player / Settings ViewModel
│       │   ├── ui/
│       │   │   ├── navigation/             # 路由
│       │   │   ├── list/                    # 视频列表页
│       │   │   ├── player/                   # 播放页（手势、倍速、全屏）
│       │   │   ├── settings/               # 设置页
│       │   │   └── theme/                   # 主题配色
│       │   └── util/                        # 常量、格式化、权限工具
│       └── res/                             # 字符串、主题、启动图标
```

## 四、构建前提

1. **JDK 17**（Android Studio 自带 JBR 17 即可；命令行需配置 `JAVA_HOME` 指向 JDK 17）。
2. **Android Studio**：建议 Ladybug（2024.2）或更新版本。
3. **Android SDK**：Platform 36（API 36）、对应 Build-Tools；SDK Manager 中安装。
4. **Gradle**：Wrapper 指定 8.11.1（首次打开 Android Studio 会自动下载发行版；命令行需本机安装 Gradle 8.11+）。
5. 网络可访问 Google Maven（`dl.google.com`）与 Maven Central。

### 编译步骤

1. 用 Android Studio 打开 `VideoPlayerApp/` 目录（识别为 Gradle 工程）。
2. 等待 Sync 完成；若提示 SDK 缺失，在 SDK Manager 安装 Platform 36。
3. 菜单 **Build → Build Bundle(s) / APK(s) → Build APK(s)**，产物位于
   `app/build/outputs/apk/debug/app-debug.apk`。

命令行（已安装 Gradle 8.11+ 与 SDK）：

```bash
# 在工程根目录
gradle assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

> 说明：本工程未提交 `gradle/wrapper/gradle-wrapper.jar`（二进制），Android Studio 打开工程时会自动补全；命令行首次构建可先执行 `gradle wrapper` 生成 wrapper jar。

## 五、解码引擎说明

### 硬解（默认可用）

`Media3ExoEngine` 基于 Media3 ExoPlayer，渲染器工厂 `DefaultRenderersFactory` 默认调用 Android
MediaCodec 硬件解码；开启了解码器回退（`setEnableDecoderFallback(true)`），个别格式硬解不可用时可回退到平台渲染器。

### 软解（libVLC / CPU 解码）

`SoftDecoderEngine` 基于 `org.videolan.android:libvlc-all`，由 CPU 完成音视频解码。libVLC 的播放器
不能直接绑定 Media3 的 `PlayerView`，因此引擎内部创建 `VLCVideoLayout`，通过 `PlayerEngine.renderView`
交给播放页展示；播放、暂停、跳转、倍速和进度都映射到 LibVLC `MediaPlayer`。

- 软解依赖 CPU，同分辨率下通常比硬解更耗资源、帧速度可能更低；优势是兼容性不受设备硬件解码器限制。
- 当前 APK 只打包 `arm64-v8a` 与 `armeabi-v7a` 两个真机 ARM ABI；x86 / x86_64 已在 `ndk.abiFilters` 中排除。
- libVLC 采用 LGPL 2.1 许可证；分发 Release 包时需保留对应许可声明。

## 六、权限说明

- Android 13（API 33）及以上：`READ_MEDIA_VIDEO`（运行时权限）。
- Android 12（API 32）及以下：`READ_EXTERNAL_STORAGE`（`maxSdkVersion=32`）。
- 全程通过 MediaStore Content Uri 访问视频，适配分区存储，不直接读写文件路径。
- 本 App 仅播放本地视频，未申请网络权限。

## 七、设置项（DataStore 持久化）

| 设置项 | 取值 | 说明 |
| --- | --- | --- |
| 默认解码器 | 硬解（MediaCodec）/ 软解（libVLC / CPU） | 下次进入播放页按此创建引擎 |
| 双击快退 / 快进秒数 | 5 秒 / 10 秒 | 双击左半屏后退、右半屏前进对应秒数 |
| 默认播放倍速 | 0.5 / 0.75 / 1 / 1.25 / 1.5 / 2 | 进入播放页的初始倍速，播放中可在菜单临时切换 |

## 八、已知限制

- 软解（libVLC）路径已接入引擎与画面布局；云主机无真机与 logcat，软解实际播放效果尚未在设备上验证。
- 列表缩略图在 Android Q（API 29）以上通过 `ContentResolver.loadThumbnail` 加载；更低版本显示占位图标。
- 未实现后台播放、画中画、字幕、音轨切换、网络流媒体地址播放（当前面向本地视频文件）。

## 九、构建记录

本工程已在 Linux 环境完成命令行编译验证：

- JDK：Temurin 17.0.21（JDK 17）
- Android SDK：Platform 36（API 36）、Build-Tools 36.0.0、Platform-Tools
- Gradle：8.11.1
- 命令：`gradle :app:assembleDebug`
- 结果：**BUILD SUCCESSFUL**，产物 `app/build/outputs/apk/debug/app-debug.apk`（Debug 包）
- 包名：`com.example.videoplayer`，minSdk 26，targetSdk / compileSdk 36

说明：

- Debug 包含 libVLC 原生库与调试信息，体积明显大于纯 Media3 包；Release 包可通过 `minifyEnabled`、ABI Split 进一步缩小。
- 软解（libVLC）路径已接入代码；云主机无真机与 logcat，设备上的实际播放效果待验证。
- 若在本机命令行构建报 SDK 缺失，请在 `local.properties` 中指定
  `sdk.dir=/path/to/Android/Sdk`（该文件不纳入版本管理）。
