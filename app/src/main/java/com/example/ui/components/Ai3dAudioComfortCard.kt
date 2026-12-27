package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai3d.Ai3dAudioComfortPrefs
import kotlin.math.roundToInt

/**
 * Compact collapsible audio comfort controls for long 1hr+ study sessions:
 * - Playback / voice speed (0.75x .. 2.0x)
 * - Background music volume slider (0% .. 100%)
 * - Calm auto-pauses between scenes toggle
 * - Battery-saving audio-only mode toggle
 */
@Composable
fun Ai3dAudioComfortCard(
    comfort: Ai3dAudioComfortPrefs,
    onChange: (Ai3dAudioComfortPrefs) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val speedChoices = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai3d_audio_comfort_card")
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.GraphicEq, contentDescription = null, tint = Color(0xFF4F46E5), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ઓડિયો કંટ્રોલ • ${comfort.playbackSpeed}x • BGM ${(comfort.bgmVolume * 100).roundToInt()}%",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                }
                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("ai3d_audio_comfort_toggle_btn")
                ) {
                    Text(if (expanded) "છુપાવો" else "સેટિંગ", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (expanded) {
                Column(
                    modifier = Modifier.padding(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "અવાજ અને વિડિયો ઝડપ (Speed)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF475569)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(speedChoices) { sp ->
                            val selected = kotlin.math.abs(comfort.playbackSpeed - sp) < 0.02f
                            FilterChip(
                                selected = selected,
                                onClick = { onChange(comfort.copy(playbackSpeed = sp)) },
                                label = {
                                    Text(
                                        text = if (sp == 1.0f) "1.0x (સામાન્ય)" else "${sp}x",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ai3d_speed_chip_${(sp * 100).toInt()}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "બેકગ્રાઉન્ડ સંગીત (BGM) અવાજ",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF475569)
                        )
                        Text(
                            text = "${(comfort.bgmVolume * 100).roundToInt()}%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF4F46E5)
                        )
                    }
                    Slider(
                        value = comfort.bgmVolume,
                        onValueChange = { onChange(comfort.copy(bgmVolume = it.coerceIn(0f, 1f))) },
                        valueRange = 0f..1f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai3d_bgm_volume_slider")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = comfort.calmPausesEnabled,
                            onClick = { onChange(comfort.copy(calmPausesEnabled = !comfort.calmPausesEnabled)) },
                            leadingIcon = {
                                Icon(Icons.Default.Spa, contentDescription = null, modifier = Modifier.size(15.dp))
                            },
                            label = {
                                Text(
                                    text = if (comfort.calmPausesEnabled) "શાંત વિરામ ON" else "શાંત વિરામ OFF",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("ai3d_calm_pause_toggle")
                        )

                        FilterChip(
                            selected = comfort.audioOnlyMode,
                            onClick = { onChange(comfort.copy(audioOnlyMode = !comfort.audioOnlyMode)) },
                            leadingIcon = {
                                Icon(Icons.Default.Headphones, contentDescription = null, modifier = Modifier.size(15.dp))
                            },
                            label = {
                                Text(
                                    text = if (comfort.audioOnlyMode) "ઓડિયો મોડ ON" else "ઓડિયો મોડ",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("ai3d_audio_only_toggle")
                        )
                    }
                }
            }
        }
    }
}
