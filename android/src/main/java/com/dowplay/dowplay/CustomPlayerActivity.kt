package com.dowplay.dowplay

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.PictureInPictureParams
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import android.os.*
import android.os.PowerManager.WakeLock
import android.provider.Settings
import android.util.Log
import android.util.Rational
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.*
import androidx.lifecycle.Lifecycle
import androidx.media3.common.*
import androidx.media3.common.util.Assertions
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DefaultDataSourceFactory
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.TrackGroupArray
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.exoplayer.trackselection.MappingTrackSelector
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.DefaultTrackNameProvider
import androidx.media3.ui.PlayerView
import com.dowplay.dowplay.databinding.ActivityCustomPlayerBinding
import com.dowplay.dowplay.databinding.SettingBinding
import com.google.gson.Gson


@UnstableApi
/**
 * A fullscreen activity to play audio or video streams.
 */

class CustomPlayerActivity() : AppCompatActivity() {

    private val viewBinding by lazy(LazyThreadSafetyMode.NONE) {
        ActivityCustomPlayerBinding.inflate(layoutInflater)
    }

    private var player: ExoPlayer? = null

    var videoMediaID = arrayOf<String>()
    var videoUris = arrayOf<String>()
    var videoTitle = arrayOf<String>()
    var videoSubTitle = arrayOf<String>()

    val standaloneItemType: String = "movie"
    val itemCollectionType: String = "series"

    lateinit var trackSelection: DefaultTrackSelector

    ///////////////////////////////////////////////////////////////////////////////////////////////
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        registerSystemBack()
        Log.d("current stats screen:", "onCreate")
        setContentView(viewBinding.root)

