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
