package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CoralPeach
import com.example.ui.theme.DeepInk
import com.example.ui.theme.LavenderBerry
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftMint
import com.example.ui.theme.SunnyMarigold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class CartoonSubject {
    DAD, MOM, GIRL, CHILD,
    APPLE, WATER, BREAD, POMEGRANATE, BERRY, WATERMELON, CORN, JELLY, HONEY,
    SUN, CLOUD, RAIN, RAINBOW, FLOWER, TREE, LEAF, SEEDS,
    BUTTERFLY, CHICK, BEE, BIRD, LION, ELEPHANT, GIRAFFE, FOX, SQUIRREL, CAT, RABBIT, SNAIL, PARROT, SWAN,
    BOOK, BASKET, UMBRELLA, BOWL, POND, SHELL, PLANE, BALL, TRIANGLE,
    BOAT, SPARKLE, GIFT, TROPHY, TARGET, PENCIL, BUBBLE, HEART_HAND
}

fun resolveCartoonSubject(keyword: String): CartoonSubject {
    val clean = keyword.trim().trimEnd('.', '!', '؟')
    return when {
        clean.contains("قایق") -> CartoonSubject.BOAT
        clean.contains("بابا") -> CartoonSubject.DAD
        clean.contains("مادر") -> CartoonSubject.MOM
        clean.contains("سارا") -> CartoonSubject.GIRL
        clean == "من" -> CartoonSubject.CHILD
        clean.contains("سیب") -> CartoonSubject.APPLE
        clean.contains("بارید") || clean.contains("باران") -> CartoonSubject.RAIN
        clean.contains("آب") || clean.contains("لیوان") -> CartoonSubject.WATER
        clean.contains("نان") -> CartoonSubject.BREAD
        clean.contains("انار") -> CartoonSubject.POMEGRANATE
        clean.contains("توت") -> CartoonSubject.BERRY
        clean.contains("هندوانه") -> CartoonSubject.WATERMELON
        clean.contains("ذرت") -> CartoonSubject.CORN
        clean.contains("ژله") -> CartoonSubject.JELLY
        clean.contains("زنبور") -> CartoonSubject.BEE
        clean.contains("عسل") || clean.contains("شیرین") -> CartoonSubject.HONEY
        clean.contains("جنگل") || clean.contains("درخت") -> CartoonSubject.TREE
        clean.contains("خورشید") || clean.contains("آفتاب") || clean.contains("زرد") -> CartoonSubject.SUN
        clean.contains("آسمان") || clean.contains("ابر") -> CartoonSubject.CLOUD
        clean.contains("رنگین") -> CartoonSubject.RAINBOW
        clean.contains("گربه") -> CartoonSubject.CAT
        clean.contains("گل") || clean.contains("یاس") || clean.contains("غنچه") -> CartoonSubject.FLOWER
        clean.contains("برگ") || clean.contains("سبز") || clean.contains("جوانه") -> CartoonSubject.LEAF
        clean.contains("دانه") -> CartoonSubject.SEEDS
        clean.contains("پروانه") -> CartoonSubject.BUTTERFLY
        clean.contains("جوجه") -> CartoonSubject.CHICK
        clean.contains("قو") -> CartoonSubject.SWAN
        clean.contains("طوطی") -> CartoonSubject.PARROT
        clean.contains("دارکوب") || clean.contains("کبوتر") || clean.contains("لک") -> CartoonSubject.BIRD
        clean.contains("شیر") -> CartoonSubject.LION
        clean.contains("فیل") -> CartoonSubject.ELEPHANT
        clean.contains("زرافه") -> CartoonSubject.GIRAFFE
        clean.contains("روباه") -> CartoonSubject.FOX
        clean.contains("سنجاب") -> CartoonSubject.SQUIRREL
        clean.contains("خرگوش") -> CartoonSubject.RABBIT
        clean.contains("حلزون") -> CartoonSubject.SNAIL
        clean.contains("کتاب") || clean.contains("می‌خوانم") || clean.contains("داستان") -> CartoonSubject.BOOK
        clean.contains("سبد") || clean.contains("آورد") -> CartoonSubject.BASKET
        clean.contains("چتر") -> CartoonSubject.UMBRELLA
        clean.contains("ظرف") -> CartoonSubject.BOWL
        clean.contains("حوض") -> CartoonSubject.POND
        clean.contains("صدف") -> CartoonSubject.SHELL
        clean.contains("هواپیما") -> CartoonSubject.PLANE
        clean.contains("ورزش") -> CartoonSubject.BALL
        clean.contains("مثلث") -> CartoonSubject.TRIANGLE
        clean.contains("داد") || clean.contains("دارد") || clean.contains("خورد") -> CartoonSubject.HEART_HAND
        clean.contains("حباب") -> CartoonSubject.BUBBLE
        clean.contains("جشن") || clean.contains("قهرمان") || clean.contains("جام") || clean.contains("فرمانروا") -> CartoonSubject.TROPHY
        clean.contains("هدیه") || clean.contains("معمار") || clean.contains("ساخت") -> CartoonSubject.GIFT
        clean.contains("مرور") || clean.contains("هدف") -> CartoonSubject.TARGET
        clean.contains("خط") || clean.contains("نویس") || clean.contains("نقاشی") -> CartoonSubject.PENCIL
        clean.contains("باغ") -> CartoonSubject.FLOWER
        else -> CartoonSubject.SPARKLE
    }
}

/**
 * Custom-drawn, lively animated cartoon illustration badge — never uses phone keyboard emojis.
 * Features blinking eyes, swaying/bobbing motion, rosy cheeks, and glossy 2.5D shading.
 */
