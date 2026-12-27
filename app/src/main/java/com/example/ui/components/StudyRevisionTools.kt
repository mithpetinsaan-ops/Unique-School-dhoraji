package com.example.ui.components

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai3d.Ai3dBookmark
import com.example.ai3d.Ai3dCoursePreferences
import com.example.data.model.GujaratiStudyMaterialRepository
import com.example.data.model.MaterialCategory
import com.example.data.model.StudyRepository
import com.example.ui.theme.adaptiveTint
import org.json.JSONObject

data class RevisionFlashcard(
    val id: String,
    val subjectName: String,
    val chapterTitle: String,
    val front: String,
    val back: String,
    val isWeakChapter: Boolean
)

data class GlobalBookmarkHit(
    val bookmark: Ai3dBookmark
)

data class GlobalChapterHit(
    val subjectId: String,
    val subjectName: String,
    val chapterTitle: String,
    val topicSnippet: String
)

/**
 * Lightweight Leitner spaced-repetition progress store (box 0..3).
 */
object FlashcardProgressStore {
    private const val PREFS = "sarthi_flashcard_srs"
    private const val KEY_MAP = "srs_boxes_json"

    fun loadBoxes(context: Context): Map<String, Int> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_MAP, "{}") ?: "{}"
        return try {
            val obj = JSONObject(raw)
            val map = mutableMapOf<String, Int>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                map[k] = obj.optInt(k, 0).coerceIn(0, 3)
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun updateBox(context: Context, cardId: String, rating: Int): Map<String, Int> {
        val current = loadBoxes(context).toMutableMap()
        val prev = current[cardId] ?: 0
        val next = when (rating) {
            0 -> 0 // Again -> reset
            1 -> (prev + 1).coerceAtMost(3) // Good -> promote 1
            else -> 3 // Easy -> mastered
        }
        current[cardId] = next
        val obj = JSONObject()
        current.forEach { (k, v) -> obj.put(k, v) }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_MAP, obj.toString())
            .apply()
        return current
    }
}

/**
 * Global search results strip matching saved 3D bookmarks and textbook chapters/topics.
 */
