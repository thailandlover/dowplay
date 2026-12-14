# Moving to the generic names

dowplay now has generic names for its public types: a **standalone item** (was *movie*), an
**item** (was *episode*), an **item group** (was *season*) and an **item collection** (was
*series* / *TV show*).

**Moving is optional.** Every old name still works: it compiles, behaves the same, and sends
exactly the same data to the native side. The old names only show deprecation warnings.
Saved downloads are not affected either way: storage keys, file paths and channel method names
did not change.

You can move one file at a time, and a project can mix old and new names while it moves.

## Dart

### Types

| Old (deprecated) | New | New import |
| --- | --- | --- |
| `MovieMedia` | `StandaloneItemMedia` | `package:dowplay/StandaloneItemMedia.dart` |
| `EpisodeMedia` | `ItemMedia` | `package:dowplay/ItemMedia.dart` |
| `DownloadMovie` | `StandaloneItemDownload` | `package:dowplay/StandaloneItemDownload.dart` |
| `DownloadEpisode` | `ItemDownload` | `package:dowplay/ItemDownload.dart` |

The fields, constructor parameters, `fromJson` / `toJson` and JSON keys are the same.

### JSON helpers

| Old (deprecated) | New |
| --- | --- |
| `movieMediaFromJson` / `movieMediaToJson` | `standaloneItemMediaFromJson` / `standaloneItemMediaToJson` |
| `episodeMediaFromJson` / `episodeMediaToJson` | `itemMediaFromJson` / `itemMediaToJson` |
| `downloadMovieFromJson` / `downloadMovieToJson` | `standaloneItemDownloadFromJson` / `standaloneItemDownloadToJson` |
| `downloadEpisodeFromJson` / `downloadEpisodeToJson` | `itemDownloadFromJson` / `itemDownloadToJson` |

### What stays the same

- The `Dowplay` class and its 13 methods (`playMovie`, `playEpisode`, `startDownloadMovie`, ...).
  `playMovie` now takes a `StandaloneItemMedia` and `playEpisode` an `ItemMedia`; the old types are the
  same types, so existing calls are fine.
- The maps you pass to `config`, `startDownloadMovie`, `startDownloadEpisode`, and the maps you get back.

### Example

Before:

```dart
import 'package:dowplay/MovieMedia.dart';

final media = MovieMedia(
  title: title, subTitle: subTitle, url: url, mediaId: id, mediaType: 'movie',
  userId: userId, profileId: profileId, token: token, apiBaseUrl: apiBaseUrl,
  lang: 'en', startAt: 0.0, info: info, isDownloadEnabled: true,
);
await Dowplay().playMovie(media);
```

After (only the import and the type name change):

```dart
import 'package:dowplay/StandaloneItemMedia.dart';

final media = StandaloneItemMedia(
  title: title, subTitle: subTitle, url: url, mediaId: id, mediaType: 'movie',
  userId: userId, profileId: profileId, token: token, apiBaseUrl: apiBaseUrl,
  lang: 'en', startAt: 0.0, info: info, isDownloadEnabled: true,
);
await Dowplay().playMovie(media);
```

### Notes

- The old import files do not bring the new names with them. Use the new import when you use a new name.
- `media.runtimeType.toString()` now returns the new name (for example `StandaloneItemMedia`). Code
  that compares that string must use the type itself instead (`media is StandaloneItemMedia`).
- Deprecation warnings do not stop a build. They only fail one if your project treats warnings as
  errors, for example `deprecated_member_use: error` in `analysis_options.yaml` or
  `flutter analyze --fatal-infos` in CI.

## Swift (iOS)

Only matters if your iOS code calls dowplay directly. The usual `AppDelegate` hooks did not change:
`DownloadManager.shared`, `DownloadManager.backgroundCompletionHandler`, `saveDownloadStatus()` and
`VideoPlayerViewController.orientationLock`.

