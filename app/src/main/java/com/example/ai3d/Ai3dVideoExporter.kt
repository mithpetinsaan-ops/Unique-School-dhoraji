package com.example.ai3d

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.media.Image
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.util.Log
import com.example.data.model.Ai3dLessonPlan
import com.example.data.model.TeacherGender
import com.example.data.model.VideoVisualStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.TimeUnit
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * Renders an Ai3dLessonPlan into a fast, playable H.264 + AAC .mp4 educational film
 * with Gujarati subtitles, 3D cartoon Sir/Madam teachers, chapter-specific worlds,
 * synthesized Gujarati TTS speech (fast-probed; live TTS fallback otherwise), and warm audible BGM.
 */
object Ai3dVideoExporter {

    private const val TAG = "Ai3dVideoExporter"
    private const val VIDEO_FPS = 12
    private const val VIDEO_BITRATE = 950_000
    private const val AUDIO_SAMPLE_RATE = 44100
    private const val AUDIO_BITRATE = 96_000

    data class ExportedVideoResult(
        val videoFile: File,
        val hasBakedVoice: Boolean,
        val hasAudioTrack: Boolean = true
    )

    private val downloadClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    fun getVideoDirectory(context: Context): File {
        val dir = File(context.filesDir, "ai3d_lessons")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun sanitizeFileName(lessonKey: String): String {
        val safe = lessonKey.replace(Regex("[^a-zA-Z0-9_]"), "_")
        return "${safe}.mp4"
    }

    fun hasMuxedAudioTrack(mp4File: File): Boolean {
        val extractor = MediaExtractor()
        return try {
            extractor.setDataSource(mp4File.absolutePath)
            for (i in 0 until extractor.trackCount) {
                val mime = extractor.getTrackFormat(i).getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("audio/")) return true
            }
            false
        } catch (_: Exception) {
            false
        } finally {
            try { extractor.release() } catch (_: Exception) {}
        }
    }

