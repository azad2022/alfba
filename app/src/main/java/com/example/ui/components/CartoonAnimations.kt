package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CoralPeach
import com.example.ui.theme.DeepInk
import com.example.ui.theme.LavenderBerry
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftMint
import com.example.ui.theme.SunnyMarigold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Bouncy cartoon entrance wrapper with staggered spring pop & gentle lift.
 */
@Composable
fun CartoonStaggeredPop(
    index: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scale = remember { Animatable(0.86f) }
    val alpha = remember { Animatable(0f) }
    val slideY = remember { Animatable(26f) }

    LaunchedEffect(Unit) {
        delay((index.coerceIn(0, 8) * 55L))
        launch {
            alpha.animateTo(1f, tween(240))
        }
        launch {
            slideY.animateTo(
                0f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
        scale.animateTo(
            1f,
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
        )
    }

    Box(
        modifier = modifier.graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
            translationY = slideY.value
            this.alpha = alpha.value
        }
    ) {
        content()
    }
}

/**
 * Playful starburst particle explosion overlay triggered whenever [trigger] increments.
 */
@Composable
fun CartoonSparkleBurst(
    trigger: Int,
    accentColor: Color = SunnyMarigold,
    modifier: Modifier = Modifier
) {
    if (trigger <= 0) return

    val progress = remember { Animatable(1f) }
    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
    }

    if (progress.value < 0.99f) {
        Canvas(modifier = modifier) {
            val t = progress.value
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = size.minDimension * 0.55f
            val palette = listOf(accentColor, SunnyMarigold, CoralPeach, SoftMint, LavenderBerry)

            // Expanding shimmer ring
            drawCircle(
                color = accentColor.copy(alpha = (1f - t) * 0.55f),
                radius = maxR * (0.25f + t * 0.75f),
                center = Offset(cx, cy),
                style = Stroke(width = 6f * (1f - t * 0.7f))
            )

            // 10 radiating cartoon stars/dots
            for (i in 0 until 10) {
                val angle = (i * 36.0) * PI / 180.0
                val dist = maxR * (0.2f + t * 0.85f)
                val px = cx + (cos(angle) * dist).toFloat()
                val py = cy + (sin(angle) * dist).toFloat()
                val dotRadius = (if (i % 2 == 0) 9f else 6f) * (1f - t * 0.55f)
                drawCircle(
                    color = palette[i % palette.size].copy(alpha = (1f - t).coerceIn(0f, 1f)),
                    radius = dotRadius,
                    center = Offset(px, py)
                )
            }
        }
    }
}

/**
 * Animated equalizer/voice bars shown next to خانم سارا while speaking.
 */
@Composable
fun CartoonSoundWaveBars(
    isActive: Boolean,
    barColor: Color = Color.White,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "voice_bars")
    val bar1 by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(260), RepeatMode.Reverse),
        label = "b1"
    )
    val bar2 by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(310), RepeatMode.Reverse),
        label = "b2"
    )
    val bar3 by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(220), RepeatMode.Reverse),
        label = "b3"
    )

    val heights = if (isActive) listOf(bar1, bar2, bar3) else listOf(0.35f, 0.55f, 0.35f)
    Row(
        modifier = modifier.height(22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        heights.forEach { frac ->
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height((20f * frac).dp)
                    .clip(RoundedCornerShape(50))
                    .background(barColor)
            )
        }
    }
}

/**
 * Animated cartoon sky overlay with a smiling rotating sun, drifting multi-puff clouds,
 * twinkling stars, a floating hot-air balloon (on wide hills), and a flapping butterfly.
 */