| Old (deprecated) | New |
| --- | --- |
| `Season` | `ItemGroup` |
| `DownloadManager.getDownloadedMovie(_:)` | `getDownloadedStandaloneItem(_:)` |
| `DownloadManager.getDownloadedEpisode(_:seasonId:tvShowId:)` | `getDownloadedItem(_:itemGroupId:itemCollectionId:)` |
| `DownloadManager.movieIsDownloaded(_:)` | `standaloneItemIsDownloaded(_:)` |
| `DownloadManager.episodeIsDownloaded(_:season:serise:)` | `itemIsDownloaded(_:itemGroup:itemCollection:)` |
| `DownloadManager.getAllMedia(ForSerise:)` | `getAllMedia(forItemCollection:)` |
| `DownloadManager.getAllEpisodes(forSeason:atSeriesID:)` | `getAllItems(forItemGroup:atItemCollectionID:)` |
| `DownloadManager.getAllSeasonsDecoded(forSeries:sortKey:sortOrder:)` | `getAllItemGroupsDecoded(forItemCollection:sortKey:sortOrder:)` |
| `DownloadManager.getAllEpisodesDecoded(forSeason:atSeriesID:sortKey:sortOrder:)` | `getAllItemsDecoded(forItemGroup:atItemCollectionID:sortKey:sortOrder:)` |
| `MediaGroup.get(usingEpisodeID:)` | `MediaGroup.get(usingItemID:)` |

Xcode offers a fix-it on each warning that applies the new name.

Before:

```swift
let done = DownloadManager.shared.episodeIsDownloaded(id, season: seasonId, serise: showId)
```

After:

```swift
let done = DownloadManager.shared.itemIsDownloaded(id, itemGroup: seasonId, itemCollection: showId)
```

Not renamed: the `MediaManager.MediaType` cases (`.movie`, `.series`), `MediaSortKey.seasonNumber`, and the
`MediaGroup` properties (`showId`, `seasonId`, `episodeId`, `seasonName`, `showName`).

## Behaviour changes in 0.1.0

These are fixes, not renames, so they apply whichever names you use. Saved downloads are kept;
none of them touches stored data.

### Build requirement (Android)

The host app must compile with `compileSdk` 36 or higher and Android Gradle Plugin 8.6.0 or higher.
`minSdk` and `targetSdk` are not affected.

### Android

| Situation | Before | Now |
| --- | --- | --- |
| System back (gesture or button) in the player | The app went to the background (home screen), the `playMovie` / `playEpisode` future never completed, no watch time was sent, and the player was still there when the app was reopened | Same as the player's own back arrow: the player closes, the app screen shows, the future completes with `duration` / `currentTime`, and watch time is sent. Also works with predictive back (Android 16, `targetSdk` 36) |
| `resumeDownload` on a download that already finished | The file and its entry were deleted | Nothing happens; the returned list still has it as finished (`status` 3, `progress` 1.0) |

### iOS

| Situation | Before | Now |
| --- | --- | --- |
| `cancelDownload` for a movie with `tvShowId` / `seasonId` set to `null` | Returned `false` and the download went on | Cancels the movie and returns the list, as on Android. An episode still needs both ids as Strings, and still returns `false` without them |
| `startDownloadMovie(null)` / `startDownloadEpisode(null)` | The future never completed | Returns `false` (every channel method now answers when it gets no arguments) |
| A download request that is ignored (`config` not called, unusable session, same media already downloading) | Silent | Same answer as before, plus a line in the device log starting with `dowplay: startDownload ignored` |
| Watch time with no `api_base_url` | Fell back to a hard-coded server address | Nothing is sent. Through the Flutter API this cannot happen: the play methods already require `api_base_url`. Only a native app that opens `VideoPlayerViewController` itself without settings is affected |

If your app worked around any of the old behaviours (for example a timeout on `playMovie`, or never
calling `resumeDownload` on a finished item), the workaround can stay; it is not needed any more.

