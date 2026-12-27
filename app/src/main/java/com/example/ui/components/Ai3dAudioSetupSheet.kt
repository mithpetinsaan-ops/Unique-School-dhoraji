package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai3d.GujaratiTtsController
import com.example.data.model.TeacherGender

/**
 * Live On-Device TTS Voice Check, Volume Slider, and Gujarati Speech Pack Setup Guide dialog.
 */
@Composable
fun Ai3dAudioSetupDialog(
    ttsController: GujaratiTtsController,
    selectedTeacher: TeacherGender,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }
    val maxVolume = remember(audioManager) {
        audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15
    }
    var currentVolume by remember {
        mutableIntStateOf(audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 10)
    }
    val ttsStatus by ttsController.statusText.collectAsState()
    var isTestingVoice by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = {
            ttsController.stop()
            onDismiss()
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.RecordVoiceOver,
                    contentDescription = null,
                    tint = Color(0xFF4F46E5),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "અવાજ અને ગુજરાતી TTS સેટઅપ",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = Color(0xFF0F172A)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // 1. Live Media Volume Control
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (currentVolume == 0) Color(0xFFFEF3C7) else Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, if (currentVolume == 0) Color(0xFFF59E0B) else Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "મીડિયા વોલ્યુમ (STREAM_MUSIC)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )
                            Text(
                                text = if (currentVolume == 0) "0/$maxVolume (મ્યૂટ!)" else "$currentVolume / $maxVolume",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (currentVolume == 0) Color(0xFFB45309) else Color(0xFF15803D)
                            )
                        }
                        Slider(
                            value = currentVolume.toFloat(),
                            onValueChange = { v ->
                                val next = v.toInt().coerceIn(0, maxVolume)
                                currentVolume = next
                                try {
                                    audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, next, 0)
                                } catch (_: Exception) {
                                }
                            },
                            valueRange = 0f..maxVolume.toFloat(),
                            modifier = Modifier.testTag("ai3d_audio_volume_slider")
                        )
                    }
                }

                // 2. Live TTS Language Status
                val isGujOk = ttsController.isGujaratiVoiceAvailable
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isGujOk) Color(0xFFDCFCE7) else Color(0xFFEEF2FF),
                    border = BorderStroke(1.dp, if (isGujOk) Color(0xFF86EFAC) else Color(0xFFC7D2FE)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isGujOk) "✅ ગુજરાતી અવાજ તૈયાર છે!" else "ℹ️ હાલની TTS સ્થિતિ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isGujOk) Color(0xFF166534) else Color(0xFF3730A3)
                        )
                        Text(
                            text = ttsStatus,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1E293B)
                        )
                    }
                }

                // 3. Test Voice + Re-check buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (currentVolume == 0) {
                                val boost = (maxVolume * 0.7f).toInt().coerceAtLeast(1)
                                currentVolume = boost
                                try {
                                    audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, boost, 0)
                                } catch (_: Exception) {
                                }
                            }
                            isTestingVoice = true
                            val sample = "નમસ્તે વિદ્યાર્થીમિત્રો! હું ${selectedTeacher.gujaratiName} છું. ચાલો આજે સાથે મળીને સરળ રીતે શીખીએ."
                            ttsController.speak(
                                text = sample,
                                gender = selectedTeacher,
                                onStarted = { isTestingVoice = true },
                                onFinished = { isTestingVoice = false }
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("ai3d_audio_test_speak_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isTestingVoice) "બોલી રહ્યું..." else "અવાજ ટેસ્ટ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            ttsController.reinitialize()
                            currentVolume = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: currentVolume
                            Toast.makeText(context, "TTS અવાજ ફરી ચેક થઈ રહ્યો છે...", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("ai3d_audio_recheck_btn")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "ફરી ચેક કરો", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ફરી ચેક", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // 4. 3-Step Setup Guide for Gujarati Voice Pack
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF1F5F9),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = "ગુજરાતી અવાજ ડાઉનલોડ કરવાના 3 સરળ પગલાં:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "૧. નીચે 'TTS Settings' બટન દબાવો.\n૨. Speech Recognition & Synthesis → Install voice data પસંદ કરો.\n૩. 'Gujarati (India)' ડાઉનલોડ કરી પાછા આવી 'ફરી ચેક' દબાવો.",
                            fontSize = 11.5.sp,
                            color = Color(0xFF334155),
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        FilledTonalButton(
                            onClick = {
                                try {
                                    context.startActivity(Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Settings → Accessibility → Text-to-speech ખોલો.", Toast.LENGTH_LONG).show()
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("ai3d_open_tts_settings_btn")
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Android TTS Settings ખોલો", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    ttsController.stop()
                    onDismiss()
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("ai3d_audio_setup_done_btn")
            ) {
                Text("બરાબર")
            }
        }
    )
}
