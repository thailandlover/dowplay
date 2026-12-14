package com.dowplay.dowplay;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.media3.common.util.UnstableApi;

import io.flutter.embedding.android.FlutterActivity;
import io.flutter.embedding.engine.plugins.FlutterPlugin;
import io.flutter.embedding.engine.plugins.activity.ActivityAware;
import io.flutter.embedding.engine.plugins.activity.ActivityPluginBinding;
import io.flutter.plugin.common.MethodCall;
import io.flutter.plugin.common.MethodChannel;
import io.flutter.plugin.common.MethodChannel.MethodCallHandler;
import io.flutter.plugin.common.MethodChannel.Result;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@UnstableApi
/** DowplayPlugin */
public class DowplayPlugin extends FlutterActivity implements FlutterPlugin, MethodCallHandler, ActivityAware {
    private static final String TAG = "DowplayPlugin";
    /// The MethodChannel that will the communication between Flutter and native Android
    ///
    /// This local reference serves to register the plugin with the Flutter Engine and unregister it
    /// when the Flutter Engine is detached from the Activity
    private MethodChannel channel;
    private Context context;
    private Activity activity;
    String userId = "";
    String profileId = "";
    String lang = "";
    static String accessToken = "";
    
    @Override
    public void onAttachedToActivity(ActivityPluginBinding binding) {
        activity = binding.getActivity();
    }

    @Override
    public void onDetachedFromActivityForConfigChanges() {

    }

    @Override
    public void onReattachedToActivityForConfigChanges(@NonNull ActivityPluginBinding binding) {
        activity = binding.getActivity();
    }

    @Override
    public void onDetachedFromActivity() {

    }

    @Override
    public void onAttachedToEngine(@NonNull FlutterPluginBinding flutterPluginBinding) {
        channel = new MethodChannel(flutterPluginBinding.getBinaryMessenger(), "dowplay");
        channel.setMethodCallHandler(this);
        context = flutterPluginBinding.getApplicationContext();
        Log.d(TAG, "onMethodCall Test: config_downloader");
    }
/////////////////////////////////

    static Result myResultCallback = null;

