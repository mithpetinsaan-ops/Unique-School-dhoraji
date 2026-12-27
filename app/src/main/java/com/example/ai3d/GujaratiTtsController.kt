package com.example.ai3d

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.data.model.TeacherGender
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Free on-device Android TextToSpeech manager tuned for Gujarati (gu-IN) narration,
 * boy/girl teacher pitch profiles, live lip-sync callbacks, and fast WAV synthesis for MP4 export.
 */
class GujaratiTtsController(context: Context) {

    companion object {
        private const val TAG = "GujaratiTts"
    }

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null

    @Volatile
    private var isReady = false

    @Volatile
    var activeLanguageLabel: String = ""
        private set

    private val _statusText = MutableStateFlow("TTS શરૂ થઈ રહ્યું છે...")
    val statusText: StateFlow<String> = _statusText.asStateFlow()

    private val _speechWordProgress = MutableStateFlow(-1f)
    val speechWordProgress: StateFlow<Float> = _speechWordProgress.asStateFlow()

    @Volatile
    private var lastUtteranceCharLen: Int = 1

    @Volatile
    var isGujaratiVoiceAvailable: Boolean = false
        private set

    /**
     * Cached probe result for offline synthesizeToFile() so slow/unsupported TTS engines
     * don't stall every scene during MP4 export.
     */
    @Volatile
    var offlineSynthSupported: Boolean? = null
        private set

    private val readySignal = CompletableDeferred<Boolean>()

    @Volatile
    var isSpeakingNow: Boolean = false
        private set

    @Volatile
    private var activeLiveUtteranceId: String? = null
    private var onStartCallback: (() -> Unit)? = null
    private var onDoneCallback: (() -> Unit)? = null
    private val synthLatches = ConcurrentHashMap<String, CompletableDeferred<Boolean>>()

    init {
        initEngine()
    }