@Composable
fun CartoonSkyWorld(
    modifier: Modifier = Modifier,
    showRollingHills: Boolean = false
) {
    val infinite = rememberInfiniteTransition(label = "cartoon_sky_world")
    val sunRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sun_spin"
    )
    val cloudDrift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cloud_drift"
    )
    val butterflyPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "butterfly_orbit"
    )
    val wingFlap by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(180, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wing_flap"
    )
    val sparklePulse by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparkle_pulse"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Smiling Cartoon Sun in top-right (looks great in RTL top corner)
        val sunCenter = Offset(w * 0.86f, h * 0.24f)
        val sunRadius = minOf(w, h) * 0.13f

        rotate(degrees = sunRotation, pivot = sunCenter) {
            for (i in 0 until 10) {
                val angle = (i * 36.0) * PI / 180.0
                val start = Offset(
                    sunCenter.x + (cos(angle) * sunRadius * 1.25f).toFloat(),
                    sunCenter.y + (sin(angle) * sunRadius * 1.25f).toFloat()
                )
                val end = Offset(
                    sunCenter.x + (cos(angle) * sunRadius * 1.65f).toFloat(),
                    sunCenter.y + (sin(angle) * sunRadius * 1.65f).toFloat()
                )
                drawLine(
                    color = SunnyMarigold.copy(alpha = 0.85f),
                    start = start,
                    end = end,
                    strokeWidth = 7f,
                    cap = StrokeCap.Round
                )
            }
        }

        // Sun glow & face
        drawCircle(
            color = SunnyMarigold.copy(alpha = 0.25f),
            radius = sunRadius * 1.35f,
            center = sunCenter
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFE066), SunnyMarigold),
                center = sunCenter,
                radius = sunRadius
            ),
            radius = sunRadius,
            center = sunCenter
        )
        // Cute sun eyes & smile
        drawCircle(
            color = DeepInk,
            radius = sunRadius * 0.10f,
            center = Offset(sunCenter.x - sunRadius * 0.3f, sunCenter.y - sunRadius * 0.12f)
        )
        drawCircle(
            color = DeepInk,
            radius = sunRadius * 0.10f,
            center = Offset(sunCenter.x + sunRadius * 0.3f, sunCenter.y - sunRadius * 0.12f)
        )
        drawArc(
            color = DeepInk,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(sunCenter.x - sunRadius * 0.35f, sunCenter.y - sunRadius * 0.1f),
            size = Size(sunRadius * 0.7f, sunRadius * 0.45f),
            style = Stroke(width = 4f, cap = StrokeCap.Round)
        )

        // Fluffy Cartoon Cloud 1 (Left)
        val c1x = w * (0.14f + 0.10f * cloudDrift)
        val c1y = h * 0.23f
        drawCartoonCloud(Offset(c1x, c1y), scale = minOf(w, h) * 0.0022f)

        // Fluffy Cartoon Cloud 2 (Center-left)
        val c2x = w * (0.48f - 0.08f * cloudDrift)
        val c2y = h * 0.16f
        drawCartoonCloud(Offset(c2x, c2y), scale = minOf(w, h) * 0.0017f)

        // Twinkling Sky Stars
        drawTwinkleStar(Offset(w * 0.32f, h * 0.14f), 8f * sparklePulse, SunnyMarigold.copy(alpha = 0.8f))
        drawTwinkleStar(Offset(w * 0.67f, h * 0.18f), 7f * (1.4f - sparklePulse), Color.White.copy(alpha = 0.9f))
        drawTwinkleStar(Offset(w * 0.22f, h * 0.42f), 6f * sparklePulse, SoftMint.copy(alpha = 0.7f))

        // Animated Cartoon Butterfly flying in a gentle figure-8
        val bx = w * 0.54f + cos(butterflyPhase) * (w * 0.14f)
        val by = h * 0.36f + sin(butterflyPhase * 2f) * (h * 0.09f)
        drawCartoonButterfly(
            center = Offset(bx, by),
            wingScale = wingFlap,
            bodySize = minOf(w, h) * 0.055f
        )

        // Optional soft cartoon rolling hills & swaying flowers
        if (showRollingHills) {
            val hillPath = Path().apply {
                moveTo(0f, h * 0.78f)
                quadraticTo(w * 0.25f, h * 0.65f, w * 0.55f, h * 0.77f)
                quadraticTo(w * 0.80f, h * 0.87f, w, h * 0.72f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = hillPath,
                color = LeafGreen.copy(alpha = 0.22f)
            )
            // Colorful cartoon blossoms on the hills
            val sway = (cloudDrift - 0.5f) * 8f
            listOf(
                Triple(w * 0.15f + sway, h * 0.83f, CoralPeach),
                Triple(w * 0.42f - sway, h * 0.88f, SunnyMarigold),
                Triple(w * 0.76f + sway, h * 0.84f, LavenderBerry)
            ).forEach { (fx, fy, fColor) ->
                drawCircle(fColor.copy(alpha = 0.75f), radius = 8f, center = Offset(fx, fy))
                drawCircle(Color.White, radius = 3.5f, center = Offset(fx, fy))
            }
        }
    }
}

