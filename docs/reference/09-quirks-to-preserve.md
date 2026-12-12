# 09. Quirks to preserve

Current behaviour that looks wrong but that host apps may already depend on. A
no-behaviour-change refactor keeps every item here. Fixing one is a separate decision
(see [BACKLOG.md](BACKLOG.md)).

| # | Behaviour | Code |
| --- | --- | --- |
| 1 | Result keys are spelled `mediaRetrivalType` and `SeriseInfo` | `android/.../DatabaseHelper.kt:319`, `ios/Classes/Data Models/DownloadedMedia.swift:10-15` |
| 2 | Play result `id` is an Int on Android and a String on iOS | `android/.../CustomPlayerActivity.kt:295`, `ios/Classes/Player/VideoPlayerViewController.swift:14` |
| 3 | Android `get_download_movie` / `get_download_episode` return `status` and `progress` as Strings; the list methods return numbers | `android/.../DatabaseHelper.kt:780-782` vs `:318-320` |
| 4 | Android season rows always have `progress: 0`, `status: 0` | `android/.../DatabaseHelper.kt:396-397` |
| 5 | iOS `cancel_download` returns `false` and cancels nothing when `tvshowId` or `seasonId` is null, even for a movie | `ios/Classes/DowplayPlugin.swift:357-361` |
| 6 | iOS handlers never answer when `call.arguments` is nil | `ios/Classes/DowplayPlugin.swift:67-69` (same guard in every handler) |
| 7 | iOS unknown method answers `false`; Android answers `notImplemented` | `ios/Classes/DowplayPlugin.swift:60-62`, `android/.../DowplayPlugin.java:301` |
| 8 | iOS sort order `.asce` actually sorts descending (`>`) | `ios/Classes/Data Models/DownloadedMedia.swift:226` |
| 9 | iOS removes `"<taskId>_group"` but writes `"<episodeId>_series_group"`, so group keys are never removed | `ios/Classes/Managers/DownloadManager.swift:807`, `ios/Classes/Data Models/MediaGroup.swift:57` |
| 10 | iOS reports watch time on close only while streaming, not for a downloaded file | `ios/Classes/Player/VideoPlayerViewController.swift:442-444` |
| 11 | Android system back (`onBackPressed`) does not answer the play call; the on-screen back button does | `android/.../CustomPlayerActivity.kt:1256-1260` vs `:360-366` |
| 12 | Start-download URL key differs: Android `info.download_url`, iOS `url` (movies) | `android/.../DowplayPlugin.java:210`, `ios/Classes/DowplayPlugin.swift:272` |
| 13 | Watch-time token: Android uses `access_token` from `config_downloader`; iOS uses `token` from the play payload | `android/.../CustomPlayerActivity.kt:1155`, `ios/Classes/DowplayPlugin.swift:74`, `:81-82` |
| 14 | Episode `media_type` sent to the server is `"episode"`, while the stored/returned value is `"series"` | `android/.../CustomPlayerActivity.kt:1163`, `ios/Classes/MediaManager.swift:157-164` |
| 15 | Android database `onUpgrade` drops all tables | `android/.../DatabaseHelper.kt:66-71` |
| 16 | iOS show (`SeriseInfo`) and season (`SeasonInfo`) rows always report `status 3`, `progress 1`, even while an episode is still downloading. Seen on the simulator. | Defaults `ios/Classes/Data Models/DownloadedMedia.swift:69`, `:71`; the info-row init `:104-118` does not set them; rows built at `ios/Classes/Managers/DownloadManager.swift:679`, `:693`, `ios/Classes/Managers/FilesManager.swift:214`, `:433` |
| 17 | iOS `start_download_movie` for a movie that is already downloaded starts a new transfer and then replaces the file. While it runs, the list shows the running row, not the completed one. Seen on the simulator. | Duplicate check covers running tasks only: `ios/Classes/Managers/DownloadManager.swift:110-112`; list merge `:614-617` |
| 18 | iOS `cancel_download` treats any `mediaType` other than `"movie"` as series. Cancelling the last episode of a season deletes the season; the last season deletes the show folder. Seen on the simulator. | `ios/Classes/DowplayPlugin.swift:362-366`; `ios/Classes/Managers/FilesManager.swift:128-136`, `:167-170`, `:173-186` |
| 19 | iOS rows: a completed row has `tempPath` and its `progress` reaches Dart as an int (`1`); a running row has no `tempPath` and `progress` is a double. Seen on the simulator. INFERENCE: the int comes from the encode/decode round trip. | `ios/Classes/Data Models/DownloadedMedia.swift:178-180` |
| 20 | Android plays a downloaded item from its local file: when the database row has status 3 and a `video_path`, the player replaces the `url` with that path. Seen on the emulator with the network off (corrected 2026-12-12; the first note said the opposite because a tap had paused playback). **Offline playback of a downloaded item is a contract** (owner, 2026-12-12). | `android/.../CustomPlayerActivity.kt:1049-1078`, called at `:972` (movie), `:1007` (episodes), `:478`, `:505` (previous / next) |
| 21 | Android starts playback at `info.watching.current_time` (per episode: `watching.current_time` of the current item), not at `start_at`. iOS reads `start_at`. Seen on the emulator. | `android/.../CustomPlayerActivity.kt:173-190`; `ios/Classes/DowplayPlugin.swift:78` |
| 22 | Android `get_download_episode` returns the **show** row (`SeriseInfo`, `mediaId` = show id, empty `seasonId` / `episodeId` / `seasonName` in `group`), with the requested episode's `status` / `progress` as Strings. iOS returns the episode row (`EpisodeInfo`). Seen on both. | `android/.../DatabaseHelper.kt:755-759`, `:778-782`, `:805-812` |
| 23 | Android show rows in `get_downloads_list` keep their stored `status 0` / `progress 0.0` after the episode completes (iOS: always 3 / 1, #16). Seen on the emulator. | `android/.../DatabaseHelper.kt:318-320` |
| 24 | Android `cancel_download` matches `mediaType == "series"` exactly; any other value (e.g. `"series "`) is looked up as a movie, so nothing is cancelled. iOS treats anything other than `"movie"` as series (#18). Seen on both. | `android/.../DatabaseHelper.kt:634-638`; `ios/Classes/DowplayPlugin.swift:362-366` |
