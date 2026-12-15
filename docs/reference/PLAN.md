# Plan

Goal: generic names and current libraries, with no change in behaviour. A host app that is
already in production only bumps the dowplay version, changes no code, and its users keep
their downloads ([README.md](README.md#the-rule-every-change-must-keep)).

Every step waits for the owner's explicit go-ahead. Nothing is installed, downloaded or
called outside the machine without it.

## How each phase is checked

```
change  →  run the same checks as the baseline  →  compare with docs/reference/baseline/
                                                    any difference = stop
```

## Upgrade over production

The proof that users keep their downloads. Run after every batch (owner's decision,
2026-12-13), and at the end of every phase.

Saved starting point, made once from the production code (`941eccc`, what branch `v-0.0.7`
points to) and kept outside git:

- Android: an emulator snapshot of the production build with a movie and an episode downloaded.
- iOS: the production `Runner.app` and a copy of its data container with the same downloads.

The example app around the plugin is today's (its Gradle files, `local_config.dart`); only the
plugin code is the production one. If the saved state is lost, rebuild it the same way.

```
1. Restore the saved starting point (production build + its downloads)
2. Install the new build over it, without uninstalling
3. Check: same downloads list, files still there, offline playback still works
```

Set up 2026-12-13 from `git archive 941eccc`, outside the repo (`/tmp/dowplay-baseline/`, lost on
reboot; rebuild it the same way). Restoring it was tested on both platforms: the restored state
matches the saved one.

| Run | New code | Android | iOS |
| --- | --- | --- | --- |
| 1 (2026-12-13) | batches 1.1–1.7 | The 3 lists, both `get_download_*`, DB rows and files are byte-identical before and after (same file names: nothing re-downloaded). Offline: the episode plays 00:32 → 00:45 and the movie 00:43 → 01:04 | Lists and `get_download_*` the same once parsed (the log drops a space where the example splits long lines). All 9 files under `DownloadCache` and the UserDefaults file are byte-identical. Movie and episode open with the green download icon and play the local file |
| 2 (2026-12-13) | batches 1.1–1.8 | Not rerun: 1.8 changes no Android file, so run 1 still holds | Lists and `get_download_*` the same once parsed; files, records and UserDefaults byte-identical; movie and episode open with the green download icon and play |
| 3 (2026-12-13) | batches 1.1–1.9 | Not rerun: 1.9 changes no Android file | Lists and `get_download_*` the same once parsed; files, records and UserDefaults byte-identical; movie and episode open with the green download icon and play |
| 4 (2026-12-13) | batches 1.1–1.10 | Not rerun: 1.10 changes no Android file | Lists and `get_download_*` the same once parsed; files and records byte-identical; UserDefaults values identical; movie and episode open with the green download icon and play |
| 5 (2026-12-13) | batches 1.1–1.11 | Not rerun: 1.11 changes no Android file | Lists and `get_download_*` the same once parsed (two missing spaces in `get_download_movie` sit exactly at the log's line splits: a capture artifact); `DownloadCache` byte-identical to production; UserDefaults values identical; movie and episode open with the green download icon and play |
| 6 (2026-12-13) | batches 1.1–1.12 | The 3 lists and both `get_download_*` byte-identical to production; full DB dump identical; same file names. Airplane mode: the episode plays to 00:39, the movie 06:09 → 06:21 (it opened at its end, quirk 21, so it was rewound 30 s) | Not rerun: 1.12 changes no iOS file |
| 7 (2026-12-13) | batches 1.1–1.13 | Lists and `get_download_*` byte-identical to production; full DB dump identical; same file names. Airplane mode: the episode plays to 00:39, the movie 06:07 → 06:20 (rewound from its end, quirk 21) | Not rerun: 1.13 changes no iOS file |
| 8 (2026-12-13) | batches 1.1–1.14 | Not rerun: 1.14 changes no Android file | Lists and `get_download_*` the same once parsed (one missing space in `get_download_movie` sits exactly at a log line split: capture artifact, as in run 5); `DownloadCache` byte-identical to production; UserDefaults identical; movie and episode open with the green download icon and play |
| 9 (2026-12-14) | batches 1.1–1.14, 1b.1–1b.2 | Lists and `get_download_*` byte-identical to production (one extra `result : true` line, the example's launch print, fell into the first capture by timing); fields identical; DB rows, files and full DB dump identical. Airplane mode: the episode plays to 00:38, the movie 06:07 → 06:20 (rewound from its end, quirk 21) | Not rerun: 1b.1–1b.2 change no iOS file |
| 10 (2026-12-14) | batches 1.1–1.14, 1b.1–1b.5 | Not rerun: 1b.3–1b.5 change no live Android line (1b.3 APK bytecode identical with line numbers masked) | Lists and `get_download_*` the same once parsed (one missing space in the movie's `watching.description` sits exactly at a log line split: capture artifact, as in runs 5 and 8); `DownloadCache` byte-identical to production; UserDefaults identical; movie and episode open with the green download icon and play |
| 11 (2026-12-14) | batches 1.1–1.14, 1b.1–1b.5, 2.1 | Lists and `get_download_*` the same as production once the 3 app launch lines that fell into the first capture by timing are dropped (engine and example prints, as in run 9); fields identical; DB rows, files and full DB dump identical. Airplane mode: the episode plays to 00:35, the movie 06:21 (rewound from its end, quirk 21). The emulator was pinned with `ANDROID_SERIAL` because a phone was also connected | Lists and `get_download_*` identical once parsed, no capture artifact this time; `DownloadCache` byte-identical to production; UserDefaults identical; movie and episode open with the green download icon and play |
| 12 (2026-12-14) | batches 1.1–1.14, 1b.1–1b.5, 2.1–2.2 | Lists and `get_download_*` the same as production once the example's launch line `result : true`, which fell into the first capture by timing, is dropped (as in run 9); fields identical; DB rows, files and full DB dump identical. Airplane mode: the episode plays to 00:48, the movie 06:29 (rewound from its end, quirk 21) | Lists and `get_download_*` identical once parsed; `DownloadCache` byte-identical to production; UserDefaults identical; movie and episode play. The first capture was cut by an AXe input block (tool); rerun after clearing it |
| 13 (2026-12-14) | batches 1.1–1.14, 1b.1–1b.5, 2.1–2.2, 3.1 | Lists and `get_download_*` the same as production once the example's launch line `result : true` is dropped (as in runs 9 and 12); fields identical; DB file byte-identical, files present with the same sizes. Airplane mode: the episode plays to 00:40, the movie 06:18 (rewound from its end, quirk 21) | Not rerun: 3.1 changes no iOS file |
| 14 (2026-12-14) | batches 1.1–1.14, 1b.1–1b.5, 2.1–2.2, 3.1, backlog B9 + B19 | Lists and `get_download_*` the same as production once the 3 app launch lines are dropped (as in run 11); fields identical; DB rows identical, DB file byte-identical, files present with the same sizes. Airplane mode: the episode plays to 00:37, the movie 06:17 (rewound from its end, quirk 21). The first install hit an emulator "Process system isn't responding" dialog (tool); redone from the snapshot | Not rerun: B9 changes no iOS file; B19 only swaps an unreachable fallback (iOS tests 35/35) |
| 15 (2026-12-14) | as run 14, plus backlog B17 | Lists, `get_download_*` and state the same as production once the app launch lines are dropped; fields identical; DB rows identical, DB file byte-identical, files present with the same sizes. Airplane mode: the episode plays to 01:35, the movie plays to its end (06:37). The emulator showed "System UI isn't responding" twice (tool); redone from the snapshot | Not rerun: B17 changes no iOS file |
| 16 (2026-12-14) | as run 15, plus backlog B5 | Not rerun: B5 changes no Android file | Lists and `get_download_*` identical once parsed; fields and file list identical; `DownloadCache` byte-identical to production; UserDefaults identical; movie and episode play. One AXe input block on the way (tool), cleared |
| 17 (2026-12-14) | as run 16, plus backlog B8 | Lists, fields and state the same as production once the launch line `result : true` is dropped; DB rows identical, DB file byte-identical, files present with the same sizes. Movie and episode play over the production state (B8 test, network on, owner's OK) | Not rerun: B8 changes no iOS file |
| 18 (2026-12-14) | as run 17, plus backlog B6 + B16 | Not rerun: B6 / B16 change no Android file | Lists and `get_download_*` identical once parsed; fields and file list identical; `DownloadCache` byte-identical to production; UserDefaults identical; movie and episode play |
| 19 (2026-12-15) | as run 18, plus the package rename to `basoma_vid` and the removed desktop stubs | Lists, fields and state the same as production once the launch line `result : true` is dropped; DB rows identical, DB file byte-identical, both files present with the same sizes. Airplane mode: the episode plays (result at 00:28), the movie plays (rewound to its end, quirk 21) | Lists and `get_download_*` identical once parsed; fields and file list identical; `DownloadCache` byte-identical to production; UserDefaults identical; movie and episode play. The app now carries `basoma_vid.framework` only; the player nib and its images load from it; no `Unknown class` in the full log |

## Phase 0: Baseline (a working reference to compare against)

| Step | What | Status |
| --- | --- | --- |
| 0.1 | Example reads links, token, ids and the API base URL from `example/lib/local_config.dart` (ignored by git; template `local_config.example.dart`) | done |
| 0.2 | Install the simulator tools from their official sources | done (AXe 2.2.0 was already installed; clickclick not needed) |
| 0.3 | Read the environment: Flutter version, booted simulator (iPhone 18 Pro Max) | done |
| 0.4 | Run the example on the simulator at commit `941eccc` | done (the example needed the UIScene lifecycle to launch on iOS 27) |
| 0.5 | Drive every button with the tools; save each method's output to `docs/reference/baseline/` | done on iOS: [baseline/ios-simulator.md](baseline/ios-simulator.md) |
| 0.6 | Offline check: download, then play the downloaded file | done on iOS (movie and episode) |
| 0.7 | Run the existing iOS tests (35, local server only) | done: 35/35 passed ([baseline](baseline/ios-simulator.md#tests)) |
| 0.8 | Repeat 0.4 to 0.6 on an Android emulator | done: [baseline/android-emulator.md](baseline/android-emulator.md) (example Gradle files moved to the toolchain the host apps use) |
| 0.9 | Tag `baseline-verified` (command for the owner) | waiting |

What 0.5 covers:

| Button | Channel method |
| --- | --- |
| Play Movie / Play Episode | `play_movie` / `play_episode` |
| Start Download Movie / Episode | `start_download_movie` / `start_download_episode` |
| Pause / Resume / Cancel | `pause_download` / `resume_download` / `cancel_download` |
| Print Downloads List | `get_downloads_list` |
| Print TvShow Seasons / Season Episodes | `tvshow_seasons_downloads_list` / `season_episodes_downloads_list` |
| Get Download Movie / Episode | `get_download_movie` / `get_download_episode` |
| (on launch) | `config_downloader` |

## Phase 1: Internal renames

Rename the names marked INTERNAL in [08-naming-map.md](08-naming-map.md). String values stay
byte-for-byte. Re-run the Phase 0 checks and compare.

One name per batch, using the vocabulary in [08](08-naming-map.md#vocabulary-agreed-with-the-owner-2026-12-12).

| Batch | Rename | Uses | Checks | Status |
| --- | --- | --- | --- | --- |
| 1.1 | iOS `NetworkOperatinosManager` → `NetworkOperationsManager` (class only; the file already had the right name) | 3 in 2 files | iOS tests 35/35; Android offline build; iOS: streamed movie closed, play result as baseline, watch-time request sent | done |
| 1.2 | Android `RetrofitBuildRequest` → `WatchTimeReporter` (class and file) | 3 in 2 files | Android offline build, installed over the previous build (downloads kept); movie closed with the on-screen back button, play result as baseline, `Watching API: Added` logged as in the baseline; iOS tests 35/35 | done |
| 1.3 | iOS `DonwloadManagerError` → `DownloadManagerError` (public enum; old name kept as a deprecated `typealias`) | 4 in 2 files | iOS tests; Android offline build; iOS: the list buttons and `get_download_*` (they call the throwing functions): same as the baseline; iOS tests 35/35 | done |
| 1.4 | iOS file `MeidaManager.swift` → `MediaManager.swift` (the class was already `MediaManager`) | 1 file | Proved the iOS file rule in [08](08-naming-map.md#ios-file-names-tested-2026-12-12-batch-14): build fails until `flutter clean`, then Flutter runs `pod install` itself and builds; Android offline build; iOS tests 35/35; iOS: episode player opens and returns its result as in the baseline | done |
| 1.5 | Android `DownloadManagerSTATUS` → `DownloadManagerStatus` (matches its file; constant values unchanged) | 23 in 4 files | Android offline build, installed over (downloads kept); app data cleared, then start → pause (status 1, held) → resume → status 3, `get_download_movie` Strings, as in the baseline; downloaded movie plays offline (uses `STATUS_SUCCESSFUL`); iOS tests 35/35 | done |
| 1.6 | Android `DownloaderDowPlay` → `DownloadCoordinator` (class and file) | 18 in 3 files (2 are comments) | Player download button run on the old and the new code from cleared app data, same steps: toast `جاري التحميل...` and blue button, permission dialogs, download completes, second tap `تم تحميل الفيديو`, same play result, for the movie and an episode. The output of the 3 lists and both `get_download_*` is byte-identical between old and new once the random file names are masked, and the DB rows and file sizes match. Channel buttons rows 5–7 and 9–14 of the Android baseline: same. Old name absent from the APK. iOS tests 35/35. Install over a build that already has downloads is left to the upgrade check | done |
| 1.7 | iOS `KeeUser` → `UserSession` (public struct and its file; old name kept as a deprecated `typealias`). The `HostAppSettings.KeeUser` property and init label are batch 1.8 | 8 in 5 files (2 are tests) | `flutter clean`, then the build ran `pod install` itself (Pods project points to `UserSession.swift`); iOS tests 35/35; iOS: movie downloaded to `DownloadCache/movies/<userId>_<profileId>/<movieId>.mp4` with `dmList`, the layout in the baseline; `get_download_movie` `status 3`; the downloaded movie plays and closing returns the baseline shape. Android does not use the name | done |
| 1.8 | iOS `HostAppSettings.KeeUser` → `userSession` (internal property and memberwise-init label) | 11 in 5 files (2 are tests) | The watch-time request was caught by a local listener (`apiBaseUrl` pointed at 127.0.0.1 for the test, then restored): for the movie and the episode, old and new send the same method, path, headers, token and body; only `time` (seconds played) differs. iOS tests 35/35. Upgrade check run 2 | done |
| 1.9 | iOS local variable `keeUser` → `userSession` in `playEpisode`, `playMovie` and `configDownloader` | 6 in 1 file | Watch-time request through the local listener: same as the capture taken before 1.8 (only `time` differs). iOS tests 35/35. Upgrade check run 3 | done |
| 1.10 | iOS `Media.keeId` → `remoteId` (internal property; its value is still sent as `media_id`) | 13 in 4 files | Watch-time request through the local listener: same as the old code and the capture taken before 1.8 (`media_id` 377530 / 64864; only `time` differs). Play results, lists and `get_download_*` the same (only the random CFNetwork temp names differ). Player download button start → pause → resume: same on old and new; download records the same once decoded. iOS tests 35/35. Upgrade check run 4 | done |
| 1.11 | iOS header comments `KeeCustomPlayer` (13) and `UnitOneFramework` (1) → `dowplay` (line 3 of each file; comments only, line numbers unchanged). The xib `customModule="KeeCustomPlayer"` is not touched ([10 #2](10-open-questions.md)) | 14 in 14 files | iOS build; iOS tests 35/35. Upgrade check run 5 | done |
| 1.12 | Android `MovieMedia` → `StandaloneItemMedia` (Gson model class and its file). `MovieMedia2.kt` is left alone: the whole file is a comment | 11 lines in 3 files (7 are comments) | APK: `StandaloneItemMedia` present, `MovieMedia` absent. Old and new code from cleared app data, same steps: (1) the player download button: same dialog, toasts `جاري التحميل...` / `تم تحميل الفيديو`, same play result; (2) the example's Start Download Movie (`start_download_movie`): same dialogs, download completes. For both, the 3 lists and both `get_download_*` are byte-identical once the random file names are masked, and the full DB dump is identical apart from those names and PRDownloader's download id. Upgrade check run 6 | done |
| 1.13 | Android group: every code name with movie/episode/season/series/tv show (57 names, 322 uses in 7 files). `EpisodeMedia` → `ItemMedia` (class and file); nested `Episode`/`Season`/`TvShow`/`NextEpisode` → `Item`/`ItemGroup`/`ItemCollection`/`NextItem`; model properties (all have `@SerializedName`); player, download and DB variables, functions and constant names. Done with a token-aware tool: names in code and inside Kotlin string templates only; string text and comments untouched (checked per file after each of 4 steps; compiled after each). Not touched: every string value, Intent keys, `*2.kt` files (whole file a comment) | 322 in 7 files | Old and new code, same script, from cleared app data: player download button for the movie and the episode; the example's start episode, start movie, pause, resume, cancel; play from downloads. Watch-time requests through the local listener (`adb reverse`, cleartext allowed in the example's debug manifest for the test, then restored): 8 identical apart from `time`. Lists, `get_download_*`, DB dump and files identical after every step (random names and PRDownloader ids masked). Upgrade check run 7 | done |
| 1.14 | iOS group: every internal code name with movie/episode/season/series/tv show (53 names, 154 uses in 5 files: `DowplayPlugin.swift`, `DownloadedMedia.swift`, `FilesManager.swift`, `DownloadManager.swift`, `VideoPlayerViewController.swift`). `MediaRetrivalType` cases `SeriseInfo`/`SeasonInfo`/`EpisodeInfo`/`MovieInfo` → `ItemCollectionInfo`/`ItemGroupInfo`/`ItemInfo`/`StandaloneItemInfo` (raw values written out and unchanged; the enum is internal); `playEpisode`/`playMovie` → `playItem`/`playStandaloneItem`; `startDownload*`, `getDownload*`, list functions, `FilesManager` private helpers, `DownloadedMedia.seasons` → `itemGroups` (not in its `CodingKeys`), locals and labels of internal functions. Same token-aware tool as 1.13; string text and comments untouched. Not touched: every `public` name and label (phase 2), `MediaGroup` Codable properties, `MediaType.movie`/`.series`, `Season`, `MediaSortKey.seasonNumber`, `moviePlayback` (Apple API), all strings, xibs, tests | 154 in 5 files | iOS build; iOS tests 35/35; built framework has the new names only (old names only inside log strings). Old and new code, same script, from a fresh install: player download button for movie and episode (start, pause, resume); the example's start episode, start movie, pause, resume, cancel; play from downloads; watch-time requests through the local listener. Lists, `get_download_*` and file names identical after every step (random CFNetwork temp names masked; paused progress is timing). B18 hit the old code in 2 of 3 runs, so a third old run was made; it completed and matched the new run. Upgrade check run 8 | done |

## Release notes for 0.1.0
What a host app does when it moves to this version. The only code change is the package name in step 1.
What a host app does when it moves to this version. No code change.

1. Replace the dowplay git dependency with `basoma_vid` from the private repository, and change the imports
   (`package:dowplay/` → `package:basoma_vid/`, Swift `import dowplay` → `import basoma_vid`):
   [MIGRATION.md, Package name in 0.1.0](../MIGRATION.md#package-name-in-010-required).
2. Run `flutter clean` once. Without it, a machine that already has `ios/Pods/` fails to build
   with `Build input file cannot be found` ([08](08-naming-map.md#ios-file-names-tested-2026-12-12-batch-14)).
   The next `flutter build` / `flutter run` runs `pod install` by itself.
3. Optional: the old Dart and Swift names now show deprecation warnings (warnings only, the build does not
   fail unless the host treats warnings as errors). Moving to the new names: [MIGRATION.md](../MIGRATION.md).
4. Android: the newer libraries (batch 3.1) need the host app to compile with `compileSdk` 36 or higher and
   Android Gradle Plugin 8.6.0 or higher (read from the libraries' AAR metadata; media3 1.11.1 sets 36,
   `androidx.core` 1.16.0 sets 35 and AGP 8.6.0). `minSdk` and `targetSdk` are not affected. The host app checked
   on 2026-12-14 has `compileSdk 37`, AGP 8.11.1 and Kotlin 2.2.20, so it needs no change.
5. Behaviour fixes from the backlog (B5, B6, B8, B16, B17, B19) are listed for host developers in
   [MIGRATION.md, Behaviour changes in 0.1.0](../MIGRATION.md#behaviour-changes-in-010). None changes stored data.

Packaging for a private pub repository (prepared 2026-12-14, not published): `pubspec.yaml` has `version: 0.1.0`
and `publish_to: none`, so an accidental `pub publish` cannot reach the public pub.dev; the owner replaces it
with the private repository URL only when publishing. `.pubignore` repeats the root `.gitignore` rules (a
`.pubignore` replaces it when publishing) and leaves out `example/`, `docs/`, `test/` and any
`local_config*.dart`. `README.md` and `CHANGELOG.md` are empty on purpose (private package; the changes are in
[MIGRATION.md](../MIGRATION.md)). `LICENSE` is a proprietary all-rights-reserved notice (holder chosen by the
owner). `ios/basoma_vid.podspec` (`0.0.4`) and `android/build.gradle` (`0.0.3`) keep their own version strings, untouched.
Published 2026-12-15 by the owner: `basoma_vid` 0.1.0 on OnePub (private). The dry run listed 113 files (100 KB), the
expected list: no `example/`, `docs/`, `test/`, hidden files or `local_config*.dart`. Its warnings were the ones chosen
on purpose (no homepage, empty CHANGELOG) plus the uncommitted `publish_to` line. Each publish: `onepub pub private`
writes the repository URL into `publish_to`, the owner publishes, then `publish_to` goes back to `none` uncommitted,
so the URL never reaches git. A published version cannot be replaced; the next publish needs a new version number.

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
builds, `flutter analyze` with no error or warning; the built nibs name `basoma_vid` classes; upgrade run 19.

## Phase 1b: Dead code removal

Remove code that never runs. An item is removed only with proof that:

- it has no live caller inside the plugin (search, then the compiler),
- a host app cannot reach it (not Dart public, not Swift `public`/`open`, not used in the host AppDelegate),
- nothing resolves it by name at runtime (manifest, xib/nib, reflection, Gson, `@objc`).

Swift `public` items with no caller in the plugin stay unless the owner decides: a host app may call them.

| Kind | Proof | Device run |
| --- | --- | --- |
| Whole file in a comment (`EpisodeMedia2.kt`, `MovieMedia2.kt`) | the built APK has the same classes | no |
| Unused class / function / constant | the three points above, and the build | yes, with the batch's platform check |
| Commented-out code inside a live file | the file's code with comments stripped is identical before and after | no |

Sources: [05-android.md](05-android.md#dead-code-no-live-caller), [06-ios.md](06-ios.md#dead-code-no-caller-outside-its-own-declaration), [BACKLOG.md](BACKLOG.md) B10. Removing `MyCrypto` does not remove its key from the git history (B1).

| Batch | Removed | Size | Checks | Status |
| --- | --- | --- | --- | --- |
| 1b.1 | Android files `EpisodeMedia2.kt`, `MovieMedia2.kt` (whole file a comment) and `MyCrypto.java` (`DecryptExample` is package-private and `getSHA256` private, so nothing in it is callable from outside the package; its only call is in a comment, `DowplayPlugin.java:121-125`). The owner searched the host app: no `MyCrypto` in its Java/Kotlin code (the host's own Dart class `MyCrypto` is unrelated) | 3 files, 342 lines | APK built before and after: the class list differs only by `com/dowplay/dowplay/MyCrypto`; the other 78 plugin classes have identical bytecode (dexdump, string-pool indices and code addresses masked). No device run: no live line changes | done |
| 1b.2 | Android unused members: `DownloadCoordinator.getDownloadMediaByDownloadID`, `DatabaseHelper.getMediaDownloadDataFromDB`, `DatabaseHelper.checkIfMediaHasDataInMainTable`, `DownloadManagerStatus.STATUS_UNKNOWN`, `DowplayPlugin.REQUEST_FOR_PLAY_STANDALONE_ITEM` / `REQUEST_FOR_PLAY_ITEM` (private), `CustomPlayerActivity.openPiPSettings`, `CustomPlayerActivity.viewCustomControlViewBinding` (private `lazy`, never read) and the imports only they used (`CustomControlViewBinding`, `Intent`, `Uri`), `DownloadService` local `isDone` (never read). No live use (search with comments and strings stripped; remaining hits are inside comments). The owner searched the host app's Java/Kotlin: none of the public ones is used | 125 lines in 6 files (deletions only) | APK before/after, bytecode compared by content (pool indices, addresses, line numbers and synthetic lambda numbers masked): removed exactly the deleted members, their `lazy` lambda and the `TypeToken` class of `getMediaDownloadDataFromDB`; the constructor of `CustomPlayerActivity` lost only the `lazy(...)` creation; `DownloadService`'s thread lambda lost only `const 0` (`isDone = false`), its 64 calls and strings in the same order; everything else identical. Upgrade check run 9. Old and new code, same script: player download button (movie, episode), the example's start episode, start movie, pause, resume, cancel, play from downloads. Lists, `get_download_*`, DB rows, full DB dump and files identical after every step (random names, PRDownloader ids masked; in part 1 the old run's episode was still at 88 % when captured, so its status/progress are timing); watch-time requests 4 + 4 identical apart from `time`. Parts 2–3 were rerun on both sides after a test-tool fault (a failed UI dump left a stale file, so one tap hit the wrong button; the helpers now delete it before each dump) | done |
| 1b.3 | Android commented-out code: 181 comment groups in 7 files read one by one. Removed: commented-out code (old functions such as `onActivityResult` and the old permission code, `Log.d`/`println` lines, replaced calls) and the short labels that only named that code; kept: every explanatory comment, KDoc, and separator lines. One inline case: `} /*else if ... openPiPSettings ... */ else {` → `} else {`. Kotlin nested comments handled (`CustomPlayerActivity.kt` old 324-340). Side effects: the Android comment links (B19) and the comment with user/profile ids (B4) are gone | 571 lines in 7 files | Per file, the code with comments stripped (nesting-aware) is identical before and after; no kept comment changed; no comment added. APK bytecode identical once line numbers are masked (1302 = 1302 units). No device run: no live line changed | done |
| 1b.4 | iOS internal unused items, triaged one by one: in `VideoPlayerViewController.swift` `class UserObject`, `final class DeviceOrientation`, `extension UIViewController { setDeviceOrientation }`, `extension UIInterfaceOrientationMask { toUIInterfaceOrientation }`, `String.KVP_seekToValue`, `enum PlayerAction`, `playerShouldPerform`, `blinkStatus`, `showContinueFromWatchingTime` (private), `queuePlayer` (private); `Animator.swift` `AssociatedKeys.uSessionTask_mediaID`; `HostAppSettings.default_4`; `DownloadedMedia.remove(signature:)`. Kept: every `public` item (a host app may call it; `jsonData` / `jsonFormattedString` sit in a `public extension`), `@IBAction` / `@IBOutlet`, overrides, delegate methods, `CodingKeys`, `OrderType.desc`, the deprecated aliases, `DebugLabel` (named in a xib). None of the removed names appears in the tests, the xibs or the example's `AppDelegate` | 151 lines in 4 files, deletions only | Build; iOS tests 35/35; one iOS run shared with 1b.5 (`ib-run.sh`, old sources vs final): lists identical in every state, `get_download_*` identical once temp names are masked (two missing spaces at log line splits, paused progress is timing), same file names; play results and watch-time requests (2+1) the same. Record sizes differ by 1–2 bytes, as they already did between two runs of the same original code (field evidence; the decoded fields are identical). Upgrade check run 10 | done |
| 1b.5 | iOS commented-out code: 206 comment groups read one by one. Removed: commented-out code (the old Google Cast code `startCastingVideo` and its `GCKRequest` delegate stubs, old `getDownloaded` / `getMetaData`, the Xcode `prepare(for:)` template, replaced calls and values); kept: every explanatory comment, doc comment (`///` usage examples in `Animator.swift` included), file header and `MARK`. Three inline cuts: `NSObject/*, ObservableObject */{` → `NSObject{` and two trailing `//CMTimeValue(...)` comments in `jumpForwardAction` / `jumpBackwardAction` | 151 lines removed and 3 lines cut in 11 files | Per file, the code with comments stripped (Swift lexer: nested block comments, string interpolation, raw strings) is identical before and after; no kept comment changed; no comment added (141 comments removed). Build, tests and the device run shared with 1b.4 | done |

## Phase 2: Generic public names

Add generic Dart/Swift names. Keep every old name as an alias (`typedef` / `typealias`) so
host code still compiles. Re-run and compare.

Before starting, the owner searched the host app (2026-12-14): no Xcode or Gradle setting treats warnings as
errors, `analysis_options.yaml` does not raise `deprecated_member_use`, and no CI runs `analyze` as fatal.
So the deprecation warnings cannot break its build.

| Batch | Change | Checks | Status |
| --- | --- | --- | --- |
| 2.1 | Dart: new files `StandaloneItemMedia.dart`, `ItemMedia.dart`, `StandaloneItemDownload.dart`, `ItemDownload.dart` (the old classes renamed, nothing else changed, same line count) with `standaloneItemMediaFromJson` / `...ToJson` and the 3 other pairs. The old files keep only `@Deprecated typedef` + forwarding `@Deprecated` functions, and do not `export` the new files (no new name reaches host code through an old import). `dowplay.dart`, `dowplay_platform_interface.dart`, `dowplay_method_channel.dart` use the new names (only the imports and the two parameter types changed). JSON keys, channel names and the 13 `Dowplay` methods unchanged | New `test/public_names_test.dart` (5 tests): old and new names are the same types, and `playMovie`, `playEpisode`, `startDownloadMovie`, `startDownloadEpisode` send byte-identical channel calls with either name; old JSON helpers give the same strings. Passes; a copy with one deliberate difference fails. Run from `example/` because the root `.dart_tool/package_config.json` was made by Flutter 3.41 and needs `flutter pub get` (not run). The example, left on the old names, builds on both platforms; `flutter analyze` shows only `deprecated_member_use` infos (plus 2 old `avoid_print`). Upgrade check run 11 | done |
| 2.2 | Swift: `Season` → `ItemGroup` (old name a deprecated `typealias`); `DownloadManager` `getDownloadedMovie` → `getDownloadedStandaloneItem`, `getDownloadedEpisode` → `getDownloadedItem`, `movieIsDownloaded` → `standaloneItemIsDownloaded`, `episodeIsDownloaded` → `itemIsDownloaded`, `getAllMedia(ForSerise:)` → `getAllMedia(forItemCollection:)`, `getAllEpisodes` → `getAllItems`, `getAllSeasonsDecoded` → `getAllItemGroupsDecoded`, `getAllEpisodesDecoded` → `getAllItemsDecoded`, each old one kept in a `public extension` as a one-line `@available(*, deprecated, renamed:)` forwarder; `MediaGroup.get(usingEpisodeID:)` → `get(usingItemID:)` + forwarder; 10 `FilesManager` methods renamed with no alias (a host cannot reach `FilesManager`: private `init`, internal `shared` / `setUser` / `forUser`, no public API returns one). Only external parameter labels changed, so the bodies are untouched. Enum cases and `MediaGroup` properties kept (owner's decision) | Mechanical: the new sources, with the added deprecated blocks removed and every new name mapped back, are identical to the old sources in every file. Build: no new warning in the plugin. iOS tests 35/35; they still use the old `DownloadManager` names, so they go through the forwarders (two `FilesManager` calls in the tests moved to the new name). iOS run: part 1 old (`o22`) vs new (`n22b`) the same once temp names are masked; parts 2-3 of the new code (`n22`) vs `n1b4` (the same Swift sources as this batch's old side) the same apart from a space lost at a log line split. Two tool faults on the way, not the code: the new part 1 once stalled after pause → resume on the movie (as in B18, passed on rerun), and the old parts 2-3 were cut twice by an AXe input block. Upgrade check run 12 | done |

## Phase 3: Library upgrades

One library per step, in [07-dependencies.md](07-dependencies.md). Any setting that raises
a minimum on the host app needs a decision first. Re-run and compare after each.

The owner decided (2026-12-14) to do all Android libraries in one batch and test once; if something
breaks without a clear cause, bisect then. PRDownloader is kept as it is.

| Batch | Change | Checks | Status |
| --- | --- | --- | --- |
| 3.1 | Android only, `android/build.gradle`: `compileSdk` 34 → 36; media3 (`mediaVersion`) 1.4.1 → 1.11.1; appcompat 1.6.1 → 1.8.0; material 1.9.0 → 1.14.0; constraintlayout 2.1.4 → 2.2.2; gson 2.10.1 → 2.15.0; retrofit + converter-gson 2.9.0 → 2.12.0. No source change needed (`DefaultDataSourceFactory` is deprecated, not removed). The highest AAR metadata minimums are `minCompileSdk` 36 (media3) and `minAndroidGradlePluginVersion` 8.6.0 (`androidx.core` 1.16.0); the checked host (compileSdk 37, AGP 8.11.1, Kotlin 2.2.20) already meets them. minSdk 26 / targetSdk 35 of the APK unchanged (`aapt`). iOS untouched, so no iOS run | Android run, new (`n3`, part 1 rerun as `n3p`) vs old (`o1b2` part 1, `o1b2b` parts 2-3, the same Android behaviour as this batch's old side: 1b.3 had identical bytecode and 2.x was proven equal). Part 1: movie result identical, 4 watch-time requests on both; the episode `currentTime` (209 vs 317) and its download state at capture time (done vs 88%) differ by timing only. Part 2: DB rows, files and output identical after done and after cancel; the full DB dump identical with the signed link parameters masked, so the stored Gson JSON is byte-identical (same `\u003d` / `\u0026` escaping). After pause only the progress at that moment differs (0.30 vs 0.34). Part 3: both play, 4 watch-time requests on both. Tool faults, not the code: the old rerun `o3` failed (launcher hang, then uiautomator found no labels) and the first new part 1 lost the episode step. Upgrade check run 13 | done |

## Phase 4: Backlog

Items in [BACKLOG.md](BACKLOG.md), one decision at a time.

| Item | Change | Checks | Status |
| --- | --- | --- | --- |
| B2 | `dowplay.jks` deleted (the owner ran `git rm`; no Gradle file used it); `.gitignore` ignores `*.jks` | Search: no reference to the file | done |
| B13 | None: the token in the git history is identical to the one in `local_config.dart`, whose `exp` claim is 2024-05-01 | Compared locally, no network | closed |
| B19 | Example image URLs read their host from `LocalConfig.imageBaseUrl` (the built strings are unchanged); `06-ios.md` reworded; iOS fallbacks at `NetworkOperationsManager.swift:24` and `:46` are now `""`. Through the channel both are unreachable (the play handlers require `api_base_url`) | No domain left in any file but the git-ignored `local_config.dart`. iOS tests 35/35, example builds on both platforms, `flutter analyze` only the old infos | done |
| B9 | Android `DatabaseHelper.onUpgrade` no longer drops the 3 tables; it is empty with a 4-line comment (the old body's line count, so line references in these docs stay valid). The database version stays `1`, so it is never called | Example builds. Upgrade check run 14. iOS untouched | done |
| B17 | Android `DownloadCoordinator.resumeDownload` returns at once when the stored status is `STATUS_SUCCESSFUL`; before, PRDownloader answered `UNKNOWN` for the finished id and `cancelDownload` deleted the file and the row. Other statuses unchanged. Behaviour change, approved by the owner | Emulator: old APK, download the movie then Resume → file deleted (`FileISDeleted True`); new APK → row `377530 / 3 / 1.0` and file kept, no cancel log; pause → resume → completes. Upgrade check run 15. iOS untouched | done |
| B5 | iOS `cancelDownload` (`DowplayPlugin.swift:356-369`): a movie needs only `mediaType` + `mediaId`; `tvshowId` / `seasonId` are read only for an episode, which still returns `false` without them. Android already ignored them. Behaviour change, approved by the owner | Simulator over the saved production state (the test links had expired, so no new download): a temporary example button cancelling movie `377530` with null ids → old build: file kept, `false` (the example's cast error shows it); new build: file deleted. With new links, the same button during a live movie download: old build → `false`, the download finishes (`377530.mp4` saved); new build → the download stops and nothing is left in `DownloadCache` after 60 s. The example's own episode cancel: new build and production build leave the same files. iOS tests 35/35. Upgrade check run 16. Android untouched | done |
| B8 | Android player: system back now goes through an `OnBackPressedCallback` that clicks the on-screen back button (`CustomPlayerActivity.kt:72`, `:1069-1073`), replacing `onBackPressed` (release + `moveTaskToBack`). A dispatcher callback also fires where predictive back is on (Android 16 with `targetSdk` 36). File line count unchanged, so doc line references stay valid. Behaviour change, approved by the owner | Emulator (cold-booted first), original code vs new: system back on the movie → home screen / back to the app; play result none / `[{duration: 397.0, currentTime: 397.0, ...}]`; watch-time attempts 0 / 2; stale player activity left 1 / 0. The back arrow on the episode is the same on both (result returned, 2 attempts). No new build warning. Upgrade check run 17. iOS untouched | done |
| B6 + B16 | iOS: the 12 `guard let args = call.arguments` guards print the method and answer `false` instead of a bare `return` (B6); `DownloadManager.startDownload` prints why it ignores a request (not configured, session not usable, already downloading), with the same `nil` as before (B16: `nil` also means queued). Each edit replaces one line, so line numbers are unchanged. Behaviour change (B6), approved by the owner | New XCTest `NilArgumentsTests` in `DownloadManagerTests.swift`: every method with nil arguments answers `false` exactly once. On the old `DowplayPlugin.swift` it fails ("answered 0 times"); on the new one it passes; all iOS tests 36/36. Upgrade check run 18. Android untouched | done |
| B10 | None: closed after a new scan on both platforms (names used only at their declaration). Everything left is public iOS API, stored Gson fields, calls inside unused locals, or members used by the system, xibs or tests | Scan output triaged by hand | closed |
| B11 | New `test/channel_contract_test.dart` (14 tests: exact channel method and arguments of every `Dowplay` method, answer passed through). New on-device `example/android/app/src/androidTest/kotlin/com/dowplay/dowplay_example/DatabaseHelperTest.kt` (6 tests on `DatabaseHelper`); `example/android/app/build.gradle` gets `testInstrumentationRunner` and `androidx.test.ext:junit` 1.2.1 + `androidx.test:runner` 1.6.2 as `androidTestImplementation` (example only, nothing ships to hosts). No plugin code changed | Dart 19/19 (14 new + 5) run as a copy under `example/test/`; a copy expecting one wrong key fails. Android 6/6 on the emulator only (`ANDROID_SERIAL`); with the pre-B9 `DatabaseHelper.kt` the upgrade test fails (`expected:<2> but was:<0>`). The example still builds. No upgrade check: no plugin file changed | done |
| B20 | `example/test/widget_test.dart` deleted (old Flutter template, failed, tested nothing of the plugin), on the owner's decision | Nothing references it | done |

## Commits

Docs and code always go in separate commits. Each one is handed over as a ready-to-run command.
