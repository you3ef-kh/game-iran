package com.example.ui.components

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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.features.challenge.SpouseDayChallenge
import com.example.ui.CompletionSummary
import com.example.ui.theme.DeepLapisLight
import com.example.ui.theme.EmeraldGarden
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SandCream
import com.example.ui.theme.TurquoiseLight
import com.example.ui.theme.TurquoisePrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val RoseDeep = Color(0xFF8C1D40)
private val RoseVibrant = Color(0xFFE6396F)
private val RoseBlush = Color(0xFFFFB3C6)
private val RoseSoftBg = Color(0xFFFFF6F4)
private val RoseParchment = Color(0xFFFDECEF)
private val RoseBorder = Color(0xFFE295A9)
private val WarmPlum = Color(0xFF4A2033)

@Composable
fun SpouseChallengeCelebrationOverlay(
    summary: CompletionSummary,
    onExitToMap: () -> Unit,
    onRestartLevel: () -> Unit
) {
    val density = LocalDensity.current

    // Strict 3-Stage Sequence Animatables:
    // Stage 1: Standalone blooming flower center-screen (postcard hidden)
    // Stage 2: Flower shrinks & translates smoothly directly into the postcard crest slot
    // Stage 3: Postcard frame, RTL greeting & actions appear cleanly around the seated flower
    val bloomProgress = remember(summary) { Animatable(0f) }
    val moveProgress = remember(summary) { Animatable(0f) }
    val postcardAlpha = remember(summary) { Animatable(0f) }

    var containerTopLeft by remember { mutableStateOf(Offset.Zero) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var slotCenterInContainer by remember { mutableStateOf(Offset.Zero) }
    var slotDiameterPx by remember { mutableFloatStateOf(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "spouse_celebration_ambient")
    val ambientPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambient_pulse"
    )
    val slowShimmer by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "slow_shimmer"
    )

    LaunchedEffect(summary) {
        snapshotFlow { slotDiameterPx > 0f && containerSize.width > 0 && containerSize.height > 0 }
            .first { it }

        // Stage 1: Bloom large standalone flower in the center of the screen
        bloomProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing)
        )
        delay(450L)

        // Stage 2: Continuous shrink + glide straight into the postcard slot
        moveProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
        )

        // Stage 3: Fade & settle postcard + greeting + bottom action dock
        postcardAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing)
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF33142B).copy(alpha = 0.90f),
                        MidnightBlue.copy(alpha = 0.94f)
                    )
                )
            )
            .onGloballyPositioned { coords ->
                containerTopLeft = coords.positionInRoot()
                containerSize = coords.size
            }
    ) {
        val compactHeight = maxHeight < 430.dp
        val largeFlowerDp = if (compactHeight) 184.dp else 224.dp
        val slotFlowerDp = if (compactHeight) 86.dp else 104.dp
        val largeFlowerPx = with(density) { largeFlowerDp.toPx() }

        // Subtle warm celebratory glow motes in the background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            for (i in 0..11) {
                val fx = ((i * 0.17f + 0.08f) % 0.92f) * w
                val fy = ((i * 0.23f + 0.11f) % 0.88f) * h + sin((ambientPulse * PI + i)).toFloat() * 8f
                val radius = (3f + (i % 3) * 2.2f)
                val alpha = 0.14f + 0.16f * sin((ambientPulse * PI + i * 0.7f)).toFloat().coerceAtLeast(0f)
                drawCircle(
                    color = if (i % 2 == 0) SaffronGold.copy(alpha = alpha) else RoseBlush.copy(alpha = alpha),
                    radius = radius,
                    center = Offset(fx, fy)
                )
            }
        }

        // Stage 3 Postcard + Bottom Action Dock (laid out from frame 0 for pixel-exact slot coordinates, invisible until Stage 3)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = if (compactHeight) 8.dp else 14.dp)
                .graphicsLayer {
                    alpha = postcardAlpha.value
                    translationY = (1f - postcardAlpha.value) * 16f
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(2.dp, RoseBorder),
                    shadowElevation = 14.dp,
                    color = Color.Transparent,
                    modifier = Modifier
                        .widthIn(max = 580.dp)
                        .fillMaxWidth()
                        .testTag("spouse_postcard_card")
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(RoseSoftBg, RoseParchment, Color(0xFFFFF5E8))
                                )
                            )
                    ) {
                        // Delicate inner Persian floral postcard frame corners
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val pad = 8.dp.toPx()
                            val cornerR = 16.dp.toPx()
                            drawRoundRect(
                                color = SaffronGold.copy(alpha = 0.48f),
                                topLeft = Offset(pad, pad),
                                size = Size(size.width - pad * 2f, size.height - pad * 2f),
                                cornerRadius = CornerRadius(cornerR, cornerR),
                                style = Stroke(width = 1.4.dp.toPx())
                            )
                            drawCornerMotif(Offset(pad + 12f, pad + 12f), 1f, 1f)
                            drawCornerMotif(Offset(size.width - pad - 12f, pad + 12f), -1f, 1f)
                            drawCornerMotif(Offset(pad + 12f, size.height - pad - 12f), 1f, -1f)
                            drawCornerMotif(Offset(size.width - pad - 12f, size.height - pad - 12f), -1f, -1f)
                        }

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = if (compactHeight) 18.dp else 24.dp,
                                        vertical = if (compactHeight) 14.dp else 20.dp
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(if (compactHeight) 14.dp else 20.dp)
                            ) {
                                // Dedicated Flower Slot Medallion (target coordinate for Stage 2 flower)
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White.copy(alpha = 0.85f),
                                        border = BorderStroke(1.8.dp, SaffronGold.copy(alpha = 0.72f)),
                                        shadowElevation = 4.dp,
                                        modifier = Modifier
                                            .size(slotFlowerDp)
                                            .onGloballyPositioned { coords ->
                                                val b = coords.boundsInRoot()
                                                slotCenterInContainer = b.center - containerTopLeft
                                                slotDiameterPx = minOf(b.width, b.height)
                                            }
                                            .testTag("spouse_postcard_flower_slot")
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize())
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = SpouseDayChallenge.TITLE_FA,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoseDeep.copy(alpha = 0.85f)
                                    )
                                }

                                // Soft vertical rose-gold divider
                                Box(
                                    modifier = Modifier
                                        .width(1.5.dp)
                                        .height(if (compactHeight) 128.dp else 156.dp)
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color.Transparent,
                                                    RoseBorder.copy(alpha = 0.7f),
                                                    Color.Transparent
                                                )
                                            )
                                        )
                                )

                                // Postcard Greeting & Stats Column
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Favorite,
                                            contentDescription = null,
                                            tint = RoseVibrant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "کارت‌پستال هدیه",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = RoseDeep.copy(alpha = 0.8f)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(if (compactHeight) 4.dp else 6.dp))

                                    Text(
                                        text = SpouseDayChallenge.POSTCARD_GREETING_FA,
                                        style = if (compactHeight) {
                                            MaterialTheme.typography.headlineMedium
                                        } else {
                                            MaterialTheme.typography.headlineLarge
                                        },
                                        color = RoseDeep,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Start
                                    )

                                    Spacer(modifier = Modifier.height(if (compactHeight) 4.dp else 6.dp))

                                    Text(
                                        text = SpouseDayChallenge.POSTCARD_MESSAGE_FA,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = WarmPlum,
                                        textAlign = TextAlign.Start
                                    )

                                    Spacer(modifier = Modifier.height(if (compactHeight) 8.dp else 12.dp))

                                    // Compact Stars + Reward & Time Summary
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                            repeat(3) { idx ->
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = null,
                                                    tint = if (idx < summary.stars) SaffronGold else MutedSlate.copy(alpha = 0.35f),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }

                                        PostcardStatChip(
                                            icon = Icons.Default.Timer,
                                            text = "${String.format("%.1f", summary.elapsedMs / 1000f)} ث",
                                            tint = TurquoisePrimary
                                        )

                                        PostcardStatChip(
                                            icon = Icons.Default.Diamond,
                                            text = if (summary.challengeRewardGranted) {
                                                "+${SpouseDayChallenge.REWARD_GEMS} فیروزه"
                                            } else {
                                                "${summary.gemsCollected}/${summary.totalGems}"
                                            },
                                            tint = if (summary.challengeRewardGranted) EmeraldGarden else RoseVibrant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (compactHeight) 6.dp else 10.dp))

            // Bottom-thumb dock (appears with Stage 3 postcard)
            Row(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PrimaryGameButton(
                    text = "بازگشت به نقشه",
                    onClick = if (postcardAlpha.value > 0.7f) onExitToMap else ({}),
                    containerColor = EmeraldGarden,
                    contentColor = MidnightBlue,
                    modifier = Modifier
                        .weight(1.25f)
                        .height(50.dp),
                    testTag = "victory_map_button"
                )
                PrimaryGameButton(
                    text = "تکرار",
                    icon = Icons.Default.Refresh,
                    onClick = if (postcardAlpha.value > 0.7f) onRestartLevel else ({}),
                    containerColor = DeepLapisLight,
                    contentColor = SandCream,
                    modifier = Modifier
                        .weight(0.95f)
                        .height(50.dp),
                    testTag = "victory_retry_button"
                )
            }
        }

        // Continuous Flower Layer spanning Stage 1 (Center) -> Stage 2 (Shrink & Glide) -> Stage 3 (Settled in Postcard Slot)
        if (containerSize.width > 0 && containerSize.height > 0) {
            val startCenter = Offset(containerSize.width * 0.5f, containerSize.height * 0.5f)
            val targetCenter = if (slotCenterInContainer != Offset.Zero) slotCenterInContainer else startCenter
            val targetDiameterPx = if (slotDiameterPx > 0f) slotDiameterPx * 0.90f else largeFlowerPx * 0.42f

            val tMove = moveProgress.value
            val currentCenter = Offset(
                x = startCenter.x + (targetCenter.x - startCenter.x) * tMove,
                y = startCenter.y + (targetCenter.y - startCenter.y) * tMove
            )
            val currentDiameterPx = largeFlowerPx + (targetDiameterPx - largeFlowerPx) * tMove
            val currentDiameterDp = with(density) { currentDiameterPx.toDp() }

            // Gentle living breath once bloomed
            val breathScale = 1f + sin(ambientPulse * PI).toFloat() * 0.03f
            val bloomScale = (0.18f + 0.82f * bloomProgress.value) * breathScale

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (currentCenter.x - currentDiameterPx * 0.5f).roundToInt(),
                            y = (currentCenter.y - currentDiameterPx * 0.5f).roundToInt()
                        )
                    }
                    .size(currentDiameterDp)
                    .graphicsLayer {
                        scaleX = bloomScale
                        scaleY = bloomScale
                    }
                    .testTag("spouse_celebration_flower")
            ) {
                SpouseCelebrationFlowerCanvas(
                    bloomFraction = bloomProgress.value,
                    haloRotationDeg = slowShimmer,
                    glowIntensity = 1f - 0.35f * tMove,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun PostcardStatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = WarmPlum
            )
        }
    }
}

