# 01. Architecture

## Layers

```
Host app (Flutter)
  │  import 'package:dowplay/dowplay.dart', 'package:dowplay/EpisodeMedia.dart', ...
  │  Dowplay().playEpisode(media) / startDownloadMovie(item) / ...
  ▼
lib/dowplay.dart                  class Dowplay          (thin forwarder)
lib/dowplay_platform_interface.dart  DowplayPlatform     (abstract, plugin_platform_interface)
lib/dowplay_method_channel.dart   MethodChannelDowplay   (MethodChannel('dowplay'))
  │
  │  MethodChannel "dowplay", 13 method strings, maps of String keys
  ▼
┌──────────────────────────────── Android ───────────────────────────────┐
│ DowplayPlugin.java  ── dispatch ──┬─► CustomPlayerActivity (player)      │
│                                   └─► DownloadCoordinator (downloads)    │
│                                          ├─► DownloadService (PRDownloader)
│                                          └─► DatabaseHelper (SQLite)     │
│ CustomPlayerActivity ─► WatchTimeReporter ─► ApiService (watch time)     │
└─────────────────────────────────────────────────────────────────────────┘
┌──────────────────────────────── iOS ───────────────────────────────────┐
│ DowplayPlugin.swift ── dispatch ──┬─► MediaManager ─► VideoPlayerViewController
│                                   └─► DownloadManager (background URLSession)
│                                          └─► FilesManager (files on disk)│
│ VideoPlayerViewController ─► NetworkOperatinosManager (watch time)       │
└─────────────────────────────────────────────────────────────────────────┘
```

- Dart side: `lib/dowplay.dart:6`, `lib/dowplay_platform_interface.dart:7`, `lib/dowplay_method_channel.dart:9-12`.
- Android dispatch: `android/src/main/java/com/dowplay/dowplay/DowplayPlugin.java:77` (channel), `:119-303` (dispatch).
- iOS dispatch: `ios/Classes/DowplayPlugin.swift:23-27` (channel), `:29-63` (dispatch).

## Platforms

| Platform | State |
| --- | --- |
| Android | Full implementation |
| iOS | Full implementation |
| macOS, Linux, Windows | Template stubs that only answer `getPlatformVersion` (`macos/Classes/DowplayPlugin.swift:13`, `linux/dowplay_plugin.cc:27`, `windows/dowplay_plugin.cpp:43`). No Dart code calls `getPlatformVersion`. |

## Native never calls Flutter

On both platforms the only way back to Dart is the `result` of the call. There is no
`invokeMethod` from native and no EventChannel. Flutter has to poll the list methods to see
download progress.

- Android: the deferred replies go through the static `DowplayPlugin.myResultCallback` (see [05-android.md](05-android.md)).
- iOS: `result(...)` inside each handler (`ios/Classes/DowplayPlugin.swift:65-373`).

## Flow: play

```
Dart playMovie(StandaloneItemMedia) ──'play_movie'──► native
  Android: Intent → CustomPlayerActivity; result stored, answered when the player closes
  iOS:     MediaManager.openMediaPlayer (async) waits until the player closes, then result(...)
◄── List of {id, type, duration, currentTime}, one per media the user watched
```

## Flow: download

```
Dart startDownloadMovie(item) ──'start_download_movie'──► native
  Android: DownloadCoordinator.startDownload → Intent → DownloadService → PRDownloader
           progress/status written to SQLite; first start/error answers Flutter
  iOS:     DownloadManager.startDownload → background URLSession (max 3 running)
           in-flight record in <sig>/<taskId>.keetmp, final file under DownloadCache/
◄── The full downloads list (same shape as get_downloads_list)
Dart polls get_downloads_list / get_download_movie to show progress.
```

## Flow: watch-time report to the server

Both platforms POST the watched position to `<api_base_url>/mobile/v4/watching/add` when the
player closes or moves to another item. The base URL and token come from the Dart payload.
Details: [05-android.md](05-android.md#network), [06-ios.md](06-ios.md#network).
