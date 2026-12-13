# Backlog

Side issues found while working. None of them is part of the current work. Each one changes
something, so each needs its own decision before it is touched.

Status values: `open`, `decided`, `done`.

| # | Issue | Evidence | Risk if left | Status |
| --- | --- | --- | --- | --- |
| B1 | Hard-coded AES key and IV in dead code | `android/src/main/java/com/dowplay/dowplay/MyCrypto.java:15-17`; only call is commented (`DowplayPlugin.java:121-125`) | Key material in the source | open |
| B2 | A keystore file sits in the repo root | `dowplay.jks`; not listed in `.gitignore`. Whether it is committed is UNKNOWN (git was not run). | Signing key exposure | open |
| B3 | iOS stores the play payload, token included, in UserDefaults and in the download records, and returns it to Flutter in `object` | `ios/Classes/DowplayPlugin.swift:153` (`info: myArgs`), `ios/Classes/Managers/DownloadManager.swift:116` | Token at rest on the device | open |
| B4 | Comments in Android contain what look like real `user_id` / `profile_id` values | `android/src/main/java/com/dowplay/dowplay/DowplayPlugin.java:128` | INFERENCE: personal data in source | open |
| B5 | iOS `cancel_download` does nothing when `tvshowId` or `seasonId` is null | `ios/Classes/DowplayPlugin.swift:357-361` | Movie cancel silently fails if Dart sends null ids | open |
| B6 | iOS handlers never call `result` when arguments are nil | `ios/Classes/DowplayPlugin.swift:67-69` and every handler | Dart future hangs | open |
| B7 | iOS group UserDefaults keys are never removed (key mismatch) | `ios/Classes/Managers/DownloadManager.swift:807` vs `ios/Classes/Data Models/MediaGroup.swift:57` | Slow UserDefaults growth | open |
| B8 | Android `onBackPressed` does not answer the play call | `android/src/main/java/com/dowplay/dowplay/CustomPlayerActivity.kt:1256-1260` | Dart future may never complete | open |
| B9 | Android database `onUpgrade` drops every table | `android/src/main/java/com/dowplay/dowplay/DatabaseHelper.kt:66-71` | Any future schema change wipes users' download index | open |
| B10 | Dead code on both platforms | [05-android.md](05-android.md#dead-code-no-live-caller), [06-ios.md](06-ios.md#dead-code-no-caller-outside-its-own-declaration) | Noise; no runtime effect | open |
| B11 | No Android tests and no Dart tests for the plugin API | [06-ios.md](06-ios.md#tests) | Changes on Android cannot be checked automatically | open |
| B12 | Docs in `docs/IOS_DOWNLOADS_FIX.md` are behind the code (test count) | the file says 27/28 tests; `DownloadManagerTests.swift` has 31 | Misleading docs | open |
| B13 | The example's token and `user_id`/`profile_id` were hard-coded in `example/lib/main.dart`. They now live in the git-ignored `local_config.dart`, but they stay in the git history of commit `941eccc` and earlier. | `example/lib/main.dart:28-29` at `941eccc` | The token is readable in the history | open |
| B14 | The example's "Cancel Download Movie" button cancels episode `64864` with media type `"series "` (trailing space) | `example/lib/main.dart:576` at `941eccc` | Example only; the button does not do what its label says | open |
| B15 | The example's "Print Season Episodes Downloads List" prints its result under the label `TvShow Seasons Downloads list` | `example/lib/main.dart:427-428` at `941eccc` | Example only; misleading output | open |
| B16 | iOS `startDownload` returns nil with no log or error to Dart when the manager is not configured, the session is invalid, or the media is a duplicate | `ios/Classes/Managers/DownloadManager.swift:105-112` | A lost download request cannot be diagnosed ([10 #8](10-open-questions.md)) | open |
| B17 | Android `resume_download` on a download that already finished deletes it: PRDownloader reports `UNKNOWN` for a finished id, and that status calls `cancelDownload`, which removes the file and the row | `android/src/main/java/com/dowplay/dowplay/DownloadCoordinator.kt:389-412`; seen 2026-12-13 (log `UNKNOWN > <id> > 377530 > movie > 3`, then `FileISDeleted True`) | A stray resume call loses a finished download | open |
| B18 | iOS player download button: after pause → resume, an episode download sometimes never restarts. Cause not found. | Seen 2026-12-13 on the original code in 1 of 2 identical runs: only the `.keetmp` file stayed and `get_download_episode` returned status 0, progress 0; the other run finished normally. Maybe related to [10 #8](10-open-questions.md) | A user's resumed download can stall with no error | open |