@Composable
private fun SpouseCelebrationFlowerCanvas(
    bloomFraction: Float,
    haloRotationDeg: Float,
    glowIntensity: Float,
    modifier: Modifier = Modifier
) {
    val petalPath = remember { Path() }
    val leafPath = remember { Path() }

    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val baseR = minOf(size.width, size.height) * 0.44f
        val unfurl = bloomFraction.coerceIn(0f, 1f)

        // 1. Soft radiant halo behind the flower
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFD166).copy(alpha = 0.50f * glowIntensity),
                    Color(0xFFFF8FA3).copy(alpha = 0.25f * glowIntensity),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = baseR * 1.32f
            ),
            radius = baseR * 1.32f,
            center = Offset(cx, cy)
        )

        // Subtle rotating light rays around the blooming flower
        rotate(degrees = haloRotationDeg, pivot = Offset(cx, cy)) {
            for (i in 0 until 8) {
                val ang = i * 45.0 * PI / 180.0
                val inner = baseR * 0.72f
                val outer = baseR * (1.06f + 0.10f * unfurl)
                drawLine(
                    color = Color(0xFFFFE599).copy(alpha = 0.38f * glowIntensity),
                    start = Offset(cx + (cos(ang) * inner).toFloat(), cy + (sin(ang) * inner).toFloat()),
                    end = Offset(cx + (cos(ang) * outer).toFloat(), cy + (sin(ang) * outer).toFloat()),
                    strokeWidth = (size.minDimension * 0.018f).coerceAtLeast(1.5f),
                    cap = StrokeCap.Round
                )
            }
        }

        // 2. Two symmetrical emerald garden leaves at the base
        val leafSpread = 0.35f + 0.65f * unfurl
        drawLeaf(leafPath, cx - baseR * 0.36f * leafSpread, cy + baseR * 0.42f, baseR * 0.38f, -26f)
        drawLeaf(leafPath, cx + baseR * 0.36f * leafSpread, cy + baseR * 0.42f, baseR * 0.38f, 26f)

        // 3. Outer ring of 8 sculpted Persian rose petals
        val outerPetalDist = baseR * (0.30f + 0.28f * unfurl)
        val outerPetalW = baseR * 0.42f
        val outerPetalH = baseR * 0.56f
        for (i in 0 until 8) {
            val deg = i * 45f + (1f - unfurl) * 18f
            rotate(degrees = deg, pivot = Offset(cx, cy)) {
                drawPetal(
                    path = petalPath,
                    center = Offset(cx, cy - outerPetalDist),
                    width = outerPetalW,
                    height = outerPetalH,
                    tipColor = Color(0xFFFF8FA3),
                    baseColor = Color(0xFFD6285A),
                    outlineColor = Color(0xFF8C1D40).copy(alpha = 0.55f)
                )
            }
        }

        // 4. Inner ring of 8 delicate blush-ivory petals (offset by 22.5 deg)
        val innerPetalDist = baseR * (0.20f + 0.19f * unfurl)
        val innerPetalW = baseR * 0.32f
        val innerPetalH = baseR * 0.42f
        for (i in 0 until 8) {
            val deg = i * 45f + 22.5f - (1f - unfurl) * 14f
            rotate(degrees = deg, pivot = Offset(cx, cy)) {
                drawPetal(
                    path = petalPath,
                    center = Offset(cx, cy - innerPetalDist),
                    width = innerPetalW,
                    height = innerPetalH,
                    tipColor = Color(0xFFFFF0F3),
                    baseColor = Color(0xFFFFB3C6),
                    outlineColor = Color(0xFFD6285A).copy(alpha = 0.35f)
                )
            }
        }

        // 5. Golden stamen ring + luminous pearl-gold heart
        val stamenRadius = baseR * 0.27f
        for (i in 0 until 10) {
            val ang = i * 36.0 * PI / 180.0
            val sx = cx + (cos(ang) * stamenRadius).toFloat()
            val sy = cy + (sin(ang) * stamenRadius).toFloat()
            drawCircle(
                color = Color(0xFFFFD166),
                radius = baseR * 0.045f,
                center = Offset(sx, sy)
            )
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF8DC), Color(0xFFFFCA3A), Color(0xFFF77F00)),
                center = Offset(cx - baseR * 0.04f, cy - baseR * 0.04f),
                radius = baseR * 0.22f
            ),
            radius = baseR * 0.20f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.72f),
            radius = baseR * 0.06f,
            center = Offset(cx - baseR * 0.06f, cy - baseR * 0.06f)
        )
    }
}

