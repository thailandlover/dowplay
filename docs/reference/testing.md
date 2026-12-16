# Testing

How a change to the plugin is checked. The automated tests are listed in [06-ios.md](06-ios.md#tests) (iOS,
Dart and Android, with the commands to run them). This file covers the devices, the upgrade check and its test
kit, and the tool problems already met.

## Devices

Only these two, never a physical device. A phone may be plugged in over USB, so every `adb` command and script
pins the emulator.

| Platform | Device | Notes |
| --- | --- | --- |
| iOS | Simulator `dowplay-test`: iPhone 18 Pro Max, iOS 27.3 | Created 2026-12-16. Its UDID is in the test kit scripts |
| Android | AVD `Pixel_9_Pro`: Android 17 image `system-images;android-37.0;google_apis_playstore_ps16k;arm64-v8a`, screen 1280x2856 | Created 2026-12-16. Runs as `emulator-5554`; always `export ANDROID_SERIAL=emulator-5554` |

Warning: the Android on-device tests (`connectedDebugAndroidTest`, [06-ios.md](06-ios.md#tests)) delete the example
app's `downloader_db` on the emulator. Restore the saved state after running them.

## Upgrade over production

The proof that users keep their downloads. Run after every batch (owner's decision, 2026-12-13) and at the end of
every phase:

```text
1. Restore the saved state: the production build (941eccc) with the test kit items downloaded
2. Install the new build over it, without uninstalling
3. Check: same downloads lists, files and records still there, every item plays offline
```

Step 3 in detail:

- The 3 lists and both `get_download_*` give the same output as production. On iOS compare parsed JSON: the log
  drops a space where the example splits long lines.
- Android: the `downloader_db` file and the downloaded files are byte-identical to the saved copy. iOS:
  `Documents/DownloadCache` and the UserDefaults values are identical.
- With the network off (airplane mode on Android), each item opens, the position moves, and closing the player
  returns a play result.

Runs so far: [history-0.1.0.md](history-0.1.0.md#upgrade-over-production-runs).

### The test kit items

Five items, chosen to cover every storage path of a download:

| # | Kind | What it covers |
| --- | --- | --- |
| 1 | Standalone item (movie) | the movie path: `DownloadCache/movies/...` on iOS, `downloader_table` on Android |
| 2, 3 | Two items in the same group of collection A | two items under one group index |
| 4 | An item in another group of collection A | a second group in the same collection |
| 5 | An item in collection B | a second collection |

They are defined in `example/lib/testkit_items.dart`, with generic labels and the real ids (the player sends watch
time with them). Their links come from `testkitUrls` in the git-ignored `example/lib/local_config.dart`; the links
are signed and expire, so ask the owner for new ones when a download fails. The example shows a `Download <label>`
and a `Play <label>` button for each item. The file uses only the old type names, so it also builds on `941eccc`.

Size: about 565 MB per platform for the five files.

### Where the saved state lives

Outside git, in `~/Desktop/dowplay-testkit/`:

| Path | What |
| --- | --- |
| `prod-src/` | The production plugin (`git archive 941eccc`) with today's example. `example.orig-941eccc/` is the original example |
| `prod-941eccc.apk`, `prod-941eccc-ios.app` | The production builds (debug) |
| `ios-prod-container/` | The iOS app's `Documents` and `Library` after the downloads |
| `android-prod-db/downloader_db` | A copy of the Android database after the downloads, to compare with |
| Emulator snapshot `dowplay-prod-downloads` | The Android state; it lives inside the AVD, not in this folder |
| `scripts/` | The helpers below |

### Scripts

| Script | What it does |
| --- | --- |
| `restore-ios.sh` | Uninstalls the example, installs `prod-941eccc-ios.app`, copies the saved container back |
| `restore-android.sh` | Loads the emulator snapshot |
| `ios-tap.sh "<label>"` | Scrolls the example until the button is visible and taps it once (by accessibility label) |
| `ios-close.sh` | Closes the iOS player with its back button |
| `android-tap.sh "<label>"` | Scrolls until the button is visible and taps it once. Flutter puts the label in `content-desc`, not `text`. The last button sits under the safe range, so it is tapped 20 px inside its top edge |
| `android-close.sh` | Closes the Android player with its own back arrow (not system back: on production it sends the app home with no result, B8). Dismisses the system notice first (see below) |

The Android scripts stop unless the device is an emulator (`ro.kernel.qemu` is `1`). Each tap happens once; a
script never retries a tap.

### Rebuilding the saved state

Only if it is lost. It downloads about 1.13 GB in total, so it needs the owner's OK.

1. The owner runs `git archive 941eccc | tar -x -C ~/Desktop/dowplay-testkit/prod-src`.
2. Keep its `example/` as `example.orig-941eccc/`, copy today's example in its place (without `build/`,
   `.dart_tool/`, `Pods/`), and switch `basoma_vid` back to `dowplay` in: the `lib/` imports, the `pubspec.yaml`
   dependency, `AppDelegate.swift` (`import`), the RunnerTests (`@testable import`), `project.pbxproj`
   (`-framework`) and the `Podfile` comment.
3. Build from `prod-src/example`: `flutter build ios --simulator --debug --no-pub`, and in `android/`
   `gradle --offline app:assembleDebug -Ptarget-platform=android-arm64`. Copy the outputs to the kit folder.
4. Install on both devices, press each `Download` button once, and wait until every item has `status` 3.
5. Save: iOS, copy the app container's `Documents` and `Library`; Android, copy `downloader_db`, force-stop the
   app, then `adb emu avd snapshot save dowplay-prod-downloads`.

## Tool problems already met

None of these is a plugin bug.

| Problem | What to do |
| --- | --- |
| Android: after a restore, the first full-screen player shows the system notice "Viewing full screen". While it shows, it takes every touch, so the player's back arrow seems dead | Tap "Got it". `android-close.sh` does it by itself (proved 2026-12-16) |
| Android: the example's movie template has a saved position (3121 s) past the end of the test items, so the player opens at the end (quirk 21) | `testkit_items.dart` sets it to `0` |
| Android: "System UI isn't responding" or "Process system isn't responding" blocks the UI dump, and tapping Wait does not clear it | Restore the snapshot again and reinstall |
| iOS: a debug build launched with `simctl launch` prints the Flutter output to the system log, not the console | `xcrun simctl spawn <udid> log show --predicate 'process == "Runner"'` |
| iOS: AXe reports that input is quarantined | Delete `$TMPDIR/axe-hid-501/*quarantine.json`; if it keeps coming back, stop the `axe hid-broker` process the runs started, then delete it again |
| iOS: pause → resume of a download sometimes never restarts on the original code too (B18) | Repeat the run once before calling it a difference |
