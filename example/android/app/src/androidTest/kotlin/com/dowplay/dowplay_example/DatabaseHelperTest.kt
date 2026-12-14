package com.dowplay.dowplay_example

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.dowplay.dowplay.DatabaseHelper
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The plugin's download index (SQLite `downloader_db`): what is saved is what the lists return,
 * deleting removes it, and a database upgrade keeps it (B9).
 *
 * Runs inside the example app on a device and works on the app's real database file, so it starts
 * and ends by deleting it. Never run it on a phone whose example app data matters.
 */
@RunWith(AndroidJUnit4::class)
class DatabaseHelperTest {

    private lateinit var context: Context
    private lateinit var db: DatabaseHelper

    private val user = "2"
    private val profile = "3"
    private val movieData = """{"sub_title":"s","url":"u","info":{"id":1}}"""
    private val showData = """{"media_group":{"tv_show":{"id":10}},"info":{"id":30}}"""

    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        context.deleteDatabase("downloader_db")
        db = DatabaseHelper(context)
    }

    @After
    fun tearDown() {
        db.close()
        context.deleteDatabase("downloader_db")
    }

    private fun saveMovie(id: String = "1", downloadId: Int = 100, userId: String = user) {
        db.saveDownloadDataInDB(downloadId, 3, 1.0, "/path/$id.mp4", "Movie $id", "movie", id, movieData, userId, profile)
    }

    private fun saveEpisode() {
        db.saveDownloadDataInDB(200, 3, 1.0, "/path/30.mp4", "Show", "series", "10", showData, user, profile)
        db.saveItemGroupDataInDB("10", "20", "Season 1", "1")
        db.saveItemDataInDB(200, 3, 1.0, "/path/30.mp4", "10", "20", "30", "Episode 1", "1", """{"id":30}""")
    }

    @Test
    fun savedMovieComesBackInTheList() {
        saveMovie()
        val list = db.getAllDownloadDataFromDB(user, profile)
        assertEquals(1, list.size)
        val row = list[0]
        assertEquals("MovieInfo", row["mediaRetrivalType"])
        assertEquals("movie", row["mediaType"])
        assertEquals("1", row["mediaId"])
        assertEquals("Movie 1", row["name"])
        assertEquals(3, row["status"])
        assertEquals(1.0, row["progress"])
        assertEquals("/path/1.mp4", row["tempPath"])
        @Suppress("UNCHECKED_CAST")
        val obj = row["object"] as Map<String, Any>
        assertEquals("u", obj["url"])
        assertEquals("s", obj["sub_title"])
        assertEquals("Movie 1", obj["title"])
    }

    @Test
    fun listOnlyHasTheRequestedUserAndProfile() {
        saveMovie(id = "1", downloadId = 100, userId = user)
        saveMovie(id = "2", downloadId = 101, userId = "other")
        val list = db.getAllDownloadDataFromDB(user, profile)
        assertEquals(listOf("1"), list.map { it["mediaId"] })
    }

    @Test
    fun downloadInfoHasStatusAndProgressAsNumbers() {
        saveMovie()
        val info = db.getDownloadInfoFromDB("1", "movie")
        assertEquals(100, info["download_id"])
        assertEquals(3, info["status"])
        assertEquals(1.0, info["progress"])
        assertEquals("/path/1.mp4", info["video_path"])
    }

    @Test
    fun savedEpisodeComesBackAsShowSeasonAndEpisode() {
        saveEpisode()
        val show = db.getAllDownloadDataFromDB(user, profile).single()
        assertEquals("SeriseInfo", show["mediaRetrivalType"])
        assertEquals("10", show["mediaId"])

        val season = db.getAllItemGroupsDownloadDataFromDB("10").single()
        assertEquals("SeasonInfo", season["mediaRetrivalType"])
        assertEquals("20", season["mediaId"])

        val episode = db.getDownloadInfoFromDB("30", "series")
        assertEquals(200, episode["download_id"])
        assertEquals(3, episode["status"])
    }

    @Test
    fun deletingAMovieRemovesIt() {
        saveMovie()
        db.deleteMediaFromDB("1", "movie")
        assertTrue(db.getAllDownloadDataFromDB(user, profile).isEmpty())
        assertTrue(db.getDownloadInfoFromDB("1", "movie").isEmpty())
    }

    @Test
    fun upgradeKeepsEveryDownload() {
        saveMovie()
        saveEpisode()
        val sqlite = db.writableDatabase
        db.onUpgrade(sqlite, 1, 2)
        sqlite.close()
        assertEquals(2, db.getAllDownloadDataFromDB(user, profile).size)
        assertEquals(1, db.getAllItemGroupsDownloadDataFromDB("10").size)
        assertEquals(3, db.getDownloadInfoFromDB("30", "series")["status"])
    }
}
