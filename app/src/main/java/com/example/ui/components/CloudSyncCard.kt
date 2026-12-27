package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.database.BookmarkedTopic
import com.example.data.database.DoubtMessage
import com.example.data.database.QuizResult
import com.example.data.database.ScheduleItem
import com.example.data.database.UserAccount
import com.example.data.firebase.CloudRestoreBundle
import com.example.data.firebase.CloudSyncCounts
import com.example.data.firebase.GoogleSignInButton
import com.example.data.firebase.GoogleSignInResult
import com.example.data.firebase.OperationType
import com.example.data.firebase.SarthiCloudRepository
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.handleFirestoreError
import com.example.data.firebase.performGoogleSignIn
import com.example.data.firebase.signOutGoogle
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun CloudSyncCard(
    userAccount: UserAccount,
    bookmarks: List<BookmarkedTopic>,
    quizResults: List<QuizResult>,
    schedules: List<ScheduleItem>,
    doubtMessages: List<DoubtMessage>,
    autoSyncEnabled: Boolean,
    onToggleAutoSync: (Boolean) -> Unit,
    onRestoreBackup: (bundle: CloudRestoreBundle, onDone: (Int) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val auth = remember { Firebase.auth }
    val firebaseUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    var isSigningIn by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var showHistoryDialog by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("account_cloud_sync_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CloudDone,
                    contentDescription = "ક્લાઉડ બેકઅપ",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Firebase ક્લાઉડ બેકઅપ અને સિંક",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "બુકમાર્ક્સ, ટેસ્ટ, ટાઇમટેબલ, 3D નોંધ અને AI ચેટ સુરક્ષિત રાખો",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            val currentFirebaseUser = firebaseUser
            if (currentFirebaseUser == null) {
                Text(
                    text = "તમારો અભ્યાસ ડેટા બીજા ફોનમાં પણ સુરક્ષિત રીતે પાછો મેળવવા Google એકાઉન્ટ જોડો.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                GoogleSignInButton(
                    text = "Google વડે ક્લાઉડ સિંક ચાલુ કરો",
                    isLoading = isSigningIn,
                    onClick = {
                        scope.launch {
                            isSigningIn = true
                            statusMessage = null
                            when (val result = performGoogleSignIn(context)) {
                                is GoogleSignInResult.Success -> {
                                    statusMessage = "Google એકાઉન્ટ જોડાઈ ગયું!"
                                    Toast.makeText(context, "Google ક્લાઉડ સિંક સક્રિય થયું!", Toast.LENGTH_SHORT).show()
                                }
                                is GoogleSignInResult.Cancelled -> Unit
                                is GoogleSignInResult.Error -> {
                                    statusMessage = result.message
                                }
                            }
                            isSigningIn = false
                        }
                    },
                    testTag = "account_google_connect_button"
                )
            } else {
                key(currentFirebaseUser.uid) {
                    val cloudRepo = remember(currentFirebaseUser.uid) {
                        SarthiCloudRepository(context.applicationContext)
                    }
                    var syncError by remember { mutableStateOf<String?>(null) }
                    var isSyncing by remember { mutableStateOf(false) }
                    var isRestoring by remember { mutableStateOf(false) }

                    val countsFlow = remember(cloudRepo, currentFirebaseUser.uid) {
                        cloudRepo.observeSyncCounts(currentFirebaseUser.uid)
                            .catch { error ->
                                val firestoreError = generateSequence(error) { it.cause }
                                    .filterIsInstance<FirebaseFirestoreException>()
                                    .firstOrNull()
                                if (firestoreError == null && error is CancellationException) throw error
                                val rootError = firestoreError ?: error
                                handleFirestoreError(
                                    rootError,
                                    OperationType.GET,
                                    "users/${currentFirebaseUser.uid}"
                                )
                                syncError = "ક્લાઉડ ડેટા વાંચવામાં સમસ્યા આવી."
                                emit(CloudSyncCounts())
                            }
                    }
                    val cloudCounts by countsFlow.collectAsStateWithLifecycle(initialValue = CloudSyncCounts())
                    val lastSyncedLabel = remember(cloudCounts.lastSyncedAt) {
                        cloudCounts.lastSyncedAt?.toDate()?.let { date ->
                            SimpleDateFormat("dd MMM, hh:mm a", Locale.forLanguageTag("gu-IN")).format(date)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = currentFirebaseUser.email ?: currentFirebaseUser.displayName ?: "Google એકાઉન્ટ જોડાયેલ",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "ક્લાઉડમાં: ${cloudCounts.bookmarksCount} બુકમાર્ક્સ • ${cloudCounts.quizResultsCount} ટેસ્ટ • ${cloudCounts.schedulesCount} ટાઇમટેબલ",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "3D નોંધ/પ્રગતિ: ${cloudCounts.lectureNotesCount} • AI ડાઉટ ચેટ: ${cloudCounts.doubtMessagesCount}",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                            if (lastSyncedLabel != null) {
                                Text(
                                    text = "છેલ્લું સિંક: $lastSyncedLabel",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ઓટો-સિંક (Auto-Sync)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "ટેસ્ટ, બુકમાર્ક, ટાઇમટેબલ કે AI ચેટ પછી આપમેળે બેકઅપ લો",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = autoSyncEnabled,
                            onCheckedChange = onToggleAutoSync,
                            modifier = Modifier.testTag("cloud_auto_sync_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                scope.launch {
                                    isSyncing = true
                                    syncError = null
                                    statusMessage = null
                                    val localLectures = SarthiCloudRepository.collectLocalLectureProgress(context)
                                    val result = cloudRepo.syncAllUserData(
                                        userId = currentFirebaseUser.uid,
                                        account = userAccount,
                                        email = currentFirebaseUser.email,
                                        bookmarks = bookmarks,
                                        quizResults = quizResults,
                                        schedules = schedules,
                                        lectureProgress = localLectures,
                                        doubtMessages = doubtMessages
                                    )
                                    result.onSuccess { summary ->
                                        statusMessage = if (summary.uploadedCount == 0) {
                                            "બધો ડેટા પહેલેથી અપ-ટુ-ડેટ છે (${summary.skippedCount} વસ્તુઓ)"
                                        } else {
                                            "${summary.uploadedCount} ફેરફાર ક્લાઉડમાં સેવ થયા (${summary.skippedCount} અપ-ટુ-ડેટ)"
                                        }
                                        Toast.makeText(context, statusMessage, Toast.LENGTH_SHORT).show()
                                    }.onFailure { err ->
                                        syncError = "સિંક નિષ્ફળ: ${err.localizedMessage ?: "ફરી પ્રયાસ કરો"}"
                                    }
                                    isSyncing = false
                                }
                            },
                            enabled = !isSyncing && !isRestoring,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("cloud_sync_now_button")
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("બેકઅપ લો", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    isRestoring = true
                                    syncError = null
                                    statusMessage = null
                                    val result = cloudRepo.fetchBackupSnapshot(currentFirebaseUser.uid)
                                    result.onSuccess { bundle ->
                                        onRestoreBackup(bundle) { imported ->
                                            statusMessage = "ક્લાઉડમાંથી $imported નવી વસ્તુઓ પુનઃસ્થાપિત થઈ!"
                                            Toast.makeText(context, statusMessage, Toast.LENGTH_SHORT).show()
                                        }
                                    }.onFailure { err ->
                                        syncError = "રિસ્ટોર નિષ્ફળ: ${err.localizedMessage ?: "ફરી પ્રયાસ કરો"}"
                                    }
                                    isRestoring = false
                                }
                            },
                            enabled = !isSyncing && !isRestoring,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("cloud_restore_button")
                        ) {
                            if (isRestoring) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("પાછું લાવો", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { showHistoryDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("cloud_history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ક્લાઉડ ઇતિહાસ જુઓ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        TextButton(
                            onClick = {
                                scope.launch {
                                    signOutGoogle(context)
                                    statusMessage = "Google એકાઉન્ટ ડિસ્કનેક્ટ થયું."
                                }
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("cloud_sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Logout,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ડિસ્કનેક્ટ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (showHistoryDialog) {
                        CloudHistoryDialog(
                            userId = currentFirebaseUser.uid,
                            cloudRepo = cloudRepo,
                            onDismiss = { showHistoryDialog = false }
                        )
                    }

                    if (syncError != null) {
                        Text(
                            text = syncError!!,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            if (statusMessage != null) {
                Text(
                    text = statusMessage!!,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
