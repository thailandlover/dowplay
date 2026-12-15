# 11. Next steps: analysis prepared on 2026-12-13 (night)

Read-only analysis for the next phases, so work can start without a discovery step.
Every list comes from the code as it is after the phase-1 Android and iOS groups.
FACT = read in the code or seen in a run; INFERENCE = reasoned, not proven.

## 1. Where phase 1 stands

| Group | Status |
| --- | --- |
| Android (batch 1.13, 57 names) | done, checked, upgrade check run 7 |
| iOS (batch 1.14, 53 names, 154 uses in 5 files) | done, checked (old vs new identical, tests 35/35), upgrade check run 8 |

Names that phase 1 left on purpose (they go to phase 2 or stay forever):

- iOS `public` names and argument labels (a host app may call them), listed in section 3.
- iOS `MediaGroup` properties `showId`, `seasonId`, `episodeId`, `seasonName`, `showName`: Codable with no
  `CodingKeys`, so the property names are the keys stored on disk (FACT, `Data Models/MediaGroup.swift:11-17`).
- iOS `MediaManager.MediaType.movie` / `.series` (public enum) and `MediaSortKey.seasonNumber` (public enum case).
- iOS `moviePlayback`: Apple's `AVAudioSession.Mode.moviePlayback`.
- iOS local names that share a name with one of the above (`season`, `series`, `movie`, `seasonId`, ...): a
  token rename cannot tell them apart. They can be renamed by hand later, function by function.
- Commented-out code keeps old names. Phase 1b removes most of it.

## 2. Phase 1b: dead code

### Rule (from [PLAN.md](PLAN.md#phase-1b-dead-code-removal))

Remove only with proof. A declaration whose initializer **calls something** is not dead even if its value is unused:
removing it removes a call that runs.

### Android: removable (FACT: no use in live code; checked by search with comments and strings stripped)

| Item | Where | Note |
| --- | --- | --- |
| `EpisodeMedia2.kt`, `MovieMedia2.kt` | whole files | the whole file is one comment; not compiled |
| `MyCrypto` (class and file) | `MyCrypto.java` | only call was in a comment (removed in 1b.3). Holds a hard-coded key: B1 |
| `getDownloadMediaByDownloadID`, `getMediaDownloadDataFromDB`, `checkIfMediaHasDataInMainTable`, `STATUS_UNKNOWN`, `REQUEST_FOR_PLAY_*`, `openPiPSettings`, `viewCustomControlViewBinding`, `DownloadService.isDone` | — | **removed 2026-12-14** ([PLAN](PLAN.md) 1b.2) |

### Android: NOT removable

| Item | Why |
| --- | --- |
| Model fields never read (`startYear`, `endYear`, `the1080_url`, `the720_URL`, `lastWatching`, `itemGroups`, `url7`, `url8`, `year`, `subTitle`, `startAt`, ...) | Gson writes them: `gson.toJson(itemMedia.getInfo())` is stored as `episode_json` in the DB (`DowplayPlugin.java:157`). Removing a field changes stored data. |
| `val isSettingsEnabled = isPiPSettingsEnabled(...)` (`CustomPlayerActivity.kt:773`), `var isTrackSupported = mappedTrackInfo?.getTrackSupport(...)` (`:618`) | value unused, but the initializer runs a call |

### iOS: candidates (search result, then triage)

Not dead, called by the system or by synthesis: `handle` (FlutterPlugin), `urlSessionDidFinishEvents` (URLSessionDelegate),
`pictureInPictureControllerWillStartPictureInPicture` / `DidStop` (AVPictureInPictureControllerDelegate),
`DownloadedMedia.CodingKeys` (Codable), `DebugLabel` and `age` (named in a xib), `KeeUser` / `DonwloadManagerError`
(kept on purpose as deprecated aliases), `cancelAll` / `forgetConfiguration` / `simulateAppRelaunch` / `message` (used by tests).

