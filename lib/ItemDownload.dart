import 'dart:convert';

ItemDownload itemDownloadFromJson(String str) => ItemDownload.fromJson(json.decode(str));

String itemDownloadToJson(ItemDownload data) => json.encode(data.toJson());

class ItemDownload {
  ItemDownload({
    required this.mediaType,
    required this.userId,
    required this.profileId,
    required this.info,
    this.mediaGroup,
    required this.isDownloadEnabled
  });

  String mediaType;
  String userId;
  String profileId;
  Map<String,dynamic> info;
  Map<String,dynamic>? mediaGroup;
  bool isDownloadEnabled;

  factory ItemDownload.fromJson(Map<String, dynamic> json) => ItemDownload(
    mediaType: json["media_type"],
    userId: json["user_id"],
    profileId: json["profile_id"],
    info: json["info"],
    mediaGroup: json["media_group"],
    isDownloadEnabled: json["is_download_enabled"]
  );

  Map<String, dynamic> toJson() => {
    "media_type": mediaType,
    "user_id": userId,
    "profile_id": profileId,
    "info": info,
    "media_group": mediaGroup,
    "is_download_enabled": isDownloadEnabled
  };
}
