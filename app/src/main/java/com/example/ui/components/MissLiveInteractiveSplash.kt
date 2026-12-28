package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.data.model.WalletDefaults
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.TajawalFontFamily
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokPink
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class SplashFeaturePill(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val tint: Color,
    val description: String,
    val targetTab: HomeTopFeedTab,
)

private val splashFeatures = listOf(
    SplashFeaturePill(
        id = "live",
        label = "بث مباشر",
        icon = Icons.Filled.LiveTv,
        tint = Color(0xFFFF4D67),
        description = "شاهد البثوث الحية وتفاعل واطلب مباشرة",
        targetTab = HomeTopFeedTab.FOLLOWING,
    ),
    SplashFeaturePill(
        id = "reels",
        label = "ريلزات",
        icon = Icons.Filled.Movie,
        tint = TikTokCyan,
        description = "اكتشف أفضل العروض في مقاطع سريعة",
        targetTab = HomeTopFeedTab.FOR_YOU,
    ),
    SplashFeaturePill(
        id = "shop",
        label = "تسوّق فوري",
        icon = Icons.Filled.ShoppingBag,
        tint = Color(0xFFF472B6),
        description = "تصفح المنتجات المغربية واطلب بلمسة واحدة",
        targetTab = HomeTopFeedTab.EXPLORE,
    ),
    SplashFeaturePill(
        id = "delivery",
        label = "توصيل سريع",
        icon = Icons.Filled.LocalShipping,
        tint = Color(0xFFFBBF24),
        description = "توصيل موثوق لباب دارك داخل مدينتك",
        targetTab = HomeTopFeedTab.EXPLORE,
    ),
)

private val SplashObsidianBg = Color(0xFF040406)
private val SplashCrimsonLine = Color(0xFF7D1022)
private val SplashCardBg = Color(0xFF15151A)
private val SplashCardBorder = Color(0xFF34343E)

