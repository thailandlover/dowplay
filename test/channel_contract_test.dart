// The channel contract: each public Dowplay method must send this exact method name and these exact
// arguments, and hand the native answer back unchanged. The native sides (Android and iOS) read these
// names and keys, so a change here breaks them. See docs/reference/03-channel-contract.md.
import 'package:basoma_vid/ItemDownload.dart';
import 'package:basoma_vid/ItemMedia.dart';
import 'package:basoma_vid/StandaloneItemDownload.dart';
import 'package:basoma_vid/StandaloneItemMedia.dart';
import 'package:basoma_vid/dowplay.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';

const _info = {'id': 1, 'title': 'T'};
const _group = {'showId': '10', 'seasonId': '20', 'episodeId': '30'};

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();
  const channel = MethodChannel('dowplay');
  final calls = <MethodCall>[];

  setUp(() {
    calls.clear();
    // Every call is answered here; nothing leaves the test.
    TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
        .setMockMethodCallHandler(channel, (call) async {
      calls.add(call);
      return call.method == 'config_downloader' ? true : 'answer of ${call.method}';
    });
  });

  tearDown(() {
    TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
        .setMockMethodCallHandler(channel, null);
  });

  // Runs one public method and checks the single call it sent and the answer it returned.
  Future<void> expectCall(Future<dynamic> Function() run, String method, Object? arguments) async {
    final answer = await run();
    expect(calls, hasLength(1), reason: method);
    expect(calls.single.method, method);
    expect(calls.single.arguments, arguments, reason: method);
    expect(answer, method == 'config_downloader' ? true : 'answer of $method');
  }

  final plugin = Dowplay();

  test('playMovie', () => expectCall(
      () => plugin.playMovie(StandaloneItemMedia(title: 'a', subTitle: 'b', url: 'u', mediaId: '1',
          mediaType: 'movie', userId: '2', profileId: '3', token: 't', apiBaseUrl: 'x', lang: 'en',
          startAt: 1.5, info: _info, isDownloadEnabled: true)),
      'play_movie',
      {'title': 'a', 'sub_title': 'b', 'url': 'u', 'media_id': '1', 'media_type': 'movie', 'user_id': '2',
        'profile_id': '3', 'token': 't', 'api_base_url': 'x', 'lang': 'en', 'start_at': 1.5, 'info': _info,
        'is_download_enabled': true}));

  test('playEpisode', () => expectCall(
      () => plugin.playEpisode(ItemMedia(mediaType: 'series', userId: '2', profileId: '3', token: 't',
          apiBaseUrl: 'x', lang: 'en', startAt: 0.0, info: _info, mediaGroup: _group, isDownloadEnabled: false)),
      'play_episode',
      {'media_type': 'series', 'user_id': '2', 'profile_id': '3', 'token': 't', 'api_base_url': 'x',
        'lang': 'en', 'start_at': 0.0, 'info': _info, 'media_group': _group, 'is_download_enabled': false}));

  test('config', () => expectCall(
      () => plugin.config({'user_id': '2', 'profile_id': '3', 'access_token': 't', 'lang': 'en'}),
      'config_downloader',
      {'user_id': '2', 'profile_id': '3', 'access_token': 't', 'lang': 'en'}));

  test('getDownloadsList', () => expectCall(
      () => plugin.getDownloadsList(), 'get_downloads_list', null));

  test('getTvShowSeasonsDownloadList', () => expectCall(
      () => plugin.getTvShowSeasonsDownloadList({'tvshow_id': '10'}),
      'tvshow_seasons_downloads_list', {'tvshow_id': '10'}));

  test('getSeasonEpisodesDownloadList', () => expectCall(
      () => plugin.getSeasonEpisodesDownloadList({'tvshow_id': '10', 'season_id': '20'}),
      'season_episodes_downloads_list', {'tvshow_id': '10', 'season_id': '20'}));

  test('startDownloadMovie', () => expectCall(
      () => plugin.startDownloadMovie(StandaloneItemDownload(title: 'a', subTitle: 'b', url: 'u', mediaId: '1',
          mediaType: 'movie', userId: '2', profileId: '3', info: _info, isDownloadEnabled: true).toJson()),
      'start_download_movie',
      {'title': 'a', 'sub_title': 'b', 'url': 'u', 'media_id': '1', 'media_type': 'movie', 'user_id': '2',
        'profile_id': '3', 'info': _info, 'is_download_enabled': true}));

  test('startDownloadEpisode', () => expectCall(
      () => plugin.startDownloadEpisode(ItemDownload(mediaType: 'series', userId: '2', profileId: '3',
          info: _info, mediaGroup: _group, isDownloadEnabled: true).toJson()),
      'start_download_episode',
      {'media_type': 'series', 'user_id': '2', 'profile_id': '3', 'info': _info, 'media_group': _group,
        'is_download_enabled': true}));

  test('pauseDownload', () => expectCall(
      () => plugin.pauseDownload('1', 'movie'), 'pause_download', {'mediaId': '1', 'mediaType': 'movie'}));

  test('resumeDownload', () => expectCall(
      () => plugin.resumeDownload('1', 'movie'), 'resume_download', {'mediaId': '1', 'mediaType': 'movie'}));

  test('cancelDownload', () => expectCall(
      () => plugin.cancelDownload('30', 'series', '10', '20'),
      'cancel_download', {'mediaId': '30', 'mediaType': 'series', 'tvshowId': '10', 'seasonId': '20'}));

  test('cancelDownload of a movie keeps the null ids', () => expectCall(
      () => plugin.cancelDownload('1', 'movie', null, null),
      'cancel_download', {'mediaId': '1', 'mediaType': 'movie', 'tvshowId': null, 'seasonId': null}));

  test('getDownloadMovie', () => expectCall(
      () => plugin.getDownloadMovie('1'), 'get_download_movie', {'media_id': '1'}));

  test('getDownloadEpisode', () => expectCall(
      () => plugin.getDownloadEpisode('30', '10', '20'),
      'get_download_episode', {'media_id': '30', 'tvshow_id': '10', 'season_id': '20'}));
}
