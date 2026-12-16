# Plan

Goal: generic names and current libraries, with no change in behaviour. A host app that is already in
production moves to the new version and its users keep their downloads
([README.md](README.md#the-rule-every-change-must-keep)). For 0.1.0 the one host-code change is the package name
([MIGRATION.md](../MIGRATION.md#2-steps)).

Every step waits for the owner's explicit go-ahead. Nothing is installed, downloaded or called outside the
machine without it.

## Status

| Phase | What | Status |
| --- | --- | --- |
| 0 | Baseline: the example drives every channel method on both platforms; results saved in [baseline/](baseline/ios-simulator.md) | done (tag `baseline-verified`) |
| 1 | Internal renames, one name per batch (1.1 to 1.14) | done |
| 1b | Dead code removal (1b.1 to 1b.5) | done |
| 2 | Generic public Dart and Swift names, old names kept as deprecated aliases (2.1, 2.2) | done |
| 3 | Android library upgrades in one batch (3.1); PRDownloader kept | done |
| 4 | Backlog items B2, B5, B6, B8, B9, B10, B11, B13, B16, B17, B19, B20 | done or closed |
| Release | `basoma_vid` 0.1.0 on OnePub (private) | published 2026-12-15 |

Every batch, its checks and the 19 upgrade runs: [history-0.1.0.md](history-0.1.0.md).

## How every change is checked

```text
change  →  run the same checks as the baseline  →  compare with baseline/
                                                    any difference = stop
        →  upgrade over production (after every batch and at the end of every phase)
```

The upgrade check installs the new build over a saved production build that has downloads, and proves the
users keep them. The procedure, the saved state and the scripts are in [testing.md](testing.md).

## Release 0.1.0

What host developers do: [MIGRATION.md](../MIGRATION.md).

Build requirement on hosts: Android `compileSdk` 36 or higher and Android Gradle Plugin 8.6.0 or higher, read from
the libraries' AAR metadata (media3 1.11.1 sets `minCompileSdk` 36, `androidx.core` 1.16.0 sets 35 and AGP 8.6.0).
`minSdk` and `targetSdk` are not affected.

Packaging: `pubspec.yaml` has `version: 0.1.0` and `publish_to: none`, so an accidental `pub publish` cannot
reach the public pub.dev. `.pubignore` repeats the root `.gitignore` rules (a `.pubignore` replaces it when
publishing) and leaves out `example/`, `docs/`, `test/` and any `local_config*.dart`. `README.md` and
`CHANGELOG.md` are empty on purpose (private package; the changes are in [MIGRATION.md](../MIGRATION.md)).
`LICENSE` is a proprietary all-rights-reserved notice (holder chosen by the owner). `ios/basoma_vid.podspec`
(`0.0.4`) and `android/build.gradle` (`0.0.3`) keep their own version strings, untouched.

Publishing (the owner publishes): `onepub pub private` writes the repository URL into `publish_to`, the owner
publishes, then `publish_to` goes back to `none` uncommitted, so the URL never reaches git. A published version
cannot be replaced; the next publish needs a new version number. The 0.1.0 dry run listed 113 files (100 KB), the
expected list: no `example/`, `docs/`, `test/`, hidden files or `local_config*.dart`. Its warnings were the ones
chosen on purpose (no homepage, empty CHANGELOG) plus the uncommitted `publish_to` line.

Package rename to `basoma_vid` (2026-12-15, owner's decision): `pubspec.yaml` `name`; the podspec renamed to
`ios/basoma_vid.podspec` with `s.name = 'basoma_vid'`; every `package:dowplay/` import (lib, test, example);
`import basoma_vid` in the example's `AppDelegate.swift` and the 3 iOS test files; RunnerTests `-framework basoma_vid`
in the example's Xcode project; `customModule` in `VideoPlayerViewController.xib` (ignored at build time, see
[10 #2](10-open-questions.md)). `Extension.swift:5` is `org.cocoapods.basoma-vid`: CocoaPods writes the pod name's `_`
as `-` in the bundle id (seen in the built framework), and with `basoma_vid` the player would not find its xibs and
images. The plugin's `linux/`, `macos/` and `windows/` stubs and their `pubspec.yaml` entries were removed (owner's
decision); the example keeps its own desktop folders. Not renamed: the `Dowplay` class, the `lib/dowplay.dart` file,
the channel `"dowplay"`, the Android package `com.dowplay.dowplay`, `DowplayPlugin`, `android/settings.gradle`,
storage names, log strings. Checks: Dart tests 19/19, iOS tests 36/36, Android on-device tests 6/6, both example
builds, `flutter analyze` with no error or warning; the built nibs name `basoma_vid` classes; upgrade run 19. Tag `basoma_vid-0.1.0`
is on `528d95f`: the last commit that touches shipped files before the publish was logged (INFERENCE from the times).

## Next

Each item needs the owner's decision before work starts.

1. Open backlog items ([BACKLOG.md](BACKLOG.md)): B3 (token at rest on iOS), B7 (iOS group keys never removed),
   B14 and B15 (example buttons), B18 (iOS pause → resume, deferred), B21 (Dart SDK line), B22 (Android download
   cap), B23 (iOS list not filtered by user), B24 (iOS list read on the main thread).
2. Names left on purpose, to revisit only if wanted:
   - The 13 `Dowplay` methods keep their movie/episode words (owner, 2026-12-14: keep for now). Renaming them
     means keeping the old ones as deprecated wrappers.
   - Swift enum cases (`MediaType.movie` / `.series`, `MediaSortKey.seasonNumber`) and the `MediaGroup` properties
     (they are the stored keys) stay (owner's decision).
   - iOS local names that share a name with one of those (`season`, `series`, `movie`, `seasonId`, ...): a token
     rename cannot tell them apart; they can be renamed by hand, function by function.
   - `public` iOS API with no caller in the plugin stays, because a host may call it:
     `DownloadManager.pauseDownloadForAllMedia`, `MediaManager.getDownloadingList`,
     `MediaManager.mediaPlayerApplyAction`, `VideoPlayerViewController.getPlayingMediaInfo`, the `UOAnimator`
     functions, and the `jsonData` / `jsonFormattedString` dictionary extension.
3. Open questions that block some of the above: [10-open-questions.md](10-open-questions.md).

## Commits

Docs and code always go in separate commits. Each one is handed over as a ready-to-run command.
