# 04. Do not rename

Everything here crosses a boundary: host app code, the channel, the server, or data already
stored on users' devices. Renaming any of it breaks a running host app or wipes users'
downloads. Code identifiers that only point at these values can be renamed; the values cannot.

```
Safe:    private const val seasons_table = "seasons_table"   →  private const val GROUP_TABLE = "seasons_table"
Unsafe:  private const val seasons_table = "seasons_table"   →  ... = "groups_table"      (users lose the index)
```

## 1. Dart (host apps compile against these)

- Package name `dowplay` (`pubspec.yaml:1`).
- Import paths and class names listed in [02-dart-public-api.md](02-dart-public-api.md).
- Every `Dowplay` method name and parameter list (`lib/dowplay.dart:7-61`).
- Model field names and the JSON keys they map to.

## 2. Channel

- Channel name `"dowplay"`.
- The 13 method strings and every argument and result key in [03-channel-contract.md](03-channel-contract.md), including the misspelled `mediaRetrivalType` and `SeriseInfo`.

## 3. Plugin registration

| Name | Where it is pinned |
| --- | --- |
| Android package `com.dowplay.dowplay` | `pubspec.yaml:25`, `android/build.gradle:1`, `:29` |
| Android plugin class `DowplayPlugin` | `pubspec.yaml:26` |
| iOS/macOS/Linux plugin class `DowplayPlugin`, Windows `DowplayPluginCApi` | `pubspec.yaml:28-34` |
| iOS pod / Swift module name `dowplay` | `ios/dowplay.podspec:6`; host apps write `import dowplay` (`example/ios/Runner/AppDelegate.swift:3`) |
| iOS bundle id `org.cocoapods.dowplay` | `ios/Classes/Player/Extension.swift:5`. INFERENCE: CocoaPods derives it from the pod name; it is used to load the xibs and images. |

## 4. iOS public Swift API used by host app native code

The host `AppDelegate` touches these directly (`example/ios/Runner/AppDelegate.swift:16`, `:20`):

| Symbol | Declared at |
| --- | --- |
| `DownloadManager.backgroundCompletionHandler` | `ios/Classes/Managers/DownloadManager.swift:15` |
| `VideoPlayerViewController.orientationLock` | `ios/Classes/Player/VideoPlayerViewController.swift:26` |
| `DownloadManager.shared` | `ios/Classes/Managers/DownloadManager.swift:14` |
| `DownloadManager.saveDownloadStatus()` | `ios/Classes/Managers/DownloadManager.swift:366` |

The last two are not in the example. They were found in the main host app in production
(2026-12-12), whose `AppDelegate` calls `DownloadManager.shared.saveDownloadStatus()`.

The type names `DownloadManager` and `VideoPlayerViewController` are therefore public API too.

Host app check (main host app, 2026-12-12): its Android code references only
`com.dowplay.dowplay.DowplayPlugin`, from the generated `GeneratedPluginRegistrant`. Its iOS
code uses `import dowplay` and the four symbols above, nothing else.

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
| Database version | `1`. `onUpgrade` drops all tables and recreates them, so **raising the version deletes every user's download index**. | :25, :66-71 |
| Tables | `downloader_table`, `seasons_table`, `episodes_table` | :28-30 |
| Columns | `download_id`, `status`, `progress`, `video_path`, `name`, `media_type`, `media_id`, `media_data`, `episode_data`, `user_id`, `profile_id`, `season_id`, `episode_id`, `col_order` | :33-53 |
| Schema | `onCreate` (`CREATE TABLE` statements) | :60-62 |

Values stored in those columns:
- `media_type`: `"movie"` / `"series"`.
- `status`: `0` running, `1` paused, `2` failed, `3` successful (`DownloadManagerStatus.kt:6-10`).
- `progress`: fraction 0..1.
- `download_id`: the PRDownloader id. INFERENCE: PRDownloader computes it; a different PRDownloader could compute a different id for the same file.
- `media_data`: the raw JSON Flutter sent. Read back by key (`sub_title`, `url`, `info`, `media_group`), so those keys are stored contracts too.
- `episode_data`: Gson JSON of the episode model. Its keys are the `@SerializedName` values in `ItemMedia.kt` (was `EpisodeMedia.kt`).

Files:
- Directory `context.filesDir/downplay` (spelled `downplay`) (`DownloadCoordinator.kt:343`).
- The full path of each file is stored in `video_path` and used for playback and deletion.

## 7. iOS data on the device

Root: `Documents/DownloadCache` (`ios/Classes/Managers/FilesManager.swift:22-24`).

