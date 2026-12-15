# 08. Naming map

Goal of the renaming work: move code names from movie/episode/brand-specific to generic,
**without** touching any value in [04-do-not-rename.md](04-do-not-rename.md).

Legend:
- **INTERNAL**: only used inside the plugin. Safe to rename if every use is renamed together.
- **PUBLIC**: reachable from host code. Rename only with a kept alias (Dart `typedef`, Swift `typealias`) so old host code still compiles.
- **BOUNDARY**: a value on the channel, on disk, or on the server. Never rename.

## Vocabulary (agreed with the owner, 2026-12-12)

Every new name uses these words. No new code name refers to movies, series, seasons,
episodes or the brand.

| Concept today | New word | Meaning |
| --- | --- | --- |
| Series / TvShow | `Collection` | A set of item groups |
| Season | `ItemGroup` | A set of items inside a collection |
| Episode | `Item` | One playable entry inside an item group |
| Movie | `StandaloneItem` | One playable entry with no group |
| Media (the playable data) | `ItemMedia` | What the player and the downloader receive |
| `KeeUser` (user id, profile id, token) | `UserSession` | The signed-in user the plugin works for |
| `keeId` (the server's id of a media) | `remoteId` | The id the server knows the item by |

Rules:

- The brand prefix `Kee` is dropped, not replaced by another prefix.
- Only code names change. Every string value stays byte-for-byte: `"movie"`, `"series"`,
  `"episode"`, `"movies"`, table and column names, `*.kee*` file names, channel keys, JSON keys.
- One name per change. Each change runs the full check: build on both platforms, the iOS
  tests, the baseline buttons on both devices, and a comparison with `baseline/`.

## Dart (`lib/`)

| Name | Kind | Status |
| --- | --- | --- |
| `Dowplay`, its 13 methods | class / methods | PUBLIC |
| `EpisodeMedia`, `MovieMedia`, `DownloadEpisode`, `DownloadMovie` + their file names | classes / import paths | PUBLIC; since batch 2.1 deprecated `typedef`s of `ItemMedia`, `StandaloneItemMedia`, `ItemDownload`, `StandaloneItemDownload` (new files of the same names). The old files and names stay |
| `DowplayPlatform`, `MethodChannelDowplay` | classes | PUBLIC |
| JSON keys in the models (`media_group`, `start_at`, ...) | values | BOUNDARY |

## Android

| Name | Where | Status |
| --- | --- | --- |
| `DowplayPlugin` | `pubspec.yaml:29` | BOUNDARY (plugin registration) |
| `CustomPlayerActivity`, `DownloadService` | manifest | BOUNDARY |
| `DownloadCoordinator` (was `DownloaderDowPlay`, batch 1.6), `DatabaseHelper`, `DownloadManagerStatus` (was `DownloadManagerSTATUS`, batch 1.5), `WatchTimeReporter` (was `RetrofitBuildRequest`, batch 1.2), `ApiService` | class names | INTERNAL |
| `StandaloneItemMedia` (was `MovieMedia`, batch 1.12), `ItemMedia` and nested `Item`, `ItemGroup`, `ItemCollection`, `NextItem` (were `EpisodeMedia`, `Episode`, `Season`, `TvShow`, `NextEpisode`, batch 1.13), `ItemsIds`, `LastWatching` | Kotlin class names | INTERNAL (Gson maps by `@SerializedName`) |
| `@SerializedName("...")` strings | model keys | BOUNDARY |
| `getAllItemGroups`, `getAllItems`, `saveItemGroupDataInDB`, `saveItemDataInDB`, ... (were `getAllSeasons`, `getAllEpisodes`, `saveSeasonDataInDB`, `saveEpisodeDataInDB`, ..., batch 1.13) | functions | INTERNAL |
| Constant names `item_groups_table`, `items_table`, `COL_item_group_id`, `COL_item_id`, `COL_item_data` (were `seasons_table`, `episodes_table`, `COL_season_id`, `COL_episode_id`, `COL_episode_data`, batch 1.13) | Kotlin names | INTERNAL |
| Their string values `"seasons_table"`, `"episode_id"`, ... | DB names | BOUNDARY |
| `"movie"`, `"series"`, `"episode"` literals | stored / sent values | BOUNDARY |
| Intent extra keys `"PlayMovieData"`, `"season_id"`, ... | both ends inside the plugin | INTERNAL (rename both ends together) |
| Layout file names | produce binding class names | INTERNAL (rename with all binding uses) |
| Directory `"downplay"` | files on device | BOUNDARY |

## iOS

| Name | Where | Status |
| --- | --- | --- |
| `DowplayPlugin` | `pubspec.yaml:31` | BOUNDARY |
| `DownloadManager`, `.backgroundCompletionHandler`, `.shared`, `.saveDownloadStatus()` | host AppDelegate | PUBLIC |
| `VideoPlayerViewController`, `.orientationLock` | host AppDelegate | PUBLIC (also nib name, `MediaManager.swift:39`) |
| `UserSession` (was `KeeUser`, batch 1.7; old name kept as a deprecated `typealias`) | `Data Models/UserSession.swift:11` | `public` type, but its properties and memberwise init are internal (`UserSession.swift:12-14`). INFERENCE: a host cannot build one, so it is effectively INTERNAL. |
| `HostAppSettings.userSession` property and `userSession:` init label (were `KeeUser` / `KeeUser:`, batch 1.8) | `HostAppSettings.swift:12` | INTERNAL |
| `Media.remoteId` (was `keeId`, batch 1.10) | `Media.swift:17` | INTERNAL (its value is BOUNDARY: sent as `media_id`) |
| `MediaManager` (file `MediaManager.swift`, was `MeidaManager.swift`, batch 1.4) | | `public`; no host use found in the example. File name is INTERNAL, but see the iOS file rule below. |
| `NetworkOperationsManager` (was `NetworkOperatinosManager`, batch 1.1), `DownloadManagerError` (was `DonwloadManagerError`, batch 1.3; old name kept as a deprecated `typealias`) | | INTERNAL / `public` enum |
| `SettingsGroup`, `SettingsOptionView`, `VideoPlayerSettingsViewController`, `SSBadgeButton`, `DebugLabel` | xib `customClass` | INTERNAL, but the xib must be edited with it (see [04](04-do-not-rename.md#8-ios-names-resolved-at-runtime)) |
| `MediaType` case values `"movie"`, `"series"`; `version_3_value` `"movies"`/`"series"`; `version_4_value` `"movie"`/`"episode"` | `MediaManager.swift:138-158` | BOUNDARY |
| `MediaRetrivalType` raw values | `DownloadedMedia.swift:10-15` | BOUNDARY |
| `MediaRetrivalType` case names `ItemCollectionInfo`, `ItemGroupInfo`, `ItemInfo`, `StandaloneItemInfo` (were `SeriseInfo`, `SeasonInfo`, `EpisodeInfo`, `MovieInfo`, batch 1.14); `playItem`, `playStandaloneItem`, `startDownloadItem`, `startDownloadStandaloneItem`, `getDownloadItem`, `getDownloadStandaloneItem`, `itemCollectionItemGroupsDownloadList`, `itemGroupItemsDownloadList`, `FilesManager` helpers, `DownloadedMedia.itemGroups` (were `playEpisode`, `playMovie`, `startDownloadEpisode`, `startDownloadMovie`, ..., `seasons`, batch 1.14) | internal names (53, list in [PLAN](PLAN.md) 1.14) | INTERNAL |
| `MediaGroup` property names `showId`, `seasonId`, `episodeId`, `seasonName`, `showName` | Codable on disk + result keys | BOUNDARY |
| `ItemGroup` (was `Season`); `DownloadManager` `getDownloadedStandaloneItem`, `getDownloadedItem`, `standaloneItemIsDownloaded`, `itemIsDownloaded`, `getAllMedia(forItemCollection:)`, `getAllItems`, `getAllItemGroupsDecoded`, `getAllItemsDecoded`; `MediaGroup.get(usingItemID:)` (batch 2.2) | `DownloadedMedia.swift:183`, `DownloadManager.swift`, `MediaGroup.swift:62` | PUBLIC: every old name kept as a deprecated `typealias` / forwarding method ([MIGRATION.md](../MIGRATION.md)) |
| `FilesManager` methods `getDownloadedStandaloneItemById`, `deleteStandaloneItemBy`, `deleteItemById`, `deleteItemGroup`, `deleteItemCollection`, `getDownloadedItem`, `getFileForStandaloneItem`, `getFileForItem`, `getItemGroups`, `getItems` (were movie / episode / season / series names, batch 2.2) | `FilesManager.swift` | `public` but unreachable from a host: `init` is `private`, `shared` / `setUser` / `forUser` are internal, and no public API returns a `FilesManager`. Renamed with no alias |
| File names `*.keetmp`, `*.keeresume`, `*.keeinfo`, `dmList.keeImportant`, `serise.keeinfo`, `seasons.keeinfo` | disk | BOUNDARY |
| `"Season \(n)"` string | becomes the stored `seasonName` (`ios/Classes/DowplayPlugin.swift:96`, `ios/Classes/DowplayPlugin.swift:306`) | BOUNDARY |
| Header comments (were `KeeCustomPlayer`, `UnitOneFramework`; now `dowplay`, batch 1.11) | line 3 of 14 Swift files | INTERNAL |
| xib `customModule="KeeCustomPlayer"` | 3 xibs | see [10-open-questions.md](10-open-questions.md) |

## iOS file names (tested 2026-12-12, batch 1.4)

Renaming, adding or removing a Swift file in `ios/Classes` breaks an incremental build on a
machine that already has `Pods/`: Flutter re-runs `pod install` only when the app's Xcode
project, `Podfile`, `podhelper.rb` or the pod lock files change
(`packages/flutter_tools/lib/src/macos/cocoapod_utils.dart:78-98`,
`packages/flutter_tools/lib/src/macos/cocoapods.dart:327-344` in the Flutter SDK), not when a
plugin's files change.

| Step | Result |
| --- | --- |
| Build, old file name | built |
| Rename the file, build | `Build input file cannot be found: .../MeidaManager.swift` |
| `flutter clean`, build | Flutter ran `pod install` itself; built |

No host code changes. The host runs `flutter clean` once after updating dowplay
(see the release notes in [PLAN.md](PLAN.md#release-notes-for-010)). Android has no such
step: Gradle compiles every file in the source folder.

## Practical rule

```
Rename code name   →  keep every string value byte-for-byte
Rename public name →  add the new name, keep the old one as an alias
Rename a class used by a xib/nib/manifest  →  edit that file in the same change
```
