package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

const val SARTHI_WEB_SHARE_URL =
    "https://ais-pre-ftmqavqbuijgx47w3r5qpq-466251142275.asia-east1.run.app"

@Composable
fun PrivacyPolicyDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.PrivacyTip,
                contentDescription = "ગોપનીયતા નીતિ",
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "ગોપનીયતા નીતિ અને વાલી સંમતિ",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PolicySection(
                    title = "1. કયો ડેટા સંગ્રહાય છે?",
                    body = "વિદ્યાર્થીનું નામ, ધોરણ, માધ્યમ, બુકમાર્ક્સ, પ્રેક્ટિસ ટેસ્ટ પરિણામો, ટાઇમટેબલ, 3D લેક્ચર પ્રગતિ/નોંધ અને AI ડાઉટ ચેટ ઇતિહાસ તમારા ઉપકરણમાં સુરક્ષિત રહે છે."
                )
                PolicySection(
                    title = "2. Firebase ક્લાઉડ સિંક (વૈકલ્પિક)",
                    body = "જો તમે Google વડે સાઇન ઇન કરો છો, તો તમારો અભ્યાસ ડેટા Firebase Firestore માં ફક્ત તમારા પોતાના એકાઉન્ટ હેઠળ જ એન્ક્રિપ્ટેડ રીતે બેકઅપ થાય છે. બીજો કોઈ વપરાશકર્તા તમારો ડેટા જોઈ શકતો નથી."
                )
                PolicySection(
                    title = "3. પરવાનગીઓ અને SMS નીતિ",
                    body = "એપ પૃષ્ઠભૂમિમાં SMS મોકલતી નથી (કોઈ SEND_SMS પરવાનગી નથી). વાલીને રિપોર્ટ મોકલતી વખતે એપ ફક્ત તમારા ફોનની SMS અથવા WhatsApp એપ ખોલે છે — મોકલવાનો અંતિમ નિર્ણય વાલી/વપરાશકર્તાનો જ રહે છે."
                )
                PolicySection(
                    title = "4. વાલી સંમતિ (Parental Consent)",
                    body = "૧૩ વર્ષથી નાના વિદ્યાર્થીઓએ Google સાઇન ઇન, ક્લાઉડ સિંક અથવા AI ડાઉટ સોલ્વરનો ઉપયોગ વાલીની દેખરેખ અને સંમતિથી જ કરવો જોઈએ."
                )
                PolicySection(
                    title = "5. ડેટા કાઢવાનો અધિકાર",
                    body = "તમે કોઈપણ સમયે પ્રોફાઇલ સ્ક્રીનમાંથી 'ખાતું કાઢો' દ્વારા તમારો સ્થાનિક ડેટા અને Google ડિસ્કનેક્ટ કરી શકો છો."
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("privacy_policy_ok_button")
            ) {
                Text("હું સમજ્યો / સંમત છું", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun PolicySection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = body,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 17.sp
        )
    }
}

@Composable
fun ShareAppDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val shareText = buildString {
        append("🎯 Sarthi: Std 10 — GSEB ગુજરાતી માધ્યમ સ્માર્ટ સ્ટડી એપ!\n")
        append("AI 3D લેક્ચર, પ્રેક્ટિસ ટેસ્ટ, પેપર જનરેટર અને AI ડાઉટ સોલ્વર સાથે અભ્યાસ કરો.\n\n")
        append("🌐 Chrome માં ખોલો / લિંક:\n")
        append(SARTHI_WEB_SHARE_URL)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = "એપ શેર કરો",
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "એપ શેર કરો અને વેબ લિંક",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "આ લિંક મિત્રો, વિદ્યાર્થીઓ અથવા વાલીઓ સાથે શેર કરો જેથી તેઓ Chrome માં એપ ખોલી શકે:",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = SARTHI_WEB_SHARE_URL,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Text(
                    text = "નોંધ: Android APK શેર કરવા માટે settings menu માંથી APK export કરી GitHub Releases પર અપલોડ કરી શકો છો.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Sarthi: Std 10 Study App")
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(intent, "એપ શેર કરો"))
                    onDismiss()
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("share_app_send_button")
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("શેર કરો", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("Sarthi App URL", SARTHI_WEB_SHARE_URL))
                        Toast.makeText(context, "લિંક કોપી થઈ ગઈ! ✅", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("share_app_copy_button")
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("કોપી")
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("બંધ કરો")
                }
            }
        }
    )
}

@Composable
fun RoleModeToggleCard(
    isParentMode: Boolean,
    onSelectParentMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("role_mode_toggle_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "એપ મોડ પસંદ કરો (Role Mode)",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (isParentMode) {
                    "વાલી મોડ સક્રિય છે: પ્રગતિ રિપોર્ટ, WhatsApp સારાંશ અને સુરક્ષા સેટિંગ્સ પ્રાથમિક રહેશે."
                } else {
                    "વિદ્યાર્થી મોડ સક્રિય છે: 3D લેક્ચર, પ્રેક્ટિસ ટેસ્ટ અને અભ્યાસ સામગ્રી પ્રાથમિક રહેશે."
                },
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = !isParentMode,
                    onClick = { onSelectParentMode(false) },
                    label = {
                        Text("વિદ્યાર્થી મોડ", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("role_student_chip")
                )
                FilterChip(
                    selected = isParentMode,
                    onClick = { onSelectParentMode(true) },
                    label = {
                        Text("વાલી મોડ", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.FamilyRestroom,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("role_parent_chip")
                )
            }
        }
    }
}
