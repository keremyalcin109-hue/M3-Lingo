package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CookieExpressiveShape
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

object ExpressiveMotion {
    val spatialFast = spring<Float>(
        dampingRatio = 0.62f,
        stiffness = 700f
    )
    val spatialDefault = spring<Float>(
        dampingRatio = 0.68f,
        stiffness = Spring.StiffnessMediumLow
    )
    val spatialBouncy = spring<Float>(
        dampingRatio = 0.52f,
        stiffness = 480f
    )
}

/**
 * Tactile Material 3 Expressive spring press feedback for interactive elements.
 */
fun Modifier.expressivePress(
    enabled: Boolean = true,
    pressedScale: Float = 0.96f
): Modifier = composed {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = ExpressiveMotion.spatialFast,
        label = "expressive_press_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(enabled) {
            if (!enabled) return@pointerInput
            awaitPointerEventScope {
                while (true) {
                    awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    waitForUpOrCancellation()
                    isPressed = false
                }
            }
        }
}

/**
 * Holds visual pressed state briefly (~115ms) so even quick taps clearly show
 * the M3 Expressive pill-to-rectangle morph before springing back.
 */
@Composable
fun rememberExpressivePressState(
    interactionSource: MutableInteractionSource
): Boolean {
    val rawPressed by interactionSource.collectIsPressedAsState()
    var visualPressed by remember { mutableStateOf(false) }
    LaunchedEffect(rawPressed) {
        if (rawPressed) {
            visualPressed = true
        } else if (visualPressed) {
            delay(115)
            visualPressed = false
        }
    }
    return visualPressed
}

/**
 * Material 3 Expressive morphing shape: pill when resting -> rounded rectangle when pressed.
 */
@Composable
fun rememberExpressiveMorphShape(
    interactionSource: MutableInteractionSource,
    defaultRadius: Dp = 28.dp,
    pressedRadius: Dp = 10.dp
): RoundedCornerShape {
    val isPressed = rememberExpressivePressState(interactionSource)
    val corner by animateDpAsState(
        targetValue = if (isPressed) pressedRadius else defaultRadius,
        animationSpec = if (isPressed) {
            spring(dampingRatio = 0.85f, stiffness = 1100f)
        } else {
            spring(dampingRatio = 0.54f, stiffness = 460f)
        },
        label = "expressive_press_morph_corner"
    )
    return RoundedCornerShape(corner)
}

/**
 * Animated corner radius helper for M3 Expressive shape-morphing toggles, cards & press states.
 */
@Composable
fun rememberExpressiveCornerRadius(
    selected: Boolean,
    pressed: Boolean = false,
    unselectedRadius: Dp = 20.dp,
    selectedRadius: Dp = 28.dp,
    pressedRadius: Dp = 10.dp
): RoundedCornerShape {
    val target = when {
        pressed -> pressedRadius
        selected -> selectedRadius
        else -> unselectedRadius
    }
    val corner by animateDpAsState(
        targetValue = target,
        animationSpec = if (pressed) {
            spring(dampingRatio = 0.85f, stiffness = 1100f)
        } else {
            spring(dampingRatio = 0.56f, stiffness = 480f)
        },
        label = "expressive_corner"
    )
    return RoundedCornerShape(corner)
}

@Composable
fun ExpressiveButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    defaultRadius: Dp = 28.dp,
    pressedRadius: Dp = 10.dp,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    elevation: ButtonElevation? = ButtonDefaults.buttonElevation(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed = rememberExpressivePressState(interactionSource)
    val shape = rememberExpressiveMorphShape(interactionSource, defaultRadius, pressedRadius)
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = ExpressiveMotion.spatialFast,
        label = "expressive_btn_scale"
    )
    Button(
        onClick = onClick,
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        enabled = enabled,
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = border,
        contentPadding = contentPadding,
        interactionSource = interactionSource,
        content = content
    )
}

@Composable
fun ExpressiveFilledTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    defaultRadius: Dp = 28.dp,
    pressedRadius: Dp = 10.dp,
    colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
    elevation: ButtonElevation? = ButtonDefaults.filledTonalButtonElevation(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed = rememberExpressivePressState(interactionSource)
    val shape = rememberExpressiveMorphShape(interactionSource, defaultRadius, pressedRadius)
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = ExpressiveMotion.spatialFast,
        label = "expressive_tonal_btn_scale"
    )
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        enabled = enabled,
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = border,
        contentPadding = contentPadding,
        interactionSource = interactionSource,
        content = content
    )
}

