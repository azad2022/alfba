package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.BubbleChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.CurriculumCatalog
import com.example.domain.model.PersianLetter
import com.example.ui.components.AnimatedGuideHand
import com.example.ui.components.CartoonGlossyBubble
import com.example.ui.components.CartoonIllustration
import com.example.ui.components.CartoonSkyWorld
import com.example.ui.components.CartoonSparkleBurst
import com.example.ui.components.CartoonStaggeredPop
import com.example.ui.components.CartoonSubject
import com.example.ui.components.CartoonTrainPositionBadge
import com.example.ui.components.ClayButton
import com.example.ui.components.ClayCard
import com.example.ui.components.HighlightedWordText
import com.example.ui.components.TopGardenBar
import com.example.ui.components.maskTargetLetter
import com.example.ui.components.resolveCartoonSubject
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralPeach
import com.example.ui.theme.CoralPeachDark
import com.example.ui.theme.CreamSky
import com.example.ui.theme.DeepInk
import com.example.ui.theme.LavenderBerry
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.MutedInk
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SoftMint
import com.example.ui.theme.SoftMintDark
import com.example.ui.theme.SunnyContainer
import com.example.ui.theme.SunnyMarigold
import com.example.ui.theme.SunnyMarigoldDark
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private enum class LetterStudioTab(val label: String, val icon: ImageVector) {
    DISCOVER("کشف", Icons.Rounded.Visibility),
    TRACE("نقاشی", Icons.Rounded.Brush),
    BUBBLES("حباب‌ها", Icons.Rounded.BubbleChart),
    MATCH("جورچین", Icons.Rounded.Extension)
}

