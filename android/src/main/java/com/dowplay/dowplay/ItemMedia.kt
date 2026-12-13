package com.dowplay.dowplay


import com.google.gson.annotations.SerializedName
import androidx.annotation.Keep
import com.google.gson.annotations.Expose

@Keep
internal data class ItemMedia(
    @SerializedName("api_base_url")
    @Expose
    val apiBaseUrl: String?,
    @SerializedName("info")
    @Expose
    val info: Info?,
    @SerializedName("lang")
    @Expose
    val lang: String?,
    @SerializedName("media_group")
    @Expose
    val mediaGroup: MediaGroup?,
    @SerializedName("media_type")
    @Expose
    val mediaType: String?,
    @SerializedName("profile_id")
    @Expose
    val profileId: String?,
    @SerializedName("token")
    @Expose
    val token: String?,
    @SerializedName("user_id")
    @Expose
    val userId: String?,
    @SerializedName("is_download_enabled")
    @Expose
    val isDownloadEnabled: Boolean?
) {
    @Keep
     data class Info(
        @SerializedName("created_at")
        @Expose
        val createdAt: String?,
        @SerializedName("download_url")
        @Expose
        val downloadUrl: String?,
        @SerializedName("duration")
        @Expose
        val duration: String?,
        @SerializedName("hd_url")
        @Expose
        val hdUrl: String?,
        @SerializedName("id")
        @Expose
        val id: Int?,
        @SerializedName("media_url")
        @Expose
        val mediaUrl: String?,
        @SerializedName("order")
        @Expose
        val order: String?,
        @SerializedName("poster_photo")
        @Expose
        val posterPhoto: String?,
        @SerializedName("release_date")
        @Expose
        val releaseDate: String?,
        @SerializedName("title")
        @Expose
        val title: String?,
        @SerializedName("trailer_url")
        @Expose
        val trailerUrl: String?,
        @SerializedName("watching")
        @Expose
        val watching: Watching?
    ) {
        @Keep
         data class Watching(
            @SerializedName("current_time")
            @Expose
            val currentTime: String?,
            @SerializedName("duration")
            @Expose
            val duration: String?
        )
    }

    @Keep
     data class MediaGroup(
        @SerializedName("episodes")
        @Expose
        val items: List<Item?>?,
        @SerializedName("items_ids")
        @Expose
        val itemsIds: ItemsIds?,
        @SerializedName("season")
        @Expose
        val itemGroup: ItemGroup?,
        @SerializedName("tv_show")
        @Expose
        val itemCollection: ItemCollection?
    ) {
        @Keep
         data class Item(
            @SerializedName("created_at")
            @Expose
            val createdAt: String?,
            @SerializedName("download_url")
            @Expose
            val downloadUrl: String?,
            @SerializedName("duration")
            @Expose
            val duration: String?,
            @SerializedName("hd_url")
            @Expose
            val hdUrl: String?,
            @SerializedName("id")
            @Expose
            val id: Int?,
            @SerializedName("media_url")
            @Expose
            val mediaUrl: String?,
            @SerializedName("order")
            @Expose
            val order: String?,
            @SerializedName("poster_photo")
            @Expose
            val posterPhoto: String?,
            @SerializedName("release_date")
            @Expose
            val releaseDate: String?,
            @SerializedName("title")
            @Expose
            val title: String?,
            @SerializedName("trailer_url")
            @Expose
            val trailerUrl: String?,
            @SerializedName("watching")
            @Expose
            val watching: Watching?
        ) {
            @Keep
             data class Watching(
                @SerializedName("current_time")
                @Expose
                val currentTime: String?,
                @SerializedName("duration")
                @Expose
                val duration: String?
            )
        }

        @Keep
         data class ItemsIds(
            @SerializedName("season_id")
            @Expose
            val itemGroupId: String?,
            @SerializedName("tv_show_id")
            @Expose
            val itemCollectionId: String?
        )

        @Keep
         data class ItemGroup(
            @SerializedName("cover_photo")
            @Expose
            val coverPhoto: String?,
            @SerializedName("id")
            @Expose
            val id: Int?,
            @SerializedName("poster_photo")
            @Expose
            val posterPhoto: String?,
            @SerializedName("season_id")
            @Expose
            val itemGroupId: Int?,
            @SerializedName("season_number")
            @Expose
            val itemGroupNumber: String?,
            @SerializedName("title")
            @Expose
            val title: String?,
            @SerializedName("trailer_url")
            @Expose
            val trailerUrl: String?
        )

        @Keep
         data class ItemCollection(
            @SerializedName("actors")
            @Expose
            val actors: List<Actor?>?,
            @SerializedName("cover_photo")
            @Expose
            val coverPhoto: String?,
            @SerializedName("description")
            @Expose
            val description: String?,
            @SerializedName("director_info")
            @Expose
            val directorInfo: DirectorInfo?,
            @SerializedName("end_year")
            @Expose
            val endYear: String?,
            @SerializedName("id")
            @Expose
            val id: Int?,
            @SerializedName("imdb_certificate")
            @Expose
            val imdbCertificate: String?,
            @SerializedName("imdb_rating")
            @Expose
            val imdbRating: String?,
            @SerializedName("is_favourite")
            @Expose
            val isFavourite: Boolean?,
            @SerializedName("language")
            @Expose
            val language: String?,
            @SerializedName("last_watching")
            @Expose
            val lastWatching: LastWatching?,
            @SerializedName("last_watching_season_id")
            @Expose
            val lastWatchingItemGroupId: Int?,
            @SerializedName("poster_photo")
            @Expose
            val posterPhoto: String?,
            @SerializedName("seasons")
            @Expose
            val itemGroups: List<ItemGroup?>?,
            @SerializedName("start_year")
            @Expose
            val startYear: String?,
            @SerializedName("tags")
            @Expose
            val tags: List<Tag?>?,
            @SerializedName("title")
            @Expose
            val title: String?,
            @SerializedName("trailer_url")
            @Expose
            val trailerUrl: String?,
            @SerializedName("translation")
            @Expose
            val translation: String?
        ) {
            @Keep
             data class Actor(
                @SerializedName("id")
                @Expose
                val id: Int?,
                @SerializedName("image")
                @Expose
                val image: String?,
                @SerializedName("name")
                @Expose
                val name: String?
            )

            @Keep
             data class DirectorInfo(
                @SerializedName("id")
                @Expose
                val id: Int?,
                @SerializedName("image")
                @Expose
                val image: String?,
                @SerializedName("name")
                @Expose
                val name: String?
            )

            @Keep
             data class LastWatching(
                @SerializedName("continue_type")
                @Expose
                val continueType: String?,
                @SerializedName("current_time")
                @Expose
                val currentTime: String?,
                @SerializedName("description")
                @Expose
                val description: String?,
                @SerializedName("duration")
                @Expose
                val duration: String?,
                @SerializedName("last_media_id")
                @Expose
                val lastMediaId: Int?,
                @SerializedName("next_episode")
                @Expose
                val nextItem: NextItem?,
                @SerializedName("next_type")
                @Expose
                val nextType: String?,
                @SerializedName("order")
                @Expose
                val order: String?,
                @SerializedName("title")
                @Expose
                val title: String?,
                @SerializedName("1080_url")
                @Expose
                val the1080_url: String?,
                @SerializedName("720_url")
                @Expose
                val the720_URL: String?
            ) {
                @Keep
                 data class NextItem(
                    @SerializedName("created_at")
                    @Expose
                    val createdAt: String?,
                    @SerializedName("download_url")
                    @Expose
                    val downloadUrl: String?,
                    @SerializedName("duration")
                    @Expose
                    val duration: String?,
                    @SerializedName("hd_url")
                    @Expose
                    val hdUrl: String?,
                    @SerializedName("id")
                    @Expose
                    val id: Int?,
                    @SerializedName("media_url")
                    @Expose
                    val mediaUrl: String?,
                    @SerializedName("order")
                    @Expose
                    val order: String?,
                    @SerializedName("poster_photo")
                    @Expose
                    val posterPhoto: String?,
                    @SerializedName("release_date")
                    @Expose
                    val releaseDate: String?,
                    @SerializedName("title")
                    @Expose
                    val title: String?,
                    @SerializedName("trailer_url")
                    @Expose
                    val trailerUrl: String?,
                    @SerializedName("watching")
                    @Expose
                    val watching: Watching?
                ) {
                    @Keep
                     data class Watching(
                        @SerializedName("current_time")
                        @Expose
                        val currentTime: String?,
                        @SerializedName("duration")
                        @Expose
                        val duration: String?
                    )
                }
            }

            @Keep
            internal data class ItemGroup(
                @SerializedName("cover_photo")
                @Expose
                val coverPhoto: String?,
                @SerializedName("id")
                @Expose
                val id: Int?,
                @SerializedName("poster_photo")
                @Expose
                val posterPhoto: String?,
                @SerializedName("season_id")
                @Expose
                val itemGroupId: Int?,
                @SerializedName("season_number")
                @Expose
                val itemGroupNumber: String?,
                @SerializedName("title")
                @Expose
                val title: String?,
                @SerializedName("trailer_url")
                @Expose
                val trailerUrl: String?
            )

            @Keep
            internal data class Tag(
                @SerializedName("id")
                @Expose
                val id: Int?,
                @SerializedName("title")
                @Expose
                val title: String?
            )
        }
    }
}