@Composable
fun CartoonIllustration(
    subject: CartoonSubject,
    accentColor: Color = SunnyMarigold,
    size: Dp = 64.dp,
    showCircleFrame: Boolean = true,
    isActive: Boolean = true,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "cartoon_art_${subject.name}")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "art_phase"
    )
    val bob by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "art_bob"
    )

    val frameModifier = if (showCircleFrame) {
        modifier
            .size(size)
            .graphicsLayer {
                if (isActive) {
                    translationY = bob * 2.5f
                    rotationZ = bob * 2.5f
                }
            }
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(Color.White, accentColor.copy(alpha = 0.20f))
                )
            )
            .border(2.dp, accentColor, CircleShape)
            .padding((size.value * 0.10f).dp)
    } else {
        modifier
            .size(size)
            .graphicsLayer {
                if (isActive) {
                    translationY = bob * 2f
                }
            }
    }

    Box(modifier = frameModifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val animPhase = if (isActive) phase else 0f
            val animBob = if (isActive) bob else 0f
            val isBlinking = isActive && sin(animPhase * 1.5f) > 0.92f
            when (subject) {
                CartoonSubject.DAD -> drawCartoonDad(animBob, isBlinking)
                CartoonSubject.MOM -> drawCartoonMom(animBob, isBlinking)
                CartoonSubject.GIRL, CartoonSubject.CHILD -> drawCartoonGirl(animBob, isBlinking)
                CartoonSubject.APPLE -> drawCartoonApple(animBob, isBlinking)
                CartoonSubject.WATER -> drawCartoonWaterDrop(animPhase, animBob, isBlinking)
                CartoonSubject.BREAD -> drawCartoonBread(animPhase)
                CartoonSubject.POMEGRANATE -> drawCartoonPomegranate(animBob, isBlinking)
                CartoonSubject.BERRY -> drawCartoonBerry(animBob, isBlinking)
                CartoonSubject.WATERMELON -> drawCartoonWatermelon(animBob, isBlinking)
                CartoonSubject.CORN -> drawCartoonCorn(animBob, isBlinking)
                CartoonSubject.JELLY -> drawCartoonJelly(animPhase, isBlinking)
                CartoonSubject.HONEY -> drawCartoonHoneyJar(animPhase, isBlinking)
                CartoonSubject.SUN -> drawCartoonSun(animPhase, isBlinking)
                CartoonSubject.CLOUD -> drawCartoonCloudFace(animBob, isBlinking)
                CartoonSubject.RAIN -> drawCartoonRainCloud(animPhase, isBlinking)
                CartoonSubject.RAINBOW -> drawCartoonRainbow(animBob)
                CartoonSubject.FLOWER -> drawCartoonFlower(animPhase, isBlinking)
                CartoonSubject.TREE -> drawCartoonTree(animBob)
                CartoonSubject.LEAF -> drawCartoonLeaf(animBob)
                CartoonSubject.SEEDS -> drawCartoonSeeds(animBob)
                CartoonSubject.BUTTERFLY -> drawCartoonButterflyArt(animPhase)
                CartoonSubject.CHICK -> drawCartoonChick(animPhase, animBob, isBlinking)
                CartoonSubject.BEE -> drawCartoonBee(animPhase, isBlinking)
                CartoonSubject.BIRD, CartoonSubject.SWAN, CartoonSubject.PARROT -> drawCartoonBird(subject, animPhase, isBlinking)
                CartoonSubject.LION -> drawCartoonLion(animBob, isBlinking)
                CartoonSubject.ELEPHANT -> drawCartoonElephant(animBob, isBlinking)
                CartoonSubject.GIRAFFE, CartoonSubject.FOX, CartoonSubject.SQUIRREL,
                CartoonSubject.CAT, CartoonSubject.RABBIT -> drawCartoonCuteAnimal(subject, animBob, isBlinking)
                CartoonSubject.SNAIL -> drawCartoonSnail(animBob, isBlinking)
                CartoonSubject.BOOK -> drawCartoonBook(animPhase)
                CartoonSubject.BASKET -> drawCartoonBasket(animBob)
                CartoonSubject.UMBRELLA -> drawCartoonUmbrella(animBob)
                CartoonSubject.BOWL -> drawCartoonBowl(animBob)
                CartoonSubject.POND -> drawCartoonPond(animPhase)
                CartoonSubject.SHELL -> drawCartoonShell(animBob)
                CartoonSubject.PLANE -> drawCartoonPlane(animBob)
                CartoonSubject.BALL -> drawCartoonBall(animPhase)
                CartoonSubject.TRIANGLE -> drawCartoonTriangle(animBob, isBlinking)
                CartoonSubject.BOAT -> drawCartoonBoat(animBob)
                CartoonSubject.GIFT -> drawCartoonGift(animBob)
                CartoonSubject.TROPHY -> drawCartoonTrophy(animPhase)
                CartoonSubject.TARGET -> drawCartoonTarget(animBob)
                CartoonSubject.PENCIL -> drawCartoonPencil(animBob)
                CartoonSubject.BUBBLE -> drawCartoonBubbleCluster(animPhase)
                CartoonSubject.HEART_HAND -> drawCartoonHeartGift(animBob)
                CartoonSubject.SPARKLE -> drawCartoonStarSparkle(animPhase, isBlinking)
            }
        }
    }
}

