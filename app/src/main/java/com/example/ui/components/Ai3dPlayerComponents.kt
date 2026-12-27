package com.example.ui.components

import android.content.Context
import android.graphics.Canvas
import android.media.AudioAttributes as AndroidAudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.net.Uri
import android.util.Log
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.ai3d.Ai3dConceptKnowledge
import com.example.ai3d.Ai3dCoursePreferences
import com.example.ai3d.Ai3dVideoExporter
import com.example.ai3d.ConceptHotspot
import com.example.ai3d.GujaratiTtsController
import com.example.ai3d.Stage3DRenderer
import com.example.ai3d.StorybookExplainerRenderer
import com.example.data.model.Ai3dLessonPlan
import com.example.data.model.Lesson3DScene
import com.example.data.model.TeacherGender
import com.example.data.model.VideoVisualStyle
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import kotlin.math.min

/**
 * Reliable streaming AudioTrack BGM loop (MODE_STREAM) that works across all Android API levels
 * and emulators without MODE_STATIC buffer size limits or silent setLoopPoints failures.
 */
private class CinemaBgmLoopPlayer {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var streamJob: Job? = null
    private var track: AudioTrack? = null
    private var createdUpbeat: Boolean? = null

    @Volatile
    private var targetGain: Float = 0.85f

    @Volatile
    private var shouldPlayFlag: Boolean = false

