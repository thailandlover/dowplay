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
| 14 | Episode `media_type` sent to the server is `"episode"`, while the stored/returned value is `"series"` | `android/.../CustomPlayerActivity.kt:1163`, `ios/Classes/MeidaManager.swift:157-164` |
| 15 | Android database `onUpgrade` drops all tables | `android/.../DatabaseHelper.kt:66-71` |
