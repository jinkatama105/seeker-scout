package com.seeker_scout

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import com.seeker_scout.ui.theme.Ink
import com.seeker_scout.ui.theme.Mango
import com.seeker_scout.ui.theme.Periwinkle
import com.seeker_scout.ui.theme.PeriwinkleDeep
import com.seeker_scout.ui.theme.PeriwinkleSoft
import com.seeker_scout.ui.theme.Strawberry
import com.seeker_scout.ui.theme.Mint
import kotlin.math.cos
import kotlin.math.sin

/**
 * A proper 3D-ish frozen yogurt cup, drawn by hand:
 * - tapered cup body (wider at the rim) with side shading + a glossy highlight
 * - an elliptical rim so it reads as an open cup in perspective
 * - a cream yogurt surface inside the rim
 * - fruit toppings (mango chunks, berries) sitting on the yogurt in a mound
 * - a soft directional shadow underneath
 * The whole thing bobs slowly, and the topping mound turns while scanning.
 */
@Composable
internal fun YogurtCup(modifier: Modifier = Modifier, scanning: Boolean = false) {
    val bob = rememberInfiniteTransition(label = "cup")
    val hover = bob.animateFloat(-1f, 1f, infiniteRepeatable(tween(2400), RepeatMode.Reverse), label = "hover")
    val sway = bob.animateFloat(-4f, 4f, infiniteRepeatable(tween(3200), RepeatMode.Reverse), label = "sway")
    val spin = bob.animateFloat(0f, 360f, infiniteRepeatable(tween(9000, easing = LinearOutSlowInEasing)), label = "spin")

    Box(modifier.size(220.dp)) {
        Canvas(Modifier.size(220.dp)) {
            val c = center
            val bobY = hover.value * 5.dp.toPx()
            drawCup(c.x, c.y + bobY, sway.value, spin.value, scanning)
        }
    }
}

