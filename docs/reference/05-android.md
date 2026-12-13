# 05. Android

Source: `android/src/main/java/com/dowplay/dowplay/` (`A/` below).

## Files and classes

| File | Declares | Role |
| --- | --- | --- |
| `DowplayPlugin.java` | `DowplayPlugin` (`A/DowplayPlugin.java:41`) extends `FlutterActivity`, implements `FlutterPlugin`, `MethodCallHandler`, `ActivityAware` | Channel entry point and dispatch. Holds the static `accessToken` (:53) and `myResultCallback` (:86). |
| `CustomPlayerActivity.kt` | `CustomPlayerActivity` (`A/CustomPlayerActivity.kt:54`) : `AppCompatActivity` | Media3 player screen: PiP, audio/subtitle/speed settings, download button, watch-time report, result to Flutter. |
| `DownloadCoordinator.kt` (was `DownloaderDowPlay.kt`, batch 1.6) | `DownloadCoordinator` (`A/DownloadCoordinator.kt:26`) | Download facade: permission dialog, start/pause/resume/cancel, list queries passed to `DatabaseHelper`. |
| `DownloadService.kt` | `DownloadService` (`A/DownloadService.kt:19`) : `Service` | Foreground service that runs PRDownloader and writes progress/status to SQLite. |
| `DatabaseHelper.kt` | `DatabaseHelper` (`A/DatabaseHelper.kt:14`) : `SQLiteOpenHelper` | The download index, and the maps returned to Flutter. |
| `DownloadManagerStatus.kt` | `DownloadManagerStatus` (was `DownloadManagerSTATUS`, batch 1.5) (`A/DownloadManagerStatus.kt:3`) | Status integers. The class name differs from the file name. |
| `StandaloneItemMedia.kt` (was `MovieMedia.kt`, batch 1.12) | `StandaloneItemMedia` (`A/StandaloneItemMedia.kt:9`) + nested `Info`, `Actor`, `DirectorInfo`, `Tag`, `Watching` | Gson model of the movie payload. `@SerializedName` keys = channel keys. |
| `ItemMedia.kt` (was `EpisodeMedia.kt`, batch 1.13) | `internal ItemMedia` (`A/ItemMedia.kt:9`) + nested `Info`, `MediaGroup`, `Item`, `ItemsIds`, `ItemGroup`, `ItemCollection`, `LastWatching`, `NextItem`, ... | Gson model of the episode payload. |
| `WatchTimeReporter.kt` (was `RetrofitBuildRequest.kt`) | `WatchTimeReporter` (`A/WatchTimeReporter.kt:11`) | Builds Retrofit per call, sends watch time. |
| `ApiService.kt` | `interface ApiService` (`A/ApiService.kt:11`) | Retrofit endpoint. |
| `MyCrypto.java` | `MyCrypto` (`A/MyCrypto.java:13`) | Dead code (only call is inside a comment, `A/DowplayPlugin.java:121-125`). See [BACKLOG.md](BACKLOG.md). |
| `EpisodeMedia2.kt`, `MovieMedia2.kt` | nothing | The whole file is a comment. |

Resources: `android/src/main/res/` (4 layouts, 18 drawables, colors, strings, themes). View
binding is on (`android/build.gradle:32-34`), so each layout file name produces a binding class
(`activity_custom_player.xml` → `ActivityCustomPlayerBinding`). Renaming a layout renames its
binding class.

## Relationships

```
DowplayPlugin ──► CustomPlayerActivity  (Intent "PlayMovieData" / "PlayEpisodeData")
      │                 ├─► DownloadCoordinator (download button)
      │                 ├─► DatabaseHelper      (is this media downloaded?)
      │                 └─► WatchTimeReporter ─► ApiService
      └──► DownloadCoordinator ──► DownloadService (Intent extras) ──► PRDownloader
                    │                    └─► DatabaseHelper
                    └─► DatabaseHelper
Static state shared across classes: DowplayPlugin.accessToken, DowplayPlugin.myResultCallback
```

## Deferred result

