package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "schedule_items")
data class ScheduleItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subject: String,
    val timeSlot: String,
    val taskDescription: String,
    val isCompleted: Boolean = false,
    val dayOfWeek: String // In Gujarati: સોમ, મંગળ, બુધ, ગુરુ, શુક્ર, શનિ, રવિ
)

@Entity(tableName = "quiz_results")
data class QuizResult(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subject: String,
    val quizTitle: String,
    val score: Int,
    val totalQuestions: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarked_topics")
data class BookmarkedTopic(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subject: String,
    val chapterName: String,
    val topicName: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_accounts")
data class UserAccount(
    @PrimaryKey val phoneNumber: String, // 10-digit phone number
    val name: String,
    val medium: String = "ગુજરાતી માધ્યમ",
    val standard: String = "ધોરણ ૧૦",
    val profileIconSeed: Int = 1,
    val joinedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "active_session")
data class ActiveSession(
    @PrimaryKey val id: Int = 1, // Single-row session
    val phoneNumber: String
)

@Entity(tableName = "doubt_messages")
data class DoubtMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String, // "User" or "AI"
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val userPhone: String? = null
)

@Entity(tableName = "parent_settings")
data class ParentSettings(
    @PrimaryKey val id: Int = 1,
    val parentPhone: String = "",
    val parentName: String = "વાલી (મમ્મી / પપ્પા)",
    val parentPin: String = "", // 4-digit Security PIN to prevent children from deleting/changing parent number
    val isParentLockActive: Boolean = false,
    val enableOpenAlert: Boolean = true,
    val enableCloseAlert: Boolean = true,
    val enableWhatsAppAlert: Boolean = true, // Automatic WhatsApp dispatch for app open/close
    val enableMonthlyPdf: Boolean = true,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "parent_alert_logs")
data class ParentAlertLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val alertType: String, // "OPEN", "CLOSE", "MONTHLY_PDF", "MANUAL"
    val message: String,
    val recipientPhone: String,
    val status: String = "મોકલેલ (Sent)"
)

@Entity(tableName = "downloaded_materials")
data class DownloadedMaterial(
    @PrimaryKey val id: String, // e.g. "math_ch1_t1"
    val subjectId: String,
    val subjectName: String,
    val chapterId: String,
    val chapterTitle: String,
    val topicId: String,
    val topicName: String,
    val content: String,
    val keyPointsString: String, // Key points separated by newline
    val downloadedAt: Long = System.currentTimeMillis(),
    val sizeKb: Int = 12 // Estimated size in KB
)

@Entity(tableName = "ai_3d_lessons")
data class Ai3dLessonRecord(
    @PrimaryKey val lessonKey: String, // e.g. "10::math::math_ch1::BOY"
    val standard: String,
    val subjectId: String,
    val subjectName: String,
    val chapterId: String,
    val chapterTitle: String,
    val teacherGender: String, // "BOY" or "GIRL"
    val conceptType: String,   // Scene3DConcept name
    val scriptJson: String,    // JSON-encoded scenes & subtitles
    val localVideoPath: String = "",
    val remoteVideoUrl: String = "",
    val durationSeconds: Int = 0,
    val aiBackendUsed: String = "GSEB Verified Engine",
    val generatedAt: Long = System.currentTimeMillis(),
    val status: String = "READY"
)

