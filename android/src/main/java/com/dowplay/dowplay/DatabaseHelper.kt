package com.dowplay.dowplay

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken

class DatabaseHelper(innerContext: Context) :
    SQLiteOpenHelper(innerContext, DATABASE_NAME, null, DATABASE_VERSION) {

    private var context: Context

    init {
        context = innerContext
    }

    companion object {
        private const val DATABASE_NAME = "downloader_db"
        private const val DATABASE_VERSION = 1

        //
        const val main_table = "downloader_table"
        const val item_groups_table = "seasons_table"
        const val items_table = "episodes_table"

        //
        const val COL_download_id: String = "download_id"
        const val COL_status: String = "status"
        const val COL_progress: String = "progress"
        const val COL_video_path: String = "video_path"
        const val COL_name: String = "name"
        const val COL_media_type: String = "media_type"
        const val COL_media_id: String = "media_id"
        const val COL_media_data: String = "media_data"
        const val COL_item_data: String = "episode_data"
        const val COL_user_id: String = "user_id"
        const val COL_profile_id: String = "profile_id"

        /////////////////////////////////
        //Col for seasons
        //id, tv_show_id, season_id, name, order
        //Col for episodes
        //id, tv_show_id, season_id, episode_id, name, order
        //const val COL_tv_show_id: String = "tv_show_id"
        const val COL_item_group_id: String = "season_id"
        const val COL_item_id: String = "episode_id"
        const val COL_order: String = "col_order"

    }


    override fun onCreate(db: SQLiteDatabase) {
        // ON CONFLICT REPLACE
        db.execSQL("CREATE TABLE $main_table ($COL_download_id NUMBER PRIMARY KEY, $COL_status NUMBER,  $COL_progress REAL,$COL_video_path TEXT, $COL_name TEXT, $COL_media_type TEXT, $COL_media_id TEXT UNIQUE, $COL_media_data TEXT, $COL_user_id TEXT, $COL_profile_id TEXT)")
        db.execSQL("CREATE TABLE $item_groups_table (id INTEGER PRIMARY KEY AUTOINCREMENT, $COL_media_id TEXT,  $COL_item_group_id TEXT , $COL_name TEXT, $COL_order TEXT, UNIQUE($COL_media_id, $COL_item_group_id))")
        db.execSQL("CREATE TABLE $items_table ($COL_download_id NUMBER PRIMARY KEY, $COL_status NUMBER,  $COL_progress REAL,$COL_video_path TEXT, $COL_media_id TEXT,  $COL_item_group_id TEXT,$COL_item_id TEXT ,$COL_item_data TEXT, $COL_name TEXT, $COL_order TEXT, UNIQUE($COL_media_id, $COL_item_group_id, $COL_item_id))")

    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $main_table")
        db.execSQL("DROP TABLE IF EXISTS $item_groups_table")
        db.execSQL("DROP TABLE IF EXISTS $items_table")
        onCreate(db)
    }

    fun saveDownloadDataInDB(
        download_id: Int,
        status: Int,
        progress: Double,
        video_path: String,
        name: String,
        media_type: String,
        media_id: String,
        media_data: String,
        user_id: String,
        profile_id: String
        ): Long {
        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.writableDatabase

        val values = ContentValues().apply {
            put(COL_download_id, download_id)
            put(COL_status, status)
            put(COL_progress, progress)
            put(COL_video_path, video_path)
            put(COL_name, name)
            put(COL_media_type, media_type)
            put(COL_media_id, media_id)
            put(COL_media_data, media_data)
            put(COL_user_id, user_id)
            put(COL_profile_id, profile_id)
        }
        val insertCount =
            db.insertWithOnConflict(main_table, null, values, SQLiteDatabase.CONFLICT_REPLACE)
        db.close()
        dbHelper.close()
        return insertCount
    }

    fun saveItemGroupDataInDB(
        media_id: String,
        item_group_id: String,
        name: String,
        order: String,
    ): Long {
        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.writableDatabase

        val values = ContentValues().apply {
            put(COL_media_id, media_id)
            put(COL_item_group_id, item_group_id)
            put(COL_name, name)
            put(COL_order, order)
        }
        val insertCount =
            db.insertWithOnConflict(item_groups_table, null, values, SQLiteDatabase.CONFLICT_REPLACE)

        db.close()
        dbHelper.close()
        return insertCount
    }

    fun saveItemDataInDB(
        download_id: Int,
        status: Int,
        progress: Double,
        video_path: String,
        media_id: String,
        item_group_id: String,
        item_id: String,
        name: String,
        order: String,
        itemData: String
    ): Long {
        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.writableDatabase

        val values = ContentValues().apply {
            put(COL_download_id, download_id)
            put(COL_status, status)
            put(COL_progress, progress)
            put(COL_video_path, video_path)
            put(COL_media_id, media_id)
            put(COL_item_group_id, item_group_id)
            put(COL_item_id, item_id)
            put(COL_name, name)
            put(COL_order, order)
            put(COL_item_data, itemData)
        }
        val insertCount =
            db.insertWithOnConflict(items_table, null, values, SQLiteDatabase.CONFLICT_REPLACE)
        db.close()
        dbHelper.close()
        return insertCount
    }

    ///////////////////////////////////////////////
    fun updateDownloadDataInDB(
        download_id: Int,
        status: Int,
        progress: Double,
        //name: String,
        //media_type: String,
        //media_id: Int,
        //media_data: String
    ): Int {
        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.writableDatabase

        val values = ContentValues().apply {
            put(COL_download_id, download_id)
            put(COL_status, status)
            put(COL_progress, progress)
            //put(COL_name, name)
            //put(COL_media_type, media_type)
            //put(COL_media_id, media_id)
            //put(COL_media_data, media_data)
        }
        print("Bom::: $progress - $values")
        val selection = "download_id = ?"
        val selectionArgs = arrayOf("$download_id")

        val updateCount = db.update(
            main_table,
            values,
            selection,
            selectionArgs
        )
        db.close()
        dbHelper.close()
        return updateCount
    }

    ///////////////////////////////////////////////
    fun updateItemCollectionDownloadDataInDB(
        download_id: Int,
        status: Int,
        progress: Double,
    ): Int {
        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.writableDatabase

        val values = ContentValues().apply {
            put(COL_download_id, download_id)
            put(COL_status, status)
            put(COL_progress, progress)
        }
        print("Bom::: $progress - $values")
        val selection = "download_id = ?"
        val selectionArgs = arrayOf("$download_id")

        val updateCount = db.update(
            items_table,
            values,
            selection,
            selectionArgs
        )
        db.close()
        dbHelper.close()
        return updateCount
    }

    @SuppressLint("Range")
    fun getDownloadDataFromDbByMediaIdAndMediaType(
        media_id: String,
        media_type: String
    ): ArrayList<HashMap<String, Any>> {
        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.readableDatabase

        val query = "SELECT ${COL_download_id}, " +
                "${COL_status}, ${COL_progress}, ${COL_video_path}," +
                "${COL_name},${COL_media_type}," +
                "${COL_media_id},${COL_media_data}," +
                "${COL_user_id},${COL_profile_id} FROM $main_table WHERE $COL_media_id = ? AND $COL_media_type = ?"
        val selectionArgs = arrayOf(media_id, media_type)

        val cursor = db.rawQuery(query, selectionArgs)

        val allDownloadData = ArrayList<HashMap<String, Any>>()
        val mapData = HashMap<String, Any>()
        if (cursor.moveToFirst()) {
            val downloadId = cursor.getInt(cursor.getColumnIndex(COL_download_id))
            val status = cursor.getInt(cursor.getColumnIndex(COL_status))
            val progress = cursor.getDouble(cursor.getColumnIndex(COL_progress))
            val videoPath = cursor.getString(cursor.getColumnIndex(COL_video_path))
            val name = cursor.getString(cursor.getColumnIndex(COL_name))
            val mediaType = cursor.getString(cursor.getColumnIndex(COL_media_type))
            val mediaId = cursor.getString(cursor.getColumnIndex(COL_media_id))
            val mediaData = cursor.getString(cursor.getColumnIndex(COL_media_data))
            val userId = cursor.getString(cursor.getColumnIndex(COL_user_id))
            val profileId = cursor.getString(cursor.getColumnIndex(COL_profile_id))
            mapData["download_id"] = downloadId
            mapData["status"] = status
            mapData["progress"] = progress
            mapData["video_path"] = videoPath
            mapData["name"] = name
            mapData["media_type"] = mediaType
            mapData["media_id"] = mediaId
            mapData["media_data"] = mediaData
            mapData["user_id"] = userId
            mapData["profile_id"] = profileId
            allDownloadData.add(mapData)
        }

        //Log.d("Sqlite Data:", "$mapData")

        cursor.close()
        db.close()
        return allDownloadData
    }


    val gson = Gson()

    @SuppressLint("Range")
    fun getAllDownloadDataFromDB(
        user_id: String,
        profile_id: String
    ): ArrayList<HashMap<String, Any>> {

        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.readableDatabase

        val query = "SELECT ${COL_download_id}, " +
                "${COL_status}, ${COL_progress}, ${COL_video_path}," +
                "${COL_name},${COL_media_type}," +
                "${COL_media_id},${COL_media_data}, " +
                "${COL_user_id},${COL_profile_id} FROM $main_table WHERE $COL_user_id = ? AND $COL_profile_id = ?"
        val selectionArgs = arrayOf(user_id, profile_id)
        val cursor = db.rawQuery(query, selectionArgs)

        val allDownloadData = ArrayList<HashMap<String, Any>>()

        while (cursor.moveToNext()) {
            val mapData = HashMap<String, Any>()
            val downloadId = cursor.getInt(cursor.getColumnIndex(COL_download_id))
            val status = cursor.getInt(cursor.getColumnIndex(COL_status))
            val progress = cursor.getDouble(cursor.getColumnIndex(COL_progress))
            val videoPath = cursor.getString(cursor.getColumnIndex(COL_video_path))
            val name = cursor.getString(cursor.getColumnIndex(COL_name))
            val mediaType = cursor.getString(cursor.getColumnIndex(COL_media_type))
            val mediaId = cursor.getString(cursor.getColumnIndex(COL_media_id))
            val mediaData = cursor.getString(cursor.getColumnIndex(COL_media_data))
            val userId = cursor.getString(cursor.getColumnIndex(COL_user_id))
            val profileId = cursor.getString(cursor.getColumnIndex(COL_profile_id))
            ///////////////////////////////////
            //mapData["download_id"] = downloadId
            //mapData["user_id"] = userId
            //mapData["profile_id"] = profileId
            mapData["status"] = status
            mapData["mediaRetrivalType"] = if (mediaType == "movie") "MovieInfo" else "SeriseInfo"
            mapData["progress"] = progress
            mapData["tempPath"] = videoPath
            mapData["name"] = name
            mapData["mediaType"] = mediaType
            mapData["mediaId"] = mediaId
            val jsonObject = JsonParser.parseString(mediaData).asJsonObject

            if (mediaType == "movie") {
                val mapDataInfo = HashMap<String, Any>()
                mapDataInfo["media_id"] = mediaId
                mapDataInfo["sub_title"] = jsonObject.get("sub_title").asString
                mapDataInfo["profile_id"] = profileId
                mapDataInfo["url"] = jsonObject.get("url").asString
                mapDataInfo["user_id"] = userId
                mapDataInfo["media_type"] = mediaType
                mapDataInfo["title"] = name
                ///////
                val mediaGroupObject = jsonObject.getAsJsonObject("info")
                val mapType = object : TypeToken<Map<String, Any>>() {}.type
                val map: Map<String, Any> = gson.fromJson(mediaGroupObject, mapType)
                mapDataInfo["info"] = map
                mapData["object"] = mapDataInfo
                //Log.d("Movie-SSSS::::",gson.toJson(mapData))
            } else {
                ////////////////////////////////////////////////////////////////////////////////////////////////////
                // Parse the JSON string
                val mapDataInfo = HashMap<String, Any>()
                mapDataInfo["episodeId"] = ""
                mapDataInfo["showId"] = mediaId
                mapDataInfo["seasonName"] = ""
                mapDataInfo["showName"] = name
                mapDataInfo["seasonId"] = ""
                ///////
                val mediaGroupObject = jsonObject.getAsJsonObject("media_group")
                val mapType = object : TypeToken<Map<String, Any>>() {}.type
                val map: Map<String, Any> = gson.fromJson(mediaGroupObject, mapType)
                mapDataInfo["info"] = map
                mapData["group"] = mapDataInfo
                //Log.d("Serise-SSSS::::",gson.toJson(mapData))
            }
            allDownloadData += mapData
        }

        //Log.d("Sqlite Data:", "${allDownloadData[0]["media_type"]}")
        //Log.d("Sqlite Data:", "${allDownloadData[1]["media_type"]}")

        cursor.close()
        db.close()
        return allDownloadData
    }

    @SuppressLint("Range")
    fun getAllItemGroupsDownloadDataFromDB(item_collection_id: String): List<HashMap<String, Any>> {
        var isFirstTime: Boolean = true

        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.readableDatabase

        val query = "SELECT ${COL_media_id},${COL_item_group_id}," +
                "${COL_name},${COL_order} FROM $item_groups_table WHERE $COL_media_id = ? Order by $COL_order ASC"

        val selectionArgs = arrayOf(item_collection_id)

        val cursor = db.rawQuery(query, selectionArgs)

        val allDownloadData = ArrayList<HashMap<String, Any>>()
        var allInfoDataForThisMedia = ArrayList<HashMap<String, Any>>()
        var map = HashMap<String, Any>()
        while (cursor.moveToNext()) {
            val mapData = HashMap<String, Any>()
            val mediaId = cursor.getString(cursor.getColumnIndex(COL_media_id))
            val itemGroupId = cursor.getString(cursor.getColumnIndex(COL_item_group_id))
            val name = cursor.getString(cursor.getColumnIndex(COL_name))
            val order = cursor.getString(cursor.getColumnIndex(COL_order))

            mapData["name"] = name
            mapData["progress"] = 0
            mapData["status"] = 0
            mapData["mediaRetrivalType"] = "SeasonInfo"
            mapData["mediaId"] = itemGroupId
            mapData["mediaType"] = "series"
            //mapData["season_id"] = seasonId
            //mapData["order"] = order

            if (isFirstTime) {
                allInfoDataForThisMedia =
                    getDownloadDataFromDbByMediaIdAndMediaType(mediaId, "series")
                val mediaData = "" + allInfoDataForThisMedia[0]["media_data"]
                val jsonObject = JsonParser.parseString(mediaData).asJsonObject
                val mediaGroupObject = jsonObject.getAsJsonObject("media_group")
                val mapType = object : TypeToken<HashMap<String, Any>>() {}.type
                map = gson.fromJson(mediaGroupObject, mapType)
                isFirstTime = false
            }
            val mapDataInfo = HashMap<String, Any>()
            mapDataInfo["episodeId"] = ""
            mapDataInfo["showId"] = "" + allInfoDataForThisMedia[0]["media_id"]
            mapDataInfo["seasonName"] = name
            mapDataInfo["showName"] = "" + allInfoDataForThisMedia[0]["name"]
            mapDataInfo["seasonId"] = itemGroupId
            ///////////
            mapDataInfo["info"] = map
            mapData["group"] = mapDataInfo
            allDownloadData += mapData
        }
        //Log.d("Sqlite Data:", "" + allDownloadData)
        //Log.d("Sqlite Data:", gson.toJson(allDownloadData))

        cursor.close()
        db.close()
        return allDownloadData
    }

    @SuppressLint("Range")
    fun getAllItemsDownloadDataFromDB(
        item_group_id: String,
        item_collection_id: String
    ): List<HashMap<String, Any>> {
        var isFirstTime: Boolean = true

        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.readableDatabase

        val query = "SELECT ${COL_download_id},${COL_status}," +
                "${COL_progress},${COL_video_path}," +
                "${COL_media_id}, ${COL_item_group_id},${COL_item_id}," +
                "${COL_name},${COL_order}, $COL_item_data FROM $items_table WHERE $COL_item_group_id = ? AND $COL_media_id = ? Order by $COL_order ASC"

        val selectionArgs = arrayOf(item_group_id, item_collection_id)

        val cursor = db.rawQuery(query, selectionArgs)

        val allDownloadData = ArrayList<HashMap<String, Any>>()
        var allInfoDataForThisMedia = ArrayList<HashMap<String, Any>>()
        ////
        var mapGroup = HashMap<String, Any>()
        var mapInfo = HashMap<String, Any>()
        val mapType = object : TypeToken<HashMap<String, Any>>() {}.type
        ///
        while (cursor.moveToNext()) {
            val mapData = HashMap<String, Any>()
            val downloadId = cursor.getInt(cursor.getColumnIndex(COL_download_id))
            val status = cursor.getInt(cursor.getColumnIndex(COL_status))
            val progress = cursor.getDouble(cursor.getColumnIndex(COL_progress))
            val videoPath = cursor.getString(cursor.getColumnIndex(COL_video_path))
            val mediaId = cursor.getString(cursor.getColumnIndex(COL_media_id))
            val itemGroupId = cursor.getString(cursor.getColumnIndex(COL_item_group_id))
            val itemId = cursor.getString(cursor.getColumnIndex(COL_item_id))
            val name = cursor.getString(cursor.getColumnIndex(COL_name))
            val itemData = cursor.getString(cursor.getColumnIndex(COL_item_data))
            val order = cursor.getString(cursor.getColumnIndex(COL_order))

            mapData["status"] = status
            mapData["progress"] = progress
            mapData["tempPath"] = videoPath
            mapData["mediaType"] = "series"
            mapData["mediaId"] = itemId
            mapData["name"] = name
            mapData["mediaRetrivalType"] = "EpisodeInfo"

            if (isFirstTime) {
                allInfoDataForThisMedia =
                    getDownloadDataFromDbByMediaIdAndMediaType(mediaId, "series")
                val mediaData = "" + allInfoDataForThisMedia[0]["media_data"]
                val jsonObject = JsonParser.parseString(mediaData).asJsonObject
                val mediaGroupObject = jsonObject.getAsJsonObject("media_group")

                mapGroup = gson.fromJson(mediaGroupObject, mapType)
                isFirstTime = false
            }
            val mapDataGroup = HashMap<String, Any>()
            val mapDataInfo = HashMap<String, Any>()
            /////////////////////////////////////////
            //Log.d("Test:::", episodeData)
            try {
                val jsonObject = JsonParser.parseString(itemData).asJsonObject
                mapInfo = gson.fromJson(jsonObject, mapType)
            }catch (e:Exception){
                Log.d("Error in episodeData:", ""+e.message)
            }
            //Log.d("A7a is good:::", gson.toJson(mapInfo))
            /////////////////////////////////////////
            mapDataInfo["profile_id"] = "" + allInfoDataForThisMedia[0]["profile_id"]
            mapDataInfo["media_type"] = "series"
            mapDataInfo["user_id"] = "" + allInfoDataForThisMedia[0]["user_id"]
            mapDataInfo["media_group"] = mapGroup
            mapDataInfo["info"] = mapInfo
            //Log.d("mapDataInfo[info]", gson.toJson(mapDataInfo["info"]))
            mapData["object"] = mapDataInfo
            /////////////////////////////////////////
            mapDataGroup["showId"] = mediaId
            mapDataGroup["seasonId"] = itemGroupId
            mapDataGroup["showName"] = "" + allInfoDataForThisMedia[0]["name"]
            mapDataGroup["seasonName"] = ""
            mapDataGroup["episodeId"] = itemId
            mapDataGroup["info"] = mapGroup
            //Log.d("mapDataGroup[info]", gson.toJson(mapDataGroup["info"]))
            mapData["group"] = mapDataGroup
            //Log.d("Serise-SSSS::::", gson.toJson(mapData))
            allDownloadData += mapData
        }
        //Log.d("Serise-SSSS::::", gson.toJson(allDownloadData))
        //Log.d("Sqlite Data:", "$allDownloadData")

        cursor.close()
        db.close()
        return allDownloadData
    }

    @SuppressLint("Range")
    fun getMediaDownloadDataFromDB(
        mediaID: String,
        mediaType: String
    ): List<HashMap<String, Any>> {

        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.readableDatabase

        var query = if (mediaType == "movie") {
            "SELECT ${COL_download_id}, " +
                    "${COL_status}, ${COL_progress}, ${COL_video_path}," +
                    "${COL_name}," +
                    "$COL_media_id FROM $main_table WHERE $COL_media_id = ?"
        } else {
            "SELECT ${COL_download_id},${COL_status}," +
                    "${COL_progress},${COL_video_path}," +
                    "${COL_media_id}," +
                    "$COL_name FROM $items_table WHERE $COL_item_id = ?"
        }
        val selectionArgs = arrayOf(mediaID)

        val cursor = db.rawQuery(query, selectionArgs)

        val allDownloadData = ArrayList<HashMap<String, Any>>()
        var allInfoDataForThisMedia = ArrayList<HashMap<String, Any>>()
        if (cursor.moveToFirst()) {
            val mapData = HashMap<String, Any>()
            val downloadId = cursor.getInt(cursor.getColumnIndex(COL_download_id))
            val status = cursor.getInt(cursor.getColumnIndex(COL_status))
            val progress = cursor.getDouble(cursor.getColumnIndex(COL_progress))
            val videoPath = cursor.getString(cursor.getColumnIndex(COL_video_path))
            val mediaId = cursor.getString(cursor.getColumnIndex(COL_media_id))
            val name = cursor.getString(cursor.getColumnIndex(COL_name))

            mapData["status"] = status
            mapData["progress"] = progress
            mapData["tempPath"] = videoPath
            mapData["mediaType"] = mediaType
            mapData["mediaId"] = mediaID
            mapData["name"] = name
            mapData["mediaRetrivalType"] = "DownloadInfo"
            allInfoDataForThisMedia = getDownloadDataFromDbByMediaIdAndMediaType(mediaId, mediaType)

            val mapDataGroup = HashMap<String, Any>()
            val mapDataInfo = HashMap<String, Any>()
            val mediaData = "" + allInfoDataForThisMedia[0]["media_data"]

            val jsonObject = JsonParser.parseString(mediaData).asJsonObject
            val mediaGroupObject = jsonObject.getAsJsonObject("media_group")
            val infoObject = jsonObject.getAsJsonObject("info")
            val mapType = object : TypeToken<Map<String, Any>>() {}.type
            val mapGroup: Map<String, Any> = gson.fromJson(mediaGroupObject, mapType)
            val mapInfo: Map<String, Any> = gson.fromJson(infoObject, mapType)
            mapDataGroup["info"] = mapGroup
            mapDataInfo["info"] = mapInfo

            mapData["group"] = mapDataGroup
            mapData["object"] = mapDataInfo
            allDownloadData += mapData
        }

        //Log.d("Sqlite Data:", "$allDownloadData")

        cursor.close()
        db.close()
        return allDownloadData
    }

    @SuppressLint("Range")
    fun checkIfMediaHasDataInMainTable(
        media_id: String
    ): Int {

        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.readableDatabase

        var query = "SELECT COUNT(*) FROM $main_table WHERE $COL_media_id = ?"

        val selectionArgs = arrayOf(media_id)
        val cursor = db.rawQuery(query, selectionArgs)

        var rowCount = 0

        if (cursor.moveToFirst()) {
            rowCount = cursor.getInt(0)
        }


        //Log.d("Sqlite Data count:", "$rowCount")

        cursor.close()
        db.close()
        return rowCount
    }

    @SuppressLint("Range")
    fun getDownloadInfoFromDB(
        media_id: String,
        media_type: String
    ): HashMap<String, Any> {

        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.readableDatabase

        var query = if (media_type == "series") {
            "SELECT $COL_download_id, $COL_video_path, $COL_status, $COL_progress FROM $items_table WHERE $COL_item_id = ?"
        } else {
            "SELECT $COL_download_id, $COL_video_path, $COL_status, $COL_progress FROM $main_table WHERE $COL_media_id = ?"
        }

        val selectionArgs = arrayOf(media_id)
        val cursor = db.rawQuery(query, selectionArgs)

        val downloadData = HashMap<String, Any>()
        if (cursor.moveToFirst()) {
            val downloadId = cursor.getInt(cursor.getColumnIndex(COL_download_id))
            val status = cursor.getInt(cursor.getColumnIndex(COL_status))
            val progress = cursor.getDouble(cursor.getColumnIndex(COL_progress))
            val videoPath = cursor.getString(cursor.getColumnIndex(COL_video_path))
            downloadData["download_id"] = downloadId
            downloadData["status"] = status
            downloadData["progress"] = progress
            downloadData["video_path"] = videoPath
        }

        //Log.d("Sqlite Data:", "$downloadData")

        cursor.close()
        db.close()
        return downloadData
    }

    @SuppressLint("Range")
    fun deleteMediaFromDB(media_id: String, media_type: String): Int {

        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.readableDatabase

        if (media_type == "series") {
            var query =
                "SELECT $COL_media_id, $COL_item_group_id FROM $items_table WHERE $COL_item_id = ?"
            val selectionArgs = arrayOf(media_id)
            val cursor = db.rawQuery(query, selectionArgs)
            var itemCollectionId = ""
            var itemGroupId = ""
            if (cursor.moveToFirst()) {
                itemCollectionId = cursor.getString(cursor.getColumnIndex(COL_media_id))
                itemGroupId = cursor.getString(cursor.getColumnIndex(COL_item_group_id))
            }
            /////////////
            val whereClause = "$COL_item_id = ?"
            val whereArgs = arrayOf(media_id)
            db.delete(items_table, whereClause, whereArgs)
            /////////////
            if (hasMoreItemRow(itemCollectionId, itemGroupId) <= 0) {
                db.delete(
                    item_groups_table,
                    "$COL_media_id = ? and $COL_item_group_id = ?",
                    arrayOf(itemCollectionId, itemGroupId)
                )
            }

            if (hasMoreItemGroupRow(itemCollectionId) <= 0) {
                db.delete(main_table, "$COL_media_id = ?", arrayOf(itemCollectionId))
            }

            return 1

        } else {
            val whereClause = "$COL_media_id = ?"
            val whereArgs = arrayOf(media_id)
            db.delete(main_table, whereClause, whereArgs)
            return 1
        }
    }

    private fun hasMoreItemRow(item_collection_id: String, item_group_id: String): Int {
        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.readableDatabase
        val table = items_table
        val columns = arrayOf("COUNT(*)")
        //AND $COL_season_id = ?
        val selection = "$COL_media_id = ? AND $COL_item_group_id = ?"
        val selectionArgs = arrayOf(item_collection_id, item_group_id)
        val cursor = db.query(table, columns, selection, selectionArgs, null, null, null)
        cursor.moveToFirst()
        val count = cursor.getInt(0)
        cursor.close()
        return count
    }

    private fun hasMoreItemGroupRow(item_collection_id: String): Int {
        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.readableDatabase
        val table = item_groups_table
        val columns = arrayOf("COUNT(*)")
        val selection = "$COL_media_id = ?"
        val selectionArgs = arrayOf(item_collection_id)
        val cursor = db.query(table, columns, selection, selectionArgs, null, null, null)
        cursor.moveToFirst()
        val count = cursor.getInt(0)
        cursor.close()
        return count
    }

    //////////////////////////////////
    //download media info
    @SuppressLint("Range")
    fun getDownloadDataFromDB(
        user_id: String,
        profile_id: String,
        INmediaId: String,
        INmediaType: String,
        itemGroupId: String,
        itemCollection: String
    ): ArrayList<HashMap<String, Any>> {

        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.readableDatabase

        val query = "SELECT ${COL_download_id}, " +
                "${COL_status}, ${COL_progress}, ${COL_video_path}," +
                "${COL_name},${COL_media_type}," +
                "${COL_media_id},${COL_media_data}, " +
                "${COL_user_id},${COL_profile_id} FROM $main_table WHERE $COL_user_id = ? AND $COL_profile_id = ? AND $COL_media_id = ?"
        val selectionArgs = if (INmediaType == "movie") {
            arrayOf(user_id, profile_id, INmediaId)
        } else {
            arrayOf(user_id, profile_id, itemCollection)
        }
        val cursor = db.rawQuery(query, selectionArgs)

        val allDownloadData = ArrayList<HashMap<String, Any>>()
        if (cursor.moveToFirst()) {
            val mapData = HashMap<String, Any>()
            //val downloadId = cursor.getInt(cursor.getColumnIndex(COL_download_id))
            //val status = cursor.getInt(cursor.getColumnIndex(COL_status))
            //val progress = cursor.getInt(cursor.getColumnIndex(COL_progress))
            val videoPath = cursor.getString(cursor.getColumnIndex(COL_video_path))
            val name = cursor.getString(cursor.getColumnIndex(COL_name))
            val mediaType = cursor.getString(cursor.getColumnIndex(COL_media_type))
            val mediaId = cursor.getString(cursor.getColumnIndex(COL_media_id))
            val mediaData = cursor.getString(cursor.getColumnIndex(COL_media_data))
            val userId = cursor.getString(cursor.getColumnIndex(COL_user_id))
            val profileId = cursor.getString(cursor.getColumnIndex(COL_profile_id))
            ///////////////////////////////////

            val allInfoDataForThisMedia = getDownloadInfoFromDB(INmediaId, INmediaType)

            ///////////////////////////////////
            mapData["status"] = "" + allInfoDataForThisMedia["status"]
            mapData["mediaRetrivalType"] = if (mediaType == "movie") "MovieInfo" else "SeriseInfo"
            mapData["progress"] = "" + allInfoDataForThisMedia["progress"]
            mapData["tempPath"] = videoPath
            mapData["name"] = name
            mapData["mediaType"] = mediaType
            mapData["mediaId"] = mediaId
            val jsonObject = JsonParser.parseString(mediaData).asJsonObject

            if (INmediaType == "movie") {
                val mapDataInfo = HashMap<String, Any>()
                mapDataInfo["media_id"] = mediaId
                mapDataInfo["sub_title"] = jsonObject.get("sub_title").asString
                mapDataInfo["profile_id"] = profileId
                mapDataInfo["url"] = jsonObject.get("url").asString
                mapDataInfo["user_id"] = userId
                mapDataInfo["media_type"] = mediaType
                mapDataInfo["title"] = name
                ///////
                val mediaGroupObject = jsonObject.getAsJsonObject("info")
                val mapType = object : TypeToken<Map<String, Any>>() {}.type
                val map: Map<String, Any> = gson.fromJson(mediaGroupObject, mapType)
                mapDataInfo["info"] = map
                mapData["object"] = mapDataInfo
                //Log.d("Movie-SSSS::::",gson.toJson(mapData))
            } else {
                ////////////////////////////////////////////////////////////////////////////////////////////////////
                // Parse the JSON string
                val mapDataInfo = HashMap<String, Any>()
                mapDataInfo["episodeId"] = ""
                mapDataInfo["showId"] = mediaId
                mapDataInfo["seasonName"] = ""
                mapDataInfo["showName"] = name
                mapDataInfo["seasonId"] = ""
                ///////
                val mediaGroupObject = jsonObject.getAsJsonObject("media_group")
                val mapType = object : TypeToken<Map<String, Any>>() {}.type
                val map: Map<String, Any> = gson.fromJson(mediaGroupObject, mapType)
                mapDataInfo["info"] = map
                mapData["group"] = mapDataInfo
            }
            allDownloadData += mapData
        }

        cursor.close()
        db.close()
        return allDownloadData
    }
}