    private fun initEngine() {
        try {
            tts = TextToSpeech(appContext) { status ->
                val ok = status == TextToSpeech.SUCCESS
                if (ok) {
                    configureAudioAttributes()
                    selectBestLanguageAndVoice()
                    tts?.setSpeechRate(0.96f)
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            if (utteranceId != null && utteranceId == activeLiveUtteranceId) {
                                isSpeakingNow = true
                                _speechWordProgress.value = 0f
                                onStartCallback?.invoke()
                            }
                        }

                        override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
                            if (utteranceId != null && utteranceId == activeLiveUtteranceId && lastUtteranceCharLen > 0) {
                                _speechWordProgress.value = (start.toFloat() / lastUtteranceCharLen).coerceIn(0f, 1f)
                            }
                        }

                        override fun onDone(utteranceId: String?) {
                            if (utteranceId != null) {
                                synthLatches.remove(utteranceId)?.complete(true)
                            }
                            if (utteranceId != null && utteranceId == activeLiveUtteranceId) {
                                isSpeakingNow = false
                                _speechWordProgress.value = -1f
                                activeLiveUtteranceId = null
                                onDoneCallback?.invoke()
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            Log.w(TAG, "TTS error for utterance=$utteranceId")
                            if (utteranceId != null) {
                                synthLatches.remove(utteranceId)?.complete(false)
                            }
                            if (utteranceId != null && utteranceId == activeLiveUtteranceId) {
                                isSpeakingNow = false
                                _speechWordProgress.value = -1f
                                activeLiveUtteranceId = null
                                onDoneCallback?.invoke()
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            Log.w(TAG, "TTS error code=$errorCode for utterance=$utteranceId")
                            if (utteranceId != null) {
                                synthLatches.remove(utteranceId)?.complete(false)
                            }
                            if (utteranceId != null && utteranceId == activeLiveUtteranceId) {
                                isSpeakingNow = false
                                _speechWordProgress.value = -1f
                                activeLiveUtteranceId = null
                                onDoneCallback?.invoke()
                            }
                        }
                    })
                } else {
                    activeLanguageLabel = "TTS બંધ"
                    _statusText.value = "TTS ઉપલબ્ધ નથી (BGM ચાલુ)"
                    Log.w(TAG, "TextToSpeech init failed with status=$status")
                }
                isReady = ok
                if (!readySignal.isCompleted) readySignal.complete(ok)
            }
        } catch (e: Exception) {
            Log.e(TAG, "TextToSpeech constructor threw exception", e)
            isReady = false
            activeLanguageLabel = "TTS બંધ"
            _statusText.value = "TTS ઉપલબ્ધ નથી (BGM ચાલુ)"
            if (!readySignal.isCompleted) readySignal.complete(false)
        }
    }

    fun reinitialize() {
        try {
            stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        isReady = false
        offlineSynthSupported = null
        _statusText.value = "TTS ફરી ચેક થઈ રહ્યું છે..."
        initEngine()
    }

    private fun configureAudioAttributes() {
        try {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            tts?.setAudioAttributes(attrs)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to set TTS AudioAttributes", e)
        }
    }

    private fun isVoiceActuallyInstalled(voice: Voice): Boolean {
        val features = voice.features ?: return true
        return !features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
    }

    private fun selectBestLanguageAndVoice() {
        val engine = tts ?: return
        val allVoices = try {
            engine.voices.orEmpty()
        } catch (_: Exception) {
            emptySet()
        }
        Log.d(TAG, "Available TTS voices count=${allVoices.size}")

        val candidates = listOf(
            Locale.forLanguageTag("gu-IN") to "ગુજરાતી",
            Locale.forLanguageTag("hi-IN") to "હિન્દી",
            Locale.ENGLISH to "English"
        )
        for ((locale, label) in candidates) {
            try {
                val installedMatch = allVoices
                    .filter {
                        it.locale.language.equals(locale.language, ignoreCase = true) &&
                            isVoiceActuallyInstalled(it)
                    }
                    .minByOrNull { if (it.isNetworkConnectionRequired) 1 else 0 }

                val res = engine.setLanguage(locale)
                val langReportedAvailable = res != TextToSpeech.LANG_MISSING_DATA &&
                    res != TextToSpeech.LANG_NOT_SUPPORTED

                if (installedMatch != null || langReportedAvailable) {
                    if (installedMatch != null && !installedMatch.isNetworkConnectionRequired) {
                        engine.voice = installedMatch
                    }
                    activeLanguageLabel = label
                    isGujaratiVoiceAvailable = locale.language.equals("gu", ignoreCase = true)
                    _statusText.value = if (isGujaratiVoiceAvailable) {
                        "અવાજ: ગુજરાતી"
                    } else {
                        "અવાજ: $label (ગુજરાતી પેક નથી)"
                    }
                    Log.d(
                        TAG,
                        "TTS selected: $label (res=$res, voice=${installedMatch?.name ?: "default"}, offline=${installedMatch?.isNetworkConnectionRequired == false})"
                    )
                    return
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed selecting TTS locale $locale", e)
            }
        }
        val fallbackLabel = engine.defaultVoice?.locale?.displayLanguage ?: "Default"
        activeLanguageLabel = fallbackLabel
        isGujaratiVoiceAvailable = false
        _statusText.value = "ગુજરાતી TTS પેક નથી (BGM ચાલુ)"
        Log.w(TAG, "No gu/hi/en TTS pack ready; using default voice: $fallbackLabel")
    }

    @Volatile
    var speedMultiplier: Float = 1.0f
        private set

    fun setSpeedMultiplier(multiplier: Float) {
        speedMultiplier = multiplier.coerceIn(0.6f, 2.0f)
    }

    suspend fun awaitReady(timeoutMs: Long = 2000L): Boolean {
        if (isReady) return true
        return withTimeoutOrNull(timeoutMs) { readySignal.await() } ?: isReady
    }

    fun applyTeacherVoice(gender: TeacherGender) {
        if (!isReady) return
        val pitch = if (gender == TeacherGender.BOY) 0.92f else 1.15f
        val baseRate = if (gender == TeacherGender.BOY) 0.96f else 0.99f
        val effectiveRate = (baseRate * speedMultiplier).coerceIn(0.55f, 2.1f)
        try {
            tts?.setPitch(pitch)
            tts?.setSpeechRate(effectiveRate)
        } catch (_: Exception) {
        }
    }

    private fun buildSpeakParams(): Bundle {
        return Bundle().apply {
            putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC)
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
    }

    fun speak(
        text: String,
        gender: TeacherGender,
        onStarted: () -> Unit = {},
        onFinished: () -> Unit = {}
    ) {
        if (!isReady || text.isBlank()) {
            Log.w(TAG, "speak skipped: isReady=$isReady blank=${text.isBlank()}")
            onFinished()
            return
        }
        applyTeacherVoice(gender)
        val id = "live_${UUID.randomUUID()}"
        activeLiveUtteranceId = id
        lastUtteranceCharLen = text.length.coerceAtLeast(1)
        _speechWordProgress.value = 0f
        onStartCallback = onStarted
        onDoneCallback = onFinished
        try {
            val res = tts?.speak(text, TextToSpeech.QUEUE_FLUSH, buildSpeakParams(), id)
            if (res != TextToSpeech.SUCCESS) {
                Log.w(TAG, "tts.speak returned $res")
                isSpeakingNow = false
                _speechWordProgress.value = -1f
                activeLiveUtteranceId = null
                onFinished()
            }
        } catch (e: Exception) {
            Log.e(TAG, "tts.speak threw exception", e)
            isSpeakingNow = false
            _speechWordProgress.value = -1f
            activeLiveUtteranceId = null
            onFinished()
        }
    }

    fun stop() {
        activeLiveUtteranceId = null
        isSpeakingNow = false
        _speechWordProgress.value = -1f
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    suspend fun synthesizeToWav(
        text: String,
        gender: TeacherGender,
        outFile: File,
        timeoutMs: Long = 2800L
    ): Boolean {
        if (offlineSynthSupported == false) return false
        if (!awaitReady(1500L) || !isReady || text.isBlank()) {
            offlineSynthSupported = false
            return false
        }
        applyTeacherVoice(gender)
        val id = "synth_${UUID.randomUUID()}"
        val deferred = CompletableDeferred<Boolean>()
        synthLatches[id] = deferred
        return try {
            // Keep synthesizeToFile bundle clean (some TTS engines reject KEY_PARAM_STREAM here)
            val res = tts?.synthesizeToFile(text, Bundle(), outFile, id)
            if (res != TextToSpeech.SUCCESS) {
                Log.w(TAG, "synthesizeToFile returned $res")
                synthLatches.remove(id)
                offlineSynthSupported = false
                return false
            }
            val ok = withTimeoutOrNull(timeoutMs) { deferred.await() } ?: false
            synthLatches.remove(id)
            val valid = ok && outFile.exists() && outFile.length() > 512L
            if (!valid && offlineSynthSupported == null) {
                Log.w(TAG, "Offline TTS WAV synthesis unavailable/timed out (${timeoutMs}ms); live TTS will handle narration")
                offlineSynthSupported = false
            } else if (valid) {
                offlineSynthSupported = true
            }
            valid
        } catch (e: Exception) {
            Log.e(TAG, "synthesizeToWav failed", e)
            synthLatches.remove(id)
            offlineSynthSupported = false
            false
        }
    }

    fun resetOfflineSynthProbe() {
        offlineSynthSupported = null
    }

    fun shutdown() {
        try {
            stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
    }
}
