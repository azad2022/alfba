package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.CurriculumCatalog
import com.example.ui.components.CartoonIllustration
import com.example.ui.components.CartoonSparkleBurst
import com.example.ui.components.ClayButton
import com.example.ui.components.ClayCard
import com.example.ui.components.TopGardenBar
import com.example.ui.components.resolveCartoonSubject
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralPeach
import com.example.ui.theme.CoralPeachDark
import com.example.ui.theme.CreamSky
import com.example.ui.theme.DeepInk
import com.example.ui.theme.LavenderBerry
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.LavenderDark
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.MutedInk
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SoftMint
import com.example.ui.theme.SoftMintContainer
import com.example.ui.theme.SunnyContainer
import com.example.ui.viewmodel.AlefbaUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SentenceBuilderScreen(
    state: AlefbaUiState,
    onTapWord: () -> Unit,
    onSnapCorrect: () -> Unit,
    onRetry: () -> Unit,
    onSentenceCompleted: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val lessons = CurriculumCatalog.sentenceLessons
    var currentIndex by remember { mutableIntStateOf(0) }
    val lesson = lessons[currentIndex]

    val scrambledWordIndices = remember(lesson.id) {
        val original = lesson.words.indices.toList()
        if (original.size <= 1) original
        else {
            var candidate = original.shuffled()
            if (candidate == original) candidate = original.reversed()
            candidate
        }
    }
    val pickedIndices = remember(lesson.id) { mutableStateListOf<Int>() }
    var wrongWordIdx by remember(lesson.id) { mutableIntStateOf(-1) }
    var wrongShakeTrigger by remember(lesson.id) { mutableIntStateOf(0) }
    val wrongShakeX = remember { Animatable(0f) }

    LaunchedEffect(wrongShakeTrigger) {
        if (wrongShakeTrigger > 0) {
            repeat(3) {
                wrongShakeX.animateTo(11f, tween(45))
                wrongShakeX.animateTo(-11f, tween(45))
            }
            wrongShakeX.animateTo(0f, tween(45))
            wrongWordIdx = -1
        }
    }

    val builtWords = pickedIndices.map { lesson.words[it] }
    val isSolved = builtWords == lesson.words

    val solvedScale by animateFloatAsState(
        targetValue = if (isSolved) 1.04f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "sentence_pop"
    )
    val cardBob = rememberInfiniteTransition(label = "sentence_card_bob")
    val bobOffset by cardBob.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "word_card_bob"
    )

    val slotColors = listOf(SoftMintContainer, SunnyContainer, LavenderContainer, SkyBlueContainer)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamSky)
    ) {
        TopGardenBar(
            title = "دنیای جمله‌ها",
            stars = state.totalStars,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Image(
                    painter = painterResource(id = R.drawable.img_stage_sentences),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(106.dp)
                        .clip(RoundedCornerShape(22.dp))
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(lessons) { idx, item ->
                        val done = state.sentenceProgress[item.id]?.completed == true
                        val selected = idx == currentIndex
                        Surface(
                            onClick = { currentIndex = idx },
                            shape = RoundedCornerShape(16.dp),
                            color = when {
                                selected -> CoralPeach
                                done -> Color(0xFFDCF5D0)
                                else -> Color.White
                            },
                            border = BorderStroke(1.5.dp, if (selected) CoralPeachDark else SoftBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CartoonIllustration(
                                    subject = resolveCartoonSubject(item.fullSentence),
                                    accentColor = CoralPeach,
                                    size = 26.dp,
                                    showCircleFrame = false
                                )
                                Text(
                                    text = (idx + 1).toPersianDigits(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) Color.White else DeepInk
                                )
                                if (done) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = if (selected) Color.White else LeafGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                ClayCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(solvedScale),
                    containerColor = Color.White,
                    borderColor = CoralPeach
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CartoonIllustration(
                            subject = resolveCartoonSubject(lesson.fullSentence),
                            accentColor = CoralPeach,
                            size = 72.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = lesson.fullSentence,
                                style = MaterialTheme.typography.titleLarge,
                                color = DeepInk
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                lesson.words.forEachIndexed { wIdx, w ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        CartoonIllustration(
                                            subject = resolveCartoonSubject(w),
                                            accentColor = CoralPeach,
                                            size = 28.dp,
                                            showCircleFrame = false
                                        )
                                        if (wIdx < lesson.words.lastIndex) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = null,
                                                tint = CoralPeach,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = if (isSolved) Color(0xFFDCF5D0) else Color.White,
                    borderColor = if (isSolved) LeafGreen else SoftMint
                ) {
                    Text(
                        text = if (isSolved) "عالی! داستان کامل شد" else "کارت‌های تصویر را به ترتیب بچین:",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepInk
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        lesson.words.forEachIndexed { slotIdx, expectedWord ->
                            val isFilled = slotIdx < builtWords.size
                            val slotPop by animateFloatAsState(
                                targetValue = if (isFilled) 1.05f else 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "sentence_slot_pop_$slotIdx"
                            )
                            val slotBg = slotColors[slotIdx % slotColors.size]
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isFilled) slotBg else slotBg.copy(alpha = 0.4f),
                                border = BorderStroke(
                                    if (slotIdx == builtWords.size) 2.dp else 1.5.dp,
                                    if (isFilled) SoftMint else SoftBorder
                                ),
                                modifier = Modifier.scale(slotPop)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    CartoonIllustration(
                                        subject = resolveCartoonSubject(expectedWord),
                                        accentColor = LavenderBerry,
                                        size = 24.dp,
                                        showCircleFrame = false
                                    )
                                    Text(
                                        text = if (isFilled) builtWords[slotIdx] else expectedWord,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isFilled) DeepInk else DeepInk.copy(alpha = 0.25f)
                                    )
                                }
                            }
                        }
                    }
                    if (isSolved) {
                        CartoonSparkleBurst(
                            trigger = pickedIndices.size,
                            accentColor = LeafGreen,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                        )
                    }
                }
            }

            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    scrambledWordIndices.forEachIndexed { idx, wordIdx ->
                        val used = pickedIndices.contains(wordIdx)
                        val isWrong = wrongWordIdx == wordIdx
                        val wordText = lesson.words[wordIdx]
                        ClayCard(
                            modifier = Modifier
                                .graphicsLayer {
                                    if (!used && !isSolved) {
                                        translationY = if (idx % 2 == 0) bobOffset else -bobOffset
                                    }
                                    if (isWrong) {
                                        translationX = wrongShakeX.value
                                    }
                                }
                                .testTag("sentence_word_$wordIdx"),
                            containerColor = when {
                                isWrong -> CoralContainer
                                used -> Color(0xFFE9ECEF)
                                else -> Color.White
                            },
                            borderColor = when {
                                isWrong -> CoralPeach
                                used -> SoftBorder
                                else -> LavenderBerry
                            },
                            shadowColor = if (used) SoftBorder else LavenderDark,
                            onClick = if (used || isSolved) null else {
                                {
                                    val expected = lesson.words[pickedIndices.size]
                                    if (wordText == expected) {
                                        wrongWordIdx = -1
                                        pickedIndices.add(wordIdx)
                                        onSnapCorrect()
                                        if (pickedIndices.size == lesson.words.size) {
                                            onSentenceCompleted(lesson.id, lesson.fullSentence)
                                        }
                                    } else {
                                        onTapWord()
                                        wrongWordIdx = wordIdx
                                        wrongShakeTrigger++
                                        onRetry()
                                    }
                                }
                            }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CartoonIllustration(
                                    subject = resolveCartoonSubject(wordText),
                                    accentColor = LavenderBerry,
                                    size = 30.dp,
                                    showCircleFrame = false,
                                    isActive = !used
                                )
                                Text(
                                    text = wordText,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (used) MutedInk else DeepInk
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ClayButton(
                        text = "برگردون",
                        icon = Icons.Rounded.Backspace,
                        enabled = pickedIndices.isNotEmpty() && !isSolved,
                        onClick = {
                            if (pickedIndices.isNotEmpty()) pickedIndices.removeAt(pickedIndices.lastIndex)
                        },
                        containerColor = CoralPeach,
                        shadowColor = CoralPeachDark,
                        modifier = Modifier.weight(1f)
                    )
                    ClayButton(
                        text = "جمله بعدی",
                        onClick = { currentIndex = (currentIndex + 1) % lessons.size },
                        containerColor = LavenderBerry,
                        shadowColor = LavenderDark,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("next_sentence_button")
                    )
                }
            }
        }
    }
}
