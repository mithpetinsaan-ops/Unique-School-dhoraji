package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AnimatedAppIcon
import com.example.ui.components.IconAnimStyle
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.bouncyClickable

data class StandardCardModel(
    val standard: String,          // e.g. "ધોરણ ૧"
    val englishLabel: String,      // e.g. "Class 1"
    val category: String,          // e.g. "પ્રાથમિક"
    val groupFilter: String,       // "PRIMARY", "UPPER_PRIMARY", "SECONDARY"
    val subjectSummary: String,    // e.g. "કલ્લોલ, ગણિત ગમ્મત, GK"
    val subjectCount: Int,
    val emoji: String,
    val icon: ImageVector,
    val bgStart: Color,
    val bgEnd: Color,
    val borderColor: Color,
    val activeBorderColor: Color,
    val accentColor: Color,
    val badgeBg: Color,
    val badgeTextColor: Color
)

val allStandardCards = listOf(
    StandardCardModel(
        standard = "ધોરણ ૧",
        englishLabel = "Class 1",
        category = "પ્રાથમિક",
        groupFilter = "PRIMARY",
        subjectSummary = "કલરવ • ગણિત ગમ્મત • અંગ્રેજી ફન",
        subjectCount = 3,
        emoji = "🎒",
        icon = Icons.Default.Palette,
        bgStart = Color(0xFFFFF1F2),
        bgEnd = Color(0xFFFFE4E6),
        borderColor = Color(0xFFFECDD3),
        activeBorderColor = Color(0xFFE11D48),
        accentColor = Color(0xFFE11D48),
        badgeBg = Color(0xFFFFE4E6),
        badgeTextColor = Color(0xFFBE123C)
    ),
    StandardCardModel(
        standard = "ધોરણ ૨",
        englishLabel = "Class 2",
        category = "પ્રાથમિક",
        groupFilter = "PRIMARY",
        subjectSummary = "કલ્લોલ • ગણિત ગમ્મત • અંગ્રેજી",
        subjectCount = 3,
        emoji = "🎨",
        icon = Icons.Default.Edit,
        bgStart = Color(0xFFFFFBEB),
        bgEnd = Color(0xFFFEF3C7),
        borderColor = Color(0xFFFDE68A),
        activeBorderColor = Color(0xFFD97706),
        accentColor = Color(0xFFD97706),
        badgeBg = Color(0xFFFEF3C7),
        badgeTextColor = Color(0xFF92400E)
    ),
    StandardCardModel(
        standard = "ધોરણ ૩",
        englishLabel = "Class 3",
        category = "પ્રાથમિક",
        groupFilter = "PRIMARY",
        subjectSummary = "કલશોર • આસપાસ • ગણિત • અંગ્રેજી",
        subjectCount = 4,
        emoji = "🌱",
        icon = Icons.Default.Eco,
        bgStart = Color(0xFFECFDF5),
        bgEnd = Color(0xFFD1FAE5),
        borderColor = Color(0xFFA7F3D0),
        activeBorderColor = Color(0xFF059669),
        accentColor = Color(0xFF059669),
        badgeBg = Color(0xFFD1FAE5),
        badgeTextColor = Color(0xFF047857)
    ),
    StandardCardModel(
        standard = "ધોરણ ૪",
        englishLabel = "Class 4",
        category = "પ્રાથમિક",
        groupFilter = "PRIMARY",
        subjectSummary = "કુહૂ • પર્યાવરણ • ગણિત • હિન્દી",
        subjectCount = 5,
        emoji = "🧩",
        icon = Icons.Default.Extension,
        bgStart = Color(0xFFECFEFF),
        bgEnd = Color(0xFFCFFAFE),
        borderColor = Color(0xFFA5F3FC),
        activeBorderColor = Color(0xFF0891B2),
        accentColor = Color(0xFF0891B2),
        badgeBg = Color(0xFFCFFAFE),
        badgeTextColor = Color(0xFF0E7490)
    ),
    StandardCardModel(
        standard = "ધોરણ ૫",
        englishLabel = "Class 5",
        category = "પ્રાથમિક",
        groupFilter = "PRIMARY",
        subjectSummary = "કેકારવ • ગણિત • અંગ્રેજી • હિન્દી",
        subjectCount = 5,
        emoji = "📖",
        icon = Icons.Default.MenuBook,
        bgStart = Color(0xFFF0F9FF),
        bgEnd = Color(0xFFE0F2FE),
        borderColor = Color(0xFFBAE6FD),
        activeBorderColor = Color(0xFF0284C7),
        accentColor = Color(0xFF0284C7),
        badgeBg = Color(0xFFE0F2FE),
        badgeTextColor = Color(0xFF0369A1)
    ),
    StandardCardModel(
        standard = "ધોરણ ૬",
        englishLabel = "Class 6",
        category = "ઉચ્ચ પ્રાથમિક",
        groupFilter = "UPPER_PRIMARY",
        subjectSummary = "ગણિત • વિજ્ઞાન • સા.વિ. • સંસ્કૃત",
        subjectCount = 6,
        emoji = "🔬",
        icon = Icons.Default.Science,
        bgStart = Color(0xFFEEF2FF),
        bgEnd = Color(0xFFE0E7FF),
        borderColor = Color(0xFFC7D2FE),
        activeBorderColor = Color(0xFF4F46E5),
        accentColor = Color(0xFF4F46E5),
        badgeBg = Color(0xFFE0E7FF),
        badgeTextColor = Color(0xFF3730A3)
    ),
    StandardCardModel(
        standard = "ધોરણ ૭",
        englishLabel = "Class 7",
        category = "ઉચ્ચ પ્રાથમિક",
        groupFilter = "UPPER_PRIMARY",
        subjectSummary = "ગણિત • વિજ્ઞાન • સા.વિ. • ગુજરાતી",
        subjectCount = 6,
        emoji = "📐",
        icon = Icons.Default.SquareFoot,
        bgStart = Color(0xFFF5F3FF),
        bgEnd = Color(0xFFEDE9FE),
        borderColor = Color(0xFFDDD6FE),
        activeBorderColor = Color(0xFF7C3AED),
        accentColor = Color(0xFF7C3AED),
        badgeBg = Color(0xFFEDE9FE),
        badgeTextColor = Color(0xFF5B21B6)
    ),
    StandardCardModel(
        standard = "ધોરણ ૮",
        englishLabel = "Class 8",
        category = "ઉચ્ચ પ્રાથમિક",
        groupFilter = "UPPER_PRIMARY",
        subjectSummary = "ગણિત • વિજ્ઞાન • સા.વિ. • સંસ્કૃત",
        subjectCount = 6,
        emoji = "🏛️",
        icon = Icons.Default.AccountBalance,
        bgStart = Color(0xFFFDF4FF),
        bgEnd = Color(0xFFFAE8FF),
        borderColor = Color(0xFFF5D0FE),
        activeBorderColor = Color(0xFFC026D3),
        accentColor = Color(0xFFC026D3),
        badgeBg = Color(0xFFFAE8FF),
        badgeTextColor = Color(0xFF86198F)
    ),
    StandardCardModel(
        standard = "ધોરણ ૯",
        englishLabel = "Class 9",
        category = "માધ્યમિક",
        groupFilter = "SECONDARY",
        subjectSummary = "ગણિત • વિજ્ઞાન • સા.વિ. • ગુજરાતી",
        subjectCount = 6,
        emoji = "🎯",
        icon = Icons.Default.School,
        bgStart = Color(0xFFFFF7ED),
        bgEnd = Color(0xFFFFEDD5),
        borderColor = Color(0xFFFED7AA),
        activeBorderColor = Color(0xFFEA580C),
        accentColor = Color(0xFFEA580C),
        badgeBg = Color(0xFFFFEDD5),
        badgeTextColor = Color(0xFF9A3412)
    ),
    StandardCardModel(
        standard = "ધોરણ ૧૦",
        englishLabel = "Class 10",
        category = "👑 SSC બોર્ડ",
        groupFilter = "SECONDARY",
        subjectSummary = "બોર્ડ પાઠ્યપુસ્તક • ૭ વિષયો",
        subjectCount = 7,
        emoji = "🏆",
        icon = Icons.Default.EmojiEvents,
        bgStart = Color(0xFFFEFCE8),
        bgEnd = Color(0xFFFEF08A),
        borderColor = Color(0xFFFACC15),
        activeBorderColor = Color(0xFFCA8A04),
        accentColor = Color(0xFF854D0E),
        badgeBg = Color(0xFFFEF08A),
        badgeTextColor = Color(0xFF713F12)
    ),
    StandardCardModel(
        standard = "ધોરણ ૧૧",
        englishLabel = "Class 11",
        category = "ઉચ્ચ. માધ્યમિક",
        groupFilter = "HIGHER_SECONDARY",
        subjectSummary = "ફિઝિક્સ • કેમિસ્ટ્રી • બાયો • ગણિત • અર્થ",
        subjectCount = 7,
        emoji = "🧪",
        icon = Icons.Default.Science,
        bgStart = Color(0xFFF0FDF4),
        bgEnd = Color(0xFFDCFCE7),
        borderColor = Color(0xFF86EFAC),
        activeBorderColor = Color(0xFF16A34A),
        accentColor = Color(0xFF15803D),
        badgeBg = Color(0xFFDCFCE7),
        badgeTextColor = Color(0xFF166534)
    ),
    StandardCardModel(
        standard = "ધોરણ ૧૨",
        englishLabel = "Class 12",
        category = "🎓 HSC બોર્ડ",
        groupFilter = "HIGHER_SECONDARY",
        subjectSummary = "સાયન્સ & કોમર્સ • ૮ પાઠ્યપુસ્તકો",
        subjectCount = 8,
        emoji = "🎓",
        icon = Icons.Default.School,
        bgStart = Color(0xFFEFF6FF),
        bgEnd = Color(0xFFDBEAFE),
        borderColor = Color(0xFF93C5FD),
        activeBorderColor = Color(0xFF2563EB),
        accentColor = Color(0xFF1D4ED8),
        badgeBg = Color(0xFFDBEAFE),
        badgeTextColor = Color(0xFF1E40AF)
    )
)