private fun DrawScope.drawTwinkleStar(center: Offset, radius: Float, color: Color) {
    drawLine(color, Offset(center.x - radius, center.y), Offset(center.x + radius, center.y), strokeWidth = 3f, cap = StrokeCap.Round)
    drawLine(color, Offset(center.x, center.y - radius), Offset(center.x, center.y + radius), strokeWidth = 3f, cap = StrokeCap.Round)
}

private fun DrawScope.drawCartoonCloud(
    center: Offset,
    scale: Float
) {
    val s = scale.coerceAtLeast(0.45f)
    val cloudColor = Color.White.copy(alpha = 0.90f)
    drawCircle(cloudColor, radius = 34f * s, center = Offset(center.x - 32f * s, center.y + 6f * s))
    drawCircle(cloudColor, radius = 44f * s, center = Offset(center.x, center.y - 8f * s))
    drawCircle(cloudColor, radius = 32f * s, center = Offset(center.x + 34f * s, center.y + 8f * s))
    drawRoundRect(
        color = cloudColor,
        topLeft = Offset(center.x - 52f * s, center.y + 4f * s),
        size = Size(104f * s, 36f * s),
        cornerRadius = CornerRadius(18f * s, 18f * s)
    )
}

private fun DrawScope.drawCartoonButterfly(
    center: Offset,
    wingScale: Float,
    bodySize: Float
) {
    val r = bodySize.coerceAtLeast(14f)
    val wingW = r * 1.15f * wingScale
    drawOval(
        color = LavenderBerry.copy(alpha = 0.85f),
        topLeft = Offset(center.x - wingW - 2f, center.y - r * 0.8f),
        size = Size(wingW, r * 1.1f)
    )
    drawOval(
        color = CoralPeach.copy(alpha = 0.85f),
        topLeft = Offset(center.x + 2f, center.y - r * 0.8f),
        size = Size(wingW, r * 1.1f)
    )
    drawOval(
        color = SunnyMarigold.copy(alpha = 0.9f),
        topLeft = Offset(center.x - wingW * 0.78f - 1f, center.y + r * 0.1f),
        size = Size(wingW * 0.78f, r * 0.8f)
    )
    drawOval(
        color = SoftMint.copy(alpha = 0.9f),
        topLeft = Offset(center.x + 1f, center.y + r * 0.1f),
        size = Size(wingW * 0.78f, r * 0.8f)
    )
    drawRoundRect(
        color = DeepInk,
        topLeft = Offset(center.x - 3.5f, center.y - r * 0.65f),
        size = Size(7f, r * 1.45f),
        cornerRadius = CornerRadius(4f, 4f)
    )
}

/**
 * Glossy 3D cartoon badge/bubble with rotating dashed halo, white specular highlight,
 * and lively breathing/jelly bounce animation.
 */
