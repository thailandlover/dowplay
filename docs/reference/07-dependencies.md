# 07. Dependencies and build settings

Upgrading is only allowed if a host app that builds today still builds after it updates
dowplay. A setting that raises a **minimum on the host** (Kotlin, AGP, Gradle, minSdk, iOS
deployment target, Dart/Flutter SDK) breaks hosts that are below it. Those need a decision
before they change.

## Dart (`pubspec.yaml`)

| Item | Value | Line | Reaches host apps? |
| --- | --- | --- | --- |
| Dart SDK | `>=2.19.2 <3.0.0` | :7 | Yes (resolution) |
| Flutter | `>=2.5.0` | :8 | Yes (resolution) |
| `plugin_platform_interface` | `^2.1.8` | :13 | Yes |
| `flutter_lints` (dev) | `^6.0.0` | :18 | No (dev dependencies stay in this package) |

## Android (`android/build.gradle`)

| Item | Value | Line | Used by | Upgrade risk |
| --- | --- | --- | --- | --- |
| AGP (buildscript classpath) | `8.4.1` | :13 | build | INFERENCE: the host's AGP is what actually builds the app |
| Kotlin plugin | no version here | :26 | build | The version comes from the host (example: `2.2.20`, `example/android/settings.gradle:23`) |
| `compileSdk` | `36` (was `34`; raised in batch 3.1 because media3 1.11.1 needs 36 and `androidx.core` 1.16.0 needs 35) | :30 | build only; `minSdk 26` unchanged | |
| `minSdk` | `26` | :45 | build | **Raising it breaks hosts with a lower minSdk** |
| Java / JVM target | `17` | :37-41 | build | |
| `viewBinding` | `true` | :33 | layouts → binding classes | |
| Repositories | `google()`, `mavenCentral()`, `jitpack.io`, `jcenter()` | :5-10, :17-24, :49-54 | | `rootProject.allprojects` (:17-24) adds these repositories to the **host's** root project. `jcenter()` is read-only/sunset (INFERENCE). |
| `androidx.appcompat:appcompat` | `1.8.0` (was `1.6.1`, batch 3.1) | :57 | `CustomPlayerActivity` (AppCompatActivity) | low |
| `com.google.android.material:material` | `1.14.0` (was `1.9.0`, batch 3.1) | :58 | themes in `res/values/themes.xml` | low |
| `androidx.constraintlayout:constraintlayout` | `2.2.2` (was `2.1.4`, batch 3.1) | :59 | `activity_custom_player.xml` | low |
| `androidx.media3:media3-exoplayer` / `-ui` / `-exoplayer-dash` | `1.11.1` (`mediaVersion`, :48; was `1.4.1`, batch 3.1) | :61-63 | the whole player | **medium**: player behaviour, deprecated APIs (`DefaultDataSourceFactory`, `CustomPlayerActivity.kt:97`), `@UnstableApi` surface |
| `com.google.code.gson:gson` | `2.15.0` (was `2.10.1`, batch 3.1) | :66 | all JSON parsing, models | low; `@SerializedName` keys must stay |
| `com.squareup.retrofit2:retrofit` + `converter-gson` | `2.12.0` (was `2.9.0`, batch 3.1; still OkHttp 3.14.9) | :68-69 | watch-time call | low |
| `com.github.MindorksOpenSource:PRDownloader` | `v0.6.0` (JitPack; kept on purpose in batch 3.1, owner's decision) | :73 | the whole download engine | **high**: its download ids are stored in the app's SQLite `download_id`, and it keeps its own database (`setDatabaseEnabled(true)`, `DownloadService.kt:61`). Replacing or upgrading it changes download behaviour. |

## iOS (`ios/basoma_vid.podspec`)

| Item | Value | Line |
| --- | --- | --- |
| Pod name | `basoma_vid` (was `dowplay`) | :6 |
| Version | `0.0.4` | :7 |
| Dependencies | `Flutter` only | :17 |
| Resources | `Assets/*.xcassets`, `Assets/*.xib` (plain `resources`, not `resource_bundles`) | :18 |
| Deployment target | iOS `15.0` (**raising it breaks hosts below it**) | :19 |
| Swift version | `5.0` | :23 |

No third-party pods. System frameworks only (UIKit, AVKit, AVFoundation, MediaPlayer, Network).

## Example app (not shipped to hosts)

- AGP `8.11.1`, Kotlin `2.2.20` (`example/android/settings.gradle:22-23`), Gradle `8.14.3`
  (`example/android/gradle/wrapper/gradle-wrapper.properties:5`).
