import 'package:basoma_vid/ItemMedia.dart';

@Deprecated('Use ItemMedia instead.')
typedef EpisodeMedia = ItemMedia;

@Deprecated('Use itemMediaFromJson instead.')
ItemMedia episodeMediaFromJson(String str) => itemMediaFromJson(str);

@Deprecated('Use itemMediaToJson instead.')
String episodeMediaToJson(ItemMedia data) => itemMediaToJson(data);
