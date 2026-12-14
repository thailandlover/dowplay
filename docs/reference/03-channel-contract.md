# 03. Method channel contract

Channel name: `"dowplay"`. Dart `lib/dowplay_method_channel.dart:12`, Android
`DowplayPlugin.java:77`, iOS `ios/Classes/DowplayPlugin.swift:24`.

Short paths in this file:
- `A/` = `android/src/main/java/com/dowplay/dowplay/`
- `I/` = `ios/Classes/`

## General behaviour

| Topic | Android | iOS |
| --- | --- | --- |
| How arguments are read | `gson.toJson(call.arguments)` → `HashMap` → `(String) object.get(key)` (e.g. `A/DowplayPlugin.java:91-97`). INFERENCE: Gson parses numbers as Double, so a key read with `(String)` must arrive as a String. | `myArgs["key"] as? String` inside `if let` (e.g. `I/DowplayPlugin.swift:220-224`); some handlers use `as!` force casts. |
| Unknown method | `result.notImplemented()` (`A/DowplayPlugin.java:218`) | prints and `result(false)` (`I/DowplayPlugin.swift:59-61`) |
| Bad arguments | No check. A wrong type throws (INFERENCE: ClassCastException). | Typed `if let` fails → `result(false)`. `call.arguments == nil` → prints the method name and `result(false)` (`I/DowplayPlugin.swift:66-68` and the same guard in every handler; since 2026-12-14, B6. Before, a bare `return` left the Dart future pending forever). |
| `result.error` / `FlutterError` | never used | never used |

## Shared result shape: a download list entry

Returned by `get_downloads_list`, by every start/pause/resume/cancel call, and (as a 0/1
element list) by `get_download_movie` / `get_download_episode`.

| Key | Android (`A/DatabaseHelper.kt:305-343`) | iOS (`I/Data Models/DownloadedMedia.swift:166-177`) |
| --- | --- | --- |
| `status` | Int from the DB: 0 running, 1 paused, 2 failed, 3 successful (`A/DownloadManagerStatus.kt:5-8`) | `URLSessionTask.State.rawValue`: 0 running, 1 suspended, 2 canceling, 3 completed |
| `mediaRetrivalType` | `"MovieInfo"` if media_type is `"movie"`, else `"SeriseInfo"` (`A/DatabaseHelper.kt:306`) | enum raw values `MovieInfo` / `SeriseInfo` / `SeasonInfo` / `EpisodeInfo` (`I/Data Models/DownloadedMedia.swift:10-15`) |
| `progress` | Double 0..1 | Double 0..1 |
| `tempPath` | absolute file path | file URL string (only present when set) |
| `name`, `mediaType`, `mediaId` | yes | yes (`mediaType` is `"movie"` or `"series"`) |
| `object` | movie only: `{media_id, sub_title, profile_id, url, user_id, media_type, title, info}` (`A/DatabaseHelper.kt:314-328`) | the payload Flutter sent when the download started (removed when nil) |
| `group` | series only: `{episodeId:"", showId, seasonName:"", showName, seasonId:"", info: media_group}` (`A/DatabaseHelper.kt:329-343`) | `{showId, seasonId, episodeId, seasonName, showName, info}` (`I/Data Models/MediaGroup.swift:77-86`) |

The spelling `mediaRetrivalType` and `SeriseInfo` is part of the contract. Do not correct it.

## Per method

### `config_downloader`
- Dart: `config(Map)`; expects `bool?` back.
- Keys read on both platforms: `user_id`, `profile_id`, `lang`, `access_token`.
- Android: stores them (the token in the static `DowplayPlugin.accessToken`), `result.success(true)` (`A/DowplayPlugin.java:89-98`).
- iOS: `DownloadManager.shared.config(useSettings:)`, `result(true)`; `false` on bad args (`I/DowplayPlugin.swift:216-234`).

### `play_movie`
- Keys (iOS requires all, `I/DowplayPlugin.swift:130-142`): `title`, `sub_title`, `url`, `media_id`, `media_type`, `user_id`, `profile_id`, `token`, `api_base_url`, `start_at`, `info`, `lang`. `info.download_url` enables the download button.
- Android: the whole map goes as JSON in Intent extra `"PlayMovieData"` to `CustomPlayerActivity`; the result is stored and answered when the player closes (`A/DowplayPlugin.java:100-107`).
- iOS: waits for the player to close (`I/DowplayPlugin.swift:159-160`).
- Result: a list, one entry per media watched:

| Key | Android (`A/CustomPlayerActivity.kt:235-251`) | iOS (`I/Player/VideoPlayerViewController.swift:12-17`, `:485-511`) |
| --- | --- | --- |
| `id` | **Int** (`toIntOrNull() ?: 0`) | **String** |
| `type` | the payload `media_type` | `"movie"` / `"series"` |
| `duration`, `currentTime` | Double seconds | Double seconds |

  The `id` type differs between the platforms today. Keep it as it is.
- iOS returns `false` if there is no key window root view controller (`I/DowplayPlugin.swift:155-158`).