private fun DrawScope.drawCuteFace(
    cx: Float,
    cy: Float,
    scale: Float,
    isBlinking: Boolean,
    mouthSmile: Boolean = true
) {
    val eyeOffsetX = scale * 0.22f
    val eyeY = cy - scale * 0.05f
    val eyeR = (scale * 0.07f).coerceAtLeast(2.2f)

    // Rosy cheeks
    drawCircle(Color(0xFFFF8FA3).copy(alpha = 0.6f), radius = scale * 0.11f, center = Offset(cx - scale * 0.34f, cy + scale * 0.11f))
    drawCircle(Color(0xFFFF8FA3).copy(alpha = 0.6f), radius = scale * 0.11f, center = Offset(cx + scale * 0.34f, cy + scale * 0.11f))

    if (isBlinking) {
        drawLine(DeepInk, Offset(cx - eyeOffsetX - eyeR, eyeY), Offset(cx - eyeOffsetX + eyeR, eyeY), strokeWidth = 2.6f, cap = StrokeCap.Round)
        drawLine(DeepInk, Offset(cx + eyeOffsetX - eyeR, eyeY), Offset(cx + eyeOffsetX + eyeR, eyeY), strokeWidth = 2.6f, cap = StrokeCap.Round)
    } else {
        drawCircle(DeepInk, radius = eyeR, center = Offset(cx - eyeOffsetX, eyeY))
        drawCircle(DeepInk, radius = eyeR, center = Offset(cx + eyeOffsetX, eyeY))
        drawCircle(Color.White, radius = eyeR * 0.36f, center = Offset(cx - eyeOffsetX - eyeR * 0.2f, eyeY - eyeR * 0.2f))
        drawCircle(Color.White, radius = eyeR * 0.36f, center = Offset(cx + eyeOffsetX - eyeR * 0.2f, eyeY - eyeR * 0.2f))
    }

    if (mouthSmile) {
        drawArc(
            color = DeepInk,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - scale * 0.18f, cy + scale * 0.01f),
            size = Size(scale * 0.36f, scale * 0.24f),
            style = Stroke(width = (scale * 0.06f).coerceAtLeast(2.2f), cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawCartoonDad(bob: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val headY = h * 0.44f + bob * 1.5f
    val r = minOf(w, h) * 0.28f

    // Blue collared shirt shoulders
    drawArc(
        color = SkyBlue,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(cx - w * 0.36f, h * 0.64f),
        size = Size(w * 0.72f, h * 0.60f)
    )
    // White collar V
    val collar = Path().apply {
        moveTo(cx - r * 0.35f, h * 0.68f)
        lineTo(cx, h * 0.80f)
        lineTo(cx + r * 0.35f, h * 0.68f)
        close()
    }
    drawPath(collar, Color.White)

    // Ears
    drawCircle(Color(0xFFFFD6B8), radius = r * 0.24f, center = Offset(cx - r * 0.95f, headY + r * 0.05f))
    drawCircle(Color(0xFFFFD6B8), radius = r * 0.24f, center = Offset(cx + r * 0.95f, headY + r * 0.05f))

    // Head
    drawCircle(Color(0xFFFFDFC4), radius = r, center = Offset(cx, headY))
    drawCircle(Color(0xFFE0B495), radius = r, center = Offset(cx, headY), style = Stroke(width = 2.5f))

    // Neat hair
    drawArc(
        color = Color(0xFF3E2723),
        startAngle = 185f,
        sweepAngle = 170f,
        useCenter = true,
        topLeft = Offset(cx - r * 1.02f, headY - r * 1.06f),
        size = Size(r * 2.04f, r * 1.18f)
    )

    drawCuteFace(cx, headY + r * 0.06f, r * 0.9f, isBlinking, mouthSmile = false)

    // Warm friendly mustache + happy smile beneath
    drawArc(
        color = Color(0xFF3E2723),
        startAngle = 190f,
        sweepAngle = 160f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.42f, headY + r * 0.24f),
        size = Size(r * 0.84f, r * 0.28f),
        style = Stroke(width = (r * 0.16f).coerceAtLeast(3.5f), cap = StrokeCap.Round)
    )
    drawArc(
        color = CoralPeach,
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.24f, headY + r * 0.38f),
        size = Size(r * 0.48f, r * 0.24f),
        style = Stroke(width = 2.5f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawCartoonMom(bob: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val headY = h * 0.45f + bob * 1.5f
    val r = minOf(w, h) * 0.26f

    // Warm pastel lavender headscarf drape
    drawArc(
        color = LavenderBerry,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(cx - w * 0.38f, h * 0.58f),
        size = Size(w * 0.76f, h * 0.68f)
    )
    drawCircle(LavenderBerry, radius = r * 1.28f, center = Offset(cx, headY - r * 0.05f))
    drawCircle(Color(0xFF5A40DB), radius = r * 1.28f, center = Offset(cx, headY - r * 0.05f), style = Stroke(width = 2.5f))

    // Cute flower pin on headscarf
    val fx = cx + r * 0.88f
    val fy = headY - r * 0.65f
    drawCircle(SunnyMarigold, radius = r * 0.24f, center = Offset(fx, fy))
    drawCircle(Color.White, radius = r * 0.09f, center = Offset(fx, fy))

    // Face
    drawCircle(Color(0xFFFFE5D0), radius = r * 0.92f, center = Offset(cx, headY + r * 0.06f))
    drawCuteFace(cx, headY + r * 0.08f, r * 0.85f, isBlinking)
}

private fun DrawScope.drawCartoonGirl(bob: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val headY = h * 0.46f + bob * 1.6f
    val r = minOf(w, h) * 0.26f

    // Shirt
    drawArc(
        color = CoralPeach,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(cx - w * 0.34f, h * 0.66f),
        size = Size(w * 0.68f, h * 0.55f)
    )
    // Cute hair puffs on sides
    drawCircle(Color(0xFF4E342E), radius = r * 0.42f, center = Offset(cx - r * 1.05f, headY - r * 0.25f))
    drawCircle(Color(0xFF4E342E), radius = r * 0.42f, center = Offset(cx + r * 1.05f, headY - r * 0.25f))
    drawCircle(SunnyMarigold, radius = r * 0.14f, center = Offset(cx - r * 0.78f, headY - r * 0.52f))
    drawCircle(SunnyMarigold, radius = r * 0.14f, center = Offset(cx + r * 0.78f, headY - r * 0.52f))

    // Face + bangs
    drawCircle(Color(0xFFFFE4CE), radius = r, center = Offset(cx, headY))
    drawArc(
        color = Color(0xFF4E342E),
        startAngle = 185f,
        sweepAngle = 170f,
        useCenter = true,
        topLeft = Offset(cx - r, headY - r * 1.04f),
        size = Size(r * 2f, r * 1.02f)
    )
    drawCuteFace(cx, headY + r * 0.08f, r * 0.88f, isBlinking)
}

private fun DrawScope.drawCartoonApple(bob: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.55f + bob * 1.5f
    val r = minOf(w, h) * 0.33f

    // Stem & bouncing leaf
    drawLine(
        color = Color(0xFF6D4C41),
        start = Offset(cx, cy - r * 0.85f),
        end = Offset(cx + r * 0.08f, cy - r * 1.32f),
        strokeWidth = 4.5f,
        cap = StrokeCap.Round
    )
    rotate(degrees = bob * 10f, pivot = Offset(cx + r * 0.08f, cy - r * 1.15f)) {
        drawOval(
            color = LeafGreen,
            topLeft = Offset(cx + r * 0.04f, cy - r * 1.42f),
            size = Size(r * 0.65f, r * 0.34f)
        )
    }

    // Two overlapping plump apple cheeks for authentic apple silhouette
    val appleBrush = Brush.radialGradient(
        colors = listOf(Color(0xFFFF758F), Color(0xFFE63946)),
        center = Offset(cx - r * 0.22f, cy - r * 0.25f),
        radius = r * 1.35f
    )
    drawCircle(brush = appleBrush, radius = r * 0.86f, center = Offset(cx - r * 0.24f, cy))
    drawCircle(brush = appleBrush, radius = r * 0.86f, center = Offset(cx + r * 0.24f, cy))
    drawCircle(color = Color(0xFFB51724), radius = r * 0.86f, center = Offset(cx - r * 0.24f, cy), style = Stroke(2f))
    drawCircle(color = Color(0xFFB51724), radius = r * 0.86f, center = Offset(cx + r * 0.24f, cy), style = Stroke(2f))
    drawCircle(brush = appleBrush, radius = r * 0.86f, center = Offset(cx, cy + r * 0.06f))

    // Specular shine
    drawOval(
        color = Color.White.copy(alpha = 0.65f),
        topLeft = Offset(cx - r * 0.68f, cy - r * 0.56f),
        size = Size(r * 0.28f, r * 0.44f)
    )
    drawCuteFace(cx, cy + r * 0.04f, r * 0.88f, isBlinking)
}

private fun DrawScope.drawCartoonWaterDrop(phase: Float, bob: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.55f + bob * 2f
    val r = minOf(w, h) * 0.32f

    val dropPath = Path().apply {
        moveTo(cx, cy - r * 1.25f)
        cubicTo(cx + r * 0.8f, cy - r * 0.3f, cx + r * 1.05f, cy + r * 0.4f, cx, cy + r * 0.95f)
        cubicTo(cx - r * 1.05f, cy + r * 0.4f, cx - r * 0.8f, cy - r * 0.3f, cx, cy - r * 1.25f)
        close()
    }
    drawPath(
        path = dropPath,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF90E0EF), SkyBlue),
            center = Offset(cx - r * 0.2f, cy),
            radius = r * 1.3f
        )
    )
    drawPath(dropPath, color = Color(0xFF0077B6), style = Stroke(2.5f))
    drawCircle(Color.White.copy(alpha = 0.7f), radius = r * 0.16f, center = Offset(cx - r * 0.26f, cy - r * 0.25f))

    // Tiny floating splash droplets
    val splashY = cy - r * 0.9f + sin(phase * 2f) * 4f
    drawCircle(SkyBlue.copy(alpha = 0.7f), radius = 3.5f, center = Offset(cx - r * 0.9f, splashY))
    drawCircle(SkyBlue.copy(alpha = 0.7f), radius = 3f, center = Offset(cx + r * 0.9f, splashY + 3f))

    drawCuteFace(cx, cy + r * 0.16f, r * 0.75f, isBlinking)
}

private fun DrawScope.drawCartoonBread(phase: Float) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.62f
    val rw = w * 0.74f
    val rh = h * 0.38f

    // Warm animated steam curls
    val steamRise = (sin(phase) * 3f)
    listOf(-0.22f, 0f, 0.22f).forEach { ox ->
        drawArc(
            color = Color(0xFFB8C4D0),
            startAngle = 210f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(cx + w * ox - 6f, h * 0.18f + steamRise),
            size = Size(12f, 18f),
            style = Stroke(width = 3f, cap = StrokeCap.Round)
        )
    }

    // Golden crust loaf
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFCA68), Color(0xFFE08E32))),
        topLeft = Offset(cx - rw / 2f, cy - rh / 2f),
        size = Size(rw, rh),
        cornerRadius = CornerRadius(rh * 0.48f, rh * 0.48f)
    )
    drawRoundRect(
        color = Color(0xFFB56918),
        topLeft = Offset(cx - rw / 2f, cy - rh / 2f),
        size = Size(rw, rh),
        cornerRadius = CornerRadius(rh * 0.48f, rh * 0.48f),
        style = Stroke(2.5f)
    )
    // Sangak/Barbari dimples & sesame seeds
    listOf(-0.22f, 0f, 0.22f).forEach { ox ->
        drawCircle(Color(0xFFFFF3CD), radius = 3f, center = Offset(cx + w * ox, cy - 3f))
        drawCircle(Color(0xFFFFF3CD), radius = 2.5f, center = Offset(cx + w * ox + 6f, cy + 5f))
    }
}

