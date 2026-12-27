package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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

data class SarthiNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val animStyle: IconAnimStyle
)

val sarthiPrimaryTabs = listOf(
    SarthiNavTab(
        route = "dashboard",
        label = "હોમ",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        animStyle = IconAnimStyle.BOUNCE_POP
    ),
    SarthiNavTab(
        route = "study_hub",
        label = "નોંધ",
        selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        animStyle = IconAnimStyle.FLOAT
    ),
    SarthiNavTab(
        route = "paper_generator",
        label = "પેપર",
        selectedIcon = Icons.Filled.Description,
        unselectedIcon = Icons.Outlined.Description,
        animStyle = IconAnimStyle.WIGGLE
    ),
    SarthiNavTab(
        route = "test_selection",
        label = "ટેસ્ટ",
        selectedIcon = Icons.Filled.Quiz,
        unselectedIcon = Icons.Outlined.Quiz,
        animStyle = IconAnimStyle.PULSE
    ),
    SarthiNavTab(
        route = "account",
        label = "પ્રગતિ",
        selectedIcon = Icons.Filled.BarChart,
        unselectedIcon = Icons.Outlined.BarChart,
        animStyle = IconAnimStyle.PULSE
    )
)

/**
 * Custom Floating Capsule Bottom Navigation Bar tailored for Sarthi Smart Study.
 * Uses explicit navigationBarsPadding() and >= 48.dp touch targets.
 */
@Composable
fun SarthiFloatingBottomBar(
    currentRoute: String?,
    onSelectTab: (SarthiNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(36.dp),
                    ambientColor = Color(0xFF1E1B4B).copy(alpha = 0.35f),
                    spotColor = Color(0xFF4F46E5).copy(alpha = 0.35f)
                ),
            shape = RoundedCornerShape(36.dp),
            color = Color(0xFF0F172A).copy(alpha = 0.95f),
            border = BorderStroke(
                width = 1.25.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF818CF8).copy(alpha = 0.55f),
                        Color(0xFF38BDF8).copy(alpha = 0.45f),
                        Color(0xFF818CF8).copy(alpha = 0.55f)
                    )
                )
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                sarthiPrimaryTabs.forEach { tab ->
                    val isSelected = when (tab.route) {
                        "study_hub" -> currentRoute == "study_hub" || currentRoute?.startsWith("study_hub/") == true
                        else -> currentRoute == tab.route
                    }

                    val pillScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.0f else 0.94f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "nav_pill_scale_${tab.route}"
                    )

                    val contentTint by animateColorAsState(
                        targetValue = if (isSelected) Color.White else Color(0xFFCBD5E1),
                        label = "nav_tint_${tab.route}"
                    )

                    val interactionSource = remember { MutableInteractionSource() }
                    val activeGradient = remember {
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF4F46E5),
                                Color(0xFF2563EB)
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp)
                            .graphicsLayer {
                                scaleX = pillScale
                                scaleY = pillScale
                            }
                            .clip(RoundedCornerShape(28.dp))
                            .then(
                                if (isSelected) {
                                    Modifier
                                        .background(activeGradient)
                                        .border(
                                            1.dp,
                                            Color.White.copy(alpha = 0.28f),
                                            RoundedCornerShape(28.dp)
                                        )
                                } else {
                                    Modifier.background(Color.Transparent)
                                }
                            )
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.35f)),
                                onClick = {
                                    onSelectTab(tab)
                                }
                            )
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .testTag("bottom_nav_${tab.route}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            AnimatedAppIcon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = contentTint,
                                animStyle = tab.animStyle,
                                active = isSelected,
                                modifier = Modifier.size(21.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                color = contentTint,
                                fontSize = 10.5.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Adaptive Material 3 side NavigationRail used on Medium/Expanded screens (tablets & foldables).
 */
@Composable
fun SarthiNavigationRail(
    currentRoute: String?,
    onSelectTab: (SarthiNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberSarthiHaptics()
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.testTag("sarthi_navigation_rail")
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        sarthiPrimaryTabs.forEach { tab ->
            val isSelected = when (tab.route) {
                "study_hub" -> currentRoute == "study_hub" || currentRoute?.startsWith("study_hub/") == true
                else -> currentRoute == tab.route
            }
            NavigationRailItem(
                selected = isSelected,
                onClick = {
                    haptics.tapLight()
                    onSelectTab(tab)
                },
                icon = {
                    Icon(
                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                    )
                },
                modifier = Modifier.testTag("rail_nav_${tab.route}")
            )
        }
    }
}
