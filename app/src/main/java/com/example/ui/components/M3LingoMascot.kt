package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CobaltSecondaryLight
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.MascotHighlight
import com.example.ui.theme.MascotMintEnd
import com.example.ui.theme.MascotMintStart
import com.example.ui.theme.MascotNavy
import com.example.ui.theme.MascotSpark
import com.example.ui.theme.StreakGold
import com.example.ui.theme.buildFourPointSparkPath
import com.example.ui.theme.buildScallopedCookiePath
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

enum class MascotMood {
    HAPPY,
    CURIOUS,
    CELEBRATING,
    ENCOURAGING,
    THINKING,
    CHESS_MASTER,
    MATH_WIZARD
}

enum class MascotShape(val id: String, val label: String) {
    COOKIE("COOKIE", "Kurabiye"),
    CLOVER("CLOVER", "Yonca"),
    SQUIRCLE("SQUIRCLE", "Yastık"),
    STARBURST("STARBURST", "Yıldız"),
    PILL("PILL", "Kapsül"),
    FLOWER("FLOWER", "Çiçek"),
    SUN("SUN", "Güneş"),
    DIAMOND("DIAMOND", "Elmas"),
    HEXAGON("HEXAGON", "Altıgen"),
    CLOUD("CLOUD", "Bulut"),
    HEART("HEART", "Kalp"),
    DROPLET("DROPLET", "Damla");

    companion object {
        fun fromId(id: String): MascotShape =
            entries.firstOrNull { it.id == id } ?: COOKIE
    }
}

enum class MascotColorTheme(
    val id: String,
    val label: String,
    val topColor: Color,
    val bottomColor: Color,
    val bellyColor: Color,
    val sparkColor: Color
) {
    EMERALD(
        id = "EMERALD",
        label = "Nane",
        topColor = MascotMintStart,
        bottomColor = MascotMintEnd,
        bellyColor = Color(0xFFE3FFF2),
        sparkColor = MascotSpark
    ),
    COBALT(
        id = "COBALT",
        label = "Kobalt",
        topColor = Color(0xFF7B89FF),
        bottomColor = CobaltSecondaryLight,
        bellyColor = Color(0xFFEDF0FF),
        sparkColor = StreakGold
    ),
    TANGERINE(
        id = "TANGERINE",
        label = "Mandalina",
        topColor = Color(0xFFFF9F43),
        bottomColor = Color(0xFFE64827),
        bellyColor = Color(0xFFFFF0E5),
        sparkColor = Color(0xFFFFCF56)
    ),
    BERRY(
        id = "BERRY",
        label = "Frambuaz",
        topColor = Color(0xFFFF6B9D),
        bottomColor = Color(0xFFC92A6D),
        bellyColor = Color(0xFFFFEAF2),
        sparkColor = Color(0xFFFFD166)
    ),
    AMETHYST(
        id = "AMETHYST",
        label = "Lavanta",
        topColor = Color(0xFFB784FF),
        bottomColor = Color(0xFF6C47FF),
        bellyColor = Color(0xFFF3ECFF),
        sparkColor = MascotMintStart
    ),
    SUNSHINE(
        id = "SUNSHINE",
        label = "Güneş",
        topColor = Color(0xFFFFD84D),
        bottomColor = Color(0xFFF59E0B),
        bellyColor = Color(0xFFFFFBE6),
        sparkColor = HeartCrimson
    ),
    TEAL(
        id = "TEAL",
        label = "Turkuaz",
        topColor = Color(0xFF3BE8C8),
        bottomColor = Color(0xFF0A8577),
        bellyColor = Color(0xFFDCFFF8),
        sparkColor = MascotSpark
    ),
    CORAL(
        id = "CORAL",
        label = "Mercan",
        topColor = Color(0xFFFF8A75),
        bottomColor = Color(0xFFE63946),
        bellyColor = Color(0xFFFFEDE9),
        sparkColor = StreakGold
    ),
    SKY(
        id = "SKY",
        label = "Gökyüzü",
        topColor = Color(0xFF67C8FF),
        bottomColor = Color(0xFF1E88E5),
        bellyColor = Color(0xFFE8F6FF),
        sparkColor = Color(0xFFFFD84D)
    ),
    LIME(
        id = "LIME",
        label = "Limon",
        topColor = Color(0xFFB8F23C),
        bottomColor = Color(0xFF65A30D),
        bellyColor = Color(0xFFF3FFE0),
        sparkColor = CobaltSecondaryLight
    ),
    CHERRY(
        id = "CHERRY",
        label = "Kiraz",
        topColor = Color(0xFFFF4D6D),
        bottomColor = Color(0xFFB51742),
        bellyColor = Color(0xFFFFE5EC),
        sparkColor = Color(0xFFFFD166)
    ),
    ROSE_GOLD(
        id = "ROSE_GOLD",
        label = "Gül",
        topColor = Color(0xFFFFA6C1),
        bottomColor = Color(0xFFEC4899),
        bellyColor = Color(0xFFFFF0F5),
        sparkColor = Color(0xFFFFE169)
    ),
    OCEAN(
        id = "OCEAN",
        label = "Okyanus",
        topColor = Color(0xFF38BDF8),
        bottomColor = Color(0xFF1D4ED8),
        bellyColor = Color(0xFFE0F2FE),
        sparkColor = MascotMintStart
    ),
    MANGO(
        id = "MANGO",
        label = "Mango",
        topColor = Color(0xFFFDE047),
        bottomColor = Color(0xFFEA580C),
        bellyColor = Color(0xFFFFF7DC),
        sparkColor = HeartCrimson
    ),
    MATCHA(
        id = "MATCHA",
        label = "Matcha",
        topColor = Color(0xFFA7E97F),
        bottomColor = Color(0xFF3F8F29),
        bellyColor = Color(0xFFF0FCE8),
        sparkColor = Color(0xFFFF9F43)
    ),
    MIDNIGHT(
        id = "MIDNIGHT",
        label = "Gece",
        topColor = Color(0xFF6366F1),
        bottomColor = Color(0xFF1E1B4B),
        bellyColor = Color(0xFFE0E7FF),
        sparkColor = Color(0xFF3BE8C8)
    );

    companion object {
        fun fromId(id: String): MascotColorTheme =
            entries.firstOrNull { it.id == id } ?: EMERALD
    }
}

