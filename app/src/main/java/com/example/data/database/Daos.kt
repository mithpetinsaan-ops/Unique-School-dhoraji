package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SarthiDao {
    
    // --- Schedule Items ---
    @Query("SELECT * FROM schedule_items ORDER BY id ASC")
    fun getAllScheduleItems(): Flow<List<ScheduleItem>>

    @Query("SELECT * FROM schedule_items WHERE dayOfWeek = :day ORDER BY id ASC")
    fun getScheduleForDay(day: String): Flow<List<ScheduleItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduleItem(item: ScheduleItem)

    @Update
    suspend fun updateScheduleItem(item: ScheduleItem)

    @Query("DELETE FROM schedule_items WHERE id = :id")
    suspend fun deleteScheduleItemById(id: Int)

    @Query("UPDATE schedule_items SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun updateCompletionStatus(id: Int, isCompleted: Boolean)

    // --- Quiz Results ---
    @Query("SELECT * FROM quiz_results ORDER BY timestamp DESC")
    fun getAllQuizResults(): Flow<List<QuizResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizResult(result: QuizResult)

    // --- Bookmarked Topics ---
    @Query("SELECT * FROM bookmarked_topics ORDER BY timestamp DESC")
    fun getAllBookmarkedTopics(): Flow<List<BookmarkedTopic>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkedTopic)

    @Query("DELETE FROM bookmarked_topics WHERE subject = :subject AND chapterName = :chapterName AND topicName = :topicName")
    suspend fun deleteBookmark(subject: String, chapterName: String, topicName: String)

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarked_topics WHERE subject = :subject AND chapterName = :chapterName AND topicName = :topicName LIMIT 1)")
    suspend fun isBookmarked(subject: String, chapterName: String, topicName: String): Boolean

    // --- User Accounts ---
    @Query("SELECT * FROM user_accounts WHERE phoneNumber = :phoneNumber LIMIT 1")
    suspend fun getUserAccount(phoneNumber: String): UserAccount?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserAccount(user: UserAccount)

    @Query("DELETE FROM user_accounts WHERE phoneNumber = :phoneNumber")
    suspend fun deleteUserAccount(phoneNumber: String)

    // --- Active Session ---
    @Query("SELECT * FROM active_session WHERE id = 1 LIMIT 1")
    fun getActiveSessionFlow(): Flow<ActiveSession?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActiveSession(session: ActiveSession)

    @Query("DELETE FROM active_session")
    suspend fun clearActiveSession()

    // --- Doubt Messages (Chat History) ---
    @Query("SELECT * FROM doubt_messages ORDER BY id ASC")
    fun getAllDoubtMessages(): Flow<List<DoubtMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoubtMessage(message: DoubtMessage): Long

    @Query("DELETE FROM doubt_messages")
    suspend fun clearAllDoubtMessages()

    @Query("DELETE FROM doubt_messages WHERE id = :id")
    suspend fun deleteDoubtMessageById(id: Int)

    // --- Parent Settings & Monitoring ---
    @Query("SELECT * FROM parent_settings WHERE id = 1 LIMIT 1")
    fun getParentSettingsFlow(): Flow<ParentSettings?>

    @Query("SELECT * FROM parent_settings WHERE id = 1 LIMIT 1")
    suspend fun getParentSettings(): ParentSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParentSettings(settings: ParentSettings)

    // --- Parent Alert Logs ---
    @Query("SELECT * FROM parent_alert_logs ORDER BY timestamp DESC")
    fun getAllParentAlertLogs(): Flow<List<ParentAlertLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParentAlertLog(log: ParentAlertLog): Long

    @Query("DELETE FROM parent_alert_logs")
    suspend fun clearAllParentAlertLogs()

    // --- Downloaded Study Materials (Offline Room Database Caching) ---
    @Query("SELECT * FROM downloaded_materials ORDER BY downloadedAt DESC")
    fun getAllDownloadedMaterials(): Flow<List<DownloadedMaterial>>

    @Query("SELECT * FROM downloaded_materials WHERE subjectId = :subjectId ORDER BY chapterId, topicId ASC")
    fun getDownloadedMaterialsForSubject(subjectId: String): Flow<List<DownloadedMaterial>>

    @Query("SELECT * FROM downloaded_materials WHERE chapterId = :chapterId")
    fun getDownloadedMaterialsForChapter(chapterId: String): Flow<List<DownloadedMaterial>>

    @Query("SELECT EXISTS(SELECT 1 FROM downloaded_materials WHERE id = :id LIMIT 1)")
    suspend fun isMaterialDownloaded(id: String): Boolean

    @Query("SELECT id FROM downloaded_materials")
    fun getAllDownloadedIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownloadedMaterial(material: DownloadedMaterial)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownloadedMaterials(materials: List<DownloadedMaterial>)

    @Query("DELETE FROM downloaded_materials WHERE id = :id")
    suspend fun deleteDownloadedMaterialById(id: String)

    @Query("DELETE FROM downloaded_materials WHERE chapterId = :chapterId")
    suspend fun deleteDownloadedMaterialsByChapter(chapterId: String)

    @Query("DELETE FROM downloaded_materials WHERE subjectId = :subjectId")
    suspend fun deleteDownloadedMaterialsBySubject(subjectId: String)

    @Query("DELETE FROM downloaded_materials")
    suspend fun clearAllDownloadedMaterials()

    // --- AI 3D Learning Lessons & Rendered Videos ---
    @Query("SELECT * FROM ai_3d_lessons ORDER BY generatedAt DESC")
    fun getAllAi3dLessons(): Flow<List<Ai3dLessonRecord>>

    @Query("SELECT * FROM ai_3d_lessons WHERE lessonKey = :lessonKey LIMIT 1")
    suspend fun getAi3dLesson(lessonKey: String): Ai3dLessonRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAi3dLesson(lesson: Ai3dLessonRecord)

    @Query("DELETE FROM ai_3d_lessons WHERE lessonKey = :lessonKey")
    suspend fun deleteAi3dLesson(lessonKey: String)
}