private fun DrawScope.drawCartoonPomegranate(bob: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.56f + bob * 1.5f
    val r = minOf(w, h) * 0.31f

    // Crown top
    val crown = Path().apply {
        moveTo(cx - r * 0.36f, cy - r * 0.8f)
        lineTo(cx - r * 0.28f, cy - r * 1.2f)
        lineTo(cx, cy - r * 0.96f)
        lineTo(cx + r * 0.28f, cy - r * 1.2f)
        lineTo(cx + r * 0.36f, cy - r * 0.8f)
        close()
    }
    drawPath(crown, Color(0xFFC1121F))
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFF4D6D), Color(0xFFA4133C)), center = Offset(cx - r * 0.2f, cy - r * 0.2f), radius = r * 1.2f),
        radius = r,
        center = Offset(cx, cy)
    )
    drawCircle(Color.White.copy(alpha = 0.5f), radius = r * 0.16f, center = Offset(cx - r * 0.42f, cy - r * 0.38f))
    drawCuteFace(cx, cy + r * 0.05f, r * 0.82f, isBlinking)
}

private fun DrawScope.drawCartoonBerry(bob: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.56f + bob * 1.5f
    val r = minOf(w, h) * 0.32f

    val berryPath = Path().apply {
        moveTo(cx, cy - r * 0.82f)
        cubicTo(cx + r * 1.05f, cy - r * 0.72f, cx + r * 0.82f, cy + r * 0.75f, cx, cy + r * 1.02f)
        cubicTo(cx - r * 0.82f, cy + r * 0.75f, cx - r * 1.05f, cy - r * 0.72f, cx, cy - r * 0.82f)
        close()
    }
    drawPath(berryPath, Color(0xFFFF477E))
    drawOval(LeafGreen, Offset(cx - r * 0.55f, cy - r * 1.05f), Size(r * 0.6f, r * 0.3f))
    drawOval(LeafGreen, Offset(cx - r * 0.05f, cy - r * 1.05f), Size(r * 0.6f, r * 0.3f))
    drawCuteFace(cx, cy + r * 0.02f, r * 0.76f, isBlinking)
}

private fun DrawScope.drawCartoonWatermelon(bob: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.48f + bob * 1.5f
    val r = minOf(w, h) * 0.38f

    drawArc(LeafGreen, 10f, 160f, true, Offset(cx - r, cy - r * 0.5f), Size(r * 2f, r * 1.8f))
    drawArc(Color(0xFFFF4D6D), 14f, 152f, true, Offset(cx - r * 0.86f, cy - r * 0.38f), Size(r * 1.72f, r * 1.55f))
    drawCuteFace(cx, cy + r * 0.42f, r * 0.55f, isBlinking)
}

private fun DrawScope.drawCartoonCorn(bob: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f + bob * 1.5f
    val r = minOf(w, h) * 0.24f

    drawOval(SunnyMarigold, Offset(cx - r * 0.85f, cy - r * 1.4f), Size(r * 1.7f, r * 2.5f))
    drawArc(LeafGreen, 0f, 180f, true, Offset(cx - r * 1.2f, cy - r * 0.1f), Size(r * 2.4f, r * 1.5f))
    drawCuteFace(cx, cy - r * 0.25f, r * 0.9f, isBlinking)
}

