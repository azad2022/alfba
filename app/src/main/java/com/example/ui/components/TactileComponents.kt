package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CoralPeach
import com.example.ui.theme.DeepInk
import com.example.ui.theme.LavenderBerry
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.MutedInk
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SoftMint
import com.example.ui.theme.SoftMintContainer
import com.example.ui.theme.SoftMintDark
import com.example.ui.theme.SunnyContainer
import com.example.ui.theme.SunnyMarigold
import com.example.ui.theme.SunnyMarigoldDark
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

fun Int.toPersianDigits(): String = this.toString().toPersianDigits()

fun String.toPersianDigits(): String {
    val persian = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    val sb = StringBuilder(length)
    for (ch in this) {
        if (ch in '0'..'9') sb.append(persian[ch - '0']) else sb.append(ch)
    }
    return sb.toString()
}

fun String.toAsciiDigits(): String {
    val sb = StringBuilder(length)
    for (ch in this) {
        when (ch) {
            in '0'..'9' -> sb.append(ch)
            in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
            in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
        }
    }
    return sb.toString()
}

private val persianDiacritics = setOf('\u064E', '\u064F', '\u0650', '\u0651', '\u0652', '\u064B', '\u064C', '\u064D')

/**
 * Strips combining harakat before masking the target letter so '؟' never carries a floating diacritic.
 */
fun maskTargetLetter(word: String, targetGlyph: String): String {
    val targetChars = if (targetGlyph == "ا") "آاأ" else targetGlyph
    return buildString {
        for (ch in word) {
            if (ch in persianDiacritics) continue
            append(if (targetChars.contains(ch)) '؟' else ch)
        }
    }
}

@Composable
fun ClayCard(
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White,
    borderColor: Color = SoftBorder,
    shadowColor: Color = borderColor,
    cornerRadius: Dp = 24.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "clay_card_scale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .background(shadowColor.copy(alpha = 0.55f), RoundedCornerShape(cornerRadius))
            .padding(bottom = 5.dp)
            .clip(RoundedCornerShape(cornerRadius))
            .background(containerColor)
            .border(1.5.dp, borderColor, RoundedCornerShape(cornerRadius))
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(),
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun ClayButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = SoftMint,
    shadowColor: Color = SoftMintDark,
    contentColor: Color = Color.White,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "clay_btn_scale"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .scale(scale)
            .background(
                color = if (enabled) shadowColor else Color(0xFFB0B7C0),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(bottom = 5.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(if (enabled) containerColor else Color(0xFFD0D5DD))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = contentColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Animated bouncing hand indicator for pre-readers so no reading is needed to know where to tap.
 */
@Composable
fun AnimatedGuideHand(
    modifier: Modifier = Modifier,
    tint: Color = SunnyMarigoldDark
) {
    val transition = rememberInfiniteTransition(label = "guide_hand")
    val dy by transition.animateFloat(
        initialValue = -4f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hand_bob"
    )
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hand_tap"
    )

    Surface(
        shape = CircleShape,
        color = Color.White,
        shadowElevation = 4.dp,
        border = BorderStroke(1.5.dp, tint),
        modifier = modifier
            .offset { IntOffset(0, dy.roundToInt()) }
            .scale(scale)
            .size(40.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.TouchApp,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

/**
 * Interactive floating garden clouds & sparkles for lively visual atmosphere.
 */
@Composable
fun FloatingGardenBackdrop(modifier: Modifier = Modifier) {
    CartoonSkyWorld(modifier = modifier)
}

/**
 * Highlights the target letter inside a Persian word in bold bright color so pre-readers spot the shape visually.
 */
@Composable
fun HighlightedWordText(
    word: String,
    targetGlyph: String,
    highlightColor: Color,
    fontSizeSp: Int = 34
) {
    val normalizedTarget = if (targetGlyph == "ا") "آاأ" else targetGlyph
    val annotated = buildAnnotatedString {
        word.forEach { ch ->
            if (normalizedTarget.contains(ch)) {
                withStyle(
                    SpanStyle(
                        color = highlightColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = (fontSizeSp + 6).sp
                    )
                ) {
                    append(ch)
                }
            } else {
                withStyle(
                    SpanStyle(
                        color = DeepInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = fontSizeSp.sp
                    )
                ) {
                    append(ch)
                }
            }
        }
    }
    Text(text = annotated)
}

@Composable
fun MascotSpeechBanner(
    message: String,
    isPlaying: Boolean,
    onTapMascot: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bounceTransition = rememberInfiniteTransition(label = "mascot_idle")
    val hopY by bounceTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (isPlaying) -10f else -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isPlaying) 320 else 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascot_hop"
    )

    ClayCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mascot_banner"),
        containerColor = Color.White,
        borderColor = SunnyMarigold.copy(alpha = 0.55f),
        shadowColor = SunnyMarigold.copy(alpha = 0.3f),
        onClick = onTapMascot
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_mascot_sparrow),
                contentDescription = stringResource(R.string.cd_mascot),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .offset { IntOffset(0, hopY.roundToInt()) }
                    .size(68.dp)
                    .clip(CircleShape)
                    .border(2.5.dp, SunnyMarigold, CircleShape)
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CartoonIllustration(
                        subject = CartoonSubject.CHICK,
                        accentColor = SunnyMarigold,
                        size = 24.dp,
                        showCircleFrame = false
                    )
                    Text(
                        text = "جیک‌جیکِ باغ الفبا",
                        style = MaterialTheme.typography.titleMedium,
                        color = SunnyMarigoldDark
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = DeepInk
                )
            }
            AnimatedGuideHand(tint = SoftMint)
        }
    }
}

