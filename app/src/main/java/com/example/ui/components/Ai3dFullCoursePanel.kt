package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai3d.Ai3dCourseEpisode
import com.example.ai3d.FullChapterCourseBuilder
import com.example.ai3d.FullChapterCoursePlan

/**
 * Full-Chapter Multi-Episode Build-Up Course Panel with seamless Auto-Play,
 * safe per-episode MP4 queue export, completion tracking, and shareable 1hr+ PC script.
 */
@Composable
fun Ai3dFullCoursePanel(
    course: FullChapterCoursePlan,
    activeEpisodeIndex: Int,
    completedEpisodeKeys: Set<String>,
    exportedMp4Keys: Set<String>,
    isBatchExporting: Boolean,
    batchExportLabel: String,
    batchExportPercent: Int,
    autoPlayNext: Boolean,
    onToggleAutoPlay: (Boolean) -> Unit,
    onSelectEpisode: (Ai3dCourseEpisode) -> Unit,
    onStartBatchExport: () -> Unit,
    onCancelBatchExport: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenSummarySheet: (() -> Unit)? = null,
    onOpenFullChapterMcq: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val totalDurLabel = remember(course.totalDurationSeconds) {
        FullChapterCourseBuilder.formatDurationGujarati(course.totalDurationSeconds)
    }
    val completedCount = remember(course.episodes, completedEpisodeKeys) {
        course.episodes.count { it.episodeKey in completedEpisodeKeys }
    }
    val progressFrac = if (course.episodes.isEmpty()) 0f else completedCount.toFloat() / course.episodes.size

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, Color(0xFFC7D2FE)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai3d_full_course_panel")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Summary Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF1E1B4B), Color(0xFF3730A3), Color(0xFF0F766E))
                        )
                    )
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${course.mode.badgeEmoji} ${course.mode.gujaratiLabel}",
                            color = Color(0xFFFACC15),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = "⏱ $totalDurLabel",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = course.chapterTitle,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${course.episodes.size} ભાગ • પૂર્ણ: $completedCount/${course.episodes.size} • પાઠ્યપુસ્તકનો 100% સમાવેશ",
                        color = Color(0xFFE0E7FF),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    LinearProgressIndicator(
                        progress = { progressFrac.coerceIn(0f, 1f) },
                        color = Color(0xFFFACC15),
                        trackColor = Color.White.copy(alpha = 0.25f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                    )
                }
            }

            // Honest hardware note for 1hr+ videos
            Text(
                text = "સ્માર્ટ એપિસોડ સિસ્ટમ: ફોન હેંગ કે OOM થયા વગર 1 કલાક+ પાઠ તરત જ 0:00 થી સળંગ (Auto-Play) ચાલે છે. દરેક ભાગ અલગથી ઓફલાઇન MP4 તરીકે સેવ કરી શકો છો.",
                fontSize = 11.sp,
                color = Color(0xFF475569),
                lineHeight = 15.sp
            )

            // Controls Row: Auto-Play Switch + Batch Export Queue + PC Script Share
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = autoPlayNext,
                    onClick = { onToggleAutoPlay(!autoPlayNext) },
                    leadingIcon = {
                        Icon(
                            imageVector = if (autoPlayNext) Icons.Default.PlaylistPlay else Icons.Default.PauseCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = if (autoPlayNext) "Auto-Play ON" else "Auto-Play OFF",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("ai3d_course_autoplay_toggle")
                )

                OutlinedButton(
                    onClick = {
                        val script = FullChapterCourseBuilder.buildShareableFullScriptText(course)
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "${course.chapterTitle} — Full 3D Lecture Script")
                            putExtra(Intent.EXTRA_TEXT, script)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "સંપૂર્ણ સ્ક્રિપ્ટ શેર કરો (Blender/PC)"))
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("ai3d_course_share_script_btn")
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("સ્ક્રિપ્ટ શેર", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }

            // Batch MP4 Queue Action / Progress
            if (isBatchExporting) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFEEF2FF),
                    border = BorderStroke(1.dp, Color(0xFF818CF8)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = batchExportLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF312E81),
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = onCancelBatchExport,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ai3d_course_cancel_batch_btn")
                            ) {
                                Text("રોકો", fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                            }
                        }
                        LinearProgressIndicator(
                            progress = { (batchExportPercent / 100f).coerceIn(0f, 1f) },
                            color = Color(0xFF4F46E5),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                        )
                    }
                }
            } else {
                val pendingCount = course.episodes.count { it.episodeKey !in exportedMp4Keys }
                FilledTonalButton(
                    onClick = onStartBatchExport,
                    enabled = pendingCount > 0,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("ai3d_course_batch_export_btn")
                ) {
                    Icon(
                        imageVector = if (pendingCount > 0) Icons.Default.DownloadForOffline else Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (pendingCount > 0) {
                            "બધા ભાગ ઓફલાઇન MP4 સેવ કરો ($pendingCount બાકી)"
                        } else {
                            "બધા ${course.episodes.size} ભાગ ઓફલાઇન MP4 સેવ થઈ ગયા!"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Completion Badge / Summary Sheet & Full-Chapter MCQ Test CTAs
            if (onOpenSummarySheet != null || onOpenFullChapterMcq != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onOpenSummarySheet != null) {
                        val mastered = course.episodes.isNotEmpty() && completedCount >= course.episodes.size
                        OutlinedButton(
                            onClick = onOpenSummarySheet,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, if (mastered) Color(0xFFD97706) else Color(0xFF818CF8)),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("ai3d_course_open_summary_btn")
                        ) {
                            Icon(
                                imageVector = if (mastered) Icons.Default.EmojiEvents else Icons.Default.Summarize,
                                contentDescription = null,
                                tint = if (mastered) Color(0xFFD97706) else Color(0xFF4F46E5),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (mastered) "માસ્ટરી બેજ" else "સારાંશ શીટ",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                    if (onOpenFullChapterMcq != null) {
                        Button(
                            onClick = onOpenFullChapterMcq,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("ai3d_course_open_full_mcq_btn")
                        ) {
                            Icon(Icons.Default.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "પ્રકરણ MCQ ટેસ્ટ",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Playlist Episodes List
            Text(
                text = "પ્રકરણના બધા ભાગ (${course.episodes.size})",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = Color(0xFF0F172A)
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                course.episodes.forEach { ep ->
                    val isActive = ep.episodeIndex == activeEpisodeIndex
                    val isCompleted = ep.episodeKey in completedEpisodeKeys
                    val isSavedMp4 = ep.episodeKey in exportedMp4Keys

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            isActive -> Color(0xFFEEF2FF)
                            isCompleted -> Color(0xFFF0FDF4)
                            else -> Color(0xFFF8FAFC)
                        },
                        border = BorderStroke(
                            width = if (isActive) 1.8.dp else 1.dp,
                            color = when {
                                isActive -> Color(0xFF4F46E5)
                                isCompleted -> Color(0xFF86EFAC)
                                else -> Color(0xFFE2E8F0)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectEpisode(ep) }
                            .testTag("ai3d_course_ep_${ep.episodeIndex}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isActive -> Color(0xFF4F46E5)
                                            isCompleted -> Color(0xFF16A34A)
                                            else -> Color(0xFFE2E8F0)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isCompleted && !isActive) {
                                    Icon(Icons.Default.Check, contentDescription = "પૂર્ણ", tint = Color.White, modifier = Modifier.size(18.dp))
                                } else {
                                    Text(
                                        text = "${ep.episodeIndex + 1}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isActive) Color.White else Color(0xFF1E293B)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ep.titleGujarati,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${ep.kindLabel} • ${FullChapterCourseBuilder.formatDurationGujarati(ep.durationSeconds)}${if (isSavedMp4) " • ✅ MP4" else ""}",
                                    fontSize = 11.sp,
                                    color = if (isActive) Color(0xFF4338CA) else Color(0xFF475569),
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                            Icon(
                                imageVector = if (isActive) Icons.Default.GraphicEq else Icons.Default.PlayArrow,
                                contentDescription = "ભાગ ચલાવો",
                                tint = if (isActive) Color(0xFF4F46E5) else Color(0xFF64748B),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
