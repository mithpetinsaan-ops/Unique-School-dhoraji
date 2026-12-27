package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.DeleteOutline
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai3d.Ai3dCoursePreferences
import com.example.data.database.DoubtMessage
import com.example.data.model.StudyRepository
import com.example.ui.components.AnimatedAppIcon
import com.example.ui.components.AnimatedThinkingDots
import com.example.ui.components.IconAnimStyle
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.bouncyClickable
import com.example.ui.components.pressBounceScale
import com.example.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiDoubtSolverScreen(
    initialPrompt: String?,
    doubtMessages: List<DoubtMessage>,
    isGenerating: Boolean,
    onAskDoubt: (String) -> Unit,
    onClearChat: () -> Unit,
    onDeleteMessage: (Int) -> Unit,
    onBack: () -> Unit,
    selectedStandard: String = "ધોરણ ૧૦",
    onAskDoubtWithImage: ((question: String, imageBase64: String, mimeType: String) -> Unit)? = null,
    onOpen3dLessonForMatch: ((subjectId: String, chapterId: String) -> Unit)? = null
) {
    var queryInput by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var isEncodingImage by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            Toast.makeText(context, "ફોટો પસંદ થયો! હવે 'મોકલો' દબાવો 📷", Toast.LENGTH_SHORT).show()
        }
    }

    val subjectsForStd = remember(selectedStandard) {
        StudyRepository.getSubjectsForStandard(selectedStandard)
    }

    // 1. Native Voice Recognition / Speech-to-Text Setup
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val data = result.data
            val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spokenText = results?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                queryInput = spokenText
            }
        }
    }

    val startSpeechRecognition = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "gu-IN") // Prefer Gujarati speaking
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "gu-IN")
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, "gu-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "ડાઉટ પૂછવા માટે બોલો (ગુજરાતી અથવા અંગ્રેજી)")
        }
        try {
            speechLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "વાણી ઓળખ સેવા ઉપલબ્ધ નથી.", Toast.LENGTH_SHORT).show()
        }
    }

    // 2. Sweet Gujarati / Hindi Text-to-Speech engine setup
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var ttsInitialized by remember { mutableStateOf(false) }
    var speakingText by remember { mutableStateOf<String?>(null) }

    DisposableEffect(context) {
        val speech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsInitialized = true
            }
        }
        tts = speech
        onDispose {
            speech.stop()
            speech.shutdown()
        }
    }

    LaunchedEffect(tts, ttsInitialized) {
        if (ttsInitialized && tts != null) {
            val localeGu = Locale.forLanguageTag("gu-IN")
            val result = tts?.setLanguage(localeGu)
            
            try {
                val voices = tts?.voices
                if (voices != null) {
                    val guFemaleVoice = voices.find { voice ->
                        voice.locale.language == "gu" && 
                        (voice.name.contains("female", ignoreCase = true) || voice.name.contains("-f-", ignoreCase = true))
                    }
                    if (guFemaleVoice != null) {
                        tts?.voice = guFemaleVoice
                    } else {
                        val guVoice = voices.find { it.locale.language == "gu" }
                        if (guVoice != null) tts?.voice = guVoice
                    }
                }
            } catch (e: Exception) { }

            tts?.setPitch(1.05f)
            tts?.setSpeechRate(1.15f)

            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                val localeHi = Locale.forLanguageTag("hi-IN")
                val resultHi = tts?.setLanguage(localeHi)
                
                try {
                    val voices = tts?.voices
                    if (voices != null) {
                        val hiFemaleVoice = voices.find { voice ->
                            voice.locale.language == "hi" && 
                            (voice.name.contains("female", ignoreCase = true) || voice.name.contains("-f-", ignoreCase = true))
                        }
                        if (hiFemaleVoice != null) {
                            tts?.voice = hiFemaleVoice
                        }
                    }
                } catch (e: Exception) { }

                tts?.setPitch(1.05f)
                tts?.setSpeechRate(1.15f)

                if (resultHi == TextToSpeech.LANG_MISSING_DATA || resultHi == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.setLanguage(Locale.US)
                    tts?.setPitch(1.05f)
                    tts?.setSpeechRate(1.15f)
                }
            }
        }
    }

    val speakResponse: (String) -> Unit = { text ->
        if (ttsInitialized && tts != null) {
            if (speakingText == text) {
                tts?.stop()
                speakingText = null
            } else {
                tts?.stop()
                speakingText = text
                // Clean markdown symbols for clearer, smoother pronunciation
                val cleanText = text
                    .replace("**", "")
                    .replace("*", "")
                    .replace("#", "")
                    .replace("###", "")
                tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "DoubtTTS")
            }
        } else {
            Toast.makeText(context, "સ્પીચ એન્જિન હજુ લોડ થઈ રહ્યું છે...", Toast.LENGTH_SHORT).show()
        }
    }

    // Suggestions chips
    val suggestions = listOf(
        "ગુસાઅ (GCD) અને લસાઅ એટલે શું? 🔢",
        "pH માપક્રમ દૈનિક જીવનમાં શા માટે જરૂરી છે? 🧪",
        "લોથલ બંદરનો ઇતિહાસ સમજાવો. 🚢",
        "વૈષ્ણવજન કાવ્યનો મુખ્ય સંદેશ શું છે? 🌸"
    )

    // Trigger initial prompt if sent from other screens
    LaunchedEffect(initialPrompt) {
        if (!initialPrompt.isNullOrBlank()) {
            onAskDoubt(initialPrompt)
        }
    }

    // Auto-scroll to last message on updates
    LaunchedEffect(doubtMessages.size, isGenerating) {
        if (doubtMessages.isNotEmpty()) {
            coroutineScope.launch {
                listState.animateScrollToItem(doubtMessages.size)
            }
        }
    }

    // Clear Chat Confirmation Dialog
    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            title = {
                Text("ચેટ ઇતિહાસ સાફ કરવો છે?", fontWeight = FontWeight.Bold)
            },
            text = {
                Text("આનાથી તમારા પૂછાયેલા તમામ અગાઉના પ્રશ્નો અને સારથી AI ના જવાબો કાયમ માટે સાફ થઈ જશે. શું તમે આગળ વધવા માંગો છો?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearChat()
                        showClearConfirmDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("હા, સાફ કરો", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text("રદ કરો")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "સારથી AI ડાઉટ સોલ્વર",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (doubtMessages.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(LightMintBg)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "${doubtMessages.size} સાચવેલ 💾",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LightMintText,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFFEF3C7))
                                    .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    PulsingLiveDot(color = Color(0xFFD97706), size = 5.dp)
                                    AnimatedAppIcon(
                                        imageVector = Icons.Default.Bolt,
                                        contentDescription = null,
                                        tint = Color(0xFFD97706),
                                        animStyle = IconAnimStyle.WIGGLE,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "ટર્બો સ્પીડ ⚡",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFB45309),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Flash-Lite સુપરફાસ્ટ એન્જિન • ત્વરિત નિવારણ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "પાછળ જાઓ"
                        )
                    }
                },
                actions = {
                    if (doubtMessages.isNotEmpty()) {
                        IconButton(
                            onClick = { showClearConfirmDialog = true },
                            modifier = Modifier.testTag("clear_chat_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "ચેટ સાફ કરો",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            // Chat messages list
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Persistent Storage Info Banner & Tip
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AnimatedAppIcon(
                                imageVector = Icons.Default.TipsAndUpdates,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                animStyle = IconAnimStyle.PULSE,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "શિક્ષણ ટીપ: તમે પૂછેલા બધા પ્રશ્નો આપમેળે સાચવી લેવાય છે જેથી તમે ગમે ત્યારે પુનરાવર્તન કરી શકો!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                // If no messages yet, show introductory message
                if (doubtMessages.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, LightLavenderBorder),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(LightLavenderBg)
                                            .border(1.dp, LightLavenderBorder, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AnimatedAppIcon(
                                            imageVector = Icons.Default.Psychology,
                                            contentDescription = null,
                                            tint = LightLavenderText,
                                            animStyle = IconAnimStyle.FLOAT,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "નમસ્તે સ્માર્ટ વિદ્યાર્થી! 🙏",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color(0xFF1E1B4B)
                                        )
                                        Text(
                                            text = "હું છું તમારો 'સારથી AI' અભ્યાસ મિત્ર",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF64748B)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "ગણિત, વિજ્ઞાન, સામાજિક વિજ્ઞાન, ગુજરાતી કે અંગ્રેજીના કોઈપણ પ્રશ્નમાં મૂંઝવણ હોય તો અહીં પૂછો. તમારા બધા પ્રશ્નો-જવાબો અહીં હંમેશા સાચવેલા રહેશે!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF334155),
                                    lineHeight = 22.sp
                                )
                            }
                        }
                    }
                }

                // Render persistent messages
                val lastAiMessageId = doubtMessages.lastOrNull { it.sender != "User" }?.id
                items(doubtMessages, key = { it.id }) { msg ->
                    val isUser = msg.sender == "User"
                    val isSpeaking = speakingText == msg.message
                    val matched3dTarget = remember(msg.id, isUser, subjectsForStd) {
                        if (isUser || onOpen3dLessonForMatch == null) null
                        else {
                            var bestPair: Triple<String, String, String>? = null
                            var bestScore = 0
                            val hay = msg.message.lowercase(Locale.ROOT)
                            subjectsForStd.forEach { sub ->
                                val ch = Ai3dCoursePreferences.findBestMatchingChapterForText(sub, msg.message)
                                if (ch != null) {
                                    var score = 0
                                    ch.title.lowercase(Locale.ROOT)
                                        .split(Regex("[\\s,.:;()\\-–—]+"))
                                        .filter { it.length >= 3 }
                                        .forEach { tok -> if (hay.contains(tok)) score += 3 }
                                    ch.topics.forEach { t ->
                                        t.name.lowercase(Locale.ROOT)
                                            .split(Regex("[\\s,.:;()\\-–—]+"))
                                            .filter { it.length >= 3 }
                                            .forEach { tok -> if (hay.contains(tok)) score += 2 }
                                    }
                                    if (score > bestScore) {
                                        bestScore = score
                                        bestPair = Triple(sub.id, ch.id, ch.title)
                                    }
                                }
                            }
                            if (bestScore >= 2) bestPair else null
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ChatBubble(
                            text = msg.message,
                            isUser = isUser,
                            timestamp = msg.timestamp,
                            isSpeaking = isSpeaking,
                            onSpeakClick = { speakResponse(msg.message) },
                            onDelete = { onDeleteMessage(msg.id) }
                        )

                        if (!isUser && matched3dTarget != null && onOpen3dLessonForMatch != null) {
                            OutlinedButton(
                                onClick = { onOpen3dLessonForMatch(matched3dTarget.first, matched3dTarget.second) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .padding(start = 46.dp)
                                    .heightIn(min = 48.dp)
                                    .testTag("doubt_open_3d_${msg.id}")
                            ) {
                                Icon(Icons.Default.ViewInAr, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "🎬 3D પાઠ: ${matched3dTarget.third.take(24)}",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (!isUser && !isGenerating && msg.id == lastAiMessageId) {
                            val followUps = listOf(
                                "સરળ રીતે સમજાવો" to "ઉપરનો જવાબ વધુ સરળ રીતે સ્ટેપ-બાય-સ્ટેપ સમજાવો.",
                                "ઉદાહરણ આપો" to "આ મુદ્દાનું એક સરળ રોજિંદા જીવનનું ઉદાહરણ આપો.",
                                "બોર્ડ IMP મુદ્દા" to "આ પ્રશ્ન માટે બોર્ડ પરીક્ષામાં યાદ રાખવા જેવા મુખ્ય IMP મુદ્દા આપો."
                            )
                            LazyRow(
                                contentPadding = PaddingValues(start = 46.dp, end = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(followUps) { (label, prompt) ->
                                    AssistChip(
                                        onClick = { onAskDoubt(prompt) },
                                        label = { Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("doubt_followup_${label.hashCode()}")
                                    )
                                }
                            }
                        }
                    }
                }

                // AI is thinking indicator
                if (isGenerating) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedAppIcon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    animStyle = IconAnimStyle.HEARTBEAT,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AnimatedThinkingDots(color = MaterialTheme.colorScheme.primary)
                                    AnimatedAppIcon(
                                        imageVector = Icons.Default.Bolt,
                                        contentDescription = null,
                                        tint = Color(0xFFD97706),
                                        animStyle = IconAnimStyle.WIGGLE,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "સારથી ટર્બો AI ત્વરિત ઉત્તર લખી રહ્યું છે...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Suggestions horizontal tray (Only visible if not currently generating and small chat)
            if (!isGenerating && doubtMessages.size <= 2) {
                Column(modifier = Modifier.padding(bottom = 8.dp)) {
                    Text(
                        text = "વારંવાર પૂછાતા પ્રશ્નો:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(start = 16.dp, bottom = 6.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(suggestions) { s ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .bouncyClickable(pressedScale = 0.96f) { onAskDoubt(s) }
                                        .testTag("suggestion_chip_${s.hashCode()}"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = LightSkyBg
                                    ),
                                    border = BorderStroke(1.dp, LightSkyBorder)
                                ) {
                                    Text(
                                        text = s,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LightSkyText,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Chat input row with zero-permission Photo Picker preview
            Surface(
                tonalElevation = 2.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    if (selectedImageUri != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("doubt_selected_image_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.Image, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "પ્રશ્નનો ફોટો તૈયાર છે 📷 (Send દબાવો)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                IconButton(
                                    onClick = { selectedImageUri = null },
                                    modifier = Modifier.testTag("doubt_clear_image_btn")
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "ફોટો દૂર કરો", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Zero-permission Android Photo Picker button
                        if (onAskDoubtWithImage != null) {
                            IconButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                enabled = !isGenerating && !isEncodingImage,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .testTag("doubt_photo_picker_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddPhotoAlternate,
                                    contentDescription = "પ્રશ્નનો ફોટો પસંદ કરો",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                        }

                        OutlinedTextField(
                            value = queryInput,
                            onValueChange = { queryInput = it },
                            placeholder = { Text(if (selectedImageUri != null) "ફોટો વિશે પૂછો (વૈકલ્પિક)..." else "તમારો શંકાસ્પદ પ્રશ્ન પૂછો...") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_input"),
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            maxLines = 3,
                            trailingIcon = {
                                if (queryInput.isNotBlank()) {
                                    IconButton(onClick = { queryInput = "" }) {
                                        Icon(imageVector = Icons.Default.Clear, contentDescription = "સાફ કરો")
                                    }
                                }
                            }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        // Speech-to-Text Mic Button
                        val micInteraction = remember { MutableInteractionSource() }
                        IconButton(
                            onClick = { startSpeechRecognition() },
                            enabled = !isGenerating && !isEncodingImage,
                            interactionSource = micInteraction,
                            modifier = Modifier
                                .size(48.dp)
                                .pressBounceScale(micInteraction, pressedScale = 0.88f)
                                .clip(CircleShape)
                                .background(LightMintBg)
                                .border(1.dp, LightMintBorder, CircleShape)
                                .testTag("mic_button")
                        ) {
                            AnimatedAppIcon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "બોલીને પૂછો",
                                tint = LightMintText,
                                animStyle = if (!isGenerating) IconAnimStyle.PULSE else IconAnimStyle.NONE
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        val sendInteraction = remember { MutableInteractionSource() }
                        IconButton(
                            onClick = {
                                if (isGenerating || isEncodingImage) return@IconButton
                                val uri = selectedImageUri
                                if (uri != null && onAskDoubtWithImage != null) {
                                    val promptSnapshot = queryInput
                                    queryInput = ""
                                    selectedImageUri = null
                                    coroutineScope.launch {
                                        isEncodingImage = true
                                        val encoded = withContext(Dispatchers.IO) {
                                            try {
                                                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                                                if (bytes == null) null else {
                                                    val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                                    if (bmp == null) Base64.encodeToString(bytes, Base64.NO_WRAP)
                                                    else {
                                                        val maxDim = 1024
                                                        val scale = minOf(1f, maxDim.toFloat() / maxOf(bmp.width, bmp.height).coerceAtLeast(1))
                                                        val resized = if (scale < 1f) {
                                                            Bitmap.createScaledBitmap(bmp, (bmp.width * scale).toInt().coerceAtLeast(1), (bmp.height * scale).toInt().coerceAtLeast(1), true)
                                                        } else bmp
                                                        val out = ByteArrayOutputStream()
                                                        resized.compress(Bitmap.CompressFormat.JPEG, 82, out)
                                                        Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                                                    }
                                                }
                                            } catch (_: Exception) {
                                                null
                                            }
                                        }
                                        isEncodingImage = false
                                        if (encoded != null) {
                                            onAskDoubtWithImage(promptSnapshot, encoded, "image/jpeg")
                                        } else {
                                            Toast.makeText(context, "ફોટો વાંચી શકાયો નથી. ફરી પ્રયાસ કરો.", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                } else if (queryInput.isNotBlank()) {
                                    onAskDoubt(queryInput)
                                    queryInput = ""
                                }
                            },
                            enabled = !isGenerating && !isEncodingImage,
                            interactionSource = sendInteraction,
                            modifier = Modifier
                                .size(48.dp)
                                .pressBounceScale(sendInteraction, pressedScale = 0.88f)
                                .clip(CircleShape)
                                .background(ActionButtonGradient)
                                .testTag("send_chat_button")
                        ) {
                            AnimatedAppIcon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "મોકલો",
                                tint = Color.White,
                                animStyle = if ((queryInput.isNotBlank() || selectedImageUri != null) && !isGenerating) IconAnimStyle.BOUNCE_POP else IconAnimStyle.NONE
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubble(
    text: String,
    isUser: Boolean,
    timestamp: Long = System.currentTimeMillis(),
    isSpeaking: Boolean = false,
    onSpeakClick: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    val timeFormatter = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
    val formattedTime = remember(timestamp) { timeFormatter.format(Date(timestamp)) }

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(240)) + slideInHorizontally(
            animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
            initialOffsetX = { if (isUser) 48 else -48 }
        ) + scaleIn(initialScale = 0.94f, animationSpec = tween(220))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
        ) {
            if (!isUser) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(LightLavenderBg)
                        .border(BorderStroke(1.dp, LightLavenderBorder), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedAppIcon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = LightLavenderText,
                        animStyle = IconAnimStyle.PULSE,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
            }

            Card(
                shape = RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 20.dp,
                    bottomStart = if (isUser) 20.dp else 4.dp,
                    bottomEnd = if (isUser) 4.dp else 20.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = if (isUser)
                        Color(0xFF4F46E5)
                    else
                        Color.White
                ),
                border = if (isUser) null else BorderStroke(1.dp, LightLavenderBorder),
                modifier = Modifier.widthIn(max = 300.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    // Formatting bullet points and bold lines in response
                    val formattedText = text.replace("**", "") // Basic clean for bold
                    Text(
                        text = formattedText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isUser) Color.White else Color(0xFF0F172A),
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isUser) Color.White.copy(alpha = 0.7f) else Color(0xFF94A3B8),
                            fontSize = 10.sp
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!isUser && onSpeakClick != null) {
                                TextButton(
                                    onClick = onSpeakClick,
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("doubt_speak_btn")
                                ) {
                                    AnimatedAppIcon(
                                        imageVector = if (isSpeaking) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                        contentDescription = if (isSpeaking) "અવાજ બંધ કરો" else "સાંભળો",
                                        tint = if (isSpeaking) LightLavenderText else Color(0xFF475569),
                                        animStyle = if (isSpeaking) IconAnimStyle.HEARTBEAT else IconAnimStyle.NONE,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isSpeaking) "બંધ" else "સાંભળો",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSpeaking) LightLavenderText else Color(0xFF475569)
                                    )
                                }
                            }
                            if (onDelete != null) {
                                IconButton(
                                    onClick = onDelete,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "મેસેજ ડિલીટ કરો",
                                        tint = if (isUser) Color.White.copy(alpha = 0.7f) else Color(0xFF94A3B8),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

        if (isUser) {
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(LightSkyBg)
                    .border(BorderStroke(1.dp, LightSkyBorder), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = LightSkyText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        }
    }
}
