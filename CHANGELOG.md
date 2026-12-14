## 0.1.0

Saved downloads are kept: storage, file paths and channel method names are unchanged.

* New generic public names in Dart and Swift (`StandaloneItemMedia`, `ItemMedia`, `ItemGroup`, ...).
  Every old name still works and only shows a deprecation warning. See `docs/MIGRATION.md` in the
  repository.
* Android: newer libraries (media3 1.11.1, Gson 2.15.0, Retrofit 2.12.0, AndroidX). Host apps must
  compile with `compileSdk` 36+ and Android Gradle Plugin 8.6.0+; `minSdk` and `targetSdk` unchanged.
* Android: system back in the player now closes it like its back button, answers the play call and
  sends the watch time.
* Android: `resumeDownload` on a finished download no longer deletes it.
* Android: a future database version can no longer wipe the download index on upgrade.
* iOS: `cancelDownload` of a movie works with null show / season ids.
* iOS: every channel call answers (`false`) when it gets no arguments, instead of never completing.
* iOS: ignored download requests are logged (`dowplay: startDownload ignored, ...`).
* iOS: no hard-coded server address is used when `api_base_url` is missing.
* Dead code removed on both platforms.

## 0.0.1

* TODO: Describe initial release.
