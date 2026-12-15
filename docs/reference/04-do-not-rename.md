# 04. Do not rename

Everything here crosses a boundary: host app code, the channel, the server, or data already
stored on users' devices. Renaming any of it breaks a running host app or wipes users'
downloads. Code identifiers that only point at these values can be renamed; the values cannot.

```
Safe:    private const val seasons_table = "seasons_table"   →  private const val GROUP_TABLE = "seasons_table"
Unsafe:  private const val seasons_table = "seasons_table"   →  ... = "groups_table"      (users lose the index)
```

## 1. Dart (host apps compile against these)

- Package name `basoma_vid` (`pubspec.yaml:1`). Renamed from `dowplay` in 0.1.0 (owner's decision,
  2026-12-15); host apps change their dependency and imports once ([MIGRATION.md](../MIGRATION.md#package-name-in-010-required)).
- Import paths and class names listed in [02-dart-public-api.md](02-dart-public-api.md).
- Every `Dowplay` method name and parameter list (`lib/dowplay.dart:7-61`).
- Model field names and the JSON keys they map to.

## 2. Channel

- Channel name `"dowplay"`.
- The 13 method strings and every argument and result key in [03-channel-contract.md](03-channel-contract.md), including the misspelled `mediaRetrivalType` and `SeriseInfo`.

## 3. Plugin registration

| Name | Where it is pinned |
| --- | --- |
| Android package `com.dowplay.dowplay` | `pubspec.yaml:28`, `android/build.gradle:1`, `:29` |
| Android plugin class `DowplayPlugin` | `pubspec.yaml:29` |
| iOS plugin class `DowplayPlugin` | `pubspec.yaml:31` (macOS, Linux and Windows were removed on 2026-12-15) |
| iOS pod / Swift module name `basoma_vid` (was `dowplay`, renamed with the package) | `ios/basoma_vid.podspec:6`; host apps write `import basoma_vid` (`example/ios/Runner/AppDelegate.swift:3`) |
| iOS bundle id `org.cocoapods.basoma-vid` | `ios/Classes/Player/Extension.swift:5`; used to load the xibs and images. FACT: CocoaPods sets `org.cocoapods.${PRODUCT_NAME:rfc1034identifier}`, which writes the `_` of the pod name as `-` (seen in the built `basoma_vid.framework/Info.plist`). It must follow any pod rename, or the player cannot load its screens. |

## 4. iOS public Swift API used by host app native code

The host `AppDelegate` touches these directly (`example/ios/Runner/AppDelegate.swift:16`, `:20`):

| Symbol | Declared at |
| --- | --- |
| `DownloadManager.backgroundCompletionHandler` | `ios/Classes/Managers/DownloadManager.swift:15` |
| `VideoPlayerViewController.orientationLock` | `ios/Classes/Player/VideoPlayerViewController.swift:26` |
| `DownloadManager.shared` | `ios/Classes/Managers/DownloadManager.swift:14` |
| `DownloadManager.saveDownloadStatus()` | `ios/Classes/Managers/DownloadManager.swift:365` |

The last two are not in the example. They were found in the main host app in production
(2026-12-12), whose `AppDelegate` calls `DownloadManager.shared.saveDownloadStatus()`.

The type names `DownloadManager` and `VideoPlayerViewController` are therefore public API too.

Host app check (main host app, 2026-12-12): its Android code references only
`com.dowplay.dowplay.DowplayPlugin`, from the generated `GeneratedPluginRegistrant`. Its iOS
code uses `import dowplay` (now `import basoma_vid`) and the four symbols above, nothing else.

## 5. Android manifest components

| Name | Where |
| --- | --- |
| `com.dowplay.dowplay.CustomPlayerActivity` | `android/src/main/AndroidManifest.xml:43-53` |
| `com.dowplay.dowplay.DownloadService` | `android/src/main/AndroidManifest.xml:54-58` |
| Theme `Theme.CustomPlayerActivity` | `android/src/main/res/values/themes.xml:3` |

INFERENCE: the manifest merges into the host app, so renaming these changes the merged host manifest.

## 6. Android data on the device

SQLite (`android/src/main/java/com/dowplay/dowplay/DatabaseHelper.kt`):

| Item | Value | Line |
| --- | --- | --- |
| Database name | `downloader_db` | :24 |
| Database version | `1`. `onUpgrade` is empty since 2026-12-14 (B9; it used to drop all tables). Raising the version needs a migration step in `onUpgrade` (`if (oldVersion < 2) { ... }`), never a drop. | :25, :65-70 |
| Tables | `downloader_table`, `seasons_table`, `episodes_table` | :28-30 |
| Columns | `download_id`, `status`, `progress`, `video_path`, `name`, `media_type`, `media_id`, `media_data`, `episode_data`, `user_id`, `profile_id`, `season_id`, `episode_id`, `col_order` | :33-53 |
| Schema | `onCreate` (`CREATE TABLE` statements) | :60-62 |

Values stored in those columns:
- `media_type`: `"movie"` / `"series"`.
- `status`: `0` running, `1` paused, `2` failed, `3` successful (`DownloadManagerStatus.kt:5-8`).
- `progress`: fraction 0..1.
- `download_id`: the PRDownloader id. INFERENCE: PRDownloader computes it; a different PRDownloader could compute a different id for the same file.
- `media_data`: the raw JSON Flutter sent. Read back by key (`sub_title`, `url`, `info`, `media_group`), so those keys are stored contracts too.
- `episode_data`: Gson JSON of the episode model. Its keys are the `@SerializedName` values in `ItemMedia.kt` (was `EpisodeMedia.kt`).

Files:
- Directory `context.filesDir/downplay` (spelled `downplay`) (`DownloadCoordinator.kt:182`).
- The full path of each file is stored in `video_path` and used for playback and deletion.

## 7. iOS data on the device

Root: `Documents/DownloadCache` (`ios/Classes/Managers/FilesManager.swift:22-24`).

| Path under DownloadCache | Content | Code |
| --- | --- | --- |
| `movies/<sig>/<mediaId>.mp4` | movie file | `ios/Classes/Data Models/DownloadedMedia.swift:32` |
| `movies/<sig>/dmList.keeImportant` (+`.bak`, +`.corrupt`) | movie index | `ios/Classes/Managers/FilesManager.swift:559-565` |
| `series/<sig>/serise.keeinfo` (+`.bak`) | show index | `ios/Classes/Managers/FilesManager.swift:572-578` |
| `series/<sig>/<showId>/seasons.keeinfo` (+`.bak`) | season index | `ios/Classes/Managers/FilesManager.swift:583-590` |
| `series/<sig>/<showId>/<seasonId>/<episodeId>.mp4` | episode file | `ios/Classes/Data Models/DownloadedMedia.swift:24-29` |
| `series/<sig>/<showId>/<seasonId>/<episodeId>.keeinfo` | episode record | `ios/Classes/Data Models/DownloadedMedia.swift:41` |
| `<sig>/<taskId>.keetmp` | in-flight record | `ios/Classes/Managers/FilesManager.swift:310` |
| `<sig>/<taskId>.keeresume` | resume data | `ios/Classes/Managers/FilesManager.swift:367` |

- `<sig>` = `"<userID>_<profileID>"` (`ios/Classes/Data Models/HostAppSettings.swift:26-28`).
- `movies` / `series` come from `MediaType.version_3_value` (`ios/Classes/MediaManager.swift:151-158`).
- `taskId` = `"<mediaId>_<movies|series>_<sig>"` (`ios/Classes/Managers/DownloadManager.swift:106`).

UserDefaults (`.standard`):

| Key | Content | Code |
| --- | --- | --- |
| `<taskId>` | JSON of the payload Flutter sent | written `DownloadManager.swift:115` |
| `<episodeId>_series_group` | `MediaGroup` JSON | `ios/Classes/Data Models/MediaGroup.swift:57`, `:63` |
| `task_id_<taskIdentifier>` | legacy id from older builds, read and removed | `DownloadManager.swift:912`, `:921` |

Session and task identity:
- Background session id: `"<host bundle id>.background"` (`DownloadManager.swift:57`). iOS reattaches running downloads by this id after relaunch.
- `URLSessionTask.taskDescription` = `taskId + "\u{1F}" + mediaName` (`DownloadManager.swift:898`, `:903`). iOS persists it with the task.

Codable keys written to disk (changing a property name or raw value breaks decoding; Swift type names are not written):
- `DownloadedMedia`: `mediaId`, `mediaURL`, `mediaType`, `name`, `tempPath`, `group`, `data`, `progress`, `mediaRetrivalType`, `retrivalStatus` (`ios/Classes/Data Models/DownloadedMedia.swift:73-84`).
- `MediaGroup`: `showId`, `seasonId`, `episodeId`, `seasonName`, `showName`, `data` (`ios/Classes/Data Models/MediaGroup.swift:13-20`).
- `Info`: `name`, `id`, `data` (`ios/Classes/Managers/FilesManager.swift:596`).
- Raw values: `MediaType` `"movie"`/`"series"` (`ios/Classes/MediaManager.swift:138-140`), `MediaRetrivalType` (`ios/Classes/Data Models/DownloadedMedia.swift:10-15`).

## 8. iOS names resolved at runtime

- Nib names passed as strings: `"VideoPlayerViewController"` (`ios/Classes/MediaManager.swift:39`, `:72`), `"VideoPlayerSettingsViewController"` (`ios/Classes/Player/VideoPlayerViewController.swift:146`).
- `NibLoadable` uses the class name as the nib name (`ios/Classes/Player/Supportive/UIExtensions.swift:126`): `SettingsGroup`, `SettingsOptionView`.
- The xibs in `ios/Assets/` name their classes (`customClass`) and outlets/actions by Swift name. Renaming a class, outlet or `@IBAction` needs the matching xib edit.
- NotificationCenter names `"downloadTask_media"` and `"downloadTask_media_<taskId>"` (`DownloadManager.swift:756`, `:758`). INFERENCE: a host app could observe them.

## 9. Server

- Path `mobile/v4/watching/add`; form fields `profile_id`, `media_type`, `media_id`, `duration`, `time`.
- `media_type` sent for an episode is `"episode"` (Android `CustomPlayerActivity.kt:994`, iOS `version_4_value` in `MediaManager.swift:142-149`).
- Default fallback URLs on iOS (`NetworkOperationsManager.swift:24`, `:46`).