### `play_episode`
- Keys (iOS requires, `I/DowplayPlugin.swift:69-78`): `media_type`, `user_id`, `profile_id`, `token`, `api_base_url`, `media_group`, `info`, `start_at`, `lang`.
- Nested keys read: `media_group.items_ids.tv_show_id`, `media_group.items_ids.season_id`, `media_group.episodes[]` (`id` Int, `title`, `media_url`, `download_url`, `watching.current_time` as a String), `media_group.tv_show.title`, `media_group.season.season_number`, `media_group.season.title`, `info.id` (Int) (`I/DowplayPlugin.swift:83-107`).
- Android: Intent extra `"PlayEpisodeData"` (`A/DowplayPlugin.java:110-117`).
- Result: same list shape as `play_movie`.

### `get_downloads_list`
- No arguments.
- Android: uses the `user_id`/`profile_id` from `config_downloader` (`A/DowplayPlugin.java:120-122`).
- iOS: `DownloadManager.shared.getAllMediaDecoded()` (`I/DowplayPlugin.swift:170-173`).
- Result: list of entries (shape above).

### `tvshow_seasons_downloads_list`
- Key: `tvshow_id`.
- Android: `A/DowplayPlugin.java:124-131`. Entries have `progress: 0`, `status: 0`, `mediaRetrivalType: "SeasonInfo"`, `mediaId: <seasonId>`, `mediaType: "series"` (`A/DatabaseHelper.kt:378-383`).
- iOS: `getAllItemGroupsDecoded(forItemCollection:)` (was `getAllSeasonsDecoded(forSeries:)`, batch 2.2) (`I/DowplayPlugin.swift:236-248`).

### `season_episodes_downloads_list`
- Keys: `tvshow_id`, `season_id`.
- Android: `A/DowplayPlugin.java:133-140`. Entries: `mediaRetrivalType: "EpisodeInfo"`, `mediaType: "series"`, `mediaId: <episodeId>`, `object: {profile_id, media_type, user_id, media_group, info}`, `group: {showId, seasonId, showName, seasonName:"", episodeId, info}` (`A/DatabaseHelper.kt:451-492`).
- iOS: `getAllItemsDecoded(forItemGroup:atItemCollectionID:)` (was `getAllEpisodesDecoded(forSeason:atSeriesID:)`, batch 2.2) (`I/DowplayPlugin.swift:250-263`).

### `start_download_movie`
- Keys read: Android parses the map into `StandaloneItemMedia` (was `MovieMedia`, batch 1.12) and uses `info.download_url`, `title`, `media_type`, `media_id`, `user_id`, `profile_id` (`A/DowplayPlugin.java:142-149`). iOS force-casts `url`, `media_id` (must be an Int in a String), `title` (`I/DowplayPlugin.swift:271-273`).
- The two platforms read the URL from different keys: Android `info.download_url`, iOS `url`.
- Android: answers later, from the download service on first start/resume or first error, or at once if the item is already running/successful. iOS: answers at once.
- Result: the full downloads list.

### `start_download_episode`
- Keys read: `info.id` (Int), `info.download_url`, `info.title`, `info.order` (Android), `media_group.items_ids.tv_show_id`, `media_group.items_ids.season_id`, `media_group.season.season_number`, `media_group.season.title` (Android), `media_group.tv_show.title` (`A/DowplayPlugin.java:152-162`, `I/DowplayPlugin.swift:286-318`).
- Result: the full downloads list (same timing as the movie call on each platform).

### `pause_download` / `resume_download`
- Keys: `mediaId`, `mediaType` (camelCase, unlike the other methods). For a series, `mediaId` is the episode id.
- Android: `A/DowplayPlugin.java:164-186`. iOS: `I/DowplayPlugin.swift:320-350`.
- Result: the full downloads list.

### `cancel_download`
- Keys sent by Dart: `mediaId`, `mediaType`, `tvshowId`, `seasonId` (`lib/dowplay_method_channel.dart:90-95`).
- Android reads only `mediaId`, `mediaType` (`A/DowplayPlugin.java:188-199`).
- iOS requires `mediaType` and `mediaId` as Strings; `tvshowId` and `seasonId` must be Strings only when `mediaType` is not `"movie"` (`I/DowplayPlugin.swift:356-369`). If either is missing for an episode, it returns `false` and cancels nothing. Before 2026-12-14 (B5) a movie needed them too.
- Result: the full downloads list.

### `get_download_movie`
- Key: `media_id`.
- Android: `getDownloadMediaInfo(..., "movie", "", "")` (`A/DowplayPlugin.java:201-206`). In this result `status` and `progress` are **Strings** (`"" + value`, `A/DatabaseHelper.kt:651-653`).
- iOS: `[entry]` or `[]`; `false` on bad args (`I/DowplayPlugin.swift:175-192`).

### `get_download_episode`
- Keys: `media_id` (episode id), `tvshow_id`, `season_id`.
- Android: `A/DowplayPlugin.java:208-215` (status/progress as Strings, as above).
- iOS: `I/DowplayPlugin.swift:194-212`.
