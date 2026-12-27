package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.firebase.CloudBookmark
import com.example.data.firebase.CloudDoubtMessage
import com.example.data.firebase.CloudLectureProgress
import com.example.data.firebase.CloudQuizResult
import com.example.data.firebase.CloudScheduleItem
import com.example.data.firebase.SarthiCloudRepository
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class CloudHistoryTab(val label: String, val tag: String) {
    BOOKMARKS("બુકમાર્ક્સ", "bookmarks"),
    QUIZZES("ટેસ્ટ", "quizzes"),
    SCHEDULES("ટાઇમટેબલ", "schedules"),
    LECTURES("3D નોંધ", "lectures"),
    DOUBTS("AI ચેટ", "doubts")
}

private data class HistoryEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String
)

private const val HISTORY_PAGE_SIZE = 20L

@Composable
fun CloudHistoryDialog(
    userId: String,
    cloudRepo: SarthiCloudRepository,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableStateOf(CloudHistoryTab.BOOKMARKS) }
    var entries by remember { mutableStateOf<List<HistoryEntry>>(emptyList()) }
    var lastCursor by remember { mutableStateOf<DocumentSnapshot?>(null) }
    var hasMore by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val dateFmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.US) }

    fun mapBookmarks(list: List<CloudBookmark>) = list.map {
        HistoryEntry(
            id = "bm_${it.id}",
            title = it.topicName.ifBlank { it.chapterName },
            subtitle = "${it.subject} • ${it.chapterName}",
            badge = if (it.timestampMs > 0L) dateFmt.format(Date(it.timestampMs)) else ""
        )
    }

    fun mapQuizzes(list: List<CloudQuizResult>) = list.map {
        val total = it.totalQuestions.coerceAtLeast(1L)
        HistoryEntry(
            id = "qz_${it.id}",
            title = it.quizTitle.ifBlank { "Practice Quiz" },
            subtitle = "${it.subject} • ${if (it.timestampMs > 0L) dateFmt.format(Date(it.timestampMs)) else ""}",
            badge = "${it.score}/$total"
        )
    }

    fun mapSchedules(list: List<CloudScheduleItem>) = list.map {
        HistoryEntry(
            id = "sch_${it.id}",
            title = it.taskDescription,
            subtitle = "${it.dayOfWeek} • ${it.timeSlot} • ${it.subject}",
            badge = if (it.completed) "પૂર્ણ" else "બાકી"
        )
    }

    fun mapLectures(list: List<CloudLectureProgress>) = list.map {
        HistoryEntry(
            id = "lp_${it.id}",
            title = it.chapterTitle.ifBlank { it.chapterId.ifBlank { "3D લેક્ચર" } },
            subtitle = it.noteText.ifBlank {
                "ભાગ ${it.episodeIndex + 1} • ${it.positionSec} સેકન્ડ"
            },
            badge = if (it.completed) "પૂર્ણ" else "${it.positionSec}s"
        )
    }

    fun mapDoubts(list: List<CloudDoubtMessage>) = list.map {
        HistoryEntry(
            id = "dm_${it.id}",
            title = if (it.sender == "AI") "સારથી AI" else "વિદ્યાર્થી",
            subtitle = it.message,
            badge = if (it.timestampMs > 0L) dateFmt.format(Date(it.timestampMs)) else ""
        )
    }

    suspend fun loadPage(tab: CloudHistoryTab, reset: Boolean) {
        isLoading = true
        errorMessage = null
        val cursor = if (reset) null else lastCursor
        val outcome: Result<Pair<List<HistoryEntry>, Pair<DocumentSnapshot?, Boolean>>> = when (tab) {
            CloudHistoryTab.BOOKMARKS -> cloudRepo.fetchBookmarksPage(userId, HISTORY_PAGE_SIZE, cursor)
                .map { mapBookmarks(it.items) to (it.lastCursor to it.hasMore) }
            CloudHistoryTab.QUIZZES -> cloudRepo.fetchQuizResultsPage(userId, HISTORY_PAGE_SIZE, cursor)
                .map { mapQuizzes(it.items) to (it.lastCursor to it.hasMore) }
            CloudHistoryTab.SCHEDULES -> cloudRepo.fetchSchedulesPage(userId, HISTORY_PAGE_SIZE, cursor)
                .map { mapSchedules(it.items) to (it.lastCursor to it.hasMore) }
            CloudHistoryTab.LECTURES -> cloudRepo.fetchLectureProgressPage(userId, HISTORY_PAGE_SIZE, cursor)
                .map { mapLectures(it.items) to (it.lastCursor to it.hasMore) }
            CloudHistoryTab.DOUBTS -> cloudRepo.fetchDoubtMessagesPage(userId, HISTORY_PAGE_SIZE, cursor)
                .map { mapDoubts(it.items) to (it.lastCursor to it.hasMore) }
        }
        outcome.onSuccess { (mapped, paging) ->
            entries = if (reset) mapped else (entries + mapped)
            lastCursor = paging.first
            hasMore = paging.second
        }.onFailure { err ->
            errorMessage = "ડેટા લોડ થઈ શક્યો નથી: ${err.localizedMessage ?: "ફરી પ્રયાસ કરો"}"
            if (reset) entries = emptyList()
            hasMore = false
        }
        isLoading = false
    }

    LaunchedEffect(selectedTab, userId) {
        loadPage(selectedTab, reset = true)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .heightIn(min = 360.dp, max = 600.dp)
                .testTag("cloud_history_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "ક્લાઉડ ઇતિહાસ",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ક્લાઉડ ઇતિહાસ (Cloud History)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("cloud_history_close_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "બંધ કરો")
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CloudHistoryTab.entries) { tab ->
                        FilterChip(
                            selected = selectedTab == tab,
                            onClick = {
                                if (selectedTab != tab) {
                                    selectedTab = tab
                                }
                            },
                            label = { Text(tab.label, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("cloud_history_tab_${tab.tag}")
                        )
                    }
                }

                when {
                    isLoading && entries.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    errorMessage != null && entries.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = errorMessage!!,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                    entries.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "આ વિભાગમાં હજી કોઈ ક્લાઉડ ડેટા સેવ થયો નથી.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                        }
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(entries, key = { it.id }) { item ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.title,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = item.subtitle,
                                                fontSize = 11.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (item.badge.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = item.badge,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (hasMore) {
                                item(key = "load_more") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Button(
                                            onClick = {
                                                scope.launch { loadPage(selectedTab, reset = false) }
                                            },
                                            enabled = !isLoading,
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("cloud_history_load_more_button")
                                        ) {
                                            if (isLoading) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    strokeWidth = 2.dp,
                                                    color = MaterialTheme.colorScheme.onPrimary
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                            }
                                            Text("વધુ લોડ કરો", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (errorMessage != null && entries.isNotEmpty()) {
                    Text(
                        text = errorMessage!!,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("બંધ કરો", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