@Composable
fun LetterDetailScreen(
    letter: PersianLetter,
    totalStars: Int,
    onTapChime: () -> Unit,
    onBrushMove: () -> Unit,
    onCompleteTrace: () -> Unit,
    onBubblePop: () -> Unit,
    onWrongBubble: () -> Unit,
    onCompleteBubbleGame: () -> Unit,
    onQuizAnswer: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    var currentTab by remember(letter.id) { mutableStateOf(LetterStudioTab.DISCOVER) }
    val entranceScale = remember(letter.id) { Animatable(0.55f) }

    BackHandler(enabled = currentTab != LetterStudioTab.DISCOVER) {
        currentTab = LetterStudioTab.DISCOVER
    }

    LaunchedEffect(letter.id) {
        entranceScale.snapTo(0.55f)
        entranceScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamSky)
    ) {
        TopGardenBar(
            title = "نشانه ${letter.displayGlyph}",
            stars = totalStars,
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LetterStudioTab.entries.forEach { tab ->
                val selected = currentTab == tab
                val tabScale by animateFloatAsState(
                    targetValue = if (selected) 1.05f else 0.96f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "tab_scale"
                )
                Surface(
                    onClick = {
                        onTapChime()
                        currentTab = tab
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) letter.accentColor else Color.White,
                    border = BorderStroke(1.5.dp, if (selected) letter.accentColor else SoftBorder),
                    shadowElevation = if (selected) 4.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .scale(tabScale)
                        .testTag("tab_${tab.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = if (selected) Color.White else letter.accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else DeepInk
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        AnimatedContent(
            targetState = currentTab,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                (fadeIn(tween(220)) + scaleIn(initialScale = 0.96f)) togetherWith fadeOut(tween(150))
            },
            label = "letter_tab_content"
        ) { tab ->
            when (tab) {
                LetterStudioTab.DISCOVER -> DiscoverLetterPane(
                    letter = letter,
                    entranceScale = entranceScale.value,
                    onTapBounce = onTapChime,
                    onGoTrace = { currentTab = LetterStudioTab.TRACE }
                )
                LetterStudioTab.TRACE -> TraceLetterPane(
                    letter = letter,
                    onBrushMove = onBrushMove,
                    onCompleteTrace = onCompleteTrace
                )
                LetterStudioTab.BUBBLES -> BubblePopGamePane(
                    letter = letter,
                    onPopMatch = onBubblePop,
                    onWrongPop = onWrongBubble,
                    onCompleteGame = onCompleteBubbleGame
                )
                LetterStudioTab.MATCH -> VisualMatchQuizPane(
                    targetLetter = letter,
                    onAnswer = onQuizAnswer
                )
            }
        }
    }
}

@Composable
private fun DiscoverLetterPane(
    letter: PersianLetter,
    entranceScale: Float,
    onTapBounce: () -> Unit,
    onGoTrace: () -> Unit
) {
    var squashTrigger by remember { mutableIntStateOf(0) }

    val floatAnim = rememberInfiniteTransition(label = "char_float")
    val floatY by floatAnim.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "char_y"
    )
    val arrowSlide by floatAnim.animateFloat(
        initialValue = 4f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arrow_slide"
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Cartoon Glossy Hero Letter + Bouncing Example Character Card
        item {
            ClayCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(entranceScale),
                containerColor = Color.White,
                borderColor = letter.accentColor,
                shadowColor = letter.accentColor.copy(alpha = 0.42f),
                onClick = {
                    squashTrigger++
                    onTapBounce()
                }
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = letter.accentColor.copy(alpha = 0.16f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CartoonIllustration(
                                    subject = resolveCartoonSubject(letter.characterTitle),
                                    accentColor = letter.accentColor,
                                    size = 30.dp,
                                    showCircleFrame = false
                                )
                                Text(
                                    text = letter.characterTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepInk
                                )
                            }
                        }
                        AnimatedGuideHand(tint = letter.accentColor)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CartoonGlossyBubble(
                            accentColor = letter.accentColor,
                            size = 134.dp,
                            squashTrigger = squashTrigger
                        ) {
                            Text(
                                text = letter.displayGlyph,
                                fontSize = 68.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepInk
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = letter.accentColor,
                            modifier = Modifier
                                .size(34.dp)
                                .offset { IntOffset(arrowSlide.roundToInt(), 0) }
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.offset { IntOffset(0, floatY.roundToInt()) }
                        ) {
                            CartoonIllustration(
                                subject = resolveCartoonSubject(letter.exampleWord),
                                accentColor = SunnyMarigold,
                                size = 90.dp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            HighlightedWordText(
                                word = letter.exampleWord,
                                targetGlyph = letter.glyph,
                                highlightColor = letter.accentColor,
                                fontSizeSp = 28
                            )
                        }
                    }
                }
            }
        }

        // Cartoon Chugging Train Letter Forms Card
        item {
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = Color.White
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Train,
                        contentDescription = null,
                        tint = letter.accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "قطار شکل‌های نشانه:",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepInk
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TrainFormCard("تنها", letter.forms.isolated, letter.accentColor, listOf(true), 0, Modifier.weight(1f))
                    TrainFormCard("اول", letter.forms.initial, SoftMint, listOf(true, false), 150, Modifier.weight(1f))
                    TrainFormCard("وسط", letter.forms.medial, SunnyMarigoldDark, listOf(false, true, false), 300, Modifier.weight(1f))
                    TrainFormCard("آخر", letter.forms.finalForm, LavenderBerry, listOf(false, true), 450, Modifier.weight(1f))
                }
            }
        }

        item {
            ClayButton(
                text = "بیا بکشیم!",
                icon = Icons.Rounded.Brush,
                onClick = onGoTrace,
                containerColor = letter.accentColor,
                shadowColor = letter.accentColor.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun TrainFormCard(
    label: String,
    glyph: String,
    color: Color,
    slots: List<Boolean>,
    phaseOffsetMs: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = color.copy(alpha = 0.11f),
        border = BorderStroke(1.2.dp, color.copy(alpha = 0.42f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = glyph,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = DeepInk
            )
            CartoonTrainPositionBadge(
                slots = slots,
                activeColor = color,
                phaseOffsetMs = phaseOffsetMs
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedInk
            )
        }
    }
}

@Composable
private fun TraceLetterPane(
    letter: PersianLetter,
    onBrushMove: () -> Unit,
    onCompleteTrace: () -> Unit
) {
    val strokes = remember(letter.id) { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember(letter.id) { mutableStateOf<List<Offset>>(emptyList()) }
    var totalDistance by remember(letter.id) { mutableFloatStateOf(0f) }

    val guideAnim = rememberInfiniteTransition(label = "trace_guide")
    val guideAngle by guideAnim.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "guide_orbit"
    )

    val traceGoal = with(LocalDensity.current) { 240.dp.toPx() }
    val flowerProgress = (totalDistance / traceGoal).coerceIn(0f, 1f)
    val flowerSubject = if (flowerProgress >= 0.45f) CartoonSubject.FLOWER else CartoonSubject.LEAF
    val flowerScale by animateFloatAsState(
        targetValue = when {
            flowerProgress >= 1f -> 1.24f
            flowerProgress >= 0.45f -> 1.1f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "flower_bloom_scale"
    )

    val rainbowBrush = remember(letter.accentColor) {
        Brush.linearGradient(
            listOf(letter.accentColor, SunnyMarigold, CoralPeach, LavenderBerry)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CartoonIllustration(
                subject = flowerSubject,
                accentColor = LeafGreen,
                size = 38.dp,
                showCircleFrame = false,
                modifier = Modifier.scale(flowerScale)
            )
            LinearProgressIndicator(
                progress = { flowerProgress },
                modifier = Modifier
                    .weight(1f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(50)),
                color = LeafGreen,
                trackColor = Color(0xFFE6ECEF)
            )
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = if (flowerProgress >= 0.5f) SunnyMarigoldDark else SoftBorder,
                modifier = Modifier
                    .size(30.dp)
                    .scale(if (flowerProgress >= 0.5f) 1.2f else 1f)
            )
        }

        // Cartoon Wooden Easel Frame
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(30.dp))
                .background(SunnyContainer.copy(alpha = 0.45f))
                .border(4.dp, SunnyMarigoldDark.copy(alpha = 0.55f), RoundedCornerShape(30.dp))
                .padding(8.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .pointerInput(letter.id) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            currentStroke = listOf(offset)
                            onBrushMove()
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            currentStroke = currentStroke + change.position
                            totalDistance += dragAmount.getDistance()
                            if (dragAmount.getDistance() > 3f) {
                                onBrushMove()
                            }
                        },
                        onDragEnd = {
                            if (currentStroke.isNotEmpty()) {
                                strokes.add(currentStroke)
                                currentStroke = emptyList()
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = letter.glyph,
                fontSize = 220.sp,
                fontWeight = FontWeight.Bold,
                color = letter.accentColor.copy(alpha = 0.16f)
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                drawLine(
                    color = Color(0xFFE3EAF2),
                    start = Offset(40f, size.height * 0.66f),
                    end = Offset(size.width - 40f, size.height * 0.66f),
                    strokeWidth = 4f
                )

                // Animated glowing star guide before drawing
                if (strokes.isEmpty() && currentStroke.isEmpty()) {
                    val cx = size.width * 0.5f + cos(guideAngle) * (size.width * 0.15f)
                    val cy = size.height * 0.48f + sin(guideAngle * 2f) * (size.height * 0.09f)
                    drawCircle(
                        color = SunnyMarigold.copy(alpha = 0.28f),
                        radius = 38f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = SunnyMarigold,
                        radius = 18f,
                        center = Offset(cx, cy)
                    )
                }

                val allStrokes = strokes + listOf(currentStroke)
                allStrokes.forEach { points ->
                    if (points.size > 1) {
                        val path = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            for (i in 1 until points.size) {
                                lineTo(points[i].x, points[i].y)
                            }
                        }
                        drawPath(
                            path = path,
                            brush = rainbowBrush,
                            style = Stroke(
                                width = 26f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                        // Glowing sparkle tip
                        drawCircle(
                            color = SunnyMarigold.copy(alpha = 0.45f),
                            radius = 22f,
                            center = points.last()
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 10f,
                            center = points.last()
                        )
                    }
                }
            }

            if (strokes.isEmpty() && currentStroke.isEmpty()) {
                AnimatedGuideHand(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(18.dp),
                    tint = letter.accentColor
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ClayButton(
                text = "پاک کن",
                icon = Icons.Rounded.CleaningServices,
                onClick = {
                    strokes.clear()
                    currentStroke = emptyList()
                    totalDistance = 0f
                },
                containerColor = CoralPeach,
                shadowColor = CoralPeachDark,
                modifier = Modifier.weight(1f)
            )
            ClayButton(
                text = "آفرین! ثبت کن",
                icon = Icons.Rounded.CheckCircle,
                enabled = flowerProgress >= 0.5f,
                onClick = onCompleteTrace,
                containerColor = LeafGreen,
                shadowColor = Color(0xFF288200),
                modifier = Modifier
                    .weight(1f)
                    .testTag("finish_trace_button")
            )
        }
    }
}

private data class FloatingBubble(
    val id: Int,
    val glyph: String,
    val isTarget: Boolean,
    val baseX: Float,
    var yFraction: Float,
    val speed: Float,
    val phaseOffset: Float,
    val color: Color
)

private data class PopBurst(
    val xFraction: Float,
    val yFraction: Float,
    val color: Color
)

@Composable
private fun BubblePopGamePane(
    letter: PersianLetter,
    onPopMatch: () -> Unit,
    onWrongPop: () -> Unit,
    onCompleteGame: () -> Unit
) {
    val distractors = remember(letter.id) {
        CurriculumCatalog.letters.filter { it.id != letter.id }.shuffled().take(4)
    }
    var score by remember(letter.id) { mutableIntStateOf(0) }
    var roundKey by remember(letter.id) { mutableIntStateOf(0) }
    var frameTick by remember { mutableFloatStateOf(0f) }
    var lastBurst by remember { mutableStateOf<PopBurst?>(null) }
    val burstAnim = remember { Animatable(0f) }
    val targetGoal = 5

    val bubbles = remember(letter.id, roundKey) {
        mutableStateListOf<FloatingBubble>().apply {
            val palette = listOf(SoftMint, SunnyMarigold, CoralPeach, LavenderBerry, SkyBlue)
            repeat(7) { idx ->
                val isMatch = idx % 2 == 0
                val glyph = if (isMatch) letter.glyph else distractors[idx % distractors.size].glyph
                add(
                    FloatingBubble(
                        id = idx,
                        glyph = glyph,
                        isTarget = isMatch,
                        baseX = 0.14f + (idx % 4) * 0.22f + Random.nextFloat() * 0.05f,
                        yFraction = 0.18f + (idx / 2) * 0.22f,
                        speed = 0.0055f + Random.nextFloat() * 0.004f,
                        phaseOffset = idx * 0.9f,
                        color = palette[idx % palette.size]
                    )
                )
            }
        }
    }

    LaunchedEffect(lastBurst) {
        if (lastBurst != null) {
            burstAnim.snapTo(0f)
            burstAnim.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
            lastBurst = null
        }
    }

    LaunchedEffect(letter.id, roundKey) {
        while (true) {
            delay(30L)
            frameTick += 0.08f
            for (i in bubbles.indices) {
                val b = bubbles[i]
                var nextY = b.yFraction - b.speed
                if (nextY < -0.14f) {
                    nextY = 1.06f
                }
                bubbles[i] = b.copy(yFraction = nextY)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ClayCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = SkyBlueContainer.copy(alpha = 0.55f),
            borderColor = SkyBlue
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CartoonGlossyBubble(
                        accentColor = letter.accentColor,
                        size = 54.dp,
                        squashTrigger = score
                    ) {
                        Text(
                            text = letter.displayGlyph,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepInk
                        )
                    }
                    Text(
                        text = "فقط حباب «${letter.displayGlyph}» رو بترکون!",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepInk
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${score.toPersianDigits()}/${targetGoal.toPersianDigits()}",
                        style = MaterialTheme.typography.titleLarge,
                        color = SunnyMarigoldDark
                    )
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = SunnyMarigoldDark,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Animated Cartoon Sky Arena with Jelly Soap Bubbles & Aligned Pop Ring Burst
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(SkyBlueContainer, CreamSky)
                    )
                )
                .border(2.5.dp, SkyBlue.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
        ) {
            CartoonSkyWorld(modifier = Modifier.fillMaxSize(), showRollingHills = true)

            val widthPx = maxWidth
            val heightPx = maxHeight
            val bubbleSize = 86.dp

            // Pop burst ring animation
            lastBurst?.let { burst ->
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width * burst.xFraction
                    val cy = size.height * burst.yFraction
                    val t = burstAnim.value
                    drawCircle(
                        color = burst.color.copy(alpha = (1f - t).coerceIn(0f, 1f)),
                        radius = 36f + t * 96f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 8f * (1f - t * 0.6f))
                    )
                    for (k in 0 until 8) {
                        val a = k * 45.0 * PI / 180.0
                        val px = cx + (cos(a) * (30f + t * 84f)).toFloat()
                        val py = cy + (sin(a) * (30f + t * 84f)).toFloat()
                        drawCircle(
                            color = SunnyMarigold.copy(alpha = (1f - t).coerceIn(0f, 1f)),
                            radius = 9f * (1f - t * 0.5f),
                            center = Offset(px, py)
                        )
                    }
                }
            }

            bubbles.forEach { bubble ->
                val swayX = sin(frameTick + bubble.phaseOffset) * 0.035f
                val xFrac = (bubble.baseX + swayX).coerceIn(0.06f, 0.86f)
                val xDp = (widthPx - bubbleSize) * xFrac
                val yDp = (heightPx - bubbleSize) * bubble.yFraction
                val centerXFrac = ((xDp + bubbleSize / 2) / widthPx).coerceIn(0.08f, 0.92f)
                val centerYFrac = ((yDp + bubbleSize / 2) / heightPx).coerceIn(0.08f, 0.92f)
                val wobbleX = 1f + sin(frameTick * 1.8f + bubble.phaseOffset) * 0.045f
                val wobbleY = 1f - sin(frameTick * 1.8f + bubble.phaseOffset) * 0.045f

                Box(
                    modifier = Modifier
                        .absoluteOffset(x = xDp, y = yDp)
                        .size(bubbleSize)
                        .graphicsLayer {
                            scaleX = wobbleX
                            scaleY = wobbleY
                        }
                        .clip(CircleShape)
                        .clickable {
                            if (bubble.isTarget) {
                                onPopMatch()
                                lastBurst = PopBurst(centerXFrac, centerYFrac, bubble.color)
                                val nextScore = score + 1
                                score = nextScore
                                val idx = bubbles.indexOfFirst { it.id == bubble.id }
                                if (idx >= 0) {
                                    bubbles[idx] = bubble.copy(
                                        yFraction = 1.08f,
                                        baseX = 0.12f + Random.nextFloat() * 0.72f
                                    )
                                }
                                if (nextScore >= targetGoal) {
                                    onCompleteGame()
                                    score = 0
                                    roundKey++
                                }
                            } else {
                                onWrongPop()
                                lastBurst = PopBurst(centerXFrac, centerYFrac, CoralPeach)
                                val idx = bubbles.indexOfFirst { it.id == bubble.id }
                                if (idx >= 0) {
                                    bubbles[idx] = bubble.copy(yFraction = 1.08f)
                                }
                            }
                        }
                        .testTag("bubble_${bubble.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    // Glossy cartoon 3D soap bubble
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val r = size.minDimension / 2f
                        val c = Offset(r, r)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.85f),
                                    bubble.color.copy(alpha = 0.28f),
                                    bubble.color.copy(alpha = 0.55f)
                                ),
                                center = Offset(c.x - r * 0.25f, c.y - r * 0.25f),
                                radius = r
                            ),
                            radius = r - 3f,
                            center = c
                        )
                        drawCircle(
                            color = bubble.color,
                            radius = r - 3f,
                            center = c,
                            style = Stroke(width = 4f)
                        )
                        drawArc(
                            color = Color.White.copy(alpha = 0.9f),
                            startAngle = 205f,
                            sweepAngle = 60f,
                            useCenter = false,
                            topLeft = Offset(c.x - r * 0.65f, c.y - r * 0.65f),
                            size = Size(r * 1.3f, r * 1.3f),
                            style = Stroke(width = 6f, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = bubble.glyph,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepInk
                    )
                }
            }
        }
    }
}

