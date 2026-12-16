// Template for local_config.dart.
//
// Copy this file to `example/lib/local_config.dart` and put the real values there.
// `local_config.dart` is ignored by git (see example/.gitignore), so links, tokens and
// server addresses never reach the repository. Keep this template free of real values.

class LocalConfig {
  /// Base URL the plugin posts watch time to (`<apiBaseUrl>/mobile/v4/watching/add`).
  /// No trailing slash: Android appends "/" itself (WatchTimeReporter.kt:23).
  static const String apiBaseUrl = 'https://example.invalid';

  /// Host of the sample cover, poster and cast images. No trailing slash.
  static const String imageBaseUrl = 'https://example.invalid';

  static const String accessToken = 'PUT_ACCESS_TOKEN_HERE';
  static const String userId = '0';
  static const String profileId = '0';

  /// One playable mp4 for the movie (play, download, offline play).
  static const String movieUrl = 'https://example.invalid/movie.mp4';

  /// Four playable mp4 links, one per example episode (Episode 1 to Episode 4).
  static const List<String> episodeUrls = [
    'https://example.invalid/episode-1.mp4',
    'https://example.invalid/episode-2.mp4',
    'https://example.invalid/episode-3.mp4',
    'https://example.invalid/episode-4.mp4',
  ];

  /// Test kit links, keyed by the item keys in testkit_items.dart. Signed links expire.
  static const Map<String, String> testkitUrls = {
    'standalone_1': 'https://example.invalid/standalone_1.mp4',
    'collection_a_g2_i12': 'https://example.invalid/collection_a_g2_i12.mp4',
    'collection_a_g2_i13': 'https://example.invalid/collection_a_g2_i13.mp4',
    'collection_a_g1_i8': 'https://example.invalid/collection_a_g1_i8.mp4',
    'collection_b_g3_i147': 'https://example.invalid/collection_b_g3_i147.mp4',
  };
}