data class MascotAppearance(
    val shape: MascotShape = MascotShape.COOKIE,
    val colorTheme: MascotColorTheme = MascotColorTheme.EMERALD
) {
    companion object {
        fun fromIds(shapeId: String, colorId: String): MascotAppearance =
            MascotAppearance(
                shape = MascotShape.fromId(shapeId),
                colorTheme = MascotColorTheme.fromId(colorId)
            )
    }
}

val LocalMascotAppearance = compositionLocalOf { MascotAppearance() }

/**
 * M3-Lingo Mascot built strictly from smooth, borderless Material 3 Expressive shapes,
 * customizable across 12 expressive geometric shapes and 16 color themes.
 */
@Composable
fun M3LingoMascot(
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    mood: MascotMood = MascotMood.HAPPY,
    shape: MascotShape = LocalMascotAppearance.current.shape,
    colorTheme: MascotColorTheme = LocalMascotAppearance.current.colorTheme,
    accentColor: Color = colorTheme.sparkColor,
    onTap: (() -> Unit)? = null
) {
    val infiniteTransition = rememberInfiniteTransition(label = "m3_lingo_idle")

    val bobFraction by infiniteTransition.animateFloat(
        initialValue = -0.018f,
        targetValue = 0.018f,
        animationSpec = infiniteRepeatable(
            animation = tween(1550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )

    val tiltAngle by infiniteTransition.animateFloat(
        initialValue = when (mood) {
            MascotMood.CELEBRATING -> -5f
            MascotMood.CURIOUS -> 2f
            else -> -1.5f
        },
        targetValue = when (mood) {
            MascotMood.CELEBRATING -> 5f
            MascotMood.CURIOUS -> 6.5f
            else -> 1.5f
        },
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (mood == MascotMood.CELEBRATING) 580 else 2200,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tilt"
    )

    val waveAngle by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave"
    )

    val sparkPulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "spark"
    )

    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(mood) {
        while (true) {
            delay(3300)
            isBlinking = true
            delay(125)
            isBlinking = false
        }
    }

    var bounceTrigger by remember { mutableStateOf(false) }
    val tapScale by animateFloatAsState(
        targetValue = if (bounceTrigger) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        finishedListener = { bounceTrigger = false },
        label = "tap_scale"
    )

    val bodyTopColor = colorTheme.topColor
    val bodyBottomColor = colorTheme.bottomColor
    val bellyColor = colorTheme.bellyColor

    val clickableModifier = if (onTap != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            role = Role.Button
        ) {
            bounceTrigger = true
            onTap()
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(size)
            .then(clickableModifier)
            .semantics { contentDescription = "M3-Lingo maskotu" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = min(w, h)
            val cx = w * 0.50f
            val cy = h * 0.56f
            val r = s * 0.35f
            val cookieBox = (r / 0.44f)
            val bobPx = h * bobFraction
            val shadowScale = 1f - (bobFraction * 2.5f)

            // Ground shadow pill
            scale(scaleX = shadowScale, scaleY = 1f, pivot = Offset(cx, cy + r * 1.03f)) {
                drawOval(
                    color = MascotNavy.copy(alpha = 0.13f),
                    topLeft = Offset(cx - r * 0.72f, cy + r * 0.96f),
                    size = Size(r * 1.44f, r * 0.18f)
                )
            }

            scale(scaleX = tapScale, scaleY = tapScale, pivot = Offset(cx, cy)) {
                translate(top = bobPx) {
                    rotate(degrees = tiltAngle, pivot = Offset(cx, cy)) {
                        // 1. Soft Pill Feet tucked under the bottom edge
                        drawFeet(cx = cx, cy = cy, r = r)

                        // 2. Tucked Expressive Wing-Nubs (same tonal family as body)
                        drawWingNubs(
                            cx = cx,
                            cy = cy,
                            r = r,
                            shape = shape,
                            mood = mood,
                            waveAngle = waveAngle,
                            color = bodyBottomColor
                        )

                        // 3. Main Expressive M3 Cushion Body (supports 5 shapes)
                        val bodyPath = buildMascotBodyPath(shape = shape, boxSize = cookieBox, r = r)
                        val bodyOriginX = cx - cookieBox / 2f
                        val bodyOriginY = cy - cookieBox / 2f

                        translate(left = bodyOriginX, top = bodyOriginY) {
                            drawPath(
                                path = bodyPath,
                                brush = Brush.radialGradient(
                                    colors = listOf(bodyTopColor, bodyBottomColor),
                                    center = Offset(cookieBox * 0.40f, cookieBox * 0.34f),
                                    radius = cookieBox * 0.72f
                                )
                            )

                            clipPath(bodyPath) {
                                // Soft top ambient highlight
                                drawOval(
                                    color = Color.White.copy(alpha = 0.24f),
                                    topLeft = Offset(cookieBox * 0.16f, cookieBox * 0.04f),
                                    size = Size(cookieBox * 0.68f, cookieBox * 0.30f)
                                )
                                // Subtle bottom shading for 3D plush feel
                                drawOval(
                                    color = MascotNavy.copy(alpha = 0.10f),
                                    topLeft = Offset(cookieBox * 0.12f, cookieBox * 0.78f),
                                    size = Size(cookieBox * 0.76f, cookieBox * 0.32f)
                                )
                            }
                        }

                        // 4. Inner Belly Shield (strictly inside lower half of body)
                        val bellyW = when (shape) {
                            MascotShape.PILL -> r * 0.94f
                            MascotShape.HEART -> r * 0.86f
                            MascotShape.DIAMOND -> r * 0.92f
                            else -> r * 1.04f
                        }
                        val bellyH = if (shape == MascotShape.HEART) r * 0.48f else r * 0.54f
                        val bellyTop = cy + r * 0.22f
                        drawRoundRect(
                            color = bellyColor.copy(alpha = 0.94f),
                            topLeft = Offset(cx - bellyW / 2f, bellyTop),
                            size = Size(bellyW, bellyH),
                            cornerRadius = CornerRadius(bellyW * 0.48f, bellyH * 0.50f)
                        )
                        // Mini M3 4-point spark emblem on chest
                        val chestSparkSize = Size(r * 0.28f, r * 0.28f)
                        val chestSpark = buildFourPointSparkPath(chestSparkSize, innerRatio = 0.32f)
                        translate(
                            left = cx - chestSparkSize.width / 2f,
                            top = bellyTop + (bellyH - chestSparkSize.height) * 0.52f
                        ) {
                            drawPath(
                                path = chestSpark,
                                color = if (mood == MascotMood.CELEBRATING) StreakGold else bodyBottomColor
                            )
                        }

                        // 5. Top Crest (seated cleanly onto top of selected body shape)
                        val topAttachFactor = when (shape) {
                            MascotShape.CLOVER -> 0.89f
                            MascotShape.SQUIRCLE -> 0.95f
                            MascotShape.PILL -> 0.99f
                            MascotShape.STARBURST -> 0.97f
                            MascotShape.COOKIE -> 0.98f
                            MascotShape.FLOWER -> 1.02f
                            MascotShape.SUN -> 1.00f
                            MascotShape.DIAMOND -> 1.04f
                            MascotShape.HEXAGON -> 1.01f
                            MascotShape.CLOUD -> 0.96f
                            MascotShape.HEART -> 0.70f
                            MascotShape.DROPLET -> 1.02f
                        }
                        drawTopCrest(
                            cx = cx,
                            topY = cy - r * topAttachFactor,
                            r = r,
                            mood = mood,
                            accentColor = accentColor,
                            sparkPulse = sparkPulse,
                            bodyTopColor = bodyTopColor
                        )

                        // 6. Face (High-contrast eyes, rosy cheeks, expressive mouth, glasses)
                        drawFace(
                            cx = cx,
                            cy = cy,
                            r = r,
                            mood = mood,
                            isBlinking = isBlinking
                        )

                        // 7. Floating Mood Accents
                        drawMoodAccents(
                            cx = cx,
                            cy = cy,
                            r = r,
                            mood = mood,
                            accentColor = accentColor,
                            pulse = sparkPulse
                        )
                    }
                }
            }
        }
    }
}