@Composable
private fun VisualMatchQuizPane(
    targetLetter: PersianLetter,
    onAnswer: (Boolean) -> Unit
) {
    var round by remember(targetLetter.id) { mutableIntStateOf(0) }
    val options = remember(targetLetter.id, round) {
        val distractors = CurriculumCatalog.letters
            .filter { it.id != targetLetter.id }
            .shuffled()
            .take(2)
        (listOf(targetLetter) + distractors).shuffled()
    }
    var selectedId by remember(targetLetter.id, round) { mutableStateOf<String?>(null) }
    var wrongShakeCount by remember(targetLetter.id, round) { mutableIntStateOf(0) }
    var correctBurstCount by remember(targetLetter.id, round) { mutableIntStateOf(0) }
    val wrongShake = remember { Animatable(0f) }

    LaunchedEffect(wrongShakeCount) {
        if (wrongShakeCount > 0) {
            repeat(3) {
                wrongShake.animateTo(12f, tween(50))
                wrongShake.animateTo(-12f, tween(50))
            }
            wrongShake.animateTo(0f, tween(50))
        }
    }

    val maskedWord = remember(targetLetter.id) {
        maskTargetLetter(targetLetter.exampleWord, targetLetter.glyph)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ClayCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = SunnyContainer.copy(alpha = 0.6f),
            borderColor = SunnyMarigold
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                CartoonIllustration(
                    subject = resolveCartoonSubject(targetLetter.exampleWord),
                    accentColor = SunnyMarigold,
                    size = 86.dp
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = maskedWord,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepInk
                    )
                    Text(
                        text = "نشانه گمشده کدومه؟",
                        style = MaterialTheme.typography.titleMedium,
                        color = SunnyMarigoldDark
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            options.forEachIndexed { optIdx, option ->
                val isSelected = selectedId == option.id
                val isCorrect = option.id == targetLetter.id
                val cardColor = when {
                    !isSelected -> Color.White
                    isCorrect -> Color(0xFFDCF5D0)
                    else -> CoralContainer
                }
                CartoonStaggeredPop(
                    index = optIdx,
                    modifier = Modifier.weight(1f)
                ) {
                    ClayCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                            .graphicsLayer {
                                if (isSelected && !isCorrect) {
                                    translationX = wrongShake.value
                                }
                            }
                            .testTag("quiz_option_${option.id}"),
                        containerColor = cardColor,
                        borderColor = if (isSelected && isCorrect) LeafGreen else option.accentColor,
                        onClick = {
                            selectedId = option.id
                            if (isCorrect) correctBurstCount++ else wrongShakeCount++
                            onAnswer(isCorrect)
                        }
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CartoonGlossyBubble(
                                    accentColor = option.accentColor,
                                    size = 86.dp,
                                    isPulsing = isSelected && isCorrect,
                                    squashTrigger = if (isSelected && isCorrect) correctBurstCount else 0
                                ) {
                                    Text(
                                        text = option.displayGlyph,
                                        fontSize = 42.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepInk
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                CartoonIllustration(
                                    subject = resolveCartoonSubject(option.exampleWord),
                                    accentColor = option.accentColor,
                                    size = 34.dp,
                                    showCircleFrame = false
                                )
                            }
                            if (isSelected && isCorrect) {
                                CartoonSparkleBurst(
                                    trigger = correctBurstCount,
                                    accentColor = LeafGreen,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }

        ClayButton(
            text = "دور جدید",
            icon = Icons.Rounded.Refresh,
            onClick = {
                selectedId = null
                round++
            },
            containerColor = SoftMint,
            shadowColor = SoftMintDark
        )
    }
}