    ///////////////////////////////
    @Override
    public void onMethodCall(@NonNull MethodCall call, @NonNull Result result) {
        if (call.method.equals("config_downloader")) {
            Log.d(TAG, "onMethodCall: config_downloader");
            Gson gson = new Gson();
            String json = gson.toJson(call.arguments);
            HashMap<String, Object> object = gson.fromJson(json, HashMap.class);
            userId = (String) object.get("user_id");
            profileId = (String) object.get("profile_id");
            lang = (String) object.get("lang");
            accessToken = (String) object.get("access_token");
            result.success(true);
///////////////////////////////////////////////////////////////////////////////////////////
        } else if (call.method.equals("play_movie")) {
            Log.d(TAG, "onMethodCall: play_movie");
            Gson gson = new Gson();
            String json = gson.toJson(call.arguments);
            Intent intent = new Intent(context, CustomPlayerActivity.class);
            intent.putExtra("PlayMovieData", json);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            myResultCallback = result;
            context.startActivity(intent);
//////////////////////////////////////////////////////////////////////////////////////////////////
        } else if (call.method.equals("play_episode")) {
            Log.d(TAG, "onMethodCall: play_episode");
            Gson gson = new Gson();
            String json = gson.toJson(call.arguments);
            Intent intent = new Intent(context, CustomPlayerActivity.class);
            intent.putExtra("PlayEpisodeData", json);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            myResultCallback = result;
            context.startActivity(intent);
//////////////////////////////////////////////////////////////////////////////////////////////////
        } else if (call.method.equals("get_downloads_list")) {
            Log.d(TAG, "onMethodCall: get_downloads_list: " + userId + " > " + profileId + " > " + lang);
            result.success(new DownloadCoordinator(context, activity, lang).getAllDownloadMedia(userId, profileId));
//////////////////////////////////////////////////////////////////////////////////////////////////
        } else if (call.method.equals("tvshow_seasons_downloads_list")) {
            Log.d(TAG, "onMethodCall: tvshow_seasons_downloads_list");
            Gson gson = new Gson();
            String json = gson.toJson(call.arguments);
            HashMap<String, Object> object = gson.fromJson(json, HashMap.class);
            String itemCollectionId = (String) object.get("tvshow_id");

            result.success(new DownloadCoordinator(context, activity, lang).getAllItemGroups(itemCollectionId));
//////////////////////////////////////////////////////////////////////////////////////////////////
        } else if (call.method.equals("season_episodes_downloads_list")) {
            Log.d(TAG, "onMethodCall: season_episodes_downloads_list");
            Gson gson = new Gson();
            String json = gson.toJson(call.arguments);
            HashMap<String, Object> object = gson.fromJson(json, HashMap.class);
            String itemGroupId = (String) object.get("season_id");
            String itemCollectionId = (String) object.get("tvshow_id");
            result.success(new DownloadCoordinator(context, activity, lang).getAllItems(itemGroupId, itemCollectionId));
//////////////////////////////////////////////////////////////////////////////////////////////////
        } else if (call.method.equals("start_download_movie")) {
            Log.d(TAG, "onMethodCall: start_download_movie");
            Gson gson = new Gson();
            String json = gson.toJson(call.arguments);
            StandaloneItemMedia standaloneItemMedia = gson.fromJson(json, StandaloneItemMedia.class);
            myResultCallback = result;
            new DownloadCoordinator(context, activity, lang).startDownload(standaloneItemMedia.getInfo().getDownloadUrl(), standaloneItemMedia.getTitle(), standaloneItemMedia.getMediaType(),
                    standaloneItemMedia.getMediaId(), json, standaloneItemMedia.getUserId(), standaloneItemMedia.getProfileId(), "", "", "", "", "", "", "",true);

//////////////////////////////////////////////////////////////////////////////////////////////////
        } else if (call.method.equals("start_download_episode")) {
            Log.d(TAG, "onMethodCall: start_download_episode");
            Gson gson = new Gson();
            String json = gson.toJson(call.arguments);
            ItemMedia itemMedia = gson.fromJson(json, ItemMedia.class);
            String itemJsonString = gson.toJson(itemMedia.getInfo());
            myResultCallback = result;
            new DownloadCoordinator(context, activity, lang).startDownload(itemMedia.getInfo().getDownloadUrl(), itemMedia.getMediaGroup().getItemCollection().getTitle(), itemMedia.getMediaType(),
                    itemMedia.getMediaGroup().getItemsIds().getItemCollectionId(), json, itemMedia.getUserId(), itemMedia.getProfileId(),
                    itemMedia.getMediaGroup().getItemsIds().getItemGroupId(), itemMedia.getInfo().getId().toString(), itemMedia.getMediaGroup().getItemGroup().getItemGroupNumber(),
                    itemMedia.getInfo().getOrder(), itemMedia.getMediaGroup().getItemGroup().getTitle(), itemMedia.getInfo().getTitle(), itemJsonString,true);
//////////////////////////////////////////////////////////////////////////////////////////////////
        } else if (call.method.equals("pause_download")) {
            Log.d(TAG, "onMethodCall: pause_download");

            Gson gson = new Gson();
            String json = gson.toJson(call.arguments);
            HashMap<String, Object> object = gson.fromJson(json, HashMap.class);
            String mediaType = (String) object.get("mediaType");
            String mediaId = (String) object.get("mediaId");

            new DownloadCoordinator(context, activity, lang).pauseDownload(mediaId, mediaType);
            result.success(new DownloadCoordinator(context, activity, lang).getAllDownloadMedia(userId, profileId));
//////////////////////////////////////////////////////////////////////////////////////////////////
        } else if (call.method.equals("resume_download")) {
            Log.d(TAG, "onMethodCall: resume_download");

            Gson gson = new Gson();
            String json = gson.toJson(call.arguments);
            HashMap<String, Object> object = gson.fromJson(json, HashMap.class);
            String mediaType = (String) object.get("mediaType");
            String mediaId = (String) object.get("mediaId");

            new DownloadCoordinator(context, activity, lang).resumeDownload(mediaId, mediaType);
            result.success(new DownloadCoordinator(context, activity, lang).getAllDownloadMedia(userId, profileId));
//////////////////////////////////////////////////////////////////////////////////////////////////
        } else if (call.method.equals("cancel_download")) {
            Log.d(TAG, "onMethodCall: cancel_download");

            Gson gson = new Gson();
            String json = gson.toJson(call.arguments);
            HashMap<String, Object> object = gson.fromJson(json, HashMap.class);

            String mediaType = (String) object.get("mediaType");
            String mediaId = (String) object.get("mediaId");

            new DownloadCoordinator(context, activity, lang).cancelDownload(mediaId, mediaType);
            result.success(new DownloadCoordinator(context, activity, lang).getAllDownloadMedia(userId, profileId));
//////////////////////////////////////////////////////////////////////////////////////////////////
        } else if (call.method.equals("get_download_movie")) {
            Gson gson = new Gson();
            String json = gson.toJson(call.arguments);
            HashMap<String, Object> object = gson.fromJson(json, HashMap.class);
            String mediaId = (String) object.get("media_id");//movie
            result.success(new DownloadCoordinator(context, activity, lang).getDownloadMediaInfo(userId, profileId, mediaId, "movie", "", ""));
//////////////////////////////////////////////////////////////////////////////////////////////////
        } else if (call.method.equals("get_download_episode")) {
            Gson gson = new Gson();
            String json = gson.toJson(call.arguments);
            HashMap<String, Object> object = gson.fromJson(json, HashMap.class);
            String mediaId = (String) object.get("media_id");//episod
            String itemCollectionId = (String) object.get("tvshow_id");
            String itemGroupId = (String) object.get("season_id");
            result.success(new DownloadCoordinator(context, activity, lang).getDownloadMediaInfo(userId, profileId, mediaId, "series", itemGroupId, itemCollectionId));
//////////////////////////////////////////////////////////////////////////////////////////////////
        } else {
            result.notImplemented();
        }
    }

////////////////////////////////////////////////////////////////////////////////////

    @Override
    public void onDetachedFromEngine(@NonNull FlutterPluginBinding binding) {
        channel.setMethodCallHandler(null);
    }

    //////////////////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////
}