`public` with no caller in the plugin: keep unless the owner decides (a host app may call them):
`DownloadManager.pauseDownloadForAllMedia`, `MediaManager.getDownloadingList`, `MediaManager.mediaPlayerApplyAction`,
`VideoPlayerViewController.getPlayingMediaInfo`, `UOAnimator` functions (`alphaAnimation`, `animateFrom`, `exitLeft`,
`exitRight`, `makeAnimation`, `rotateAnimation`, `scaleAnimation`, `typeAnimation`, `update`).

Internal, to check one by one before removal (search shows no use outside the declaration):
`DownloadedMedia.remove`, `HostAppSettings.default_4`, `NetworkOperationsManager` `jsonData` / `jsonFormattedString`,
`Animator.uSessionTask_mediaID`, `VideoPlayerViewController` `playerShouldPerform`, `reStore`, `setDeviceOrientation`,
`showContinueFromWatchingTime`, `blinkStatus`, `isFlap`, `isMale`, `isPortraint`, `queuePlayer`, `UserObject`,
`DeviceOrientation`. (`OrderType.desc` shows no use but is a public enum case: keep.)
**Done 2026-12-14** ([PLAN](PLAN.md) 1b.4): all removed except `jsonData` / `jsonFormattedString`, which sit in a
`public extension Dictionary` and so are public: kept. `reStore`, `isFlap`, `isMale` and `isPortraint` were members of
`UserObject` / `DeviceOrientation` and went with them.

### Commented-out code (lines inside comments that look like code)

| File | Comment lines | Code-like |
| --- | --- | --- |
| `A/DowplayPlugin.java` | 197 | 153, done in 1b.3 |
| `A/CustomPlayerActivity.kt` | 219 | 143, done in 1b.3 |
| `A/DownloadCoordinator.kt` | 184 | 102, done in 1b.3 |
| `A/DatabaseHelper.kt` | 67 | 32, done in 1b.3 |
| `A/DownloadService.kt` | 33 | 20, done in 1b.3 |
| `I/Player/VideoPlayerViewController.swift` | 147 | 92, done in 1b.5 (104 lines removed, 2 trailing comments cut) |
| `I/Player/Supportive/Animator.swift` | 190 | 29, done in 1b.5 (1 line removed; the rest are `///` usage examples) |
| `I/MediaManager.swift` | 23 | 13, done in 1b.5 (15 lines removed) |
| `I/Managers/DownloadManager.swift` | 121 | 11, done in 1b.5 (1 line removed, 1 inline comment cut; the rest explain code) |
| `I/Player/VideoPlayerSettingsViewController.swift` | 25 | 11, done in 1b.5 (18 lines removed) |

Proof for this kind needs no device: the file's code with comments stripped must be identical before and after
(the same `strip` used for the phase-1 checks). Real explanatory comments stay; only commented-out code goes.

### Proposed batches for 1b

1. Android: the two `*2.kt` files + `MyCrypto` (build, APK class list) — no device run. **Done 2026-12-14** ([PLAN](PLAN.md) 1b.1).
2. Android: the unused functions/constants above — build + one Android run (same `p1a-run.sh`). **Done 2026-12-14**.
3. Android: commented-out code, file by file — stripped-code check only. **Done 2026-12-14** ([PLAN](PLAN.md) 1b.3).
4. iOS: internal unused items after one-by-one triage — build + iOS tests + one iOS run. **Done 2026-12-14** ([PLAN](PLAN.md) 1b.4).
5. iOS: commented-out code — stripped-code check only. **Done 2026-12-14** ([PLAN](PLAN.md) 1b.5; it shared the 1b.4 iOS run).

## 3. Phase 2: public names

### Dart (`lib/`)

