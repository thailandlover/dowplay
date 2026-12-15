import 'package:basoma_vid/StandaloneItemDownload.dart';

@Deprecated('Use StandaloneItemDownload instead.')
typedef DownloadMovie = StandaloneItemDownload;

@Deprecated('Use standaloneItemDownloadFromJson instead.')
StandaloneItemDownload downloadMovieFromJson(String str) => standaloneItemDownloadFromJson(str);

@Deprecated('Use standaloneItemDownloadToJson instead.')
String downloadMovieToJson(StandaloneItemDownload data) => standaloneItemDownloadToJson(data);