        initializeBinding()
    }
    private fun chunkVideoStream(): DefaultMediaSourceFactory {
        //This code for :
        // The code you provided shows a custom implementation of DataSource.Factory in Kotlin
        //for ExoPlayer in Android. The custom dataSourceFactory is used to create DataSource
        //objects that can handle HTTP requests with specific range headers. This is typically
        //used to implement adaptive streaming or loading media in chunks (e.g., for video streaming).
        val dataSourceFactory = object : DataSource.Factory {
            private var nextRangeStartBytes = 0L

            override fun createDataSource(): DataSource {
                // Create a factory to configure the HTTP data source
                val httpDataSourceFactory = DefaultHttpDataSource.Factory()
                val httpDataSource = httpDataSourceFactory.createDataSource()
                val rangeHeader = "bytes=$nextRangeStartBytes-${nextRangeStartBytes + 25 * 1024 * 1024 - 1}"
                httpDataSource.setRequestProperty("Range", rangeHeader)
                nextRangeStartBytes += 25 * 1024 * 1024
                return httpDataSource
            }
        }
        val defaultDataSourceFactory = DefaultDataSourceFactory(applicationContext, null, dataSourceFactory)
        return DefaultMediaSourceFactory(defaultDataSourceFactory)
    }

    private fun initializePlayer() {
        player = null
        /////////////////////////////

        trackSelection = DefaultTrackSelector(this).apply {
            setParameters(buildUponParameters().setMaxVideoSizeSd())
        }
        player = ExoPlayer.Builder(this)
            .setAudioAttributes(AudioAttributes.DEFAULT, false)
            .setTrackSelector(trackSelection)
            .setMediaSourceFactory(chunkVideoStream())
            .build()
            .also { exoPlayer ->
                //////////////////////

                val mediaItem = videoUris.map { MediaItem.fromUri(it) }
                /////////////////////
                exoPlayer.setMediaItems(mediaItem)
                exoPlayer.seekToDefaultPosition(startVideoPosition)


                exoPlayer.prepare()
                exoPlayer.play()
                viewBinding.playerView.keepScreenOn = true
                viewBinding.playerView.player = exoPlayer
                player?.playWhenReady = true
            }
        seekToLastWatching()
        playerEvent()
    }

    private fun seekToLastWatching() {
        try {
            if (playbackPosition == 0L) {
                if (mediaType == standaloneItemType) {
                    standaloneItemMedia?.info?.watching?.currentTime?.toLong()?.let {
                        player?.seekTo(it * 1000)
                    }
                } else if (mediaType == itemCollectionType) {
                    itemMedia?.mediaGroup?.items?.get(startVideoPosition)?.watching?.currentTime?.toLong()
                        ?.let {
                            player?.seekTo(it * 1000)
                        }
                }
            } else {
                player?.seekTo(playbackPosition)
            }
        }catch (e:Exception){
            Toast.makeText(
                this,
                if (currentLanguage == "en") "There is no content to display" else "لا يوجد محتوى للعرض",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    var playerHasError = false
    private fun playerEvent() {
        player?.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(@Player.State state: Int) {
                when (state) {
                    Player.STATE_READY -> {
                        // The player is able to immediately play from its current position. The player will be playing if getPlayWhenReady() is true, and paused otherwise.
                        viewBinding.progressLoadingVideo.visibility = View.GONE
                        viewBinding.errorContent.visibility = View.GONE
                        playerHasError = false
                        viewBinding.playPauseButton.setImageResource(R.drawable.pause_icon)
                        isReadyPlayer = true
                        callAddWatchedMediaDataToTheList()
                        exoplayerIsNotRun = false
                    }
                    Player.STATE_BUFFERING -> {
                        // The player is not able to immediately play the media, but is doing work toward being able to do so. This state typically occurs when the player needs to buffer more data before playback can start.
                        if (playerHasError) {
                            viewBinding.progressLoadingVideo.visibility = View.GONE
                            viewBinding.errorContent.visibility = View.VISIBLE
                        } else {
                            viewBinding.progressLoadingVideo.visibility = View.VISIBLE
                        }
                        viewBinding.playPauseButton.setImageResource(R.drawable.play_icon)
                    }
                    Player.STATE_IDLE -> {
                        // The player is idle, meaning it holds only limited resources.The player must be prepared before it will play the media.
                        viewBinding.playPauseButton.setImageResource(R.drawable.play_icon)
                        player?.prepare()
                        player?.play()
                    }
                    Player.STATE_ENDED -> {
                        // The player has finished playing the media.
                        viewBinding.playPauseButton.setImageResource(R.drawable.play_icon)
                    }
                    else -> {
                        // Other things
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                // Handle the player error here
                playerHasError = true
                viewBinding.errorContent.visibility = View.VISIBLE
                viewBinding.progressLoadingVideo.visibility = View.GONE
                if (error.errorCode == PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND) {
                    player?.stop()
                    player = null
                    viewBinding.errorText.text =
                        if (currentLanguage == "en") "Something is wrong" else "هناك خطأ ما"
                } else if (error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED
                    || error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT
                ) {
                    viewBinding.errorText.text =
                        if (currentLanguage == "en") "Check your internet connection" else "قم بفحص اتصال الانترنت"
                } else if (error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS
                ) {
                    player?.stop()
                    player = null
                    viewBinding.errorText.text =
                        if (currentLanguage == "en") "URL error" else "خطأ في عنوان URL"
                }
                Log.d("Player Error", "${error.errorCode}")
                Log.d("Player Error", "${error.errorCodeName}")
                Log.d("Player Error", "${error.message}")
                Log.d("Player Error", "Url Media not valid or has other error....")
            }
        })
    }

    ////////////////////////////////////////////////////////////////////////
    fun lastMediaWatchingData(
        id: Int,
        typeMedia: String,
        duration: Double,
        currentTime: Double
    ): HashMap<String, Any> {
        val result = HashMap<String, Any>()
        result["id"] = id
        result["type"] = typeMedia
        result["duration"] = duration
        result["currentTime"] = currentTime

        return result
    }

    fun callAddWatchedMediaDataToTheList() {
        if (isReadyPlayer) {
            addWatchedMediaDataToTheList(
                videoMediaID[startVideoPosition].toIntOrNull() ?: 0,
                mediaType,
                player?.duration?.div(1000)?.toDouble() ?: 0.0,
                (player?.currentPosition?.div(1000))?.toDouble() ?: 0.0,
            )
        }
    }

    private var watchedMediaDataArray: List<HashMap<String, Any>> = listOf()
    fun addWatchedMediaDataToTheList(
        idL: Int,
        typeMedia: String,
        durationL: Double,
        currentTimeL: Double
    ) {
        val isIdNotFound = watchedMediaDataArray.none { it["id"] == idL }

        if (isIdNotFound) {
            val result = lastMediaWatchingData(idL, typeMedia, durationL, currentTimeL)
            watchedMediaDataArray += result
        } else {
            for (map in watchedMediaDataArray) {
                if (map["id"] == idL) {
                    map["duration"] = durationL
                    map["currentTime"] = currentTimeL
                }
            }
        }
    }

    fun returnDataAfterClosePlayer() {
        if (DowplayPlugin.myResultCallback != null) {
            DowplayPlugin.myResultCallback.success(watchedMediaDataArray)
            DowplayPlugin.myResultCallback = null
        }
    }

    ////////////////////////////////////////////////////////////////////////////////
    @SuppressLint("NewApi")
    private fun initializeBinding() {

        /////////////////////////////////////////
        viewBinding.backButton.setOnClickListener {
            vibratePhone()
            addToWatchingListAPI()
            returnDataAfterClosePlayer()
            finishAndRemoveTask()
        }
        viewBinding.fullScreenScale.setOnClickListener {
            vibratePhone()
            fullScreenScale()
        }
        viewBinding.playPauseButton.setOnClickListener {
            vibratePhone()
            if (player != null) {
                if (player?.isPlaying == true) {
                    pauseVideo()
                } else {
                    playVideo()
                }
            }
        }
        viewBinding.goNext10SecondButton.setOnClickListener {
            vibratePhone()
            goForward10Seconds()
        }
        viewBinding.goBack10SecondButton.setOnClickListener {
            vibratePhone()
            backOff10Seconds()
        }
        viewBinding.nextButton.setOnClickListener {
            vibratePhone()
            next()
        }
        viewBinding.previousButton.setOnClickListener {
            vibratePhone()
            previous()
        }
        viewBinding.settingButton.setOnClickListener {
            vibratePhone()
            if (player != null) {
                settingScreen()
            }
        }
        viewBinding.playerSettingText.setOnClickListener {
            vibratePhone()
            if (player != null) {
                settingScreen()
            }
        }
        viewBinding.downloadButton.setOnClickListener {
            vibratePhone()
            download()
        }
        viewBinding.pictureOnPictureButton.setOnClickListener {
            vibratePhone()
            if (isPiPSupported(this@CustomPlayerActivity)) {
                showVideoAsPictureOnPicture()
            } else {
                Toast.makeText(
                    this,
                    if (currentLanguage == "en") "Picture-in-Picture mode not supported" else "جهازك لا يدعم خاصية PIP",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun vibratePhone() {
        val vibrator = this.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= 26) {
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            vibrator.vibrate(50)
        }
    }

    var enableFullScreen: Boolean = true
    private fun fullScreenScale() {
        if (enableFullScreen) {
            viewBinding.playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FILL
            player?.videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT
            enableFullScreen = false
        } else {
            viewBinding.playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
            player?.videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT
            enableFullScreen = true
        }
    }

    private fun playVideo() {
        viewBinding.playPauseButton.setImageResource(R.drawable.pause_icon)
        player?.play()
    }

    private fun pauseVideo() {
        viewBinding.playPauseButton.setImageResource(R.drawable.play_icon)
        player?.pause()
    }

    private fun goForward10Seconds() {
        val currentPosition = player?.currentPosition
        if (currentPosition != null) {
            player?.seekTo(currentPosition + 10000)
        }
    }

    private fun backOff10Seconds() {
        val currentPosition = player?.currentPosition
        if (currentPosition != null) {
            player?.seekTo(currentPosition - 10000)
        }
    }


    private fun previous() {
        if (startVideoPosition > 0) {
            addToWatchingListAPI()
            startVideoPosition = (startVideoPosition - 1 + videoUris.size) % videoUris.size
            setGreenColorForDownloadButtonIfIsDownloaded(mediaType)
            viewBinding.videoSubTitle.text = videoSubTitle[startVideoPosition]
            playbackPosition = 0L
            //////////////////////////
            //For chunk video stream
            viewBinding.progressLoadingVideo.visibility = View.VISIBLE
            player?.let { exoPlayer ->
                exoPlayer.release()
            }
            initializePlayer()
            //////////////////////////
            seekToLastWatching()
        } else {
            Toast.makeText(
                this,
                if (currentLanguage == "en") "There are no previous videos" else "لا يوجد فيديو سابق",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun next() {
        if (videoUris.size - 1 > startVideoPosition) {
            addToWatchingListAPI()
            startVideoPosition = (startVideoPosition + 1) % videoUris.size
            setGreenColorForDownloadButtonIfIsDownloaded(mediaType)
            viewBinding.videoSubTitle.text = videoSubTitle[startVideoPosition]
            playbackPosition = 0L
            ////////////////////////
            //For chunk video stream
            viewBinding.progressLoadingVideo.visibility = View.VISIBLE
            player?.let { exoPlayer ->
                exoPlayer.release()
            }
            initializePlayer()
            ////////////////////////
            seekToLastWatching()
        } else {
            Toast.makeText(
                this,
                if (currentLanguage == "en") "There are no next videos" else "لا يوجد فيديو تالي",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    var radioButtonAudioSelected = 0;
    var radioButtonSubtitleSelected = 0;
    var radioButtonPlayBackSpeedSelected = 1;
    private fun settingScreen() {
        pauseVideo()

        val customDialog =
            LayoutInflater.from(this).inflate(R.layout.setting, viewBinding.root, false)
        val bindingMF = SettingBinding.bind(customDialog)
        bindingMF.audioRadioGroup.visibility = View.GONE
        bindingMF.subtitleRadioGroup.visibility = View.GONE
        bindingMF.englishAudioRadioButton.visibility = View.GONE
        bindingMF.arabicAudioRadioButton.visibility = View.GONE
        bindingMF.viewAudio.visibility = View.GONE
        bindingMF.englishSubtitleRadioButton.visibility = View.GONE
        bindingMF.arabicSubtitleRadioButton.visibility = View.GONE
        bindingMF.offSubtitleRadioButton.visibility = View.GONE
        bindingMF.audioTitle.visibility = View.GONE
        bindingMF.subtitleTitle.visibility = View.GONE
        bindingMF.viewSubtitle.visibility = View.GONE
        bindingMF.noSettingsForVideoTitle.visibility = View.GONE
        (bindingMF.audioRadioGroup.getChildAt(radioButtonAudioSelected) as RadioButton).isChecked =
            true
        (bindingMF.subtitleRadioGroup.getChildAt(radioButtonSubtitleSelected) as RadioButton).isChecked =
            true
        (bindingMF.playbackSpeedRadioGroup.getChildAt(radioButtonPlayBackSpeedSelected) as RadioButton).isChecked =
            true
        setPlayerLanguage(currentLanguage, bindingMF)

        ////////////////////////////////////////////////////////////////////////////////////////////
        try {
            var mappedTrackInfo: MappingTrackSelector.MappedTrackInfo =
                Assertions.checkNotNull(trackSelection.currentMappedTrackInfo);
            for (rendererIndex in 0 until mappedTrackInfo.rendererCount) {
                var trackGroupArray = mappedTrackInfo.getTrackGroups(rendererIndex)
                onTracksChanged(trackGroupArray, trackSelection, bindingMF, rendererIndex)

            }


            var builder: DefaultTrackSelector.Parameters.Builder =
                trackSelection.buildUponParameters()
            bindingMF.audioRadioGroup.setOnCheckedChangeListener { _, checkedId ->
                if (checkedId == bindingMF.englishAudioRadioButton.id) {
                    builder.setMaxVideoSizeSd()
                        .setPreferredAudioLanguage("en")
                    trackSelection.setParameters(builder)
                    radioButtonAudioSelected = 0
                    (bindingMF.audioRadioGroup.getChildAt(radioButtonAudioSelected) as RadioButton).isChecked =
                        true
                } else if (checkedId == bindingMF.arabicAudioRadioButton.id) {
                    builder.setMaxVideoSizeSd()
                        .setPreferredAudioLanguage("ar")
                    trackSelection.setParameters(builder)
                    radioButtonAudioSelected = 1
                    (bindingMF.audioRadioGroup.getChildAt(radioButtonAudioSelected) as RadioButton).isChecked =
                        true
                }
            }
            bindingMF.subtitleRadioGroup.setOnCheckedChangeListener { _, checkedId ->
                if (checkedId == bindingMF.englishSubtitleRadioButton.id) {
                    builder.setMaxVideoSizeSd()
                        .setPreferredTextLanguage("en")
                    trackSelection.setParameters(builder)
                    radioButtonSubtitleSelected = 0
                    (bindingMF.subtitleRadioGroup.getChildAt(radioButtonSubtitleSelected) as RadioButton).isChecked =
                        true
                } else if (checkedId == bindingMF.arabicSubtitleRadioButton.id) {
                    builder.setMaxVideoSizeSd()
                        .setPreferredTextLanguage("ar")
                    trackSelection.setParameters(builder)
                    radioButtonSubtitleSelected = 1
                    (bindingMF.subtitleRadioGroup.getChildAt(radioButtonSubtitleSelected) as RadioButton).isChecked =
                        true
                } else if (checkedId == bindingMF.offSubtitleRadioButton.id) {
                    builder.setMaxVideoSizeSd()
                        .setPreferredTextLanguage(null)
                    trackSelection.setParameters(builder)
                    radioButtonSubtitleSelected = 2
                    (bindingMF.subtitleRadioGroup.getChildAt(radioButtonSubtitleSelected) as RadioButton).isChecked =
                        true
                }
            }
            //////////////////////////////////////////////
            bindingMF.playbackSpeedRadioGroup.setOnCheckedChangeListener { _, checkedId ->
                if (checkedId == bindingMF.playbackSpeedX05RadioButton.id) {
                    player?.setPlaybackSpeed(0.5f)
                    radioButtonPlayBackSpeedSelected = 0
                    (bindingMF.playbackSpeedRadioGroup.getChildAt(radioButtonPlayBackSpeedSelected) as RadioButton).isChecked =
                        true
                } else if (checkedId == bindingMF.playbackSpeedX10RadioButton.id) {
                    player?.setPlaybackSpeed(1.0f)
                    radioButtonPlayBackSpeedSelected = 1
                    (bindingMF.playbackSpeedRadioGroup.getChildAt(radioButtonPlayBackSpeedSelected) as RadioButton).isChecked =
                        true
                } else if (checkedId == bindingMF.playbackSpeedX125RadioButton.id) {
                    player?.setPlaybackSpeed(1.25f)
                    radioButtonPlayBackSpeedSelected = 2
                    (bindingMF.playbackSpeedRadioGroup.getChildAt(radioButtonPlayBackSpeedSelected) as RadioButton).isChecked =
                        true
                }else if (checkedId == bindingMF.playbackSpeedX15RadioButton.id) {
                    player?.setPlaybackSpeed(1.5f)
                    radioButtonPlayBackSpeedSelected = 3
                    (bindingMF.playbackSpeedRadioGroup.getChildAt(radioButtonPlayBackSpeedSelected) as RadioButton).isChecked =
                        true
                }else if (checkedId == bindingMF.playbackSpeedX20RadioButton.id) {
                    player?.setPlaybackSpeed(2.0f)
                    radioButtonPlayBackSpeedSelected = 4
                    (bindingMF.playbackSpeedRadioGroup.getChildAt(radioButtonPlayBackSpeedSelected) as RadioButton).isChecked =
                        true
                }
            }
            //////////////////////////////////////////////
            val builderDialog = AlertDialog.Builder(this@CustomPlayerActivity, R.style.FullScreenDialogTheme)
            builderDialog.setView(customDialog)
            val alertDialog = builderDialog.create()
            alertDialog.show()
            //////////////////////////////////////////////
            bindingMF.closeSettingButton.setOnClickListener {
                playVideo()
                alertDialog.cancel()
            }
            //////////////////////////////////////////////
        } catch (e: Exception) {
            println("A7a ${e.toString()}")
            Toast.makeText(
                this,
                if (currentLanguage == "en") "Please wait..." else "يرجى الانتظار...",
                Toast.LENGTH_LONG
            ).show()
        }

    }

    private fun onTracksChanged(
        trackGroups: TrackGroupArray,
        trackSelection: DefaultTrackSelector,
        bindingMF: SettingBinding,
        rendererIndex: Int
    ) {
        val mappedTrackInfo: MappingTrackSelector.MappedTrackInfo? =
            trackSelection.currentMappedTrackInfo
        if (mappedTrackInfo != null) {
            if (mappedTrackInfo.getTypeSupport(C.TRACK_TYPE_VIDEO)
                == MappingTrackSelector.MappedTrackInfo.RENDERER_SUPPORT_UNSUPPORTED_TRACKS
            ) {
                Log.d("TAG", "Not Supported Video Track")
            }
        }
        if (mappedTrackInfo != null) {
            if (mappedTrackInfo.getTypeSupport(C.TRACK_TYPE_AUDIO)
                == MappingTrackSelector.MappedTrackInfo.RENDERER_SUPPORT_UNSUPPORTED_TRACKS
            ) {
                Log.d("TAG", "Not Supported Audio Track")
            }
        }

        if (!trackGroups.isEmpty) {

            for (arrayIndex in 0 until trackGroups.length) {
                for (groupIndex in 0 until trackGroups[arrayIndex].length) {

                    //////
                    var trackName = DefaultTrackNameProvider(resources).getTrackName(
                        trackGroups.get(arrayIndex).getFormat(groupIndex)
                    )
                    var isTrackSupported = mappedTrackInfo?.getTrackSupport(
                        rendererIndex,
                        arrayIndex,
                        groupIndex
                    ) == C.FORMAT_HANDLED
                    /////
                    val sampleMimeType =
                        trackGroups[arrayIndex].getFormat(groupIndex).sampleMimeType
                    if (sampleMimeType != null && sampleMimeType.contains("audio")) {
                        //video contains audio
                        Log.d("TAG Test HAS AUDIO", sampleMimeType)
                        Log.d("TAG Test HAS AUDIO", "HAS AUDIO")
                        bindingMF.audioRadioGroup.visibility = View.VISIBLE
                        if (trackName.lowercase().contains("English".lowercase())) {
                            bindingMF.audioTitle.visibility = View.VISIBLE
                            bindingMF.englishAudioRadioButton.visibility = View.VISIBLE
                            bindingMF.viewAudio.visibility = View.VISIBLE
                        }
                        if (trackName.lowercase().contains("Arabic".lowercase())) {
                            bindingMF.audioTitle.visibility = View.VISIBLE
                            bindingMF.arabicAudioRadioButton.visibility = View.VISIBLE
                            bindingMF.viewAudio.visibility = View.VISIBLE
                        }
                    }
                    if (sampleMimeType != null && sampleMimeType.contains("x-quicktime-tx3g")) {
                        Log.d("TAG", "HAS Subtitle $sampleMimeType")
                        bindingMF.subtitleRadioGroup.visibility = View.VISIBLE
                        if (trackName.lowercase().contains("English".lowercase())) {
                            bindingMF.subtitleTitle.visibility = View.VISIBLE
                            bindingMF.offSubtitleRadioButton.visibility = View.VISIBLE
                            bindingMF.englishSubtitleRadioButton.visibility = View.VISIBLE
                            bindingMF.viewSubtitle.visibility = View.VISIBLE
                        }
                        if (trackName.lowercase().contains("Arabic".lowercase())) {
                            bindingMF.subtitleTitle.visibility = View.VISIBLE
                            bindingMF.offSubtitleRadioButton.visibility = View.VISIBLE
                            bindingMF.arabicSubtitleRadioButton.visibility = View.VISIBLE
                            bindingMF.viewSubtitle.visibility = View.VISIBLE
                        }
                    }
                }
            }
            ///////////////////////////////////////////////////////////////////////////////////////
        }
    }

    private fun setPlayerLanguage(lang: String, bindingMF: SettingBinding?) {
        if (lang.contains("ar")) {
            viewBinding.playerSettingText.text = "الإعدادات"
            if (bindingMF != null) {
                bindingMF.audioTitle.text = "الصوت"
                bindingMF.subtitleTitle.text = "الترجمة"
                bindingMF.offSubtitleRadioButton.text = "ايقاف"
                bindingMF.noSettingsForVideoTitle.text = "لا يوجد اعدادات لهذا الفيديو"
                bindingMF.playBackSpeed.text = "سرعة التشغيل"
            }
        } else {
            viewBinding.playerSettingText.text = "Setting"
            if (bindingMF != null) {
                bindingMF.audioTitle.text = "Audio"
                bindingMF.subtitleTitle.text = "Subtitle"
                bindingMF.offSubtitleRadioButton.text = "Off"
                bindingMF.noSettingsForVideoTitle.text = "No settings for this video"
                bindingMF.playBackSpeed.text = "Playback speed"
            }
        }
    }

    private fun download() {
        var result = 0
        if (mediaType == standaloneItemType) {
            result = DownloadCoordinator(applicationContext, this@CustomPlayerActivity, currentLanguage).startDownload(
                standaloneItemMedia?.info?.downloadUrl.toString(),
                standaloneItemMedia?.title.toString(),
                standaloneItemMedia?.mediaType.toString(),
                standaloneItemMedia?.mediaId.toString(),
                jsonPlayStandaloneItemData ?: "",
                standaloneItemMedia?.userId.toString(),
                standaloneItemMedia?.profileId.toString(),
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                false
            )
        } else {

            val gson = Gson()
            val itemJson =
                gson.toJson(itemMedia?.mediaGroup?.items?.get(startVideoPosition))

            result = DownloadCoordinator(applicationContext, this@CustomPlayerActivity, currentLanguage).startDownload(
                itemMedia?.mediaGroup?.items?.get(startVideoPosition)?.downloadUrl.toString(),
                itemMedia?.mediaGroup?.itemCollection?.title ?: "",
                itemMedia?.mediaType ?: "",
                itemMedia?.mediaGroup?.itemsIds?.itemCollectionId ?: "",
                jsonPlayItemData ?: "",
                itemMedia?.userId ?: "",
                itemMedia?.profileId ?: "",
                itemMedia?.mediaGroup?.itemsIds?.itemGroupId ?: "",
                itemMedia?.mediaGroup?.items?.get(startVideoPosition)?.id.toString(),
                itemMedia?.mediaGroup?.itemGroup?.itemGroupNumber ?: "",
                itemMedia?.mediaGroup?.items?.get(startVideoPosition)?.order.toString(),
                itemMedia?.mediaGroup?.itemGroup?.title ?: "",
                itemMedia?.mediaGroup?.items?.get(startVideoPosition)?.title.toString(),
                itemJson ?: "",
                false
            )
        }
        if (result == 1) {
            viewBinding.downloadButton.setColorFilter(
                ContextCompat.getColor(
                    applicationContext,
                    R.color.blue_download
                )
            );
            Toast.makeText(
                this,
                if (currentLanguage == "en") "Start downloading..." else "جاري التحميل...",
                Toast.LENGTH_LONG
            ).show()
        } else {
            Toast.makeText(
                this,
                if (currentLanguage == "en") "Video was downloaded" else "تم تحميل الفيديو",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    ////////////////////////
    private fun isPiPSupported(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
        } else {
            false
        }
    }

    // Check if picture-in-picture settings are enabled
    fun isPiPSettingsEnabled(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Settings.canDrawOverlays(context)
        } else {
            true
        }
    }

    ////////////////////////
    @RequiresApi(Build.VERSION_CODES.N)
    private fun showVideoAsPictureOnPicture() {
        val supportsPiP = isPiPSupported(this@CustomPlayerActivity)
        val isSettingsEnabled = isPiPSettingsEnabled(this@CustomPlayerActivity)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (supportsPiP) {
                val aspectRatio =
                    Rational(viewBinding.playerView.width, viewBinding.playerView.height)
                val params = PictureInPictureParams.Builder()
                    .setAspectRatio(aspectRatio)
                    .build()
                enterPictureInPictureMode(params)
            } else {
            }
            viewBinding.topController.visibility = View.GONE
            viewBinding.bottomController.visibility = View.GONE
            viewBinding.playerView.hideController()
        }
    }

    //////////////////////////////////////////////////////////////////

    private var standaloneItemMedia: StandaloneItemMedia? = null
    private var itemMedia: ItemMedia? = null
    private var mediaType: String = ""
    private var startVideoPosition: Int = 0
    private var currentLanguage: String = "en"
    private var jsonPlayStandaloneItemData: String? = null
    private var jsonPlayItemData: String? = null
    private var isReadyPlayer = false
    private fun initToGetDataFromIntentAndTypeMedia() {
        try{
        jsonPlayStandaloneItemData = intent.getStringExtra("PlayMovieData")
        jsonPlayItemData = intent.getStringExtra("PlayEpisodeData")
        if (jsonPlayStandaloneItemData != null) {

            ////////////////////////////////////////////
            ///////////////////////////////////////////
            standaloneItemMedia = Gson().fromJson(jsonPlayStandaloneItemData, StandaloneItemMedia::class.java)


            ////////////////////////////////////////////

            mediaType = standaloneItemMedia?.mediaType ?: standaloneItemType
            currentLanguage = standaloneItemMedia?.lang ?: "en"
            setPlayerLanguage(currentLanguage, null)

            videoMediaID = arrayOf(standaloneItemMedia?.mediaId.toString())
            videoUris = arrayOf(standaloneItemMedia?.url.toString())
            videoTitle = arrayOf(standaloneItemMedia?.title.toString())
            viewBinding.videoTitle.text = videoTitle[0]
            videoSubTitle += ("")
            ////////////////////////
            setGreenColorForDownloadButtonIfIsDownloaded(mediaType)
        } else if (jsonPlayItemData != null) {
            itemMedia = Gson().fromJson(jsonPlayItemData, ItemMedia::class.java)
            mediaType = itemMedia?.mediaType ?: itemCollectionType
            currentLanguage = itemMedia?.lang ?: "en"
            setPlayerLanguage(currentLanguage, null)


            viewBinding.videoTitle.text = itemMedia?.mediaGroup?.itemCollection?.title.toString()

            for ((index, item) in itemMedia?.mediaGroup?.items?.withIndex()!!) {
                videoMediaID += arrayOf(item?.id.toString())
                videoUris += (item?.mediaUrl.toString())
                videoSubTitle += (item?.title.toString())
            }
            val index =
                itemMedia?.mediaGroup?.items?.indexOfFirst { info -> info?.id == itemMedia?.info?.id }
            startVideoPosition = index ?: 0
            if (0 > startVideoPosition) {
                startVideoPosition = 0
            }
            //////
            viewBinding.videoTitle.text = itemMedia?.mediaGroup?.itemCollection?.title.toString()
            viewBinding.videoSubTitle.text = videoSubTitle[startVideoPosition]
            /////
            setGreenColorForDownloadButtonIfIsDownloaded(mediaType)
        } else {
            isReadyPlayer = false
            Toast.makeText(
                this,
                if (currentLanguage == "en") "There is no content to display" else "لا يوجد محتوى للعرض",
                Toast.LENGTH_LONG
            ).show()
        }

        ///////
        ////////////////////////////////////////////////////////////////////////////////////////////
        //hide download icon if download url is empty...
        if (mediaType == standaloneItemType) {
            viewBinding.downloadButton.visibility =
                if (standaloneItemMedia?.info?.downloadUrl.toString().trim()
                        .isEmpty() || standaloneItemMedia?.info?.downloadUrl == null ||
                    standaloneItemMedia?.isDownloadEnabled == null ||
                    standaloneItemMedia?.isDownloadEnabled == false
                ) View.GONE else View.VISIBLE;
        } else {
            viewBinding.downloadButton.visibility =
                if (itemMedia?.mediaGroup?.items?.get(startVideoPosition)?.downloadUrl.toString()
                        .trim()
                        .isEmpty()
                    || itemMedia?.mediaGroup?.items?.get(startVideoPosition)?.downloadUrl == null ||
                    itemMedia?.isDownloadEnabled == null ||
                    itemMedia?.isDownloadEnabled == false
                ) View.GONE else View.VISIBLE;
        }
        ////////////////////////////////////////////////////////////////////////////////////////////
        ///////
        }catch (e:Exception){
            isReadyPlayer = false
            Toast.makeText(
                this,
                if (currentLanguage == "en") "There is no content to display" else "لا يوجد محتوى للعرض",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun setGreenColorForDownloadButtonIfIsDownloaded(mediaType: String) {
        var downloadInfo = HashMap<String, Any>()
        if (mediaType == itemCollectionType) {
            downloadInfo = DatabaseHelper(applicationContext).getDownloadInfoFromDB(
                itemMedia?.mediaGroup?.items?.get(startVideoPosition)?.id.toString(),
                mediaType
            )
        } else {
            downloadInfo = DatabaseHelper(applicationContext).getDownloadInfoFromDB(
                standaloneItemMedia?.mediaId.toString(),
                mediaType
            )
        }
        //////////
        if (downloadInfo["status"] == DownloadManagerStatus.STATUS_SUCCESSFUL && downloadInfo["status"] != null) {
            if (downloadInfo["video_path"].toString() != "" && downloadInfo["video_path"] != null) {
                videoUris[startVideoPosition] = downloadInfo["video_path"].toString()
                viewBinding.downloadButton.setColorFilter(
                    ContextCompat.getColor(
                        applicationContext,
                        R.color.green_download
                    )
                );
                ///////
                //refresh player for new urls links
                val mediaItem = videoUris.map { MediaItem.fromUri(it) }
                player?.setMediaItems(mediaItem)
                ///////
            }
        } else if (downloadInfo["status"] == DownloadManagerStatus.STATUS_RUNNING && downloadInfo["status"] != null) {
            viewBinding.downloadButton.setColorFilter(
                ContextCompat.getColor(
                    applicationContext,
                    R.color.blue_download
                )
            );
        } else if (downloadInfo["status"] == DownloadManagerStatus.STATUS_FAILED && downloadInfo["status"] != null) {
            viewBinding.downloadButton.setColorFilter(
                ContextCompat.getColor(
                    applicationContext,
                    R.color.red_download
                )
            );
        } else {
            viewBinding.downloadButton.setColorFilter(Color.parseColor("#ffffff"));
        }
    }


    @SuppressLint("InlinedApi", "ClickableViewAccessibility")
    private fun hideSystemUi() {

        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, viewBinding.playerView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        val exoPositionView = viewBinding.playerView.findViewById<TextView>(R.id.exo_position)
        val exoDurationView = viewBinding.playerView.findViewById<TextView>(androidx.media3.ui.R.id.exo_duration)
        val exoContentTimeBar =
            viewBinding.playerView.findViewById<LinearLayout>(R.id.exo_content_time_bar)
        viewBinding.playerView.showController()
        viewBinding.playerView.setControllerVisibilityListener(PlayerView.ControllerVisibilityListener {
            if (viewBinding.playerView.isControllerFullyVisible) {
                viewBinding.topController.visibility = View.VISIBLE
                viewBinding.bottomController.visibility = View.VISIBLE
                exoPositionView.visibility = View.VISIBLE
                exoDurationView.visibility = View.VISIBLE
                exoContentTimeBar.visibility = View.VISIBLE
            } else {
                viewBinding.topController.visibility = View.GONE
                viewBinding.bottomController.visibility = View.GONE
                exoPositionView.visibility = View.GONE
                exoDurationView.visibility = View.GONE
                exoContentTimeBar.visibility = View.GONE
            }
            callAddWatchedMediaDataToTheList()
        })
    }

    private fun addToWatchingListAPI() {
        if (player != null && (player?.currentPosition ?: 0) > 0 && (player?.duration
                ?: 0) > 0
        ) {
            if (mediaType == standaloneItemType) {
                //movie
                WatchTimeReporter().createRequestForAddWatching(
                    standaloneItemMedia?.apiBaseUrl.toString(),
                    standaloneItemMedia?.profileId.toString(),
                    standaloneItemType,
                    standaloneItemMedia?.mediaId.toString(),
                    player?.duration?.div(1000).toString(),
                    (player?.currentPosition?.div(1000)).toString(),
                    DowplayPlugin.accessToken,
                    currentLanguage
                )
            } else if (mediaType == itemCollectionType) {
                //episode
                WatchTimeReporter().createRequestForAddWatching(
                    itemMedia?.apiBaseUrl.toString(),
                    itemMedia?.profileId.toString(),
                    "episode",
                    itemMedia?.mediaGroup?.items?.get(startVideoPosition)?.id.toString(),
                    player?.duration?.div(1000).toString(),
                    (player?.currentPosition?.div(1000)).toString(),
                    DowplayPlugin.accessToken,
                    currentLanguage
                )
            }
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        }
        if (lifecycle.currentState == Lifecycle.State.CREATED) {
            //user clicked on close button of PiP window
            vibratePhone()
            addToWatchingListAPI()
            returnDataAfterClosePlayer()
            finishAndRemoveTask()
        } else if (lifecycle.currentState == Lifecycle.State.STARTED) {
            if (isInPictureInPictureMode) {
                // user clicked on minimize button
                addToWatchingListAPI()
            } else {
                // user clicked on maximize button of PiP window
            }
        }
    }

    public override fun onStart() {
        super.onStart()
        if (exoplayerIsNotRun) {
            initToGetDataFromIntentAndTypeMedia()
        }
        if (Util.SDK_INT > 23) {
            initializePlayer()
        }
    }

    public override fun onResume() {
        super.onResume()
        hideSystemUi()
        if ((Util.SDK_INT <= 23)) {
            initializePlayer()
        }
    }

    @RequiresApi(Build.VERSION_CODES.N)
    public override fun onPause() {
        super.onPause()
        showVideoAsPictureOnPicture()
        if (Util.SDK_INT <= 23) {
            releasePlayer()
        }
    }

    @RequiresApi(Build.VERSION_CODES.N)
    public override fun onStop() {
        super.onStop()
        addToWatchingListAPI()
        if (Util.SDK_INT > 23) {
            releasePlayer()
        }
    }

    public override fun onDestroy() {
        super.onDestroy()
        addToWatchingListAPI()
    }

    // System back runs the on-screen back arrow, so the play result reaches Flutter. A dispatcher
    // callback, unlike onBackPressed, is also called where predictive back is on (Android 16+).
    private fun registerSystemBack() = onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
        override fun handleOnBackPressed() { Log.d("current stats screen:", "onBackPressed"); viewBinding.backButton.performClick() }
    })


    private var playWhenReady = true
    private var playbackPosition = 0L
    private var exoplayerIsNotRun = true
    private fun releasePlayer() {
        player?.let { exoPlayer ->
            playbackPosition = exoPlayer.currentPosition
            startVideoPosition = exoPlayer.currentMediaItemIndex
            playWhenReady = exoPlayer.playWhenReady
            exoPlayer.release()
        }
        player = null
    }

////////////////////////////////////////////////////////////////////////////////////////////////////

}