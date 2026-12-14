package com.dowplay.dowplay

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.media3.common.util.UnstableApi
import com.downloader.PRDownloader
import com.downloader.Status
import com.dowplay.dowplay.databinding.ExplanationPermissionBinding
import io.flutter.embedding.engine.plugins.activity.ActivityAware
import io.flutter.embedding.engine.plugins.activity.ActivityPluginBinding
import java.io.File
import java.math.BigInteger
import java.security.SecureRandom


@UnstableApi class DownloadCoordinator(initContext: Context, initActivity: Activity, initLang: String) :
    ActivityAware {

    private var context: Context
    private var lactivity: Activity
    private var lLang: String

    init {
        context = initContext
        lactivity = initActivity
        lLang = initLang
    }

    fun generateRandomToken(length: Int): String {
        val secureRandom = SecureRandom()
        val token = BigInteger(130, secureRandom).toString(32)
        return token.take(length)
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////
////FOR Permission
    var myRequestCode = 1997
    var permissionToDownload = false


    private fun showDownloadStatePermission() {
        // Storage permissions are NOT needed — files are saved to context.filesDir (private storage),
        // which is always accessible without any runtime permissions on all Android versions.
        permissionToDownload = true

        // Only POST_NOTIFICATIONS is required (for showing download progress notification)
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(
                    lactivity,
                    Manifest.permission.POST_NOTIFICATIONS
                )
            ) {
                showExplanationForMediaFilePermission(
                    if (lLang.equals("en", ignoreCase = true)) "Permission Needed" else "منح الإذن",
                    if (lLang.equals("en", ignoreCase = true))
                        "Alerts must be granted to be able to receive notifications through the app permissions option"
                    else
                        "يجب منح صلاحية التنبيهات حتى تتمكن من استقبال الإشعارات من خلال خيار اذونات التطبيق",
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    true
                )
            } else {
                showExplanationForMediaFilePermission(
                    if (lLang.equals("en", ignoreCase = true)) "Permission Needed" else "منح الإذن",
                    if (lLang.equals("en", ignoreCase = true))
                        "Alerts must be granted to be able to receive notifications"
                    else
                        "يجب منح صلاحية التنبيهات حتى تتمكن من استقبال الإشعارات",
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    false
                )
            }
        }
    }

    private fun showExplanationForMediaFilePermission(
        title: String,
        message: String,
        permissionsArray: Array<String>,
        openSettingScreen: Boolean
    ) {
        val builder = AlertDialog.Builder(lactivity, R.style.ScreenDialogTheme)
        var currentDialog: AlertDialog = builder.create()

        val customDialog =
            LayoutInflater.from(context).inflate(R.layout.explanation_permission, null, false)
        val bindingMF = ExplanationPermissionBinding.bind(customDialog)
        bindingMF.permissionTitle.text = title
        bindingMF.permissionDetails.text = message
        bindingMF.buttonExplanationPermission.text =
            if (lLang.lowercase() == "en") "ok" else "موافق"

        bindingMF.buttonExplanationPermission.setOnClickListener {
            if (openSettingScreen) {
                currentDialog.dismiss()
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                val uri = Uri.fromParts("package", context.packageName, null)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                intent.data = uri
                context.startActivity(intent)
            } else {
                currentDialog.dismiss()
                ActivityCompat.requestPermissions(
                    lactivity, permissionsArray, myRequestCode
                )
            }
        }

        /////////////////////////
        builder.setView(customDialog)
        currentDialog = builder.create()
        currentDialog.show()
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////
    fun startDownload(
        url: String,
        name: String,
        mediaType: String,
        mediaId: String,
        mediaData: String,
        userId: String,
        profileId: String,
        itemGroupId: String,
        itemId: String,
        itemGroupOrder: String,
        itemOrder: String,
        itemGroupName: String,
        itemName: String,
        itemJson: String,
        canReturnResultToFlutter:Boolean
    ): Int {
        showDownloadStatePermission()
        if (permissionToDownload) {
            // Enabling database for resume support even after the application is killed:
            //for save in private pkg app

            val downloadInfo = DatabaseHelper(context).getDownloadInfoFromDB(
                if (mediaType == "series") itemId else mediaId,
                mediaType
            )
            val status: Status =
                PRDownloader.getStatus(downloadInfo["download_id"].toString().trim().toIntOrNull() ?: -1)

            Log.d(
                "startDownload Method",
                "this video is downloaded..."+ status +" > " +downloadInfo["download_id"]+" > "+ mediaId + " > " + mediaType + " > " + downloadInfo["status"]
            )
            if ((downloadInfo["status"] == DownloadManagerStatus.STATUS_SUCCESSFUL || status == Status.RUNNING) && downloadInfo["status"] != null) {
                Log.d("startDownload Method", "this video is downloaded...")
                if(canReturnResultToFlutter) {
                    DowplayPlugin.myResultCallback.success(
                        DatabaseHelper(context).getAllDownloadDataFromDB(userId, profileId)
                    )
                }
                return 0
            } else {
                if ((downloadInfo["status"] == DownloadManagerStatus.STATUS_RUNNING && status != Status.RUNNING)
                    || (downloadInfo["status"] == DownloadManagerStatus.STATUS_PAUSED && status != Status.PAUSED)
                    || (downloadInfo["status"] == DownloadManagerStatus.STATUS_FAILED)
                    || status == Status.FAILED
                    || status == Status.CANCELLED
                    || status == Status.UNKNOWN
                    || downloadInfo["status"] == null
                ) {
                    cancelDownload(mediaId, mediaType)
                }
                val dirPath = context.filesDir.path + "/downplay"
                val videoName = generateRandomToken(50) + ".mp4"
                val intent = Intent(context, DownloadService::class.java).apply {
                    putExtra("url", url)
                    putExtra("dir_path", dirPath)
                    putExtra("video_name", videoName)
                    putExtra("full_path", "$dirPath/$videoName")
                    putExtra("media_type", mediaType)
                    putExtra("media_id", mediaId)
                    putExtra("media_name", name)
                    putExtra("media_data", mediaData)
                    putExtra("user_id", userId)
                    putExtra("profile_id", profileId)
                    putExtra("season_id", itemGroupId)
                    putExtra("episode_id", itemId)
                    putExtra("season_order", itemGroupOrder)
                    putExtra("episode_order", itemOrder)
                    putExtra("season_name", itemGroupName)
                    putExtra("episode_name", itemName)
                    putExtra("episode_json", itemJson)
                    putExtra("can_return_result_to_flutter", canReturnResultToFlutter)
                    putExtra("lang", lLang)
                }
                context.startService(intent)
                return 1
            }
        } else {
            if(canReturnResultToFlutter) {
                DowplayPlugin.myResultCallback.success(
                    DatabaseHelper(context).getAllDownloadDataFromDB(userId, profileId)
                )
            }
            return 0
        }
    }

    fun pauseDownload(media_id: String, media_type: String) {
        val downloadData = DatabaseHelper(context).getDownloadInfoFromDB(media_id, media_type)
        val downloadId = downloadData["download_id"]
        if (downloadId.toString().trim().isNotEmpty() && downloadId != null) {
            PRDownloader.pause(downloadId.toString().toInt())
        }
    }

    fun resumeDownload(media_id: String, media_type: String) {
        /*
        Status.PAUSED: The download is currently paused.
        Status.RUNNING: The download is currently running.
        Status.QUEUED: The download is queued and waiting for its turn to start.
        Status.COMPLETE: The download has completed successfully.
        Status.CANCELED: The download has been canceled.
        Status.UNKNOWN: The status of the download is unknown or could not be determined.
        */
        val downloadData = DatabaseHelper(context).getDownloadInfoFromDB(media_id, media_type)
        if (downloadData["status"] == DownloadManagerStatus.STATUS_SUCCESSFUL) {
            return // already finished: nothing to resume, keep the file
        }
        val downloadId = downloadData["download_id"]
        if (downloadId.toString().trim().isNotEmpty() && downloadId != null) {
            PRDownloader.resume(downloadId.toString().toInt())
            ////////////
            //if video has any error....will delete video data
            val status: Status = PRDownloader.getStatus(downloadId.toString().toInt())
            if ((downloadData["status"] == DownloadManagerStatus.STATUS_FAILED)
                || status == Status.FAILED
                || status == Status.CANCELLED
                || status == Status.UNKNOWN
            ) {
                cancelDownload(media_id, media_type)
            }
            ///////////
        }
    }

    fun cancelDownload(media_id: String, media_type: String) {
        Log.d("cancelDownload","Start Delete Media...")
        val downloadData = DatabaseHelper(context).getDownloadInfoFromDB(media_id, media_type)
        val downloadId = downloadData["download_id"]
        val videoPath = downloadData["video_path"]
        if (downloadId.toString().trim().isNotEmpty() && downloadId != null) {
            PRDownloader.cancel(downloadId.toString().toInt())
            val file = File(videoPath.toString())
            if (file.exists()) {
                file.delete()
                Log.d("cancelDownload","Start Delete Media...FileISDeleted True")
            }else{
                Log.d("cancelDownload","Start Delete Media...FileISDeleted False")
            }
            DatabaseHelper(context).deleteMediaFromDB(media_id, media_type)
        }
    }

    fun getDownloadMediaInfo(user_id: String, profile_id: String, mediaId:String, mediaType:String, itemGroupId: String, itemCollection: String): List<HashMap<String, Any>> {
        return DatabaseHelper(context).getDownloadDataFromDB(user_id, profile_id,mediaId, mediaType,itemGroupId,itemCollection)
    }

    fun getAllDownloadMedia(user_id: String, profile_id: String): List<HashMap<String, Any>> {
        return DatabaseHelper(context).getAllDownloadDataFromDB(user_id, profile_id)
    }

    fun getAllItemGroups(item_collection_id: String): List<HashMap<String, Any>> {
        return DatabaseHelper(context).getAllItemGroupsDownloadDataFromDB(item_collection_id)
    }

    fun getAllItems(item_group_id: String, item_collection_id: String): List<HashMap<String, Any>> {
        return DatabaseHelper(context).getAllItemsDownloadDataFromDB(item_group_id, item_collection_id)
    }

    ////////////////////////////////////////////////////////////////

    override fun onAttachedToActivity(binding: ActivityPluginBinding) {
        lactivity = binding.activity
    }

    override fun onDetachedFromActivityForConfigChanges() {}

    override fun onReattachedToActivityForConfigChanges(binding: ActivityPluginBinding) {
        lactivity = binding.activity
    }

    override fun onDetachedFromActivity() {}
}