private fun DrawScope.drawCup(cx: Float, cy: Float, swayDeg: Float, spinDeg: Float, scanning: Boolean) {
    val w = 200.dp.toPx()
    val bodyTop = cy - 26.dp.toPx()
    val bodyBottom = cy + 62.dp.toPx()
    val halfTop = 46.dp.toPx()
    val halfBottom = 33.dp.toPx()

    // Ground shadow — softer and slightly offset to the right.
    drawOval(
        color = Color.Black.copy(alpha = 0.16f),
        topLeft = Offset(cx - 62.dp.toPx(), bodyBottom - 6.dp.toPx()),
        size = Size(124.dp.toPx(), 26.dp.toPx()),
    )

    // ---- Cup body: a trapezoid with rounded bottom corners -----------------
    val body = Path().apply {
        moveTo(cx - halfTop, bodyTop)
        lineTo(cx + halfTop, bodyTop)
        quadraticBezierTo(cx + halfTop - 1.dp.toPx(), cy + 8.dp.toPx(), cx + halfBottom, bodyBottom - 12.dp.toPx())
        quadraticBezierTo(cx + halfBottom, bodyBottom, cx + halfBottom - 12.dp.toPx(), bodyBottom)
        lineTo(cx - halfBottom + 12.dp.toPx(), bodyBottom)
        quadraticBezierTo(cx - halfBottom, bodyBottom, cx - halfBottom, bodyBottom - 12.dp.toPx())
        quadraticBezierTo(cx - halfTop + 1.dp.toPx(), cy + 8.dp.toPx(), cx - halfTop, bodyTop)
        close()
    }
    drawPath(
        body,
        Brush.verticalGradient(
            colors = listOf(PeriwinkleSoft, Periwinkle, PeriwinkleDeep),
            startY = bodyTop,
            endY = bodyBottom,
        ),
    )

    // Side shading (right side slightly darker) + glossy highlight band.
    drawPath(
        body,
        Brush.horizontalGradient(
            colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent, Color.Black.copy(alpha = 0.14f)),
            startX = cx - halfTop,
            endX = cx + halfTop,
        ),
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.38f),
        topLeft = Offset(cx - halfTop + 12.dp.toPx(), bodyTop + 18.dp.toPx()),
        size = Size(9.dp.toPx(), 42.dp.toPx()),
        cornerRadius = CornerRadius(5.dp.toPx()),
    )

    // Label pill on the front of the cup.
    drawRoundRect(
        color = Color.White.copy(alpha = 0.92f),
        topLeft = Offset(cx - 22.dp.toPx(), cy + 22.dp.toPx()),
        size = Size(44.dp.toPx(), 16.dp.toPx()),
        cornerRadius = CornerRadius(8.dp.toPx()),
    )
    // tiny "yoko" dots on the label
    for (i in 0..2) {
        drawCircle(
            Ink.copy(alpha = 0.75f),
            2.dp.toPx(),
            Offset(cx - 8.dp.toPx() + i * 8.dp.toPx(), cy + 30.dp.toPx()),
        )
    }

    // ---- Rim: an ellipse that reads as the cup opening ---------------------
    val rimRx = halfTop + 2.dp.toPx()
    val rimRy = 13.dp.toPx()
    val rimCenter = Offset(cx, bodyTop + 2.dp.toPx())
    drawOval(
        color = PeriwinkleSoft,
        topLeft = Offset(rimCenter.x - rimRx, rimCenter.y - rimRy),
        size = Size(rimRx * 2, rimRy * 2),
    )
    drawOval(
        color = Color.White.copy(alpha = 0.55f),
        topLeft = Offset(rimCenter.x - rimRx, rimCenter.y - rimRy),
        size = Size(rimRx * 2, rimRy * 2),
        style = Stroke(2.dp.toPx()),
    )

    // ---- Yogurt surface, slightly below the rim ----------------------------
    val yogurtRx = rimRx - 9.dp.toPx()
    val yogurtRy = rimRy - 4.dp.toPx()
    val yogurtCenter = Offset(cx, rimCenter.y + 1.dp.toPx())
    drawOval(
        color = Color(0xFFFFF7E6),
        topLeft = Offset(yogurtCenter.x - yogurtRx, yogurtCenter.y - yogurtRy),
        size = Size(yogurtRx * 2, yogurtRy * 2),
    )
    // A soft swirl hint on the yogurt.
    drawArc(
        color = Color(0xFFF4E4C4),
        startAngle = 200f, sweepAngle = 120f, useCenter = false,
        topLeft = Offset(yogurtCenter.x - yogurtRx * 0.55f, yogurtCenter.y - yogurtRy * 0.35f),
        size = Size(yogurtRx * 1.1f, yogurtRy * 0.9f),
        style = Stroke(2.5.dp.toPx()),
    )

    // ---- Toppings: a mound of mango chunks and berries ---------------------
    translate(left = yogurtCenter.x, top = yogurtCenter.y) {
        // back row
        drawTopping(-22.dp.toPx(), -10.dp.toPx(), 11.dp.toPx(), Mango, 0.0)
        drawTopping(2.dp.toPx(), -14.dp.toPx(), 13.dp.toPx(), Mango, 0.0)
        drawTopping(24.dp.toPx(), -9.dp.toPx(), 11.dp.toPx(), Strawberry, 0.0)
        // front row
        drawTopping(-10.dp.toPx(), 2.dp.toPx(), 10.dp.toPx(), Strawberry, 0.0)
        drawTopping(13.dp.toPx(), 3.dp.toPx(), 9.dp.toPx(), Mango, 0.0)
        drawTopping(0.dp.toPx(), -26.dp.toPx(), 8.dp.toPx(), Mint, 0.0)
    }
}

private fun DrawScope.drawTopping(dx: Float, dy: Float, r: Float, base: Color, seed: Double) {
    // subtle contact shadow
    drawCircle(Color.Black.copy(alpha = 0.10f), r * 1.05f, Offset(dx + 1.dp.toPx(), dy + 2.dp.toPx()))
    drawCircle(
        Brush.radialGradient(
            colors = listOf(base.copy(alpha = 1f), base.copy(alpha = 0.85f)),
            center = Offset(dx - r * 0.3f, dy - r * 0.35f),
            radius = r * 1.6f,
        ),
        r, Offset(dx, dy),
    )
    // highlight
    drawCircle(Color.White.copy(alpha = 0.45f), r * 0.28f, Offset(dx - r * 0.35f, dy - r * 0.4f))
}