@Composable
fun TopGardenBar(
    title: String,
    stars: Int,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (onBack != null) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.5.dp, SoftBorder),
                    modifier = Modifier
                        .size(50.dp)
                        .testTag("back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = DeepInk
                        )
                    }
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = DeepInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = SunnyContainer,
            border = BorderStroke(1.5.dp, SunnyMarigold)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = SunnyMarigoldDark,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = stars.toPersianDigits(),
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepInk
                )
            }
        }
    }
}

@Composable
fun StarRatingRow(
    stars: Int,
    maxStars: Int = 3,
    starSize: Dp = 20.dp
) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(maxStars) { index ->
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = if (index < stars) SunnyMarigold else Color(0xFFDDE2E7),
                modifier = Modifier.size(starSize)
            )
        }
    }
}

private data class ConfettiParticle(
    val angle: Float,
    val speed: Float,
    val color: Color,
    val radius: Float
)

@Composable
fun CelebrationOverlay(
    message: String?,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn(tween(200)) + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
        exit = fadeOut(tween(180)) + scaleOut()
    ) {
        val progress = remember { Animatable(0f) }
        val spinTransition = rememberInfiniteTransition(label = "celebration_rays")
        val raysRotation by spinTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(9000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "rays_spin"
        )
        val particles = remember(message) {
            val palette = listOf(SunnyMarigold, CoralPeach, SoftMint, LavenderBerry, LeafGreen, SkyBlue)
            List(48) { idx ->
                ConfettiParticle(
                    angle = (idx * 7.5f) + Random.nextFloat() * 14f,
                    speed = 200f + Random.nextFloat() * 380f,
                    color = palette[idx % palette.size],
                    radius = 9f + Random.nextFloat() * 12f
                )
            }
        }

        LaunchedEffect(message) {
            if (message != null) {
                progress.snapTo(0f)
                progress.animateTo(1f, tween(1350, easing = LinearEasing))
                delay(1600)
                onDismiss()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.38f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                // Spinning cartoon sunburst rays
                for (i in 0 until 12) {
                    val deg = raysRotation + i * 30f
                    val rad1 = Math.toRadians((deg - 6f).toDouble())
                    val rad2 = Math.toRadians((deg + 6f).toDouble())
                    val rayLen = size.maxDimension * 0.55f
                    val rayPath = androidx.compose.ui.graphics.Path().apply {
                        moveTo(center.x, center.y)
                        lineTo(center.x + (cos(rad1) * rayLen).toFloat(), center.y + (sin(rad1) * rayLen).toFloat())
                        lineTo(center.x + (cos(rad2) * rayLen).toFloat(), center.y + (sin(rad2) * rayLen).toFloat())
                        close()
                    }
                    drawPath(rayPath, color = SunnyMarigold.copy(alpha = 0.14f))
                }

                val t = progress.value
                particles.forEachIndexed { idx, p ->
                    val rad = Math.toRadians(p.angle.toDouble())
                    val dist = p.speed * t * 1.5f
                    val x = center.x + (cos(rad) * dist).toFloat()
                    val y = center.y + (sin(rad) * dist).toFloat() + (180f * t * t)
                    val alpha = (1f - t * 0.75f).coerceIn(0f, 1f)
                    if (idx % 2 == 0) {
                        drawCircle(
                            color = p.color.copy(alpha = alpha),
                            radius = p.radius,
                            center = Offset(x, y)
                        )
                    } else {
                        drawRect(
                            color = p.color.copy(alpha = alpha),
                            topLeft = Offset(x - p.radius, y - p.radius * 0.6f),
                            size = androidx.compose.ui.geometry.Size(p.radius * 2f, p.radius * 1.2f)
                        )
                    }
                }
            }

            ClayCard(
                modifier = Modifier
                    .padding(32.dp)
                    .fillMaxWidth(),
                containerColor = Color.White,
                borderColor = SunnyMarigold,
                shadowColor = SunnyMarigoldDark
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CartoonIllustration(
                            subject = CartoonSubject.SPARKLE,
                            accentColor = SunnyMarigold,
                            size = 52.dp
                        )
                        CartoonIllustration(
                            subject = CartoonSubject.TROPHY,
                            accentColor = SunnyMarigold,
                            size = 74.dp
                        )
                        CartoonIllustration(
                            subject = CartoonSubject.BUTTERFLY,
                            accentColor = CoralPeach,
                            size = 52.dp
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = message.orEmpty(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = DeepInk,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    ClayButton(
                        text = "بریم بعدی!",
                        onClick = onDismiss,
                        containerColor = SunnyMarigold,
                        shadowColor = SunnyMarigoldDark,
                        contentColor = DeepInk
                    )
                }
            }
        }
    }
}

