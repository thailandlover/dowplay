# Baseline: iOS simulator

What the example app returned on iOS before any modernization change. Every later phase runs
the same steps and compares with this file. Any difference stops the work.

This file holds **shapes only**: keys, types and status values. It holds no links, tokens,
ids or titles. Placeholders: `<sig>` is `<user_id>_<profile_id>`, `<movieId>`,
`<showId>`, `<seasonId>`, `<episodeId>` are the example's media ids.

## Run

| Item | Value |
| --- | --- |
| Date | 2026-12-12 |
| Plugin code | baseline commit `941eccc` (no change under `ios/`, `android/`, `lib/`) |
| Example changes needed to run | UIScene lifecycle (iOS 27 refuses to launch without it): `example/ios/Runner/AppDelegate.swift`, `example/ios/Runner/Info.plist`; links and token read from `example/lib/local_config.dart` |
| Flutter / Dart | 3.47.7 / 3.13.5 |
| Xcode | 27.2 |
| Device | iPhone 18 Pro Max simulator, iOS 27.0 |
| Driven with | AXe 2.2.0 (taps by label); Dart output read from the simulator log |

## Results

| # | Button | Method | Result |
| --- | --- | --- | --- |
| 1 | (on launch) | `config_downloader` | `true` |
| 2 | Print Downloads List (empty app) | `get_downloads_list` | `[]` |
| 3 | Play Movie | `play_movie` | Plays from the server. Closing returns 1 entry: keys `currentTime`, `duration`, `id`, `type` (`type: movie`) |
| 4 | Play Episode, then "next" in the player | `play_episode` | Next episode plays. Closing returns 2 entries (one per episode watched), same keys, `type: series` |
| 5 | Start Download Movie | `start_download_movie` | List; movie row `status 0` while running, `status 3`, `progress 1` when done |
| 6 | Get Download Movie | `get_download_movie` | 1 `MovieInfo` row, `status 3`, `progress 1`, `tempPath` present |
| 7 | Play Movie after download | `play_movie` | Download icon green in the player: plays the local file. Result as in 3 |
| 8 | Start Download Episode | `start_download_episode` | List with a `SeriseInfo` row for the show. See [first-session note](#first-session-note) |
| 9 | Print TvShow Seasons Downloads List | `tvshow_seasons_downloads_list` | 1 `SeasonInfo` row |
| 10 | Print Season Episodes Downloads List | `season_episodes_downloads_list` | 1 `EpisodeInfo` row: `status 0` with a fractional `progress` while running, then `status 3`, `progress 1` |
| 11 | Get Download Episode | `get_download_episode` | 1 `EpisodeInfo` row, `status 3`, `progress 1`, `tempPath` present |
| 12 | Play Episode after download | `play_episode` | Download icon green: plays the local file. Result: 1 entry, `type: series` |
| 13 | Cancel Download Movie | `cancel_download` | Cancels the **episode** (example sends episode id and `"series "`, [BACKLOG B14](../BACKLOG.md)). Episode, season and show are removed; the movie stays. Afterwards: downloads list = movie only, seasons `[]`, episodes `[]`, `get_download_episode` `[]` |
| 14 | Start Download Movie (movie already downloaded) | `start_download_movie` | Starts a new transfer ([09 #17](../09-quirks-to-preserve.md)) |
| 15 | Pause Download | `pause_download` | Row `status 1`; `progress` did not move for 8 s |
| 16 | Resume Download Movie | `resume_download` | Row `status 0`, `progress` rises, then `status 3`, `progress 1` |

`status` values are `URLSessionTask.State`: 0 running, 1 suspended, 3 completed.

### First-session note

In the first app session, the first tap on Start Download Episode returned the list without
the show, and nothing was written for the episode. No Dart error. After the app was
relaunched the same tap worked. Cause UNKNOWN: [10 #8](../10-open-questions.md).

## Result shapes (as Dart receives them)

`object` echoes the payload sent to `start_download_*` (token included, [BACKLOG B3](../BACKLOG.md)).
Its nested `info` / `media_group` maps are not expanded here.

Movie row (`MovieInfo`), from `get_downloads_list` and `get_download_movie`:

```json
{
  "mediaId": "String",
  "mediaRetrivalType": "String  (MovieInfo)",
  "mediaType": "String  (movie)",
  "name": "String",
  "object": {
    "info": "Map", "is_download_enabled": "bool", "media_id": "String", "media_type": "String",
    "profile_id": "String", "sub_title": "String", "title": "String", "url": "String", "user_id": "String"
  },
  "progress": "int when completed (1), double while running",
  "status": "int",
  "tempPath": "String, only when completed"
}
```

Show row (`SeriseInfo`) from `get_downloads_list`, and season row (`SeasonInfo`) from
`tvshow_seasons_downloads_list`. Same keys; no `object`, no `tempPath`:

```json
{
  "group": {
    "episodeId": "String", "info": "Map", "seasonId": "String",
    "seasonName": "String", "showId": "String", "showName": "String"
  },
  "mediaId": "String  (showId / seasonId)",
  "mediaRetrivalType": "String  (SeriseInfo / SeasonInfo)",
  "mediaType": "String  (series)",
  "name": "String",
  "progress": "int  (always 1, 09 #16)",
  "status": "int  (always 3, 09 #16)"
}
```

Episode row (`EpisodeInfo`), from `season_episodes_downloads_list` and `get_download_episode`:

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
    "info": "Map", "is_download_enabled": "bool", "media_group": "Map",
    "media_type": "String", "profile_id": "String", "user_id": "String"
  },
  "progress": "int when completed (1), double while running",
  "status": "int",
  "tempPath": "String, only when completed"
}
```

Play result (`play_movie` / `play_episode`): a list of `{currentTime, duration, id, type}`.
The example prints it with Dart's `toString`, so the Dart type of `id` was not visible
(code says String on iOS, [09 #2](../09-quirks-to-preserve.md)).

## Files on the device

Under the app's `Documents/`:

```
DownloadCache/<sig>/<episodeId>_series_<sig>.keetmp      while an episode downloads
DownloadCache/<sig>/<movieId>_movies_<sig>.keetmp        while a movie downloads
DownloadCache/movies/<sig>/<movieId>.mp4                 movie done
DownloadCache/movies/<sig>/dmList.keeImportant (+ .bak)
DownloadCache/series/<sig>/serise.keeinfo (+ .bak)
DownloadCache/series/<sig>/<showId>/seasons.keeinfo (+ .bak)
DownloadCache/series/<sig>/<showId>/<seasonId>/<episodeId>.mp4
DownloadCache/series/<sig>/<showId>/<seasonId>/<episodeId>.keeinfo
```

After cancelling the only episode, the whole `<showId>/` folder is gone; `serise.keeinfo`
stays. The `.keetmp` file is gone once the download completes.

## Tests

The existing suite in `example/ios/RunnerTests/`, run with `xcodebuild test` (scheme `Runner`)
on the same simulator. It uses a server inside the test process on `127.0.0.1` and generated
bytes; nothing leaves the machine. Each download test wipes the app's `DownloadCache` first
(`example/ios/RunnerTests/DownloadManagerTests.swift:765-769`).

| Suite | Tests | Result |
| --- | --- | --- |
| `DownloadManagerTests` | 31 | passed |
| `ResponseShapeSnapshotTests` | 1 | passed |
| `VideoPlayerSeekTests` | 3 | passed |
| Total | 35 | 35 passed, 0 failed (about 157 s) |

## Not covered yet

- Android: see [android-emulator.md](android-emulator.md).
- A download that fails, and a download interrupted by killing the app.
- More than one download at a time (the iOS limit of 3).
