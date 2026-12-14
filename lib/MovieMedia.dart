import 'package:dowplay/StandaloneItemMedia.dart';

@Deprecated('Use StandaloneItemMedia instead.')
typedef MovieMedia = StandaloneItemMedia;

@Deprecated('Use standaloneItemMediaFromJson instead.')
StandaloneItemMedia movieMediaFromJson(String str) => standaloneItemMediaFromJson(str);

@Deprecated('Use standaloneItemMediaToJson instead.')
String movieMediaToJson(StandaloneItemMedia data) => standaloneItemMediaToJson(data);
