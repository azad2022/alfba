package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.CurriculumCatalog
import com.example.domain.model.PersianLetter
import com.example.ui.components.AnimatedGuideHand
import com.example.ui.components.CartoonGlossyBubble
import com.example.ui.components.CartoonIllustration
import com.example.ui.components.CartoonStaggeredPop
import com.example.ui.components.ClayCard
import com.example.ui.components.StarRatingRow
import com.example.ui.components.TopGardenBar
import com.example.ui.components.resolveCartoonSubject
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.CreamSky
import com.example.ui.theme.DeepInk
import com.example.ui.theme.LockedStone
import com.example.ui.theme.MutedInk
import com.example.ui.theme.SoftMint
import com.example.ui.viewmodel.AlefbaUiState
import kotlin.math.roundToInt

@Composable
fun AlphabetMapScreen(
    state: AlefbaUiState,
    isChapterUnlocked: (Int) -> Boolean,
    onLetterClick: (PersianLetter) -> Unit,
    onLockedChapterTap: (Int) -> Unit,
    onBack: () -> Unit
) {
    val activePulse = rememberInfiniteTransition(label = "active_letter_pulse")
    val pulseScale by activePulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.055f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "letter_pulse"
    )
    val flowerSway by activePulse.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flower_sway"
    )
    val roadDashPhase by activePulse.animateFloat(
        initialValue = 0f,
        targetValue = 42f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "road_dash_march"
    )
    var lockedShakeTrigger by remember { mutableIntStateOf(0) }
    val lockedShakeX = remember { Animatable(0f) }
    LaunchedEffect(lockedShakeTrigger) {
        if (lockedShakeTrigger > 0) {
            repeat(3) {
                lockedShakeX.animateTo(10f, tween(45))
                lockedShakeX.animateTo(-10f, tween(45))
            }
            lockedShakeX.animateTo(0f, tween(45))
        }
    }

    val nextRecommendedId = CurriculumCatalog.letters.firstOrNull { letter ->
        isChapterUnlocked(letter.chapterIndex) && (state.letterProgress[letter.id]?.stars ?: 0) == 0
    }?.id

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamSky)
    ) {
        TopGardenBar(
            title = "نقشه باغ نشانه‌ها",
            stars = state.totalStars,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            CurriculumCatalog.chapters.forEach { chapter ->
                val unlocked = isChapterUnlocked(chapter.index)
                val chapterLetters = CurriculumCatalog.letters.filter { it.chapterIndex == chapter.index }

                item(key = "chapter_${chapter.index}") {
                    CartoonStaggeredPop(index = chapter.index - 1) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Cartoon Chapter Header Card
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = if (unlocked) chapter.accentColor.copy(alpha = 0.16f) else Color(0xFFECEFF3),
                            border = BorderStroke(
                                2.dp,
                                if (unlocked) chapter.accentColor else LockedStone
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CartoonIllustration(
                                    subject = resolveCartoonSubject(chapter.title),
                                    accentColor = if (unlocked) chapter.accentColor else LockedStone,
                                    isActive = unlocked,
                                    size = 54.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = chapter.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = DeepInk
                                    )
                                    Text(
                                        text = if (unlocked) chapter.subtitle
                                        else "با گرفتن ستاره در ۵ نشانه باغ قبل باز می‌شود",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedInk
                                    )
                                }
                                if (!unlocked) {
                                    Icon(
                                        Icons.Rounded.Lock,
                                        contentDescription = "قفل",
                                        tint = MutedInk,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }

                        // Winding Cartoon Garden Path connecting stepped letter stones
                        Box(modifier = Modifier.fillMaxWidth()) {
                            // Drawn dashed cartoon dirt/sunlit garden path behind the cards
                            Canvas(
                                modifier = Modifier
                                    .matchParentSize()
                                    .padding(vertical = 36.dp)
                            ) {
                                val rows = (chapterLetters.size + 1) / 2
                                val rowStep = size.height / rows.coerceAtLeast(1)
                                val path = Path().apply {
                                    moveTo(size.width * 0.72f, rowStep * 0.25f)
                                    for (r in 0 until rows) {
                                        val y = rowStep * (r + 0.5f)
                                        val nextY = rowStep * (r + 1.25f)
                                        if (r % 2 == 0) {
                                            lineTo(size.width * 0.28f, y)
                                            if (r < rows - 1) {
                                                quadraticTo(
                                                    size.width * 0.14f, (y + nextY) * 0.5f,
                                                    size.width * 0.28f, nextY
                                                )
                                            }
                                        } else {
                                            lineTo(size.width * 0.72f, y)
                                            if (r < rows - 1) {
                                                quadraticTo(
                                                    size.width * 0.86f, (y + nextY) * 0.5f,
                                                    size.width * 0.72f, nextY
                                                )
                                            }
                                        }
                                    }
                                }
                                drawPath(
                                    path = path,
                                    color = if (unlocked) chapter.accentColor.copy(alpha = 0.42f)
                                    else Color(0xFFD5DCE4),
                                    style = Stroke(
                                        width = 14f,
                                        pathEffect = PathEffect.dashPathEffect(
                                            floatArrayOf(24f, 18f),
                                            if (unlocked) roadDashPhase else 0f
                                        ),
                                        cap = StrokeCap.Round
                                    )
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                chapterLetters.chunked(2).forEachIndexed { rowIdx, pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        pair.forEachIndexed { colIdx, letter ->
                                            val progress = state.letterProgress[letter.id]
                                            val stars = progress?.stars ?: 0
                                            val isNext = letter.id == nextRecommendedId
                                            val staggerOffsetY = if ((rowIdx + colIdx) % 2 == 1) 12 else 0

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .offset { IntOffset(0, staggerOffsetY) }
                                            ) {
                                                LetterTile(
                                                    letter = letter,
                                                    stars = stars,
                                                    unlocked = unlocked,
                                                    isHighlighted = isNext,
                                                    pulseScale = if (isNext) pulseScale else 1f,
                                                    flowerSway = flowerSway,
                                                    onClick = {
                                                        if (unlocked) onLetterClick(letter)
                                                        else {
                                                            lockedShakeTrigger++
                                                            onLockedChapterTap(chapter.index)
                                                        }
                                                    },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .graphicsLayer {
                                                            if (!unlocked) translationX = lockedShakeX.value
                                                        }
                                                )
                                                if (isNext) {
                                                    AnimatedGuideHand(
                                                        modifier = Modifier
                                                            .align(Alignment.BottomEnd)
                                                            .padding(8.dp),
                                                        tint = SoftMint
                                                    )
                                                }
                                            }
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LetterTile(
    letter: PersianLetter,
    stars: Int,
    unlocked: Boolean,
    isHighlighted: Boolean,
    pulseScale: Float,
    flowerSway: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ClayCard(
        modifier = modifier
            .scale(pulseScale)
            .alpha(if (unlocked) 1f else 0.65f)
            .testTag("letter_tile_${letter.id}"),
        containerColor = if (unlocked) Color.White else Color(0xFFF3F5F7),
        borderColor = when {
            !unlocked -> LockedStone
            isHighlighted -> SoftMint
            else -> letter.accentColor.copy(alpha = 0.6f)
        },
        shadowColor = if (unlocked) letter.accentColor.copy(alpha = 0.38f) else LockedStone,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = letter.accentColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = letter.orderIndex.toPersianDigits(),
                        style = MaterialTheme.typography.labelLarge,
                        color = DeepInk,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                CartoonIllustration(
                    subject = resolveCartoonSubject(letter.exampleWord),
                    accentColor = letter.accentColor,
                    size = 34.dp,
                    showCircleFrame = false,
                    isActive = unlocked,
                    modifier = Modifier.graphicsLayer {
                        if (unlocked) rotationZ = flowerSway * 0.6f
                    }
                )
            }

            if (unlocked) {
                CartoonGlossyBubble(
                    accentColor = letter.accentColor,
                    size = 78.dp,
                    isPulsing = isHighlighted
                ) {
                    Text(
                        text = letter.displayGlyph,
                        style = MaterialTheme.typography.displayMedium,
                        color = DeepInk,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFE5E9EF),
                    modifier = Modifier.size(78.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Lock,
                            contentDescription = "قفل",
                            tint = MutedInk,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }

            Text(
                text = letter.exampleWord,
                style = MaterialTheme.typography.titleMedium,
                color = DeepInk,
                textAlign = TextAlign.Center
            )

            StarRatingRow(stars = stars)
        }
    }
}
