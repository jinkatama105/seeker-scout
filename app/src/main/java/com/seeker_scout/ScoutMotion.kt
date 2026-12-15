package com.seeker_scout

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ink = Color(0xFF241B40)
private val mint = Color(0xFF75F3CA)
private val lilac = Color(0xFFCABBFF)

@Composable
internal fun ScoutHero(scanning: Boolean, count: Int, sample: Boolean) {
    val tint by animateColorAsState(
        if (scanning) Color(0xFFFFD5A6) else if (count > 0) mint else lilac,
        tween(540), label = "Pool status"
    )
    val float = rememberInfiniteTransition(label = "Hover")
    val lift = float.animateFloat(-1f, 1f, infiniteRepeatable(tween(1900), RepeatMode.Reverse), label = "Lift")
    val turn = animateFloatAsState(if (scanning) 345f else -15f, tween(740), label = "Flip")
    Row(
        Modifier.fillMaxWidth().background(tint, RoundedCornerShape(32.dp)).padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("SOLANA", color = ink, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Seeker\nScout", color = ink, fontSize = 38.sp, lineHeight = 38.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(12.dp))
            val caption = when {
                scanning -> "Scanning…"
                count == 0 -> "Discover new pools"
                sample -> "$count sample results"
                count == 1 -> "1 result"
                else -> "$count results"
            }
            AnimatedContent(caption, transitionSpec = {
                (slideInVertically { it } + fadeIn()) togetherWith
                    (slideOutVertically { -it } + fadeOut())
            }, label = "Scout status") {
                Text(it, color = ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }
        Canvas(Modifier.fillMaxWidth(.42f).aspectRatio(1f)) {
            val r = size.minDimension * .36f
            val y = lift.value * r * .12f
            scale(1f - lift.value * .09f, .12f, Offset(center.x, center.y + r * 1.26f)) {
                drawCircle(ink.copy(alpha = .16f), r * .8f, Offset(center.x, center.y + r * 1.26f))
            }
            translate(top = y) {
                rotate(turn.value + lift.value * 6f) {
                    drawCircle(ink, r, center + Offset(0f, r * .1f))
                    drawCircle(Brush.linearGradient(listOf(Color(0xFF62518E), ink)), r)
                    drawCircle(Color.White.copy(alpha = .4f), r * .88f, style = Stroke(r * .025f))
                    for (i in -1..1) {
                        val top = center.y + (i * .32f - .1f) * r
                        val skew = if (i == 0) -.16f else .16f
                        val x = center.x - r * (.48f - skew / 2)
                        val bar = Path().apply {
                            moveTo(x, top)
                            relativeLineTo(.96f*r, 0f)
                            relativeLineTo(-skew*r, .2f*r)
                            relativeLineTo(-.96f*r, 0f)
                            close()
                        }
                        drawPath(bar, when (i) { -1 -> mint; 0 -> Color(0xFF74CCFF); else -> lilac })
                    }
                }
            }
            for (side in listOf(-1, 1)) {
                val p = center + Offset(side * r, -side * r * .85f - y)
                rotate(side * lift.value * 25f, p) {
                    val dx = Offset(.15f*r, 0f)
                    val dy = Offset(0f, .15f*r)
                    drawLine(ink, p-dx, p+dx, .055f*r, StrokeCap.Round)
                    drawLine(ink, p-dy, p+dy, .055f*r, StrokeCap.Round)
                }
            }
        }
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
        translationY = (1f - alpha) * 28.dp.toPx()
    }) { content() }
}
