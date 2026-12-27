package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.BookmarkedTopic
import com.example.data.database.ParentSettings
import com.example.data.database.QuizResult
import com.example.data.database.ScheduleItem
import com.example.data.model.StudyRepository
import com.example.data.model.Subject
import com.example.ai3d.Ai3dCoursePreferences
import com.example.ai3d.Ai3dVideoExporter
import com.example.ui.components.Ai3dMotivationMiniStrip
import com.example.ui.components.Ai3dStorageManagerDialog
import com.example.ui.components.AnimatedAppIcon
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.BoardExamCountdownCard
import com.example.ui.components.ContinueWatching3dCard
import com.example.ui.components.IconAnimStyle
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.WeeklyStudyGoalCard
import com.example.ui.components.bouncyClickable
import com.example.ui.components.pressBounceScale
import com.example.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToSchedule: () -> Unit,
    onNavigateToStudy: (Subject) -> Unit,
    onNavigateToQuiz: (Subject) -> Unit,
    onNavigateToAiSolver: (String?) -> Unit,
    onNavigateToAccount: () -> Unit,
    onNavigateToTestSelection: () -> Unit = {},
    onNavigateToPaperGenerator: () -> Unit = {},
    onNavigateToStudyHub: ((String?) -> Unit)? = null,
    onNavigateToAi3dLearning: () -> Unit = {},
    onOpenAi3dDeepLink: ((subjectId: String, chapterId: String, courseModeId: String, episodeIndex: Int, openMcq: Boolean) -> Unit)? = null,
    scheduleItems: List<ScheduleItem>,
    quizResults: List<QuizResult>,
    bookmarkedTopics: List<BookmarkedTopic>,
    downloadedMaterialsCount: Int = 0,
    parentSettings: ParentSettings? = null,
    onSaveParentPhone: ((String) -> Unit)? = null,
    onSendTestAlert: (() -> Unit)? = null,
    onOpenWhatsApp: (() -> Unit)? = null,
    userName: String = "વિદ્યાર્થી",
    userStandardAndMedium: String = "ધોરણ ૧૦ • ગુજરાતી માધ્યમ",
    selectedStandard: String = "ધોરણ ૧૦",
    subjects: List<Subject> = StudyRepository.subjects
) {
    val context = LocalContext.current
    var showQuickMenuSheet by remember { mutableStateOf(false) }
    var showStorageDialog by remember { mutableStateOf(false) }
    var storageScanToken by remember { mutableIntStateOf(0) }
    var displaySettings by remember { mutableStateOf(DisplayPreferences.load(context)) }
    var mp4TotalBytes by remember { mutableLongStateOf(0L) }
    val lastWatched3d = remember(storageScanToken, selectedStandard) {
        Ai3dCoursePreferences.loadLastWatched(context)
    }
    val progressSummary3d = remember(storageScanToken, quizResults.size) {
        Ai3dCoursePreferences.loadProgressSummary(context)
    }
    LaunchedEffect(storageScanToken) {
        mp4TotalBytes = withContext(Dispatchers.IO) {
            Ai3dVideoExporter.getVideoDirectory(context)
                .listFiles()
                ?.filter { it.isFile && it.extension.equals("mp4", ignoreCase = true) }
                ?.sumOf { it.length() } ?: 0L
        }
    }
    val completedSchedules = scheduleItems.count { it.isCompleted }
    val totalSchedules = scheduleItems.size
    val scheduleProgress = if (totalSchedules > 0) completedSchedules.toFloat() / totalSchedules else 0f

    val quotes = listOf(
        "પરિશ્રમ એ જ પારસમણિ છે. 🌟",
        "ધ્યેય માટે સતત પ્રયત્નશીલ રહેવું એ જ સફળતાની ચાવી છે. 🔑",
        "જ્ઞાન એ સૌથી મોટું ધન છે, જે ક્યારેય ઘટતું નથી. 📚",
        "આજે કરેલી મહેનત આવતીકાલનું ઉજ્જવળ ભવિષ્ય બનાવશે! 🌅",
        "તમારા સપના સાકાર કરવા માટે આજથી જ આયોજનબદ્ધ તૈયારી શરૂ કરો. 🎯"
    )
    val randomQuote = remember { quotes.random() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HighDensityHeader(
            title = userName,
            subtitle = userStandardAndMedium,
            onMenuClick = { showQuickMenuSheet = true },
            onProfileClick = onNavigateToAccount
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- Header Section (Dark/Light Adaptive Gradient) ---
            item {
                AnimatedEntrance(index = 0) {
                    val isDark = isSarthiDarkTheme()
                    val headerBrush = if (isDark) {
                        Brush.horizontalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF1E293B), Color(0xFF312E81)))
                    } else {
                        PrimaryGradient
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(headerBrush)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                            .padding(22.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AnimatedAppIcon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = adaptiveTint(Color(0xFF4338CA), Color(0xFFA5B4FC)),
                                        animStyle = IconAnimStyle.WIGGLE,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "આજનું સત્ર અને સુવિચાર 🌟",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = adaptiveTint(Color(0xFF4338CA), Color(0xFFA5B4FC)),
                                            letterSpacing = 0.5.sp
                                        )
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(adaptiveTint(Color(0xFFDCFCE7), Color(0xFF064E3B)))
                                        .border(1.dp, adaptiveTint(Color(0xFF86EFAC), Color(0xFF10B981)), CircleShape)
                                        .padding(horizontal = 10.dp, vertical = 3.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        PulsingLiveDot(color = Color(0xFF16A34A), size = 6.dp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "સક્રિય (LIVE)",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = adaptiveTint(Color(0xFF15803D), Color(0xFF6EE7B7)),
                                                fontWeight = FontWeight.Black,
                                                fontSize = 11.sp
                                            )
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "નમસ્તે વિદ્યાર્થી મિત્રો! 👋",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$selectedStandard (GSEB ગુજરાતી માધ્યમ) અભ્યાસ સારથી",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                                ),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Text(
                                    text = randomQuote,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // --- Quick Actions Capsule Icon Strip (ઝડપી સુવિધાઓ - Original Sarthi Style) ---
            item {
                AnimatedEntrance(index = 1) {
                    SarthiHomeQuickActionsBar(
                        onAskAi = { onNavigateToAiSolver(null) },
                        onOpenStudyHub = { onNavigateToStudyHub?.invoke(null) },
                        onOpenPaperGen = onNavigateToPaperGenerator,
                        onOpenTest = onNavigateToTestSelection,
                        onOpenSchedule = onNavigateToSchedule
                    )
                }
            }

            // --- "🎬 AI 3D Learning" Home Section Card ---
            if (lastWatched3d != null) {
                item {
                    AnimatedEntrance(index = 2) {
                        ContinueWatching3dCard(
                            lastWatched = lastWatched3d,
                            onContinue = {
                                if (onOpenAi3dDeepLink != null) {
                                    onOpenAi3dDeepLink(
                                        lastWatched3d.subjectId,
                                        lastWatched3d.chapterId,
                                        lastWatched3d.courseModeId,
                                        lastWatched3d.episodeIndex,
                                        false
                                    )
                                } else {
                                    onNavigateToAi3dLearning()
                                }
                            }
                        )
                    }
                }
            }

            item {
                AnimatedEntrance(index = 2) {
                    Ai3dLearningHomeCard(
                        selectedStandard = selectedStandard,
                        onOpenAi3dLearning = onNavigateToAi3dLearning
                    )
                }
            }

            item {
                AnimatedEntrance(index = 2) {
                    BoardExamCountdownCard(
                        targetDateIso = displaySettings.boardExamDateIso,
                        onUpdateTargetDate = { newDate ->
                            val updated = displaySettings.copy(boardExamDateIso = newDate)
                            displaySettings = updated
                            DisplayPreferences.save(context, updated)
                        }
                    )
                }
            }

            item {
                AnimatedEntrance(index = 2) {
                    WeeklyStudyGoalCard(
                        quizzesCompleted = quizResults.size,
                        weeklyQuizGoal = displaySettings.weeklyQuizGoal,
                        tasksCompleted = completedSchedules,
                        weeklyTaskGoal = displaySettings.weeklyTaskGoal,
                        streakDays = progressSummary3d.streakDays,
                        onUpdateGoals = { newQuizGoal, newTaskGoal ->
                            val updated = displaySettings.copy(
                                weeklyQuizGoal = newQuizGoal,
                                weeklyTaskGoal = newTaskGoal
                            )
                            displaySettings = updated
                            DisplayPreferences.save(context, updated)
                        }
                    )
                }
            }

            // --- Compact Streak, Mastery Badges, Bookmarks & Storage Strip ---
            item {
                AnimatedEntrance(index = 2) {
                    Ai3dMotivationMiniStrip(
                        summary = progressSummary3d,
                        mp4TotalBytes = mp4TotalBytes,
                        onOpenMcqTest = {
                            if (lastWatched3d != null && onOpenAi3dDeepLink != null) {
                                onOpenAi3dDeepLink(
                                    lastWatched3d.subjectId,
                                    lastWatched3d.chapterId,
                                    lastWatched3d.courseModeId,
                                    lastWatched3d.episodeIndex,
                                    true
                                )
                            } else {
                                onNavigateToTestSelection()
                            }
                        },
                        onOpenBookmarksOrCourse = {
                            if (lastWatched3d != null && onOpenAi3dDeepLink != null) {
                                onOpenAi3dDeepLink(
                                    lastWatched3d.subjectId,
                                    lastWatched3d.chapterId,
                                    lastWatched3d.courseModeId,
                                    lastWatched3d.episodeIndex,
                                    false
                                )
                            } else {
                                onNavigateToStudyHub?.invoke(null) ?: onNavigateToAi3dLearning()
                            }
                        },
                        onOpenStorageManager = { showStorageDialog = true }
                    )
                }
            }

        // --- Stats Grid Section (Light Pastels) ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "સમયપત્રક પ્રગતિ",
                    value = if (totalSchedules > 0) "$completedSchedules/$totalSchedules" else "૦/૦",
                    subtitle = "આજનું આયોજન",
                    icon = Icons.Default.CheckCircle,
                    cardBg = LightMintBg,
                    cardBorder = LightMintBorder,
                    iconColor = LightMintText,
                    progress = scheduleProgress,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "સાચવેલી નોંધ",
                    value = "${bookmarkedTopics.size}",
                    subtitle = "બુકમાર્ક પૃષ્ઠો",
                    icon = Icons.Default.Bookmark,
                    cardBg = LightAmberBg,
                    cardBorder = LightAmberBorder,
                    iconColor = LightAmberText,
                    progress = null,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "ટેસ્ટ પરિણામ",
                    value = "${quizResults.size}",
                    subtitle = "કુલ આપેલ ક્વિઝ",
                    icon = Icons.Default.Quiz,
                    cardBg = LightSkyBg,
                    cardBorder = LightSkyBorder,
                    iconColor = LightSkyText,
                    progress = null,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "ઓફલાઇન કેશ",
                    value = "$downloadedMaterialsCount",
                    subtitle = "રૂમ ડેટાબેઝ સેવ્ડ",
                    icon = Icons.Default.CloudDone,
                    cardBg = LightRoseBg,
                    cardBorder = LightRoseBorder,
                    iconColor = LightRoseText,
                    progress = null,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // --- Parent Safety & Live Alerts Banner (વાલી સુરક્ષા & મોનિટરિંગ) ---
        item {
            val isParentConfigured = parentSettings != null && parentSettings.parentPhone.isNotBlank()
            val isLocked = isParentConfigured && parentSettings!!.parentPin.isNotBlank()
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isParentConfigured) {
                        adaptiveTint(Color(0xFFF0FDF4), Color(0xFF0F2922))
                    } else {
                        adaptiveTint(Color(0xFFFEF3C7), Color(0xFF2B2110))
                    }
                ),
                border = BorderStroke(
                    1.dp,
                    if (isParentConfigured) {
                        adaptiveTint(Color(0xFF86EFAC), Color(0xFF14532D))
                    } else {
                        adaptiveTint(Color(0xFFFCD34D), Color(0xFF92400E))
                    }
                ),
                modifier = Modifier.fillMaxWidth().testTag("dashboard_parent_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AnimatedAppIcon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = if (isParentConfigured) adaptiveTint(Color(0xFF15803D), Color(0xFF34D399)) else adaptiveTint(Color(0xFFB45309), Color(0xFFFBBF24)),
                                animStyle = if (isParentConfigured) IconAnimStyle.HEARTBEAT else IconAnimStyle.WIGGLE,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "વાલી સુરક્ષા & મોનિટરિંગ 🛡️",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isParentConfigured) adaptiveTint(Color(0xFF15803D), Color(0xFF6EE7B7)) else adaptiveTint(Color(0xFF92400E), Color(0xFFFCD34D))
                            )
                        }

                        TextButton(
                            onClick = onNavigateToAccount,
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("બધા સેટિંગ્સ ⚙️", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    if (isParentConfigured) {
                        // Number is already saved and active!
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "સક્રિય વાલી નંબર: +91 ${parentSettings!!.parentPhone} ✅",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = adaptiveTint(Color(0xFF166534), Color(0xFF86EFAC))
                            )
                            if (isLocked) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = adaptiveTint(Color(0xFFDCFCE7), Color(0xFF064E3B)),
                                    border = BorderStroke(1.dp, adaptiveTint(Color(0xFF86EFAC), Color(0xFF10B981)))
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Icon(Icons.Default.Lock, contentDescription = null, tint = adaptiveTint(Color(0xFF15803D), Color(0xFF6EE7B7)), modifier = Modifier.size(11.dp))
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text("PIN લૉક", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = adaptiveTint(Color(0xFF15803D), Color(0xFF6EE7B7)))
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "બાળક એપ ખોલશે કે બંધ કરશે ત્યારે આપમેળે વાલીના WhatsApp / SMS પર મેસેજ જશે.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onOpenWhatsApp?.invoke() },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("dashboard_whatsapp_btn")
                            ) {
                                Icon(Icons.Default.Phone, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("WhatsApp 💬", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            OutlinedButton(
                                onClick = { onSendTestAlert?.invoke() },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("dashboard_test_sms_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ટેસ્ટ SMS ✉️", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        // Number is NOT saved yet! In-place setup to enter number immediately!
                        Text(
                            text = "મમ્મી કે પપ્પાનો મોબાઈલ નંબર દાખલ કરો જેથી WhatsApp/SMS પર અભ્યાસની તમામ વિગતો મળે:",
                            fontSize = 12.sp,
                            color = adaptiveTint(Color(0xFF78350F), Color(0xFFFDE68A))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        var inlinePhone by remember { mutableStateOf("") }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = inlinePhone,
                                onValueChange = { input ->
                                    val digits = input.filter { it.isDigit() }
                                    inlinePhone = when {
                                        digits.startsWith("91") && digits.length > 10 -> digits.substring(2).take(10)
                                        digits.startsWith("0") && digits.length > 10 -> digits.substring(1).take(10)
                                        else -> digits.take(10)
                                    }
                                },
                                placeholder = { Text("૧૦ આંકડાનો નંબર", fontSize = 12.sp) },
                                leadingIcon = { Text("+91", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dashboard_parent_phone_input")
                            )
                            Button(
                                onClick = {
                                    val digits = inlinePhone.filter { it.isDigit() }
                                    val clean = when {
                                        digits.startsWith("91") && digits.length > 10 -> digits.substring(2).take(10)
                                        digits.startsWith("0") && digits.length > 10 -> digits.substring(1).take(10)
                                        digits.length >= 10 -> digits.takeLast(10)
                                        else -> digits
                                    }
                                    if (clean.length == 10) {
                                        onSaveParentPhone?.invoke(clean)
                                    } else {
                                        Toast.makeText(context, "૧૦ આંકડાનો મોબાઈલ નંબર દાખલ કરો!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                                modifier = Modifier.height(52.dp).testTag("dashboard_save_parent_phone_btn")
                            ) {
                                Text("સેવ કરો ✅", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // --- Quick Nav Menu Cards ---
        item {
            Text(
                text = "ઝડપી શોર્ટકટ્સ (Quick Actions)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                QuickNavCard(
                    title = "સમયપત્રક",
                    subtitle = "દૈનિક ટાઈમટેબલ 📅",
                    icon = Icons.Default.CalendarToday,
                    cardBg = LightSkyBg,
                    cardBorder = LightSkyBorder,
                    accentColor = LightSkyText,
                    onClick = onNavigateToSchedule,
                    modifier = Modifier.weight(1f)
                )
                QuickNavCard(
                    title = "સારથી AI",
                    subtitle = "શંકા નિવારણ 💡",
                    icon = Icons.Default.Psychology,
                    cardBg = LightLavenderBg,
                    cardBorder = LightLavenderBorder,
                    accentColor = LightLavenderText,
                    onClick = { onNavigateToAiSolver(null) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // --- Dedicated School Paper Generator Hero Banner ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .bouncyClickable { onNavigateToPaperGenerator() }
                    .testTag("dashboard_paper_gen_hero_banner"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFFBEB)
                ),
                border = BorderStroke(1.5.dp, Color(0xFFFCD34D)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD97706)),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedAppIcon(
                            imageVector = Icons.Default.Assignment,
                            contentDescription = "પેપર બનાવો",
                            tint = Color.White,
                            animStyle = IconAnimStyle.FLOAT,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "સ્કૂલ પેપર જનરેટર 📄",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF78350F)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFDCFCE7),
                                border = BorderStroke(1.dp, Color(0xFF86EFAC))
                            ) {
                                Text(
                                    text = "ધોરણ ૧-૧૨",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF15803D),
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "તમારી શાળાનું નામ, વિષય, તારીખ અને ગુણ સેટ કરીને A4 પ્રિન્ટેબલ પેપર તૈયાર કરો 🖨️",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF92400E),
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        val paperBtnInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = onNavigateToPaperGenerator,
                            interactionSource = paperBtnInteraction,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .pressBounceScale(paperBtnInteraction)
                                .testTag("dashboard_generate_paper_direct_btn")
                        ) {
                            AnimatedAppIcon(
                                imageVector = Icons.Default.AutoFixHigh,
                                contentDescription = null,
                                tint = Color.White,
                                animStyle = IconAnimStyle.WIGGLE,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("પેપર બનાવો (Create Paper) 📄", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }

        // --- Dedicated Practice Test Hero Banner ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .bouncyClickable { onNavigateToTestSelection() }
                    .testTag("dashboard_test_hero_banner"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF5F3FF)
                ),
                border = BorderStroke(1.5.dp, Color(0xFFDDD6FE)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF7C3AED)),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedAppIcon(
                            imageVector = Icons.Default.Quiz,
                            contentDescription = "ટેસ્ટ આપો",
                            tint = Color.White,
                            animStyle = IconAnimStyle.BOUNCE_POP,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "ઓનલાઇન કસોટી / ટેસ્ટ",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4C1D95)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFDCFCE7),
                                border = BorderStroke(1.dp, Color(0xFF86EFAC))
                            ) {
                                Text(
                                    text = "MCQ",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF15803D),
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "ગણિત, વિજ્ઞાન, સા.વિ., ગુજરાતી, અંગ્રેજીની ૧૦ પ્રશ્નોની કસોટી આપો 🎯",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF5B21B6),
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        val testBtnInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = onNavigateToTestSelection,
                            interactionSource = testBtnInteraction,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .pressBounceScale(testBtnInteraction)
                                .testTag("dashboard_start_test_direct_button")
                        ) {
                            AnimatedAppIcon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                animStyle = IconAnimStyle.PULSE,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ટેસ્ટ આપો (Select Subject) ▶️", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }

        // --- Dedicated Gujarati Medium Study Materials Hub Banner ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .bouncyClickable { onNavigateToStudyHub?.invoke(null) }
                    .testTag("dashboard_study_materials_hub_banner"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFEFF6FF)
                ),
                border = BorderStroke(1.5.dp, Color(0xFFBFDBFE)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2563EB)),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedAppIcon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = "અભ્યાસ સાહિત્ય",
                                tint = Color.White,
                                animStyle = IconAnimStyle.FLOAT,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "અભ્યાસ સાહિત્ય કેન્દ્ર 📚",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E3A8A)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFFDCFCE7),
                                    border = BorderStroke(1.dp, Color(0xFF86EFAC))
                                ) {
                                    Text(
                                        text = "GSEB",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF15803D),
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "ગણિત, વિજ્ઞાન, સા.વિ.ના સૂત્રો, સમીકરણો, IMP પ્રશ્નોત્તર & આકૃતિઓ 🎯",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF1E40AF),
                                lineHeight = 16.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Quick Subject & Category Badges
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFEF3C7),
                            border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "📐 ગણિત સૂત્રો",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB45309),
                                modifier = Modifier.padding(vertical = 5.dp, horizontal = 4.dp),
                                maxLines = 1
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFDCFCE7),
                            border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "🔬 વિજ્ઞાન IMP",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF15803D),
                                modifier = Modifier.padding(vertical = 5.dp, horizontal = 4.dp),
                                maxLines = 1
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFF3E8FF),
                            border = BorderStroke(1.dp, Color(0xFFDDD6FE)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "🗺️ સા.વિ. નકશા",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6B21A8),
                                modifier = Modifier.padding(vertical = 5.dp, horizontal = 4.dp),
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { onNavigateToStudyHub?.invoke(null) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("dashboard_open_study_materials_hub_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("બધા વિષયોનું સાહિત્ય જુઓ (Open Materials Hub) ➔", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        // --- GSEB Core Subjects Section ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "મુખ્ય વિષયો ($selectedStandard)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFEEF2FF)
                ) {
                    Text(
                        text = "કુલ ${subjects.size} વિષયો",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4F46E5),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        items(subjects) { subject ->
            val subCat = com.example.data.model.PaperGeneratorRepository.getSubjectCategory(subject.name, subject.id)
            val (cardBg, cardBorder, accentColor) = when (subCat) {
                "math" -> Triple(LightSkyBg, LightSkyBorder, LightSkyText)
                "physics" -> Triple(LightSkyBg, LightSkyBorder, Color(0xFF0284C7))
                "chemistry" -> Triple(LightMintBg, LightMintBorder, Color(0xFF0D9488))
                "biology", "science", "evs" -> Triple(LightMintBg, LightMintBorder, LightMintText)
                "social_science", "commerce" -> Triple(LightAmberBg, LightAmberBorder, LightAmberText)
                "gujarati" -> Triple(LightRoseBg, LightRoseBorder, LightRoseText)
                "english", "economics" -> Triple(LightLavenderBg, LightLavenderBorder, LightLavenderText)
                "sanskrit" -> Triple(Color(0xFFFEF3C7), Color(0xFFFDE68A), Color(0xFFD97706))
                "hindi" -> Triple(Color(0xFFDCFCE7), Color(0xFFBBF7D0), Color(0xFF16A34A))
                else -> Triple(Color(0xFFF1F5F9), Color(0xFFE2E8F0), Color(0xFF475569))
            }
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .testTag("subject_card_${subject.id}")
                    .bouncyClickable(pressedScale = 0.96f) { onNavigateToStudy(subject) },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = cardBg
                ),
                border = BorderStroke(1.dp, cardBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val subjectIcon = when {
                            subject.iconName == "functions" || subject.id.contains("math") || subject.id.contains("ganit") -> Icons.Default.Functions
                            subject.iconName == "science" || subject.id.contains("sci") -> Icons.Default.Science
                            subject.iconName == "nature" || subject.id.contains("paryavaran") || subject.id.contains("aaspas") -> Icons.Default.Eco
                            subject.iconName == "public" || subject.id.contains("soc") -> Icons.Default.Public
                            subject.iconName == "translate" || subject.id.contains("eng") -> Icons.Default.Translate
                            subject.iconName == "menu_book" || subject.iconName == "book" || subject.id.contains("guj") -> Icons.AutoMirrored.Filled.MenuBook
                            subject.iconName == "auto_stories" || subject.id.contains("sans") -> Icons.Default.AutoStories
                            subject.iconName == "record_voice_over" || subject.id.contains("hindi") -> Icons.Default.RecordVoiceOver
                            else -> Icons.Default.School
                        }
                        val subjectAnimStyle = when (subCat) {
                            "math", "physics" -> IconAnimStyle.PULSE
                            "science", "chemistry", "biology", "evs" -> IconAnimStyle.WIGGLE
                            "social_science", "commerce" -> IconAnimStyle.SPIN_SLOW
                            else -> IconAnimStyle.FLOAT
                        }
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedAppIcon(
                                imageVector = subjectIcon,
                                contentDescription = subject.name,
                                tint = accentColor,
                                animStyle = subjectAnimStyle,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = subject.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${subject.chapters.size} પ્રકરણો • સંપૂર્ણ અભ્યાસક્રમ",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF475569)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.8f)),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedAppIcon(
                                imageVector = Icons.Default.ArrowForwardIos,
                                contentDescription = "વાંચો",
                                tint = accentColor,
                                animStyle = IconAnimStyle.PULSE,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Secondary Quick Action Chips inside Subject Card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, cardBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .bouncyClickable(pressedScale = 0.94f) { onNavigateToStudyHub?.invoke(subject.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                AnimatedAppIcon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = accentColor,
                                    animStyle = IconAnimStyle.PULSE,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("સાહિત્ય & સૂત્રો", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = accentColor)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, cardBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .bouncyClickable(pressedScale = 0.94f) { onNavigateToStudy(subject) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                AnimatedAppIcon(
                                    imageVector = Icons.Default.ListAlt,
                                    contentDescription = null,
                                    tint = Color(0xFF334155),
                                    animStyle = IconAnimStyle.PULSE,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("પ્રકરણવાર નોંધ", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF334155))
                            }
                        }
                    }
                }
            }
        }

        // --- Recent Quiz Results History ---
        if (quizResults.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "છેલ્લી કસોટીઓના પરિણામો (Quiz History)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(quizResults.take(4)) { result ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = result.quizTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = result.subject,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (result.score.toFloat() / result.totalQuestions >= 0.7f)
                                        Color(0xFFE8F5E9)
                                    else Color(0xFFFFEBEE)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${result.score} / ${result.totalQuestions}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (result.score.toFloat() / result.totalQuestions >= 0.7f)
                                    Color(0xFF2E7D32)
                                else Color(0xFFC62828)
                            )
                        }
                    }
                }
            }
        }
    }

    // Quick Navigation Menu Sheet wired to Header Menu Button
    if (showQuickMenuSheet) {
        ModalBottomSheet(
            onDismissRequest = { showQuickMenuSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "સારથી સ્માર્ટ સ્ટડી મેનુ",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$userName • $userStandardAndMedium",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outline)

                val menuItems = listOf(
                    Triple("🎬 AI 3D Learning (૩D વિડિયો પાઠ)", Icons.Default.MovieCreation) { onNavigateToAi3dLearning() },
                    Triple("અભ્યાસ સામગ્રી & PDF", Icons.AutoMirrored.Filled.MenuBook) { onNavigateToStudyHub?.invoke(null); Unit },
                    Triple("સ્કૂલ પેપર જનરેટર", Icons.Default.Description) { onNavigateToPaperGenerator() },
                    Triple("મહાવરા કસોટી (Practice Test)", Icons.Default.Quiz) { onNavigateToTestSelection() },
                    Triple("સારથી AI (શંકા નિવારણ)", Icons.Default.Psychology) { onNavigateToAiSolver(null) },
                    Triple("દૈનિક સમયપત્રક (Schedule)", Icons.Default.CalendarToday) { onNavigateToSchedule() },
                    Triple("વિદ્યાર્થી ખાતું & પ્રગતિ અહેવાલ", Icons.Default.BarChart) { onNavigateToAccount() }
                )

                menuItems.forEach { (label, icon, action) ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                showQuickMenuSheet = false
                                action()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(icon, contentDescription = null, tint = Color(0xFF4F46E5), modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color(0xFF1E293B), modifier = Modifier.weight(1f))
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(20.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
    if (showStorageDialog) {
        Ai3dStorageManagerDialog(
            onDismiss = { showStorageDialog = false },
            onFilesChanged = { storageScanToken += 1 }
        )
    }
}
}

@Composable
private fun Ai3dLearningHomeCard(
    selectedStandard: String,
    onOpenAi3dLearning: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .bouncyClickable(pressedScale = 0.96f) { onOpenAi3dLearning() }
            .testTag("dashboard_ai_3d_learning_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEEF2FF)),
        border = BorderStroke(1.5.dp, Color(0xFFA5B4FC)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF4F46E5), Color(0xFF0EA5E9))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedAppIcon(
                        imageVector = Icons.Default.MovieCreation,
                        contentDescription = "AI 3D Learning",
                        tint = Color.White,
                        animStyle = IconAnimStyle.FLOAT,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "🎬 AI 3D Learning",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1E1B4B)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFDBEAFE),
                            border = BorderStroke(1.dp, Color(0xFF93C5FD))
                        ) {
                            Text(
                                text = "ધોરણ ૧–૧૨",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1D4ED8),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "$selectedStandard અને ધોરણ ૧–૧૨ ના બધા પ્રકરણોના Boy/Girl 3D ટીચર વિડિયો પાઠ જુઓ!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF312E81),
                        lineHeight = 17.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFBAE6FD)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "👨‍🏫 સર (Sir)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0369A1),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFFBCFE8)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "👩‍🏫 મેડમ (Madam)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFBE185D),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onOpenAi3dLearning,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("dashboard_open_ai_3d_learning_btn")
            ) {
                AnimatedAppIcon(
                    imageVector = Icons.Default.PlayCircle,
                    contentDescription = null,
                    tint = Color.White,
                    animStyle = IconAnimStyle.PULSE,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "૩D વિડિયો પાઠ સ્ટુડિયો ખોલો (Open 3D Studio) ▶️",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun SarthiHomeQuickActionsBar(
    onAskAi: () -> Unit,
    onOpenStudyHub: () -> Unit,
    onOpenPaperGen: () -> Unit,
    onOpenTest: () -> Unit,
    onOpenSchedule: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ઝડપી એક્સેસ (Quick Actions)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "૧ ક્લિક ⚡",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4F46E5)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.25.dp, Color(0xFFE0E7FF)),
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dashboard_quick_actions_capsule")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickActionCapsuleItem(
                    label = "સારથી AI",
                    icon = Icons.Default.Psychology,
                    accentColor = Color(0xFF7C3AED),
                    bgColor = Color(0xFFF5F3FF),
                    onClick = onAskAi,
                    modifier = Modifier.weight(1f),
                    testTag = "quick_pill_ai"
                )
                QuickActionCapsuleItem(
                    label = "નોંધ PDF",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    accentColor = Color(0xFF2563EB),
                    bgColor = Color(0xFFEFF6FF),
                    onClick = onOpenStudyHub,
                    modifier = Modifier.weight(1f),
                    testTag = "quick_pill_notes"
                )
                QuickActionCapsuleItem(
                    label = "પેપર",
                    icon = Icons.Default.Assignment,
                    accentColor = Color(0xFFD97706),
                    bgColor = Color(0xFFFFFBEB),
                    onClick = onOpenPaperGen,
                    modifier = Modifier.weight(1f),
                    testTag = "quick_pill_paper"
                )
                QuickActionCapsuleItem(
                    label = "કસોટી",
                    icon = Icons.Default.Quiz,
                    accentColor = Color(0xFF4F46E5),
                    bgColor = Color(0xFFEEF2FF),
                    onClick = onOpenTest,
                    modifier = Modifier.weight(1f),
                    testTag = "quick_pill_test"
                )
                QuickActionCapsuleItem(
                    label = "ટાઇમટેબલ",
                    icon = Icons.Default.CalendarToday,
                    accentColor = Color(0xFF059669),
                    bgColor = Color(0xFFECFDF5),
                    onClick = onOpenSchedule,
                    modifier = Modifier.weight(1f),
                    testTag = "quick_pill_schedule"
                )
            }
        }
    }
}

