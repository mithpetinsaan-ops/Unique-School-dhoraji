package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai3d.Ai3dCoursePreferences
import com.example.ai3d.Ai3dLastWatchedState
import com.example.ai3d.Ai3dProgressSummary

/**
 * Compact "Continue Watching 3D Course" card shown near the top of Dashboard
 * only when real saved playback progress exists.
 */
@Composable
fun ContinueWatching3dCard(
    lastWatched: Ai3dLastWatchedState,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradStart = com.example.ui.theme.adaptiveTint(Color(0xFFEEF2FF), Color(0xFF1E1B4B))
    val gradEnd = com.example.ui.theme.adaptiveTint(Color(0xFFE0E7FF), Color(0xFF1E293B))
    val labelFg = com.example.ui.theme.adaptiveTint(Color(0xFF3730A3), Color(0xFFA5B4FC))
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.2.dp, Color(0xFF818CF8)),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onContinue)
            .testTag("dashboard_continue_watching_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(gradStart, gradEnd)))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF4338CA),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "ચાલુ રાખો",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "છેલ્લે જોયેલો 3D કોર્સ • ચાલુ રાખો",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = labelFg
                )
                Text(
                    text = lastWatched.chapterTitle.ifBlank { "3D પાઠ" },
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "ભાગ ${lastWatched.episodeIndex + 1} • ${Ai3dCoursePreferences.formatClock(lastWatched.positionSec)} થી શરૂ",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledTonalButton(
                onClick = onContinue,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = Color(0xFF312E81),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("dashboard_continue_watching_btn")
            ) {
                Text("ચાલુ", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

/**
 * Minimal real-data strip on Dashboard showing daily streak, mastered chapters,
 * saved 3D bookmarks, and real offline MP4 storage usage with quick jump shortcuts.
 */
@Composable
fun Ai3dMotivationMiniStrip(
    summary: Ai3dProgressSummary,
    mp4TotalBytes: Long,
    onOpenMcqTest: () -> Unit,
    onOpenBookmarksOrCourse: () -> Unit,
    onOpenStorageManager: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dashboard_mastery_strip")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniMetricPill(
                    emoji = "🔥",
                    value = "${summary.streakDays} દિવસ",
                    label = "સ્ટ્રીક",
                    tint = com.example.ui.theme.adaptiveTint(Color(0xFFEA580C), Color(0xFFFB923C)),
                    modifier = Modifier.weight(1f)
                )
                MiniMetricPill(
                    emoji = "🏆",
                    value = "${summary.masteredCoursesCount}",
                    label = "માસ્ટરી બેજ",
                    tint = com.example.ui.theme.adaptiveTint(Color(0xFF047857), Color(0xFF34D399)),
                    modifier = Modifier.weight(1f)
                )
                MiniMetricPill(
                    emoji = "🔖",
                    value = "${summary.totalBookmarks}",
                    label = "3D બુકમાર્ક",
                    tint = com.example.ui.theme.adaptiveTint(Color(0xFFD97706), Color(0xFFFBBF24)),
                    modifier = Modifier.weight(1f)
                )
                MiniMetricPill(
                    emoji = "💾",
                    value = Ai3dCoursePreferences.formatBytesReadable(mp4TotalBytes),
                    label = "MP4 સ્ટોરેજ",
                    tint = com.example.ui.theme.adaptiveTint(Color(0xFF4F46E5), Color(0xFFA5B4FC)),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onOpenBookmarksOrCourse,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("dashboard_shortcut_bookmarks_btn")
            ) {
                Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp), tint = com.example.ui.theme.adaptiveTint(Color(0xFFD97706), Color(0xFFFBBF24)))
                Spacer(modifier = Modifier.width(4.dp))
                Text("બુકમાર્ક", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            OutlinedButton(
                onClick = onOpenMcqTest,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("dashboard_shortcut_mcq_btn")
            ) {
                Icon(Icons.Default.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp), tint = com.example.ui.theme.adaptiveTint(Color(0xFF0F766E), Color(0xFF2DD4BF)))
                Spacer(modifier = Modifier.width(4.dp))
                Text("MCQ ટેસ્ટ", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            OutlinedButton(
                onClick = onOpenStorageManager,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("dashboard_shortcut_storage_btn")
            ) {
                Icon(Icons.Default.Storage, contentDescription = null, modifier = Modifier.size(16.dp), tint = com.example.ui.theme.adaptiveTint(Color(0xFF4F46E5), Color(0xFFA5B4FC)))
                Spacer(modifier = Modifier.width(4.dp))
                Text("સ્ટોરેજ", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
}

@Composable
private fun MiniMetricPill(
    emoji: String,
    value: String,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "$emoji $value", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = tint, maxLines = 1)
        Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}
