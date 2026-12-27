package com.example.ai3d

import android.content.Context
import com.example.data.model.Chapter
import com.example.data.model.Subject
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

data class Ai3dBookmark(
    val id: String = UUID.randomUUID().toString(),
    val episodeKey: String,
    val episodeIndex: Int,
    val timestampSeconds: Int,
    val noteText: String,
    val subjectId: String = "",
    val chapterId: String = "",
    val chapterTitle: String = "",
    val courseModeId: String = "full_chapter"
)

data class Ai3dAudioComfortPrefs(
    val playbackSpeed: Float = 1.0f,
    val bgmVolume: Float = 0.35f,
    val calmPausesEnabled: Boolean = true,
    val audioOnlyMode: Boolean = false
)

data class Ai3dLastWatchedState(
    val standard: String,
    val subjectId: String,
    val chapterId: String,
    val chapterTitle: String,
    val courseModeId: String,
    val episodeIndex: Int,
    val positionSec: Int,
    val teacherId: String
)

data class Ai3dProgressSummary(
    val streakDays: Int,
    val completedEpisodesCount: Int,
    val masteredCoursesCount: Int,
    val bestMcqPercent: Int,
    val totalBookmarks: Int
)

/**
 * Lightweight persistent store for Full-Chapter 3D Course UX & cross-screen links:
 * - Completed episode tracking & daily study streaks (API 24-safe Calendar math)
 * - Resume from last watched second per episode + global Continue Watching target
 * - Timestamped bookmarks & personal notes per part (also surfaced in Study Materials)
 * - Chapter MCQ best scores & board readiness meter calculation
 * - Long-listening audio comfort settings (speed, BGM volume, calm pauses, audio-only mode)
 */
object Ai3dCoursePreferences {

    private const val PREFS_NAME = "sarthi_ai3d_course_prefs"
    private const val KEY_COMPLETED = "completed_ep_keys"
    private const val KEY_RESUME_MAP = "resume_positions_json"
    private const val KEY_BOOKMARKS = "course_bookmarks_json"
    private const val KEY_SPEED = "audio_speed"
    private const val KEY_BGM_VOL = "audio_bgm_volume"
    private const val KEY_CALM_PAUSE = "audio_calm_pauses"
    private const val KEY_AUDIO_ONLY = "audio_only_mode"
    private const val KEY_LAST_WATCHED = "last_watched_json"
    private const val KEY_STREAK_DAYS = "study_streak_days"
    private const val KEY_LAST_STUDY_DATE = "last_study_date_iso"
    private const val KEY_MCQ_BEST_MAP = "chapter_mcq_best_json"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun formatClock(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return "%d:%02d".format(mins, secs)
    }

    fun formatBytesReadable(bytes: Long): String {
        val safe = bytes.coerceAtLeast(0L)
        return when {
            safe >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB", safe / (1024.0 * 1024.0))
            safe >= 1024L -> "${safe / 1024L} KB"
            else -> "$safe B"
        }
    }

    fun todayIsoDate(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun yesterdayIsoDate(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -1)
        }
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun computeUpdatedStreak(
        previousDateIso: String?,
        previousStreak: Int,
        todayIso: String,
        yesterdayIso: String
    ): Int {
        if (previousDateIso.isNullOrBlank()) return 1
        return when (previousDateIso) {
            todayIso -> previousStreak.coerceAtLeast(1)
            yesterdayIso -> previousStreak.coerceAtLeast(0) + 1
            else -> 1
        }
    }

    fun computeReadinessPercent(
        completedEpisodes: Int,
        totalEpisodes: Int,
        bestMcqPercent: Int
    ): Int {
        val safeTotal = totalEpisodes.coerceAtLeast(1)
        val watchRatio = (completedEpisodes.coerceIn(0, safeTotal).toFloat() / safeTotal.toFloat())
        val mcqRatio = (bestMcqPercent.coerceIn(0, 100) / 100f)
        // 60% weight on watching chapter parts + 40% weight on MCQ mastery
        return ((watchRatio * 60f) + (mcqRatio * 40f)).toInt().coerceIn(0, 100)
    }