@Composable
private fun QuickActionCapsuleItem(
    label: String,
    icon: ImageVector,
    accentColor: Color,
    bgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Column(
        modifier = modifier
            .heightIn(min = 58.dp)
            .clip(RoundedCornerShape(20.dp))
            .bouncyClickable(pressedScale = 0.92f, onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            AnimatedAppIcon(
                imageVector = icon,
                contentDescription = label,
                tint = accentColor,
                animStyle = IconAnimStyle.PULSE,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    cardBg: Color = MaterialTheme.colorScheme.surface,
    cardBorder: Color = MaterialTheme.colorScheme.outline,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    progress: Float?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedAppIcon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        animStyle = IconAnimStyle.PULSE,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF475569)
            )

            if (progress != null) {
                val animatedProgress by animateFloatAsState(
                    targetValue = progress.coerceIn(0f, 1f),
                    animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
                    label = "stat_progress"
                )
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = iconColor,
                    trackColor = Color.White.copy(alpha = 0.8f),
                )
            }
        }
    }
}

@Composable
fun QuickNavCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    cardBg: Color = MaterialTheme.colorScheme.surface,
    cardBorder: Color = MaterialTheme.colorScheme.outline,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .testTag("quick_nav_${title}")
            .bouncyClickable(pressedScale = 0.94f) { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                AnimatedAppIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    animStyle = IconAnimStyle.BOUNCE_POP,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF475569),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
@Composable
fun HighDensityHeader(
    title: String,
    subtitle: String,
    onMenuClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(LightSkyBg)
                        .bouncyClickable(pressedScale = 0.9f) { onMenuClick() },
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedAppIcon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menu",
                        tint = LightSkyText,
                        animStyle = IconAnimStyle.NONE,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A),
                        lineHeight = 16.sp
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF64748B),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(LightLavenderBg)
                    .bouncyClickable(pressedScale = 0.9f) { onProfileClick() }
                    .testTag("dashboard_profile_button"),
                contentAlignment = Alignment.Center
            ) {
                AnimatedAppIcon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = "Profile",
                    tint = LightLavenderText,
                    animStyle = IconAnimStyle.PULSE,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        HorizontalDivider(
            color = Color(0xFFE2E8F0),
            thickness = 1.dp
        )
    }
}
