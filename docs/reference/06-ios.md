# 06. iOS

Source: `ios/Classes/` (`I/` below). Resources: `ios/Assets/` (4 xibs + `Assets.xcassets`).

## Files and types

| File | Declares | Role |
| --- | --- | --- |
| `DowplayPlugin.swift` | `public class DowplayPlugin` (`I/DowplayPlugin.swift:4`) | Channel entry point and dispatch. Finds the presenter through the key window of `connectedScenes` (:15-21). |
| `MediaManager.swift` (was `MeidaManager.swift`, batch 1.4) | `public class MediaManager` (:12), `enum MediaAction` (:129), `enum MediaType: String, Codable` (:138) | Opens the player and waits for it to close. `MediaType` holds the stored raw values. |
| `Data Models/DownloadedMedia.swift` | `enum MediaRetrivalType` (:10), `public struct DownloadedMedia: Codable` (:17), `ItemGroup` (:183, was `Season`, kept as a deprecated `typealias` at :188, batch 2.2), `MediaSortKey` (:191), `OrderType` (:196), `extension [DownloadedMedia]` (:201) | Download record and list entry. |
| `Data Models/MediaGroup.swift` | `public struct MediaGroup: Codable` (:11) | Show/season/episode identity; stored in UserDefaults. |
| `Data Models/HostAppSettings.swift` | `public struct HostAppSettings` (:11) | User, language, API base URL and version. |
| `Data Models/UserSession.swift` (was `KeeUser.swift`, batch 1.7) | `public struct UserSession` (:11); deprecated `typealias KeeUser` (:21) | userID, profileID, token. |
| `Data Models/Media.swift` | `public struct Media` (:10) | One playable item. |
| `Managers/DownloadManager.swift` | `public class DownloadManager: NSObject` (:13), delegate extension (:754), `extension URLSessionTask` (:900), deprecated old method names (:947, batch 2.2) | Background session, tasks, queue (max 3), retry, stall watchdog, list building. |
| `Managers/FilesManager.swift` | `public class FilesManager` (:11), `struct Info: Codable` (:596) | Every path on disk, state files with `.bak`/`.corrupt`. |
| `Managers/NetworkOperationsManager.swift` | `class NetworkOperationsManager` (:11), `public extension Dictionary` (:83) | Watch-time report. |
| `Player/VideoPlayerViewController.swift` | `struct PlayingInfo` (:12), `public class VideoPlayerViewController` (:20), `DownloadManagerError` (:1028, was `DonwloadManagerError`, kept as a deprecated `typealias` at :1041), `DebugLabel` (:1043). `DeviceOrientation` and `UserObject` removed in batch 1b.4 | The player screen. |
| `Player/VideoPlayerSettingsViewController.swift` | `public class VideoPlayerSettingsViewController` (:11) | Audio / subtitle / speed panel. |
| `Player/SettingsGroup.swift`, `Player/SettingsOptionView.swift` | `SettingsGroup` (:10), `SettingsOptionView` (:10), `SettingsOption` (:56) | Settings UI, loaded from xibs. |
| `Player/Extension.swift` | `SSBadgeButton` (:7), `AppUtility` (:85), `extension Bundle` (:104) | Helpers; `globalPackageBundle = "org.cocoapods.basoma-vid"` (:5; CocoaPods writes the `_` of the pod name as `-`). |
| `Player/Supportive/Animator.swift` | `AssociatedKeys` (:12), `UOAnimator` (:42), `ConstraintsWrapper` (:581), `ThreadObjectWrapper` (:595) | Animation helper. |
| `Player/Supportive/UIExtensions.swift` | `NibLoadable` (:115) and UIKit extensions | Nib loading by class name (:125). |

## Relationships

```
DowplayPlugin ──► MediaManager.openMediaPlayer ──► VideoPlayerViewController (nib)
      │                                               ├─► VideoPlayerSettingsViewController
      │                                               ├─► DownloadManager (download button)
      │                                               └─► NetworkOperationsManager (watch time)
      └──► DownloadManager.shared ──► FilesManager.shared
                     ▲                      ▲
                     └── DownloadedMedia ───┘   (record calls back into both)
HostAppSettings + UserSession travel with every call that needs the user.
```

## Download pipeline

- Background session, id `"<bundle id>.background"` (`I/Managers/DownloadManager.swift:56-57`).
- `config(useSettings:)` (`:84`) sets the user and restores pending downloads.
- `startDownload` (`:97`) builds `taskId` (`:106`), stores the Flutter payload in UserDefaults
  (`:115`), and starts the task, or queues it when 3 are running (`maxActiveDownloads`, `:39`;
  check at `:121`).
- The next queued item starts from `startNextInQueue` (`:196`).
- Retry starts at 10 s and doubles up to 300 s (`:26-28`, `:259-260`).
- A stall check runs every 30 s (`stallCheckInterval`, `:32`).
- Progress events are posted on NotificationCenter (`:756`, `:758`) for the player's download
  button. Flutter is not notified; it polls.