private fun DrawScope.drawPetal(
    path: Path,
    center: Offset,
    width: Float,
    height: Float,
    tipColor: Color,
    baseColor: Color,
    outlineColor: Color
) {
    val halfW = width * 0.5f
    val halfH = height * 0.5f
    path.reset()
    path.moveTo(center.x, center.y + halfH)
    path.cubicTo(
        center.x - halfW * 1.15f, center.y + halfH * 0.2f,
        center.x - halfW * 0.9f, center.y - halfH * 0.9f,
        center.x, center.y - halfH
    )
    path.cubicTo(
        center.x + halfW * 0.9f, center.y - halfH * 0.9f,
        center.x + halfW * 1.15f, center.y + halfH * 0.2f,
        center.x, center.y + halfH
    )
    path.close()
    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            colors = listOf(tipColor, baseColor),
            startY = center.y - halfH,
            endY = center.y + halfH
        )
    )
    drawPath(
        path = path,
        color = outlineColor,
        style = Stroke(width = 1.2f)
    )
}

private fun DrawScope.drawLeaf(leafPath: Path, cx: Float, cy: Float, length: Float, angleDeg: Float) {
    rotate(degrees = angleDeg, pivot = Offset(cx, cy)) {
        val halfL = length * 0.5f
        val halfW = length * 0.26f
        leafPath.reset()
        leafPath.moveTo(cx - halfL, cy)
        leafPath.quadraticTo(cx, cy - halfW, cx + halfL, cy)
        leafPath.quadraticTo(cx, cy + halfW, cx - halfL, cy)
        leafPath.close()
        drawPath(
            path = leafPath,
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF1F6E58), Color(0xFF38B088)),
                startX = cx - halfL,
                endX = cx + halfL
            )
        )
        drawLine(
            color = Color(0xFFB7E4C7).copy(alpha = 0.65f),
            start = Offset(cx - halfL * 0.7f, cy),
            end = Offset(cx + halfL * 0.7f, cy),
            strokeWidth = 1.4f
        )
    }
}

private fun DrawScope.drawCornerMotif(origin: Offset, dirX: Float, dirY: Float) {
    val len = 16.dp.toPx()
    val stroke = 1.6.dp.toPx()
    drawLine(
        color = RoseBorder.copy(alpha = 0.7f),
        start = origin,
        end = Offset(origin.x + len * dirX, origin.y),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    drawLine(
        color = RoseBorder.copy(alpha = 0.7f),
        start = origin,
        end = Offset(origin.x, origin.y + len * dirY),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    drawCircle(
        color = SaffronGold.copy(alpha = 0.85f),
        radius = 2.6.dp.toPx(),
        center = Offset(origin.x + 4.dp.toPx() * dirX, origin.y + 4.dp.toPx() * dirY)
    )
}
