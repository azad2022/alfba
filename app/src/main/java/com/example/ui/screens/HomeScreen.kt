package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.curriculum.CurriculumCatalog
import com.example.ui.components.AnimatedGuideHand
import com.example.ui.components.CartoonIllustration
import com.example.ui.components.CartoonSkyWorld
import com.example.ui.components.CartoonSparkleBurst
import com.example.ui.components.CartoonStaggeredPop
import com.example.ui.components.CartoonSubject
import com.example.ui.components.ClayButton
import com.example.ui.components.ClayCard
import com.example.ui.components.MascotSpeechBanner
import com.example.ui.components.toPersianDigits
import kotlin.math.roundToInt
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralPeach
import com.example.ui.theme.CoralPeachDark
import com.example.ui.theme.CreamSky
import com.example.ui.theme.DeepInk
import com.example.ui.theme.LavenderBerry
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.LavenderDark
import com.example.ui.theme.MutedInk
import com.example.ui.theme.SoftMint
import com.example.ui.theme.SoftMintContainer
import com.example.ui.theme.SoftMintDark
import com.example.ui.theme.SunnyContainer
import com.example.ui.theme.SunnyMarigold
import com.example.ui.theme.SunnyMarigoldDark
import com.example.ui.viewmodel.AlefbaUiState