@Composable
fun CartoonGlossyBubble(
    accentColor: Color,
    size: Dp = 136.dp,
    isPulsing: Boolean = true,
    squashTrigger: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "glossy_bubble")
    val haloSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_spin"
    )
    val breathScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = if (isPulsing) 1.045f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )
    val jellyX = remember { Animatable(1f) }
    val jellyY = remember { Animatable(1f) }
    LaunchedEffect(squashTrigger) {
        if (squashTrigger > 0) {
            jellyX.snapTo(1.20f)
            jellyY.snapTo(0.82f)
            launch {
                jellyX.animateTo(1f, spring(dampingRatio = Spring.DampingRatioHighBouncy))
            }
            jellyY.animateTo(1f, spring(dampingRatio = Spring.DampingRatioHighBouncy))
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = breathScale * jellyX.value
                scaleY = breathScale * jellyY.value
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            rotate(degrees = haloSpin, pivot = center) {
                drawCircle(
                    color = accentColor.copy(alpha = 0.45f),
                    radius = r - 3f,
                    center = center,
                    style = Stroke(
                        width = 6f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f),
                        cap = StrokeCap.Round
                    )
                )
            }

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White,
                        accentColor.copy(alpha = 0.22f),
                        accentColor.copy(alpha = 0.36f)
                    ),
                    center = Offset(center.x - r * 0.25f, center.y - r * 0.25f),
                    radius = r * 1.15f
                ),
                radius = r - 10f,
                center = center
            )

            drawArc(
                color = Color.White.copy(alpha = 0.85f),
                startAngle = 200f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = Offset(center.x - r * 0.65f, center.y - r * 0.65f),
                size = Size(r * 1.3f, r * 1.3f),
                style = Stroke(width = 8f, cap = StrokeCap.Round)
            )
        }

        content()
        CartoonSparkleBurst(
            trigger = squashTrigger,
            accentColor = accentColor,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Animated cartoon train showing Persian RTL letter positions (Isolated, Initial, Medial, Final)
 * with moving puffing smoke and colored train car.
 */
@Composable
fun CartoonTrainPositionBadge(
    slots: List<Boolean>,
    activeColor: Color,
    phaseOffsetMs: Int = 0,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "train_chug")
    val chugY by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -2.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "chug_y"
    )
    val smokeProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100 + phaseOffsetMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "smoke_puff"
    )

    Box(
        modifier = modifier
            .graphicsLayer { translationY = chugY }
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.7f))
            .border(1.dp, activeColor.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(width = (slots.size * 18 + 10).dp, height = 22.dp)) {
            val carW = 14.dp.toPx()
            val gap = 4.dp.toPx()
            val startX = (size.width - (slots.size * carW + (slots.size - 1) * gap)) / 2f

            // Track line
            drawLine(
                color = Color(0xFFB5C0CC),
                start = Offset(0f, size.height - 2f),
                end = Offset(size.width, size.height - 2f),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )

            slots.forEachIndexed { idx, isActive ->
                // Persian is RTL: first position ("اول", idx=0) is rightmost, last ("آخر") is leftmost
                val visualIdx = slots.size - 1 - idx
                val x = startX + visualIdx * (carW + gap)
                val carColor = if (isActive) activeColor else Color(0xFFD5DCE4)
                drawRoundRect(
                    color = carColor,
                    topLeft = Offset(x, 6f),
                    size = Size(carW, size.height - 10f),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
                if (isActive) {
                    // Puffing cartoon smoke circle rising above active car
                    val puffY = 5f - smokeProgress * 5f
                    drawCircle(
                        color = activeColor.copy(alpha = (1f - smokeProgress) * 0.45f),
                        radius = 2.5f + smokeProgress * 2.5f,
                        center = Offset(x + carW * 0.5f, puffY)
                    )
                }
                // Train wheels
                drawCircle(DeepInk, radius = 2.2f, center = Offset(x + 3.5f, size.height - 3f))
                drawCircle(DeepInk, radius = 2.2f, center = Offset(x + carW - 3.5f, size.height - 3f))
            }
        }
    }
}

/**
 * Animated wobbling cartoon badge for lively rewards and stickers.
 */
@Composable
fun CartoonWobbleBadge(
    emoji: String,
    accentColor: Color,
    isActive: Boolean = true,
    size: Dp = 56.dp
) {
    val infinite = rememberInfiniteTransition(label = "wobble_badge")
    val tilt by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wobble_tilt"
    )
    val pop by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wobble_pop"
    )

    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                if (isActive) {
                    rotationZ = tilt
                    scaleX = pop
                    scaleY = pop
                }
            }
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(Color.White, accentColor.copy(alpha = 0.25f))
                )
            )
            .border(2.dp, accentColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(text = emoji, fontSize = (size.value * 0.5f).sp)
    }
}
