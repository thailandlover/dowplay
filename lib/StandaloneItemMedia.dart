import 'dart:convert';

StandaloneItemMedia standaloneItemMediaFromJson(String str) => StandaloneItemMedia.fromJson(json.decode(str));

String standaloneItemMediaToJson(StandaloneItemMedia data) => json.encode(data.toJson());

class StandaloneItemMedia {
  StandaloneItemMedia({
    required this.title,
    required this.subTitle,
    required this.url,
    required this.mediaId,
    required this.mediaType,
    required this.userId,
    required this.profileId,
    required this.token,
    required this.apiBaseUrl,
    required this.lang,
    required this.startAt,
    required this.info,
    required this.isDownloadEnabled
  });

  String title;
  String subTitle;
  String url;
  String mediaId;
  String mediaType;
  String userId;
  String profileId;
  String token;
  String apiBaseUrl;
  String lang;
  double startAt;
  Map<String,dynamic> info;
  bool isDownloadEnabled;

  factory StandaloneItemMedia.fromJson(Map<String, dynamic> json) => StandaloneItemMedia(
    title: json["title"],
    subTitle: json["sub_title"],
    url: json["url"],
    mediaId: json["media_id"],
    mediaType: json["media_type"],
    userId: json["user_id"],
    profileId: json["profile_id"],
    token: json["token"],
    apiBaseUrl: json["api_base_url"],
    lang: json["lang"],
    startAt: json["start_at"],
    info: json["info"],
    isDownloadEnabled: json["is_download_enabled"]
  );

  Map<String, dynamic> toJson() => {
    "title": title,
    "sub_title": subTitle,
    "url": url,
    "media_id": mediaId,
    "media_type": mediaType,
    "user_id": userId,
    "profile_id": profileId,
    "token": token,
    "api_base_url": apiBaseUrl,
    "lang": lang,
    "start_at": startAt,
    "info": info,
    "is_download_enabled": isDownloadEnabled
  };
}
