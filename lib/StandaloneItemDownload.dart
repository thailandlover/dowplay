import 'dart:convert';

StandaloneItemDownload standaloneItemDownloadFromJson(String str) => StandaloneItemDownload.fromJson(json.decode(str));

String standaloneItemDownloadToJson(StandaloneItemDownload data) => json.encode(data.toJson());

class StandaloneItemDownload {
  StandaloneItemDownload({
    required this.title,
    required this.subTitle,
    required this.url,
    required this.mediaId,
    required this.mediaType,
    required this.userId,
    required this.profileId,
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
  Map<String,dynamic> info;
  bool isDownloadEnabled;

  factory StandaloneItemDownload.fromJson(Map<String, dynamic> json) => StandaloneItemDownload(
    title: json["title"],
    subTitle: json["sub_title"],
    url: json["url"],
    mediaId: json["media_id"],
    mediaType: json["media_type"],
    userId: json["user_id"],
    profileId: json["profile_id"],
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
    "info": info,
    "is_download_enabled": isDownloadEnabled
  };
}
