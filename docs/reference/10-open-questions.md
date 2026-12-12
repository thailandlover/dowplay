# 10. Open questions

Things the code cannot settle. Each needs a test on a device, or an answer from outside the
code, before a decision that depends on it.

| # | Question | Why it matters | How to settle |
| --- | --- | --- | --- |
| 1 | Does iOS `myArgs["start_at"] as? Float` succeed for every double Dart sends? (`ios/Classes/DowplayPlugin.swift:78`, `:141`) | If it fails, the play call answers `false` | Device test with several `start_at` values |
| 2 | Do the three xibs with `customModule="KeeCustomPlayer"` resolve their classes at runtime? (`ios/Assets/SettingsGroup.xib:14`, `SettingsOptionView.xib:14`, `VideoPlayerSettingsViewController.xib:10`) | Renaming those classes or fixing the module could change whether the settings panel loads | Open the settings panel in a build, before and after any change |
| 3 | Does any host app use iOS `public` types beyond the two in the example `AppDelegate`? | Decides which Swift names need a `typealias` | Answered for the main host app (2026-12-12): yes, also `DownloadManager.shared.saveDownloadStatus()`; added to [04](04-do-not-rename.md#4-ios-public-swift-api-used-by-host-app-native-code). Its Android code uses only `DowplayPlugin`. Other host apps: not checked. |
| 4 | Does any host app observe the NotificationCenter names `downloadTask_media*`? | They would be a contract | Search the host apps |
| 5 | Which Kotlin / AGP / Gradle / minSdk / iOS target / Flutter versions do the host apps use? | Sets the ceiling for every upgrade in [07](07-dependencies.md) | Answered for one host app in production (2026-12-12): Flutter 3.47.7, AGP 8.11.1, Kotlin 2.2.20, Gradle 8.14.3, compileSdk 36, targetSdk 35, minSdk 26, iOS 15.0; it depends on dowplay through git (`ref: v-0.0.7`). Other host apps: not yet known. |
| 6 | How does PRDownloader compute its download id, and does its own database change between versions? | `download_id` is stored in SQLite | Read the PRDownloader source for the target version |
| 7 | Does the Android `rootProject.allprojects { repositories { jcenter() } }` block still resolve on current Gradle? | Could break host builds | Build a host app with the current Gradle |
| 8 | Why did the first `start_download_episode` in the first simulator session return without starting anything, when the same tap worked after a relaunch? ([baseline](baseline/ios-simulator.md#first-session-note)) | A silent no-op loses a user's download request | `DownloadManager.startDownload` returns nil without a trace when `!configed`, when `sessionIsInvalid`, or on a duplicate (`ios/Classes/Managers/DownloadManager.swift:105-112`). Reproduce on a fresh install with logging |