@Composable
fun MissLiveInteractiveSplash(
    visible: Boolean,
    onFinish: (targetTab: HomeTopFeedTab?) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val progress = remember { Animatable(0f) }
    val logoBounce = remember { Animatable(1f) }
    val logoRipple = remember { Animatable(0f) }

    var selectedFeature by remember { mutableStateOf<SplashFeaturePill?>(null) }
    var userInteracted by remember { mutableStateOf(false) }
    var completedTriggered by remember { mutableStateOf(false) }
    var tapCount by remember { mutableIntStateOf(0) }
    var interactiveCoinHits by remember { mutableIntStateOf(0) }

    // Interactive burst coins & horizontal swipe wind physics
    var activeBurstWaves by remember { mutableStateOf<List<CoinBurstWave>>(emptyList()) }
    var burstSeq by remember { mutableIntStateOf(0) }
    val windOffsetPx = remember { Animatable(0f) }

    val spawnCoinBurst: (Offset, Int, Boolean) -> Unit = { origin, count, fountainUp ->
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        userInteracted = true
        tapCount++
        interactiveCoinHits += count
        val id = ++burstSeq
        val particles = List(count) { idx ->
            val angle = if (fountainUp) {
                (-PI * 0.85) + (idx.toDouble() / count.coerceAtLeast(1)) * (PI * 0.70) + (Random.nextDouble() - 0.5) * 0.28
            } else {
                (idx.toDouble() / count.coerceAtLeast(1)) * (2.0 * PI) + (Random.nextDouble() - 0.5) * 0.45
            }
            val speed = if (fountainUp) {
                340f + Random.nextFloat() * 340f
            } else {
                180f + Random.nextFloat() * 290f
            }
            BurstCoinParticle(
                vx = (cos(angle) * speed).toFloat(),
                vy = (sin(angle) * speed).toFloat() - if (fountainUp) 120f else 60f,
                sizeDp = 24f + Random.nextFloat() * 22f,
                spinSign = if (idx % 2 == 0) 1f else -1f,
                spinFactor = 1.1f + Random.nextFloat() * 1.4f,
            )
        }
        val wave = CoinBurstWave(id = id, origin = origin, particles = particles, progress = Animatable(0f))
        activeBurstWaves = (activeBurstWaves + wave).takeLast(5)
        scope.launch {
            wave.progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = if (fountainUp) 1350 else 1050, easing = LinearEasing),
            )
            activeBurstWaves = activeBurstWaves.filterNot { it.id == id }
        }
    }

    // Continuous smooth progress bar animation; briefly extends if user plays with coins or taps a pill
    LaunchedEffect(visible) {
        if (!visible) return@LaunchedEffect
        progress.snapTo(0f)
        completedTriggered = false
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2500, easing = FastOutSlowInEasing),
        )
        if (!userInteracted && !completedTriggered) {
            completedTriggered = true
            delay(150)
            onFinish(null)
        }
    }

    // If user interacted with coins or a pill, auto-advance gracefully after giving them time to enjoy it
    LaunchedEffect(userInteracted, tapCount) {
        if (!userInteracted || completedTriggered) return@LaunchedEffect
        delay(2600)
        if (!completedTriggered) {
            completedTriggered = true
            onFinish(selectedFeature?.targetTab)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "misslive_splash_motion")
    val zellijRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 68000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "zellij_rotation",
    )
    val floatOffsetDp by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "logo_float",
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "neon_glow_pulse",
    )
    val liveDotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "live_dot_alpha",
    )

    val triggerLogoPulse: () -> Unit = {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        scope.launch {
            launch {
                logoBounce.snapTo(0.86f)
                logoBounce.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow,
                    ),
                )
            }
            launch {
                logoRipple.snapTo(0f)
                logoRipple.animateTo(1f, tween(durationMillis = 650, easing = FastOutSlowInEasing))
            }
        }
    }

    val statusText = when {
        selectedFeature != null -> selectedFeature!!.description
        progress.value < 0.38f -> "جاري التحميل..."
        progress.value < 0.72f -> "جاري تجهيز البث المباشر..."
        progress.value < 0.96f -> "جاري تحميل المنتجات القريبة..."
        else -> "مرحباً بك في ميس لايف!"
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(240)),
        exit = fadeOut(tween(420)) + scaleOut(targetScale = 1.04f, animationSpec = tween(420)),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SplashObsidianBg)
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            spawnCoinBurst(offset, 10, false)
                        }
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                scope.launch {
                                    windOffsetPx.snapTo((windOffsetPx.value + dragAmount * 0.75f).coerceIn(-180f, 180f))
                                }
                            },
                            onDragEnd = {
                                scope.launch {
                                    windOffsetPx.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessLow,
                                        ),
                                    )
                                }
                            },
                        )
                    }
                    .testTag("zellij_splash_screen"),
            ) {
                val screenW = constraints.maxWidth.toFloat()
                val screenH = constraints.maxHeight.toFloat()
                // Rotating dark-crimson Moroccan Zellij rosettes in top-right and bottom-left corners
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Ambient subtle corner warmth
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF3E0812).copy(alpha = 0.55f), Color.Transparent),
                            center = Offset(size.width * 0.88f, size.height * 0.08f),
                            radius = size.width * 0.72f,
                        ),
                        center = Offset(size.width * 0.88f, size.height * 0.08f),
                        radius = size.width * 0.72f,
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF3E0812).copy(alpha = 0.55f), Color.Transparent),
                            center = Offset(size.width * 0.08f, size.height * 0.92f),
                            radius = size.width * 0.76f,
                        ),
                        center = Offset(size.width * 0.08f, size.height * 0.92f),
                        radius = size.width * 0.76f,
                    )

                    val topRadius = size.minDimension * 0.52f
                    rotate(degrees = zellijRotation, pivot = Offset(size.width * 0.86f, size.height * 0.09f)) {
                        drawZellijStarRosette(
                            center = Offset(size.width * 0.86f, size.height * 0.09f),
                            radius = topRadius,
                            color = SplashCrimsonLine.copy(alpha = 0.72f),
                        )
                    }

                    val bottomRadius = size.minDimension * 0.56f
                    rotate(degrees = -zellijRotation * 0.85f, pivot = Offset(size.width * 0.09f, size.height * 0.90f)) {
                        drawZellijStarRosette(
                            center = Offset(size.width * 0.09f, size.height * 0.90f),
                            radius = bottomRadius,
                            color = SplashCrimsonLine.copy(alpha = 0.78f),
                        )
                    }
                }

                // Abundant 34-coin layered golden MissLive Coin shower responding to horizontal drag wind
                FallingMissLiveCoinsOverlay(
                    windOffsetPx = windOffsetPx.value,
                    modifier = Modifier.fillMaxSize(),
                )

                // Interactive tap/fountain coin burst waves
                InteractiveCoinBurstLayer(
                    waves = activeBurstWaves,
                    modifier = Modifier.fillMaxSize(),
                )

                // Foreground content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(modifier = Modifier.weight(0.9f))

                    // Interactive floating MissLive Neon Shopping Bag Logo — tapping erupts a golden coin fountain!
                    Box(
                        modifier = Modifier
                            .size(210.dp)
                            .graphicsLayer {
                                translationY = floatOffsetDp.dp.toPx()
                                scaleX = logoBounce.value
                                scaleY = logoBounce.value
                            }
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() },
                                onClick = {
                                    triggerLogoPulse()
                                    spawnCoinBurst(Offset(screenW * 0.5f, screenH * 0.34f), 16, true)
                                },
                            )
                            .testTag("splash_neon_logo"),
                        contentAlignment = Alignment.Center,
                    ) {
                        NeonShoppingBagCanvas(
                            glowPulse = glowPulse,
                            liveDotAlpha = liveDotAlpha,
                            rippleProgress = logoRipple.value,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Brand Name Stack
                    Text(
                        text = "MissLive",
                        color = Color.White,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 46.sp,
                    )
                    Text(
                        text = "ميس لايف",
                        fontFamily = CairoFontFamily,
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = 46.sp,
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "بيع باللايف - عرض منتوجك مباشرة",
                        fontFamily = CairoFontFamily,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Moroccan Live Shopping App • أول تطبيق للتسوق عبر البث المباشر في المغرب",
                        fontFamily = TajawalFontFamily,
                        color = Color.White.copy(alpha = 0.62f),
                        fontSize = 11.5.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                    )

                    Spacer(modifier = Modifier.weight(0.65f))

                    // Interactive Glowing Progress Card
                    Surface(
                        color = SplashCardBg.copy(alpha = 0.90f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, SplashCardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 420.dp)
                            .padding(horizontal = 8.dp)
                            .clickable {
                                if (!completedTriggered) {
                                    completedTriggered = true
                                    onFinish(selectedFeature?.targetTab)
                                }
                            }
                            .testTag("splash_progress_card"),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            AnimatedContent(
                                targetState = statusText,
                                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                                label = "splash_status_text",
                            ) { label ->
                                Text(
                                    text = label,
                                    fontFamily = CairoFontFamily,
                                    color = if (selectedFeature != null) selectedFeature!!.tint else Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            // Cyan -> Pink Gradient Progress Bar with Glowing Thumb Orb
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(22.dp),
                            ) {
                                val trackHeight = 7.dp.toPx()
                                val cy = size.height / 2f
                                val trackTop = cy - trackHeight / 2f
                                val corner = CornerRadius(trackHeight / 2f, trackHeight / 2f)

                                // Background track
                                drawRoundRect(
                                    color = Color(0xFF2B2B34),
                                    topLeft = Offset(0f, trackTop),
                                    size = Size(size.width, trackHeight),
                                    cornerRadius = corner,
                                )

                                val p = progress.value.coerceIn(0.04f, 1f)
                                val fillWidth = size.width * p

                                // Soft neon glow underneath filled track
                                drawRoundRect(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            TikTokCyan.copy(alpha = 0.35f * glowPulse),
                                            TikTokPink.copy(alpha = 0.45f * glowPulse),
                                        ),
                                        startX = 0f,
                                        endX = fillWidth,
                                    ),
                                    topLeft = Offset(0f, trackTop - 3.dp.toPx()),
                                    size = Size(fillWidth, trackHeight + 6.dp.toPx()),
                                    cornerRadius = CornerRadius(trackHeight, trackHeight),
                                )

                                // Main crisp gradient fill (left->right inside LTR progress or RTL matching image)
                                drawRoundRect(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(TikTokCyan, Color(0xFF7B8FF7), TikTokPink),
                                        startX = 0f,
                                        endX = fillWidth,
                                    ),
                                    topLeft = Offset(0f, trackTop),
                                    size = Size(fillWidth, trackHeight),
                                    cornerRadius = corner,
                                )

                                // Glowing circular orb thumb
                                val orbX = fillWidth.coerceIn(10.dp.toPx(), size.width - 10.dp.toPx())
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.72f),
                                            TikTokPink.copy(alpha = 0.55f),
                                            Color.Transparent,
                                        ),
                                        center = Offset(orbX, cy),
                                        radius = 13.dp.toPx(),
                                    ),
                                    radius = 13.dp.toPx(),
                                    center = Offset(orbX, cy),
                                )
                                drawCircle(
                                    color = TikTokPink,
                                    radius = 7.dp.toPx(),
                                    center = Offset(orbX, cy),
                                )
                                drawCircle(
                                    color = Color(0xFFA7F3F0),
                                    radius = 7.dp.toPx(),
                                    center = Offset(orbX, cy),
                                    style = Stroke(width = 1.6.dp.toPx()),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Official MissLive Coin welcome balance badge (interactive burst trigger!)
                    Surface(
                        color = Color(0xFF211A0A).copy(alpha = 0.88f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.72f)),
                        modifier = Modifier
                            .clickable {
                                spawnCoinBurst(Offset(screenW * 0.5f, screenH * 0.68f), 14, true)
                            }
                            .testTag("splash_coin_welcome_badge"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_misslive_coin),
                                contentDescription = "عملة MissLive",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = if (interactiveCoinHits > 0) {
                                    "✨ تناثرت $interactiveCoinHits عملة! • رصيدك: ${WalletDefaults.STARTER_COINS} عملة MissLive"
                                } else {
                                    "+${WalletDefaults.STARTER_COINS} ${WalletDefaults.COIN_LABEL_AR} • المس الشاشة لتناثر العملات"
                                },
                                fontFamily = CairoFontFamily,
                                color = Color(0xFFFFE082),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 4 Interactive Feature Pills Row (matching screenshot order in RTL)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 480.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        splashFeatures.forEach { feature ->
                            val isSelected = selectedFeature?.id == feature.id
                            val borderColor by animateColorAsState(
                                targetValue = if (isSelected) feature.tint else SplashCardBorder.copy(alpha = 0.9f),
                                label = "pill_border_${feature.id}",
                            )
                            val bgColor by animateColorAsState(
                                targetValue = if (isSelected) feature.tint.copy(alpha = 0.18f) else SplashCardBg.copy(alpha = 0.92f),
                                label = "pill_bg_${feature.id}",
                            )

                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable(
                                        indication = null,
                                        interactionSource = remember { MutableInteractionSource() },
                                    ) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (isSelected) {
                                            completedTriggered = true
                                            onFinish(feature.targetTab)
                                        } else {
                                            selectedFeature = feature
                                            userInteracted = true
                                            tapCount++
                                            triggerLogoPulse()
                                        }
                                    }
                                    .testTag("splash_pill_${feature.id}"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(bgColor)
                                        .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 7.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Icon(
                                        imageVector = feature.icon,
                                        contentDescription = feature.label,
                                        tint = feature.tint,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = feature.label,
                                        fontFamily = TajawalFontFamily,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Subtle Footer Divider & Moroccan Developer Credits
                    HorizontalDivider(
                        thickness = 0.7.dp,
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 420.dp),
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "صُنع بكل فخر في المغرب من طرف المطور عبد الرسول",
                        fontFamily = CairoFontFamily,
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "أربعاء العونات • المملكة المغربية",
                            fontFamily = TajawalFontFamily,
                            color = Color.White.copy(alpha = 0.68f),
                            fontSize = 12.sp,
                        )
                        MoroccanFlagView(modifier = Modifier.size(width = 18.dp, height = 12.dp))
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "جميع الحقوق محفوظة © 2026",
                        fontFamily = TajawalFontFamily,
                        color = Color.White.copy(alpha = 0.48f),
                        fontSize = 11.sp,
                    )
                }
            }
        }
    }
}

