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
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.MutedInk
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SoftMint
import com.example.ui.theme.SoftMintContainer
import com.example.ui.theme.SoftMintDark
import com.example.ui.theme.SunnyContainer
import com.example.ui.theme.SunnyMarigold
import com.example.ui.theme.SunnyMarigoldDark
import com.example.ui.viewmodel.AlefbaUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordBuilderScreen(
    state: AlefbaUiState,
    onTapTile: () -> Unit,
    onSnapCorrect: () -> Unit,
    onRetry: () -> Unit,
    onWordCompleted: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val words = CurriculumCatalog.wordLessons
    var currentIndex by remember { mutableIntStateOf(0) }
    val currentWord = words[currentIndex]

    var showGhostGuides by remember { mutableStateOf(true) }

    val scrambledIndices = remember(currentWord.id) {
        val original = currentWord.letterTiles.indices.toList()
        if (original.size <= 1) original
        else {
            var candidate = original.shuffled()
            if (candidate == original) candidate = original.reversed()
            candidate
        }
    }
    val pickedTileIndices = remember(currentWord.id) { mutableStateListOf<Int>() }
    var wrongTileIndex by remember(currentWord.id) { mutableIntStateOf(-1) }
    var wrongShakeTrigger by remember(currentWord.id) { mutableIntStateOf(0) }
    val wrongShakeX = remember { Animatable(0f) }

    LaunchedEffect(wrongShakeTrigger) {
        if (wrongShakeTrigger > 0) {
            repeat(3) {
                wrongShakeX.animateTo(11f, tween(45))
                wrongShakeX.animateTo(-11f, tween(45))
            }
            wrongShakeX.animateTo(0f, tween(45))
            wrongTileIndex = -1
        }
    }

    val builtLetters = pickedTileIndices.map { currentWord.letterTiles[it] }
    val isSolved = builtLetters == currentWord.letterTiles

    val solvedScale by animateFloatAsState(
        targetValue = if (isSolved) 1.05f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "word_solved_pop"
    )
    val tileIdle = rememberInfiniteTransition(label = "tile_hover")
    val tileHover by tileIdle.animateFloat(
        initialValue = -2f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tile_tilt"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamSky)
    ) {
        TopGardenBar(
            title = "کارگاه کلمه‌سازی",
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
                    painter = painterResource(id = R.drawable.img_stage_words),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                        .clip(RoundedCornerShape(22.dp))
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(words) { idx, lesson ->
                        val done = state.wordProgress[lesson.id]?.completed == true
                        val selected = idx == currentIndex
                        Surface(
                            onClick = { currentIndex = idx },
                            shape = RoundedCornerShape(16.dp),
                            color = when {
                                selected -> SunnyMarigold
                                done -> SoftMintContainer
                                else -> Color.White
                            },
                            border = BorderStroke(1.5.dp, if (selected) SunnyMarigoldDark else SoftBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CartoonIllustration(
                                    subject = resolveCartoonSubject(lesson.word),
                                    accentColor = SunnyMarigold,
                                    size = 26.dp,
                                    showCircleFrame = false
                                )
                                Text(
                                    text = lesson.word,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepInk
                                )
                                if (done) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = LeafGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Cartoon Word Card with Animated Wobble Badge & Color Syllables
            item {
                ClayCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(solvedScale),
                    containerColor = Color.White,
                    borderColor = SunnyMarigold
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
                            Text(
                                text = "${(currentIndex + 1).toPersianDigits()} / ${words.size.toPersianDigits()}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MutedInk
                            )
                            IconButton(onClick = { showGhostGuides = !showGhostGuides }) {
                                Icon(
                                    imageVector = if (showGhostGuides) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                    contentDescription = "راهنمای کمرنگ حروف",
                                    tint = SoftMintDark
                                )
                            }
                        }

                        CartoonIllustration(
                            subject = resolveCartoonSubject(currentWord.word),
                            accentColor = SunnyMarigold,
                            size = 88.dp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = currentWord.word,
                            style = MaterialTheme.typography.displayMedium,
                            color = DeepInk
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        val syllableColors = listOf(SunnyContainer, SoftMintContainer, Color(0xFFEBE6FF))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            currentWord.syllables.forEachIndexed { sIdx, syl ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = syllableColors[sIdx % syllableColors.size]
                                ) {
                                    Text(
                                        text = syl,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = DeepInk,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = if (isSolved) Color(0xFFDCF5D0) else SoftMintContainer.copy(alpha = 0.45f),
                    borderColor = if (isSolved) LeafGreen else SoftMint
                ) {
                    Text(
                        text = if (isSolved) "آفرین! کلمه کامل شد" else "حروف هم‌شکل را توی خانه‌ها بگذار:",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepInk
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        currentWord.letterTiles.forEachIndexed { slotIdx, expectedGlyph ->
                            val isFilled = slotIdx < builtLetters.size
                            val isNextSlot = slotIdx == builtLetters.size
                            val slotPop by animateFloatAsState(
                                targetValue = if (isFilled) 1.06f else 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "word_slot_pop_$slotIdx"
                            )
                            val displayText = when {
                                isFilled -> builtLetters[slotIdx]
                                showGhostGuides -> expectedGlyph
                                else -> "؟"
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = when {
                                    isFilled -> Color.White
                                    isNextSlot -> SunnyContainer.copy(alpha = 0.7f)
                                    else -> Color.White.copy(alpha = 0.65f)
                                },
                                border = BorderStroke(
                                    width = if (isNextSlot) 2.5.dp else 1.5.dp,
                                    color = when {
                                        isFilled -> SoftMint
                                        isNextSlot -> SunnyMarigoldDark
                                        else -> SoftBorder
                                    }
                                ),
                                modifier = Modifier
                                    .size(58.dp)
                                    .scale(slotPop)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = displayText,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            isFilled -> DeepInk
                                            showGhostGuides -> DeepInk.copy(alpha = 0.24f)
                                            else -> MutedInk
                                        }
                                    )
                                }
                            }
                        }
                    }
                    if (isSolved) {
                        CartoonSparkleBurst(
                            trigger = pickedTileIndices.size,
                            accentColor = LeafGreen,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                        )
                    }
                }
            }

            // Gently tilting Cartoon Wooden Letter Tiles with Wrong-Tap Shake
            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    scrambledIndices.forEachIndexed { i, tileIndex ->
                        val isUsed = pickedTileIndices.contains(tileIndex)
                        val isWrong = wrongTileIndex == tileIndex
                        val glyph = currentWord.letterTiles[tileIndex]
                        ClayCard(
                            modifier = Modifier
                                .size(70.dp)
                                .graphicsLayer {
                                    if (!isUsed && !isSolved) {
                                        rotationZ = if (i % 2 == 0) tileHover else -tileHover
                                    }
                                    if (isWrong) {
                                        translationX = wrongShakeX.value
                                    }
                                }
                                .testTag("word_tile_$tileIndex"),
                            containerColor = when {
                                isWrong -> CoralContainer
                                isUsed -> Color(0xFFE9ECEF)
                                else -> Color.White
                            },
                            borderColor = when {
                                isWrong -> CoralPeach
                                isUsed -> SoftBorder
                                else -> SunnyMarigold
                            },
                            shadowColor = if (isUsed) SoftBorder else SunnyMarigoldDark,
                            onClick = if (isUsed || isSolved) null else {
                                {
                                    val expectedNext = currentWord.letterTiles[pickedTileIndices.size]
                                    if (glyph == expectedNext) {
                                        wrongTileIndex = -1
                                        pickedTileIndices.add(tileIndex)
                                        onSnapCorrect()
                                        if (pickedTileIndices.size == currentWord.letterTiles.size) {
                                            onWordCompleted(currentWord.id, currentWord.word)
                                        }
                                    } else {
                                        onTapTile()
                                        wrongTileIndex = tileIndex
                                        wrongShakeTrigger++
                                        onRetry()
                                    }
                                }
                            }
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = glyph,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isUsed) MutedInk else DeepInk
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
                        enabled = pickedTileIndices.isNotEmpty() && !isSolved,
                        onClick = {
                            if (pickedTileIndices.isNotEmpty()) {
                                pickedTileIndices.removeAt(pickedTileIndices.lastIndex)
                            }
                        },
                        containerColor = CoralPeach,
                        shadowColor = CoralPeachDark,
                        modifier = Modifier.weight(1f)
                    )
                    ClayButton(
                        text = "کلمه بعدی",
                        onClick = { currentIndex = (currentIndex + 1) % words.size },
                        containerColor = SoftMint,
                        shadowColor = SoftMintDark,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("next_word_button")
                    )
                }
            }
        }
    }
}