    fun findBestMatchingChapterForText(subject: Subject, wrongTextCombined: String): Chapter? {
        if (subject.chapters.isEmpty()) return null
        val haystack = wrongTextCombined.lowercase(Locale.ROOT)
        if (haystack.isBlank()) return subject.chapters.first()
        var bestChapter: Chapter? = null
        var bestScore = 0
        subject.chapters.forEach { ch ->
            var score = 0
            val titleTokens = ch.title.lowercase(Locale.ROOT)
                .split(Regex("[\\s,.:;()\\-–—]+"))
                .filter { it.length >= 3 }
            titleTokens.forEach { tok -> if (haystack.contains(tok)) score += 3 }
            ch.topics.forEach { topic ->
                val topicTokens = topic.name.lowercase(Locale.ROOT)
                    .split(Regex("[\\s,.:;()\\-–—]+"))
                    .filter { it.length >= 3 }
                topicTokens.forEach { tok -> if (haystack.contains(tok)) score += 2 }
            }
            if (score > bestScore) {
                bestScore = score
                bestChapter = ch
            }
        }
        return bestChapter ?: subject.chapters.first()
    }

    fun recordStudyActivity(context: Context, nowMillis: Long = System.currentTimeMillis()): Int {
        val p = prefs(context)
        val today = todayIsoDate(nowMillis)
        val yesterday = yesterdayIsoDate(nowMillis)
        val prevDate = p.getString(KEY_LAST_STUDY_DATE, null)
        val prevStreak = p.getInt(KEY_STREAK_DAYS, 0)
        val updated = computeUpdatedStreak(prevDate, prevStreak, today, yesterday)
        p.edit()
            .putString(KEY_LAST_STUDY_DATE, today)
            .putInt(KEY_STREAK_DAYS, updated)
            .apply()
        return updated
    }

    fun loadCurrentStreakDays(context: Context, nowMillis: Long = System.currentTimeMillis()): Int {
        val p = prefs(context)
        val lastDate = p.getString(KEY_LAST_STUDY_DATE, null) ?: return 0
        val stored = p.getInt(KEY_STREAK_DAYS, 0)
        val today = todayIsoDate(nowMillis)
        val yesterday = yesterdayIsoDate(nowMillis)
        return if (lastDate == today || lastDate == yesterday) stored.coerceAtLeast(1) else 0
    }

    fun loadLastWatched(context: Context): Ai3dLastWatchedState? {
        val raw = prefs(context).getString(KEY_LAST_WATCHED, null) ?: return null
        return try {
            val o = JSONObject(raw)
            val std = o.optString("standard", "")
            val subId = o.optString("subjectId", "")
            val chId = o.optString("chapterId", "")
            if (subId.isBlank() || chId.isBlank()) return null
            Ai3dLastWatchedState(
                standard = std,
                subjectId = subId,
                chapterId = chId,
                chapterTitle = o.optString("chapterTitle", ""),
                courseModeId = o.optString("courseModeId", Ai3dCourseMode.FULL_CHAPTER.id),
                episodeIndex = o.optInt("episodeIndex", 0).coerceAtLeast(0),
                positionSec = o.optInt("positionSec", 0).coerceAtLeast(0),
                teacherId = o.optString("teacherId", "BOY")
            )
        } catch (_: Exception) {
            null
        }
    }

    fun saveLastWatched(context: Context, state: Ai3dLastWatchedState) {
        val obj = JSONObject().apply {
            put("standard", state.standard)
            put("subjectId", state.subjectId)
            put("chapterId", state.chapterId)
            put("chapterTitle", state.chapterTitle)
            put("courseModeId", state.courseModeId)
            put("episodeIndex", state.episodeIndex)
            put("positionSec", state.positionSec.coerceAtLeast(0))
            put("teacherId", state.teacherId)
        }
        prefs(context).edit().putString(KEY_LAST_WATCHED, obj.toString()).apply()
    }