@Composable
fun GlobalRevisionSearchMatchesCard(
    query: String,
    onOpenChapter: (subjectId: String) -> Unit,
    onOpen3dBookmark: (Ai3dBookmark) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val trimmed = query.trim().lowercase()
    if (trimmed.length < 2) return

    val chapterHits = remember(trimmed) {
        val list = mutableListOf<GlobalChapterHit>()
        StudyRepository.subjects.forEach { sub ->
            sub.chapters.forEach { ch ->
                val matchingTopic = ch.topics.firstOrNull {
                    it.name.lowercase().contains(trimmed) || it.content.lowercase().contains(trimmed)
                }
                if (ch.title.lowercase().contains(trimmed) || matchingTopic != null) {
                    list.add(
                        GlobalChapterHit(
                            subjectId = sub.id,
                            subjectName = sub.name,
                            chapterTitle = ch.title,
                            topicSnippet = matchingTopic?.name ?: "પ્રકરણ ખોલો"
                        )
                    )
                }
            }
        }
        list.take(5)
    }

    val bookmarkHits = remember(trimmed) {
        Ai3dCoursePreferences.loadBookmarks(context)
            .filter {
                it.noteText.lowercase().contains(trimmed) ||
                    it.chapterTitle.lowercase().contains(trimmed)
            }
            .take(4)
            .map { GlobalBookmarkHit(it) }
    }

    if (chapterHits.isEmpty() && bookmarkHits.isEmpty()) return

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = adaptiveTint(Color(0xFFEEF2FF), Color(0xFF1E1B4B)),
        border = BorderStroke(1.dp, adaptiveTint(Color(0xFFC7D2FE), Color(0xFF4338CA))),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("study_hub_global_search_card")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "🔍 વૈશ્વિક શોધ પરિણામો (પ્રકરણ & 3D બુકમાર્ક)",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = adaptiveTint(Color(0xFF312E81), Color(0xFFC7D2FE))
            )
            chapterHits.forEach { hit ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenChapter(hit.subjectId) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Book, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(hit.chapterTitle, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${hit.subjectName} • ${hit.topicSnippet}", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
            bookmarkHits.forEach { hit ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpen3dBookmark(hit.bookmark) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Bookmark, contentDescription = null, tint = adaptiveTint(Color(0xFFD97706), Color(0xFFFBBF24)), modifier = Modifier.size(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(hit.bookmark.noteText, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("3D બુકમાર્ક • ${hit.bookmark.chapterTitle.ifBlank { "3D પાઠ" }}", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Interactive Subject Formula Cheat-Sheet Cards + Spaced-Repetition Flashcards
 * prioritizing weak chapters from MCQ scores.
 */
@Composable
fun InteractiveRevisionToolsSection(
    standard: String,
    subjectId: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val haptics = rememberSarthiHaptics()

    val formulaCards = remember(standard, subjectId) {
        GujaratiStudyMaterialRepository.getMaterialsForStandard(
            standard = standard,
            subjectId = subjectId,
            category = MaterialCategory.FORMULAS_RULES,
            query = ""
        ).filter { it.keyFormulas.isNotEmpty() }.take(8)
    }

    val flashcards = remember(standard, subjectId) {
        val mcqScores = Ai3dCoursePreferences.loadChapterMcqBestScores(context)
        val weakKeys = mcqScores.filterValues { it < 70 }.keys
        val list = mutableListOf<RevisionFlashcard>()
        formulaCards.forEach { item ->
            val isWeak = weakKeys.any { it.contains(item.subjectId, ignoreCase = true) }
            item.keyFormulas.take(2).forEachIndexed { idx, formula ->
                list.add(
                    RevisionFlashcard(
                        id = "${item.id}_f_$idx",
                        subjectName = item.subjectName,
                        chapterTitle = item.chapterTitle,
                        front = "${item.title}\n(સૂત્ર/નિયમ યાદ કરો અને ટૅપ કરો)",
                        back = formula,
                        isWeakChapter = isWeak
                    )
                )
            }
        }
        if (list.isEmpty()) {
            StudyRepository.subjects.take(3).forEach { sub ->
                sub.chapters.firstOrNull()?.topics?.firstOrNull()?.let { topic ->
                    list.add(
                        RevisionFlashcard(
                            id = "${sub.id}_${topic.id}",
                            subjectName = sub.name,
                            chapterTitle = sub.chapters.first().title,
                            front = topic.name,
                            back = topic.keyPoints.firstOrNull() ?: topic.content.take(140),
                            isWeakChapter = weakKeys.any { it.contains(sub.id, ignoreCase = true) }
                        )
                    )
                }
            }
        }
        list.sortedByDescending { it.isWeakChapter }.take(12)
    }

    var boxMap by remember { mutableStateOf(FlashcardProgressStore.loadBoxes(context)) }
    var currentCardIdx by remember(flashcards.size) { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // --- Formula Cheat-Sheet Cards ---
        if (formulaCards.isNotEmpty()) {
            Text(
                text = "🧮 ઇન્ટરેક્ટિવ સૂત્ર ચીટ-શીટ (ટૅપ કરી કોપી કરો)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                formulaCards.forEach { card ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = adaptiveTint(Color(0xFFFFFBEB), Color(0xFF2B2110)),
                        border = BorderStroke(1.dp, adaptiveTint(Color(0xFFFCD34D), Color(0xFF92400E))),
                        modifier = Modifier
                            .width(240.dp)
                            .clickable {
                                haptics.tapLight()
                                val text = card.keyFormulas.joinToString("\n")
                                clipboard.setText(AnnotatedString("${card.title}\n$text"))
                                Toast.makeText(context, "સૂત્રો કોપી થઈ ગયા! 📋", Toast.LENGTH_SHORT).show()
                            }
                            .testTag("formula_cheat_card_${card.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = card.subjectName,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = adaptiveTint(Color(0xFFB45309), Color(0xFFFCD34D))
                            )
                            Text(
                                text = card.title,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            card.keyFormulas.take(2).forEach { f ->
                                Text(
                                    text = "• $f",
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- Spaced-Repetition Flashcards ---
        if (flashcards.isNotEmpty()) {
            val safeIdx = currentCardIdx.coerceIn(0, flashcards.lastIndex)
            val card = flashcards[safeIdx]
            val boxLevel = boxMap[card.id] ?: 0
            val masteredCount = flashcards.count { (boxMap[it.id] ?: 0) >= 3 }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = adaptiveTint(Color(0xFFF5F3FF), Color(0xFF1E1B4B)),
                border = BorderStroke(1.dp, adaptiveTint(Color(0xFFC4B5FD), Color(0xFF4338CA))),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("study_hub_flashcards_section")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "🃏 સ્પેસ્ડ-રિપીટીશન ફ્લેશકાર્ડ",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = adaptiveTint(Color(0xFF4C1D95), Color(0xFFE0E7FF))
                            )
                            Text(
                                text = "${if (card.isWeakChapter) "નબળું પ્રકરણ • " else ""}માસ્ટર્ડ: $masteredCount/${flashcards.size} • બોક્સ $boxLevel/3",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${safeIdx + 1}/${flashcards.size}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 96.dp)
                            .clickable {
                                haptics.tapLight()
                                isFlipped = !isFlipped
                            }
                            .testTag("flashcard_flip_surface")
                    ) {
                        Box(
                            modifier = Modifier.padding(14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedContent(
                                targetState = isFlipped,
                                transitionSpec = {
                                    fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                                },
                                label = "flashcard_flip"
                            ) { flipped ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (flipped) "જવાબ / સૂત્ર" else card.subjectName,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = if (flipped) card.back else card.front,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                haptics.tapLight()
                                boxMap = FlashcardProgressStore.updateBox(context, card.id, 0)
                                isFlipped = false
                                currentCardIdx = (safeIdx + 1) % flashcards.size
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("flashcard_again_btn")
                        ) {
                            Text("ફરીથી", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                        FilledTonalButton(
                            onClick = {
                                haptics.tapLight()
                                boxMap = FlashcardProgressStore.updateBox(context, card.id, 1)
                                isFlipped = false
                                currentCardIdx = (safeIdx + 1) % flashcards.size
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("flashcard_good_btn")
                        ) {
                            Text("યાદ રહ્યું", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                haptics.confirmPulse()
                                boxMap = FlashcardProgressStore.updateBox(context, card.id, 2)
                                isFlipped = false
                                currentCardIdx = (safeIdx + 1) % flashcards.size
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("flashcard_easy_btn")
                        ) {
                            Text("પાકું ✓", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
