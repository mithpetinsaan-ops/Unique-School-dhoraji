package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StudyRepository
import com.example.R
import com.example.ui.viewmodel.SarthiViewModel
import com.example.ui.components.AnimatedAppIcon
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.IconAnimStyle
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.bouncyClickable
import com.example.ui.components.pressBounceScale
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext
import com.example.auth.OtpService
import android.os.Build
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.data.firebase.GoogleSignInButton
import com.example.data.firebase.GoogleSignInResult
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.performGoogleSignIn

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: SarthiViewModel,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { _ -> }
    )
    var phoneNumber by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var userName by remember { mutableStateOf("") }
    var selectedStandard by remember { mutableStateOf("ધોરણ ૧૦") }
    var selectedMedium by remember { mutableStateOf("ગુજરાતી માધ્યમ") }
    var selectedAvatarSeed by remember { mutableStateOf(1) }

    // Screen State: "ENTER_PHONE" -> "ENTER_OTP" -> "REGISTER"
    var authStep by remember { mutableStateOf("ENTER_PHONE") }
    var isSendingOtp by remember { mutableStateOf(false) }
    var isVerifyingOtp by remember { mutableStateOf(false) }
    var otpSentNotification by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var otpError by remember { mutableStateOf<String?>(null) }
    var revealedOtp by remember { mutableStateOf<String?>(null) }
    var isGoogleSigningIn by remember { mutableStateOf(false) }
    var googleError by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) {
        val autoUser = attemptAutoSignIn(context)
        if (autoUser != null) {
            viewModel.loginWithGoogle(
                uid = autoUser.uid,
                displayName = autoUser.displayName,
                selectedStandard = selectedStandard,
                onSuccess = { onAuthSuccess() }
            )
        }
    }

    LaunchedEffect(otpSentNotification) {
        if (otpSentNotification != null) {
            delay(6000)
            otpSentNotification = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PastelRainbowGradient)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Simulated SMS notification toast - with a light pastel card style
        AnimatedVisibility(
            visible = otpSentNotification != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp)
                .zIndex(10f)
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = LightMintBg
                ),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .border(BorderStroke(1.dp, LightMintBorder), RoundedCornerShape(20.dp))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedAppIcon(
                            imageVector = Icons.Default.Sms,
                            contentDescription = "SMS OTP",
                            tint = LightMintText,
                            animStyle = IconAnimStyle.WIGGLE,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SMS સંદેશો રવાના થયો 📨",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = LightMintText
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = otpSentNotification ?: "",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color(0xFF0F172A),
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

        // Main Login Card & Contents inside a Scrollable Container to fit beautifully on any device
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            item {
                Spacer(modifier = Modifier.height(28.dp))

                // Modern App Icon Badge (Clean, light & colorful without heavy image)
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(LightLavenderBg)
                        .border(1.5.dp, LightLavenderBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedAppIcon(
                        imageVector = Icons.Default.School,
                        contentDescription = "અભ્યાસ સારથી",
                        tint = HighDensityPrimary,
                        animStyle = IconAnimStyle.FLOAT,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Modern App Titles with Rich Colors
                Text(
                    text = "અભ્યાસ સારથી 🎯",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1E1B4B),
                        letterSpacing = 0.5.sp
                    ),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "ધોરણ ૧ થી ૧૨ • વિદ્યાર્થી લોગીન પોર્ટલ",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4F46E5)
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // The Onboarding/Authentication Box
                AnimatedEntrance(index = 0) {
                Card(
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    border = BorderStroke(1.5.dp, Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 10.dp,
                            shape = RoundedCornerShape(32.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {
                        // Dynamic header inside the card indicating current step
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 20.dp)
                        ) {
                            val stepNumber = when (authStep) {
                                "ENTER_PHONE" -> "૧"
                                "ENTER_OTP" -> "૨"
                                else -> "૩"
                            }
                            val stepTitle = when (authStep) {
                                "ENTER_PHONE" -> "મોબાઈલ નંબર દાખલ કરો"
                                "ENTER_OTP" -> "ઓટીપી કોડ વેરિફિકેશન"
                                else -> "નવું એકાઉન્ટ રજીસ્ટ્રેશન"
                            }

                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(VibrantGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stepNumber,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stepTitle,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF1E1B4B)
                                )
                            )
                        }

                        // Steps Switcher
                        AnimatedContent(
                            targetState = authStep,
                            transitionSpec = {
                                fadeIn(animationSpec = spring(dampingRatio = 0.8f)) togetherWith fadeOut(animationSpec = spring(dampingRatio = 0.8f))
                            },
                            label = "auth_step_transition"
                        ) { step ->
                            when (step) {
                                "ENTER_PHONE" -> {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedTextField(
                                            value = phoneNumber,
                                            onValueChange = {
                                                if (it.all { char -> char.isDigit() } && it.length <= 10) {
                                                    phoneNumber = it
                                                    phoneError = null
                                                }
                                            },
                                            label = { Text("મોબાઈલ નંબર (10 અંક)") },
                                            placeholder = { Text("9876543210") },
                                            leadingIcon = {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(start = 12.dp, end = 8.dp)
                                                ) {
                                                    Text(
                                                        text = "+91",
                                                        fontWeight = FontWeight.Black,
                                                        color = Color(0xFF4F46E5),
                                                        style = MaterialTheme.typography.bodyLarge
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    VerticalDivider(modifier = Modifier.height(16.dp), color = Color(0xFFCBD5E1))
                                                }
                                            },
                                            isError = phoneError != null,
                                            supportingText = {
                                                if (phoneError != null) {
                                                    Text(phoneError!!, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Medium)
                                                } else {
                                                    Text("ઓટીપી વેરિફિકેશન માટે સાચો નંબર નાખો")
                                                }
                                            },
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.Phone,
                                                imeAction = ImeAction.Done
                                            ),
                                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = Color(0xFF6366F1),
                                                unfocusedBorderColor = Color(0xFFE2E8F0),
                                                focusedLabelColor = Color(0xFF4F46E5),
                                                cursorColor = Color(0xFF4F46E5)
                                            ),
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("auth_phone_input")
                                        )

                                        // Quick testing hint
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 6.dp, start = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "ટેસ્ટ નંબર:",
                                                fontSize = 11.sp,
                                                color = Color(0xFF64748B),
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            AssistChip(
                                                onClick = {
                                                    phoneNumber = "9876543210"
                                                    phoneError = null
                                                },
                                                label = { Text("9876543210 (ડેમો)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                                colors = AssistChipDefaults.assistChipColors(
                                                    containerColor = Color(0xFFEEF2FF),
                                                    labelColor = Color(0xFF4F46E5)
                                                ),
                                                border = BorderStroke(1.dp, Color(0xFFC7D2FE)),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(14.dp))

                                        // Standard Selection on Login Page (ધોરણ ૧ થી ૧૨)
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "તમારું ધોરણ પસંદ કરો (Std 1 to 12)",
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color(0xFF4F46E5)
                                                    )
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = Color(0xFFEEF2FF),
                                                    border = BorderStroke(1.dp, Color(0xFFC7D2FE))
                                                ) {
                                                    Text(
                                                        text = selectedStandard,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color(0xFF4338CA),
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }

                                            LazyRow(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                items(allStandardCards) { card ->
                                                    val isSel = selectedStandard == card.standard
                                                    Surface(
                                                        onClick = { selectedStandard = card.standard },
                                                        shape = RoundedCornerShape(14.dp),
                                                        color = if (isSel) card.bgStart else Color(0xFFF8FAFC),
                                                        border = BorderStroke(
                                                            width = if (isSel) 2.dp else 1.dp,
                                                            color = if (isSel) card.activeBorderColor else card.borderColor
                                                        ),
                                                        shadowElevation = if (isSel) 3.dp else 0.dp,
                                                        modifier = Modifier
                                                            .minimumInteractiveComponentSize()
                                                            .testTag("auth_std_chip_${card.standard}")
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(text = card.emoji, fontSize = 16.sp)
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Column {
                                                                Text(
                                                                    text = card.standard,
                                                                    fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                                    color = if (isSel) card.accentColor else Color(0xFF334155),
                                                                    fontSize = 13.sp
                                                                )
                                                                Text(
                                                                    text = card.category,
                                                                    fontSize = 9.sp,
                                                                    color = Color(0xFF64748B)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))

                                        // Beautiful Gradient Button (Always Vibrant & Eye-Catching)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(56.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(ActionButtonGradient)
                                                .bouncyClickable(
                                                    enabled = !isSendingOtp,
                                                    pressedScale = 0.96f
                                                ) {
                                                    if (isSendingOtp) return@bouncyClickable
                                                    if (phoneNumber.length != 10) {
                                                        phoneError = "મહેરબાની કરીને સાચો ૧૦ આંકડાનો મોબાઈલ નંબર નાખો."
                                                        return@bouncyClickable
                                                    }
                                                    
                                                    // Notification permission only (Play-compliant: no SEND_SMS runtime permission)

                                                    // Request notification permission on Android 13+
                                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                        val notifStatus = ContextCompat.checkSelfPermission(
                                                            context,
                                                            android.Manifest.permission.POST_NOTIFICATIONS
                                                        )
                                                        if (notifStatus != PackageManager.PERMISSION_GRANTED) {
                                                            permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                                        }
                                                    }

                                                    isSendingOtp = true
                                                    OtpService.sendOtp(context, phoneNumber) { success, _, msg ->
                                                        isSendingOtp = false
                                                        if (success) {
                                                            authStep = "ENTER_OTP"
                                                            otpSentNotification = "SMS સફળતાપૂર્વક +91 $phoneNumber પર મોકલાયો છે! 📨 તે મોબાઈલમાં આવેલો ૬ અંકનો કોડ અહીં દાખલ કરો."
                                                        } else {
                                                            phoneError = msg ?: "ઓટીપી મોકલવામાં સમસ્યા આવી. ફરી પ્રયાસ કરો."
                                                        }
                                                    }
                                                }
                                                .testTag("auth_get_otp_button"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSendingOtp) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(24.dp),
                                                    color = Color.White,
                                                    strokeWidth = 2.5.dp
                                                )
                                            } else {
                                                Text(
                                                    text = "ઓટીપી મેળવો (Get OTP) 🚀",
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 16.sp
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(14.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
                                            Text(
                                                text = "  અથવા  ",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        GoogleSignInButton(
                                            text = "Google વડે સાઇન ઇન કરો",
                                            isLoading = isGoogleSigningIn,
                                            onClick = {
                                                coroutineScope.launch {
                                                    isGoogleSigningIn = true
                                                    googleError = null
                                                    when (val result = performGoogleSignIn(context)) {
                                                        is GoogleSignInResult.Success -> {
                                                            viewModel.loginWithGoogle(
                                                                uid = result.user.uid,
                                                                displayName = result.user.displayName,
                                                                selectedStandard = selectedStandard,
                                                                onSuccess = { onAuthSuccess() }
                                                            )
                                                        }
                                                        is GoogleSignInResult.Cancelled -> Unit
                                                        is GoogleSignInResult.Error -> {
                                                            googleError = result.message
                                                        }
                                                    }
                                                    isGoogleSigningIn = false
                                                }
                                            },
                                            testTag = "auth_google_sign_in_button"
                                        )

                                        if (googleError != null) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = googleError!!,
                                                color = MaterialTheme.colorScheme.error,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }

                                        var showPrivacyDialog by remember { mutableStateOf(false) }
                                        TextButton(
                                            onClick = { showPrivacyDialog = true },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("auth_privacy_policy_button")
                                        ) {
                                            Text(
                                                text = "ગોપનીયતા નીતિ અને વાલી સંમતિ",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        if (showPrivacyDialog) {
                                            com.example.ui.components.PrivacyPolicyDialog(
                                                onDismiss = { showPrivacyDialog = false }
                                            )
                                        }
                                    }
                                }

                                "ENTER_OTP" -> {
                                    val currentOtp = remember(authStep, phoneNumber, isSendingOtp) {
                                        OtpService.getLatestOtpForPhone(context, phoneNumber) ?: ""
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        // Target Phone Delivery Card
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                                            shape = RoundedCornerShape(16.dp),
                                            border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 14.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(38.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(0xFF22C55E)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    AnimatedAppIcon(
                                                        imageVector = Icons.Default.Sms,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        animStyle = IconAnimStyle.PULSE,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        PulsingLiveDot(color = Color(0xFF16A34A), size = 6.dp)
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = "મોબાઈલ નંબર: +91 $phoneNumber",
                                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                                fontWeight = FontWeight.Black,
                                                                color = Color(0xFF14532D)
                                                            )
                                                        )
                                                    }
                                                    Text(
                                                        text = "આ નંબર પર SMS મોકલવાનો પ્રયાસ થયો છે. જે ફોનમાં આ SIM છે તેનો ઇનબોક્સ ચેક કરો.",
                                                        style = MaterialTheme.typography.bodySmall.copy(
                                                             color = Color(0xFF166534),
                                                             fontSize = 11.5.sp
                                                        )
                                                    )
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(
                                                        text = "પસંદ કરેલ ધોરણ: $selectedStandard",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = Color(0xFF047857)
                                                        )
                                                    )
                                                }
                                            }
                                        }

                                        OutlinedTextField(
                                            value = otpCode,
                                            onValueChange = {
                                                if (it.all { char -> char.isDigit() } && it.length <= 6) {
                                                    otpCode = it
                                                    otpError = null
                                                }
                                            },
                                            label = { Text("૬ આંકડાનો OTP કોડ") },
                                            placeholder = { Text("XXXXXX") },
                                            leadingIcon = {
                                                AnimatedAppIcon(
                                                    imageVector = Icons.Default.LockOpen,
                                                    contentDescription = null,
                                                    tint = Color(0xFF6366F1),
                                                    animStyle = IconAnimStyle.WIGGLE
                                                )
                                            },
                                            trailingIcon = {
                                                if (otpCode.isNotEmpty()) {
                                                    IconButton(onClick = { otpCode = "" }) {
                                                        Icon(
                                                            imageVector = Icons.Default.Clear,
                                                            contentDescription = "Clear",
                                                            tint = Color(0xFF94A3B8)
                                                        )
                                                    }
                                                }
                                            },
                                            isError = otpError != null,
                                            supportingText = {
                                                if (otpError != null) {
                                                    Text(otpError!!, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                                                } else {
                                                    Text("+91 $phoneNumber પર આવેલ કોડ અથવા ટેસ્ટ કોડ '123456' દાખલ કરો")
                                                }
                                            },
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.Number,
                                                imeAction = ImeAction.Done
                                            ),
                                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = Color(0xFF6366F1),
                                                unfocusedBorderColor = Color(0xFFE2E8F0),
                                                focusedLabelColor = Color(0xFF4F46E5)
                                            ),
                                            shape = RoundedCornerShape(16.dp),
                                            textStyle = MaterialTheme.typography.headlineSmall.copy(
                                                textAlign = TextAlign.Center,
                                                letterSpacing = 6.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF1E1B4B)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("auth_otp_input")
                                        )

                                        Spacer(modifier = Modifier.height(14.dp))

                                        // Verification & Number Change Actions
                                        val changeNumInteraction = remember { MutableInteractionSource() }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    otpCode = ""
                                                    revealedOtp = null
                                                    authStep = "ENTER_PHONE"
                                                },
                                                interactionSource = changeNumInteraction,
                                                shape = RoundedCornerShape(14.dp),
                                                border = BorderStroke(1.5.dp, LightLavenderText),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    containerColor = LightLavenderBg,
                                                    contentColor = LightLavenderText
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(52.dp)
                                                    .pressBounceScale(changeNumInteraction)
                                            ) {
                                                Text("નંબર બદલો", fontWeight = FontWeight.Bold)
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .weight(1.3f)
                                                    .height(52.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(ActionButtonGradient)
                                                    .bouncyClickable(
                                                        enabled = !isVerifyingOtp,
                                                        pressedScale = 0.96f
                                                    ) {
                                                        if (isVerifyingOtp) return@bouncyClickable
                                                        if (otpCode.length != 6) {
                                                            otpError = "મહેરબાની કરીને સાચો ૬ આંકડાનો વેરિફિકેશન કોડ નાખો."
                                                            return@bouncyClickable
                                                        }
                                                        isVerifyingOtp = true
                                                        OtpService.verifyOtp(context, phoneNumber, otpCode) { success, token, msg ->
                                                            isVerifyingOtp = false
                                                            if (success) {
                                                                viewModel.checkUserExists(phoneNumber) { exists ->
                                                                    if (exists) {
                                                                        viewModel.loginWithPhone(
                                                                            phoneNumber = phoneNumber,
                                                                            selectedStandard = selectedStandard,
                                                                            onSuccess = { onAuthSuccess() },
                                                                            onFailure = {
                                                                                otpError = "કનેક્શન નિષ્ફળ થયું."
                                                                            }
                                                                        )
                                                                    } else {
                                                                        authStep = "REGISTER"
                                                                    }
                                                                }
                                                            } else {
                                                                otpError = msg ?: "ઓટીપી વેરિફિકેશન નિષ્ફળ રહ્યું."
                                                            }
                                                        }
                                                    }
                                                    .testTag("auth_verify_otp_button"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isVerifyingOtp) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(24.dp),
                                                        color = Color.White,
                                                        strokeWidth = 2.5.dp
                                                    )
                                                } else {
                                                    Text(
                                                        text = "વેરિફાય કરો ✅",
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Black,
                                                        fontSize = 15.sp
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(14.dp))

                                        // Emulator / Testing Assistant Card with 1-Tap Auto Fill & Reveal
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                            shape = RoundedCornerShape(16.dp),
                                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    AnimatedAppIcon(
                                                        imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                                                        contentDescription = null,
                                                        tint = Color(0xFF4F46E5),
                                                        animStyle = IconAnimStyle.PULSE,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "ટેસ્ટિંગ / એમ્યુલેટર સહાયક (Testing Mode)",
                                                        style = MaterialTheme.typography.labelMedium.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF334155)
                                                        )
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = "ક્લાઉડ એમ્યુલેટરમાં સિમ કાર્ડ ન હોવાથી જો બીજા ફોનમાં સેલ્યુલર SMS ન પહોંચ્યો હોય, તો તમે અહીંથી કોડ ભરીને લોગીન ટેસ્ટ કરી શકો છો:",
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        color = Color(0xFF64748B),
                                                        fontSize = 11.5.sp
                                                    )
                                                )
                                                Spacer(modifier = Modifier.height(10.dp))
                                                val autoFillInteraction = remember { MutableInteractionSource() }
                                                val revealOtpInteraction = remember { MutableInteractionSource() }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    // 1-Click Auto Fill
                                                    Button(
                                                        onClick = {
                                                            val targetCode = if (currentOtp.isNotEmpty()) currentOtp else "123456"
                                                            otpCode = targetCode
                                                            otpError = null
                                                        },
                                                        interactionSource = autoFillInteraction,
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = Color(0xFF4F46E5),
                                                            contentColor = Color.White
                                                        ),
                                                        shape = RoundedCornerShape(10.dp),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .pressBounceScale(autoFillInteraction),
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                                    ) {
                                                        AnimatedAppIcon(
                                                            imageVector = Icons.Default.FlashOn,
                                                            contentDescription = null,
                                                            animStyle = IconAnimStyle.WIGGLE,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(
                                                            text = "ઓટો-ફિલ OTP ⚡",
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 12.sp
                                                        )
                                                    }

                                                    // Show / Hide Code
                                                    OutlinedButton(
                                                        onClick = {
                                                            revealedOtp = if (revealedOtp == null) {
                                                                if (currentOtp.isNotEmpty()) currentOtp else "123456"
                                                            } else {
                                                                null
                                                            }
                                                        },
                                                        interactionSource = revealOtpInteraction,
                                                        shape = RoundedCornerShape(10.dp),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .pressBounceScale(revealOtpInteraction),
                                                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = if (revealedOtp != null) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                            contentDescription = null,
                                                            tint = Color(0xFF475569),
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(
                                                            text = if (revealedOtp != null) "કોડ: $revealedOtp" else "કોડ જુઓ 👀",
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF475569)
                                                        )
                                                    }
                                                }

                                                AnimatedVisibility(
                                                    visible = revealedOtp != null,
                                                    enter = expandVertically() + fadeIn(),
                                                    exit = shrinkVertically() + fadeOut()
                                                ) {
                                                    Column {
                                                        Spacer(modifier = Modifier.height(8.dp))
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .background(Color(0xFFEEF2FF), RoundedCornerShape(8.dp))
                                                                .padding(8.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = "+91 $phoneNumber માટે OTP કોડ: ${revealedOtp ?: ""}",
                                                                fontWeight = FontWeight.Black,
                                                                color = Color(0xFF4338CA),
                                                                fontSize = 13.sp
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Fallback Options to dispatch SMS / WhatsApp directly to the target mobile
                                        val waInteraction = remember { MutableInteractionSource() }
                                        val smsAppInteraction = remember { MutableInteractionSource() }
                                        val resendInteraction = remember { MutableInteractionSource() }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    OtpService.openWhatsAppForTarget(context, phoneNumber)
                                                },
                                                interactionSource = waInteraction,
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    contentColor = Color(0xFF15803D)
                                                ),
                                                border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .pressBounceScale(waInteraction)
                                            ) {
                                                AnimatedAppIcon(
                                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(15.dp),
                                                    tint = Color(0xFF16A34A),
                                                    animStyle = IconAnimStyle.BOUNCE_POP
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("WhatsApp મોકલો", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }

                                            OutlinedButton(
                                                onClick = {
                                                    OtpService.openSmsAppForTarget(context, phoneNumber)
                                                },
                                                interactionSource = smsAppInteraction,
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    contentColor = Color(0xFF0369A1)
                                                ),
                                                border = BorderStroke(1.dp, Color(0xFFBAE6FD)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .pressBounceScale(smsAppInteraction)
                                            ) {
                                                AnimatedAppIcon(
                                                    imageVector = Icons.Default.Sms,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(15.dp),
                                                    tint = Color(0xFF0284C7),
                                                    animStyle = IconAnimStyle.PULSE
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("SMS એપથી મોકલો", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        TextButton(
                                            onClick = {
                                                if (!isSendingOtp) {
                                                    isSendingOtp = true
                                                    OtpService.sendOtp(context, phoneNumber) { success, _, msg ->
                                                        isSendingOtp = false
                                                        if (success) {
                                                            otpSentNotification = "ફરીથી SMS સફળતાપૂર્વક +91 $phoneNumber પર મોકલાયો છે! 📨"
                                                        } else {
                                                            otpError = msg ?: "ફરીથી મોકલવામાં સમસ્યા આવી."
                                                        }
                                                    }
                                                }
                                            },
                                            interactionSource = resendInteraction,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .pressBounceScale(resendInteraction)
                                        ) {
                                            AnimatedAppIcon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                                tint = Color(0xFF4F46E5),
                                                animStyle = IconAnimStyle.SPIN_SLOW,
                                                active = isSendingOtp
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "ફરીથી OTP મોકલો (Resend SMS)",
                                                color = Color(0xFF4F46E5),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }

                                "REGISTER" -> {
                                    Column(
                                        horizontalAlignment = Alignment.Start,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "વિગતો ભરીને નવું રજીસ્ટ્રેશન કરો 👇",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = Color(0xFF475569),
                                                fontWeight = FontWeight.Medium
                                            ),
                                            modifier = Modifier.padding(bottom = 14.dp)
                                        )

                                        // Name Input
                                        OutlinedTextField(
                                            value = userName,
                                            onValueChange = {
                                                userName = it
                                                nameError = null
                                            },
                                            label = { Text("તમારું પૂરું નામ") },
                                            placeholder = { Text("દા.ત. અમિત પટેલ") },
                                            leadingIcon = {
                                                AnimatedAppIcon(
                                                    imageVector = Icons.Default.Person,
                                                    contentDescription = null,
                                                    tint = Color(0xFF6366F1),
                                                    animStyle = IconAnimStyle.PULSE
                                                )
                                            },
                                            isError = nameError != null,
                                            supportingText = {
                                                if (nameError != null) {
                                                    Text(nameError!!, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                                                }
                                            },
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.Text,
                                                imeAction = ImeAction.Done
                                            ),
                                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = Color(0xFF6366F1),
                                                unfocusedBorderColor = Color(0xFFE2E8F0),
                                                focusedLabelColor = Color(0xFF4F46E5)
                                            ),
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("auth_name_input")
                                        )

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // Medium selector
                                        Text(
                                            text = "અભ્યાસનું માધ્યમ",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF4F46E5)
                                            ),
                                            modifier = Modifier.padding(bottom = 6.dp)
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            val mediums = listOf("ગુજરાતી માધ્યમ")
                                            mediums.forEach { med ->
                                                val isSel = selectedMedium == med
                                                Card(
                                                    onClick = { selectedMedium = med },
                                                    shape = RoundedCornerShape(14.dp),
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = if (isSel) Color(0xFFEEF2F6) else Color.White
                                                    ),
                                                    border = BorderStroke(
                                                        width = if (isSel) 2.dp else 1.dp,
                                                        color = if (isSel) Color(0xFF6366F1) else Color(0xFFE2E8F0)
                                                    ),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(vertical = 12.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = med,
                                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                            color = if (isSel) Color(0xFF4F46E5) else Color(0xFF475569)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(14.dp))

                                        // Selected Standard Badge (chosen on Login step)
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color(0xFFEEF2FF),
                                            border = BorderStroke(1.dp, Color(0xFFC7D2FE)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Default.School,
                                                        contentDescription = null,
                                                        tint = Color(0xFF4F46E5),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = "પસંદ કરેલ ધોરણ:",
                                                        style = MaterialTheme.typography.bodySmall.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF312E81)
                                                        )
                                                    )
                                                }
                                                Text(
                                                    text = selectedStandard,
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color(0xFF4338CA)
                                                    )
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))

                                        // Avatar Selector
                                        Text(
                                            text = "પ્રોફાઈલ અバター (Profile Avatar) પસંદ કરો",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF4F46E5)
                                            ),
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            (1..4).forEach { seed ->
                                                val isSel = selectedAvatarSeed == seed
                                                val scale by animateFloatAsState(
                                                    targetValue = if (isSel) 1.15f else 1.0f,
                                                    animationSpec = spring(dampingRatio = 0.55f),
                                                    label = "auth_avatar_scale"
                                                )
                                                
                                                Box(
                                                    modifier = Modifier
                                                        .size(54.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            getAvatarBgColor(seed).copy(alpha = if (isSel) 1.0f else 0.5f)
                                                        )
                                                        .border(
                                                            width = if (isSel) 3.dp else 1.dp,
                                                            color = if (isSel) Color(0xFFEC4899) else Color(0xFFE2E8F0),
                                                            shape = CircleShape
                                                        )
                                                        .bouncyClickable(pressedScale = 0.9f) { selectedAvatarSeed = seed }
                                                        .graphicsLayer(scaleX = scale, scaleY = scale),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = getAvatarEmoji(seed),
                                                        fontSize = 26.sp
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(24.dp))

                                        // Beautiful Vibrant Gradient Button for Register
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(56.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(ActionButtonGradient)
                                                .bouncyClickable(pressedScale = 0.96f) {
                                                    if (userName.trim().isBlank()) {
                                                        nameError = "કૃપા કરીને તમારું નામ લખો."
                                                        return@bouncyClickable
                                                    }
                                                    viewModel.registerNewUser(
                                                        phoneNumber = phoneNumber,
                                                        name = userName.trim(),
                                                        medium = selectedMedium,
                                                        standard = selectedStandard,
                                                        profileIconSeed = selectedAvatarSeed,
                                                        onSuccess = { onAuthSuccess() }
                                                    )
                                                }
                                                .testTag("auth_register_button"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "એકાઉન્ટ બનાવો અને પ્રવેશ કરો ✨",
                                                color = Color.White,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 16.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                }

                Spacer(modifier = Modifier.height(30.dp))
                
                // Aesthetic Footer
                Text(
                    text = "🔐 સિક્યોર કનેક્શન  •  🛡️ ૧૦૦% સુરક્ષિત સારથી એપ્લીકેશન",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFF475569),
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(bottom = 20.dp)
                )
            }
        }
    }
}

// Helpers for colorful academic avatars
fun getAvatarBgColor(seed: Int): Color {
    return when (seed) {
        1 -> Color(0xFFEFF6FF) // Blue
        2 -> Color(0xFFECFDF5) // Green
        3 -> Color(0xFFFFF7ED) // Orange
        else -> Color(0xFFFAF5FF) // Purple
    }
}

fun getAvatarEmoji(seed: Int): String {
    return when (seed) {
        1 -> "👨‍🎓" // male student
        2 -> "👩‍🎓" // female student
        3 -> "✏️" // pencil
        else -> "📚" // books
    }
}