private fun DrawScope.drawCartoonJelly(phase: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val wobble = sin(phase * 2f) * 3f
    val r = minOf(w, h) * 0.32f

    drawRoundRect(
        color = Color(0xFFFF5C8A),
        topLeft = Offset(cx - r + wobble * 0.4f, h * 0.30f),
        size = Size(r * 2f - wobble * 0.8f, h * 0.48f),
        cornerRadius = CornerRadius(r * 0.6f, r * 0.6f)
    )
    drawRoundRect(Color.White.copy(alpha = 0.5f), Offset(cx - r * 0.5f, h * 0.36f), Size(r * 0.7f, 6f), CornerRadius(4f, 4f))
    drawCuteFace(cx, h * 0.56f, r * 0.75f, isBlinking)
}

private fun DrawScope.drawCartoonHoneyJar(phase: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val r = minOf(w, h) * 0.30f

    // Jar body
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFD166), SunnyMarigold)),
        topLeft = Offset(cx - r, h * 0.30f),
        size = Size(r * 2f, h * 0.52f),
        cornerRadius = CornerRadius(r * 0.5f, r * 0.5f)
    )
    // Rim + dripping honey drop
    drawRoundRect(Color(0xFF9C6644), Offset(cx - r * 0.82f, h * 0.20f), Size(r * 1.64f, h * 0.14f), CornerRadius(6f, 6f))
    val dripY = h * 0.34f + ((sin(phase) + 1f) * 0.5f) * 8f
    drawCircle(SunnyMarigold, radius = 5f, center = Offset(cx + r * 0.55f, dripY))
    drawCuteFace(cx, h * 0.58f, r * 0.78f, isBlinking)
}