**Done 2026-12-14** ([PLAN](PLAN.md#phase-2-generic-public-names) 2.1). The old files hold only the deprecated `typedef`s and
forwarding functions and do not `export` the new files.

| Today | New | Old name kept as |
| --- | --- | --- |
| `class MovieMedia` (`lib/MovieMedia.dart`) | `StandaloneItemMedia` (`lib/StandaloneItemMedia.dart`) | `@Deprecated typedef MovieMedia = StandaloneItemMedia;` in the old file, which also `export`s the new one |
| `class EpisodeMedia` | `ItemMedia` | same pattern |
| `class DownloadMovie` | `StandaloneItemDownload` | same pattern |
| `class DownloadEpisode` | `ItemDownload` | same pattern |
| top-level `movieMediaFromJson` / `movieMediaToJson` (and the 3 other pairs) | `standaloneItemMediaFromJson` / `...ToJson` | old function kept, `@Deprecated`, calling the new one |

Facts that make this safe: class typedefs (and calling constructors through them) need Dart 2.13; the package needs
`>=2.19.2` (`pubspec.yaml:10`). JSON keys and channel method names do not change, so the bytes that reach native code
are the same. Proof: a Dart test that records every channel call made with old and with new names and compares them;
the example, left on the old names, must still build (it then shows deprecation warnings only).

Decision needed: the 13 `Dowplay` methods (`playMovie`, `startDownloadEpisode`, ...) also carry movie/episode words.
Renaming them means keeping the old ones as deprecated wrappers (the API doubles for a while).
Owner's decision (2026-12-14): keep them as they are for now.

### Swift (`public`, reachable from a host)

**Done 2026-12-14** ([PLAN](PLAN.md#phase-2-generic-public-names) 2.2) for `Season`, the `DownloadManager` methods,
`MediaGroup.get(usingEpisodeID:)` and `FilesManager` (renamed with no alias: proven unreachable). Kept as they are, by the
owner's decision: the enum cases and the `MediaGroup` properties (stored keys).

- Types: `Season` (`public struct`, `DownloadedMedia.swift:183`): rename + `@available(*, deprecated, renamed:)` typealias
  (same pattern as `KeeUser`).
- Enum cases: `MediaManager.MediaType.movie` / `.series`; `MediaSortKey.seasonNumber`. A case cannot get a typealias.
  Option: new cases are not possible without changing raw values; keep the cases, or add
  `@available(*, deprecated) static var` aliases the other way round. Needs a decision.
- `MediaGroup` properties (`showId`, `seasonId`, `episodeId`, `seasonName`, `showName`): can be renamed in Swift
  **only** with `CodingKeys` that keep the stored keys (`case itemCollectionId = "showId"`, ...), plus deprecated
  computed properties under the old names for host code. The result dictionary keys come from the encoder, so they
  stay the same as long as the `CodingKeys` raw values stay.
- Methods (`DownloadManager`: `getDownloadedMovie`, `getDownloadedEpisode(_:seasonId:tvShowId:)`, `movieIsDownloaded`,
  `episodeIsDownloaded(_:season:serise:)`, `getAllMedia(ForSerise:)`, `getAllEpisodes(forSeason:atSeriesID:)`,
  `getAllSeasonsDecoded(forSeries:)`, `getAllEpisodesDecoded(forSeason:atSeriesID:)`; `FilesManager`:
  `getDownloadeMovieById`, `deleteMovieBy(id:)`, `deleteEpisodeById`, `deleteSeason(_:tvShowId:)`, `deleteTvShow`,
  `getDownloadedEpisode(id:season:series:)`, `getFileForMovie`, `getFileForEpisode`, `getSeasons(forSeriseID:)`,
  `getEpisodes(seasonID:atSeriseId:)`; `MediaGroup.get(usingEpisodeID:)`): new name + old one kept with
  `@available(*, deprecated, renamed:)` forwarding to it.
  INFERENCE: `FilesManager.shared` is not `public`, so a host probably cannot reach `FilesManager` at all;
  its methods could be renamed without aliases. Needs the owner's call.

## 4. Phase 3: libraries (versions looked up 2026-12-13)

| Library | Now | Latest stable | What changes | Risk |
| --- | --- | --- | --- | --- |
| `androidx.media3` (exoplayer, ui, dash) | 1.4.1 | 1.11.1 (2026-09-10) | 1.10/1.11 removed deprecated symbols; 1.11 moves to Kotlin 2.2.0 in the library; `MediaSession` thread rules (not used here). minSdk of 1.9+ not confirmed from the page read. | medium: player; `DefaultDataSourceFactory` is used (`CustomPlayerActivity.kt:31`, `:97`, deprecated in media3): check it still exists in the chosen version. Kotlin 2.2 metadata may need a newer Kotlin in the host: **check before upgrading**. |
| `com.google.code.gson:gson` | 2.10.1 | 2.15.0 | 2.11: Android min API 21 (ours 26), default R8 rules; 2.13: abstract types throw; 2.14: duplicate keys and non-ASCII digits rejected; 2.15: default `Map` is `LinkedHashMap` | low-medium: stricter parsing could reject odd server data. Gson's default `Map` type only matters where the code asks for `Map` through a `TypeToken`: 4 reads of stored JSON, `DatabaseHelper.kt:326`, `:341`, `:672`, `:687` (FACT). The other reads ask for `HashMap` by name (`DatabaseHelper.kt:392`, `:466`, `:474`; the 8 channel-argument reads in `DowplayPlugin.java` use `HashMap.class`) and are not affected. Today Gson returns `LinkedTreeMap`, 2.15 returns `LinkedHashMap`; both keep insertion order (INFERENCE: same output), to be proven by the byte comparison of lists |
| `retrofit` + `converter-gson` | 2.9.0 | 2.12.0 (3.0.0 also out, only change: OkHttp 4.12 → pulls Kotlin stdlib) | 2.x line has no Android-minimum change since 2.7 | low: only the watch-time call |
| `PRDownloader` | `MindorksOpenSource:PRDownloader:v0.6.0` (JitPack) | `amitshekhariitbhu:PRDownloader:1.0.2` (JitPack) | different coordinates; download-id and DB compatibility with 0.6.0 not documented | **high**: ids are stored in our SQLite `download_id`; keep unless there is a reason |
| `androidx.appcompat` | 1.6.1 | 1.8.0 (2026-08-12) | compileSdk requirement to check | low |
| `material` | 1.9.0 | 1.14.0 (GitHub releases; year not shown) | minSdk 23 (ours 26: fine). The 1.14.0 betas moved compileSdk to 35, ours is 34 (`android/build.gradle:30`), so a compileSdk bump likely comes with it | low-medium |
| `constraintlayout` | 2.1.4 | 2.2.2 (2026-07-29) | maintenance mode; 2.2.x is a parity release, no API change noted | low |
| `plugin_platform_interface` (Dart) | ^2.1.8 | 2.1.8 (no newer) | 2.1.7 set Dart 3.0 as its minimum while `pubspec.yaml:10` says `>=2.19.2 <3.0.0`. FACT: it resolves today, `example/pubspec.lock:156` has 2.1.8 with Dart 3.13.5, because Dart 3 reads an upper bound of `<3.0.0` (lower bound ≥2.12) as `<4.0.0`. So the real minimum is already Dart 3.x (plugin_platform_interface needs 3.0; `flutter_lints ^6.0.0` is a dev dependency only). Proposal: set `sdk: '>=3.0.0 <4.0.0'` to state the truth; no host that builds today is affected (INFERENCE, to confirm with a build) | low |

**Done 2026-12-14 as one batch** ([PLAN](PLAN.md#phase-3-library-upgrades) 3.1, owner's decision: all at once, split only if
a fault shows up): every row above except PRDownloader (kept). The Dart `sdk` line is not changed yet.

Order proposal: retrofit (smallest surface) → gson → appcompat/material/constraintlayout → media3 → PRDownloader last
(or never). Each one: build, the Android run (`p1a-run.sh`), upgrade check.

## 5. B18 (iOS pause → resume sometimes does not restart)

Seen on the original code: 2026-12-13 batch 1.10 (episode, player button), batch 1.14 old run 1 (movie, player button),
old run 2 (movie, example buttons, paused 2 s after start). Not seen in other runs with the same steps (old run 3 and
the new-code run finished). It is not limited to episodes or to the player button.
Code: `DownloadManager.pauseDownload(forTaskID:)` calls `task.suspend()`, `resumeDownload(forTaskID:)` calls
`task.resume()` on a background `URLSession` download task (`Managers/DownloadManager.swift:489-524`).
INFERENCE (not proven): `suspend()` on a background-session task is less reliable than
`cancel(byProducingResumeData:)` + `downloadTask(withResumeData:)`, which the code already uses elsewhere (`:130`, `:316`).
A fix is a behaviour change: phase 4, owner's decision.
