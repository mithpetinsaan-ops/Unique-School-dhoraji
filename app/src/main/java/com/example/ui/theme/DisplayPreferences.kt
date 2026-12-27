package com.example.ui.theme

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class AppDisplaySettings(
    val darkModeEnabled: Boolean = false,
    val fontScale: Float = 1.0f,
    val boardExamDateIso: String = "2027-03-11",
    val weeklyQuizGoal: Int = 5,
    val weeklyTaskGoal: Int = 10,
    val autoSyncEnabled: Boolean = true,
    val isParentMode: Boolean = false
)

/**
 * Persistent app-wide display comfort, weekly study goals, role mode, auto-sync & Board Exam target date store (API 24-safe Calendar math).
 */
object DisplayPreferences {
    private const val PREFS_NAME = "sarthi_display_prefs"
    private const val KEY_DARK_MODE = "dark_mode_enabled"
    private const val KEY_FONT_SCALE = "reading_font_scale"
    private const val KEY_BOARD_DATE = "board_exam_date_iso"
    private const val KEY_WEEKLY_QUIZ_GOAL = "weekly_quiz_goal"
    private const val KEY_WEEKLY_TASK_GOAL = "weekly_task_goal"
    private const val KEY_AUTO_SYNC = "cloud_auto_sync_enabled"
    private const val KEY_PARENT_MODE = "is_parent_mode"

    val availableFontScales = listOf(
        0.90f to "નાનું",
        1.00f to "સામાન્ય",
        1.12f to "મોટું",
        1.25f to "ખૂબ મોટું"
    )

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(context: Context): AppDisplaySettings {
        val p = prefs(context)
        return AppDisplaySettings(
            darkModeEnabled = p.getBoolean(KEY_DARK_MODE, false),
            fontScale = p.getFloat(KEY_FONT_SCALE, 1.0f).coerceIn(0.85f, 1.35f),
            boardExamDateIso = p.getString(KEY_BOARD_DATE, "2027-03-11") ?: "2027-03-11",
            weeklyQuizGoal = p.getInt(KEY_WEEKLY_QUIZ_GOAL, 5).coerceIn(1, 30),
            weeklyTaskGoal = p.getInt(KEY_WEEKLY_TASK_GOAL, 10).coerceIn(1, 50),
            autoSyncEnabled = p.getBoolean(KEY_AUTO_SYNC, true),
            isParentMode = p.getBoolean(KEY_PARENT_MODE, false)
        )
    }

    fun save(context: Context, settings: AppDisplaySettings) {
        prefs(context).edit()
            .putBoolean(KEY_DARK_MODE, settings.darkModeEnabled)
            .putFloat(KEY_FONT_SCALE, settings.fontScale.coerceIn(0.85f, 1.35f))
            .putString(KEY_BOARD_DATE, settings.boardExamDateIso.trim().ifBlank { "2027-03-11" })
            .putInt(KEY_WEEKLY_QUIZ_GOAL, settings.weeklyQuizGoal.coerceIn(1, 30))
            .putInt(KEY_WEEKLY_TASK_GOAL, settings.weeklyTaskGoal.coerceIn(1, 50))
            .putBoolean(KEY_AUTO_SYNC, settings.autoSyncEnabled)
            .putBoolean(KEY_PARENT_MODE, settings.isParentMode)
            .apply()
    }

    fun daysUntilBoardExam(targetDateIso: String, nowMillis: Long = System.currentTimeMillis()): Int {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            val parsed = sdf.parse(targetDateIso.trim()) ?: return 0
            val todayCal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val targetCal = Calendar.getInstance().apply {
                time = parsed
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val diffMillis = targetCal.timeInMillis - todayCal.timeInMillis
            (diffMillis / (24L * 60L * 60L * 1000L)).toInt().coerceAtLeast(0)
        } catch (_: Exception) {
            0
        }
    }

    fun formatDisplayDateGujarati(targetDateIso: String): String {
        return try {
            val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            val outFmt = SimpleDateFormat("dd MMM yyyy", Locale.US)
            val d = inFmt.parse(targetDateIso.trim()) ?: return targetDateIso
            outFmt.format(d)
        } catch (_: Exception) {
            targetDateIso
        }
    }
}
