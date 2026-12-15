import 'package:basoma_vid/ItemDownload.dart';

@Deprecated('Use ItemDownload instead.')
typedef DownloadEpisode = ItemDownload;

@Deprecated('Use itemDownloadFromJson instead.')
ItemDownload downloadEpisodeFromJson(String str) => itemDownloadFromJson(str);

@Deprecated('Use itemDownloadToJson instead.')
String downloadEpisodeToJson(ItemDownload data) => itemDownloadToJson(data);