- On finish (`:762`) the payload is read back from UserDefaults (`:798`), the file is moved into
  `DownloadCache`, and the key is removed (`:801`).
- The host app must forward `handleEventsForBackgroundURLSession` into
  `DownloadManager.backgroundCompletionHandler` (`example/ios/Runner/AppDelegate.swift:15-17`);
  it is called in `urlSessionDidFinishEvents` (`ios/Classes/Managers/DownloadManager.swift:833-840`).

## Player

- Loaded from the nib `"VideoPlayerViewController"` in the plugin bundle (`I/MediaManager.swift:39`).
- On close (`viewWillDisappear`, `I/Player/VideoPlayerViewController.swift:415-425`): saves the
  playing info, locks the orientation back to portrait, reports watch time **only when
  streaming** (`localPath == nil`, `I/Player/VideoPlayerViewController.swift:419-421`), and
  ends the wait in `MediaManager` (`complete = true`, `I/Player/VideoPlayerViewController.swift:424`).
- Result to Flutter: `getPlayingInfo()` (:503-511), a list of `PlayingInfo`
  (`type`, `id` String, `duration`, `currentTime`; :12-17).
- The host app returns `VideoPlayerViewController.orientationLock` from
  `supportedInterfaceOrientationsFor` (`example/ios/Runner/AppDelegate.swift:19-21`).

## Network

All in `ios/Classes/Managers/NetworkOperationsManager.swift` (`NOM` below):
- `updateWatchTime` (`NOM:19`) skips when `duration` or `time` is not > 0 (`NOM:20`).
- `apiVersion == 4` is always set for play calls (`ios/Classes/DowplayPlugin.swift:81`, `ios/Classes/DowplayPlugin.swift:145`).
  Then `version2API` (`NOM:45-79`) sends POST to `baseURL + "mobile" + "v4" + "watching/add"`,
  form body `media_type` (`movie`/`episode`), `profile_id`, `media_id`, `duration`, `time`;
  headers `Accept-Language`, `Authorization: Bearer <token>`. The token here is the `token`
  key of the play payload.
- Otherwise (v3): GET `baseURL + "media/updateCurrentTime"` (`NOM:24-41`).
- Fallback base URL when `baseURL` is nil: an empty string for v3 (`NOM:24`) and v4 (`NOM:46`).
  v4: `URL(string: "")` is nil, so nothing is sent; v3: the URL has no host, so the request fails
  on the device. Through the channel `baseURL` is never nil: both play handlers require
  `api_base_url` (`DowplayPlugin.swift:74`, `:139`).

## Tests

Location `example/ios/RunnerTests/`:

| File | Tests | Covers |
| --- | --- | --- |
| `DownloadManagerTests.swift` | 32 | downloads against a local HTTP server: resume, stall, relaunch, 3-at-a-time limit, damaged index files, response key sets; since B6 also `NilArgumentsTests` (every channel method answers `false` without arguments) |
| `ResponseShapeSnapshotTests.swift` | 1 | prints the shapes of list entries (no assertions) |
| `VideoPlayerSeekTests.swift` | 3 | the seek slider |
| `LocalHTTPServer.swift` | 0 | test server |

Run: `xcodebuild test -workspace Runner.xcworkspace -scheme Runner -only-testing:RunnerTests -destination 'id=<simulator>'`
from `example/ios` (36 tests on 2026-12-14).

Dart and Android tests (added 2026-12-14, B11):

| File | Tests | Covers | Run |
| --- | --- | --- | --- |
| `test/channel_contract_test.dart` | 14 | each `Dowplay` method sends this exact channel method and arguments, and returns the native answer unchanged | `flutter test` (see the note below) |
| `test/public_names_test.dart` | 5 | old and new Dart names are the same types and send the same calls | same |
| `example/android/app/src/androidTest/.../DatabaseHelperTest.kt` | 6 | the Android download index: saved rows come back in the lists (movie, show, season, episode), user/profile filter, status and progress types, delete, and an upgrade keeps every row (B9) | from `example/android`: `ANDROID_SERIAL=<emulator> gradle app:connectedDebugAndroidTest`. It deletes the example app's `downloader_db` on that device |

Note: the plugin root `.dart_tool/package_config.json` was made by Flutter 3.41, so `flutter test` at the root
needs `flutter pub get` first; on 2026-12-14 the tests were run as a temporary copy under `example/test/` with
`flutter test --no-pub`. The example has no tests of its own: its old Flutter template test was deleted (B20).

## Dead code (no caller outside its own declaration)

`MediaManager.mediaPlayerApplyAction`, `MediaManager.getDownloadingList`,
`DownloadManager.pauseDownloadForAllMedia`: public, so kept (a host app may call them).
The internal ones (`HostAppSettings.default_4`, `UserObject`, `DeviceOrientation` / `setDeviceOrientation` and others)
were removed in batch 1b.4, and the commented-out code in batch 1b.5 ([PLAN](PLAN.md)). Listed in [BACKLOG.md](BACKLOG.md).
