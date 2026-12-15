package com.seeker_scout

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeker_scout.ui.theme.Accent
import com.seeker_scout.ui.theme.Ink
import com.seeker_scout.ui.theme.PinkTint
import com.seeker_scout.ui.theme.Slate
import com.seeker_scout.ui.theme.Tint

/**
 * Hero panel in the mytips.fun style: near-white surface, small violet label,
 * a punchy two-line statement with one highlighted phrase, then a quiet status.
 */
@Composable
internal fun ScoutHero(scanning: Boolean, count: Int, sample: Boolean) {
    val float = rememberInfiniteTransition2()
    val lift = float.animateFloat(-1f, 1f, infiniteRepeatable(tween(1900), RepeatMode.Reverse), label = "Lift")

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .padding(20.dp)
    ) {
        Text("SOLANA · ONCHAIN", color = Accent, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text(
            "Scan first.\nScore it.\nDon't get rugged.",
            color = Ink,
            fontSize = 34.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(Modifier.height(14.dp))
        val caption = when {
            scanning -> "Scouting new pools…"
            count == 0 -> "New Solana pools, risk-screened from live onchain data."
            sample -> "$count sample results · offline"
            count == 1 -> "1 pool brief ready"
            else -> "$count pool briefs ready"
        }
        AnimatedContent(caption, transitionSpec = {
            (slideInVertically { it } + fadeIn()) togetherWith
                (slideOutVertically { -it } + fadeOut())
        }, label = "Scout status") {
            Text(it, color = Slate, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Tint).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Canvas(Modifier.weight(1f).height(56.dp)) {
                val r = size.minDimension * .42f
                val y = lift.value * r * .10f
                translate(top = y) {
                    drawCircle(Ink, r)
                    drawCircle(Brush.linearGradient(listOf(Color(0xFF62518E), Ink)), r)
                    for (i in -1..1) {
                        val top = center.y + (i * .32f - .1f) * r
                        val x = center.x - r * .48f
                        val bar = Path().apply {
                            moveTo(x, top)
                            relativeLineTo(.96f * r, 0f)
                            relativeLineTo(-.18f * r, .2f * r)
                            relativeLineTo(-.96f * r, 0f)
                            close()
                        }
                        drawPath(bar, when (i) { -1 -> Color(0xFF75F3CA); 0 -> Color(0xFF74CCFF); else -> Color(0xFFCABBFF) })
                    }
                }
            }
            Column(Modifier.weight(2f)) {
                Text("Every point is traceable", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("Mint/freeze authority, liquidity, holder concentration, age — no black-box AI.", color = Slate, fontSize = 11.5.sp, lineHeight = 16.sp)
            }
        }
    }
}

@Composable
private fun rememberInfiniteTransition2() = androidx.compose.animation.core.rememberInfiniteTransition(label = "Hero")

@Composable
internal fun PoolEntrance(index: Int, content: @Composable () -> Unit) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(420, index.coerceAtMost(4) * 65, LinearOutSlowInEasing))
    }
    androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().graphicsLayer {
        alpha = progress.value
        translationY = (1f - alpha) * 28.dp.toPx()
    }) { content() }
}
