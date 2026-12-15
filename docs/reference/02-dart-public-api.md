# 02. Dart public API

This is what host apps compile against. Changing any name here forces host apps to change
their code, which breaks the rule in [README.md](README.md).

## Files host apps import

| Import path | Declares |
| --- | --- |
| `package:basoma_vid/dowplay.dart` | `class Dowplay` (`lib/dowplay.dart:6`) |
| `package:basoma_vid/ItemMedia.dart` | `class ItemMedia` (`lib/ItemMedia.dart:7`), `itemMediaFromJson`, `itemMediaToJson` |
| `package:basoma_vid/StandaloneItemMedia.dart` | `class StandaloneItemMedia` (`lib/StandaloneItemMedia.dart:7`), `standaloneItemMediaFromJson`, `standaloneItemMediaToJson` |
| `package:basoma_vid/ItemDownload.dart` | `class ItemDownload` (`lib/ItemDownload.dart:7`), `itemDownloadFromJson`, `itemDownloadToJson` |
| `package:basoma_vid/StandaloneItemDownload.dart` | `class StandaloneItemDownload` (`lib/StandaloneItemDownload.dart:7`), `standaloneItemDownloadFromJson`, `standaloneItemDownloadToJson` |
| `package:basoma_vid/EpisodeMedia.dart` | deprecated: `typedef EpisodeMedia = ItemMedia` (`lib/EpisodeMedia.dart:4`), `episodeMediaFromJson`, `episodeMediaToJson` forwarding to the new ones |
| `package:basoma_vid/MovieMedia.dart` | deprecated: `typedef MovieMedia = StandaloneItemMedia` (`lib/MovieMedia.dart:4`), `movieMediaFromJson`, `movieMediaToJson` forwarding |
| `package:basoma_vid/DownloadEpisode.dart` | deprecated: `typedef DownloadEpisode = ItemDownload` (`lib/DownloadEpisode.dart:4`), `downloadEpisodeFromJson`, `downloadEpisodeToJson` forwarding |
| `package:basoma_vid/DownloadMovie.dart` | deprecated: `typedef DownloadMovie = StandaloneItemDownload` (`lib/DownloadMovie.dart:4`), `downloadMovieFromJson`, `downloadMovieToJson` forwarding |
| `package:basoma_vid/dowplay_platform_interface.dart` | `abstract class DowplayPlatform` (`lib/dowplay_platform_interface.dart:7`) |
| `package:basoma_vid/dowplay_method_channel.dart` | `class MethodChannelDowplay` (`lib/dowplay_method_channel.dart:9`) |

Notes:
- The file names are PascalCase (`EpisodeMedia.dart`), so the import paths themselves are part of the contract.
- Phase 2 batch 2.1 added the generic names. The old files stay and only hold deprecated `typedef`s and forwarding
  functions; they do not `export` the new files, so an old import brings no new name into host code. A `typedef`
  is the same type, so `MovieMedia(...)`, `MovieMedia.fromJson(...)` and passing it to `playMovie` work as before.
  The only visible change: `runtimeType.toString()` gives the new name (nothing in `lib/` or the example uses it).
  How to move to the new names: [MIGRATION.md](../MIGRATION.md).
- `StandaloneItemDownload` and `ItemDownload` (the old `DownloadMovie` / `DownloadEpisode`) are not referenced by any file in `lib/`. The example app imports and builds them (`example/lib/main.dart:5-6`, `:32`, `:138`). Host apps may do the same, so they are public API.

## class Dowplay

All methods forward to `DowplayPlatform.instance` (`lib/dowplay.dart:6-62`).

| Dart method (`lib/dowplay.dart`) | Channel method string (`lib/dowplay_method_channel.dart`) | Arguments sent |
| --- | --- | --- |
| `playEpisode(ItemMedia)` (was `EpisodeMedia`) :7 | `play_episode` :17 | `media.toJson()` |
| `playMovie(StandaloneItemMedia)` (was `MovieMedia`) :11 | `play_movie` :24 | `media.toJson()` |
| `config(Map)` :15 | `config_downloader` :31 | the map as given; returns `Future<bool?>` |
| `getDownloadsList()` :19 | `get_downloads_list` :38 | none |
| `getTvShowSeasonsDownloadList(Map)` :23 | `tvshow_seasons_downloads_list` :46 | the map as given |
| `getSeasonEpisodesDownloadList(Map)` :27 | `season_episodes_downloads_list` :54 | the map as given |
| `startDownloadMovie(dynamic)` :31 | `start_download_movie` :61 | the item as given |
| `startDownloadEpisode(dynamic)` :35 | `start_download_episode` :68 | the item as given |
| `pauseDownload(mediaId, mediaType)` :39 | `pause_download` :75 | `{"mediaId", "mediaType"}` |
| `resumeDownload(mediaId, mediaType)` :43 | `resume_download` :82 | `{"mediaId", "mediaType"}` |
| `cancelDownload(mediaId, mediaType, tvShowId, seasonId)` :47 | `cancel_download` :90 | `{"mediaId", "mediaType", "tvshowId", "seasonId"}` |
| `getDownloadMovie(mediaId)` :53 | `get_download_movie` :102 | `{"media_id"}` |
| `getDownloadEpisode(mediaId, tvShowId, seasonId)` :57 | `get_download_episode` :110 | `{"media_id", "tvshow_id", "season_id"}` |

Every method except `config` returns `Future<dynamic>`. The shapes native sends back are in
[03-channel-contract.md](03-channel-contract.md).

## Model classes and their JSON keys

These keys are what native reads, so they are part of the channel contract.

| Class | Dart field → JSON key |
| --- | --- |
| `MovieMedia` (`lib/MovieMedia.dart`) | title→`title`, subTitle→`sub_title`, url→`url`, mediaId→`media_id`, mediaType→`media_type`, userId→`user_id`, profileId→`profile_id`, token→`token`, apiBaseUrl→`api_base_url`, lang→`lang`, startAt (double)→`start_at`, info (Map)→`info`, isDownloadEnabled (bool)→`is_download_enabled` |
| `EpisodeMedia` (`lib/EpisodeMedia.dart`) | mediaType, userId, profileId, token, apiBaseUrl, lang, startAt (double), info (Map), mediaGroup (Map?)→`media_group`, isDownloadEnabled (bool?) |
| `DownloadMovie` (`lib/DownloadMovie.dart`) | title, subTitle, url, mediaId, mediaType, userId, profileId, info, isDownloadEnabled (no token, apiBaseUrl, lang, startAt) |
| `DownloadEpisode` (`lib/DownloadEpisode.dart`) | mediaType, userId, profileId, info, mediaGroup?, isDownloadEnabled (no token, apiBaseUrl, lang, startAt) |

## SDK constraint

`pubspec.yaml:10-11`: `sdk: '>=2.19.2 <3.0.0'`, `flutter: ">=2.5.0"`. Changing these changes
which host apps can resolve the package. See [07-dependencies.md](07-dependencies.md).
