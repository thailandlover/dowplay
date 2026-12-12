# Baseline: Android emulator

What the example app returned on Android before any modernization change. Same rules as
[ios-simulator.md](ios-simulator.md): **shapes only**, no links, tokens, ids or titles.
Placeholders: `<movieId>`, `<showId>`, `<seasonId>`, `<episodeId>`.

## Run

| Item | Value |
| --- | --- |
| Date | 2026-12-12 |
| Plugin code | baseline commit `941eccc` (no change under `ios/`, `android/`, `lib/`). The production branch `v-0.0.7` points at the same commit. |
| Toolchain | Flutter 3.47.7, AGP 8.11.1, Kotlin 2.2.20, Gradle 8.14.3, compileSdk 36, targetSdk 35, minSdk 26. Same as a host app in production. |
| Example changes needed to build | Flutter 3.47 refuses the old imperative Gradle apply and tool versions below AGP 8.11.1 / Kotlin 2.2.20 / Gradle 8.14: `example/android/settings.gradle`, `build.gradle`, `app/build.gradle`, `gradle/wrapper/gradle-wrapper.properties` |
| Build | `gradle --offline app:assembleDebug`. Every dependency came from the local cache. |
| Device | Pixel 9 Pro emulator, Android 17 (API 37), arm64, 16 KB pages |
| Driven with | `adb shell input tap`, `uiautomator dump`; Dart output read from `logcat -s flutter` |

The plugin's own `classpath 'com.android.tools.build:gradle:8.4.1'` (`android/build.gradle:13`)
did not clash with AGP 8.11.1 in the app.

## Results

| # | Button | Method | Result |
| --- | --- | --- | --- |
| 1 | (on launch) | `config_downloader` | `true` |
| 2 | Print Downloads List (fresh install) | `get_downloads_list` | `[]` |
| 3 | Play Movie | `play_movie` | Streams from the server. Opens at `info.watching.current_time`, not `start_at` ([09 #21](../09-quirks-to-preserve.md)). Closing with the on-screen back button returns 1 entry: `{duration, currentTime, id, type: movie}`, times in whole seconds as doubles |
| 4 | Play Episode, then "next" in the player | `play_episode` | Next episode plays. Closing returns 2 entries, `type: series` |
| 5 | Start Download Movie, then Pause Download | `start_download_movie`, `pause_download` | Row `status 1`; `progress` did not move for 8 s |
| 6 | Resume Download Movie | `resume_download` | Row `status 3`, `progress 1.0` |
| 7 | Get Download Movie | `get_download_movie` | 1 `MovieInfo` row; `status` and `progress` are **Strings** (`"3"`, `"1.0"`) ([09 #3](../09-quirks-to-preserve.md)) |
| 8 | Play Movie after download, network off | `play_movie` | Does **not** play the downloaded file: playback stalls. The player plays the `url` it is given ([09 #20](../09-quirks-to-preserve.md)) |
| 9 | Start Download Episode | `start_download_episode` | List with the movie and a `SeriseInfo` row, `status 0`, `progress 0.0` |
| 10 | Print TvShow Seasons Downloads List | `tvshow_seasons_downloads_list` | 1 `SeasonInfo` row, `status 0`, `progress 0` |
| 11 | Print Season Episodes Downloads List | `season_episodes_downloads_list` | 1 `EpisodeInfo` row: `status 0`, `progress` rising, then `status 3`, `progress 1.0` |
| 12 | (after 11) Print Downloads List | `get_downloads_list` | Show row still `status 0`, `progress 0.0` ([09 #23](../09-quirks-to-preserve.md)) |
| 13 | Get Download Episode | `get_download_episode` | 1 **`SeriseInfo`** row for the show (not the episode), `status` / `progress` as Strings ([09 #22](../09-quirks-to-preserve.md)) |
| 14 | Cancel Download Movie | `cancel_download` | Example sends `"series "` with a trailing space ([BACKLOG B14](../BACKLOG.md)). **Nothing is cancelled**: season, episode and both files stay ([09 #24](../09-quirks-to-preserve.md)) |

`status` values come from the database: 0 running, 1 paused, 2 failed, 3 successful.

## Result shapes (as Dart receives them)

Compared with iOS: `object` has no `is_download_enabled` key (observed; cause not traced),
`tempPath` is present on every row except seasons, and `progress` is a double on every row
except seasons.

Movie row (`MovieInfo`), from `get_downloads_list`:

```json
{
  "mediaId": "String",
  "mediaRetrivalType": "String  (MovieInfo)",
  "mediaType": "String  (movie)",
  "name": "String",
  "object": {
    "info": "Map", "media_id": "String", "media_type": "String", "profile_id": "String",
    "sub_title": "String", "title": "String", "url": "String", "user_id": "String"
  },
  "progress": "double",
  "status": "int",
  "tempPath": "String"
}
```

`get_download_movie`: the same keys, with `progress` and `status` as **String**.

Show row (`SeriseInfo`), from `get_downloads_list`. `group.seasonId`, `group.episodeId` and
`group.seasonName` are empty strings:

```json
{
  "group": {
    "episodeId": "String", "info": "Map", "seasonId": "String",
    "seasonName": "String", "showId": "String", "showName": "String"
  },
  "mediaId": "String  (showId)",
  "mediaRetrivalType": "String  (SeriseInfo)",
  "mediaType": "String  (series)",
  "name": "String",
  "progress": "double",
  "status": "int",
  "tempPath": "String"
}
```

`get_download_episode`: the same show-row keys, with `progress` and `status` as **String**
(taken from the requested episode).

Season row (`SeasonInfo`), from `tvshow_seasons_downloads_list`: the iOS season keys
(`group`, `mediaId`, `mediaRetrivalType`, `mediaType`, `name`, `progress`, `status`), with
`progress` and `status` always `0`.

Episode row (`EpisodeInfo`), from `season_episodes_downloads_list`:

```json
{
  "group": {
    "episodeId": "String", "info": "Map", "seasonId": "String",
    "seasonName": "String", "showId": "String", "showName": "String"
  },
  "mediaId": "String  (episodeId)",
  "mediaRetrivalType": "String  (EpisodeInfo)",
  "mediaType": "String  (series)",
  "name": "String",
  "object": {
    "info": "Map", "media_group": "Map", "media_type": "String",
    "profile_id": "String", "user_id": "String"
  },
  "progress": "double",
  "status": "int",
  "tempPath": "String"
}
```

## Files on the device

Under the app's data directory:

```
databases/downloader_db (+ -journal)     the plugin's index
databases/prdownloader.db (+ -journal)   PRDownloader's own state
files/downplay/<hash>.mp4                one file per download; the name is not the media id
```

## Not covered yet

- Playing a downloaded file by passing its local path as `url`. Host apps do this
  (owner, 2026-12-12); it is a contract to keep ([09 #20](../09-quirks-to-preserve.md)).
- System back in the player (does not answer the play call, [09 #11](../09-quirks-to-preserve.md)).
- Cancel with a correct `"series"` or `"movie"` type (the example cannot send one).
- A failed download, an app killed mid-download, several downloads at once.
