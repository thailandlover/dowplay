# Moving to basoma_vid 0.1.0

For developers of a Flutter app that uses the `dowplay` plugin today. Version 0.1.0 is the same plugin under a
new package name, with a few fixes. Your users keep their downloads: nothing stored on the device changes.

## At a glance

| What | Kind | Section |
| --- | --- | --- |
| Get access to the private package repository | Required, once per machine | [1. Before you start](#1-before-you-start) |
| Android: `compileSdk` 36+ and Android Gradle Plugin 8.6.0+ | Required if your app is below | [1. Before you start](#build-requirements) |
| Switch the dependency and the imports to `basoma_vid` | Required | [2. Steps](#2-steps) |
| Check the move on a device | Recommended | [3. Check after moving](#3-check-after-moving) |
| Fixes that change behaviour | Read | [5. Behaviour changes](#5-behaviour-changes-in-010) |
| New generic type names | Optional, any time | [6. Generic names](#6-generic-names-optional) |

## 1. Before you start

### Access

The package comes from a private pub repository on OnePub, not from git. The package owner adds you to the OnePub
organisation and sends you the repository URL. Then, once per machine:

```bash
dart pub global activate onepub
onepub login
```

After that, `flutter pub get` downloads the package with no further sign-in. A CI machine also needs access; ask
the package owner how to set it up there.

### Build requirements

| Platform | Requirement | Changed in 0.1.0? |
| --- | --- | --- |
| Android | `compileSdk` 36 or higher | Yes (was 34). The newer player and support libraries need it |
| Android | Android Gradle Plugin 8.6.0 or higher | Yes |
| Android | `minSdk` 26, `targetSdk` your own | No |
| iOS | Deployment target 15.0 | No |

Check `compileSdk` in `android/app/build.gradle` and the AGP version in `android/settings.gradle` (or
`android/build.gradle`) before you start.

## 2. Steps

1. **`pubspec.yaml`:** replace the `dowplay` git dependency with:

   ```yaml
   dependencies:
     basoma_vid:
       hosted: <repository URL from the package owner>
       version: ^0.1.0
   ```

2. **Dart imports:** every `package:dowplay/...` becomes `package:basoma_vid/...`. The file names after the slash
   and the class names stay the same (`package:basoma_vid/dowplay.dart` still declares `Dowplay`). A search and
   replace of `package:dowplay/` with `package:basoma_vid/` is enough.

3. **iOS native code:** `import dowplay` becomes `import basoma_vid` (usually only in `AppDelegate.swift`).
   `DownloadManager`, `VideoPlayerViewController` and their members keep their names.

4. **Clean and rebuild:**

   ```bash
   flutter clean
   flutter pub get
   cd ios && pod install
   ```

   `flutter clean` is needed once. Without it, a machine that already has `ios/Pods/` can fail with
   `Build input file cannot be found`, and an old `dowplay.framework` can stay inside `build/`. Flutter regenerates
   `GeneratedPluginRegistrant` by itself; in `Podfile.lock` the `dowplay` pod becomes `basoma_vid`.

5. **Android:** nothing beyond steps 1 and 2. The plugin still registers as `com.dowplay.dowplay.DowplayPlugin`.

## 3. Check after moving

Install the new build **over** the build your users have today (do not uninstall first), on a device or simulator
that already has finished downloads:

- [ ] `flutter pub get` resolves `basoma_vid` 0.1.0, and no `dowplay` package is left in `pubspec.lock`.
- [ ] iOS: `Podfile.lock` lists `basoma_vid`, not `dowplay`.
- [ ] Both platforms build.
- [ ] The downloads list shows the same items as before, all finished.
- [ ] A downloaded item plays with the network off.
- [ ] A new download starts and finishes.
- [ ] Android: system back in the player returns to your app (see [5. Behaviour changes](#android)).

## 4. Troubleshooting

| Problem | Cause | Fix |
| --- | --- | --- |
| `flutter pub get` cannot download `basoma_vid` | No access to the private repository on this machine | `onepub login` ([Access](#access)); on CI, ask the package owner |
| iOS: `Build input file cannot be found` | Old `ios/Pods/` from the `dowplay` pod | `flutter clean`, then build again |
| Android build asks for a higher `compileSdk` or Android Gradle Plugin | The app is below the [build requirements](#build-requirements) | Raise `compileSdk` to 36+ and AGP to 8.6.0+ |
| Builds fail on deprecation warnings | The project treats warnings as errors (`deprecated_member_use: error`, `flutter analyze --fatal-infos`) | Move to the [generic names](#6-generic-names-optional), or relax that rule. Only the old type names warn |

## What does not change

The `Dowplay` class and its 13 methods, the channel name, the Android package `com.dowplay.dowplay`, the plugin
class `DowplayPlugin`, every storage name and path, and the iOS background download session id (it comes from the
host app's bundle id). So users keep their downloads.

How this was checked:

- On the plugin's example app, Android and iOS: the new version installed over a production build that had
  downloads; the downloads were all there and played offline.
- On a production host app (2026-12-15): a movie and an episode were downloaded with the current release, then
  the app was moved to `basoma_vid` (dependency, imports, `AppDelegate.swift`) and installed over it on the iOS
  simulator. Both downloads were still listed as finished, their files were byte-identical, and both played from
  where they had stopped. The Android build also succeeded.

The plugin no longer declares macOS, Linux or Windows. Those were template stubs that only answered
`getPlatformVersion`; no download or player feature ever ran there.

## 5. Behaviour changes in 0.1.0

These are fixes, not renames, so they apply whichever names you use. None of them touches stored data.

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

If your app worked around any of the old behaviours (for example a timeout on `playMovie`, or never calling
`resumeDownload` on a finished item), the workaround can stay; it is not needed any more.

## 6. Generic names (optional)

The package now has generic names for its public types: a **standalone item** (was *movie*), an **item** (was
*episode*), an **item group** (was *season*) and an **item collection** (was *series* / *TV show*).

**Moving is optional.** Every old name still works: it compiles, behaves the same, and sends exactly the same data
to the native side. The old names only show deprecation warnings. Saved downloads are not affected either way:
storage keys, file paths and channel method names did not change.

You can move one file at a time, and a project can mix old and new names while it moves.

### Dart

#### Types

| Old (deprecated) | New | New import |
| --- | --- | --- |
| `MovieMedia` | `StandaloneItemMedia` | `package:basoma_vid/StandaloneItemMedia.dart` |
| `EpisodeMedia` | `ItemMedia` | `package:basoma_vid/ItemMedia.dart` |
| `DownloadMovie` | `StandaloneItemDownload` | `package:basoma_vid/StandaloneItemDownload.dart` |
| `DownloadEpisode` | `ItemDownload` | `package:basoma_vid/ItemDownload.dart` |

The fields, constructor parameters, `fromJson` / `toJson` and JSON keys are the same.

#### JSON helpers

| Old (deprecated) | New |
| --- | --- |
| `movieMediaFromJson` / `movieMediaToJson` | `standaloneItemMediaFromJson` / `standaloneItemMediaToJson` |
| `episodeMediaFromJson` / `episodeMediaToJson` | `itemMediaFromJson` / `itemMediaToJson` |
| `downloadMovieFromJson` / `downloadMovieToJson` | `standaloneItemDownloadFromJson` / `standaloneItemDownloadToJson` |
| `downloadEpisodeFromJson` / `downloadEpisodeToJson` | `itemDownloadFromJson` / `itemDownloadToJson` |

#### What stays the same

- The `Dowplay` class and its 13 methods (`playMovie`, `playEpisode`, `startDownloadMovie`, ...).
  `playMovie` now takes a `StandaloneItemMedia` and `playEpisode` an `ItemMedia`; the old types are the
  same types, so existing calls are fine.
- The maps you pass to `config`, `startDownloadMovie`, `startDownloadEpisode`, and the maps you get back.

#### Example

Before:

```dart
import 'package:basoma_vid/MovieMedia.dart';

final media = MovieMedia(
  title: title, subTitle: subTitle, url: url, mediaId: id, mediaType: 'movie',
  userId: userId, profileId: profileId, token: token, apiBaseUrl: apiBaseUrl,
  lang: 'en', startAt: 0.0, info: info, isDownloadEnabled: true,
);
await Dowplay().playMovie(media);
```

After (only the import and the type name change):

```dart
import 'package:basoma_vid/StandaloneItemMedia.dart';

final media = StandaloneItemMedia(
  title: title, subTitle: subTitle, url: url, mediaId: id, mediaType: 'movie',
  userId: userId, profileId: profileId, token: token, apiBaseUrl: apiBaseUrl,
  lang: 'en', startAt: 0.0, info: info, isDownloadEnabled: true,
);
await Dowplay().playMovie(media);
```

#### Notes

- The old import files do not bring the new names with them. Use the new import when you use a new name.
- `media.runtimeType.toString()` now returns the new name (for example `StandaloneItemMedia`). Code
  that compares that string must use the type itself instead (`media is StandaloneItemMedia`).
- Deprecation warnings do not stop a build. They only fail one if your project treats warnings as
  errors, for example `deprecated_member_use: error` in `analysis_options.yaml` or
  `flutter analyze --fatal-infos` in CI.

### Swift (iOS)

Only matters if your iOS code calls the plugin directly. The usual `AppDelegate` hooks did not change:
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