/**
 * Vector recreation of the glowing dual-neon MissLive shopping bag with play triangle,
 * arched handle rivets, animated cyan/pink halo, and pulsing red LIVE badge.
 */
@Composable
private fun NeonShoppingBagCanvas(
    glowPulse: Float,
    liveDotAlpha: Float,
    rippleProgress: Float,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f

            // Interactive expanding tap ripple ring
            if (rippleProgress > 0f && rippleProgress < 1f) {
                val r = (w * 0.24f) + (w * 0.26f * rippleProgress)
                drawCircle(
                    brush = Brush.sweepGradient(listOf(TikTokCyan, TikTokPink, TikTokCyan)),
                    radius = r,
                    center = Offset(cx, h * 0.54f),
                    style = Stroke(width = 3.dp.toPx() * (1f - rippleProgress)),
                    alpha = (1f - rippleProgress) * 0.85f,
                )
            }

            // Dual ambient neon back-glows (Cyan left, Pink right)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(TikTokCyan.copy(alpha = 0.34f * glowPulse), Color.Transparent),
                    center = Offset(w * 0.34f, h * 0.52f),
                    radius = w * 0.34f,
                ),
                radius = w * 0.34f,
                center = Offset(w * 0.34f, h * 0.52f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(TikTokPink.copy(alpha = 0.36f * glowPulse), Color.Transparent),
                    center = Offset(w * 0.66f, h * 0.52f),
                    radius = w * 0.34f,
                ),
                radius = w * 0.34f,
                center = Offset(w * 0.66f, h * 0.52f),
            )

            // Bag outline geometry
            val bagLeftTop = Offset(w * 0.31f, h * 0.30f)
            val bagRightTop = Offset(w * 0.69f, h * 0.30f)
            val bagRightBot = Offset(w * 0.75f, h * 0.84f)
            val bagLeftBot = Offset(w * 0.25f, h * 0.84f)

            val bagPath = Path().apply {
                moveTo(w * 0.36f, bagLeftTop.y)
                lineTo(w * 0.64f, bagRightTop.y)
                quadraticTo(bagRightTop.x, bagRightTop.y, w * 0.70f, h * 0.36f)
                lineTo(w * 0.74f, h * 0.77f)
                quadraticTo(bagRightBot.x, bagRightBot.y, w * 0.67f, bagRightBot.y)
                lineTo(w * 0.33f, bagLeftBot.y)
                quadraticTo(bagLeftBot.x, bagLeftBot.y, w * 0.26f, h * 0.77f)
                lineTo(w * 0.30f, h * 0.36f)
                quadraticTo(bagLeftTop.x, bagLeftTop.y, w * 0.36f, bagLeftTop.y)
                close()
            }

            // Arched shopping bag handle
            val handlePath = Path().apply {
                moveTo(w * 0.405f, h * 0.385f)
                lineTo(w * 0.405f, h * 0.25f)
                arcTo(
                    rect = Rect(w * 0.405f, h * 0.125f, w * 0.595f, h * 0.34f),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = false,
                )
                lineTo(w * 0.595f, h * 0.385f)
            }

            // Inner play triangle sweeping from bottom-left corner
            val playPath = Path().apply {
                moveTo(w * 0.42f, h * 0.67f)
                lineTo(w * 0.42f, h * 0.485f)
                quadraticTo(w * 0.42f, h * 0.45f, w * 0.455f, h * 0.47f)
                lineTo(w * 0.595f, h * 0.56f)
                quadraticTo(w * 0.625f, h * 0.58f, w * 0.595f, h * 0.605f)
                lineTo(w * 0.305f, h * 0.815f)
            }

            val neonOuterBrush = Brush.horizontalGradient(
                colorStops = arrayOf(
                    0.0f to TikTokCyan,
                    0.48f to Color(0xFFBDFCFC),
                    0.56f to Color(0xFFFFB6C8),
                    1.0f to TikTokPink,
                ),
                startX = w * 0.22f,
                endX = w * 0.78f,
            )

            // Wide soft neon bloom layer
            val glowStroke = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            drawPath(bagPath, brush = neonOuterBrush, style = glowStroke, alpha = 0.26f * glowPulse)
            drawPath(handlePath, brush = neonOuterBrush, style = glowStroke, alpha = 0.26f * glowPulse)
            drawPath(playPath, brush = neonOuterBrush, style = glowStroke, alpha = 0.16f * glowPulse)

            // Medium intense neon rim layer
            val midStroke = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            drawPath(bagPath, brush = neonOuterBrush, style = midStroke, alpha = 0.85f)
            drawPath(handlePath, brush = neonOuterBrush, style = midStroke, alpha = 0.85f)
            drawPath(playPath, brush = neonOuterBrush, style = midStroke, alpha = 0.55f)

            // Crisp bright white neon tube core
            val coreStroke = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            drawPath(bagPath, color = Color.White, style = coreStroke)
            drawPath(handlePath, color = Color.White, style = coreStroke)
            drawPath(playPath, color = Color.White, style = coreStroke)

            // Handle attachment rivets
            drawCircle(color = Color.White, radius = 6.2.dp.toPx(), center = Offset(w * 0.405f, h * 0.388f))
            drawCircle(color = Color.White, radius = 6.2.dp.toPx(), center = Offset(w * 0.595f, h * 0.388f))
        }

        // Pulsing red "● LIVE" indicator positioned inside top-right of the bag (LTR coordinates)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(start = 34.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .graphicsLayer { alpha = liveDotAlpha }
                        .background(Color(0xFFFF2442), RoundedCornerShape(999.dp)),
                )
                Text(
                    text = "LIVE",
                    color = Color(0xFFFF3A57),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.4.sp,
                )
            }
        }
    }
}