@Composable
fun HomeScreen(
    state: AlefbaUiState,
    isSpeaking: Boolean,
    onTapMascot: () -> Unit,
    onClaimGift: () -> Unit,
    onOpenAlphabetMap: () -> Unit,
    onOpenWordBuilder: () -> Unit,
    onOpenSentenceBuilder: () -> Unit,
    onOpenSpacedReview: () -> Unit,
    onOpenBadges: () -> Unit,
    onOpenParentGate: () -> Unit
) {
    val giftAnim = rememberInfiniteTransition(label = "gift_anim")
    val giftScale by giftAnim.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gift_scale"
    )
    val giftWiggle by giftAnim.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(360, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gift_wiggle"
    )

    val balloonFloat by giftAnim.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(1450, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "balloon_float"
    )

    val mascotCheers = remember {
        listOf(
            "بزن بریم بازی و یادگیری!",
            "با من نشانه‌ها رو پیدا کن!",
            "هر بازی پر از ستاره طلاییه!"
        )
    }
    var mascotCheerIdx by remember { mutableIntStateOf(0) }
    var mascotBurstTrigger by remember { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamSky),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Animated Cartoon Sky + Hero Garden Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_garden),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF4CC9F0).copy(alpha = 0.25f),
                                    Color.Transparent,
                                    CreamSky
                                )
                            )
                        )
                )

                // Living Cartoon Sun, Clouds, and Flapping Butterfly
                CartoonSkyWorld(modifier = Modifier.fillMaxSize())

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatPill(
                                icon = {
                                    Icon(
                                        Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = SunnyMarigoldDark,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                text = state.totalStars.toPersianDigits(),
                                bgColor = SunnyContainer
                            )
                            StatPill(
                                icon = {
                                    Icon(
                                        Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = CoralPeach,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                text = state.settings.streakDays.toPersianDigits(),
                                bgColor = CoralContainer
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                onClick = onOpenBadges,
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.96f),
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .size(50.dp)
                                    .testTag("badges_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.EmojiEvents,
                                        contentDescription = stringResource(R.string.cd_badges),
                                        tint = SunnyMarigoldDark,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                            Surface(
                                onClick = onOpenParentGate,
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.96f),
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .size(50.dp)
                                    .testTag("parent_settings_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.Settings,
                                        contentDescription = stringResource(R.string.cd_parent_settings),
                                        tint = DeepInk,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "باغ الفبا",
                            style = MaterialTheme.typography.displayMedium,
                            color = DeepInk
                        )

                        // Floating cartoon letter balloons
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(
                                "ا" to SoftMint,
                                "ب" to SunnyMarigold,
                                "س" to CoralPeach
                            ).forEachIndexed { idx, (glyph, color) ->
                                val dy = if (idx % 2 == 0) balloonFloat else -balloonFloat
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.92f),
                                    shadowElevation = 4.dp,
                                    border = BorderStroke(2.dp, color),
                                    modifier = Modifier
                                        .size(38.dp)
                                        .offset { IntOffset(0, dy.roundToInt()) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = glyph,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepInk
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Hopping Cartoon Mascot Banner with tap sparkle burst
        item {
            CartoonStaggeredPop(index = 0) {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    MascotSpeechBanner(
                        message = mascotCheers[mascotCheerIdx],
                        isPlaying = isSpeaking,
                        onTapMascot = {
                            mascotBurstTrigger++
                            mascotCheerIdx = (mascotCheerIdx + 1) % mascotCheers.size
                            onTapMascot()
                        }
                    )
                    CartoonSparkleBurst(
                        trigger = mascotBurstTrigger,
                        accentColor = SunnyMarigold,
                        modifier = Modifier.matchParentSize()
                    )
                }
            }
        }

        // Wiggling Daily Gift Chest
        if (state.canClaimDailyGift) {
            item {
                ClayCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .scale(giftScale)
                        .testTag("daily_gift_card"),
                    containerColor = SunnyContainer,
                    borderColor = SunnyMarigold,
                    shadowColor = SunnyMarigoldDark,
                    onClick = onClaimGift
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.graphicsLayer { rotationZ = giftWiggle }) {
                            CartoonIllustration(
                                subject = CartoonSubject.GIFT,
                                accentColor = SunnyMarigold,
                                size = 58.dp
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "+۵ ستاره طلایی",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = DeepInk
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = SunnyMarigoldDark,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = "هدیه امروز تو",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedInk
                            )
                        }
                        AnimatedGuideHand(tint = SunnyMarigoldDark)
                    }
                }
            }
        }

        // Stage 1: Alphabet Garden
        item {
            CartoonStaggeredPop(index = 1) {
                VisualStageCard(
                    visualBadge = "آ ب پ",
                    subject = CartoonSubject.FLOWER,
                    title = stringResource(R.string.stage_letters_title),
                    subtitle = "بازی حباب، خط‌کشی و شکل حروف",
                    progressText = "${state.masteredLettersCount.toPersianDigits()} / ${CurriculumCatalog.letters.size.toPersianDigits()}",
                    progress = state.masteredLettersCount.toFloat() / CurriculumCatalog.letters.size.toFloat(),
                    accentColor = SoftMint,
                    shadowColor = SoftMintDark,
                    containerColor = SoftMintContainer.copy(alpha = 0.6f),
                    imageRes = null,
                    showGuideHand = state.masteredLettersCount == 0,
                    onClick = onOpenAlphabetMap,
                    testTag = "stage_letters_card"
                )
            }
        }

        // Stage 2: Word & Syllable Puzzle
        item {
            CartoonStaggeredPop(index = 2) {
                VisualStageCard(
                    visualBadge = "ب + ا = با",
                    subject = CartoonSubject.APPLE,
                    title = stringResource(R.string.stage_words_title),
                    subtitle = "جورچین تصویری کلمه و هجا",
                    progressText = "${state.completedWordsCount.toPersianDigits()} / ${CurriculumCatalog.wordLessons.size.toPersianDigits()}",
                    progress = state.completedWordsCount.toFloat() / CurriculumCatalog.wordLessons.size.toFloat(),
                    accentColor = SunnyMarigold,
                    shadowColor = SunnyMarigoldDark,
                    containerColor = SunnyContainer.copy(alpha = 0.6f),
                    imageRes = R.drawable.img_stage_words,
                    showGuideHand = false,
                    onClick = onOpenWordBuilder,
                    testTag = "stage_words_card"
                )
            }
        }

        // Stage 3: Story Sentences
        item {
            CartoonStaggeredPop(index = 3) {
                VisualStageCard(
                    visualBadge = "بابا + آب",
                    subject = CartoonSubject.BOOK,
                    title = stringResource(R.string.stage_sentences_title),
                    subtitle = "داستان و جمله‌سازی با تصویر",
                    progressText = "${state.completedSentencesCount.toPersianDigits()} / ${CurriculumCatalog.sentenceLessons.size.toPersianDigits()}",
                    progress = state.completedSentencesCount.toFloat() / CurriculumCatalog.sentenceLessons.size.toFloat(),
                    accentColor = CoralPeach,
                    shadowColor = CoralPeachDark,
                    containerColor = CoralContainer.copy(alpha = 0.6f),
                    imageRes = R.drawable.img_stage_sentences,
                    showGuideHand = false,
                    onClick = onOpenSentenceBuilder,
                    testTag = "stage_sentences_card"
                )
            }
        }

        // Visual Memory Review Mission
        item {
            CartoonStaggeredPop(index = 4) {
                ClayCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .testTag("daily_mission_card"),
                    containerColor = LavenderContainer,
                    borderColor = LavenderBerry.copy(alpha = 0.65f),
                    shadowColor = LavenderDark.copy(alpha = 0.4f),
                    onClick = onOpenSpacedReview
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CartoonIllustration(
                            subject = CartoonSubject.TARGET,
                            accentColor = LavenderBerry,
                            size = 58.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "بازی مرور تصویری",
                                style = MaterialTheme.typography.titleLarge,
                                color = DeepInk
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CartoonIllustration(
                                    subject = CartoonSubject.APPLE,
                                    accentColor = CoralPeach,
                                    size = 28.dp,
                                    showCircleFrame = false
                                )
                                Text(
                                    text = "؟یب",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = LavenderDark
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = LavenderDark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White
                                ) {
                                    Text(
                                        text = "س",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = LavenderDark,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        ClayButton(
                            text = "بازی!",
                            icon = Icons.Rounded.PlayArrow,
                            onClick = onOpenSpacedReview,
                            containerColor = LavenderBerry,
                            shadowColor = LavenderDark
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatPill(
    icon: @Composable () -> Unit,
    text: String,
    bgColor: Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = bgColor.copy(alpha = 0.96f),
        border = BorderStroke(1.5.dp, Color.White),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            icon()
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = DeepInk
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VisualStageCard(
    visualBadge: String,
    subject: CartoonSubject,
    title: String,
    subtitle: String,
    progressText: String,
    progress: Float,
    accentColor: Color,
    shadowColor: Color,
    containerColor: Color,
    imageRes: Int?,
    showGuideHand: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    ClayCard(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .testTag(testTag),
        containerColor = Color.White,
        borderColor = accentColor.copy(alpha = 0.6f),
        shadowColor = shadowColor.copy(alpha = 0.35f),
        onClick = onClick
    ) {
        if (imageRes != null) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CartoonIllustration(
                subject = subject,
                accentColor = accentColor,
                size = 62.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepInk
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = containerColor
                    ) {
                        Text(
                            text = visualBadge,
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepInk,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedInk
                )
            }
            if (showGuideHand) {
                AnimatedGuideHand(tint = accentColor)
            } else {
                Surface(
                    shape = CircleShape,
                    color = accentColor,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val animatedProgress by animateFloatAsState(
            targetValue = progress.coerceIn(0f, 1f),
            animationSpec = spring(stiffness = Spring.StiffnessLow),
            label = "stage_progress_anim"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .weight(1f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(50)),
                color = accentColor,
                trackColor = Color(0xFFEDF1F5)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = progressText,
                style = MaterialTheme.typography.labelLarge,
                color = DeepInk,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
