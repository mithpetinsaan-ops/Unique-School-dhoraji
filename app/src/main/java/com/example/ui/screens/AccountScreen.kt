package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.database.ParentAlertLog
import com.example.data.database.UserAccount
import com.example.data.model.StudyRepository
import com.example.ui.components.AnimatedAppIcon
import com.example.ui.components.AnimatedChevronIcon
import com.example.ui.components.AnimatedCounterText
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.IconAnimStyle
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.bouncyClickable
import com.example.ui.components.pressBounceScale
import com.example.ui.theme.*
import com.example.ui.viewmodel.SarthiViewModel
import com.example.ui.components.CloudSyncCard
import com.example.ui.components.PrivacyPolicyDialog
import com.example.ui.components.RoleModeToggleCard
import com.example.ui.components.ShareAppDialog
import com.example.data.firebase.signOutGoogle
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    viewModel: SarthiViewModel,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    displaySettings: AppDisplaySettings = AppDisplaySettings(),
    onUpdateDisplaySettings: ((AppDisplaySettings) -> Unit)? = null
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()

    val currentUser by viewModel.currentUser.collectAsState()
    val scheduleItems by viewModel.scheduleItems.collectAsState()
    val quizResults by viewModel.quizResults.collectAsState()
    val bookmarkedTopics by viewModel.bookmarkedTopics.collectAsState()
    val doubtMessages by viewModel.doubtMessages.collectAsState()
    val parentSettings by viewModel.parentSettings.collectAsState()
    val parentAlertLogs by viewModel.parentAlertLogs.collectAsState()
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showShareAppDialog by remember { mutableStateOf(false) }

    // Form editing states for Student profile
    var editName by remember { mutableStateOf("") }
    var editMedium by remember { mutableStateOf("ગુજરાતી માધ્યમ") }
    var editStandard by remember { mutableStateOf("ધોરણ ૧૦") }
    var editAvatarSeed by remember { mutableStateOf(1) }
    var isEditing by remember { mutableStateOf(false) }

    // Form editing states for Parent Monitoring
    var parentPhoneInput by remember { mutableStateOf("") }
    var parentNameInput by remember { mutableStateOf("વાલી (મમ્મી / પપ્પા)") }
    var parentPinInput by remember { mutableStateOf("") }
    var enableOpenAlert by remember { mutableStateOf(true) }
    var enableCloseAlert by remember { mutableStateOf(true) }
    var enableWhatsAppAlert by remember { mutableStateOf(true) }
    var enableMonthlyPdf by remember { mutableStateOf(true) }
    var isParentUnlocked by remember { mutableStateOf(false) }
    var showLogsExpanded by remember { mutableStateOf(false) }

    // Dialog states for Parental Lock
    var showUnlockPinDialog by remember { mutableStateOf(false) }
    var enteredUnlockPin by remember { mutableStateOf("") }
    var unlockPinError by remember { mutableStateOf<String?>(null) }

    var showRemoveParentDialog by remember { mutableStateOf(false) }
    var enteredRemovePin by remember { mutableStateOf("") }
    var removePinError by remember { mutableStateOf<String?>(null) }

    var isSavingParentSettings by remember { mutableStateOf(false) }

    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }
    var showClearLogsDialog by remember { mutableStateOf(false) }

    // Sync student profile from current user
    LaunchedEffect(currentUser) {
        currentUser?.let {
            editName = it.name
            editMedium = it.medium
            editStandard = it.standard
            editAvatarSeed = it.profileIconSeed
        }
    }

    // Sync parent settings from Room
    LaunchedEffect(parentSettings) {
        parentSettings?.let {
            parentPhoneInput = it.parentPhone
            parentNameInput = it.parentName
            parentPinInput = it.parentPin
            enableOpenAlert = it.enableOpenAlert
            enableCloseAlert = it.enableCloseAlert
            enableWhatsAppAlert = it.enableWhatsAppAlert
            enableMonthlyPdf = it.enableMonthlyPdf
            // If no PIN set, allow direct setup; if PIN exists, start locked
            if (it.parentPin.isBlank() || it.parentPhone.isBlank()) {
                isParentUnlocked = true
            }
        } ?: run {
            isParentUnlocked = true
        }
    }

    // Play-compliant notification permission launcher (no background SEND_SMS permission)
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(context, "નોટિફિકેશન બંધ છે. તમે SMS/WhatsApp એપ દ્વારા વાલીને રિપોર્ટ મોકલી શકો છો.", Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "પ્રોફાઇલ અને વાલી સેટિંગ્સ",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    val backInteraction = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = onBack,
                        interactionSource = backInteraction,
                        modifier = Modifier
                            .pressBounceScale(backInteraction)
                            .testTag("account_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "પાછા જાઓ"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        if (currentUser == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val user = currentUser!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // 0. Display Comfort Settings (Dark Mode & Reading Font Size)
                if (onUpdateDisplaySettings != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                            .testTag("account_display_settings_card"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "🌙 થીમ અને વાંચન સુવિધા (Display Comfort)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "ડાર્ક મોડ (Dark Mode)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (displaySettings.darkModeEnabled) "રાત્રે વાંચવા માટે આરામદાયક ડાર્ક થીમ ચાલુ છે" else "હળવી ડે-લાઇટ થીમ ચાલુ છે",
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = displaySettings.darkModeEnabled,
                                    onCheckedChange = { enabled ->
                                        onUpdateDisplaySettings(displaySettings.copy(darkModeEnabled = enabled))
                                    },
                                    modifier = Modifier.testTag("account_dark_mode_switch")
                                )
                            }
                            Text(
                                text = "અક્ષરનું કદ (Reading Font Size)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(DisplayPreferences.availableFontScales) { (scale, label) ->
                                    FilterChip(
                                        selected = kotlin.math.abs(displaySettings.fontScale - scale) < 0.02f,
                                        onClick = {
                                            onUpdateDisplaySettings(displaySettings.copy(fontScale = scale))
                                        },
                                        label = { Text(label, fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("account_font_scale_${(scale * 100).toInt()}")
                                    )
                                }
                            }
                        }
                    }
                }

                // 0.25 Student vs Parent Role Mode Toggle
                if (onUpdateDisplaySettings != null) {
                    RoleModeToggleCard(
                        isParentMode = displaySettings.isParentMode,
                        onSelectParentMode = { parentMode ->
                            onUpdateDisplaySettings(displaySettings.copy(isParentMode = parentMode))
                        },
                        modifier = Modifier.padding(bottom = 14.dp)
                    )
                }

                // 0.5 Firebase Cloud Backup & Sync Card (strictly gated behind Google Sign-In)
                CloudSyncCard(
                    userAccount = user,
                    bookmarks = bookmarkedTopics,
                    quizResults = quizResults,
                    schedules = scheduleItems,
                    doubtMessages = doubtMessages,
                    autoSyncEnabled = displaySettings.autoSyncEnabled,
                    onToggleAutoSync = { enabled ->
                        onUpdateDisplaySettings?.invoke(displaySettings.copy(autoSyncEnabled = enabled))
                    },
                    onRestoreBackup = { bundle, onDone ->
                        viewModel.restoreFromCloud(bundle, context, onDone)
                    },
                    modifier = Modifier.padding(bottom = 14.dp)
                )

                // 1. Student Profile Banner Card
                AnimatedEntrance(index = 0) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(CircleShape)
                                .background(getAvatarBgColor(user.profileIconSeed)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = getAvatarEmoji(user.profileIconSeed),
                                fontSize = 42.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = user.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "${user.standard} • ${user.medium}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Edit / Save Profile Section
                        if (isEditing) {
                            OutlinedTextField(
                                value = editName,
                                onValueChange = { editName = it },
                                label = { Text("વિદ્યાર્થીનું નામ") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("account_edit_name_input")
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "માધ્યમ પસંદ કરો",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("ગુજરાતી માધ્યમ", "English Medium").forEach { med ->
                                    val isSel = editMedium == med
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (isSel) MaterialTheme.colorScheme.primaryContainer
                                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                            )
                                            .border(
                                                width = if (isSel) 1.5.dp else 0.dp,
                                                color = if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable { editMedium = med }
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = med,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "ધોરણ (Standard)",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "ધોરણ બદલવા લોગ આઉટ કરી લોગીન પેજ પરથી પસંદ કરો",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = editStandard,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "પ્રોફાઇલ ચિત્ર",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                (1..4).forEach { seed ->
                                    val isSel = editAvatarSeed == seed
                                    Box(
                                        modifier = Modifier
                                            .size(45.dp)
                                            .clip(CircleShape)
                                            .background(
                                                getAvatarBgColor(seed).copy(alpha = if (isSel) 1.0f else 0.4f)
                                            )
                                            .border(
                                                width = if (isSel) 2.5.dp else 0.dp,
                                                color = if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = CircleShape
                                            )
                                            .bouncyClickable(pressedScale = 0.9f) { editAvatarSeed = seed },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = getAvatarEmoji(seed), fontSize = 20.sp)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(ActionButtonGradient)
                                    .bouncyClickable(pressedScale = 0.96f) {
                                        if (editName.trim().isNotBlank()) {
                                            viewModel.updateProfile(
                                                name = editName.trim(),
                                                medium = editMedium,
                                                standard = editStandard,
                                                profileIconSeed = editAvatarSeed,
                                                onSuccess = {
                                                    isEditing = false
                                                    Toast.makeText(context, "પ્રોફાઇલ સફળતાપૂર્વક સાચવવામાં આવી!", Toast.LENGTH_SHORT).show()
                                                }
                                            )
                                        }
                                    }
                                    .testTag("account_save_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("પ્રોફાઇલ સેવ કરો ✨", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            ProfileRow(icon = Icons.Default.Person, title = "નામ", value = user.name)
                            ProfileRow(icon = Icons.Default.Phone, title = "વિદ્યાર્થી મોબાઇલ", value = "+91 ${user.phoneNumber}")
                            ProfileRow(icon = Icons.Default.Star, title = "ધોરણ", value = user.standard)
                            ProfileRow(icon = Icons.Default.Info, title = "માધ્યમ", value = user.medium)

                            Spacer(modifier = Modifier.height(8.dp))

                            val editProfileInteraction = remember { MutableInteractionSource() }
                            OutlinedButton(
                                onClick = { isEditing = true },
                                interactionSource = editProfileInteraction,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .pressBounceScale(editProfileInteraction)
                                    .testTag("account_edit_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                AnimatedAppIcon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    animStyle = IconAnimStyle.WIGGLE,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("વિદ્યાર્થી પ્રોફાઇલમાં સુધારો કરો")
                            }
                        }
                    }
                }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 2. PARENT MONITORING & REAL-TIME ALERTS (MUMMY-PAPA SAFETY CONTROLS)
                AnimatedEntrance(index = 1) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.5.dp, Color(0xFF6366F1).copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFEEF2FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedAppIcon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = Color(0xFF4F46E5),
                                    animStyle = IconAnimStyle.WIGGLE,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = "વાલી સુરક્ષા & મોનિટરિંગ સેટિંગ્સ",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E1B4B)
                                )
                                Text(
                                    text = "મમ્મી-પપ્પા માટે રિયલ-ટાઇમ SMS અને રિપોર્ટ",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Gujarati Explanation Note
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF8FAFC))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = Color(0xFF4F46E5),
                                    modifier = Modifier
                                        .size(18.dp)
                                        .padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "આ સુવિધાથી બાળક જ્યારે એપ ખોલશે {open app} અને બંધ કરશે {close app}, ત્યારે વાલીના ફોન પર શું શું અભ્યાસ કર્યો તેનો ગુજરાતી મેસેજ આપમેળે જશે.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF334155),
                                    lineHeight = 18.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Status banner
                        if (parentSettings != null && parentSettings!!.parentPhone.isNotBlank()) {
                            val isLocked = parentSettings!!.parentPin.isNotBlank() && !isParentUnlocked
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isLocked) Color(0xFFFEF3C7) else Color(0xFFDCFCE7),
                                border = BorderStroke(1.dp, if (isLocked) Color(0xFFFCD34D) else Color(0xFF86EFAC)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            PulsingLiveDot(
                                                color = if (isLocked) Color(0xFFD97706) else Color(0xFF16A34A),
                                                size = 6.dp
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            AnimatedAppIcon(
                                                imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = if (isLocked) Color(0xFFB45309) else Color(0xFF15803D),
                                                animStyle = if (isLocked) IconAnimStyle.WIGGLE else IconAnimStyle.HEARTBEAT,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (isLocked) "વાલી સુરક્ષા લૉક સક્રિય છે 🔒" else "સક્રિય વાલી નંબર: +91 ${parentSettings!!.parentPhone} ✅",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isLocked) Color(0xFF92400E) else Color(0xFF15803D)
                                                )
                                            )
                                        }

                                        if (isLocked) {
                                            FilledTonalButton(
                                                onClick = {
                                                    enteredUnlockPin = ""
                                                    unlockPinError = null
                                                    showUnlockPinDialog = true
                                                },
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.height(34.dp)
                                            ) {
                                                Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("લૉક ખોલો", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        } else if (parentSettings!!.parentPin.isNotBlank()) {
                                            TextButton(
                                                onClick = { isParentUnlocked = false },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                                modifier = Modifier.height(30.dp)
                                            ) {
                                                Text("ફરી લૉક કરો 🔒", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4F46E5))
                                            }
                                        }
                                    }

                                    if (isLocked) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "સુરક્ષા નંબર: +91 ${parentSettings!!.parentPhone.take(3)}****${parentSettings!!.parentPhone.takeLast(3)} (વિદ્યાર્થી આ નંબર હટાવી શકશે નહીં)",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFF78350F)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        val isFormLocked = parentSettings != null && parentSettings!!.parentPin.isNotBlank() && !isParentUnlocked

                        if (isFormLocked) {
                            // Locked state details
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "વાલી મોનિટરિંગ સેટિંગ્સ લૉક છે 🛡️",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color(0xFF1E293B)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "બાળક વાલીનો ફોન નંબર હટાવી કે સેટિંગ્સ બંધ ન કરી શકે તે માટે ૪ અંકનો PIN સેટ કરેલ છે. ફેરફાર કરવા માટે 'લૉક ખોલો' બટન દબાવો.",
                                        fontSize = 12.sp,
                                        color = Color(0xFF475569),
                                        lineHeight = 17.sp
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Button(
                                        onClick = {
                                            enteredUnlockPin = ""
                                            unlockPinError = null
                                            showUnlockPinDialog = true
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                                        modifier = Modifier.fillMaxWidth().height(44.dp)
                                    ) {
                                        Icon(Icons.Default.LockOpen, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("વાલી PIN દાખલ કરી લૉક ખોલો", fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                            }
                        } else {
                            // Unlocked or Initial Configuration Form
                            // Parent Mobile Number Input
                            Text(
                                text = "વાલીનો મોબાઈલ નંબર (મમ્મી / પપ્પા)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            OutlinedTextField(
                                value = parentPhoneInput,
                                onValueChange = { input ->
                                    val digits = input.filter { it.isDigit() }
                                    val extracted = when {
                                        digits.startsWith("91") && digits.length > 10 -> digits.substring(2).take(10)
                                        digits.startsWith("0") && digits.length > 10 -> digits.substring(1).take(10)
                                        else -> digits.take(10)
                                    }
                                    parentPhoneInput = extracted
                                },
                                placeholder = { Text("૧૦ આંકડાનો મોબાઈલ નંબર દાખલ કરો") },
                                leadingIcon = {
                                    Text(
                                        "+91 ",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(start = 12.dp)
                                    )
                                },
                                trailingIcon = {
                                    if (parentPhoneInput.length == 10) {
                                        AnimatedAppIcon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "વેલિડ",
                                            tint = Color(0xFF16A34A),
                                            animStyle = IconAnimStyle.HEARTBEAT
                                        )
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("parent_phone_input")
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // 4-Digit Parent Lock PIN
                            Text(
                                text = "વાલી સુરક્ષા લૉક PIN (૪ અંકનો સિક્રેટ પિન)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "આ પિન સેટ કરવાથી બાળક વાલીનો નંબર હટાવી શકશે નહીં",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            OutlinedTextField(
                                value = parentPinInput,
                                onValueChange = { input ->
                                    val digits = input.filter { it.isDigit() }.take(4)
                                    parentPinInput = digits
                                },
                                placeholder = { Text("૪ અંકનો PIN (દા.ત. 1234)") },
                                leadingIcon = {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF4F46E5))
                                },
                                trailingIcon = {
                                    if (parentPinInput.length == 4) {
                                        AnimatedAppIcon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "વેલિડ PIN",
                                            tint = Color(0xFF16A34A),
                                            animStyle = IconAnimStyle.HEARTBEAT
                                        )
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("parent_pin_input")
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Switch 0: Auto WhatsApp Dispatch
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        AnimatedAppIcon(
                                            imageVector = Icons.Default.Phone,
                                            contentDescription = null,
                                            tint = Color(0xFF25D366),
                                            animStyle = IconAnimStyle.WIGGLE,
                                            active = enableWhatsAppAlert,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "WhatsApp ઓટો મેસેજ {open / close app}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = "એપ ઓપન અને ક્લોઝ થતાં વાલીના વોટ્સએપ પર આપમેળે મેસેજ જશે",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = enableWhatsAppAlert,
                                    onCheckedChange = { enableWhatsAppAlert = it },
                                    modifier = Modifier.testTag("parent_whatsapp_alert_switch")
                                )
                            }

                            Divider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                            // Switch 1: {open app} notification
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "એપ ઓપન એલર્ટ {open app}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "બાળક એપ ખોલે ત્યારે તાત્કાલિક મેસેજ મોકલો",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = enableOpenAlert,
                                    onCheckedChange = { enableOpenAlert = it },
                                    modifier = Modifier.testTag("parent_open_alert_switch")
                                )
                            }

                            Divider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                            // Switch 2: {close app} notification with Gujarati summary
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "એપ ક્લોઝ & અભ્યાસ સારાંશ {close app}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "બાળકે શું વાંચ્યું, કેટલી ટેસ્ટ આપી તેનો ગુજરાતી સારાંશ મોકલો",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = enableCloseAlert,
                                    onCheckedChange = { enableCloseAlert = it },
                                    modifier = Modifier.testTag("parent_close_alert_switch")
                                )
                            }

                            Divider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                            // Switch 3: Monthly PDF report
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "માસિક પ્રગતિ રિપોર્ટ (Monthly PDF)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "દર મહિનાના અંતે વિદ્યાર્થીનો સત્તાવાર PDF રિપોર્ટ મોકલો",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = enableMonthlyPdf,
                                    onCheckedChange = { enableMonthlyPdf = it },
                                    modifier = Modifier.testTag("parent_pdf_report_switch")
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // Save and Lock Button
                            val saveParentInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    val digits = parentPhoneInput.filter { it.isDigit() }
                                    val cleanNumber = when {
                                        digits.startsWith("91") && digits.length > 10 -> digits.substring(2).take(10)
                                        digits.startsWith("0") && digits.length > 10 -> digits.substring(1).take(10)
                                        digits.length >= 10 -> digits.takeLast(10)
                                        else -> digits
                                    }

                                    if (cleanNumber.length != 10) {
                                        Toast.makeText(context, "કૃપા કરીને ૧૦ આંકડાનો સાચો મોબાઈલ નંબર દાખલ કરો! (દા.ત. 9876543210)", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }

                                    // Request POST_NOTIFICATIONS only on Android 13+ (Play-compliant: no SEND_SMS)
                                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }

                                    // Save parent settings directly
                                    isSavingParentSettings = true
                                    viewModel.saveParentSettings(
                                        context = context,
                                        parentPhone = cleanNumber,
                                        parentName = parentNameInput,
                                        parentPin = parentPinInput,
                                        isParentLockActive = parentPinInput.isNotBlank(),
                                        enableOpen = enableOpenAlert,
                                        enableClose = enableCloseAlert,
                                        enableWhatsAppAlert = enableWhatsAppAlert,
                                        enableMonthlyPdf = enableMonthlyPdf,
                                        onSuccess = { smsSent ->
                                            isSavingParentSettings = false
                                            isParentUnlocked = false
                                            val lockMsg = if (parentPinInput.isNotBlank()) " અને ૪ અંકનો સુરક્ષા PIN લૉક સક્રિય થયો 🔒" else ""
                                            Toast.makeText(context, "વાલી નંબર (+91 $cleanNumber) સફળતાપૂર્વક સાચવવામાં આવ્યો$lockMsg! ✅", Toast.LENGTH_LONG).show()
                                        }
                                    )
                                },
                                interactionSource = saveParentInteraction,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .pressBounceScale(saveParentInteraction)
                                    .testTag("parent_save_settings_button")
                            ) {
                                if (isSavingParentSettings) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    AnimatedAppIcon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color.White,
                                        animStyle = IconAnimStyle.PULSE,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "વાલી સેટિંગ્સ સેવ કરો ✅",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            // If number is already saved, provide remove button
                            if (parentSettings != null && parentSettings!!.parentPhone.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        enteredRemovePin = ""
                                        removePinError = null
                                        showRemoveParentDialog = true
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier.fillMaxWidth().height(42.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("વાલી નંબર હટાવો (PIN સુરક્ષિત)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Quick communication actions: SMS & WhatsApp & Monthly PDF
                        val waBtnInteraction = remember { MutableInteractionSource() }
                        val smsBtnInteraction = remember { MutableInteractionSource() }
                        val pdfBtnInteraction = remember { MutableInteractionSource() }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Direct WhatsApp Progress Summary button
                            OutlinedButton(
                                onClick = {
                                    if (parentPhoneInput.length < 10) {
                                        Toast.makeText(context, "પહેલા ૧૦ આંકડાનો વાલી નંબર દાખલ કરો!", Toast.LENGTH_SHORT).show()
                                        return@OutlinedButton
                                    }
                                    viewModel.sendParentWhatsAppProgressSummary(context)
                                },
                                interactionSource = waBtnInteraction,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .pressBounceScale(waBtnInteraction)
                                    .testTag("parent_whatsapp_button")
                            ) {
                                AnimatedAppIcon(
                                    imageVector = Icons.Default.Phone,
                                    contentDescription = null,
                                    tint = Color(0xFF25D366),
                                    animStyle = IconAnimStyle.WIGGLE,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("WhatsApp", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }

                            // Test SMS Button
                            OutlinedButton(
                                onClick = {
                                    if (parentPhoneInput.length < 10) {
                                        Toast.makeText(context, "પહેલા ૧૦ આંકડાનો વાલી નંબર દાખલ કરો!", Toast.LENGTH_SHORT).show()
                                        return@OutlinedButton
                                    }
                                    // Play-compliant standard SMS composer intent (no background SEND_SMS)
                                    viewModel.openParentSmsApp(context)
                                },
                                interactionSource = smsBtnInteraction,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .pressBounceScale(smsBtnInteraction)
                                    .testTag("parent_test_sms_button")
                            ) {
                                AnimatedAppIcon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = null,
                                    animStyle = IconAnimStyle.BOUNCE_POP,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("ટેસ્ટ SMS", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }

                            // 1-Month PDF Progress Report Generator
                            Button(
                                onClick = {
                                    viewModel.generateAndShareMonthlyProgressPdf(context)
                                    Toast.makeText(context, "૧ માસિક PDF પ્રગતિ રિપોર્ટ તૈયાર થઈ રહ્યો છે... 📄", Toast.LENGTH_SHORT).show()
                                },
                                interactionSource = pdfBtnInteraction,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(44.dp)
                                    .pressBounceScale(pdfBtnInteraction)
                                    .testTag("parent_generate_pdf_button")
                            ) {
                                AnimatedAppIcon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    tint = Color.White,
                                    animStyle = IconAnimStyle.PULSE,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("PDF રિપોર્ટ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Expandable Alert History Log
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                .bouncyClickable { showLogsExpanded = !showLogsExpanded }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AnimatedAppIcon(
                                    imageVector = Icons.Default.List,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    animStyle = IconAnimStyle.PULSE,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "વાલી એલર્ટ ઇતિહાસ (${parentAlertLogs.size})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            AnimatedChevronIcon(
                                expanded = showLogsExpanded,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        AnimatedVisibility(
                            visible = showLogsExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp)
                            ) {
                                if (parentAlertLogs.isEmpty()) {
                                    Text(
                                        text = "હજી સુધી કોઈ એલર્ટ મોકલાયો નથી. એપ શરૂ કે બંધ થતાં અહીં ઇતિહાસ દેખાશે.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                } else {
                                    val timeFormatter = SimpleDateFormat("dd/MM, hh:mm a", Locale.getDefault())
                                    parentAlertLogs.take(5).forEach { log ->
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = when (log.alertType) {
                                                            "OPEN" -> "🟢 એપ શરૂ થઈ {open app}"
                                                            "CLOSE" -> "🔴 એપ બંધ થઈ {close app}"
                                                            "MONTHLY_PDF" -> "📄 માસિક PDF રિપોર્ટ"
                                                            else -> "🔵 વાલી ટેસ્ટ એલર્ટ"
                                                        },
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    Text(
                                                        text = timeFormatter.format(Date(log.timestamp)),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = log.message,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    TextButton(
                                        onClick = { showClearLogsDialog = true },
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        Text("ઇતિહાસ સાફ કરો (Clear Logs)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 3. Student Stats Cards
                AnimatedEntrance(index = 2) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "અભ્યાસ પ્રગતિ સારાંશ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Quiz attempts card
                            Card(
                                modifier = Modifier.weight(1.0f),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    AnimatedAppIcon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        animStyle = IconAnimStyle.BOUNCE_POP,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    AnimatedCounterText(
                                        targetValue = quizResults.size,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "ટેસ્ટ આપ્યા",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Bookmarks count card
                            Card(
                                modifier = Modifier.weight(1.0f),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    AnimatedAppIcon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = null,
                                        tint = Color.Red,
                                        animStyle = IconAnimStyle.HEARTBEAT,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    AnimatedCounterText(
                                        targetValue = bookmarkedTopics.size,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "બુકમાર્ક",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Time table tasks
                            Card(
                                modifier = Modifier.weight(1.0f),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    AnimatedAppIcon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        animStyle = IconAnimStyle.PULSE,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    AnimatedCounterText(
                                        targetValue = scheduleItems.size,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "ટાઇમટેબલ",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Logout and Delete Account Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(LightAmberBg)
                            .border(1.5.dp, LightAmberBorder, RoundedCornerShape(16.dp))
                            .bouncyClickable(pressedScale = 0.95f) { showLogoutConfirmDialog = true }
                            .testTag("account_logout_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AnimatedAppIcon(
                                imageVector = Icons.Default.ExitToApp,
                                contentDescription = null,
                                tint = LightAmberText,
                                animStyle = IconAnimStyle.BOUNCE_POP
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("લોગઆઉટ", color = LightAmberText, fontWeight = FontWeight.Bold)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(ActionButtonRoseGradient)
                            .bouncyClickable(pressedScale = 0.95f) { showDeleteConfirmDialog = true }
                            .testTag("account_delete_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AnimatedAppIcon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                tint = Color.White,
                                animStyle = IconAnimStyle.WIGGLE
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ખાતું કાઢો", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Play-compliant Share App & Privacy Policy Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showShareAppDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("account_share_app_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("એપ શેર કરો", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { showPrivacyDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("account_privacy_policy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PrivacyTip,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ગોપનીયતા નીતિ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showPrivacyDialog) {
        PrivacyPolicyDialog(onDismiss = { showPrivacyDialog = false })
    }
    if (showShareAppDialog) {
        ShareAppDialog(onDismiss = { showShareAppDialog = false })
    }

    // --- Logout Confirmation Dialog ---
    if (showLogoutConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmDialog = false },
            title = { Text("લોગઆઉટ?") },
            text = { Text("શું તમે ખરેખર સારથી એકાઉન્ટમાંથી બહાર જવા (લોગઆઉટ કરવા) માંગો છો?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirmDialog = false
                        coroutineScope.launch {
                            signOutGoogle(context)
                        }
                        viewModel.logout()
                        onLogout()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_logout")
                ) {
                    Text("હા, લોગઆઉટ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirmDialog = false }) {
                    Text("ના")
                }
            }
        )
    }

    // --- Delete Account Confirmation Dialog ---
    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("ખાતું કાયમી માટે ડિલીટ કરવું?") },
            text = { Text("આ પ્રક્રિયાથી તમારું વિદ્યાર્થી પ્રોફાઇલ, બુકમાર્ક્સ અને ટાઇમટેબલની તમામ વિગતો કાયમ માટે નાશ પામશે. શું તમે ખરેખર ડિલીટ કરવા માંગો છો?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmDialog = false
                        viewModel.deleteAccount()
                        onLogout()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete")
                ) {
                    Text("હા, ડિલીટ કરો")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("ના")
                }
            }
        )
    }

    // --- Clear Logs Confirmation Dialog ---
    if (showClearLogsDialog) {
        AlertDialog(
            onDismissRequest = { showClearLogsDialog = false },
            title = { Text("એલર્ટ ઇતિહાસ સાફ કરવો?") },
            text = { Text("શું તમે વાલીને મોકલેલા તમામ અગાઉના મેસેજનો ઇતિહાસ સાફ કરવા માંગો છો?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearLogsDialog = false
                        viewModel.clearParentAlertLogs()
                        Toast.makeText(context, "ઇતિહાસ સાફ કરવામાં આવ્યો છે.", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("હા, સાફ કરો")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearLogsDialog = false }) {
                    Text("ના")
                }
            }
        )
    }

    // --- Unlock Parent Settings PIN Dialog ---
    if (showUnlockPinDialog) {
        AlertDialog(
            onDismissRequest = { showUnlockPinDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF4F46E5))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("વાલી સુરક્ષા લૉક ખોલો")
                }
            },
            text = {
                Column {
                    Text(
                        text = "વાલી સેટિંગ્સમાં ફેરફાર કરવા માટે તમારો ૪ અંકનો સુરક્ષા PIN દાખલ કરો:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = enteredUnlockPin,
                        onValueChange = {
                            enteredUnlockPin = it.filter { ch -> ch.isDigit() }.take(4)
                            unlockPinError = null
                        },
                        label = { Text("૪ અંકનો PIN") },
                        isError = unlockPinError != null,
                        supportingText = {
                            if (unlockPinError != null) {
                                Text(unlockPinError!!, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("unlock_pin_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val isCorrect = viewModel.verifyParentPin(enteredUnlockPin)
                        if (isCorrect) {
                            isParentUnlocked = true
                            showUnlockPinDialog = false
                            Toast.makeText(context, "વાલી સુરક્ષા લૉક સફળતાપૂર્વક ખૂલી ગયું! 🔓", Toast.LENGTH_SHORT).show()
                        } else {
                            unlockPinError = "ખોટો PIN! કૃપા કરીને સાચો ૪ અંકનો PIN દાખલ કરો."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                    modifier = Modifier.testTag("submit_unlock_pin_button")
                ) {
                    Text("લૉક ખોલો 🔓")
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnlockPinDialog = false }) {
                    Text("રદ કરો")
                }
            }
        )
    }

    // --- Remove Parent Number PIN Protected Dialog ---
    if (showRemoveParentDialog) {
        AlertDialog(
            onDismissRequest = { showRemoveParentDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("વાલી નંબર હટાવવો?")
                }
            },
            text = {
                Column {
                    Text(
                        text = "ચેતવણી: વાલી નંબર હટાવવાથી એપ્લિકેશન ઓપન/ક્લોઝ એલર્ટ્સ અને WhatsApp મેસેજ બંધ થઈ જશે.\n\nબાળક આ નંબર જાતે ન હટાવી શકે તે માટે વાલીનો ૪ અંકનો સુરક્ષા PIN દાખલ કરો:",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF334155)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = enteredRemovePin,
                        onValueChange = {
                            enteredRemovePin = it.filter { ch -> ch.isDigit() }.take(4)
                            removePinError = null
                        },
                        label = { Text("૪ અંકનો વાલી PIN") },
                        isError = removePinError != null,
                        supportingText = {
                            if (removePinError != null) {
                                Text(removePinError!!, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("remove_pin_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.removeParentNumber(enteredRemovePin) { success, msg ->
                            if (success) {
                                showRemoveParentDialog = false
                                parentPhoneInput = ""
                                parentPinInput = ""
                                isParentUnlocked = true
                                Toast.makeText(context, "વાલી નંબર સુરક્ષિત રીતે હટાવી દેવામાં આવ્યો છે.", Toast.LENGTH_LONG).show()
                            } else {
                                removePinError = msg
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_remove_parent_button")
                ) {
                    Text("નંબર હટાવો")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveParentDialog = false }) {
                    Text("ના, રહેવા દો")
                }
            }
        )
    }
}

@Composable
fun ProfileRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