    suspend fun downloadRemoteMp4(
        context: Context,
        remoteUrl: String,
        lessonKey: String
    ): File? = withContext(Dispatchers.IO) {
        if (remoteUrl.isBlank()) return@withContext null
        return@withContext try {
            val outFile = File(getVideoDirectory(context), sanitizeFileName(lessonKey))
            val req = Request.Builder().url(remoteUrl).build()
            downloadClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext null
                val body = resp.body ?: return@withContext null
                FileOutputStream(outFile).use { fos ->
                    body.byteStream().copyTo(fos)
                }
            }
            if (outFile.exists() && outFile.length() > 1024L) outFile else null
        } catch (e: Exception) {
            Log.e(TAG, "Failed downloading remote MP4", e)
            null
        }
    }

    suspend fun exportLessonToMp4(
        context: Context,
        plan: Ai3dLessonPlan,
        ttsController: GujaratiTtsController? = null,
        includeSubtitlesInVideo: Boolean = true,
        includeVoiceAndMusic: Boolean = true,
        onProgress: (percent: Int, stageLabel: String) -> Unit = { _, _ -> }
    ): ExportedVideoResult? = withContext(Dispatchers.Default) {
        val startMs = System.currentTimeMillis()
        val dir = getVideoDirectory(context)
        val finalFile = File(dir, sanitizeFileName(plan.lessonKey))
        val tempVideoFile = File(dir, "tmp_vid_${System.currentTimeMillis()}.mp4")
        val tempAudioFile = File(dir, "tmp_aud_${System.currentTimeMillis()}.m4a")

        try {
            onProgress(12, "અવાજ અને બેકગ્રાઉન્ડ સંગીત (BGM) તૈયાર થઈ રહ્યું છે...")
            val gender = TeacherGender.fromId(plan.teacherGender)
            val totalSeconds = plan.totalDurationSeconds
            val totalSamples = totalSeconds * AUDIO_SAMPLE_RATE

            val (mixedPcm, hasBakedVoice) = if (includeVoiceAndMusic) {
                buildMixedAudioPcm(context, plan, gender, ttsController, totalSamples)
            } else {
                ShortArray(totalSamples) to false
            }

            onProgress(28, "૩D શિક્ષક અને પાઠના દ્રશ્યો ઝડપથી રેન્ડર થઈ રહ્યા છે...")
            val videoOk = encodeVideoTrack(
                plan = plan,
                gender = gender,
                outFile = tempVideoFile,
                includeSubtitles = includeSubtitlesInVideo,
                onFrameProgress = { frac ->
                    val pct = 28 + (frac * 54).toInt()
                    onProgress(pct.coerceIn(28, 82), "૩D ફિલ્મ ફ્રેમ્સ બની રહી છે (${pct}%)...")
                }
            )
            if (!videoOk || !tempVideoFile.exists()) {
                Log.e(TAG, "encodeVideoTrack failed for ${plan.lessonKey}")
                return@withContext null
            }

            onProgress(86, "BGM, અવાજ અને વિડિયો MP4 માં મર્જ થઈ રહ્યા છે...")
            val audioOk = if (includeVoiceAndMusic) {
                encodeAacAudioTrack(mixedPcm, tempAudioFile)
            } else false

            var muxed = false
            if (audioOk && tempAudioFile.exists()) {
                muxed = muxVideoAndAudio(tempVideoFile, tempAudioFile, finalFile)
                if (!muxed) {
                    Log.w(TAG, "muxVideoAndAudio failed; copying video-only fallback (player BGM will play live)")
                    tempVideoFile.copyTo(finalFile, overwrite = true)
                }
            } else {
                if (includeVoiceAndMusic) {
                    Log.w(TAG, "encodeAacAudioTrack failed; copying video-only fallback (player BGM will play live)")
                }
                tempVideoFile.copyTo(finalFile, overwrite = true)
            }

            val finalHasAudio = hasMuxedAudioTrack(finalFile)
            val elapsedSec = (System.currentTimeMillis() - startMs) / 1000f
            Log.d(TAG, "Export done in ${elapsedSec}s: file=${finalFile.length()}B, audioOk=$audioOk, muxed=$muxed, finalHasAudio=$finalHasAudio, bakedVoice=$hasBakedVoice")
            onProgress(100, "૩D ફિલ્મ તૈયાર છે!")
            if (finalFile.exists() && finalFile.length() > 1024L) {
                ExportedVideoResult(
                    videoFile = finalFile,
                    hasBakedVoice = hasBakedVoice && audioOk && muxed && finalHasAudio,
                    hasAudioTrack = finalHasAudio
                )
            } else null
        } catch (e: Exception) {
            Log.e(TAG, "exportLessonToMp4 failed", e)
            null
        } finally {
            tempVideoFile.delete()
            tempAudioFile.delete()
        }
    }

    /**
     * Synthesizes a warm, rich 8-second loopable classroom cinema BGM track (PCM 16-bit mono)
     * with harmonics audible even on small mobile/laptop speakers.
     */
    fun generateAmbientBgmPcm(sampleRate: Int = 22050, durationSec: Int = 8, upbeat: Boolean = false): ShortArray {
        val total = sampleRate * durationSec
        val out = ShortArray(total)
        val twoPiOverSr = (2.0 * PI / sampleRate).toFloat()
        // Warm C-major -> A-minor -> F-major -> G-major progression (2 sec each)
        val roots = floatArrayOf(130.81f, 110.00f, 174.61f, 196.00f)
        val arps = arrayOf(
            floatArrayOf(261.63f, 329.63f, 392.00f, 523.25f),
            floatArrayOf(220.00f, 261.63f, 329.63f, 440.00f),
            floatArrayOf(174.61f, 220.00f, 261.63f, 349.23f),
            floatArrayOf(196.00f, 246.94f, 293.66f, 392.00f)
        )
        val stepDiv = if (upbeat) 0.25f else 0.5f
        val samplesPerBar = sampleRate * 2
        val samplesPerStep = (sampleRate * stepDiv).toInt().coerceAtLeast(1)
        val samplesPerHalfSec = sampleRate / 2

        for (i in 0 until total) {
            val barIdx = (i / samplesPerBar) % 4
            val barSample = i % samplesPerBar
            val barT = barSample.toFloat() / sampleRate
            val stepIdx = (barSample / samplesPerStep) % 4
            val stepT = (barSample % samplesPerStep).toFloat() / sampleRate

            val rootHz = roots[barIdx]
            val noteHz = arps[barIdx][stepIdx]
            val padEnv = 0.75f + 0.25f * sin(PI.toFloat() * (barT * 0.5f))
            val noteEnv = exp(-stepT * if (upbeat) 5.5f else 3.2f)

            val rootAngle = twoPiOverSr * rootHz * i
            val noteAngle = twoPiOverSr * noteHz * i

            // Add 2nd & 3rd harmonics so melody stays clear on tiny phone/emulator speakers
            val pad = (sin(rootAngle) * 0.16f + sin(rootAngle * 2f) * 0.11f) * padEnv
            val pluck = (sin(noteAngle) * 0.28f +
                sin(noteAngle * 2f) * 0.13f +
                sin(noteAngle * 3f) * 0.05f) * noteEnv
            val pulse = if (upbeat && ((barSample / samplesPerHalfSec) % 2 == 1)) {
                val pT = (barSample % samplesPerHalfSec).toFloat() / sampleRate
                sin(twoPiOverSr * 1046.5f * i) * 0.08f * exp(-pT * 12f)
            } else 0f

            val sample = (pad + pluck + pulse).coerceIn(-0.92f, 0.92f)
            out[i] = (sample * 32767f).toInt().toShort()
        }
        return out
    }

    private suspend fun buildMixedAudioPcm(
        context: Context,
        plan: Ai3dLessonPlan,
        gender: TeacherGender,
        ttsController: GujaratiTtsController?,
        totalSamples: Int
    ): Pair<ShortArray, Boolean> {
        val mix = FloatArray(totalSamples)
        val isReel = plan.resolvedVideoStyle() == VideoVisualStyle.STORYBOOK_REEL_9_16
        val bgmLoop = generateAmbientBgmPcm(sampleRate = AUDIO_SAMPLE_RATE, durationSec = 8, upbeat = isReel)
        val bgmLen = bgmLoop.size

        // 1. Lay down warm, clearly audible classroom BGM from t = 0.0s
        for (i in 0 until totalSamples) {
            mix[i] = (bgmLoop[i % bgmLen] / 32768f) * 0.88f
        }

        // 2. Scene transition sparkle chime + fast-probed Gujarati TTS WAV narration
        var cursorSamples = 0
        var bakedVoiceScenes = 0
        var skipOfflineTts = ttsController == null || ttsController.offlineSynthSupported == false
        val tempWav = File(context.cacheDir, "tts_scene_tmp.wav")

        plan.scenes.forEachIndexed { idx, scene ->
            val sceneSamples = scene.durationSeconds.coerceAtLeast(3) * AUDIO_SAMPLE_RATE

            // Crisp soft transition sparkle chime at start of each scene
            val chimeLen = min(sceneSamples, (AUDIO_SAMPLE_RATE * 0.45f).toInt())
            val chimeRate = (2.0 * PI / AUDIO_SAMPLE_RATE).toFloat()
            for (c in 0 until chimeLen) {
                val ct = c.toFloat() / AUDIO_SAMPLE_RATE
                val chime = (sin(chimeRate * 880f * c) * 0.18f +
                    sin(chimeRate * 1318.5f * c) * 0.11f) * exp(-ct * 7.0f)
                val mixIdx = cursorSamples + c
                if (mixIdx < totalSamples) mix[mixIdx] += chime
            }

            if (!skipOfflineTts && ttsController != null) {
                tempWav.delete()
                // Fast-probe Scene 0 (2.0s max) so unsupported emulators/devices don't stall 30+ seconds
                val timeout = if (idx == 0) 2000L else 2800L
                val ok = ttsController.synthesizeToWav(scene.narrationGujarati, gender, tempWav, timeoutMs = timeout)
                if (ok) {
                    val ttsPcm = readWavMonoResampled(tempWav, AUDIO_SAMPLE_RATE)
                    if (ttsPcm != null && ttsPcm.isNotEmpty()) {
                        bakedVoiceScenes += 1
                        val copyLen = min(ttsPcm.size, totalSamples - cursorSamples)
                        for (k in 0 until copyLen) {
                            mix[cursorSamples + k] = mix[cursorSamples + k] * 0.24f + (ttsPcm[k] / 32768f) * 0.98f
                        }
                    }
                } else if (idx == 0) {
                    // Skip remaining scenes immediately; live TTS handles narration at playback time
                    skipOfflineTts = true
                }
            }
            cursorSamples += sceneSamples
        }
        tempWav.delete()

        val pcmOut = ShortArray(totalSamples) { idx ->
            (mix[idx].coerceIn(-0.98f, 0.98f) * 32767f).toInt().toShort()
        }
        return pcmOut to (bakedVoiceScenes > 0)
    }

    private fun readWavMonoResampled(wavFile: File, targetRate: Int): ShortArray? {
        return try {
            val bytes = wavFile.readBytes()
            if (bytes.size < 44) return null
            val bb = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            val channels = bb.getShort(22).toInt().coerceAtLeast(1)
            val sampleRate = bb.getInt(24).coerceAtLeast(8000)
            var dataOffset = 12
            var dataSize = 0
            while (dataOffset + 8 <= bytes.size) {
                val id = String(bytes, dataOffset, 4, Charsets.US_ASCII)
                val chunkLen = bb.getInt(dataOffset + 4)
                if (chunkLen < 0) break
                if (id == "data") {
                    dataOffset += 8
                    dataSize = min(chunkLen, bytes.size - dataOffset)
                    break
                }
                dataOffset += 8 + chunkLen + (chunkLen and 1)
            }
            if (dataSize <= 2) return null

            val frameCount = dataSize / (2 * channels)
            val monoRaw = ShortArray(frameCount)
            for (i in 0 until frameCount) {
                monoRaw[i] = bb.getShort(dataOffset + i * 2 * channels)
            }

            // Verify real speech energy so silent TTS WAVs don't disable live TTS fallback
            val silenceThresh = 320
            var peak = 0
            var nonSilentCount = 0
            var firstNonSilent = -1
            var lastNonSilent = -1
            for (i in monoRaw.indices) {
                val amp = kotlin.math.abs(monoRaw[i].toInt())
                if (amp > peak) peak = amp
                if (amp >= silenceThresh) {
                    nonSilentCount++
                    if (firstNonSilent < 0) firstNonSilent = i
                    lastNonSilent = i
                }
            }
            if (peak < 500 || nonSilentCount < sampleRate / 12 || firstNonSilent < 0 || lastNonSilent <= firstNonSilent) {
                Log.w(TAG, "Rejecting silent/near-silent TTS WAV (peak=$peak, nonSilent=$nonSilentCount)")
                return null
            }
            val padStart = (firstNonSilent - (sampleRate / 25)).coerceAtLeast(0)
            val mono = monoRaw.copyOfRange(padStart, lastNonSilent + 1)

            if (sampleRate == targetRate) return mono
            val ratio = sampleRate.toFloat() / targetRate.toFloat()
            val outLen = (mono.size / ratio).toInt().coerceAtLeast(1)
            ShortArray(outLen) { i ->
                val srcIdx = (i * ratio).toInt().coerceIn(0, mono.size - 1)
                mono[srcIdx]
            }
        } catch (e: Exception) {
            Log.w(TAG, "readWavMonoResampled failed", e)
            null
        }
    }

    private fun encodeVideoTrack(
        plan: Ai3dLessonPlan,
        gender: TeacherGender,
        outFile: File,
        includeSubtitles: Boolean,
        onFrameProgress: (Float) -> Unit
    ): Boolean {
        var codec: MediaCodec? = null
        var muxer: MediaMuxer? = null
        val style = plan.resolvedVideoStyle()
        val videoW = style.exportWidth
        val videoH = style.exportHeight
        val bitmap = Bitmap.createBitmap(videoW, videoH, Bitmap.Config.ARGB_8888)
        val bitmapCanvas = Canvas(bitmap)
        val argbPixels = IntArray(videoW * videoH)
        // Reusable bulk row buffers eliminate hundreds of thousands of per-pixel ByteBuffer.put() calls
        val yRow = ByteArray(videoW)
        val uRow = ByteArray(videoW / 2)
        val vRow = ByteArray(videoW / 2)
        val nv12Full = ByteArray((videoW * videoH * 3) / 2)

        return try {
            val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, videoW, videoH).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible)
                setInteger(MediaFormat.KEY_BIT_RATE, VIDEO_BITRATE)
                setInteger(MediaFormat.KEY_FRAME_RATE, VIDEO_FPS)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2)
            }

            codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            codec.start()

            muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var trackIndex = -1
            var muxerStarted = false
            val bufferInfo = MediaCodec.BufferInfo()

            val totalDurationSec = plan.totalDurationSeconds
            val totalFrames = totalDurationSec * VIDEO_FPS
            val frameDurationUs = 1_000_000L / VIDEO_FPS

            val sceneEnds = IntArray(plan.scenes.size)
            var acc = 0
            plan.scenes.forEachIndexed { idx, s ->
                acc += s.durationSeconds.coerceAtLeast(3)
                sceneEnds[idx] = acc
            }

            fun drainEncoder(endOfStream: Boolean) {
                while (true) {
                    val outStatus = codec.dequeueOutputBuffer(bufferInfo, if (endOfStream) 10_000L else 0L)
                    if (outStatus == MediaCodec.INFO_TRY_AGAIN_LATER) {
                        if (!endOfStream) break
                    } else if (outStatus == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        if (!muxerStarted) {
                            trackIndex = muxer.addTrack(codec.outputFormat)
                            muxer.start()
                            muxerStarted = true
                        }
                    } else if (outStatus >= 0) {
                        val encoded = codec.getOutputBuffer(outStatus)
                        if (encoded != null && bufferInfo.size > 0 && (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && muxerStarted) {
                            encoded.position(bufferInfo.offset)
                            encoded.limit(bufferInfo.offset + bufferInfo.size)
                            muxer.writeSampleData(trackIndex, encoded, bufferInfo)
                        }
                        codec.releaseOutputBuffer(outStatus, false)
                        if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
                    }
                }
            }

            var currentSceneIdx = 0
            for (f in 0 until totalFrames) {
                val timeSec = f.toFloat() / VIDEO_FPS
                while (currentSceneIdx < sceneEnds.lastIndex && timeSec >= sceneEnds[currentSceneIdx]) {
                    currentSceneIdx++
                }
                val sStart = if (currentSceneIdx == 0) 0f else sceneEnds[currentSceneIdx - 1].toFloat()
                val activeScene = plan.scenes[currentSceneIdx]
                val sceneElapsed = (timeSec - sStart).coerceAtLeast(0f)
                val lipSyncActive = sceneElapsed >= 0.05f

                if (style == VideoVisualStyle.STORYBOOK_REEL_9_16) {
                    StorybookExplainerRenderer.drawFrame(
                        canvas = bitmapCanvas,
                        width = videoW,
                        height = videoH,
                        standard = plan.standard,
                        subjectName = plan.subjectName,
                        chapterTitle = plan.chapterTitle,
                        scene = activeScene,
                        teacherGender = gender,
                        totalTimeSec = timeSec,
                        sceneElapsedSec = sceneElapsed,
                        isSpeaking = lipSyncActive,
                        showSubtitles = includeSubtitles
                    )
                } else {
                    Stage3DRenderer.drawFrame(
                        canvas = bitmapCanvas,
                        width = videoW,
                        height = videoH,
                        standard = plan.standard,
                        subjectName = plan.subjectName,
                        scene = activeScene,
                        teacherGender = gender,
                        totalTimeSec = timeSec,
                        sceneElapsedSec = sceneElapsed,
                        isSpeaking = lipSyncActive,
                        showSubtitles = includeSubtitles
                    )
                }
                bitmap.getPixels(argbPixels, 0, videoW, 0, 0, videoW, videoH)

                var inIdx = -1
                while (inIdx < 0) {
                    inIdx = codec.dequeueInputBuffer(10_000L)
                    if (inIdx < 0) drainEncoder(false)
                }

                val inputImage = codec.getInputImage(inIdx)
                if (inputImage != null) {
                    writeArgbToYuvImageFast(argbPixels, videoW, videoH, inputImage, yRow, uRow, vRow)
                    codec.queueInputBuffer(inIdx, 0, nv12Full.size, f * frameDurationUs, 0)
                } else {
                    val inBuf = codec.getInputBuffer(inIdx)
                    val byteCount = inBuf?.let { writeArgbToNv12BufferFast(argbPixels, videoW, videoH, it, nv12Full) } ?: 0
                    codec.queueInputBuffer(inIdx, 0, byteCount, f * frameDurationUs, 0)
                }

                drainEncoder(false)
                if (f % VIDEO_FPS == 0) {
                    onFrameProgress(f.toFloat() / totalFrames.coerceAtLeast(1))
                }
            }

            var eosIdx = -1
            while (eosIdx < 0) {
                eosIdx = codec.dequeueInputBuffer(10_000L)
                if (eosIdx < 0) drainEncoder(false)
            }
            codec.queueInputBuffer(eosIdx, 0, 0, totalFrames * frameDurationUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
            drainEncoder(true)

            if (muxerStarted) muxer.stop()
            muxerStarted
        } catch (e: Exception) {
            Log.e(TAG, "encodeVideoTrack exception", e)
            false
        } finally {
            bitmap.recycle()
            try { codec?.stop() } catch (_: Exception) {}
            try { codec?.release() } catch (_: Exception) {}
            try { muxer?.release() } catch (_: Exception) {}
        }
    }

    private fun writeArgbToYuvImageFast(
        argb: IntArray,
        width: Int,
        height: Int,
        image: Image,
        yRow: ByteArray,
        uRow: ByteArray,
        vRow: ByteArray
    ) {
        val planes = image.planes
        val yBuf = planes[0].buffer
        val uBuf = planes[1].buffer
        val vBuf = planes[2].buffer
        val yRowStride = planes[0].rowStride
        val yPixStride = planes[0].pixelStride
        val uRowStride = planes[1].rowStride
        val uPixStride = planes[1].pixelStride
        val vRowStride = planes[2].rowStride
        val vPixStride = planes[2].pixelStride
        val halfW = width shr 1

        if (yPixStride == 1 && uPixStride == 1 && vPixStride == 1) {
            // Fast planar I420 bulk-row path
            for (j in 0 until height) {
                val srcRow = j * width
                val evenRow = (j and 1) == 0
                for (i in 0 until width) {
                    val c = argb[srcRow + i]
                    val r = (c shr 16) and 0xFF
                    val g = (c shr 8) and 0xFF
                    val b = c and 0xFF
                    val y = ((66 * r + 129 * g + 25 * b + 128) shr 8) + 16
                    yRow[i] = y.coerceIn(0, 255).toByte()
                    if (evenRow && (i and 1) == 0) {
                        val uvCol = i shr 1
                        val u = ((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128
                        val v = ((112 * r - 94 * g - 18 * b + 128) shr 8) + 128
                        uRow[uvCol] = u.coerceIn(0, 255).toByte()
                        vRow[uvCol] = v.coerceIn(0, 255).toByte()
                    }
                }
                yBuf.position(j * yRowStride)
                yBuf.put(yRow, 0, width)
                if (evenRow) {
                    val uvRow = j shr 1
                    uBuf.position(uvRow * uRowStride)
                    uBuf.put(uRow, 0, halfW)
                    vBuf.position(uvRow * vRowStride)
                    vBuf.put(vRow, 0, halfW)
                }
            }
            return
        }

        // Semi-planar / custom stride path using bulk Y row copy + direct UV writes
        for (j in 0 until height) {
            val srcRow = j * width
            val yRowOffset = j * yRowStride
            val evenRow = (j and 1) == 0
            val uvRowOffsetU = (j shr 1) * uRowStride
            val uvRowOffsetV = (j shr 1) * vRowStride

            if (yPixStride == 1) {
                for (i in 0 until width) {
                    val c = argb[srcRow + i]
                    val r = (c shr 16) and 0xFF
                    val g = (c shr 8) and 0xFF
                    val b = c and 0xFF
                    yRow[i] = (((66 * r + 129 * g + 25 * b + 128) shr 8) + 16).coerceIn(0, 255).toByte()
                    if (evenRow && (i and 1) == 0) {
                        val uvCol = i shr 1
                        val u = (((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128).coerceIn(0, 255).toByte()
                        val v = (((112 * r - 94 * g - 18 * b + 128) shr 8) + 128).coerceIn(0, 255).toByte()
                        uBuf.put(uvRowOffsetU + uvCol * uPixStride, u)
                        vBuf.put(uvRowOffsetV + uvCol * vPixStride, v)
                    }
                }
                yBuf.position(yRowOffset)
                yBuf.put(yRow, 0, width)
            } else {
                for (i in 0 until width) {
                    val c = argb[srcRow + i]
                    val r = (c shr 16) and 0xFF
                    val g = (c shr 8) and 0xFF
                    val b = c and 0xFF
                    val y = (((66 * r + 129 * g + 25 * b + 128) shr 8) + 16).coerceIn(0, 255).toByte()
                    yBuf.put(yRowOffset + i * yPixStride, y)
                    if (evenRow && (i and 1) == 0) {
                        val uvCol = i shr 1
                        val u = (((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128).coerceIn(0, 255).toByte()
                        val v = (((112 * r - 94 * g - 18 * b + 128) shr 8) + 128).coerceIn(0, 255).toByte()
                        uBuf.put(uvRowOffsetU + uvCol * uPixStride, u)
                        vBuf.put(uvRowOffsetV + uvCol * vPixStride, v)
                    }
                }
            }
        }
    }

    private fun writeArgbToNv12BufferFast(
        argb: IntArray,
        width: Int,
        height: Int,
        buf: ByteBuffer,
        nv12: ByteArray
    ): Int {
        var yIdx = 0
        var uvIdx = width * height
        for (j in 0 until height) {
            val srcRow = j * width
            val evenRow = (j and 1) == 0
            for (i in 0 until width) {
                val c = argb[srcRow + i]
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF
                nv12[yIdx++] = (((66 * r + 129 * g + 25 * b + 128) shr 8) + 16).coerceIn(0, 255).toByte()
                if (evenRow && (i and 1) == 0) {
                    nv12[uvIdx++] = (((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128).coerceIn(0, 255).toByte()
                    nv12[uvIdx++] = (((112 * r - 94 * g - 18 * b + 128) shr 8) + 128).coerceIn(0, 255).toByte()
                }
            }
        }
        buf.clear()
        buf.put(nv12, 0, nv12.size)
        return nv12.size
    }

    private fun encodeAacAudioTrack(pcm: ShortArray, outFile: File): Boolean {
        var codec: MediaCodec? = null
        var muxer: MediaMuxer? = null
        return try {
            val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, AUDIO_SAMPLE_RATE, 1).apply {
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                setInteger(MediaFormat.KEY_BIT_RATE, AUDIO_BITRATE)
                setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384)
            }
            codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            codec.start()

            muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var trackIndex = -1
            var muxerStarted = false
            val info = MediaCodec.BufferInfo()

            var sampleCursor = 0
            val chunkSamples = 1024
            var inputDone = false

            while (true) {
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(5_000L)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            inBuf.clear()
                            if (sampleCursor >= pcm.size) {
                                codec.queueInputBuffer(
                                    inIdx,
                                    0,
                                    0,
                                    (sampleCursor * 1_000_000L) / AUDIO_SAMPLE_RATE,
                                    MediaCodec.BUFFER_FLAG_END_OF_STREAM
                                )
                                inputDone = true
                            } else {
                                val count = min(chunkSamples, pcm.size - sampleCursor)
                                inBuf.order(ByteOrder.LITTLE_ENDIAN)
                                inBuf.asShortBuffer().put(pcm, sampleCursor, count)
                                val ptsUs = (sampleCursor * 1_000_000L) / AUDIO_SAMPLE_RATE
                                codec.queueInputBuffer(inIdx, 0, count * 2, ptsUs, 0)
                                sampleCursor += count
                            }
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(info, 5_000L)
                if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    if (!muxerStarted) {
                        trackIndex = muxer.addTrack(codec.outputFormat)
                        muxer.start()
                        muxerStarted = true
                    }
                } else if (outIdx >= 0) {
                    val outBuf = codec.getOutputBuffer(outIdx)
                    if (outBuf != null && info.size > 0 && (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && muxerStarted) {
                        outBuf.position(info.offset)
                        outBuf.limit(info.offset + info.size)
                        muxer.writeSampleData(trackIndex, outBuf, info)
                    }
                    codec.releaseOutputBuffer(outIdx, false)
                    if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
                }
            }
            if (muxerStarted) muxer.stop()
            muxerStarted && outFile.exists() && outFile.length() > 256L
        } catch (e: Exception) {
            Log.e(TAG, "encodeAacAudioTrack exception", e)
            false
        } finally {
            try { codec?.stop() } catch (_: Exception) {}
            try { codec?.release() } catch (_: Exception) {}
            try { muxer?.release() } catch (_: Exception) {}
        }
    }

    private fun findTrackIndexByPrefix(extractor: MediaExtractor, prefix: String): Int {
        for (i in 0 until extractor.trackCount) {
            val mime = extractor.getTrackFormat(i).getString(MediaFormat.KEY_MIME) ?: continue
            if (mime.startsWith(prefix)) return i
        }
        return -1
    }

    private fun muxVideoAndAudio(videoFile: File, audioFile: File, outFile: File): Boolean {
        val vidExt = MediaExtractor()
        val audExt = MediaExtractor()
        var muxer: MediaMuxer? = null
        return try {
            vidExt.setDataSource(videoFile.absolutePath)
            audExt.setDataSource(audioFile.absolutePath)
            val vSrcTrack = findTrackIndexByPrefix(vidExt, "video/")
            val aSrcTrack = findTrackIndexByPrefix(audExt, "audio/")
            if (vSrcTrack < 0 || aSrcTrack < 0) {
                Log.e(TAG, "Missing track during mux: vSrc=$vSrcTrack aSrc=$aSrcTrack")
                return false
            }

            muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val vDstTrack = muxer.addTrack(vidExt.getTrackFormat(vSrcTrack))
            val aDstTrack = muxer.addTrack(audExt.getTrackFormat(aSrcTrack))
            vidExt.selectTrack(vSrcTrack)
            audExt.selectTrack(aSrcTrack)

            muxer.start()

            val buf = ByteBuffer.allocate(512 * 1024)
            val info = MediaCodec.BufferInfo()
            var vTime = vidExt.sampleTime
            var aTime = audExt.sampleTime
            var vDone = vTime < 0
            var aDone = aTime < 0
            var videoSamples = 0
            var audioSamples = 0

            // Interleave video and audio samples chronologically for reliable ExoPlayer playback
            while (!vDone || !aDone) {
                val writeVideo = !vDone && (aDone || vTime <= aTime)
                val ext = if (writeVideo) vidExt else audExt
                val dstTrack = if (writeVideo) vDstTrack else aDstTrack
                buf.clear()
                val sampleSize = ext.readSampleData(buf, 0)
                if (sampleSize < 0) {
                    if (writeVideo) vDone = true else aDone = true
                    continue
                }
                info.offset = 0
                info.size = sampleSize
                info.presentationTimeUs = ext.sampleTime.coerceAtLeast(0L)
                info.flags = ext.sampleFlags
                muxer.writeSampleData(dstTrack, buf, info)
                if (writeVideo) {
                    videoSamples++
                    vDone = !vidExt.advance()
                    vTime = if (vDone) -1L else vidExt.sampleTime
                } else {
                    audioSamples++
                    aDone = !audExt.advance()
                    aTime = if (aDone) -1L else audExt.sampleTime
                }
            }

            muxer.stop()
            Log.d(TAG, "Muxed interleaved MP4: videoSamples=$videoSamples, audioSamples=$audioSamples")
            videoSamples > 0 && audioSamples > 0
        } catch (e: Exception) {
            Log.e(TAG, "muxVideoAndAudio exception", e)
            false
        } finally {
            try { vidExt.release() } catch (_: Exception) {}
            try { audExt.release() } catch (_: Exception) {}
            try { muxer?.release() } catch (_: Exception) {}
        }
    }
}