/**
 * Draws an intricate Moroccan 12-point Zellij geometric star rosette with interlocking lattice lines.
 */
private fun DrawScope.drawZellijStarRosette(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val points = 12
    val thinStroke = Stroke(width = 1.4.dp.toPx())
    val accentStroke = Stroke(width = 1.9.dp.toPx())

    val outerVertices = (0 until points).map { i ->
        val angle = (2.0 * PI * i / points) - PI / 2.0
        Offset(
            x = center.x + (radius * cos(angle)).toFloat(),
            y = center.y + (radius * sin(angle)).toFloat(),
        )
    }

    val midRadius = radius * 0.68f
    val innerRadius = radius * 0.38f
    val coreRadius = radius * 0.19f

    val midVertices = (0 until points).map { i ->
        val angle = (2.0 * PI * i / points) - PI / 2.0 + (PI / points)
        Offset(
            x = center.x + (midRadius * cos(angle)).toFloat(),
            y = center.y + (midRadius * sin(angle)).toFloat(),
        )
    }

    val innerVertices = (0 until points).map { i ->
        val angle = (2.0 * PI * i / points) - PI / 2.0
        Offset(
            x = center.x + (innerRadius * cos(angle)).toFloat(),
            y = center.y + (innerRadius * sin(angle)).toFloat(),
        )
    }

    // Outer interlocking star polygons (step 5 creates crisp Islamic star geometry)
    val outerStar = Path()
    for (i in 0 until points) {
        val from = outerVertices[i]
        val to = outerVertices[(i + 5) % points]
        outerStar.moveTo(from.x, from.y)
        outerStar.lineTo(to.x, to.y)
    }
    drawPath(outerStar, color = color.copy(alpha = color.alpha * 0.62f), style = thinStroke)

    // Alternating petal diamonds radiating from inner ring to outer vertices
    for (i in 0 until points) {
        val petal = Path().apply {
            moveTo(innerVertices[i].x, innerVertices[i].y)
            lineTo(midVertices[i].x, midVertices[i].y)
            lineTo(outerVertices[i].x, outerVertices[i].y)
            lineTo(midVertices[(i + points - 1) % points].x, midVertices[(i + points - 1) % points].y)
            close()
        }
        drawPath(petal, color = color, style = thinStroke)

        // Inner radial connecting straps
        drawLine(
            color = color.copy(alpha = color.alpha * 0.85f),
            start = center,
            end = innerVertices[i],
            strokeWidth = 1.dp.toPx(),
        )
    }

    // Central 12-point Zellij core star
    val coreStar = Path()
    for (i in 0 until points) {
        val a1 = (2.0 * PI * i / points) - PI / 2.0
        val a2 = a1 + (PI / points)
        val pOuter = Offset(center.x + (innerRadius * cos(a1)).toFloat(), center.y + (innerRadius * sin(a1)).toFloat())
        val pInner = Offset(center.x + (coreRadius * cos(a2)).toFloat(), center.y + (coreRadius * sin(a2)).toFloat())
        if (i == 0) coreStar.moveTo(pOuter.x, pOuter.y) else coreStar.lineTo(pOuter.x, pOuter.y)
        coreStar.lineTo(pInner.x, pInner.y)
    }
    coreStar.close()
    drawPath(coreStar, color = color, style = accentStroke)

    // Concentric delicate frame polygons
    val ring = Path().apply {
        outerVertices.forEachIndexed { idx, pt ->
            if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
        }
        close()
    }
    drawPath(ring, color = color.copy(alpha = color.alpha * 0.50f), style = thinStroke)
}