@Composable
fun ExpressiveOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    defaultRadius: Dp = 28.dp,
    pressedRadius: Dp = 10.dp,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = ButtonDefaults.outlinedButtonBorder(enabled),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed = rememberExpressivePressState(interactionSource)
    val shape = rememberExpressiveMorphShape(interactionSource, defaultRadius, pressedRadius)
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = ExpressiveMotion.spatialFast,
        label = "expressive_outlined_btn_scale"
    )
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        enabled = enabled,
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = border,
        contentPadding = contentPadding,
        interactionSource = interactionSource,
        content = content
    )
}

/**
 * Material 3 Expressive Wavy Progress Indicator with smooth animated sine wave
 * and rounded stop indicator dot.
 */
@Composable
fun ExpressiveWavyProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    height: Dp = 14.dp,
    waveAmplitude: Dp = 2.6.dp
) {
    val clamped = progress.coerceIn(0f, 1f)
    val transition = rememberInfiniteTransition(label = "wavy_progress")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val strokePx = (height.toPx() * 0.34f).coerceAtLeast(4f)
        val ampPx = waveAmplitude.toPx().coerceAtMost((size.height - strokePx) * 0.45f)
        val centerY = size.height / 2f
        val startX = strokePx / 2f
        val endX = (size.width - strokePx / 2f).coerceAtLeast(startX + 1f)
        val totalLen = endX - startX
        val activeEndX = startX + totalLen * clamped

        // Inactive remainder track
        val trackStartX = (activeEndX + strokePx * 0.9f).coerceAtMost(endX)
        if (trackStartX < endX) {
            drawLine(
                color = trackColor,
                start = Offset(trackStartX, centerY),
                end = Offset(endX, centerY),
                strokeWidth = strokePx * 0.82f,
                cap = StrokeCap.Round
            )
        } else if (clamped <= 0.01f) {
            drawLine(
                color = trackColor,
                start = Offset(startX, centerY),
                end = Offset(endX, centerY),
                strokeWidth = strokePx * 0.82f,
                cap = StrokeCap.Round
            )
        }

        // Stop indicator dot at the end of the track (signature M3 Expressive detail)
        if (clamped < 0.98f) {
            drawCircle(
                color = color.copy(alpha = 0.72f),
                radius = strokePx * 0.44f,
                center = Offset(endX, centerY)
            )
        }

        // Wavy active segment
        if (clamped > 0.01f) {
            val activeLen = activeEndX - startX
            val path = Path()
            val stepPx = 4f
            val wavelengthPx = 28.dp.toPx().coerceAtLeast(16f)
            val steps = (activeLen / stepPx).toInt().coerceAtLeast(2)
            for (i in 0..steps) {
                val frac = i.toFloat() / steps
                val x = startX + activeLen * frac
                val edgeTaper = when {
                    frac < 0.08f -> frac / 0.08f
                    frac > 0.92f -> (1f - frac) / 0.08f
                    else -> 1f
                }
                val y = centerY + sin((x / wavelengthPx) * (2f * PI).toFloat() - phase) * ampPx * edgeTaper
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(
                    width = strokePx,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}

/**
 * Wraps any Material icon inside an Expressive geometric shape badge.
 */
@Composable
fun ExpressiveShapeIconBadge(
    icon: ImageVector,
    contentDescription: String?,
    containerColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    shape: Shape = CookieExpressiveShape(lobes = 8, lobeDepth = 0.09f)
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Decorative softly-rotating M3 Expressive geometric halo for mascots & celebration views.
 */
@Composable
fun ExpressiveHaloBox(
    haloColor: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    shape: Shape = CookieExpressiveShape(lobes = 10, lobeDepth = 0.08f),
    content: @Composable BoxScope.() -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "expressive_halo")
    val rotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_rotation"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_pulse"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = pulse
                    scaleY = pulse
                }
                .rotate(rotation)
                .clip(shape)
                .background(haloColor)
        )
        content()
    }
}
