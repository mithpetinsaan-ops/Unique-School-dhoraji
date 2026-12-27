package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.min

/**
 * Distinct motion personalities for app icons so every icon feels responsive and expressive
 * while strictly animating GPU properties (`graphicsLayer`) without triggering layout passes.
 */
enum class IconAnimStyle {
    NONE,
    PULSE,
    FLOAT,
    WIGGLE,
    SPIN_SLOW,
    HEARTBEAT,
    BOUNCE_POP
}

/**
 * Animated icon composable that applies smooth, lightweight GPU transforms.
 */
@Composable
fun AnimatedAppIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    animStyle: IconAnimStyle = IconAnimStyle.PULSE,
    active: Boolean = true
) {
    if (!active || animStyle == IconAnimStyle.NONE) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = tint,
            modifier = modifier
        )
        return
    }

    val infiniteTransition = rememberInfiniteTransition(label = "animated_app_icon")
    val density = LocalDensity.current

    val animModifier = when (animStyle) {
        IconAnimStyle.PULSE -> {
            val scale by infiniteTransition.animateFloat(
                initialValue = 0.94f,
                targetValue = 1.09f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "icon_pulse"
            )
            Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
        }

        IconAnimStyle.FLOAT -> {
            val offsetDp by infiniteTransition.animateFloat(
                initialValue = -3f,
                targetValue = 3f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "icon_float"
            )
            val offsetPx = with(density) { offsetDp.dp.toPx() }
            Modifier.graphicsLayer {
                translationY = offsetPx
            }
        }

        IconAnimStyle.WIGGLE -> {
            val rotation by infiniteTransition.animateFloat(
                initialValue = -8f,
                targetValue = 8f,
                animationSpec = infiniteRepeatable(
                    animation = keyframes {
                        durationMillis = 2200
                        0f at 0
                        -10f at 160
                        10f at 320
                        -8f at 480
                        6f at 620
                        0f at 760
                        0f at 2200
                    },
                    repeatMode = RepeatMode.Restart
                ),
                label = "icon_wiggle"
            )
            Modifier.graphicsLayer {
                rotationZ = rotation
            }
        }

        IconAnimStyle.SPIN_SLOW -> {
            val rotation by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 4800, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "icon_spin"
            )
            Modifier.graphicsLayer {
                rotationZ = rotation
            }
        }

        IconAnimStyle.HEARTBEAT -> {
            val scale by infiniteTransition.animateFloat(
                initialValue = 1f,
                targetValue = 1.2f,
                animationSpec = infiniteRepeatable(
                    animation = keyframes {
                        durationMillis = 1700
                        1.0f at 0
                        1.18f at 180
                        1.0f at 340
                        1.14f at 500
                        1.0f at 700
                        1.0f at 1700
                    },
                    repeatMode = RepeatMode.Restart
                ),
                label = "icon_heartbeat"
            )
            Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
        }

        IconAnimStyle.BOUNCE_POP -> {
            val hopDp by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = -4f,
                animationSpec = infiniteRepeatable(
                    animation = keyframes {
                        durationMillis = 1800
                        0f at 0
                        -4.5f at 240
                        0f at 480
                        -2f at 620
                        0f at 780
                        0f at 1800
                    },
                    repeatMode = RepeatMode.Restart
                ),
                label = "icon_bounce"
            )
            val hopPx = with(density) { hopDp.dp.toPx() }
            Modifier.graphicsLayer {
                translationY = hopPx
            }
        }

        IconAnimStyle.NONE -> Modifier
    }

    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.then(animModifier)
    )
}

/**
 * Smoothly rotating expand/collapse chevron icon (0 -> 180 degrees via Spring).
 */
@Composable
fun AnimatedChevronIcon(
    expanded: Boolean,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    contentDescription: String? = null
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "chevron_rotation"
    )
    Icon(
        imageVector = Icons.Default.KeyboardArrowDown,
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.graphicsLayer { rotationZ = rotation }
    )
}

/**
 * Tactile spring-physics press scale modifier that preserves standard Material ripple
 * and plays cleanly with any existing `testTag` or accessibility semantics.
 */
fun Modifier.bouncyClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.94f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.52f,
            stiffness = 520f
        ),
        label = "bouncy_click_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Press-bounce scale effect for Material Buttons, Cards, or Surfaces that accept a
 * custom `MutableInteractionSource`.
 */
fun Modifier.pressBounceScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.94f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.52f,
            stiffness = 520f
        ),
        label = "press_bounce_scale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Pulsing radar-style live dot for active badges ("LIVE", "ટર્બો સ્પીડ", "વાલી સુરક્ષા").
 */
@Composable
fun PulsingLiveDot(
    color: Color,
    size: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulsing_live_dot")
    val ringScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_scale"
    )
    val ringAlpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_alpha"
    )

    Box(
        modifier = modifier.size(size * 2.2f),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = ringScale
                    scaleY = ringScale
                    alpha = ringAlpha
                }
                .clip(CircleShape)
                .background(color)
        )
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(color)
        )
    }
}

/**
 * Animated 3-dot wave for Sarthi AI thinking / loading states.
 */
@Composable
fun AnimatedThinkingDots(
    color: Color,
    dotSize: Dp = 7.dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ai_thinking_dots")
    val density = LocalDensity.current

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0..2) {
            val phase by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = keyframes {
                        durationMillis = 900
                        0f at 0
                        1f at (180 + i * 130)
                        0f at (460 + i * 130)
                        0f at 900
                    },
                    repeatMode = RepeatMode.Restart
                ),
                label = "dot_$i"
            )
            val jumpPx = with(density) { (-5f * phase).dp.toPx() }
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .graphicsLayer {
                        translationY = jumpPx
                        scaleX = 0.85f + 0.3f * phase
                        scaleY = 0.85f + 0.3f * phase
                        alpha = 0.45f + 0.55f * phase
                    }
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

/**
 * Crisp staggered entrance wrapper for list cards and hero sections.
 */
@Composable
fun AnimatedEntrance(
    index: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val cappedDelay = min(index, 7) * 38L
        if (cappedDelay > 0L) delay(cappedDelay)
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(animationSpec = tween(260)) +
            slideInVertically(
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                initialOffsetY = { 28 }
            ) +
            scaleIn(
                initialScale = 0.96f,
                animationSpec = tween(260, easing = FastOutSlowInEasing)
            )
    ) {
        content()
    }
}

/**
 * Smooth numeric count-up text for stats, marks, and quiz scores.
 */
@Composable
fun AnimatedCounterText(
    targetValue: Int,
    modifier: Modifier = Modifier,
    prefix: String = "",
    suffix: String = "",
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null
) {
    val animatedVal by animateIntAsState(
        targetValue = targetValue,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "counter_text"
    )
    Text(
        text = "$prefix$animatedVal$suffix",
        style = style,
        color = color,
        fontWeight = fontWeight,
        modifier = modifier
    )
}