private data class FallingCoinSpec(
    val xFraction: Float,
    val startOffset: Float,
    val speed: Float,
    val sizeDp: Float,
    val swayPx: Float,
    val alpha: Float,
    val spinSpeed: Float,
    val depthFactor: Float,
)

private data class BurstCoinParticle(
    val vx: Float,
    val vy: Float,
    val sizeDp: Float,
    val spinSign: Float,
    val spinFactor: Float,
)

private data class CoinBurstWave(
    val id: Int,
    val origin: Offset,
    val particles: List<BurstCoinParticle>,
    val progress: Animatable<Float, androidx.compose.animation.core.AnimationVector1D>,
)

/**
 * Abundant 34-coin layered falling golden MissLive Coin shower reacting smoothly to drag wind.
 */
@Composable
private fun FallingMissLiveCoinsOverlay(
    windOffsetPx: Float,
    modifier: Modifier = Modifier,
) {
    val specs = remember {
        val rng = Random(2026)
        List(34) { idx ->
            val layer = idx % 3 // 0 = far background, 1 = mid, 2 = crisp foreground
            val sizeDp = when (layer) {
                0 -> 18f + rng.nextFloat() * 10f
                1 -> 28f + rng.nextFloat() * 10f
                else -> 38f + rng.nextFloat() * 12f
            }
            val speed = when (layer) {
                0 -> 0.72f + rng.nextFloat() * 0.25f
                1 -> 0.95f + rng.nextFloat() * 0.30f
                else -> 1.18f + rng.nextFloat() * 0.38f
            }
            val alpha = when (layer) {
                0 -> 0.34f + rng.nextFloat() * 0.16f
                1 -> 0.56f + rng.nextFloat() * 0.18f
                else -> 0.76f + rng.nextFloat() * 0.20f
            }
            FallingCoinSpec(
                xFraction = 0.04f + ((idx * 0.293f) % 0.92f),
                startOffset = (idx * 0.137f + rng.nextFloat() * 0.18f) % 1f,
                speed = speed,
                sizeDp = sizeDp,
                swayPx = 12f + rng.nextFloat() * 24f,
                alpha = alpha,
                spinSpeed = 0.85f + rng.nextFloat() * 1.4f,
                depthFactor = 0.45f + layer * 0.45f,
            )
        }
    }

    val coinTransition = rememberInfiniteTransition(label = "falling_misslive_coins")
    val phase by coinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "coin_fall_phase",
    )

    BoxWithConstraints(modifier = modifier) {
        val density = androidx.compose.ui.platform.LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val coinPainter = painterResource(id = R.drawable.ic_misslive_coin)

        specs.forEachIndexed { idx, spec ->
            val t = (phase * spec.speed + spec.startOffset) % 1f
            val yPx = (-90f) + t * (heightPx + 180f)
            val sway = sin((t * 2f * PI + idx).toDouble()).toFloat() * spec.swayPx
            val rawX = (widthPx * spec.xFraction) + sway + (windOffsetPx * spec.depthFactor)
            val xPx = ((rawX % (widthPx + 80f)) + (widthPx + 80f)) % (widthPx + 80f) - 40f
            val edgeFade = when {
                t < 0.10f -> t / 0.10f
                t > 0.88f -> (1f - t) / 0.12f
                else -> 1f
            }.coerceIn(0f, 1f)
            val rotY = sin((t * 2f * PI * spec.spinSpeed + idx).toDouble()).toFloat() * 52f
            val rotZ = (t - 0.5f) * 44f * (if (idx % 2 == 0) 1f else -1f)

            Image(
                painter = coinPainter,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(spec.sizeDp.dp)
                    .graphicsLayer {
                        translationX = xPx - (size.width / 2f)
                        translationY = yPx - (size.height / 2f)
                        alpha = spec.alpha * edgeFade
                        rotationY = rotY
                        rotationZ = rotZ
                    },
            )
        }
    }
}