| Path under DownloadCache | Content | Code |
| --- | --- | --- |
| `movies/<sig>/<mediaId>.mp4` | movie file | `ios/Classes/Data Models/DownloadedMedia.swift:32` |
| `movies/<sig>/dmList.keeImportant` (+`.bak`, +`.corrupt`) | movie index | `ios/Classes/Managers/FilesManager.swift:560-566` |
| `series/<sig>/serise.keeinfo` (+`.bak`) | show index | `ios/Classes/Managers/FilesManager.swift:573-579` |
| `series/<sig>/<showId>/seasons.keeinfo` (+`.bak`) | season index | `ios/Classes/Managers/FilesManager.swift:584-591` |
| `series/<sig>/<showId>/<seasonId>/<episodeId>.mp4` | episode file | `ios/Classes/Data Models/DownloadedMedia.swift:24-29` |
| `series/<sig>/<showId>/<seasonId>/<episodeId>.keeinfo` | episode record | `ios/Classes/Data Models/DownloadedMedia.swift:41` |
| `<sig>/<taskId>.keetmp` | in-flight record | `ios/Classes/Managers/FilesManager.swift:310` |
| `<sig>/<taskId>.keeresume` | resume data | `ios/Classes/Managers/FilesManager.swift:367` |

- `<sig>` = `"<userID>_<profileID>"` (`ios/Classes/Data Models/HostAppSettings.swift:27-29`).
- `movies` / `series` come from `MediaType.version_3_value` (`ios/Classes/MediaManager.swift:166-173`).
- `taskId` = `"<mediaId>_<movies|series>_<sig>"` (`ios/Classes/Managers/DownloadManager.swift:107`).

UserDefaults (`.standard`):

| Key | Content | Code |
| --- | --- | --- |
| `<taskId>` | JSON of the payload Flutter sent | written `DownloadManager.swift:116` |
| `<episodeId>_series_group` | `MediaGroup` JSON | `ios/Classes/Data Models/MediaGroup.swift:57`, `:63` |
| `task_id_<taskIdentifier>` | legacy id from older builds, read and removed | `DownloadManager.swift:913`, `:922` |

Session and task identity:
- Background session id: `"<host bundle id>.background"` (`DownloadManager.swift:58`). iOS reattaches running downloads by this id after relaunch.
- `URLSessionTask.taskDescription` = `taskId + "\u{1F}" + mediaName` (`DownloadManager.swift:899`, `:904`). iOS persists it with the task.

Codable keys written to disk (changing a property name or raw value breaks decoding; Swift type names are not written):
- `DownloadedMedia`: `mediaId`, `mediaURL`, `mediaType`, `name`, `tempPath`, `group`, `data`, `progress`, `mediaRetrivalType`, `retrivalStatus` (`ios/Classes/Data Models/DownloadedMedia.swift:73-84`).
- `MediaGroup`: `showId`, `seasonId`, `episodeId`, `seasonName`, `showName`, `data` (`ios/Classes/Data Models/MediaGroup.swift:13-20`).
- `Info`: `name`, `id`, `data` (`ios/Classes/Managers/FilesManager.swift:597`).
- Raw values: `MediaType` `"movie"`/`"series"` (`ios/Classes/MediaManager.swift:153-155`), `MediaRetrivalType` (`ios/Classes/Data Models/DownloadedMedia.swift:10-15`).

## 8. iOS names resolved at runtime

- Nib names passed as strings: `"VideoPlayerViewController"` (`ios/Classes/MediaManager.swift:39`, `:72`), `"VideoPlayerSettingsViewController"` (`ios/Classes/Player/VideoPlayerViewController.swift:149`).
- `NibLoadable` uses the class name as the nib name (`ios/Classes/Player/Supportive/UIExtensions.swift:129`): `SettingsGroup`, `SettingsOptionView`.
- The xibs in `ios/Assets/` name their classes (`customClass`) and outlets/actions by Swift name. Renaming a class, outlet or `@IBAction` needs the matching xib edit.
- NotificationCenter names `"downloadTask_media"` and `"downloadTask_media_<taskId>"` (`DownloadManager.swift:757`, `:759`). INFERENCE: a host app could observe them.

## 9. Server

- Path `mobile/v4/watching/add`; form fields `profile_id`, `media_type`, `media_id`, `duration`, `time`.
- `media_type` sent for an episode is `"episode"` (Android `CustomPlayerActivity.kt:1163`, iOS `version_4_value` in `MediaManager.swift:157-164`).
- Default fallback URLs on iOS (`NetworkOperationsManager.swift:24`, `:46`).