fun buildMascotBodyPath(shape: MascotShape, boxSize: Float, r: Float): Path {
    val cx = boxSize / 2f
    val cy = boxSize / 2f
    return when (shape) {
        MascotShape.COOKIE -> buildScallopedCookiePath(
            size = Size(boxSize, boxSize),
            lobes = 8,
            lobeDepth = 0.046f,
            rotationOffsetRad = 0f
        )
        MascotShape.CLOVER -> buildScallopedCookiePath(
            size = Size(boxSize, boxSize),
            lobes = 4,
            lobeDepth = 0.088f,
            rotationOffsetRad = (Math.PI / 4.0).toFloat()
        )
        MascotShape.STARBURST -> buildScallopedCookiePath(
            size = Size(boxSize, boxSize),
            lobes = 10,
            lobeDepth = 0.062f,
            rotationOffsetRad = 0f
        )
        MascotShape.FLOWER -> buildScallopedCookiePath(
            size = Size(boxSize, boxSize),
            lobes = 6,
            lobeDepth = 0.112f,
            rotationOffsetRad = (Math.PI / 6.0).toFloat()
        )
        MascotShape.SUN -> buildScallopedCookiePath(
            size = Size(boxSize, boxSize),
            lobes = 12,
            lobeDepth = 0.080f,
            rotationOffsetRad = 0f
        )
        MascotShape.SQUIRCLE -> Path().apply {
            val half = r * 0.96f
            addRoundRect(
                RoundRect(
                    left = cx - half,
                    top = cy - half,
                    right = cx + half,
                    bottom = cy + half,
                    cornerRadius = CornerRadius(r * 0.62f, r * 0.62f)
                )
            )
        }
        MascotShape.PILL -> Path().apply {
            val halfW = r * 0.88f
            val halfH = r * 1.00f
            addRoundRect(
                RoundRect(
                    left = cx - halfW,
                    top = cy - halfH,
                    right = cx + halfW,
                    bottom = cy + halfH,
                    cornerRadius = CornerRadius(halfW, halfW)
                )
            )
        }
        MascotShape.DIAMOND -> Path().apply {
            val rx = r * 1.12f
            val ry = r * 1.08f
            val steps = 72
            val exp = 1.34
            for (i in 0..steps) {
                val t = (i.toFloat() / steps) * (2f * Math.PI.toFloat())
                val cosT = cos(t)
                val sinT = sin(t)
                val x = cx + rx * sign(cosT) * abs(cosT).toDouble().pow(exp).toFloat()
                val y = cy + ry * sign(sinT) * abs(sinT).toDouble().pow(exp).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        MascotShape.HEXAGON -> Path().apply {
            val hexR = r * 1.05f
            val pts = List(6) { k ->
                val angle = (-Math.PI / 2.0) + k * (Math.PI / 3.0)
                Offset(
                    cx + hexR * cos(angle).toFloat(),
                    cy + hexR * sin(angle).toFloat()
                )
            }
            val roundFrac = 0.24f
            for (i in pts.indices) {
                val prev = pts[(i + 5) % 6]
                val curr = pts[i]
                val next = pts[(i + 1) % 6]
                val start = Offset(
                    curr.x + (prev.x - curr.x) * roundFrac,
                    curr.y + (prev.y - curr.y) * roundFrac
                )
                val end = Offset(
                    curr.x + (next.x - curr.x) * roundFrac,
                    curr.y + (next.y - curr.y) * roundFrac
                )
                if (i == 0) moveTo(start.x, start.y) else lineTo(start.x, start.y)
                quadraticTo(curr.x, curr.y, end.x, end.y)
            }
            close()
        }
        MascotShape.CLOUD -> Path().apply {
            // Smooth 6-puff symmetrical expressive cloud silhouette
            moveTo(cx, cy - r * 0.96f)
            cubicTo(cx + r * 0.34f, cy - r * 1.00f, cx + r * 0.60f, cy - r * 0.78f, cx + r * 0.62f, cy - r * 0.56f)
            cubicTo(cx + r * 0.96f, cy - r * 0.58f, cx + r * 1.14f, cy - r * 0.24f, cx + r * 1.04f, cy + r * 0.06f)
            cubicTo(cx + r * 1.16f, cy + r * 0.44f, cx + r * 0.92f, cy + r * 0.86f, cx + r * 0.52f, cy + r * 0.88f)
            cubicTo(cx + r * 0.24f, cy + r * 0.98f, cx - r * 0.24f, cy + r * 0.98f, cx - r * 0.52f, cy + r * 0.88f)
            cubicTo(cx - r * 0.92f, cy + r * 0.86f, cx - r * 1.16f, cy + r * 0.44f, cx - r * 1.04f, cy + r * 0.06f)
            cubicTo(cx - r * 1.14f, cy - r * 0.24f, cx - r * 0.96f, cy - r * 0.58f, cx - r * 0.62f, cy - r * 0.56f)
            cubicTo(cx - r * 0.60f, cy - r * 0.78f, cx - r * 0.34f, cy - r * 1.00f, cx, cy - r * 0.96f)
            close()
        }
        MascotShape.HEART -> Path().apply {
            // Wide, plump M3 Expressive heart so eyes and belly fit cleanly
            moveTo(cx, cy - r * 0.68f)
            cubicTo(cx + r * 0.24f, cy - r * 1.06f, cx + r * 0.86f, cy - r * 1.04f, cx + r * 1.04f, cy - r * 0.46f)
            cubicTo(cx + r * 1.16f, cy + r * 0.04f, cx + r * 0.82f, cy + r * 0.66f, cx + r * 0.16f, cy + r * 0.92f)
            quadraticTo(cx, cy + r * 0.98f, cx - r * 0.16f, cy + r * 0.92f)
            cubicTo(cx - r * 0.82f, cy + r * 0.66f, cx - r * 1.16f, cy + r * 0.04f, cx - r * 1.04f, cy - r * 0.46f)
            cubicTo(cx - r * 0.86f, cy - r * 1.04f, cx - r * 0.24f, cy - r * 1.06f, cx, cy - r * 0.68f)
            close()
        }
        MascotShape.DROPLET -> Path().apply {
            // Cozy plump water droplet / M3 organic teardrop
            moveTo(cx, cy - r * 1.04f)
            cubicTo(cx + r * 0.36f, cy - r * 1.02f, cx + r * 0.84f, cy - r * 0.46f, cx + r * 0.98f, cy + r * 0.04f)
            cubicTo(cx + r * 1.10f, cy + r * 0.56f, cx + r * 0.74f, cy + r * 0.96f, cx, cy + r * 0.96f)
            cubicTo(cx - r * 0.74f, cy + r * 0.96f, cx - r * 1.10f, cy + r * 0.56f, cx - r * 0.98f, cy + r * 0.04f)
            cubicTo(cx - r * 0.84f, cy - r * 0.46f, cx - r * 0.36f, cy - r * 1.02f, cx, cy - r * 1.04f)
            close()
        }
    }
}

private fun DrawScope.drawFeet(cx: Float, cy: Float, r: Float) {
    val footW = r * 0.38f
    val footH = r * 0.21f
    val footY = cy + r * 0.80f
    val leftFootX = cx - r * 0.36f
    val rightFootX = cx + r * 0.36f

    val footBrush = Brush.verticalGradient(listOf(Color(0xFFFF9F43), Color(0xFFFF6B35)))

    rotate(degrees = -8f, pivot = Offset(leftFootX, footY + footH / 2f)) {
        drawRoundRect(
            brush = footBrush,
            topLeft = Offset(leftFootX - footW / 2f, footY),
            size = Size(footW, footH),
            cornerRadius = CornerRadius(footH / 2f, footH / 2f)
        )
    }
    rotate(degrees = 8f, pivot = Offset(rightFootX, footY + footH / 2f)) {
        drawRoundRect(
            brush = footBrush,
            topLeft = Offset(rightFootX - footW / 2f, footY),
            size = Size(footW, footH),
            cornerRadius = CornerRadius(footH / 2f, footH / 2f)
        )
    }
}

private fun DrawScope.drawWingNubs(
    cx: Float,
    cy: Float,
    r: Float,
    shape: MascotShape,
    mood: MascotMood,
    waveAngle: Float,
    color: Color
) {
    val nubW = r * 0.34f
    val nubH = r * 0.52f
    val nubY = cy + r * 0.02f
    val reach = when (shape) {
        MascotShape.PILL -> r * 0.96f
        MascotShape.HEART -> r * 0.98f
        MascotShape.CLOUD -> r * 1.08f
        else -> r * 1.04f
    }

    val leftRot = when (mood) {
        MascotMood.CELEBRATING -> 125f + waveAngle * 0.5f
        MascotMood.ENCOURAGING -> 40f
        else -> 24f
    }
    val rightRot = when (mood) {
        MascotMood.CELEBRATING -> -125f - waveAngle * 0.5f
        MascotMood.THINKING -> -42f
        else -> -24f - waveAngle * 0.7f
    }

    rotate(degrees = leftRot, pivot = Offset(cx - reach * 0.77f, nubY + nubH * 0.25f)) {
        drawRoundRect(
            color = color,
            topLeft = Offset(cx - reach, nubY),
            size = Size(nubW, nubH),
            cornerRadius = CornerRadius(nubW / 2f, nubW / 2f)
        )
    }

    rotate(degrees = rightRot, pivot = Offset(cx + reach * 0.77f, nubY + nubH * 0.25f)) {
        drawRoundRect(
            color = color,
            topLeft = Offset(cx + reach - nubW, nubY),
            size = Size(nubW, nubH),
            cornerRadius = CornerRadius(nubW / 2f, nubW / 2f)
        )
    }
}

private fun DrawScope.drawTopCrest(
    cx: Float,
    topY: Float,
    r: Float,
    mood: MascotMood,
    accentColor: Color,
    sparkPulse: Float,
    bodyTopColor: Color
) {
    if (mood == MascotMood.CHESS_MASTER) {
        val crownPath = Path().apply {
            moveTo(cx - r * 0.34f, topY + r * 0.14f)
            lineTo(cx - r * 0.40f, topY - r * 0.22f)
            lineTo(cx - r * 0.16f, topY - r * 0.04f)
            lineTo(cx, topY - r * 0.30f)
            lineTo(cx + r * 0.16f, topY - r * 0.04f)
            lineTo(cx + r * 0.40f, topY - r * 0.22f)
            lineTo(cx + r * 0.34f, topY + r * 0.14f)
            close()
        }
        drawPath(
            path = crownPath,
            brush = Brush.verticalGradient(listOf(Color(0xFFFFE169), StreakGold))
        )
        listOf(
            Offset(cx - r * 0.40f, topY - r * 0.23f),
            Offset(cx, topY - r * 0.31f),
            Offset(cx + r * 0.40f, topY - r * 0.23f)
        ).forEach { tip ->
            drawCircle(color = MascotSpark, radius = r * 0.055f, center = tip)
        }
    } else {
        rotate(degrees = -28f, pivot = Offset(cx, topY + r * 0.08f)) {
            drawRoundRect(
                color = bodyTopColor,
                topLeft = Offset(cx - r * 0.10f, topY - r * 0.22f),
                size = Size(r * 0.18f, r * 0.32f),
                cornerRadius = CornerRadius(r * 0.09f, r * 0.09f)
            )
        }
        rotate(degrees = 28f, pivot = Offset(cx, topY + r * 0.08f)) {
            drawRoundRect(
                color = bodyTopColor,
                topLeft = Offset(cx - r * 0.08f, topY - r * 0.22f),
                size = Size(r * 0.18f, r * 0.32f),
                cornerRadius = CornerRadius(r * 0.09f, r * 0.09f)
            )
        }
        val sparkSize = Size(r * 0.46f, r * 0.46f)
        val sparkPath = buildFourPointSparkPath(sparkSize, innerRatio = 0.32f)
        val crestColor = when (mood) {
            MascotMood.CELEBRATING -> StreakGold
            MascotMood.THINKING -> Color(0xFFFFCA3A)
            else -> accentColor
        }
        translate(left = cx - sparkSize.width / 2f, top = topY - sparkSize.height * 0.72f) {
            scale(scale = sparkPulse, pivot = Offset(sparkSize.width / 2f, sparkSize.height / 2f)) {
                drawPath(path = sparkPath, color = crestColor)
                drawCircle(
                    color = Color.White.copy(alpha = 0.75f),
                    radius = r * 0.045f,
                    center = Offset(sparkSize.width * 0.44f, sparkSize.height * 0.42f)
                )
            }
        }
    }
}

private fun DrawScope.drawFace(
    cx: Float,
    cy: Float,
    r: Float,
    mood: MascotMood,
    isBlinking: Boolean
) {
    val leftEyeX = cx - r * 0.31f
    val rightEyeX = cx + r * 0.31f
    val eyeY = cy - r * 0.26f
    val eyeRx = r * 0.21f
    val eyeRy = r * 0.23f

    val cheekW = r * 0.24f
    val cheekH = r * 0.115f
    val cheekY = cy + r * 0.02f
    drawRoundRect(
        color = Color(0xFFFF758F).copy(alpha = 0.44f),
        topLeft = Offset(cx - r * 0.60f, cheekY),
        size = Size(cheekW, cheekH),
        cornerRadius = CornerRadius(cheekH / 2f, cheekH / 2f)
    )
    drawRoundRect(
        color = Color(0xFFFF758F).copy(alpha = 0.44f),
        topLeft = Offset(cx + r * 0.60f - cheekW, cheekY),
        size = Size(cheekW, cheekH),
        cornerRadius = CornerRadius(cheekH / 2f, cheekH / 2f)
    )

    when {
        mood == MascotMood.CELEBRATING -> {
            val arcStroke = Stroke(width = r * 0.085f, cap = StrokeCap.Round)
            listOf(leftEyeX, rightEyeX).forEach { ex ->
                val arc = Path().apply {
                    moveTo(ex - eyeRx * 0.78f, eyeY + eyeRy * 0.15f)
                    quadraticTo(ex, eyeY - eyeRy * 0.85f, ex + eyeRx * 0.78f, eyeY + eyeRy * 0.15f)
                }
                drawPath(arc, color = MascotNavy, style = arcStroke)
            }
        }
        isBlinking -> {
            val blinkStroke = Stroke(width = r * 0.075f, cap = StrokeCap.Round)
            listOf(leftEyeX, rightEyeX).forEach { ex ->
                val arc = Path().apply {
                    moveTo(ex - eyeRx * 0.78f, eyeY)
                    quadraticTo(ex, eyeY + eyeRy * 0.28f, ex + eyeRx * 0.78f, eyeY)
                }
                drawPath(arc, color = MascotNavy, style = blinkStroke)
            }
        }
        else -> {
            val gazeX = when (mood) {
                MascotMood.THINKING -> r * 0.055f
                MascotMood.CURIOUS -> -r * 0.04f
                else -> 0f
            }
            val gazeY = if (mood == MascotMood.THINKING) -r * 0.05f else 0f
            val rightScale = if (mood == MascotMood.CURIOUS) 1.12f else 1f

            drawBorderlessEye(leftEyeX, eyeY, eyeRx, eyeRy, gazeX + r * 0.015f, gazeY)
            drawBorderlessEye(rightEyeX, eyeY, eyeRx * rightScale, eyeRy * rightScale, gazeX - r * 0.015f, gazeY)

            if (mood == MascotMood.CURIOUS || mood == MascotMood.THINKING) {
                val browStroke = r * 0.065f
                drawLine(
                    color = MascotNavy,
                    start = Offset(rightEyeX - eyeRx * 0.65f, eyeY - eyeRy * 1.25f),
                    end = Offset(rightEyeX + eyeRx * 0.65f, eyeY - eyeRy * 1.40f),
                    strokeWidth = browStroke,
                    cap = StrokeCap.Round
                )
            } else if (mood == MascotMood.CHESS_MASTER) {
                val browStroke = r * 0.065f
                drawLine(
                    color = MascotNavy,
                    start = Offset(leftEyeX - eyeRx * 0.65f, eyeY - eyeRy * 1.28f),
                    end = Offset(leftEyeX + eyeRx * 0.60f, eyeY - eyeRy * 1.08f),
                    strokeWidth = browStroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = MascotNavy,
                    start = Offset(rightEyeX - eyeRx * 0.60f, eyeY - eyeRy * 1.08f),
                    end = Offset(rightEyeX + eyeRx * 0.65f, eyeY - eyeRy * 1.28f),
                    strokeWidth = browStroke,
                    cap = StrokeCap.Round
                )
            }
        }
    }

    if (mood == MascotMood.MATH_WIZARD) {
        val glassR = eyeRx * 1.25f
        val frameStroke = Stroke(width = r * 0.062f, cap = StrokeCap.Round)
        drawCircle(color = Color.White.copy(alpha = 0.16f), radius = glassR, center = Offset(leftEyeX, eyeY))
        drawCircle(color = Color.White.copy(alpha = 0.16f), radius = glassR, center = Offset(rightEyeX, eyeY))
        drawCircle(color = MascotNavy, radius = glassR, center = Offset(leftEyeX, eyeY), style = frameStroke)
        drawCircle(color = MascotNavy, radius = glassR, center = Offset(rightEyeX, eyeY), style = frameStroke)
        drawLine(
            color = MascotNavy,
            start = Offset(leftEyeX + glassR, eyeY - r * 0.01f),
            end = Offset(rightEyeX - glassR, eyeY - r * 0.01f),
            strokeWidth = r * 0.062f,
            cap = StrokeCap.Round
        )
    }

    val mouthY = cy + r * 0.02f
    val mouthStroke = Stroke(width = r * 0.072f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    when (mood) {
        MascotMood.CELEBRATING, MascotMood.HAPPY -> {
            val smileFill = Path().apply {
                moveTo(cx - r * 0.18f, mouthY)
                quadraticTo(cx, mouthY + r * 0.24f, cx + r * 0.18f, mouthY)
                close()
            }
            drawPath(smileFill, color = MascotNavy)
            clipPath(smileFill) {
                drawOval(
                    color = Color(0xFFFF6B7A),
                    topLeft = Offset(cx - r * 0.10f, mouthY + r * 0.065f),
                    size = Size(r * 0.20f, r * 0.12f)
                )
            }
        }
        MascotMood.CURIOUS -> {
            drawOval(
                color = MascotNavy,
                topLeft = Offset(cx - r * 0.07f, mouthY),
                size = Size(r * 0.14f, r * 0.13f)
            )
            drawCircle(
                color = Color(0xFFFF6B7A),
                radius = r * 0.038f,
                center = Offset(cx, mouthY + r * 0.08f)
            )
        }
        MascotMood.THINKING -> {
            val wavy = Path().apply {
                moveTo(cx - r * 0.13f, mouthY + r * 0.05f)
                quadraticTo(cx - r * 0.04f, mouthY + r * 0.01f, cx + r * 0.04f, mouthY + r * 0.05f)
                quadraticTo(cx + r * 0.10f, mouthY + r * 0.08f, cx + r * 0.15f, mouthY + r * 0.03f)
            }
            drawPath(wavy, color = MascotNavy, style = mouthStroke)
        }
        else -> {
            val gentleSmile = Path().apply {
                moveTo(cx - r * 0.16f, mouthY + r * 0.01f)
                quadraticTo(cx, mouthY + r * 0.17f, cx + r * 0.16f, mouthY + r * 0.01f)
            }
            drawPath(gentleSmile, color = MascotNavy, style = mouthStroke)
        }
    }
}

private fun DrawScope.drawBorderlessEye(
    ex: Float,
    ey: Float,
    rx: Float,
    ry: Float,
    gazeX: Float,
    gazeY: Float
) {
    drawOval(
        color = MascotNavy.copy(alpha = 0.12f),
        topLeft = Offset(ex - rx, ey - ry + ry * 0.08f),
        size = Size(rx * 2f, ry * 2f)
    )
    drawOval(
        color = Color.White,
        topLeft = Offset(ex - rx, ey - ry),
        size = Size(rx * 2f, ry * 2f)
    )
    val irisR = rx * 0.65f
    val irisCenter = Offset(ex + gazeX, ey + ry * 0.05f + gazeY)
    drawCircle(color = MascotNavy, radius = irisR, center = irisCenter)
    drawCircle(
        color = Color.White,
        radius = irisR * 0.36f,
        center = Offset(irisCenter.x - irisR * 0.30f, irisCenter.y - irisR * 0.32f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.88f),
        radius = irisR * 0.15f,
        center = Offset(irisCenter.x + irisR * 0.34f, irisCenter.y + irisR * 0.30f)
    )
}

private fun DrawScope.drawMoodAccents(
    cx: Float,
    cy: Float,
    r: Float,
    mood: MascotMood,
    accentColor: Color,
    pulse: Float
) {
    when (mood) {
        MascotMood.CELEBRATING -> {
            val miniSpark = buildFourPointSparkPath(Size(r * 0.28f, r * 0.28f))
            translate(left = cx - r * 1.24f, top = cy - r * 0.92f) {
                scale(scale = pulse, pivot = Offset(r * 0.14f, r * 0.14f)) {
                    drawPath(miniSpark, color = StreakGold)
                }
            }
            translate(left = cx + r * 0.96f, top = cy - r * 0.94f) {
                scale(scale = pulse, pivot = Offset(r * 0.14f, r * 0.14f)) {
                    drawPath(miniSpark, color = accentColor)
                }
            }
            drawCircle(color = HeartCrimson.copy(alpha = 0.85f), radius = r * 0.065f, center = Offset(cx - r * 1.15f, cy - r * 0.42f))
            drawCircle(color = StreakGold.copy(alpha = 0.90f), radius = r * 0.065f, center = Offset(cx + r * 1.15f, cy - r * 0.42f))
        }
        MascotMood.THINKING -> {
            drawCircle(color = Color.White.copy(alpha = 0.92f), radius = r * 0.06f, center = Offset(cx + r * 0.92f, cy - r * 0.68f))
            drawCircle(color = Color.White.copy(alpha = 0.92f), radius = r * 0.095f, center = Offset(cx + r * 1.10f, cy - r * 0.90f))
        }
        MascotMood.MATH_WIZARD -> {
            val px = cx + r * 1.05f
            val py = cy - r * 0.82f
            val arm = r * 0.10f * pulse
            drawLine(color = StreakGold, start = Offset(px - arm, py), end = Offset(px + arm, py), strokeWidth = r * 0.06f, cap = StrokeCap.Round)
            drawLine(color = StreakGold, start = Offset(px, py - arm), end = Offset(px, py + arm), strokeWidth = r * 0.06f, cap = StrokeCap.Round)
        }
        MascotMood.ENCOURAGING -> {
            val miniSpark = buildFourPointSparkPath(Size(r * 0.24f, r * 0.24f))
            translate(left = cx + r * 0.94f, top = cy - r * 0.84f) {
                scale(scale = pulse, pivot = Offset(r * 0.12f, r * 0.12f)) {
                    drawPath(miniSpark, color = HeartCrimson)
                }
            }
        }
        else -> {
            val miniSpark = buildFourPointSparkPath(Size(r * 0.22f, r * 0.22f))
            translate(left = cx + r * 0.94f, top = cy - r * 0.84f) {
                scale(scale = pulse, pivot = Offset(r * 0.11f, r * 0.11f)) {
                    drawPath(miniSpark, color = StreakGold)
                }
            }
        }
    }
}
