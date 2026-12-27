package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.ai3d.Ai3dCoursePreferences
import com.example.data.database.BookmarkedTopic
import com.example.data.database.DoubtMessage
import com.example.data.database.QuizResult
import com.example.data.database.ScheduleItem
import com.example.data.database.UserAccount
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SarthiCloudRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        const val DEFAULT_PAGE_SIZE = 50L
        const val MAX_QUERY_LIMIT = 200L
        const val SYNC_PAGE_SIZE = 100L
        const val MAX_BATCH_OPS = 450
        const val MAX_DOCS_PER_COLLECTION = 2000
        const val MAX_COUNTER_VALUE = 100_000L
        const val MAX_TIMESTAMP_MS = 4_102_444_800_000L // Year 2100 UTC in ms
        private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
        private val INVALID_ID_CHARS = Regex("[^A-Za-z0-9_\\-]")

        fun sanitizeDocId(raw: String, prefix: String = "doc"): String {
            val cleaned = raw.trim().replace(INVALID_ID_CHARS, "_")
                .trim('_')
                .ifBlank { prefix }
            return if (cleaned.length <= 128) cleaned else cleaned.take(128)
        }

        fun collectLocalLectureProgress(context: Context): List<CloudLectureProgress> {
            val appCtx = context.applicationContext
            val bookmarks = Ai3dCoursePreferences.loadBookmarks(appCtx)
            val completedKeys = Ai3dCoursePreferences.loadCompletedKeys(appCtx)
            val resumeMap = Ai3dCoursePreferences.loadResumePositions(appCtx)

            val docs = ArrayList<CloudLectureProgress>(bookmarks.size + completedKeys.size + resumeMap.size)
            val handledEpisodeKeys = HashSet<String>()

            for (bm in bookmarks) {
                if (bm.episodeKey.isNotBlank()) handledEpisodeKeys.add(bm.episodeKey)
                val safeId = sanitizeDocId("lp_bm_${bm.id}", "lp_bm")
                val epKey = bm.episodeKey.ifBlank { bm.id }
                val pos = (if (bm.timestampSeconds > 0) bm.timestampSeconds else (resumeMap[epKey] ?: 0))
                    .coerceIn(0, 86400).toLong()
                docs.add(
                    CloudLectureProgress(
                        id = safeId,
                        subjectId = bm.subjectId.trim().take(80),
                        chapterId = bm.chapterId.trim().take(120),
                        chapterTitle = bm.chapterTitle.trim().take(200),
                        courseModeId = bm.courseModeId.trim().ifBlank { "full_chapter" }.take(60),
                        episodeIndex = bm.episodeIndex.coerceIn(0, 200).toLong(),
                        positionSec = pos,
                        noteText = bm.noteText.trim().take(1000),
                        completed = completedKeys.contains(epKey)
                    )
                )
            }

            val allEpisodeKeys = LinkedHashSet<String>()
            allEpisodeKeys.addAll(completedKeys)
            allEpisodeKeys.addAll(resumeMap.keys)
            for (epKey in allEpisodeKeys) {
                if (epKey.isBlank() || epKey in handledEpisodeKeys) continue
                val parts = epKey.split("::")
                val subId = parts.getOrNull(1).orEmpty().take(80)
                val chId = parts.getOrNull(2).orEmpty().take(120)
                val modeId = parts.getOrNull(3).orEmpty().ifBlank { "full_chapter" }.take(60)
                val epIdx = parts.getOrNull(4)?.toIntOrNull()?.coerceIn(0, 200)?.toLong() ?: 0L
                val safeId = sanitizeDocId("lp_ep_$epKey", "lp_ep")
                docs.add(
                    CloudLectureProgress(
                        id = safeId,
                        subjectId = subId,
                        chapterId = chId,
                        chapterTitle = chId.take(200),
                        courseModeId = modeId,
                        episodeIndex = epIdx,
                        positionSec = (resumeMap[epKey] ?: 0).coerceIn(0, 86400).toLong(),
                        noteText = "",
                        completed = completedKeys.contains(epKey)
                    )
                )
            }
            return docs
        }
    }

    private fun requireUserId(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: error("User must be signed in with Google before accessing Firestore.")
        check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user access." }
        return uid
    }

    private fun userDocRef(userId: String) = db.collection("users").document(userId)

    private fun sanitizeEmail(email: String?): String? {
        val clean = email?.trim()?.take(160) ?: return null
        return clean.takeIf { it.length >= 3 && EMAIL_REGEX.matches(it) }
    }

    /**
     * Observes only the single /users/{userId} document (1 read) instead of scanning
     * bookmarks, quizResults, and schedules subcollections.
     */
    fun observeProfile(userId: String): Flow<CloudUserProfile?> =
        userDocRef(userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(
                    CloudUserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }

    /**
     * Reads denormalized counts and lastSyncedAt from the single /users/{userId} document.
     * Cost: 1 document read instead of (1 + N + M + K) reads.
     */
    fun observeSyncCounts(userId: String): Flow<CloudSyncCounts> =
        observeProfile(userId).map { profile ->
            CloudSyncCounts(
                bookmarksCount = profile?.bookmarksCount?.toInt()?.coerceAtLeast(0) ?: 0,
                quizResultsCount = profile?.quizResultsCount?.toInt()?.coerceAtLeast(0) ?: 0,
                schedulesCount = profile?.schedulesCount?.toInt()?.coerceAtLeast(0) ?: 0,
                lectureNotesCount = profile?.lectureNotesCount?.toInt()?.coerceAtLeast(0) ?: 0,
                doubtMessagesCount = profile?.doubtMessagesCount?.toInt()?.coerceAtLeast(0) ?: 0,
                profileSynced = profile != null,
                lastSyncedAt = profile?.lastSyncedAt
            )
        }

    /**
     * Bounded real-time listener for the most recent bookmarks (uses timestampMs DESC index).
     * Optional [subject] filter uses composite index (subject ASC, timestampMs DESC).
     */
    fun observeRecentBookmarks(
        userId: String,
        subject: String? = null,
        limit: Long = DEFAULT_PAGE_SIZE
    ): Flow<List<CloudBookmark>> {
        val boundedLimit = limit.coerceIn(1L, MAX_QUERY_LIMIT)
        val base = userDocRef(userId).collection("bookmarks")
        val query = if (!subject.isNullOrBlank()) {
            base.whereEqualTo("subject", subject.trim().take(100))
                .orderBy("timestampMs", Query.Direction.DESCENDING)
                .limit(boundedLimit)
        } else {
            base.orderBy("timestampMs", Query.Direction.DESCENDING)
                .limit(boundedLimit)
        }
        return query.snapshots().map { snapshot ->
            snapshot.toObjects(
                CloudBookmark::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
        }
    }

    /**
     * Bounded real-time listener for the most recent quiz results.
     * Optional [subject] filter uses composite index (subject ASC, timestampMs DESC).
     */
    fun observeRecentQuizResults(
        userId: String,
        subject: String? = null,
        limit: Long = DEFAULT_PAGE_SIZE
    ): Flow<List<CloudQuizResult>> {
        val boundedLimit = limit.coerceIn(1L, MAX_QUERY_LIMIT)
        val base = userDocRef(userId).collection("quizResults")
        val query = if (!subject.isNullOrBlank()) {
            base.whereEqualTo("subject", subject.trim().take(100))
                .orderBy("timestampMs", Query.Direction.DESCENDING)
                .limit(boundedLimit)
        } else {
            base.orderBy("timestampMs", Query.Direction.DESCENDING)
                .limit(boundedLimit)
        }
        return query.snapshots().map { snapshot ->
            snapshot.toObjects(
                CloudQuizResult::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
        }
    }

    /**
     * Bounded real-time listener for schedules filtered by day (and optional completion status).
     * Uses composite indexes on (dayOfWeek, timeSlot) and (dayOfWeek, completed, timeSlot).
     */
    fun observeSchedulesByDay(
        userId: String,
        dayOfWeek: String,
        completedOnly: Boolean? = null,
        limit: Long = DEFAULT_PAGE_SIZE
    ): Flow<List<CloudScheduleItem>> {
        val boundedLimit = limit.coerceIn(1L, MAX_QUERY_LIMIT)
        val cleanDay = dayOfWeek.trim().ifBlank { "સોમ" }.take(30)
        var query: Query = userDocRef(userId).collection("schedules")
            .whereEqualTo("dayOfWeek", cleanDay)
        if (completedOnly != null) {
            query = query.whereEqualTo("completed", completedOnly)
        }
        return query
            .orderBy("timeSlot", Query.Direction.ASCENDING)
            .limit(boundedLimit)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    CloudScheduleItem::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
    }

    /**
     * Cursor-paginated read of bookmarks ordered newest-first.
     * Fetches pageSize + 1? No — uses exact bounded limit <= MAX_QUERY_LIMIT to match rules.
     */
    suspend fun fetchBookmarksPage(
        userId: String,
        pageSize: Long = DEFAULT_PAGE_SIZE,
        startAfter: DocumentSnapshot? = null
    ): Result<CloudPage<CloudBookmark>> {
        val path = "users/$userId/bookmarks"
        return try {
            requireUserId(userId)
            val boundedSize = pageSize.coerceIn(1L, MAX_QUERY_LIMIT)
            var query: Query = userDocRef(userId).collection("bookmarks")
                .orderBy("timestampMs", Query.Direction.DESCENDING)
                .limit(boundedSize)
            if (startAfter != null) {
                query = query.startAfter(startAfter)
            }
            val snapshot = query.get().await()
            val items = snapshot.toObjects(
                CloudBookmark::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(
                CloudPage(
                    items = items,
                    lastCursor = snapshot.documents.lastOrNull(),
                    hasMore = snapshot.documents.size.toLong() == boundedSize
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun fetchQuizResultsPage(
        userId: String,
        pageSize: Long = DEFAULT_PAGE_SIZE,
        startAfter: DocumentSnapshot? = null
    ): Result<CloudPage<CloudQuizResult>> {
        val path = "users/$userId/quizResults"
        return try {
            requireUserId(userId)
            val boundedSize = pageSize.coerceIn(1L, MAX_QUERY_LIMIT)
            var query: Query = userDocRef(userId).collection("quizResults")
                .orderBy("timestampMs", Query.Direction.DESCENDING)
                .limit(boundedSize)
            if (startAfter != null) {
                query = query.startAfter(startAfter)
            }
            val snapshot = query.get().await()
            val items = snapshot.toObjects(
                CloudQuizResult::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(
                CloudPage(
                    items = items,
                    lastCursor = snapshot.documents.lastOrNull(),
                    hasMore = snapshot.documents.size.toLong() == boundedSize
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun fetchSchedulesPage(
        userId: String,
        pageSize: Long = DEFAULT_PAGE_SIZE,
        startAfter: DocumentSnapshot? = null
    ): Result<CloudPage<CloudScheduleItem>> {
        val path = "users/$userId/schedules"
        return try {
            requireUserId(userId)
            val boundedSize = pageSize.coerceIn(1L, MAX_QUERY_LIMIT)
            var query: Query = userDocRef(userId).collection("schedules")
                .orderBy("dayOfWeek", Query.Direction.ASCENDING)
                .orderBy("timeSlot", Query.Direction.ASCENDING)
                .limit(boundedSize)
            if (startAfter != null) {
                query = query.startAfter(startAfter)
            }
            val snapshot = query.get().await()
            val items = snapshot.toObjects(
                CloudScheduleItem::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(
                CloudPage(
                    items = items,
                    lastCursor = snapshot.documents.lastOrNull(),
                    hasMore = snapshot.documents.size.toLong() == boundedSize
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun fetchLectureProgressPage(
        userId: String,
        pageSize: Long = DEFAULT_PAGE_SIZE,
        startAfter: DocumentSnapshot? = null
    ): Result<CloudPage<CloudLectureProgress>> {
        val path = "users/$userId/lectureProgress"
        return try {
            requireUserId(userId)
            val boundedSize = pageSize.coerceIn(1L, MAX_QUERY_LIMIT)
            var query: Query = userDocRef(userId).collection("lectureProgress")
                .orderBy("chapterId", Query.Direction.ASCENDING)
                .orderBy("episodeIndex", Query.Direction.ASCENDING)
                .limit(boundedSize)
            if (startAfter != null) {
                query = query.startAfter(startAfter)
            }
            val snapshot = query.get().await()
            val items = snapshot.toObjects(
                CloudLectureProgress::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(
                CloudPage(
                    items = items,
                    lastCursor = snapshot.documents.lastOrNull(),
                    hasMore = snapshot.documents.size.toLong() == boundedSize
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun fetchDoubtMessagesPage(
        userId: String,
        pageSize: Long = DEFAULT_PAGE_SIZE,
        startAfter: DocumentSnapshot? = null
    ): Result<CloudPage<CloudDoubtMessage>> {
        val path = "users/$userId/doubtMessages"
        return try {
            requireUserId(userId)
            val boundedSize = pageSize.coerceIn(1L, MAX_QUERY_LIMIT)
            var query: Query = userDocRef(userId).collection("doubtMessages")
                .orderBy("timestampMs", Query.Direction.DESCENDING)
                .limit(boundedSize)
            if (startAfter != null) {
                query = query.startAfter(startAfter)
            }
            val snapshot = query.get().await()
            val items = snapshot.toObjects(
                CloudDoubtMessage::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(
                CloudPage(
                    items = items,
                    lastCursor = snapshot.documents.lastOrNull(),
                    hasMore = snapshot.documents.size.toLong() == boundedSize
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun saveUserProfile(
        userId: String,
        account: UserAccount,
        email: String?
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            requireUserId(userId)
            val docRef = userDocRef(userId)
            val existingSnap = docRef.get().await()
            val cleanName = account.name.trim().ifBlank { "વિદ્યાર્થી" }.take(100)
            val cleanStd = account.standard.trim().ifBlank { "ધોરણ ૧૦" }.take(40)
            val cleanMed = account.medium.trim().ifBlank { "ગુજરાતી માધ્યમ" }.take(40)
            val safeAvatar = account.profileIconSeed.coerceIn(1, 10).toLong()
            val safeEmail = sanitizeEmail(email)

            if (existingSnap.exists()) {
                val updatePayload = mapOf<String, Any?>(
                    "name" to cleanName,
                    "standard" to cleanStd,
                    "medium" to cleanMed,
                    "avatarSeed" to safeAvatar,
                    "email" to safeEmail,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.update(updatePayload).await()
            } else {
                val createPayload = mapOf<String, Any?>(
                    "name" to cleanName,
                    "standard" to cleanStd,
                    "medium" to cleanMed,
                    "avatarSeed" to safeAvatar,
                    "email" to safeEmail,
                    "bookmarksCount" to 0L,
                    "quizResultsCount" to 0L,
                    "schedulesCount" to 0L,
                    "lectureNotesCount" to 0L,
                    "doubtMessagesCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private sealed class BatchOp(val ref: DocumentReference) {
        class Set(ref: DocumentReference, val data: Map<String, Any>) : BatchOp(ref)
        class Update(ref: DocumentReference, val data: Map<String, Any>) : BatchOp(ref)
    }

    private suspend fun loadExistingDocs(collection: CollectionReference): Map<String, Map<String, Any?>> {
        val result = LinkedHashMap<String, Map<String, Any?>>()
        var lastDoc: DocumentSnapshot? = null
        while (result.size < MAX_DOCS_PER_COLLECTION) {
            var query: Query = collection
                .orderBy(FieldPath.documentId())
                .limit(SYNC_PAGE_SIZE)
            if (lastDoc != null) {
                query = query.startAfter(lastDoc)
            }
            val snap = query.get().await()
            if (snap.isEmpty) break
            for (doc in snap.documents) {
                result[doc.id] = doc.data ?: emptyMap()
            }
            if (snap.documents.size.toLong() < SYNC_PAGE_SIZE) break
            lastDoc = snap.documents.last()
        }
        return result
    }

    /**
     * Delta-aware batched sync:
     * 1. Preloads existing docs in bounded pages (limit = 100) to avoid N+1 per-doc get() calls.
     * 2. Skips unchanged records so repeated syncs perform zero redundant writes.
     * 3. Commits all creates/updates plus denormalized profile counters & lastSyncedAt in
     *    WriteBatch chunks of <= 450 operations (safe below Firestore's 500-op batch limit).
     */
    @Suppress("UNCHECKED_CAST")
    suspend fun syncAllUserData(
        userId: String,
        account: UserAccount,
        email: String?,
        bookmarks: List<BookmarkedTopic>,
        quizResults: List<QuizResult>,
        schedules: List<ScheduleItem>,
        lectureProgress: List<CloudLectureProgress> = emptyList(),
        doubtMessages: List<DoubtMessage> = emptyList()
    ): Result<CloudSyncSummary> {
        val userPath = "users/$userId"
        return try {
            requireUserId(userId)
            val userRef = userDocRef(userId)

            val profileSnap = userRef.get().await()
            val existingProfile = profileSnap.data ?: emptyMap()
            val existingBookmarks = loadExistingDocs(userRef.collection("bookmarks"))
            val existingQuizzes = loadExistingDocs(userRef.collection("quizResults"))
            val existingSchedules = loadExistingDocs(userRef.collection("schedules"))
            val existingLectures = loadExistingDocs(userRef.collection("lectureProgress"))
            val existingDoubts = loadExistingDocs(userRef.collection("doubtMessages"))

            val pendingOps = mutableListOf<BatchOp>()
            var skippedCount = 0

            val localBookmarkIds = HashSet<String>()
            for (bm in bookmarks) {
                val docId = "bm_${bm.id}"
                localBookmarkIds.add(docId)
                val subject = bm.subject.trim().ifBlank { "General" }.take(100)
                val chapterName = bm.chapterName.trim().ifBlank { "Chapter" }.take(160)
                val topicName = bm.topicName.trim().ifBlank { "Topic" }.take(200)
                val ts = bm.timestamp.coerceIn(0L, MAX_TIMESTAMP_MS)

                val existing = existingBookmarks[docId]
                val docRef = userRef.collection("bookmarks").document(docId)
                if (existing == null) {
                    pendingOps.add(
                        BatchOp.Set(
                            docRef,
                            mapOf(
                                "subject" to subject,
                                "chapterName" to chapterName,
                                "topicName" to topicName,
                                "timestampMs" to ts,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    )
                } else {
                    val unchanged = existing["subject"] == subject &&
                        existing["chapterName"] == chapterName &&
                        existing["topicName"] == topicName &&
                        (existing["timestampMs"] as? Number)?.toLong() == ts
                    if (unchanged) {
                        skippedCount += 1
                    } else {
                        pendingOps.add(
                            BatchOp.Update(
                                docRef,
                                mapOf(
                                    "subject" to subject,
                                    "chapterName" to chapterName,
                                    "topicName" to topicName,
                                    "timestampMs" to ts,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                        )
                    }
                }
            }

            val localQuizIds = HashSet<String>()
            for (quiz in quizResults) {
                val docId = "quiz_${quiz.id}"
                localQuizIds.add(docId)
                val subject = quiz.subject.trim().ifBlank { "General" }.take(100)
                val title = quiz.quizTitle.trim().ifBlank { "Practice Quiz" }.take(160)
                val total = quiz.totalQuestions.coerceIn(1, 500).toLong()
                val score = quiz.score.coerceIn(0, total.toInt()).toLong()
                val ts = quiz.timestamp.coerceIn(0L, MAX_TIMESTAMP_MS)

                val existing = existingQuizzes[docId]
                val docRef = userRef.collection("quizResults").document(docId)
                if (existing == null) {
                    pendingOps.add(
                        BatchOp.Set(
                            docRef,
                            mapOf(
                                "subject" to subject,
                                "quizTitle" to title,
                                "score" to score,
                                "totalQuestions" to total,
                                "timestampMs" to ts,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    )
                } else {
                    val unchanged = existing["subject"] == subject &&
                        existing["quizTitle"] == title &&
                        (existing["score"] as? Number)?.toLong() == score &&
                        (existing["totalQuestions"] as? Number)?.toLong() == total &&
                        (existing["timestampMs"] as? Number)?.toLong() == ts
                    if (unchanged) {
                        skippedCount += 1
                    } else {
                        pendingOps.add(
                            BatchOp.Update(
                                docRef,
                                mapOf(
                                    "subject" to subject,
                                    "quizTitle" to title,
                                    "score" to score,
                                    "totalQuestions" to total,
                                    "timestampMs" to ts,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                        )
                    }
                }
            }

            val localScheduleIds = HashSet<String>()
            for (item in schedules) {
                val docId = "sch_${item.id}"
                localScheduleIds.add(docId)
                val subject = item.subject.trim().ifBlank { "General" }.take(100)
                val slot = item.timeSlot.trim().ifBlank { "Morning" }.take(80)
                val desc = item.taskDescription.trim().ifBlank { "Study" }.take(300)
                val day = item.dayOfWeek.trim().ifBlank { "સોમ" }.take(30)

                val existing = existingSchedules[docId]
                val docRef = userRef.collection("schedules").document(docId)
                if (existing == null) {
                    pendingOps.add(
                        BatchOp.Set(
                            docRef,
                            mapOf(
                                "subject" to subject,
                                "timeSlot" to slot,
                                "taskDescription" to desc,
                                "completed" to item.isCompleted,
                                "dayOfWeek" to day,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    )
                } else {
                    val unchanged = existing["subject"] == subject &&
                        existing["timeSlot"] == slot &&
                        existing["taskDescription"] == desc &&
                        existing["completed"] == item.isCompleted &&
                        existing["dayOfWeek"] == day
                    if (unchanged) {
                        skippedCount += 1
                    } else {
                        pendingOps.add(
                            BatchOp.Update(
                                docRef,
                                mapOf(
                                    "subject" to subject,
                                    "timeSlot" to slot,
                                    "taskDescription" to desc,
                                    "completed" to item.isCompleted,
                                    "dayOfWeek" to day,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                        )
                    }
                }
            }

            val localLectureIds = HashSet<String>()
            for (lp in lectureProgress) {
                val docId = sanitizeDocId(lp.id.ifBlank { "lp_${lp.chapterId}_${lp.episodeIndex}" }, "lp")
                localLectureIds.add(docId)
                val subjectId = lp.subjectId.trim().take(80)
                val chapterId = lp.chapterId.trim().take(120)
                val chapterTitle = lp.chapterTitle.trim().take(200)
                val courseModeId = lp.courseModeId.trim().ifBlank { "full_chapter" }.take(60)
                val episodeIndex = lp.episodeIndex.coerceIn(0L, 200L)
                val positionSec = lp.positionSec.coerceIn(0L, 86400L)
                val noteText = lp.noteText.trim().take(1000)

                val existing = existingLectures[docId]
                val docRef = userRef.collection("lectureProgress").document(docId)
                if (existing == null) {
                    pendingOps.add(
                        BatchOp.Set(
                            docRef,
                            mapOf(
                                "subjectId" to subjectId,
                                "chapterId" to chapterId,
                                "chapterTitle" to chapterTitle,
                                "courseModeId" to courseModeId,
                                "episodeIndex" to episodeIndex,
                                "positionSec" to positionSec,
                                "noteText" to noteText,
                                "completed" to lp.completed,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    )
                } else {
                    val unchanged = existing["subjectId"] == subjectId &&
                        existing["chapterId"] == chapterId &&
                        existing["chapterTitle"] == chapterTitle &&
                        existing["courseModeId"] == courseModeId &&
                        (existing["episodeIndex"] as? Number)?.toLong() == episodeIndex &&
                        (existing["positionSec"] as? Number)?.toLong() == positionSec &&
                        existing["noteText"] == noteText &&
                        existing["completed"] == lp.completed
                    if (unchanged) {
                        skippedCount += 1
                    } else {
                        pendingOps.add(
                            BatchOp.Update(
                                docRef,
                                mapOf(
                                    "subjectId" to subjectId,
                                    "chapterId" to chapterId,
                                    "chapterTitle" to chapterTitle,
                                    "courseModeId" to courseModeId,
                                    "episodeIndex" to episodeIndex,
                                    "positionSec" to positionSec,
                                    "noteText" to noteText,
                                    "completed" to lp.completed,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                        )
                    }
                }
            }

            val localDoubtIds = HashSet<String>()
            for (dm in doubtMessages) {
                val cleanMessage = dm.message.trim().take(4000)
                if (cleanMessage.isEmpty()) continue
                val docId = sanitizeDocId("dm_${dm.id}_${dm.timestamp}", "dm")
                localDoubtIds.add(docId)
                val sender = if (dm.sender.equals("AI", ignoreCase = true)) "AI" else "User"
                val ts = dm.timestamp.coerceIn(0L, MAX_TIMESTAMP_MS)

                val existing = existingDoubts[docId]
                val docRef = userRef.collection("doubtMessages").document(docId)
                if (existing == null) {
                    pendingOps.add(
                        BatchOp.Set(
                            docRef,
                            mapOf(
                                "sender" to sender,
                                "message" to cleanMessage,
                                "timestampMs" to ts,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    )
                } else {
                    val unchanged = existing["sender"] == sender &&
                        existing["message"] == cleanMessage &&
                        (existing["timestampMs"] as? Number)?.toLong() == ts
                    if (unchanged) {
                        skippedCount += 1
                    } else {
                        pendingOps.add(
                            BatchOp.Update(
                                docRef,
                                mapOf(
                                    "sender" to sender,
                                    "message" to cleanMessage,
                                    "timestampMs" to ts,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                        )
                    }
                }
            }

            val totalBookmarks = (existingBookmarks.keys + localBookmarkIds).size
                .toLong().coerceIn(0L, MAX_COUNTER_VALUE)
            val totalQuizzes = (existingQuizzes.keys + localQuizIds).size
                .toLong().coerceIn(0L, MAX_COUNTER_VALUE)
            val totalSchedules = (existingSchedules.keys + localScheduleIds).size
                .toLong().coerceIn(0L, MAX_COUNTER_VALUE)
            val totalLectures = (existingLectures.keys + localLectureIds).size
                .toLong().coerceIn(0L, MAX_COUNTER_VALUE)
            val totalDoubts = (existingDoubts.keys + localDoubtIds).size
                .toLong().coerceIn(0L, MAX_COUNTER_VALUE)

            val cleanName = account.name.trim().ifBlank { "વિદ્યાર્થી" }.take(100)
            val cleanStd = account.standard.trim().ifBlank { "ધોરણ ૧૦" }.take(40)
            val cleanMed = account.medium.trim().ifBlank { "ગુજરાતી માધ્યમ" }.take(40)
            val safeAvatar = account.profileIconSeed.coerceIn(1, 10).toLong()
            val safeEmail = sanitizeEmail(email)

            val profileChanged = !profileSnap.exists() ||
                existingProfile["name"] != cleanName ||
                existingProfile["standard"] != cleanStd ||
                existingProfile["medium"] != cleanMed ||
                (existingProfile["avatarSeed"] as? Number)?.toLong() != safeAvatar ||
                (safeEmail != null && existingProfile["email"] != safeEmail) ||
                (existingProfile["bookmarksCount"] as? Number)?.toLong() != totalBookmarks ||
                (existingProfile["quizResultsCount"] as? Number)?.toLong() != totalQuizzes ||
                (existingProfile["schedulesCount"] as? Number)?.toLong() != totalSchedules ||
                (existingProfile["lectureNotesCount"] as? Number)?.toLong() != totalLectures ||
                (existingProfile["doubtMessagesCount"] as? Number)?.toLong() != totalDoubts ||
                existingProfile["lastSyncedAt"] == null

            if (!profileSnap.exists()) {
                val createProfilePayload = mapOf<String, Any?>(
                    "name" to cleanName,
                    "standard" to cleanStd,
                    "medium" to cleanMed,
                    "avatarSeed" to safeAvatar,
                    "email" to safeEmail,
                    "bookmarksCount" to totalBookmarks,
                    "quizResultsCount" to totalQuizzes,
                    "schedulesCount" to totalSchedules,
                    "lectureNotesCount" to totalLectures,
                    "doubtMessagesCount" to totalDoubts,
                    "lastSyncedAt" to FieldValue.serverTimestamp(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                pendingOps.add(BatchOp.Set(userRef, createProfilePayload))
            } else if (profileChanged || pendingOps.isNotEmpty()) {
                val updateProfilePayload = mapOf<String, Any?>(
                    "name" to cleanName,
                    "standard" to cleanStd,
                    "medium" to cleanMed,
                    "avatarSeed" to safeAvatar,
                    "email" to safeEmail,
                    "bookmarksCount" to totalBookmarks,
                    "quizResultsCount" to totalQuizzes,
                    "schedulesCount" to totalSchedules,
                    "lectureNotesCount" to totalLectures,
                    "doubtMessagesCount" to totalDoubts,
                    "lastSyncedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                pendingOps.add(BatchOp.Update(userRef, updateProfilePayload))
            } else {
                skippedCount += 1
            }

            // Commit in atomic chunks of <= 450 ops (below Firestore's 500-op WriteBatch limit).
            var committedOps = 0
            for (chunk in pendingOps.chunked(MAX_BATCH_OPS)) {
                val batch = db.batch()
                for (op in chunk) {
                    when (op) {
                        is BatchOp.Set -> batch.set(op.ref, op.data)
                        is BatchOp.Update -> batch.update(op.ref, op.data)
                    }
                }
                batch.commit().await()
                committedOps += chunk.size
            }

            val totalCloudCount = (totalBookmarks + totalQuizzes + totalSchedules + totalLectures + totalDoubts).toInt()
            Result.success(
                CloudSyncSummary(
                    uploadedCount = committedOps,
                    skippedCount = skippedCount,
                    totalCloudCount = totalCloudCount
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    /**
     * Restores user backup using bounded cursor pagination (limit = 100 per page)
     * capped at [maxPerCollection] documents per subcollection to prevent unbounded reads.
     */
    suspend fun fetchBackupSnapshot(
        userId: String,
        maxPerCollection: Int = MAX_DOCS_PER_COLLECTION
    ): Result<CloudRestoreBundle> {
        return try {
            requireUserId(userId)

            val bookmarks = mutableListOf<CloudBookmark>()
            var bmCursor: DocumentSnapshot? = null
            while (bookmarks.size < maxPerCollection) {
                val page = fetchBookmarksPage(userId, SYNC_PAGE_SIZE, bmCursor).getOrThrow()
                bookmarks.addAll(page.items)
                if (!page.hasMore || page.lastCursor == null) break
                bmCursor = page.lastCursor
            }

            val quizzes = mutableListOf<CloudQuizResult>()
            var qzCursor: DocumentSnapshot? = null
            while (quizzes.size < maxPerCollection) {
                val page = fetchQuizResultsPage(userId, SYNC_PAGE_SIZE, qzCursor).getOrThrow()
                quizzes.addAll(page.items)
                if (!page.hasMore || page.lastCursor == null) break
                qzCursor = page.lastCursor
            }

            val schedules = mutableListOf<CloudScheduleItem>()
            var schCursor: DocumentSnapshot? = null
            while (schedules.size < maxPerCollection) {
                val page = fetchSchedulesPage(userId, SYNC_PAGE_SIZE, schCursor).getOrThrow()
                schedules.addAll(page.items)
                if (!page.hasMore || page.lastCursor == null) break
                schCursor = page.lastCursor
            }

            val lectures = mutableListOf<CloudLectureProgress>()
            var lpCursor: DocumentSnapshot? = null
            while (lectures.size < maxPerCollection) {
                val page = fetchLectureProgressPage(userId, SYNC_PAGE_SIZE, lpCursor).getOrThrow()
                lectures.addAll(page.items)
                if (!page.hasMore || page.lastCursor == null) break
                lpCursor = page.lastCursor
            }

            val doubts = mutableListOf<CloudDoubtMessage>()
            var dmCursor: DocumentSnapshot? = null
            while (doubts.size < maxPerCollection) {
                val page = fetchDoubtMessagesPage(userId, SYNC_PAGE_SIZE, dmCursor).getOrThrow()
                doubts.addAll(page.items)
                if (!page.hasMore || page.lastCursor == null) break
                dmCursor = page.lastCursor
            }

            Result.success(
                CloudRestoreBundle(
                    bookmarks = bookmarks.take(maxPerCollection),
                    quizResults = quizzes.take(maxPerCollection),
                    schedules = schedules.take(maxPerCollection),
                    lectureProgress = lectures.take(maxPerCollection),
                    doubtMessages = doubts.take(maxPerCollection)
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/$userId")
            Result.failure(e)
        }
    }
}