/**
 * Renders gravity-driven golden MissLive Coin burst waves spawned by tapping anywhere or on the logo.
 */
@Composable
private fun InteractiveCoinBurstLayer(
    waves: List<CoinBurstWave>,
    modifier: Modifier = Modifier,
) {
    if (waves.isEmpty()) return
    val coinPainter = painterResource(id = R.drawable.ic_misslive_coin)
    val gravity = 640f

    Box(modifier = modifier) {
        waves.forEach { wave ->
            val t = wave.progress.value
            val fade = (1f - t).coerceIn(0f, 1f)
            val scale = (0.72f + (1f - (t - 0.3f).coerceAtLeast(0f)) * 0.45f).coerceIn(0.6f, 1.25f)
            wave.particles.forEach { p ->
                val dx = p.vx * t
                val dy = p.vy * t + 0.5f * gravity * t * t
                Image(
                    painter = coinPainter,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(p.sizeDp.dp)
                        .graphicsLayer {
                            translationX = (wave.origin.x + dx) - (size.width / 2f)
                            translationY = (wave.origin.y + dy) - (size.height / 2f)
                            alpha = fade
                            scaleX = scale
                            scaleY = scale
                            rotationY = t * 360f * p.spinFactor * p.spinSign
                            rotationZ = t * 180f * p.spinSign
                        },
                )
            }
        }
    }
}