`play_movie`, `play_episode`, `start_download_movie`, `start_download_episode` store `result`
in the static `DowplayPlugin.myResultCallback` (`A/DowplayPlugin.java:153`, `:165`, `:209`,
`:232`) and answer later from another class. A new call overwrites a stored one (INFERENCE:
the older call then never gets an answer).

Player answers from `returnDataAfterClosePlayer` (`A/CustomPlayerActivity.kt:347-351`), which
runs on the back button (`:360-366`) and on closing the PiP window (`:1182-1188`). The system
back (`onBackPressed`, `:1256-1260`) calls `moveTaskToBack` and does not answer.

## Download flow

1. `DownloadCoordinator.startDownload` checks the stored status, picks the directory
   `filesDir/downplay` and a random file name `generateRandomToken(50) + ".mp4"`
   (`A/DownloadCoordinator.kt:343-344`, token at `:39-43`).
2. It starts `DownloadService` with Intent extras (`A/DownloadCoordinator.kt:347-368`):
   `url`, `dir_path`, `video_name`, `full_path`, `media_type`, `media_id`, `media_name`,
   `media_data`, `user_id`, `profile_id`, `season_id`, `episode_id`, `season_order`,
   `episode_order`, `season_name`, `episode_name`, `episode_json`,
   `can_return_result_to_flutter`, `lang`.
3. `DownloadService` initialises PRDownloader with its database enabled (`A/DownloadService.kt:68`),
   runs as a foreground `dataSync` service (`:266-270`), one notification channel per
   download id (`:251-257`), returns `START_NOT_STICKY` (`:244`).
4. Progress and status go to SQLite; the first start or error answers Flutter.

## Player

- Media3 ExoPlayer with a custom `DataSource.Factory` that adds a `Range` header and moves it
  forward 25 MB on each `createDataSource` call (`A/CustomPlayerActivity.kt:100-119`).
- Built with `DefaultDataSourceFactory` + `DefaultMediaSourceFactory` (`:118-119`).

## Network

- Endpoint `@POST("mobile/v4/watching/add")`, `@FormUrlEncoded` (`A/ApiService.kt:12-13`).
- Headers: `Content-Type`, `Authorization: Bearer <accessToken>`, `Accept-Language`,
  `Accept-Type: android` (`A/ApiService.kt:15-18`, `A/WatchTimeReporter.kt:25-26`).
- Fields: `profile_id`, `media_type`, `media_id`, `duration`, `time` (`A/ApiService.kt:20-24`).
- Base URL: `"$url/"` where `url` is the payload `api_base_url` (`A/WatchTimeReporter.kt:23`).
- `media_type` is `"movie"` for a movie and the literal `"episode"` for a series
  (`A/CustomPlayerActivity.kt:1148-1170`).
- The token is the one from `config_downloader`, not the `token` key in the play payload.

## Dead code (no live caller)

| Item | Evidence |
| --- | --- |
| `MyCrypto` | only call is commented (`A/DowplayPlugin.java:121-125`) |
| `EpisodeMedia2.kt`, `MovieMedia2.kt` | whole file in a comment |
| `DownloadCoordinator.getDownloadMediaByDownloadID` (`A/DownloadCoordinator.kt:434`) | declaration is the only hit |
| `DatabaseHelper.getMediaDownloadDataFromDB` (`A/DatabaseHelper.kt:530`) | declaration is the only hit |
| `DatabaseHelper.checkIfMediaHasDataInMainTable` (`A/DatabaseHelper.kt:599`) | only call is commented (`A/DownloadService.kt:84-85`) |
| `DownloadManagerStatus.STATUS_UNKNOWN` (`A/DownloadManagerStatus.kt:10`) | declaration is the only hit |
| `DowplayPlugin.REQUEST_FOR_PLAY_STANDALONE_ITEM`, `REQUEST_FOR_PLAY_ITEM` (`A/DowplayPlugin.java:84-85`, were `REQUEST_FOR_PLAY_MOVIE` / `_EPISODE`) | only uses are inside a commented-out `onActivityResult` (`A/DowplayPlugin.java:87-115`) |

Removing dead code does not change behaviour, but it is a separate decision. It is listed in
[BACKLOG.md](BACKLOG.md).