private fun DrawScope.drawCartoonSun(phase: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val r = minOf(w, h) * 0.25f

    rotate(degrees = (phase * 180f / PI).toFloat(), pivot = Offset(cx, cy)) {
        for (i in 0 until 8) {
            val a = i * 45.0 * PI / 180.0
            drawLine(
                SunnyMarigold,
                Offset(cx + (cos(a) * r * 1.25f).toFloat(), cy + (sin(a) * r * 1.25f).toFloat()),
                Offset(cx + (cos(a) * r * 1.62f).toFloat(), cy + (sin(a) * r * 1.62f).toFloat()),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
        }
    }
    drawCircle(SunnyMarigold, radius = r, center = Offset(cx, cy))
    drawCuteFace(cx, cy, r * 0.9f, isBlinking)
}

private fun DrawScope.drawCartoonCloudFace(bob: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.52f + bob * 1.5f
    val r = minOf(w, h) * 0.22f

    val cloudColor = Color(0xFFEAF6FF)
    drawCircle(cloudColor, radius = r, center = Offset(cx - r * 0.9f, cy + r * 0.2f))
    drawCircle(cloudColor, radius = r * 1.25f, center = Offset(cx, cy - r * 0.2f))
    drawCircle(cloudColor, radius = r * 0.95f, center = Offset(cx + r * 0.95f, cy + r * 0.22f))
    drawRoundRect(cloudColor, Offset(cx - r * 1.4f, cy), Size(r * 2.8f, r * 1.15f), CornerRadius(r * 0.5f, r * 0.5f))
    drawCircle(SkyBlue.copy(alpha = 0.35f), radius = r * 1.25f, center = Offset(cx, cy - r * 0.2f), style = Stroke(2f))
    drawCuteFace(cx, cy + r * 0.25f, r * 0.95f, isBlinking)
}

private fun DrawScope.drawCartoonRainCloud(phase: Float, isBlinking: Boolean) {
    drawCartoonCloudFace(bob = 0f, isBlinking = isBlinking)
    val w = size.width
    val h = size.height
    listOf(-0.22f, 0f, 0.22f).forEachIndexed { idx, ox ->
        val fall = ((phase / (2f * PI.toFloat()) + idx * 0.33f) % 1f) * (h * 0.18f)
        drawLine(
            SkyBlue,
            Offset(w * (0.5f + ox), h * 0.72f + fall),
            Offset(w * (0.5f + ox) - 3f, h * 0.80f + fall),
            strokeWidth = 3.5f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawCartoonRainbow(bob: Float) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.70f + bob
    listOf(CoralPeach, SunnyMarigold, LeafGreen, SkyBlue).forEachIndexed { idx, c ->
        val r = minOf(w, h) * (0.42f - idx * 0.065f)
        drawArc(
            color = c,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2f, r * 2f),
            style = Stroke(width = 6f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawCartoonFlower(phase: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.44f
    val r = minOf(w, h) * 0.17f

    // Stem & leaves
    drawLine(LeafGreen, Offset(cx, cy + r), Offset(cx, h * 0.90f), strokeWidth = 5f, cap = StrokeCap.Round)
    drawOval(LeafGreen, Offset(cx + 2f, h * 0.66f), Size(r * 1.1f, r * 0.55f))

    // Rotating petals
    val spinDeg = sin(phase) * 14f
    val petalColors = listOf(CoralPeach, LavenderBerry, SkyBlue, SoftMint, CoralPeach, LavenderBerry)
    rotate(degrees = spinDeg, pivot = Offset(cx, cy)) {
        for (i in 0 until 6) {
            val a = i * 60.0 * PI / 180.0
            drawCircle(
                color = petalColors[i],
                radius = r * 0.88f,
                center = Offset(cx + (cos(a) * r * 1.2f).toFloat(), cy + (sin(a) * r * 1.2f).toFloat())
            )
        }
    }
    drawCircle(SunnyMarigold, radius = r * 1.05f, center = Offset(cx, cy))
    drawCuteFace(cx, cy, r * 0.9f, isBlinking)
}

private fun DrawScope.drawCartoonTree(bob: Float) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    drawRoundRect(Color(0xFF8D5524), Offset(cx - w * 0.09f, h * 0.56f), Size(w * 0.18f, h * 0.34f), CornerRadius(6f, 6f))
    val sway = bob * 2f
    drawCircle(LeafGreen, radius = w * 0.24f, center = Offset(cx - w * 0.15f + sway, h * 0.44f))
    drawCircle(LeafGreen, radius = w * 0.24f, center = Offset(cx + w * 0.15f + sway, h * 0.44f))
    drawCircle(Color(0xFF4CC936), radius = w * 0.26f, center = Offset(cx + sway, h * 0.30f))
    // Tiny apples in tree
    drawCircle(CoralPeach, radius = 4.5f, center = Offset(cx - w * 0.12f + sway, h * 0.40f))
    drawCircle(CoralPeach, radius = 4.5f, center = Offset(cx + w * 0.14f + sway, h * 0.36f))
}

private fun DrawScope.drawCartoonLeaf(bob: Float) {
    val w = size.width
    val h = size.height
    rotate(degrees = -20f + bob * 10f, pivot = Offset(w * 0.5f, h * 0.5f)) {
        drawOval(LeafGreen, Offset(w * 0.18f, h * 0.30f), Size(w * 0.64f, h * 0.38f))
        drawLine(Color.White.copy(alpha = 0.7f), Offset(w * 0.22f, h * 0.49f), Offset(w * 0.76f, h * 0.49f), strokeWidth = 3f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawCartoonSeeds(bob: Float) {
    val w = size.width
    val h = size.height
    listOf(0.32f to 0.55f, 0.50f to 0.40f, 0.66f to 0.58f).forEachIndexed { idx, (fx, fy) ->
        drawOval(
            color = SunnyMarigold,
            topLeft = Offset(w * fx - 7f, h * fy + (if (idx % 2 == 0) bob else -bob) * 2f),
            size = Size(14f, 18f)
        )
    }
}

private fun DrawScope.drawCartoonButterflyArt(phase: Float) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.52f
    val flap = 0.65f + ((sin(phase * 3f) + 1f) * 0.5f) * 0.45f
    val r = minOf(w, h) * 0.28f * flap

    drawOval(LavenderBerry, Offset(cx - r * 1.15f, cy - r * 0.9f), Size(r * 1.1f, r * 1.2f))
    drawOval(CoralPeach, Offset(cx + 2f, cy - r * 0.9f), Size(r * 1.1f, r * 1.2f))
    drawOval(SunnyMarigold, Offset(cx - r * 0.85f, cy + 2f), Size(r * 0.85f, r * 0.85f))
    drawOval(SoftMint, Offset(cx + 2f, cy + 2f), Size(r * 0.85f, r * 0.85f))
    drawRoundRect(DeepInk, Offset(cx - 3.5f, cy - r), Size(7f, r * 1.9f), CornerRadius(4f, 4f))
}

private fun DrawScope.drawCartoonChick(phase: Float, bob: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.54f + bob * 2f
    val r = minOf(w, h) * 0.30f

    val wingAngle = sin(phase * 3f) * 18f
    rotate(degrees = wingAngle, pivot = Offset(cx - r * 0.7f, cy)) {
        drawOval(Color(0xFFFFCA3A), Offset(cx - r * 1.15f, cy - r * 0.2f), Size(r * 0.55f, r * 0.7f))
    }
    rotate(degrees = -wingAngle, pivot = Offset(cx + r * 0.7f, cy)) {
        drawOval(Color(0xFFFFCA3A), Offset(cx + r * 0.60f, cy - r * 0.2f), Size(r * 0.55f, r * 0.7f))
    }
    drawCircle(SunnyMarigold, radius = r, center = Offset(cx, cy))
    drawCuteFace(cx, cy - r * 0.05f, r * 0.8f, isBlinking, mouthSmile = false)
    // Cute orange beak triangle
    val beak = Path().apply {
        moveTo(cx - r * 0.18f, cy + r * 0.1f)
        lineTo(cx + r * 0.18f, cy + r * 0.1f)
        lineTo(cx, cy + r * 0.36f)
        close()
    }
    drawPath(beak, Color(0xFFFF6D00))
}

private fun DrawScope.drawCartoonBee(phase: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.56f + sin(phase * 2f) * 3f
    val r = minOf(w, h) * 0.28f

    val flap = sin(phase * 4f) * 14f
    rotate(flap, Offset(cx - r * 0.3f, cy - r * 0.6f)) {
        drawOval(Color(0xFFE0F7FA), Offset(cx - r * 0.85f, cy - r * 1.25f), Size(r * 0.75f, r * 0.85f))
    }
    rotate(-flap, Offset(cx + r * 0.3f, cy - r * 0.6f)) {
        drawOval(Color(0xFFE0F7FA), Offset(cx + r * 0.1f, cy - r * 1.25f), Size(r * 0.75f, r * 0.85f))
    }
    drawOval(SunnyMarigold, Offset(cx - r * 1.1f, cy - r * 0.75f), Size(r * 2.2f, r * 1.5f))
    drawLine(DeepInk, Offset(cx - r * 0.3f, cy - r * 0.7f), Offset(cx - r * 0.3f, cy + r * 0.7f), strokeWidth = 5f)
    drawLine(DeepInk, Offset(cx + r * 0.35f, cy - r * 0.65f), Offset(cx + r * 0.35f, cy + r * 0.65f), strokeWidth = 5f)
    drawCuteFace(cx - r * 0.25f, cy, r * 0.6f, isBlinking)
}

private fun DrawScope.drawCartoonBird(subject: CartoonSubject, phase: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.54f + sin(phase) * 2f
    val r = minOf(w, h) * 0.28f
    val bodyColor = when (subject) {
        CartoonSubject.PARROT -> LeafGreen
        CartoonSubject.SWAN -> Color(0xFFF5F8FA)
        else -> SkyBlue
    }
    drawCircle(bodyColor, radius = r, center = Offset(cx, cy))
    drawCircle(DeepInk.copy(alpha = 0.15f), radius = r, center = Offset(cx, cy), style = Stroke(2f))
    drawCuteFace(cx, cy - r * 0.05f, r * 0.78f, isBlinking, mouthSmile = false)
    val beak = Path().apply {
        moveTo(cx - r * 0.16f, cy + r * 0.1f)
        lineTo(cx + r * 0.16f, cy + r * 0.1f)
        lineTo(cx, cy + r * 0.35f)
        close()
    }
    drawPath(beak, SunnyMarigold)
}

private fun DrawScope.drawCartoonLion(bob: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.52f + bob * 1.5f
    val r = minOf(w, h) * 0.24f
    for (i in 0 until 8) {
        val a = i * 45.0 * PI / 180.0
        drawCircle(Color(0xFFFF8800), radius = r * 0.48f, center = Offset(cx + (cos(a) * r * 0.9f).toFloat(), cy + (sin(a) * r * 0.9f).toFloat()))
    }
    drawCircle(SunnyMarigold, radius = r, center = Offset(cx, cy))
    drawCuteFace(cx, cy, r * 0.85f, isBlinking)
}

private fun DrawScope.drawCartoonElephant(bob: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.50f + bob * 1.5f
    val r = minOf(w, h) * 0.26f
    drawCircle(Color(0xFF90CAF9), radius = r * 0.85f, center = Offset(cx - r * 0.95f, cy))
    drawCircle(Color(0xFF90CAF9), radius = r * 0.85f, center = Offset(cx + r * 0.95f, cy))
    drawCircle(SkyBlue, radius = r, center = Offset(cx, cy))
    drawCuteFace(cx, cy - r * 0.1f, r * 0.8f, isBlinking, mouthSmile = false)
    drawArc(Color(0xFF64B5F6), 0f, 160f, false, Offset(cx - r * 0.2f, cy + r * 0.15f), Size(r * 0.55f, r * 0.7f), style = Stroke(8f, cap = StrokeCap.Round))
}

private fun DrawScope.drawCartoonCuteAnimal(subject: CartoonSubject, bob: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.56f + bob * 1.5f
    val r = minOf(w, h) * 0.28f
    val fur = when (subject) {
        CartoonSubject.FOX -> Color(0xFFFF7B00)
        CartoonSubject.SQUIRREL -> Color(0xFFA47148)
        CartoonSubject.CAT -> LavenderBerry.copy(alpha = 0.8f)
        CartoonSubject.RABBIT -> Color(0xFFFFD6E0)
        else -> SunnyMarigold
    }
    if (subject == CartoonSubject.RABBIT) {
        drawOval(fur, Offset(cx - r * 0.65f, cy - r * 1.75f), Size(r * 0.45f, r * 1.15f))
        drawOval(fur, Offset(cx + r * 0.20f, cy - r * 1.75f), Size(r * 0.45f, r * 1.15f))
    } else {
        drawCircle(fur, radius = r * 0.36f, center = Offset(cx - r * 0.65f, cy - r * 0.75f))
        drawCircle(fur, radius = r * 0.36f, center = Offset(cx + r * 0.65f, cy - r * 0.75f))
    }
    drawCircle(fur, radius = r, center = Offset(cx, cy))
    drawCuteFace(cx, cy, r * 0.82f, isBlinking)
}

private fun DrawScope.drawCartoonSnail(bob: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cy = h * 0.66f
    drawRoundRect(SoftMint, Offset(w * 0.16f, cy), Size(w * 0.68f, h * 0.18f), CornerRadius(14f, 14f))
    drawCircle(SunnyMarigold, radius = w * 0.24f, center = Offset(w * 0.45f, cy - w * 0.08f + bob))
    drawCircle(CoralPeach, radius = w * 0.13f, center = Offset(w * 0.45f, cy - w * 0.08f + bob), style = Stroke(4f))
    drawCuteFace(w * 0.74f, cy + h * 0.05f, w * 0.12f, isBlinking)
}

private fun DrawScope.drawCartoonBook(phase: Float) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    drawRoundRect(LavenderBerry, Offset(w * 0.14f, h * 0.28f), Size(w * 0.35f, h * 0.48f), CornerRadius(8f, 8f))
    drawRoundRect(SoftMint, Offset(cx + 2f, h * 0.28f), Size(w * 0.35f, h * 0.48f), CornerRadius(8f, 8f))
    drawRoundRect(Color.White, Offset(w * 0.18f, h * 0.32f), Size(w * 0.29f, h * 0.40f), CornerRadius(6f, 6f))
    drawRoundRect(Color.White, Offset(cx + 4f, h * 0.32f), Size(w * 0.29f, h * 0.40f), CornerRadius(6f, 6f))
    val sparkY = h * 0.18f + sin(phase * 2f) * 3f
    drawCircle(SunnyMarigold, radius = 4.5f, center = Offset(cx, sparkY))
}

private fun DrawScope.drawCartoonBasket(bob: Float) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    drawArc(Color(0xFF9C6644), 180f, 180f, false, Offset(cx - w * 0.26f, h * 0.18f + bob), Size(w * 0.52f, h * 0.4f), style = Stroke(5f))
    drawRoundRect(Color(0xFFDDA15E), Offset(w * 0.18f, h * 0.44f), Size(w * 0.64f, h * 0.36f), CornerRadius(12f, 12f))
    drawCircle(CoralPeach, radius = w * 0.09f, center = Offset(cx - w * 0.12f, h * 0.42f))
    drawCircle(LeafGreen, radius = w * 0.08f, center = Offset(cx + w * 0.12f, h * 0.42f))
}

private fun DrawScope.drawCartoonUmbrella(bob: Float) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    rotate(bob * 6f, Offset(cx, h * 0.5f)) {
        drawArc(CoralPeach, 180f, 180f, true, Offset(w * 0.14f, h * 0.20f), Size(w * 0.72f, h * 0.62f))
        drawLine(DeepInk, Offset(cx, h * 0.50f), Offset(cx, h * 0.84f), strokeWidth = 4.5f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawCartoonBowl(bob: Float) {
    val w = size.width
    val h = size.height
    drawArc(SkyBlue, 0f, 180f, true, Offset(w * 0.16f, h * 0.32f + bob), Size(w * 0.68f, h * 0.64f))
}

private fun DrawScope.drawCartoonPond(phase: Float) {
    val w = size.width
    val h = size.height
    drawOval(SkyBlue, Offset(w * 0.12f, h * 0.35f), Size(w * 0.76f, h * 0.42f))
    val fishX = w * 0.5f + cos(phase) * (w * 0.16f)
    drawOval(CoralPeach, Offset(fishX - 9f, h * 0.50f), Size(18f, 11f))
}

private fun DrawScope.drawCartoonShell(bob: Float) {
    val w = size.width
    val h = size.height
    drawArc(Color(0xFFFFB5C2), 180f, 180f, true, Offset(w * 0.14f, h * 0.28f), Size(w * 0.72f, h * 0.76f))
    drawCircle(Color.White, radius = w * 0.13f, center = Offset(w * 0.5f, h * 0.64f + bob))
}

private fun DrawScope.drawCartoonPlane(bob: Float) {
    val w = size.width
    val h = size.height
    rotate(-12f + bob * 5f, Offset(w * 0.5f, h * 0.5f)) {
        drawRoundRect(SkyBlue, Offset(w * 0.16f, h * 0.42f), Size(w * 0.68f, h * 0.18f), CornerRadius(12f, 12f))
        drawRoundRect(SunnyMarigold, Offset(w * 0.38f, h * 0.24f), Size(w * 0.18f, h * 0.54f), CornerRadius(8f, 8f))
    }
}

private fun DrawScope.drawCartoonBall(phase: Float) {
    val w = size.width
    val h = size.height
    val cy = h * 0.52f + sin(phase * 2f) * 4f
    drawCircle(Color.White, radius = w * 0.32f, center = Offset(w * 0.5f, cy))
    drawCircle(DeepInk, radius = w * 0.32f, center = Offset(w * 0.5f, cy), style = Stroke(3f))
    drawCircle(DeepInk, radius = w * 0.10f, center = Offset(w * 0.5f, cy))
}

private fun DrawScope.drawCartoonTriangle(bob: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.5f, h * 0.18f + bob)
        lineTo(w * 0.84f, h * 0.80f + bob)
        lineTo(w * 0.16f, h * 0.80f + bob)
        close()
    }
    drawPath(path, LavenderBerry)
    drawCuteFace(w * 0.5f, h * 0.58f + bob, w * 0.24f, isBlinking)
}

private fun DrawScope.drawCartoonBoat(bob: Float) {
    val w = size.width
    val h = size.height
    rotate(bob * 6f, Offset(w * 0.5f, h * 0.6f)) {
        val sail = Path().apply {
            moveTo(w * 0.5f, h * 0.16f)
            lineTo(w * 0.74f, h * 0.56f)
            lineTo(w * 0.5f, h * 0.56f)
            close()
        }
        drawPath(sail, SunnyMarigold)
        drawArc(Color(0xFF9C6644), 0f, 180f, true, Offset(w * 0.16f, h * 0.42f), Size(w * 0.68f, h * 0.48f))
    }
}

private fun DrawScope.drawCartoonGift(bob: Float) {
    val w = size.width
    val h = size.height
    rotate(bob * 6f, Offset(w * 0.5f, h * 0.55f)) {
        drawRoundRect(SunnyMarigold, Offset(w * 0.20f, h * 0.34f), Size(w * 0.60f, h * 0.46f), CornerRadius(10f, 10f))
        drawRoundRect(CoralPeach, Offset(w * 0.45f, h * 0.34f), Size(w * 0.10f, h * 0.46f))
        drawRoundRect(CoralPeach, Offset(w * 0.16f, h * 0.28f), Size(w * 0.68f, h * 0.12f), CornerRadius(6f, 6f))
    }
}

private fun DrawScope.drawCartoonTrophy(phase: Float) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    drawArc(SunnyMarigold, 0f, 180f, true, Offset(w * 0.24f, h * 0.14f), Size(w * 0.52f, h * 0.68f))
    drawRoundRect(SunnyMarigold, Offset(cx - w * 0.06f, h * 0.48f), Size(w * 0.12f, h * 0.24f))
    drawRoundRect(Color(0xFFD99500), Offset(cx - w * 0.22f, h * 0.72f), Size(w * 0.44f, h * 0.12f), CornerRadius(6f, 6f))
    drawCircle(Color.White.copy(alpha = 0.8f), radius = 4f + sin(phase * 2f) * 1.5f, center = Offset(cx - w * 0.10f, h * 0.32f))
}

private fun DrawScope.drawCartoonTarget(bob: Float) {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.5f, h * 0.5f + bob)
    drawCircle(CoralPeach, radius = w * 0.38f, center = c)
    drawCircle(Color.White, radius = w * 0.26f, center = c)
    drawCircle(LavenderBerry, radius = w * 0.14f, center = c)
}

private fun DrawScope.drawCartoonPencil(bob: Float) {
    val w = size.width
    val h = size.height
    rotate(-35f + bob * 5f, Offset(w * 0.5f, h * 0.5f)) {
        drawRoundRect(SunnyMarigold, Offset(w * 0.22f, h * 0.40f), Size(w * 0.48f, h * 0.20f), CornerRadius(6f, 6f))
        val tip = Path().apply {
            moveTo(w * 0.70f, h * 0.40f)
            lineTo(w * 0.84f, h * 0.50f)
            lineTo(w * 0.70f, h * 0.60f)
            close()
        }
        drawPath(tip, Color(0xFFFFD6B8))
    }
}

private fun DrawScope.drawCartoonBubbleCluster(phase: Float) {
    val w = size.width
    val h = size.height
    val b1 = sin(phase) * 3f
    drawCircle(SkyBlue.copy(alpha = 0.35f), radius = w * 0.25f, center = Offset(w * 0.42f, h * 0.52f + b1))
    drawCircle(SkyBlue, radius = w * 0.25f, center = Offset(w * 0.42f, h * 0.52f + b1), style = Stroke(2.5f))
    drawCircle(LavenderBerry.copy(alpha = 0.35f), radius = w * 0.16f, center = Offset(w * 0.68f, h * 0.36f - b1))
    drawCircle(LavenderBerry, radius = w * 0.16f, center = Offset(w * 0.68f, h * 0.36f - b1), style = Stroke(2f))
}

private fun DrawScope.drawCartoonHeartGift(bob: Float) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.52f + bob * 1.5f
    val r = w * 0.18f
    drawCircle(CoralPeach, radius = r, center = Offset(cx - r * 0.8f, cy - r * 0.4f))
    drawCircle(CoralPeach, radius = r, center = Offset(cx + r * 0.8f, cy - r * 0.4f))
    val tip = Path().apply {
        moveTo(cx - r * 1.75f, cy - r * 0.1f)
        lineTo(cx, cy + r * 1.85f)
        lineTo(cx + r * 1.75f, cy - r * 0.1f)
        close()
    }
    drawPath(tip, CoralPeach)
}

private fun DrawScope.drawCartoonStarSparkle(phase: Float, isBlinking: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.52f
    val outer = minOf(w, h) * 0.40f
    val inner = outer * 0.48f
    val starPath = Path().apply {
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outer else inner
            val a = (i * 36.0 - 90.0) * PI / 180.0
            val x = cx + (cos(a) * r).toFloat()
            val y = cy + (sin(a) * r).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    rotate(sin(phase) * 8f, Offset(cx, cy)) {
        drawPath(starPath, SunnyMarigold)
        drawPath(starPath, Color(0xFFD99500), style = Stroke(2f, join = StrokeJoin.Round))
    }
    drawCuteFace(cx, cy + outer * 0.05f, outer * 0.6f, isBlinking)
}
