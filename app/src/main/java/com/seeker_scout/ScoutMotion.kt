package com.seeker_scout

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeker_scout.ui.theme.Accent
import com.seeker_scout.ui.theme.Ink
import com.seeker_scout.ui.theme.Mango
import com.seeker_scout.ui.theme.Periwinkle
import com.seeker_scout.ui.theme.PeriwinkleDeep
import com.seeker_scout.ui.theme.PeriwinkleSoft
import com.seeker_scout.ui.theme.Strawberry
import com.seeker_scout.ui.theme.Mint
import com.seeker_scout.ui.theme.Slate
import com.seeker_scout.ui.theme.Tint
import kotlin.math.sin

/**
 * Hero panel in the "yoko" frozen-yogurt style: periwinkle stage, a floating
 * 3D-ish cup built from stacked shapes, then two pill rows that spring in.
 * The cup bobs forever and spins while scanning — playful micro-interactions
 * rather than a static banner.
 */
@Composable
internal fun ScoutHero(scanning: Boolean, count: Int, sample: Boolean) {
    val bob = rememberInfiniteTransition(label = "bob")
    val hover = bob.animateFloat(-1f, 1f, infiniteRepeatable(tween(2200), RepeatMode.Reverse), label = "hover")
    val spin = bob.animateFloat(0f, 360f, infiniteRepeatable(tween(5200, easing = LinearOutSlowInEasing)), label = "spin")

    // Kick the entrance once, on first composition.
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) { enter.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)) }
    val enterScale = 0.75f + 0.25f * enter.value
    val enterAlpha = (enter.value * 1.4f).coerceAtMost(1f)

    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.verticalGradient(listOf(Periwinkle, PeriwinkleDeep))
            )
            .padding(20.dp)
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("SOLANA · ONCHAIN", color = Color.White.copy(alpha = .85f), fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                Text("yoko", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "Scan first.\nScore it.\nDon't get rugged.",
                color = Color.White,
                fontSize = 32.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(Modifier.height(12.dp))
            val caption = when {
                scanning -> "Scouting new pools…"
                count == 0 -> "New Solana pools, risk-screened from live onchain data."
                sample -> "$count sample results · offline"
                count == 1 -> "1 pool brief ready"
                else -> "$count pool briefs ready"
            }
            Text(caption, color = Color.White.copy(alpha = .85f), fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium)

            Spacer(Modifier.height(14.dp))

            // Two floating "topping" pill rows that spring in one after another.
            PillRow("mint authority", "revoked", Mint, 0, enter.value)
            Spacer(Modifier.height(8.dp))
            PillRow("liquidity", "next check", Mango, 1, enter.value)
            Spacer(Modifier.height(12.dp))

            // The product: a stacked cup that bobs and spins.
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .graphicsLayer { scaleX = enterScale; scaleY = enterScale; alpha = enterAlpha },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.size(160.dp)) {
                    val c = center
                    val bobY = hover.value * 6.dp.toPx()
                    // gentle shadow
                    drawOval(Color.Black.copy(alpha = .18f), topLeft = Offset(c.x - 62.dp.toPx(), c.y + 52.dp.toPx() + bobY * .3f), size = Size(124.dp.toPx(), 26.dp.toPx()))
                    translate(top = bobY) {
                        // cup body
                        drawRoundRect(
                            Brush.verticalGradient(listOf(PeriwinkleSoft, Periwinkle)),
                            topLeft = Offset(c.x - 44.dp.toPx(), c.y - 14.dp.toPx()),
                            size = Size(88.dp.toPx(), 78.dp.toPx()),
                            cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
                        )
                        drawRoundRect(
                            Color.Black.copy(alpha = .10f),
                            topLeft = Offset(c.x - 44.dp.toPx(), c.y - 14.dp.toPx()),
                            size = Size(88.dp.toPx(), 78.dp.toPx()),
                            cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
                            style = Stroke(3.dp.toPx()),
                        )
                        // swirled yogurt: two blobs, one spinning slowly
                        rotate(spin.value, Offset(c.x, c.y - 20.dp.toPx())) {
                            drawCircle(Mango, 30.dp.toPx(), Offset(c.x - 8.dp.toPx(), c.y - 26.dp.toPx()))
                            drawCircle(Strawberry, 21.dp.toPx(), Offset(c.x + 18.dp.toPx(), c.y - 32.dp.toPx()))
                            drawCircle(Color.White.copy(alpha = .9f), 9.dp.toPx(), Offset(c.x + 2.dp.toPx(), c.y - 50.dp.toPx()))
                        }
                        // little label on the cup
                        drawRoundRect(
                            Color.White.copy(alpha = .85f),
                            topLeft = Offset(c.x - 18.dp.toPx(), c.y + 22.dp.toPx()),
                            size = Size(36.dp.toPx(), 14.dp.toPx()),
                            cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PillRow(title: String, value: String, dot: Color, index: Int, progress: Float) {
    val p = ((progress - index * 0.12f) / 0.9f).coerceIn(0f, 1f)
    Row(
        Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = p
                translationX = (1f - p) * 36.dp.toPx()
            }
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = .95f))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Box(Modifier.size(18.dp).clip(RoundedCornerShape(9.dp)).background(dot))
        Text(title, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.weight(1f))
        Text(value, color = Slate, fontSize = 12.sp)
    }
}

@Composable
internal fun PoolEntrance(index: Int, content: @Composable () -> Unit) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(420, index.coerceAtMost(4) * 65, LinearOutSlowInEasing))
    }
    Box(Modifier.fillMaxWidth().graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 28.dp.toPx()
        scaleX = 0.96f + 0.04f * progress.value
        scaleY = 0.96f + 0.04f * progress.value
    }) { content() }
}

/** Small bouncy press modifier used on buttons for that springy app feel. */
@Composable
internal fun bouncyPress(scale: Float = 0.96f): Modifier {
    val press = rememberInfiniteTransition(label = "press")
    val pulse = press.animateFloat(1f, 1.02f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
    return Modifier.graphicsLayer { scaleX = pulse.value; scaleY = pulse.value }
}
