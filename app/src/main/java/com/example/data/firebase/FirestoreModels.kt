package com.example.data.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val name: String = "",
    val standard: String = "ધોરણ ૧૦",
    val medium: String = "ગુજરાતી માધ્યમ",
    val avatarSeed: Long = 1L,
    val email: String? = null,
    val bookmarksCount: Long = 0L,
    val quizResultsCount: Long = 0L,
    val schedulesCount: Long = 0L,
    val lectureNotesCount: Long = 0L,
    val doubtMessagesCount: Long = 0L,
    val lastSyncedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudBookmark(
    @DocumentId val id: String = "",
    val subject: String = "",
    val chapterName: String = "",
    val topicName: String = "",
    val timestampMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudQuizResult(
    @DocumentId val id: String = "",
    val subject: String = "",
    val quizTitle: String = "",
    val score: Long = 0L,
    val totalQuestions: Long = 1L,
    val timestampMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudScheduleItem(
    @DocumentId val id: String = "",
    val subject: String = "",
    val timeSlot: String = "",
    val taskDescription: String = "",
    val completed: Boolean = false,
    val dayOfWeek: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudLectureProgress(
    @DocumentId val id: String = "",
    val subjectId: String = "",
    val chapterId: String = "",
    val chapterTitle: String = "",
    val courseModeId: String = "full_chapter",
    val episodeIndex: Long = 0L,
    val positionSec: Long = 0L,
    val noteText: String = "",
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudDoubtMessage(
    @DocumentId val id: String = "",
    val sender: String = "User",
    val message: String = "",
    val timestampMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CloudSyncCounts(
    val bookmarksCount: Int = 0,
    val quizResultsCount: Int = 0,
    val schedulesCount: Int = 0,
    val lectureNotesCount: Int = 0,
    val doubtMessagesCount: Int = 0,
    val profileSynced: Boolean = false,
    val lastSyncedAt: Timestamp? = null
)

data class CloudPage<T>(
    val items: List<T>,
    val lastCursor: DocumentSnapshot?,
    val hasMore: Boolean
)

data class CloudSyncSummary(
    val uploadedCount: Int,
    val skippedCount: Int,
    val totalCloudCount: Int
)

data class CloudRestoreBundle(
    val bookmarks: List<CloudBookmark>,
    val quizResults: List<CloudQuizResult>,
    val schedules: List<CloudScheduleItem>,
    val lectureProgress: List<CloudLectureProgress>,
    val doubtMessages: List<CloudDoubtMessage>
)