@Composable
fun ParentGateDialog(
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit
) {
    val a = remember { Random.nextInt(3, 9) }
    val b = remember { Random.nextInt(4, 9) }
    val expected = a * b
    var answerInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = LavenderBerry,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "قفل منطقه والدین",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "برای ورود به بخش والدین، حاصل ضرب زیر را وارد کنید:",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MutedInk
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SoftMintContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${a.toPersianDigits()} × ${b.toPersianDigits()} = ؟",
                        style = MaterialTheme.typography.headlineLarge,
                        color = DeepInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                OutlinedTextField(
                    value = answerInput,
                    onValueChange = {
                        answerInput = it.toAsciiDigits().take(3)
                        errorMsg = false
                    },
                    label = { Text("پاسخ عددی") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = errorMsg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("parent_gate_input")
                )
                if (errorMsg) {
                    Text(
                        text = "پاسخ درست نبود، دوباره تلاش کنید.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CoralPeach
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = answerInput.toAsciiDigits().toIntOrNull()
                    if (parsed == expected) {
                        onUnlocked()
                    } else {
                        errorMsg = true
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SoftMint),
                modifier = Modifier.testTag("parent_gate_confirm")
            ) {
                Text("ورود")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف")
            }
        }
    )
}

@Composable
fun TeacherCompanionDock(
    subtitle: String,
    isSpeaking: Boolean,
    onTapTeacher: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "teacher_dock_pulse")
    val ringScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isSpeaking) 1.18f else 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isSpeaking) 380 else 1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "teacher_ring"
    )
    val bobY by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (isSpeaking) -5f else -1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isSpeaking) 340 else 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "teacher_bob"
    )

    ClayCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("teacher_companion_dock"),
        containerColor = Color.White,
        borderColor = if (isSpeaking) SoftMint else CoralPeach.copy(alpha = 0.6f),
        shadowColor = if (isSpeaking) SoftMintDark.copy(alpha = 0.45f) else CoralPeach.copy(alpha = 0.3f),
        cornerRadius = 26.dp,
        onClick = onTapTeacher
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(58.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .scale(ringScale)
                        .clip(CircleShape)
                        .background(
                            if (isSpeaking) SoftMint.copy(alpha = 0.25f)
                            else SunnyContainer
                        )
                )
                Image(
                    painter = painterResource(id = R.drawable.img_teacher_sara),
                    contentDescription = "خانم سارا معلم مهربان",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .offset { IntOffset(0, bobY.roundToInt()) }
                        .size(52.dp)
                        .clip(CircleShape)
                        .border(2.dp, if (isSpeaking) SoftMint else SunnyMarigold, CircleShape)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = null,
                        tint = if (isSpeaking) SoftMintDark else CoralPeach,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "خانم سارا",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSpeaking) SoftMintDark else CoralPeach
                    )
                    if (isSpeaking) {
                        CartoonSoundWaveBars(
                            isActive = true,
                            barColor = SoftMint
                        )
                    }
                }
                AnimatedContent(
                    targetState = subtitle,
                    transitionSpec = {
                        fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                    },
                    label = "teacher_subtitle_anim"
                ) { textToDisplay ->
                    Text(
                        text = textToDisplay,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DeepInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = if (isSpeaking) SoftMint else SunnyMarigold,
                modifier = Modifier
                    .size(48.dp)
                    .scale(if (isSpeaking) ringScale else 1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.cd_speak),
                        tint = if (isSpeaking) Color.White else DeepInk,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

