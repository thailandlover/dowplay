// Phase 2 check: the deprecated Dart names must send exactly the same channel calls as the new ones.
// ignore_for_file: deprecated_member_use_from_same_package
import 'dart:convert';

import 'package:basoma_vid/DownloadEpisode.dart';
import 'package:basoma_vid/DownloadMovie.dart';
import 'package:basoma_vid/EpisodeMedia.dart';
import 'package:basoma_vid/ItemDownload.dart';
import 'package:basoma_vid/ItemMedia.dart';
import 'package:basoma_vid/MovieMedia.dart';
import 'package:basoma_vid/StandaloneItemDownload.dart';
import 'package:basoma_vid/StandaloneItemMedia.dart';
import 'package:basoma_vid/dowplay.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';

const _info = {'id': 1, 'title': 'T', 'tags': [{'id': 2}]};
const _group = {'showId': '10', 'seasonId': '20', 'episodeId': '30'};

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();
  const channel = MethodChannel('dowplay');
  final calls = <String>[];

  setUp(() {
    calls.clear();
    // Every call is answered here; nothing leaves the test.
    TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
        .setMockMethodCallHandler(channel, (call) async {
      calls.add('${call.method} ${jsonEncode(call.arguments)}');
      return null;
    });
  });

  tearDown(() {
    TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
        .setMockMethodCallHandler(channel, null);
  });

  test('old names are the same types as the new ones', () {
    expect(MovieMedia == StandaloneItemMedia, isTrue);
    expect(EpisodeMedia == ItemMedia, isTrue);
    expect(DownloadMovie == StandaloneItemDownload, isTrue);
    expect(DownloadEpisode == ItemDownload, isTrue);
  });

  test('playMovie sends the same call with the old and the new name', () async {
    final plugin = Dowplay();
    await plugin.playMovie(MovieMedia(title: 'a', subTitle: 'b', url: 'u', mediaId: '1', mediaType: 'movie',
        userId: '2', profileId: '3', token: 't', apiBaseUrl: 'x', lang: 'en', startAt: 1.5, info: _info,
        isDownloadEnabled: true));
    await plugin.playMovie(StandaloneItemMedia(title: 'a', subTitle: 'b', url: 'u', mediaId: '1', mediaType: 'movie',
        userId: '2', profileId: '3', token: 't', apiBaseUrl: 'x', lang: 'en', startAt: 1.5, info: _info,
        isDownloadEnabled: true));
    expect(calls, hasLength(2));
    expect(calls[0], startsWith('play_movie '));
    expect(calls[1], calls[0]);
  });

  test('playEpisode sends the same call with the old and the new name', () async {
    final plugin = Dowplay();
    await plugin.playEpisode(EpisodeMedia(mediaType: 'series', userId: '2', profileId: '3', token: 't',
        apiBaseUrl: 'x', lang: 'en', startAt: 0.0, info: _info, mediaGroup: _group, isDownloadEnabled: false));
    await plugin.playEpisode(ItemMedia(mediaType: 'series', userId: '2', profileId: '3', token: 't',
        apiBaseUrl: 'x', lang: 'en', startAt: 0.0, info: _info, mediaGroup: _group, isDownloadEnabled: false));
    expect(calls, hasLength(2));
    expect(calls[0], startsWith('play_episode '));
    expect(calls[1], calls[0]);
  });

  test('download items give the same map and the same start calls', () async {
    final plugin = Dowplay();
    final oldMovie = DownloadMovie(title: 'a', subTitle: 'b', url: 'u', mediaId: '1', mediaType: 'movie',
        userId: '2', profileId: '3', info: _info, isDownloadEnabled: true);
    final newMovie = StandaloneItemDownload(title: 'a', subTitle: 'b', url: 'u', mediaId: '1', mediaType: 'movie',
        userId: '2', profileId: '3', info: _info, isDownloadEnabled: true);
    final oldEpisode = DownloadEpisode(mediaType: 'series', userId: '2', profileId: '3', info: _info,
        mediaGroup: _group, isDownloadEnabled: true);
    final newEpisode = ItemDownload(mediaType: 'series', userId: '2', profileId: '3', info: _info,
        mediaGroup: _group, isDownloadEnabled: true);
    await plugin.startDownloadMovie(oldMovie.toJson());
    await plugin.startDownloadMovie(newMovie.toJson());
    await plugin.startDownloadEpisode(oldEpisode.toJson());
    await plugin.startDownloadEpisode(newEpisode.toJson());
    expect(calls, hasLength(4));
    expect(calls[1], calls[0]);
    expect(calls[3], calls[2]);
  });

  test('old JSON helpers give the same results as the new ones', () {
    final movie = StandaloneItemMedia(title: 'a', subTitle: 'b', url: 'u', mediaId: '1', mediaType: 'movie',
        userId: '2', profileId: '3', token: 't', apiBaseUrl: 'x', lang: 'en', startAt: 1.5, info: _info,
        isDownloadEnabled: true);
    final episode = ItemMedia(mediaType: 'series', userId: '2', profileId: '3', token: 't', apiBaseUrl: 'x',
        lang: 'en', startAt: 0.0, info: _info, mediaGroup: _group, isDownloadEnabled: null);
    final dMovie = StandaloneItemDownload(title: 'a', subTitle: 'b', url: 'u', mediaId: '1', mediaType: 'movie',
        userId: '2', profileId: '3', info: _info, isDownloadEnabled: false);
    final dEpisode = ItemDownload(mediaType: 'series', userId: '2', profileId: '3', info: _info,
        mediaGroup: null, isDownloadEnabled: false);

    expect(movieMediaToJson(movie), standaloneItemMediaToJson(movie));
    expect(episodeMediaToJson(episode), itemMediaToJson(episode));
    expect(downloadMovieToJson(dMovie), standaloneItemDownloadToJson(dMovie));
    expect(downloadEpisodeToJson(dEpisode), itemDownloadToJson(dEpisode));

    expect(movieMediaToJson(movieMediaFromJson(standaloneItemMediaToJson(movie))), standaloneItemMediaToJson(movie));
    expect(episodeMediaToJson(episodeMediaFromJson(itemMediaToJson(episode))), itemMediaToJson(episode));
    expect(downloadMovieToJson(downloadMovieFromJson(standaloneItemDownloadToJson(dMovie))),
        standaloneItemDownloadToJson(dMovie));
    expect(downloadEpisodeToJson(downloadEpisodeFromJson(itemDownloadToJson(dEpisode))),
        itemDownloadToJson(dEpisode));
  });
}