    fun loadChapterMcqBestScores(context: Context): Map<String, Int> {
        val raw = prefs(context).getString(KEY_MCQ_BEST_MAP, null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val map = mutableMapOf<String, Int>()
            val it = obj.keys()
            while (it.hasNext()) {
                val k = it.next()
                map[k] = obj.optInt(k, 0).coerceIn(0, 100)
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveChapterMcqBestScore(context: Context, courseOrChapterKey: String, score: Int, total: Int): Map<String, Int> {
        val current = loadChapterMcqBestScores(context).toMutableMap()
        val pct = if (total > 0) ((score * 100f) / total).toInt().coerceIn(0, 100) else 0
        val prev = current[courseOrChapterKey] ?: 0
        if (pct >= prev) {
            current[courseOrChapterKey] = pct
            val obj = JSONObject()
            current.forEach { (k, v) -> obj.put(k, v) }
            prefs(context).edit().putString(KEY_MCQ_BEST_MAP, obj.toString()).apply()
        }
        return current
    }

    fun loadProgressSummary(context: Context): Ai3dProgressSummary {
        val completed = loadCompletedKeys(context)
        val mcqMap = loadChapterMcqBestScores(context)
        val bookmarks = loadBookmarks(context)
        val mastered = mcqMap.count { it.value >= 60 }
        val bestMcq = mcqMap.values.maxOrNull() ?: 0
        return Ai3dProgressSummary(
            streakDays = loadCurrentStreakDays(context),
            completedEpisodesCount = completed.size,
            masteredCoursesCount = mastered,
            bestMcqPercent = bestMcq,
            totalBookmarks = bookmarks.size
        )
    }

    fun loadCompletedKeys(context: Context): Set<String> {
        return prefs(context).getStringSet(KEY_COMPLETED, emptySet())?.toSet() ?: emptySet()
    }

    fun saveCompletedKeys(context: Context, keys: Set<String>) {
        prefs(context).edit().putStringSet(KEY_COMPLETED, keys).apply()
    }

    fun loadResumePositions(context: Context): Map<String, Int> {
        val raw = prefs(context).getString(KEY_RESUME_MAP, null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val map = mutableMapOf<String, Int>()
            val it = obj.keys()
            while (it.hasNext()) {
                val k = it.next()
                map[k] = obj.optInt(k, 0).coerceAtLeast(0)
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveResumePosition(context: Context, episodeKey: String, positionSeconds: Int, currentMap: Map<String, Int>): Map<String, Int> {
        val updated = currentMap.toMutableMap()
        if (positionSeconds <= 2) {
            updated.remove(episodeKey)
        } else {
            updated[episodeKey] = positionSeconds
        }
        val obj = JSONObject()
        updated.forEach { (k, v) -> obj.put(k, v) }
        prefs(context).edit().putString(KEY_RESUME_MAP, obj.toString()).apply()
        return updated
    }

    fun loadBookmarks(context: Context): List<Ai3dBookmark> {
        val raw = prefs(context).getString(KEY_BOOKMARKS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<Ai3dBookmark>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                list.add(
                    Ai3dBookmark(
                        id = o.optString("id", UUID.randomUUID().toString()),
                        episodeKey = o.optString("episodeKey", ""),
                        episodeIndex = o.optInt("episodeIndex", 0),
                        timestampSeconds = o.optInt("timestampSeconds", 0).coerceAtLeast(0),
                        noteText = o.optString("noteText", ""),
                        subjectId = o.optString("subjectId", ""),
                        chapterId = o.optString("chapterId", ""),
                        chapterTitle = o.optString("chapterTitle", ""),
                        courseModeId = o.optString("courseModeId", Ai3dCourseMode.FULL_CHAPTER.id)
                    )
                )
            }
            list.sortedBy { it.timestampSeconds }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveBookmarks(context: Context, bookmarks: List<Ai3dBookmark>) {
        val arr = JSONArray()
        bookmarks.forEach { bm ->
            arr.put(
                JSONObject().apply {
                    put("id", bm.id)
                    put("episodeKey", bm.episodeKey)
                    put("episodeIndex", bm.episodeIndex)
                    put("timestampSeconds", bm.timestampSeconds)
                    put("noteText", bm.noteText)
                    put("subjectId", bm.subjectId)
                    put("chapterId", bm.chapterId)
                    put("chapterTitle", bm.chapterTitle)
                    put("courseModeId", bm.courseModeId)
                }
            )
        }
        prefs(context).edit().putString(KEY_BOOKMARKS, arr.toString()).apply()
    }

    fun loadAudioComfortPrefs(context: Context): Ai3dAudioComfortPrefs {
        val p = prefs(context)
        return Ai3dAudioComfortPrefs(
            playbackSpeed = p.getFloat(KEY_SPEED, 1.0f).coerceIn(0.75f, 2.0f),
            bgmVolume = p.getFloat(KEY_BGM_VOL, 0.35f).coerceIn(0f, 1f),
            calmPausesEnabled = p.getBoolean(KEY_CALM_PAUSE, true),
            audioOnlyMode = p.getBoolean(KEY_AUDIO_ONLY, false)
        )
    }

    fun saveAudioComfortPrefs(context: Context, comfort: Ai3dAudioComfortPrefs) {
        prefs(context).edit()
            .putFloat(KEY_SPEED, comfort.playbackSpeed.coerceIn(0.75f, 2.0f))
            .putFloat(KEY_BGM_VOL, comfort.bgmVolume.coerceIn(0f, 1f))
            .putBoolean(KEY_CALM_PAUSE, comfort.calmPausesEnabled)
            .putBoolean(KEY_AUDIO_ONLY, comfort.audioOnlyMode)
            .apply()
    }
}
