package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.CurriculumCatalog
import com.example.domain.model.PersianLetter
import com.example.ui.components.CartoonGlossyBubble
import com.example.ui.components.CartoonIllustration
import com.example.ui.components.CartoonSparkleBurst
import com.example.ui.components.CartoonStaggeredPop
import com.example.ui.components.CartoonSubject
import com.example.ui.components.ClayButton
import com.example.ui.components.ClayCard
import com.example.ui.components.TopGardenBar
import com.example.ui.components.maskTargetLetter
import com.example.ui.components.resolveCartoonSubject
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CreamSky
import com.example.ui.theme.DeepInk
import com.example.ui.theme.LavenderBerry
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.LavenderDark
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.MutedInk
import com.example.ui.theme.SoftMint
import com.example.ui.theme.SoftMintDark
import com.example.ui.viewmodel.AlefbaUiState

@Composable
fun SpacedReviewScreen(
    state: AlefbaUiState,
    onAnswer: (PersianLetter, Boolean) -> Unit,
    onBack: () -> Unit
) {
    // Snapshot once when opening the screen so DB progress updates don't mutate the active quiz queue mid-session
    val reviewQueue = remember {
        state.dueReviewLetters.ifEmpty { CurriculumCatalog.letters.take(5) }
    }
    var stepIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var answeredCurrent by remember { mutableStateOf<String?>(null) }
    var burstTrigger by remember { mutableIntStateOf(0) }
    var shakeTrigger by remember { mutableIntStateOf(0) }
    val wrongShake = remember { Animatable(0f) }

    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0) {
            repeat(3) {
                wrongShake.animateTo(12f, tween(50))
                wrongShake.animateTo(-12f, tween(50))
            }
            wrongShake.animateTo(0f, tween(50))
        }
    }

    val finished = stepIndex >= reviewQueue.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamSky)
    ) {
        TopGardenBar(
            title = "بازی مرور تصویری",
            stars = state.totalStars,
            onBack = onBack
        )

        if (finished) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                CartoonStaggeredPop(index = 0) {
                    ClayCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = Color.White,
                        borderColor = LeafGreen
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CartoonIllustration(
                                subject = CartoonSubject.TROPHY,
                                accentColor = LeafGreen,
                                size = 88.dp
                            )
                            Text(
                                text = "آفرین قهرمان!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = DeepInk
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${correctCount.toPersianDigits()} / ${reviewQueue.size.toPersianDigits()}",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = LavenderBerry
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = LeafGreen,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            ClayButton(
                                text = "برگشت به باغ",
                                onClick = onBack,
                                containerColor = SoftMint,
                                shadowColor = SoftMintDark
                            )
                        }
                    }
                }
            }
        } else {
            val target = reviewQueue[stepIndex]
            val choices = remember(target.id, stepIndex) {
                val distractors = CurriculumCatalog.letters
                    .filter { it.id != target.id }
                    .shuffled()
                    .take(2)
                (listOf(target) + distractors).shuffled()
            }

            val maskedWord = remember(target.id) {
                maskTargetLetter(target.exampleWord, target.glyph)
            }

            val progressAnim by animateFloatAsState(
                targetValue = (stepIndex + 1).toFloat() / reviewQueue.size.toFloat(),
                animationSpec = spring(stiffness = Spring.StiffnessLow),
                label = "review_progress"
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LinearProgressIndicator(
                    progress = { progressAnim },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(50)),
                    color = LavenderBerry,
                    trackColor = LavenderContainer
                )

                Text(
                    text = "${(stepIndex + 1).toPersianDigits()} / ${reviewQueue.size.toPersianDigits()}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MutedInk
                )

                AnimatedContent(
                    targetState = stepIndex,
                    transitionSpec = {
                        (fadeIn(tween(240)) + scaleIn(initialScale = 0.94f)) togetherWith fadeOut(tween(150))
                    },
                    label = "review_step_anim"
                ) { _ ->
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // 100% Visual Clue Card (Animated Wobble Badge + Missing-Letter Word)
                        ClayCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = LavenderContainer,
                            borderColor = LavenderBerry
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                CartoonIllustration(
                                    subject = resolveCartoonSubject(target.exampleWord),
                                    accentColor = LavenderBerry,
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
                                        color = LavenderDark
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            choices.forEachIndexed { idx, option ->
                                val picked = answeredCurrent == option.id
                                val isRight = option.id == target.id
                                CartoonStaggeredPop(
                                    index = idx,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    ClayCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(175.dp)
                                            .graphicsLayer {
                                                if (picked && !isRight) {
                                                    translationX = wrongShake.value
                                                }
                                            }
                                            .testTag("review_choice_${option.id}"),
                                        containerColor = when {
                                            !picked -> Color.White
                                            isRight -> Color(0xFFDCF5D0)
                                            else -> CoralContainer
                                        },
                                        borderColor = if (picked && isRight) LeafGreen else option.accentColor,
                                        onClick = {
                                            if (answeredCurrent == null) {
                                                answeredCurrent = option.id
                                                if (isRight) {
                                                    correctCount++
                                                    burstTrigger++
                                                } else {
                                                    shakeTrigger++
                                                }
                                                onAnswer(target, isRight)
                                            }
                                        }
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                CartoonGlossyBubble(
                                                    accentColor = option.accentColor,
                                                    size = 84.dp,
                                                    isPulsing = picked && isRight,
                                                    squashTrigger = if (picked && isRight) burstTrigger else 0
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
                                            if (picked && isRight) {
                                                CartoonSparkleBurst(
                                                    trigger = burstTrigger,
                                                    accentColor = LeafGreen,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                if (answeredCurrent != null) {
                    ClayButton(
                        text = if (stepIndex == reviewQueue.lastIndex) "دیدن نتیجه" else "بعدی",
                        icon = if (stepIndex == reviewQueue.lastIndex) Icons.Rounded.EmojiEvents else Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = {
                            answeredCurrent = null
                            stepIndex++
                        },
                        containerColor = LavenderBerry,
                        shadowColor = LavenderDark,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("review_next_button")
                    )
                }
            }
        }
    }
}
