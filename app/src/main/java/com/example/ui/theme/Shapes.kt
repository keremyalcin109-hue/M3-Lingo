package com.example.ui.theme

import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

val M3LingoShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(40.dp)
)

/**
 * Material 3 Expressive scalloped "Cookie / Flower" shape path builder.
 */
fun buildScallopedCookiePath(
    size: Size,
    lobes: Int = 8,
    lobeDepth: Float = 0.11f,
    rotationOffsetRad: Float = 0f
): Path {
    val path = Path()
    val cx = size.width / 2f
    val cy = size.height / 2f
    val baseRadius = min(size.width, size.height) * 0.44f
    val steps = lobes * 24

    for (i in 0..steps) {
        val t = (i.toFloat() / steps) * (2f * PI.toFloat())
        val angle = t + rotationOffsetRad
        val wave = (cos(lobes * t) + 1f) * 0.5f
        val r = baseRadius * (1f - lobeDepth + lobeDepth * wave * 2f * 0.7f)
        val x = cx + r * cos(angle)
        val y = cy + r * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

/**
 * Material 3 Expressive 4-point Sparkle path builder.
 */
fun buildFourPointSparkPath(size: Size, innerRatio: Float = 0.28f): Path {
    val path = Path()
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = min(size.width, size.height) * 0.48f
    val inner = r * innerRatio

    path.moveTo(cx, cy - r)
    path.quadraticTo(cx + inner * 0.4f, cy - inner * 0.4f, cx + r, cy)
    path.quadraticTo(cx + inner * 0.4f, cy + inner * 0.4f, cx, cy + r)
    path.quadraticTo(cx - inner * 0.4f, cy + inner * 0.4f, cx - r, cy)
    path.quadraticTo(cx - inner * 0.4f, cy - inner * 0.4f, cx, cy - r)
    path.close()
    return path
}

/**
 * Material 3 Expressive Scalloped Cookie Compose Shape.
 */
fun CookieExpressiveShape(lobes: Int = 8, lobeDepth: Float = 0.10f) = GenericShape { size, _ ->
    addPath(buildScallopedCookiePath(size, lobes = lobes, lobeDepth = lobeDepth))
}

/**
 * Material 3 Expressive 10-point Starburst Compose Shape.
 */
fun StarburstExpressiveShape(points: Int = 10, innerRatio: Float = 0.80f) = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val outerR = min(size.width, size.height) * 0.49f
    val innerR = outerR * innerRatio
    val totalVertices = points * 2
    for (i in 0 until totalVertices) {
        val angle = (i * PI / points).toFloat() - (PI.toFloat() / 2f)
        val radius = if (i % 2 == 0) outerR else innerR
        val x = cx + radius * cos(angle)
        val y = cy + radius * sin(angle)
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/**
 * Material 3 Expressive 4-Leaf Clover Compose Shape.
 */
fun CloverExpressiveShape() = CookieExpressiveShape(lobes = 4, lobeDepth = 0.16f)

/**
 * Material 3 Expressive Superellipse / Squircle Compose Shape.
 */
fun SquircleExpressiveShape(cornerTension: Float = 0.78f) = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val rx = w / 2f
    val ry = h / 2f
    val steps = 72
    for (i in 0..steps) {
        val t = (i.toFloat() / steps) * (2f * PI.toFloat())
        val cosT = cos(t)
        val sinT = sin(t)
        val exp = (1f - cornerTension * 0.48f).toDouble()
        val x = cx + rx * sign(cosT) * abs(cosT).toDouble().pow(exp).toFloat()
        val y = cy + ry * sign(sinT) * abs(sinT).toDouble().pow(exp).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/**
 * Material 3 Expressive Soft 12-petal Burst Compose Shape.
 */
fun SoftBurstExpressiveShape(petals: Int = 12) = CookieExpressiveShape(lobes = petals, lobeDepth = 0.08f)

