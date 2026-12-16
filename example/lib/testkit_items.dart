// Test kit items for the "upgrade over production" check: one movie, and episodes from two
// shows and two seasons, so the saved state covers several shows, seasons and episodes.
//
// The ids are the real ones from the server: the player posts watch time with them. The links
// come from LocalConfig.testkitUrls (local_config.dart, ignored by git). Only the old type
// names are used, so this file also builds against the production code (941eccc).
import 'dart:convert';

import 'package:basoma_vid/DownloadEpisode.dart';
import 'package:basoma_vid/DownloadMovie.dart';
import 'package:basoma_vid/EpisodeMedia.dart';
import 'package:basoma_vid/MovieMedia.dart';

import 'local_config.dart';

class TestkitItem {
  const TestkitItem.movie(this.key, this.label, this.id)
      : showId = null,
        showTitle = null,
        seasonId = null,
        seasonNumber = null,
        order = null;

  const TestkitItem.episode(
    this.key,
    this.label,
    this.id, {
    required int this.showId,
    required String this.showTitle,
    required int this.seasonId,
    required int this.seasonNumber,
    required int this.order,
  });

  /// Key of the link in LocalConfig.testkitUrls.
  final String key;

  /// Button text, also used by the test scripts to find the buttons.
  final String label;

  /// Movie id, or episode id.
  final int id;

  final int? showId;
  final String? showTitle;
  final int? seasonId;
  final int? seasonNumber;
  final int? order;

  bool get isMovie => showId == null;

  String get url => LocalConfig.testkitUrls[key] ?? '';
}

const List<TestkitItem> testkitItems = [
  TestkitItem.movie('standalone_1', 'Standalone 1', 377514),
  TestkitItem.episode('collection_a_g2_i12', 'Collection A G2 I12', 34351,
      showId: 365, showTitle: 'Collection A', seasonId: 798, seasonNumber: 2, order: 12),
  TestkitItem.episode('collection_a_g2_i13', 'Collection A G2 I13', 2001,
      showId: 365, showTitle: 'Collection A', seasonId: 798, seasonNumber: 2, order: 13),
  TestkitItem.episode('collection_a_g1_i8', 'Collection A G1 I8', 34342,
      showId: 365, showTitle: 'Collection A', seasonId: 797, seasonNumber: 1, order: 8),
  TestkitItem.episode('collection_b_g3_i147', 'Collection B G3 I147', 199934,
      showId: 4104, showTitle: 'Collection B', seasonId: 7694, seasonNumber: 3, order: 147),
];

// Any image works here; the plugin only stores and shows it.
String get _poster =>
    "${LocalConfig.imageBaseUrl}/images06012022/uploads/media/series/seasons/posters/2020-07-01/ZMx47Bf3sO03FprZ.jpg";

/// The example's movie map with this item's id, title and link.
Map<String, dynamic> _movieInfo(TestkitItem item, Map<String, dynamic> template) {
  final Map<String, dynamic> info =
      jsonDecode(jsonEncode(template).replaceAll(LocalConfig.movieUrl, item.url));
  info['id'] = item.id;
  info['title'] = item.label;
  // The template's saved position (3121 s) is past the end of these items, so the Android player
  // would open at the end. Start from the beginning instead.
  if (info['watching'] is Map) info['watching']['current_time'] = "0";
  return info;
}

Map<String, dynamic> _episodeInfo(TestkitItem item) => {
      "id": item.id,
      "title": "Episode ${item.order}",
      "order": "${item.order}",
      "poster_photo": _poster,
      "duration": "10 min",
      "download_url": item.url,
      "hd_url": item.url,
      "trailer_url": null,
      "media_url": item.url,
      "created_at": "2020-07-01 13:27:14",
      "release_date": "2020-07-01 00:00:00",
      "watching": null
    };

Map<String, dynamic> _mediaGroup(TestkitItem item,
    {List<Map<String, dynamic>>? episodes}) {
  final Map<String, dynamic> season = {
    "id": item.seasonId,
    "season_id": item.seasonId,
    "poster_photo": _poster,
    "cover_photo": null,
    "trailer_url": null,
    "season_number": "${item.seasonNumber}",
    "title": "${item.showTitle} S${item.seasonNumber.toString().padLeft(2, '0')}"
  };
  return {
    "tv_show": {
      "id": item.showId,
      "title": item.showTitle,
      "description": "",
      "trailer_url": null,
      "language": "English",
      "translation": "-",
      "start_year": "",
      "end_year": "",
      "cover_photo": null,
      "poster_photo": _poster,
      "seasons": [season],
      "tags": [],
      "actors": [],
      "director_info": null,
      "is_favourite": false,
      "imdb_rating": null,
      "imdb_certificate": null,
      "last_watching": null,
      "last_watching_season_id": null
    },
    "season": season,
    "items_ids": {
      "season_id": "${item.seasonId}",
      "tv_show_id": "${item.showId}",
    },
    if (episodes != null) "episodes": episodes,
  };
}

DownloadMovie testkitDownloadMovie(
        TestkitItem item, Map<String, dynamic> movieTemplate) =>
    DownloadMovie(
        title: item.label,
        subTitle: "",
        url: item.url,
        mediaId: "${item.id}",
        mediaType: "movie",
        userId: LocalConfig.userId,
        profileId: LocalConfig.profileId,
        info: _movieInfo(item, movieTemplate),
        isDownloadEnabled: false);

MovieMedia testkitMovieMedia(
        TestkitItem item, Map<String, dynamic> movieTemplate) =>
    MovieMedia(
        title: item.label,
        subTitle: "",
        url: item.url,
        mediaId: "${item.id}",
        mediaType: "movie",
        userId: LocalConfig.userId,
        profileId: LocalConfig.profileId,
        token: LocalConfig.accessToken,
        apiBaseUrl: LocalConfig.apiBaseUrl,
        lang: "ar",
        startAt: 0,
        info: _movieInfo(item, movieTemplate),
        isDownloadEnabled: false);

DownloadEpisode testkitDownloadEpisode(TestkitItem item) => DownloadEpisode(
    mediaType: "series",
    userId: LocalConfig.userId,
    profileId: LocalConfig.profileId,
    info: _episodeInfo(item),
    mediaGroup: _mediaGroup(item),
    isDownloadEnabled: false);

EpisodeMedia testkitEpisodeMedia(TestkitItem item) => EpisodeMedia(
    mediaType: "series",
    userId: LocalConfig.userId,
    profileId: LocalConfig.profileId,
    token: LocalConfig.accessToken,
    apiBaseUrl: LocalConfig.apiBaseUrl,
    lang: "ar",
    startAt: 0,
    info: _episodeInfo(item),
    mediaGroup: _mediaGroup(item, episodes: [_episodeInfo(item)]),
    isDownloadEnabled: false);
