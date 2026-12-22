# Local Video Player (Native Android)

[中文](README.md) | [English](README.en.md)

A local video player app built with Kotlin and Jetpack Compose. It supports switching between hardware and software decoding, double-tap seek on the left/right screen halves (5s / 10s configurable), multiple playback speeds, adaptive fullscreen, and MediaStore local video scanning.

## Screenshots (coming soon)

Real app screenshots are still to be added; this section is a placeholder and
does not use mock images in place of actual device captures. Planned shots:

- Video list screen: local videos with title, duration, resolution / size, thumbnails
- Player screen: video surface and controls (progress, speed, fullscreen)
- Settings screen: default decoder, double-tap seek seconds, default speed

See [docs/screenshots/README.md](docs/screenshots/README.md) for the checklist
and capture notes. Images will live in `docs/screenshots/` and be linked here.

## Release Builds

| Version | Notes | APK |
| --- | --- | --- |
| [v1.2](https://github.com/weapon111/android-video-player-public/releases/tag/v1.2) | Final Media3 hardware + libVLC software build; ABIs: arm64-v8a, armeabi-v7a; 96,519,063 bytes | `android-video-player-final.apk` |
| [v1.2-arm64](https://github.com/weapon111/android-video-player-public/releases/tag/v1.2-arm64) | Slim build, arm64-v8a only, 32-bit libVLC removed; 63,324,934 bytes; incompatible with 32-bit devices | `android-video-player-arm64.apk` |
| [v1.1](https://github.com/weapon111/android-video-player-public/releases/tag/v1.1) | Historical Media3-only hardware build, no libVLC packaged; 20,698,940 bytes | `VideoPlayerApp-debug.apk` |

## 1. Feature List

| Requirement | Implementation |
| --- | --- |
| Hardware / software decoder selectable and switchable in the UI | `player/DecoderType.kt`, `player/PlayerEngineFactory.kt`; default decoder chosen on the settings screen |
| Double-tap left half to rewind, right half to forward; seek seconds 5 / 10 configurable | Gesture layer in `ui/player/PlayerScreen.kt`; settings screen `ui/settings/SettingsScreen.kt` |
| Speed menu 0.5 / 0.75 / 1 / 1.25 / 1.5 / 2 | `util/PlayerConstants.kt`; speed dropdown on the player screen |
| Adaptive aspect ratio + fullscreen switch (portrait/landscape, system bars) | `PlayerView` `RESIZE_MODE_FIT`; orientation and system bar state change on fullscreen toggle |
| Scan local videos: title, duration, resolution / size, thumbnail | `data/VideoRepository.kt` (`MediaStore.Video`) |
| Play / pause, progress drag, current / total duration, fullscreen button, gestures | Custom control layer on the player screen |
| Persisted settings | `data/SettingsRepository.kt` (Jetpack DataStore Preferences) |

## 2. Tech Stack

- Language: Kotlin 2.1.0, JVM target 17
- UI: Jetpack Compose (Material3, Compose BOM 2024.12.01)
- Player: AndroidX Media3 ExoPlayer 1.5.1 (hardware decoding via Android MediaCodec)
- Navigation: Navigation Compose 2.8.5
- Storage: DataStore Preferences 1.1.1
- minSdk 26, compileSdk / targetSdk = 36 (Android 16 / API 36)

## 3. Project Structure

```
VideoPlayerApp/
├── settings.gradle.kts              # Repository and module inclusion
├── build.gradle.kts                 # Root plugin declarations (apply false)
├── gradle.properties
├── gradle/wrapper/gradle-wrapper.properties
├── app/
│   ├── build.gradle.kts             # Module dependencies, SDK versions, Compose flags
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/videoplayer/
│       │   ├── MainActivity.kt              # Compose entry Activity
│       │   ├── VideoPlayerApp.kt            # Application
│       │   ├── data/                        # Data layer
│       │   │   ├── VideoItem.kt             # Video item model
│       │   │   ├── VideoRepository.kt       # MediaStore scan + thumbnails
│       │   │   ├── SettingsState.kt         # Settings state model
│       │   │   └── SettingsRepository.kt    # DataStore persistence
│       │   ├── player/                      # Player engine layer
│       │   │   ├── DecoderType.kt           # Hardware / software decoder enum
│       │   │   ├── PlayerEngine.kt          # Unified engine interface
│       │   │   ├── PlaybackState.kt         # Unified playback state
│       │   │   ├── Media3ExoEngine.kt       # Hardware engine (ExoPlayer + MediaCodec)
│       │   ├── SoftDecoderEngine.kt         # Software engine (libVLC / CPU decoding)
│       │   └── PlayerEngineFactory.kt       # Create engine by decoder type
│       │   ├── viewmodel/                   # List / Player / Settings ViewModels
│       │   ├── ui/
│       │   │   ├── navigation/             # Routes
│       │   │   ├── list/                    # Video list screen
│       │   │   ├── player/                  # Player screen (gestures, speed, fullscreen)
│       │   │   ├── settings/               # Settings screen
│       │   │   └── theme/                   # Theme colors
│       │   └── util/                        # Constants, formatting, permission helpers
│       └── res/                             # Strings, theme, launcher icon
```

## 4. Build Prerequisites

1. **JDK 17** (the JBR 17 bundled with Android Studio works; configure `JAVA_HOME` to JDK 17 on the command line).
2. **Android Studio**: Ladybug (2024.2) or newer recommended.
3. **Android SDK**: Platform 36 (API 36) and matching Build-Tools; install in the SDK Manager.
4. **Gradle**: Wrapper pins 8.11.1 (Android Studio downloads the distribution automatically on first open; install Gradle 8.11+ locally for command-line builds).
5. Network access to Google Maven (`dl.google.com`) and Maven Central.

### Build Steps

1. Open the `VideoPlayerApp/` directory in Android Studio (recognized as a Gradle project).
2. Wait for Sync to finish; install Platform 36 in the SDK Manager if prompted.
3. Use **Build → Build Bundle(s) / APK(s) → Build APK(s)**; the output is
   `app/build/outputs/apk/debug/app-debug.apk`.

Command line (Gradle 8.11+ and SDK already installed):

```bash
# From the project root
gradle assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

> Note: this project does not commit the binary `gradle/wrapper/gradle-wrapper.jar`; Android Studio restores it automatically. For a first command-line build, run `gradle wrapper` to generate the wrapper jar.

## 5. Decoder Engines

### Hardware decoding (available by default)

`Media3ExoEngine` is based on Media3 ExoPlayer. Its renderer factory (`DefaultRenderersFactory`) uses Android MediaCodec hardware decoding by default; decoder fallback is enabled (`setEnableDecoderFallback(true)`) so unsupported formats can fall back to platform renderers.

### Software decoding (libVLC / CPU decoding)

`SoftDecoderEngine` is based on `org.videolan.android:libvlc-all`; the CPU decodes audio and video. A libVLC player cannot be bound directly to Media3's `PlayerView`, so the engine creates a `VLCVideoLayout` internally and exposes it through `PlayerEngine.renderView` for the player screen. Play, pause, seek, speed, and progress are mapped to the LibVLC `MediaPlayer`.

- Software decoding relies on the CPU; at the same resolution it usually uses more resources and may have lower frame smoothness than hardware decoding. Its advantage is compatibility that is not limited by the device's hardware decoders.
- The current APK packages only the real-device ARM ABIs `arm64-v8a` and `armeabi-v7a`; x86 / x86_64 are excluded in `ndk.abiFilters`.
- libVLC is licensed under LGPL 2.1; keep the corresponding license notice when distributing a Release build.

## 6. Permissions

- Android 13 (API 33) and above: `READ_MEDIA_VIDEO` (runtime permission).
- Android 12 (API 32) and below: `READ_EXTERNAL_STORAGE` (`maxSdkVersion=32`).
- Videos are accessed through MediaStore Content URIs, adapted to scoped storage; file paths are not read or written directly.
- This app plays local videos only and does not request network permission.

## 7. Settings (DataStore Persisted)

| Setting | Values | Description |
| --- | --- | --- |
| Default decoder | Hardware (MediaCodec) / Software (libVLC / CPU) | Engine created with this choice next time the player screen opens |
| Double-tap rewind / forward seconds | 5s / 10s | Double-tap left half rewinds, right half forwards by the selected seconds |
| Default playback speed | 0.5 / 0.75 / 1 / 1.25 / 1.5 / 2 | Initial speed when entering the player; can be changed temporarily in the menu during playback |

## 8. Known Limitations

- The software (libVLC) path has its engine and video layout wired in; the cloud host has no real device or logcat, so actual playback on a device has not been verified.
- List thumbnails are loaded through `ContentResolver.loadThumbnail` on Android Q (API 29) and above; older versions show a placeholder icon.
- Background playback, picture-in-picture, subtitles, audio track switching, and network streaming are not implemented (this project targets local video files).

## 9. Build Record

This project was verified with a command-line build on Linux:

- JDK: Temurin 17.0.21 (JDK 17)
- Android SDK: Platform 36 (API 36), Build-Tools 36.0.0, Platform-Tools
- Gradle: 8.11.1
- Command: `gradle :app:assembleDebug`
- Result: **BUILD SUCCESSFUL**; output `app/build/outputs/apk/debug/app-debug.apk` (Debug APK)
- Package name: `com.example.videoplayer`, minSdk 26, targetSdk / compileSdk 36

Notes:

- The Debug APK includes libVLC native libraries and debug information, so it is noticeably larger than a Media3-only package; a Release build can be shrunk further with `minifyEnabled` and ABI splits.
- The software (libVLC) path is wired into the code; actual device playback remains to be verified because the cloud host has no real device or logcat.
- If a local command-line build reports a missing SDK, set `sdk.dir=/path/to/Android/Sdk` in `local.properties` (this file is not committed to version control).