    fun updateState(
        shouldPlay: Boolean,
        duckForSpeech: Boolean,
        upbeat: Boolean = false,
        bgmVolume: Float = 0.35f
    ) {
        shouldPlayFlag = shouldPlay
        val clampedVol = bgmVolume.coerceIn(0f, 1f)
        targetGain = if (duckForSpeech) clampedVol * 0.38f else clampedVol

        if (!shouldPlay || clampedVol <= 0.005f) {
            pause()
            return
        }
        if (createdUpbeat != null && createdUpbeat != upbeat) {
            stopStreamOnly()
        }
        try {
            track?.setVolume(targetGain)
        } catch (_: Exception) {
        }
        if (streamJob?.isActive != true) {
            startStreamLoop(upbeat)
        } else {
            try {
                if (track?.playState != AudioTrack.PLAYSTATE_PLAYING) {
                    track?.play()
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun startStreamLoop(upbeat: Boolean) {
        createdUpbeat = upbeat
        streamJob?.cancel()
        streamJob = scope.launch {
            var localTrack: AudioTrack? = null
            try {
                val pcm = Ai3dVideoExporter.generateAmbientBgmPcm(
                    sampleRate = sampleRate,
                    durationSec = 8,
                    upbeat = upbeat
                )
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)
                val audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AndroidAudioAttributes.Builder()
                            .setUsage(AndroidAudioAttributes.USAGE_MEDIA)
                            .setContentType(AndroidAudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                localTrack = audioTrack
                track = audioTrack
                audioTrack.setVolume(targetGain)
                audioTrack.play()
                Log.d("CinemaBgmLoop", "MODE_STREAM AudioTrack started (minBuf=$minBuf, upbeat=$upbeat)")

                var offset = 0
                val chunk = 2048
                while (isActive) {
                    if (!shouldPlayFlag) {
                        delay(60L)
                        continue
                    }
                    if (audioTrack.playState != AudioTrack.PLAYSTATE_PLAYING) {
                        audioTrack.play()
                    }
                    val count = min(chunk, pcm.size - offset)
                    val written = audioTrack.write(pcm, offset, count, AudioTrack.WRITE_BLOCKING)
                    if (written < 0) {
                        Log.w("CinemaBgmLoop", "AudioTrack.write error=$written")
                        break
                    }
                    offset += if (written > 0) written else count
                    if (offset >= pcm.size) offset = 0
                }
            } catch (e: Exception) {
                Log.e("CinemaBgmLoop", "BGM stream loop error", e)
            } finally {
                try {
                    localTrack?.pause()
                    localTrack?.flush()
                    localTrack?.release()
                } catch (_: Exception) {
                }
                if (track === localTrack) {
                    track = null
                }
            }
        }
    }

    fun pause() {
        shouldPlayFlag = false
        try {
            if (track?.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track?.pause()
            }
        } catch (_: Exception) {
        }
    }

    private fun stopStreamOnly() {
        shouldPlayFlag = false
        streamJob?.cancel()
        streamJob = null
        try {
            track?.pause()
            track?.flush()
            track?.release()
        } catch (_: Exception) {
        } finally {
            track = null
        }
    }

    fun release() {
        stopStreamOnly()
        scope.cancel()
    }
}

private fun isMediaVolumeMuted(context: Context): Boolean {
    return try {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        am != null && am.getStreamVolume(AudioManager.STREAM_MUSIC) == 0
    } catch (_: Exception) {
        false
    }
}

@Composable
private fun HighlightedWordSubtitleBar(
    scene: Lesson3DScene,
    wordProgress: Float,
    modifier: Modifier = Modifier
) {
    val words = remember(scene.subtitleGujarati) {
        scene.subtitleGujarati.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    }
    val activeIdx = remember(words, wordProgress) {
        if (words.isEmpty()) -1
        else (wordProgress.coerceIn(0f, 0.999f) * words.size).toInt().coerceIn(0, words.lastIndex)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF1E1B4B),
        border = BorderStroke(1.2.dp, Color(0xFF6366F1)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai3d_media3_subtitle_bar")
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(
                text = "${scene.sceneTitle} • ${scene.resolvedConcept().gujaratiTitle}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFA5B4FC),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            val styled = buildAnnotatedString {
                words.forEachIndexed { idx, word ->
                    when {
                        idx == activeIdx -> {
                            pushStyle(
                                SpanStyle(
                                    color = Color(0xFF1E1B4B),
                                    background = Color(0xFFFACC15),
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                            append(" $word ")
                            pop()
                        }
                        idx < activeIdx -> {
                            pushStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.SemiBold))
                            append(word)
                            pop()
                        }
                        else -> {
                            pushStyle(SpanStyle(color = Color(0xFFCBD5E1), fontWeight = FontWeight.Medium))
                            append(word)
                            pop()
                        }
                    }
                    if (idx < words.lastIndex) append(" ")
                }
            }
            Text(
                text = styled,
                fontSize = 13.5.sp,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun InteractiveHotspotChipsRow(
    scene: Lesson3DScene,
    selectedHotspotId: String?,
    onSelectHotspot: (ConceptHotspot?) -> Unit,
    modifier: Modifier = Modifier
) {
    val hotspots = remember(scene.conceptType) {
        Ai3dConceptKnowledge.getHotspotsForConcept(scene.resolvedConcept())
    }
    val selected = remember(hotspots, selectedHotspotId) {
        hotspots.firstOrNull { it.id == selectedHotspotId }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(hotspots, key = { it.id }) { spot ->
                val isSelected = spot.id == selectedHotspotId
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectHotspot(if (isSelected) null else spot) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.TouchApp,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                    },
                    label = {
                        Text(
                            text = spot.labelGujarati,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("ai3d_hotspot_${spot.id}")
                )
            }
        }
        if (selected != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF0F172A),
                border = BorderStroke(1.2.dp, Color(0xFFFACC15)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai3d_hotspot_detail_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = Color(0xFFFACC15),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selected.labelGujarati,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFACC15)
                        )
                        Text(
                            text = selected.detailGujarati,
                            fontSize = 12.sp,
                            color = Color.White,
                            lineHeight = 16.sp
                        )
                    }
                    IconButton(onClick = { onSelectHotspot(null) }) {
                        Icon(Icons.Default.Close, contentDescription = "લેબલ બંધ કરો", tint = Color(0xFFCBD5E1), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
fun Media3LessonVideoPlayer(
    videoFile: File,
    plan: Ai3dLessonPlan,
    voiceEnabled: Boolean,
    subtitlesEnabled: Boolean,
    replayToken: Int,
    modifier: Modifier = Modifier,
    sharedTtsController: GujaratiTtsController? = null,
    isTheaterMode: Boolean = false,
    playbackSpeed: Float = 1.0f,
    bgmVolume: Float = 0.35f,
    initialPositionSec: Float = 0f,
    seekRequestToken: Int = 0,
    seekTargetSec: Float = 0f,
    onProgressTick: (elapsedSec: Float, totalSec: Float) -> Unit = { _, _ -> },
    onOpenAudioSetup: (() -> Unit)? = null,
    onLessonEnded: () -> Unit = {}
) {
    val context = LocalContext.current
    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var userWantsPlay by remember { mutableStateOf(true) }
    var playbackEnded by remember { mutableStateOf(false) }
    var isLiveTtsSpeaking by remember { mutableStateOf(false) }
    var selectedHotspotId by remember(plan.lessonKey) { mutableStateOf<String?>(null) }
    var deviceVolumeZero by remember { mutableStateOf(isMediaVolumeMuted(context)) }
    var hasSelectedAudioTrack by remember(videoFile.absolutePath) {
        mutableStateOf(Ai3dVideoExporter.hasMuxedAudioTrack(videoFile))
    }

    val fallbackBgmPlayer = remember { CinemaBgmLoopPlayer() }
    val isReel = remember(plan.videoStyle) { plan.resolvedVideoStyle() == VideoVisualStyle.STORYBOOK_REEL_9_16 }

    val ownsTts = remember(plan.lessonKey, plan.hasBakedVoice, sharedTtsController) {
        !plan.hasBakedVoice && sharedTtsController == null
    }
    val liveTtsController = remember(plan.lessonKey, plan.hasBakedVoice, sharedTtsController) {
        if (!plan.hasBakedVoice) (sharedTtsController ?: GujaratiTtsController(context)) else null
    }
    val ttsStatusLabel = liveTtsController?.statusText?.collectAsState()?.value
        ?: if (plan.hasBakedVoice) "MP4 ઓડિયો" else ""
    val ttsWordProgress = liveTtsController?.speechWordProgress?.collectAsState()?.value ?: -1f
    val teacherGender = remember(plan.teacherGender) { TeacherGender.fromId(plan.teacherGender) }
    var syncGatePending by remember(videoFile.absolutePath, plan.lessonKey, replayToken) {
        mutableStateOf(!plan.hasBakedVoice && voiceEnabled && liveTtsController != null)
    }
    var lastSpokenKey by remember(videoFile.absolutePath, plan.lessonKey, replayToken) {
        mutableStateOf<String?>(null)
    }

    val exoPlayer = remember(videoFile.absolutePath) {
        val attrs = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()
        ExoPlayer.Builder(context)
            .setAudioAttributes(attrs, false)
            .build()
            .apply {
                setMediaItem(MediaItem.fromUri(Uri.fromFile(videoFile)))
                volume = if (!voiceEnabled) 0f else if (plan.hasBakedVoice) 1f else 0.85f
                prepare()
                playWhenReady = true
            }
    }

    LaunchedEffect(playbackSpeed, liveTtsController, exoPlayer) {
        liveTtsController?.setSpeedMultiplier(playbackSpeed)
        try {
            exoPlayer.setPlaybackSpeed(playbackSpeed.coerceIn(0.6f, 2.0f))
        } catch (_: Exception) {
        }
    }

    LaunchedEffect(voiceEnabled, plan.hasBakedVoice, isLiveTtsSpeaking, bgmVolume) {
        val baseBgm = bgmVolume.coerceIn(0f, 1f)
        exoPlayer.volume = when {
            !voiceEnabled -> 0f
            plan.hasBakedVoice -> 1f
            isLiveTtsSpeaking -> (baseBgm * 0.45f).coerceIn(0f, 0.45f)
            else -> baseBgm.coerceIn(0f, 1f)
        }
        if (!voiceEnabled) {
            liveTtsController?.stop()
            isLiveTtsSpeaking = false
            lastSpokenKey = null
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            deviceVolumeZero = isMediaVolumeMuted(context)
            delay(1500L)
        }
    }

    LaunchedEffect(hasSelectedAudioTrack, userWantsPlay, playbackEnded, voiceEnabled, isLiveTtsSpeaking, isReel, bgmVolume) {
        if (!hasSelectedAudioTrack) {
            fallbackBgmPlayer.updateState(
                shouldPlay = userWantsPlay && !playbackEnded && voiceEnabled,
                duckForSpeech = isLiveTtsSpeaking,
                upbeat = isReel,
                bgmVolume = bgmVolume
            )
        } else {
            fallbackBgmPlayer.pause()
        }
    }

    LaunchedEffect(seekRequestToken) {
        if (seekRequestToken > 0) {
            val targetMs = (seekTargetSec.coerceAtLeast(0f) * 1000f).toLong()
            exoPlayer.seekTo(targetMs)
            currentPositionMs = targetMs
            lastSpokenKey = null
        }
    }

    LaunchedEffect(videoFile.absolutePath, plan.lessonKey, replayToken) {
        playbackEnded = false
        userWantsPlay = true
        if (replayToken > 0) {
            liveTtsController?.stop()
            isLiveTtsSpeaking = false
            exoPlayer.seekTo(0L)
        } else if (initialPositionSec > 2f) {
            exoPlayer.seekTo((initialPositionSec * 1000f).toLong())
        }
        if (!plan.hasBakedVoice && liveTtsController != null && voiceEnabled) {
            syncGatePending = true
            exoPlayer.playWhenReady = true
            val scene0 = plan.scenes.firstOrNull()
            if (scene0 != null) {
                liveTtsController.awaitReady(1500L)
                val startedSignal = CompletableDeferred<Boolean>()
                lastSpokenKey = "${plan.lessonKey}_${replayToken}_0"
                liveTtsController.speak(
                    text = scene0.narrationGujarati,
                    gender = teacherGender,
                    onStarted = {
                        isLiveTtsSpeaking = true
                        if (!startedSignal.isCompleted) startedSignal.complete(true)
                    },
                    onFinished = {
                        isLiveTtsSpeaking = false
                        if (!startedSignal.isCompleted) startedSignal.complete(false)
                    }
                )
                withTimeoutOrNull(350L) { startedSignal.await() }
            }
            syncGatePending = false
            exoPlayer.play()
        } else {
            syncGatePending = false
            exoPlayer.playWhenReady = true
            exoPlayer.play()
        }
    }

    DisposableEffect(exoPlayer, liveTtsController, ownsTts, fallbackBgmPlayer) {
        val listener = object : Player.Listener {
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                userWantsPlay = playWhenReady
                if (!playWhenReady && !syncGatePending) {
                    liveTtsController?.stop()
                    isLiveTtsSpeaking = false
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                val ended = playbackState == Player.STATE_ENDED
                if (ended && !playbackEnded) {
                    onLessonEnded()
                }
                playbackEnded = ended
                if (ended) {
                    liveTtsController?.stop()
                    isLiveTtsSpeaking = false
                }
            }

            override fun onTracksChanged(tracks: Tracks) {
                val audioSelected = tracks.groups.any { group ->
                    group.type == C.TRACK_TYPE_AUDIO && group.isSelected
                }
                if (!audioSelected) {
                    Log.w("Media3LessonPlayer", "No selected audio track in MP4; enabling live BGM fallback")
                }
                hasSelectedAudioTrack = audioSelected
            }

            override fun onPlayerError(error: PlaybackException) {
                Log.e("Media3LessonPlayer", "ExoPlayer error: ${error.errorCodeName}", error)
                hasSelectedAudioTrack = false
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
            fallbackBgmPlayer.release()
            liveTtsController?.stop()
            if (ownsTts) {
                liveTtsController?.shutdown()
            }
        }
    }

    LaunchedEffect(exoPlayer, plan.totalDurationSeconds) {
        var lastReportedSec = -1
        while (true) {
            currentPositionMs = exoPlayer.currentPosition
            val sec = (currentPositionMs / 1000L).toInt()
            if (sec != lastReportedSec) {
                lastReportedSec = sec
                onProgressTick(sec.toFloat(), plan.totalDurationSeconds.coerceAtLeast(1).toFloat())
            }
            delay(140L)
        }
    }

    val (activeSceneIndex, sceneTimeProgress) = remember(plan, currentPositionMs) {
        val elapsedSec = currentPositionMs / 1000f
        var acc = 0f
        var idx = 0
        var prog = 0f
        for (i in plan.scenes.indices) {
            val dur = plan.scenes[i].durationSeconds.coerceAtLeast(3).toFloat()
            if (elapsedSec < acc + dur || i == plan.scenes.lastIndex) {
                idx = i
                prog = ((elapsedSec - acc) / dur).coerceIn(0f, 1f)
                break
            }
            acc += dur
        }
        idx to prog
    }
    val activeScene: Lesson3DScene? = plan.scenes.getOrNull(activeSceneIndex) ?: plan.scenes.firstOrNull()
    val effectiveWordProgress = if (ttsWordProgress >= 0f && isLiveTtsSpeaking) ttsWordProgress else sceneTimeProgress

    LaunchedEffect(
        plan.lessonKey,
        plan.hasBakedVoice,
        activeSceneIndex,
        userWantsPlay,
        playbackEnded,
        voiceEnabled,
        replayToken,
        syncGatePending
    ) {
        if (syncGatePending) return@LaunchedEffect
        if (!plan.hasBakedVoice && liveTtsController != null && userWantsPlay && !playbackEnded && voiceEnabled && activeScene != null) {
            val key = "${plan.lessonKey}_${replayToken}_${activeSceneIndex}"
            if (lastSpokenKey != key) {
                lastSpokenKey = key
                liveTtsController.awaitReady(1500L)
                liveTtsController.speak(
                    text = activeScene.narrationGujarati,
                    gender = teacherGender,
                    onStarted = { isLiveTtsSpeaking = true },
                    onFinished = { isLiveTtsSpeaking = false }
                )
            }
        } else if ((!userWantsPlay || playbackEnded || !voiceEnabled) && !syncGatePending) {
            liveTtsController?.stop()
            isLiveTtsSpeaking = false
            lastSpokenKey = null
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .then(
                    if (isReel) {
                        Modifier
                            .heightIn(max = if (isTheaterMode) 620.dp else 460.dp)
                            .aspectRatio(9f / 16f)
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    }
                )
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF0F172A))
                .testTag("ai3d_media3_player_box")
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        useController = true
                        setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                update = { view ->
                    if (view.player !== exoPlayer) {
                        view.player = exoPlayer
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            Surface(
                onClick = { onOpenAudioSetup?.invoke() },
                enabled = onOpenAudioSetup != null,
                shape = CircleShape,
                color = Color(0xFF0F172A).copy(alpha = 0.84f),
                border = BorderStroke(1.dp, if (voiceEnabled) Color(0xFF22C55E) else Color(0xFF64748B)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .testTag("ai3d_audio_status_pill")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = if (voiceEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = null,
                        tint = if (voiceEnabled) Color(0xFF86EFAC) else Color(0xFF94A3B8),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (voiceEnabled) {
                            val bgmTag = if (hasSelectedAudioTrack) "MP4 BGM" else "Live BGM"
                            "$bgmTag • $ttsStatusLabel"
                        } else {
                            "મ્યૂટ"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (deviceVolumeZero && voiceEnabled) {
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                onClick = { onOpenAudioSetup?.invoke() },
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFFEF3C7),
                border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai3d_volume_zero_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeOff, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "મીડિયા વોલ્યુમ 0 છે — અહીં ટેપ કરીને વોલ્યુમ વધારો!",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF92400E)
                    )
                }
            }
        }

        if (subtitlesEnabled && activeScene != null) {
            Spacer(modifier = Modifier.height(8.dp))
            HighlightedWordSubtitleBar(
                scene = activeScene,
                wordProgress = effectiveWordProgress
            )
        }

        if (activeScene != null) {
            Spacer(modifier = Modifier.height(6.dp))
            InteractiveHotspotChipsRow(
                scene = activeScene,
                selectedHotspotId = selectedHotspotId,
                onSelectHotspot = { spot ->
                    selectedHotspotId = spot?.id
                    if (spot != null && voiceEnabled) {
                        liveTtsController?.speak("${spot.labelGujarati}: ${spot.detailGujarati}", teacherGender)
                    }
                }
            )
        }
    }
}

@Composable
fun Interactive3DClassroomStage(
    plan: Ai3dLessonPlan,
    teacherGender: TeacherGender,
    subtitlesEnabled: Boolean,
    voiceEnabled: Boolean,
    replayToken: Int,
    modifier: Modifier = Modifier,
    sharedTtsController: GujaratiTtsController? = null,
    isTheaterMode: Boolean = false,
    playbackSpeed: Float = 1.0f,
    bgmVolume: Float = 0.35f,
    calmPausesEnabled: Boolean = true,
    audioOnlyMode: Boolean = false,
    initialPositionSec: Float = 0f,
    seekRequestToken: Int = 0,
    seekTargetSec: Float = 0f,
    onProgressTick: (elapsedSec: Float, totalSec: Float) -> Unit = { _, _ -> },
    onSwitchTeacherGender: ((TeacherGender) -> Unit)? = null,
    onToggleAudioOnlyMode: (() -> Unit)? = null,
    onOpenAudioSetup: (() -> Unit)? = null,
    onLessonEnded: () -> Unit = {}
) {
    val context = LocalContext.current
    val ownsTts = remember(sharedTtsController) { sharedTtsController == null }
    val ttsController = remember(sharedTtsController) {
        sharedTtsController ?: GujaratiTtsController(context)
    }
    val ttsStatusLabel by ttsController.statusText.collectAsState()
    val ttsWordProgress by ttsController.speechWordProgress.collectAsState()
    val bgmPlayer = remember { CinemaBgmLoopPlayer() }

    val safeScenes = plan.scenes
    val totalLessonDurationSec = remember(plan.lessonKey) {
        safeScenes.sumOf { it.durationSeconds.coerceAtLeast(4) }.coerceAtLeast(4)
    }
    val sceneStartOffsets = remember(plan.lessonKey) {
        val offsets = IntArray(safeScenes.size)
        var acc = 0
        for (i in safeScenes.indices) {
            offsets[i] = acc
            acc += safeScenes[i].durationSeconds.coerceAtLeast(4)
        }
        offsets
    }

    var activeSceneIndex by remember(plan.lessonKey) { mutableIntStateOf(0) }
    var isPlaying by remember(plan.lessonKey) { mutableStateOf(true) }
    var startGateOpen by remember(plan.lessonKey, replayToken) { mutableStateOf(!voiceEnabled) }
    var isInCalmPause by remember(plan.lessonKey) { mutableStateOf(false) }
    var calmPauseRemaining by remember(plan.lessonKey) { mutableFloatStateOf(0f) }
    val isClockAndBgmActive = isPlaying && startGateOpen
    var isSpeakingNow by remember { mutableStateOf(false) }
    var showHotspots by remember { mutableStateOf(true) }
    var selectedHotspotId by remember(plan.lessonKey) { mutableStateOf<String?>(null) }
    var deviceVolumeZero by remember { mutableStateOf(isMediaVolumeMuted(context)) }
    var animTimeSec by remember { mutableFloatStateOf(0f) }
    var sceneElapsedSec by remember(plan.lessonKey) { mutableFloatStateOf(0f) }
    var orbitYawOffset by remember(plan.lessonKey) { mutableFloatStateOf(0f) }
    var orbitPitchOffset by remember(plan.lessonKey) { mutableFloatStateOf(0f) }
    var lastSpokenSceneKey by remember(plan.lessonKey, replayToken) { mutableStateOf<String?>(null) }

    fun jumpToAbsoluteSeconds(targetSecRaw: Float) {
        if (safeScenes.isEmpty()) return
        val clamped = targetSecRaw.coerceIn(0f, totalLessonDurationSec.toFloat() - 0.1f)
        var targetIdx = 0
        var localSec = 0f
        for (i in safeScenes.indices) {
            val start = sceneStartOffsets[i].toFloat()
            val dur = safeScenes[i].durationSeconds.coerceAtLeast(4).toFloat()
            if (clamped < start + dur || i == safeScenes.lastIndex) {
                targetIdx = i
                localSec = (clamped - start).coerceIn(0f, dur)
                break
            }
        }
        isInCalmPause = false
        calmPauseRemaining = 0f
        activeSceneIndex = targetIdx
        sceneElapsedSec = localSec
        selectedHotspotId = null
        lastSpokenSceneKey = null
        ttsController.stop()
        isSpeakingNow = false
        onProgressTick(clamped, totalLessonDurationSec.toFloat())
    }

    DisposableEffect(ttsController, bgmPlayer, ownsTts) {
        onDispose {
            ttsController.stop()
            if (ownsTts) {
                ttsController.shutdown()
            }
            bgmPlayer.release()
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            deviceVolumeZero = isMediaVolumeMuted(context)
            delay(1500L)
        }
    }

    val isReel = remember(plan.videoStyle) { plan.resolvedVideoStyle() == VideoVisualStyle.STORYBOOK_REEL_9_16 }

    LaunchedEffect(playbackSpeed, ttsController) {
        ttsController.setSpeedMultiplier(playbackSpeed)
    }

    LaunchedEffect(isPlaying, voiceEnabled, isSpeakingNow, isReel, bgmVolume, isInCalmPause) {
        bgmPlayer.updateState(
            shouldPlay = isPlaying && voiceEnabled,
            duckForSpeech = isSpeakingNow && !isInCalmPause,
            upbeat = isReel,
            bgmVolume = bgmVolume
        )
    }

    LaunchedEffect(voiceEnabled) {
        if (!voiceEnabled) {
            ttsController.stop()
            isSpeakingNow = false
            lastSpokenSceneKey = null
        }
    }

    LaunchedEffect(seekRequestToken) {
        if (seekRequestToken > 0) {
            jumpToAbsoluteSeconds(seekTargetSec)
        }
    }

    val currentScene = safeScenes.getOrNull(activeSceneIndex) ?: safeScenes.firstOrNull()

    LaunchedEffect(plan.lessonKey, replayToken) {
        if (replayToken > 0) {
            ttsController.stop()
            isSpeakingNow = false
            isInCalmPause = false
            calmPauseRemaining = 0f
            activeSceneIndex = 0
            sceneElapsedSec = 0f
            isPlaying = true
        } else if (initialPositionSec > 2f) {
            jumpToAbsoluteSeconds(initialPositionSec)
        }
        val scene0 = safeScenes.firstOrNull()
        if (voiceEnabled && scene0 != null) {
            startGateOpen = false
            ttsController.awaitReady(1200L)
            val startedSignal = CompletableDeferred<Boolean>()
            lastSpokenSceneKey = "${plan.lessonKey}_${replayToken}_0_${teacherGender.id}"
            ttsController.speak(
                text = scene0.narrationGujarati,
                gender = teacherGender,
                onStarted = {
                    isSpeakingNow = true
                    if (!startedSignal.isCompleted) startedSignal.complete(true)
                },
                onFinished = {
                    isSpeakingNow = false
                    if (!startedSignal.isCompleted) startedSignal.complete(false)
                }
            )
            withTimeoutOrNull(350L) { startedSignal.await() }
            startGateOpen = true
        } else {
            startGateOpen = true
        }
    }

    LaunchedEffect(plan.lessonKey, activeSceneIndex, teacherGender, voiceEnabled, isPlaying, startGateOpen, replayToken, isInCalmPause, playbackSpeed) {
        if (!startGateOpen) return@LaunchedEffect
        if (isInCalmPause) return@LaunchedEffect
        if (isPlaying && voiceEnabled && currentScene != null) {
            val key = "${plan.lessonKey}_${replayToken}_${activeSceneIndex}_${teacherGender.id}"
            if (lastSpokenSceneKey != key) {
                lastSpokenSceneKey = key
                ttsController.setSpeedMultiplier(playbackSpeed)
                ttsController.awaitReady(1200L)
                ttsController.speak(
                    text = currentScene.narrationGujarati,
                    gender = teacherGender,
                    onStarted = { isSpeakingNow = true },
                    onFinished = { isSpeakingNow = false }
                )
            }
        } else {
            ttsController.stop()
            isSpeakingNow = false
            lastSpokenSceneKey = null
        }
    }

    LaunchedEffect(plan.lessonKey, isClockAndBgmActive, activeSceneIndex, playbackSpeed, calmPausesEnabled, isInCalmPause) {
        var lastTick = System.nanoTime()
        var lastReportSec = -1
        while (true) {
            delay(28L)
            val now = System.nanoTime()
            val dt = ((now - lastTick) / 1_000_000_000f).coerceIn(0.01f, 0.08f)
            lastTick = now
            if (isClockAndBgmActive) {
                animTimeSec += dt
                if (isInCalmPause) {
                    calmPauseRemaining -= dt
                    if (calmPauseRemaining <= 0f) {
                        isInCalmPause = false
                        calmPauseRemaining = 0f
                        if (activeSceneIndex + 1 < safeScenes.size) {
                            activeSceneIndex += 1
                            sceneElapsedSec = 0f
                            selectedHotspotId = null
                        }
                    }
                    continue
                }
                if (currentScene != null) {
                    sceneElapsedSec += dt * playbackSpeed.coerceIn(0.6f, 2.0f)
                    val absSec = (sceneStartOffsets.getOrElse(activeSceneIndex) { 0 }.toFloat() + sceneElapsedSec)
                        .coerceIn(0f, totalLessonDurationSec.toFloat())
                    val secInt = absSec.toInt()
                    if (secInt != lastReportSec) {
                        lastReportSec = secInt
                        onProgressTick(absSec, totalLessonDurationSec.toFloat())
                    }
                    val targetDuration = currentScene.durationSeconds.coerceAtLeast(4).toFloat()
                    if (sceneElapsedSec >= targetDuration) {
                        if (activeSceneIndex + 1 < safeScenes.size) {
                            if (calmPausesEnabled) {
                                isInCalmPause = true
                                calmPauseRemaining = 1.6f
                                ttsController.stop()
                                isSpeakingNow = false
                            } else {
                                activeSceneIndex += 1
                                sceneElapsedSec = 0f
                                selectedHotspotId = null
                            }
                        } else {
                            isPlaying = false
                            isSpeakingNow = false
                            onLessonEnded()
                        }
                    }
                }
            }
        }
    }

    val absoluteElapsedSec = (sceneStartOffsets.getOrElse(activeSceneIndex) { 0 }.toFloat() + sceneElapsedSec)
        .coerceIn(0f, totalLessonDurationSec.toFloat())

    val sceneTimeProgress = currentScene?.let {
        (sceneElapsedSec / it.durationSeconds.coerceAtLeast(4).toFloat()).coerceIn(0f, 1f)
    } ?: 0f
    val effectiveWordProgress = if (ttsWordProgress >= 0f && isSpeakingNow) ttsWordProgress else sceneTimeProgress

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (audioOnlyMode) {
            // Battery-saving Mini Audio-Only Background Lecture Mode
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF1E1B4B),
                border = BorderStroke(1.5.dp, Color(0xFF6366F1)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai3d_audio_only_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(teacherGender.badgeEmoji, fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "${teacherGender.gujaratiName} • ઓડિયો લેક્ચર મોડ",
                                    color = Color(0xFFFACC15),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = currentScene?.sceneTitle ?: plan.chapterTitle,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (onToggleAudioOnlyMode != null) {
                            FilledTonalButton(
                                onClick = onToggleAudioOnlyMode,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ai3d_exit_audio_only_btn")
                            ) {
                                Text("3D જુઓ", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Animated Voice Waveform Bars
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.height(34.dp)
                    ) {
                        for (b in 0 until 16) {
                            val amp = if (isClockAndBgmActive && voiceEnabled && !isInCalmPause) {
                                (0.25f + 0.75f * kotlin.math.abs(kotlin.math.sin(animTimeSec * 5.2f + b * 0.6f))).coerceIn(0.2f, 1f)
                            } else 0.18f
                            Box(
                                modifier = Modifier
                                    .width(5.dp)
                                    .height((amp * 30).dp)
                                    .clip(CircleShape)
                                    .background(if (isInCalmPause) Color(0xFF94A3B8) else Color(0xFF38BDF8))
                            )
                        }
                    }

                    Text(
                        text = if (isInCalmPause) {
                            "🌿 શાંત વિરામ (આગલું દ્રશ્ય શરૂ થઈ રહ્યું છે...)"
                        } else {
                            "🎧 બેટરી બચત મોડ • $ttsStatusLabel"
                        },
                        fontSize = 11.sp,
                        color = Color(0xFFCBD5E1),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .then(
                        if (isReel) {
                            Modifier
                                .heightIn(max = if (isTheaterMode) 620.dp else 460.dp)
                                .aspectRatio(9f / 16f)
                        } else {
                            Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        }
                    )
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF0F172A))
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            orbitYawOffset += dragAmount.x * 0.012f
                            orbitPitchOffset = (orbitPitchOffset + dragAmount.y * 0.008f).coerceIn(-0.45f, 0.45f)
                        }
                    }
                    .testTag("ai3d_interactive_stage_canvas")
            ) {
                if (currentScene != null) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val nativeCanvas: Canvas = drawContext.canvas.nativeCanvas
                        if (isReel) {
                            StorybookExplainerRenderer.drawFrame(
                                canvas = nativeCanvas,
                                width = size.width.toInt().coerceAtLeast(2),
                                height = size.height.toInt().coerceAtLeast(2),
                                standard = plan.standard,
                                subjectName = plan.subjectName,
                                chapterTitle = plan.chapterTitle,
                                scene = currentScene,
                                teacherGender = teacherGender,
                                totalTimeSec = animTimeSec,
                                sceneElapsedSec = sceneElapsedSec,
                                isSpeaking = !isInCalmPause && (isSpeakingNow || (isClockAndBgmActive && voiceEnabled)),
                                showSubtitles = subtitlesEnabled,
                                orbitYawOffset = orbitYawOffset,
                                orbitPitchOffset = orbitPitchOffset
                            )
                        } else {
                            Stage3DRenderer.drawFrame(
                                canvas = nativeCanvas,
                                width = size.width.toInt().coerceAtLeast(2),
                                height = size.height.toInt().coerceAtLeast(2),
                                standard = plan.standard,
                                subjectName = plan.subjectName,
                                scene = currentScene,
                                teacherGender = teacherGender,
                                totalTimeSec = animTimeSec,
                                sceneElapsedSec = sceneElapsedSec,
                                isSpeaking = !isInCalmPause && (isSpeakingNow || (isClockAndBgmActive && voiceEnabled)),
                                showSubtitles = subtitlesEnabled,
                                orbitYawOffset = orbitYawOffset,
                                orbitPitchOffset = orbitPitchOffset
                            )
                        }
                    }
                }

                if (isInCalmPause) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF0F172A).copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, Color(0xFF38BDF8)),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Text(
                            text = "🌿 શાંત વિરામ...",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }

                Surface(
                    onClick = { onOpenAudioSetup?.invoke() },
                    enabled = onOpenAudioSetup != null,
                    shape = CircleShape,
                    color = Color(0xFF0F172A).copy(alpha = 0.82f),
                    border = BorderStroke(1.dp, if (voiceEnabled) Color(0xFF22C55E) else Color(0xFF64748B)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (voiceEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = null,
                            tint = if (voiceEnabled) Color(0xFF86EFAC) else Color(0xFF94A3B8),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (voiceEnabled) "BGM • $ttsStatusLabel" else "મ્યૂટ",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color(0xFF0F172A).copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, Color(0xFF334155)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TouchApp,
                            contentDescription = null,
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "3D ફેરવો",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        if (deviceVolumeZero && voiceEnabled) {
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                onClick = { onOpenAudioSetup?.invoke() },
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFFEF3C7),
                border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeOff, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "મીડિયા વોલ્યુમ 0 છે — અહીં ટેપ કરીને વોલ્યુમ વધારો!",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF92400E)
                    )
                }
            }
        }

        if (subtitlesEnabled && currentScene != null) {
            Spacer(modifier = Modifier.height(8.dp))
            HighlightedWordSubtitleBar(
                scene = currentScene,
                wordProgress = effectiveWordProgress
            )
        }

        if (showHotspots && currentScene != null) {
            Spacer(modifier = Modifier.height(6.dp))
            InteractiveHotspotChipsRow(
                scene = currentScene,
                selectedHotspotId = selectedHotspotId,
                onSelectHotspot = { spot ->
                    selectedHotspotId = spot?.id
                    if (spot != null && voiceEnabled) {
                        ttsController.speak("${spot.labelGujarati}: ${spot.detailGujarati}", teacherGender)
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Full-Episode Seek Bar & Clock Readout
        Column(modifier = Modifier.fillMaxWidth()) {
            Slider(
                value = absoluteElapsedSec,
                onValueChange = { jumpToAbsoluteSeconds(it) },
                valueRange = 0f..totalLessonDurationSec.toFloat().coerceAtLeast(4f),
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFF4F46E5),
                    activeTrackColor = Color(0xFF4F46E5),
                    inactiveTrackColor = Color(0xFFE2E8F0)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai3d_live_seek_slider")
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = Ai3dCoursePreferences.formatClock(absoluteElapsedSec.toInt()),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3730A3)
                )
                Text(
                    text = "દ્રશ્ય ${activeSceneIndex + 1}/${safeScenes.size} • ${playbackSpeed}x",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF475569)
                )
                Text(
                    text = Ai3dCoursePreferences.formatClock(totalLessonDurationSec),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Transport Controls (-10s, Play/Pause, +10s, Mid-lecture Sir/Madam switch, Labels)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedIconButton(
                onClick = { jumpToAbsoluteSeconds(absoluteElapsedSec - 10f) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("ai3d_seek_back_10s_btn")
            ) {
                Icon(Icons.Default.Replay10, contentDescription = "10 સેકન્ડ પાછળ", tint = Color(0xFF334155))
            }

            FilledTonalButton(
                onClick = {
                    if (!isPlaying && activeSceneIndex >= safeScenes.lastIndex &&
                        sceneElapsedSec >= (currentScene?.durationSeconds?.toFloat() ?: 5f) - 0.3f
                    ) {
                        jumpToAbsoluteSeconds(0f)
                        isPlaying = true
                    } else {
                        isPlaying = !isPlaying
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("ai3d_live_play_pause_btn")
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "થોભો" else "ચલાવો",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isPlaying) "થોભો" else "ચલાવો",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            OutlinedIconButton(
                onClick = { jumpToAbsoluteSeconds(absoluteElapsedSec + 10f) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("ai3d_seek_fwd_10s_btn")
            ) {
                Icon(Icons.Default.Forward10, contentDescription = "10 સેકન્ડ આગળ", tint = Color(0xFF334155))
            }

            if (onSwitchTeacherGender != null) {
                OutlinedButton(
                    onClick = {
                        val next = if (teacherGender == TeacherGender.BOY) TeacherGender.GIRL else TeacherGender.BOY
                        onSwitchTeacherGender(next)
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("ai3d_mid_switch_teacher_btn")
                ) {
                    Text(
                        text = if (teacherGender == TeacherGender.BOY) "👩‍🏫 મેડમ" else "👨‍🏫 સર",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { showHotspots = !showHotspots },
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("ai3d_toggle_hotspots_btn")
            ) {
                Icon(Icons.Default.Label, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (showHotspots) "લેબલ ON" else "લેબલ OFF", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }

            if (!audioOnlyMode) {
                OutlinedButton(
                    onClick = {
                        orbitYawOffset = 0f
                        orbitPitchOffset = 0f
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("ai3d_reset_camera_btn")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "3D વ્યૂ સીધો કરો", modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (onToggleAudioOnlyMode != null && !audioOnlyMode) {
                OutlinedButton(
                    onClick = onToggleAudioOnlyMode,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("ai3d_enter_audio_only_btn")
                ) {
                    Icon(Icons.Default.Headphones, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Audio", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            itemsIndexed(safeScenes) { index, scene ->
                val isSelected = index == activeSceneIndex
                Surface(
                    onClick = {
                        activeSceneIndex = index
                        sceneElapsedSec = 0f
                        selectedHotspotId = null
                        isPlaying = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) Color(0xFF4F46E5) else Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, if (isSelected) Color(0xFF4338CA) else Color(0xFFE2E8F0)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("ai3d_scene_chip_$index")
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "દ્રશ્ય ${index + 1}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) Color(0xFFE0E7FF) else Color(0xFF64748B)
                        )
                        Text(
                            text = scene.sceneTitle,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else Color(0xFF0F172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
