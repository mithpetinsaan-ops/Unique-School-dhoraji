package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai3d.Ai3dBookmark
import com.example.ai3d.Ai3dCoursePreferences

/**
 * Compact timestamped bookmarks & personal notes card scoped to the active lecture episode.
 */
@Composable
fun Ai3dBookmarksPanel(
    episodeTitle: String,
    currentTimestampSec: Int,
    bookmarksForEpisode: List<Ai3dBookmark>,
    onAddBookmark: (timestampSec: Int, noteText: String) -> Unit,
    onJumpToTimestamp: (timestampSec: Int) -> Unit,
    onDeleteBookmark: (bookmarkId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var noteInput by remember { mutableStateOf("") }
    var showAddForm by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
        border = BorderStroke(1.dp, Color(0xFFFCD34D)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai3d_bookmarks_panel")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        Icons.Default.Bookmark,
                        contentDescription = null,
                        tint = Color(0xFFD97706),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "બુકમાર્ક અને નોંધ (${bookmarksForEpisode.size})",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp,
                        color = Color(0xFF78350F),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                FilledTonalButton(
                    onClick = { showAddForm = !showAddForm },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = Color(0xFFFEF3C7),
                        contentColor = Color(0xFF92400E)
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("ai3d_bookmark_toggle_add_btn")
                ) {
                    Icon(
                        imageVector = if (showAddForm) Icons.Default.Close else Icons.Default.BookmarkAdd,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (showAddForm) "બંધ કરો" else "+ ${Ai3dCoursePreferences.formatClock(currentTimestampSec)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (showAddForm) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { if (it.length <= 140) noteInput = it },
                        label = { Text("${Ai3dCoursePreferences.formatClock(currentTimestampSec)} માટે તમારી નોંધ") },
                        placeholder = { Text("દા.ત. આ સૂત્ર પરીક્ષામાં ખૂબ IMP છે") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai3d_bookmark_note_input")
                    )
                    Button(
                        onClick = {
                            val cleanNote = noteInput.trim().ifBlank { "$episodeTitle • મહત્વનો મુદ્દો" }
                            onAddBookmark(currentTimestampSec, cleanNote)
                            noteInput = ""
                            showAddForm = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("ai3d_bookmark_save_btn")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("બુકમાર્ક સેવ કરો", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            if (bookmarksForEpisode.isEmpty() && !showAddForm) {
                Text(
                    text = "મહત્વના સમયે '+ સમય' દબાવીને બુકમાર્ક અને ટૂંકી નોંધ સાચવો.",
                    fontSize = 11.sp,
                    color = Color(0xFF92400E)
                )
            } else {
                bookmarksForEpisode.forEach { bm ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onJumpToTimestamp(bm.timestampSeconds) }
                            .testTag("ai3d_bookmark_item_${bm.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFEF3C7)
                            ) {
                                Text(
                                    text = Ai3dCoursePreferences.formatClock(bm.timestampSeconds),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFB45309),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = bm.noteText,
                                fontSize = 12.sp,
                                color = Color(0xFF1E293B),
                                fontWeight = FontWeight.Medium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onDeleteBookmark(bm.id) },
                                modifier = Modifier.testTag("ai3d_bookmark_del_${bm.id}")
                            ) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    contentDescription = "બુકમાર્ક કાઢો",
                                    tint = Color(0xFFDC2626),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