/**
 * Aesthetic Standard Selection Hub with Category Tabs,
 * 2-Column Responsive Card Grid, Color Accents, and Selected State Feedback.
 */
@Composable
fun StandardSelectionHub(
    selectedStandard: String,
    onSelectStandard: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf("ALL") }

    val filteredCards = remember(selectedTab) {
        when (selectedTab) {
            "PRIMARY" -> allStandardCards.filter { it.groupFilter == "PRIMARY" }
            "UPPER_PRIMARY" -> allStandardCards.filter { it.groupFilter == "UPPER_PRIMARY" }
            "SECONDARY" -> allStandardCards.filter { it.groupFilter == "SECONDARY" }
            "HIGHER_SECONDARY" -> allStandardCards.filter { it.groupFilter == "HIGHER_SECONDARY" }
            else -> allStandardCards
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("standard_selection_hub"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // --- Header Section ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF4F46E5), Color(0xFF7C3AED))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedAppIcon(
                            imageVector = Icons.Default.School,
                            contentDescription = "Standard Selection",
                            tint = Color.White,
                            animStyle = IconAnimStyle.FLOAT,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "ધોરણ પસંદગી કેન્દ્ર",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "તમામ ધોરણ ૧ થી ૧૨ (ગુજરાત પાઠ્યપુસ્તક મંડળ)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF64748B),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // GSEB Verified Badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFEEF2FF),
                    border = BorderStroke(1.dp, Color(0xFFC7D2FE))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        AnimatedAppIcon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = Color(0xFF4F46E5),
                            animStyle = IconAnimStyle.PULSE,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "GSEB માન્ય",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4338CA)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // --- Category Filter Tabs ---
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val tabs = listOf(
                    Triple("ALL", "બધા ધોરણ (૧-૧૨)", "📚"),
                    Triple("PRIMARY", "પ્રાથમિક (૧-૫)", "🎒"),
                    Triple("UPPER_PRIMARY", "ઉચ્ચ પ્રાથમિક (૬-૮)", "🔬"),
                    Triple("SECONDARY", "માધ્યમિક (૯-૧૦)", "👑"),
                    Triple("HIGHER_SECONDARY", "ઉચ્ચ. માધ્યમિક (૧૧-૧૨)", "🎓")
                )
                items(tabs) { (key, label, emoji) ->
                    val isTabActive = selectedTab == key
                    Surface(
                        onClick = { selectedTab = key },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isTabActive) Color(0xFF4F46E5) else Color(0xFFF8FAFC),
                        border = BorderStroke(
                            width = if (isTabActive) 1.5.dp else 1.dp,
                            color = if (isTabActive) Color(0xFF4338CA) else Color(0xFFE2E8F0)
                        ),
                        modifier = Modifier.testTag("std_tab_$key")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(text = emoji, fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (isTabActive) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (isTabActive) Color.White else Color(0xFF475569)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- Active Selected Standard Banner ---
            val activeCard = allStandardCards.find { it.standard == selectedStandard } ?: allStandardCards.last()
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = activeCard.bgStart,
                border = BorderStroke(1.5.dp, activeCard.activeBorderColor.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = activeCard.emoji, fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "હાલમાં સક્રિય: ${activeCard.standard}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = activeCard.accentColor
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = activeCard.activeBorderColor
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        PulsingLiveDot(color = Color.White, size = 5.dp)
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "ACTIVE",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "${activeCard.category} • ${activeCard.subjectSummary}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF475569),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- 2-Column Grid of Aesthetic Standard Boxes ---
            val chunkedCards = filteredCards.chunked(2)
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                chunkedCards.forEach { rowCards ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowCards.forEach { card ->
                            AestheticStandardBox(
                                info = card,
                                isSelected = card.standard == selectedStandard,
                                onClick = { onSelectStandard(card.standard) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        // If odd number in last row, fill remaining space
                        if (rowCards.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Individual Aesthetic Standard Box Card
 */
@Composable
fun AestheticStandardBox(
    info: StandardCardModel,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedBorderColor by animateColorAsState(
        targetValue = if (isSelected) info.activeBorderColor else info.borderColor,
        animationSpec = tween(300),
        label = "borderColor"
    )
    val selectionScale by animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "std_selection_scale"
    )

    Card(
        modifier = modifier
            .graphicsLayer {
                scaleX = selectionScale
                scaleY = selectionScale
            }
            .clip(RoundedCornerShape(18.dp))
            .testTag("std_box_${info.standard}")
            .bouncyClickable(pressedScale = 0.94f) { onClick() }
            .then(
                if (isSelected) {
                    Modifier.shadow(
                        elevation = 6.dp,
                        shape = RoundedCornerShape(18.dp),
                        ambientColor = info.accentColor.copy(alpha = 0.35f),
                        spotColor = info.accentColor.copy(alpha = 0.35f)
                    )
                } else Modifier
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        border = BorderStroke(
            width = if (isSelected) 2.5.dp else 1.2.dp,
            color = animatedBorderColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 4.dp else 1.dp
        )
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(info.bgStart, info.bgEnd)
                    )
                )
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Top Row: Emoji Icon Circle & Category Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.9f))
                            .border(1.dp, info.borderColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = info.emoji, fontSize = 18.sp)
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = info.badgeBg,
                        border = BorderStroke(0.8.dp, info.borderColor)
                    ) {
                        Text(
                            text = info.category,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = info.badgeTextColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Standard Title & English Tag
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = info.standard,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = if (isSelected) info.accentColor else Color(0xFF0F172A)
                    )
                    Text(
                        text = "(${info.englishLabel})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF64748B),
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Subject Summary
                Text(
                    text = info.subjectSummary,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = Color(0xFF475569),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 15.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom Action Pill / Indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${info.subjectCount} વિષયો",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = info.accentColor
                    )

                    AnimatedVisibility(
                        visible = isSelected,
                        enter = scaleIn(spring(dampingRatio = 0.5f)) + fadeIn(),
                        exit = scaleOut() + fadeOut()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = info.activeBorderColor
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                AnimatedAppIcon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    animStyle = IconAnimStyle.PULSE,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "સક્રિય",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    if (!isSelected) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White.copy(alpha = 0.8f),
                            border = BorderStroke(0.8.dp, info.borderColor)
                        ) {
                            Text(
                                text = "પસંદ કરો →",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = info.accentColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
