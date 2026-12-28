package com.example.ui.components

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
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.audio.LiveTapSoundEngine
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokPink
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/** True brand colors extracted from the official MissLive app icon (ic_misslive_fg). */
object MissLiveIconPalette {
    val Obsidian = Color(0xFF05060B)
    val CyanNeon = Color(0xFF00E5FF)
    val PinkNeon = Color(0xFFFF2D85)
    val LiveDotRed = Color(0xFFFF2D55)
    val WhiteCore = Color(0xFFFFFFFF)
    val WarmGold = Color(0xFFFFD15C)
    val AmberFire = Color(0xFFFF8C24)
}

enum class TapMilestoneType(val threshold: Long, val durationMs: Long, val labelAr: String) {
    MILESTONE_100(100L, 4200L, "100 تكبيسة • عملة متوهجة!"),
    MILESTONE_500(500L, 5000L, "500 تكبيسة • موجة ذهبية!"),
    MILESTONE_1000(1000L, 6200L, "1000 تكبيسة • أسطورة MissLive!"),
}

data class HostLevelInfo(
    val level: Int,
    val titleAr: String,
    val totalTaps: Long,
    val currentThreshold: Long,
    val nextThreshold: Long,
    val progress: Float,
    val accentStart: Color,
    val accentEnd: Color,
    val nextMilestoneTarget: Long,
)

data class TapCoinBurstItem(
    val id: Long,
    val originX: Float,
    val originY: Float,
    val velocityX: Float,
    val velocityY: Float,
    val sizeDp: Float,
    val spinDir: Float,
    val spinSpeed: Float,
    val tiltDeg: Float,
    val createdAtMs: Long,
)

/**
 * Progressive host leveling powered by total received live taps.
 * Higher levels visibly upgrade the host badge palette culminating in the
 * true MissLive app icon neon Cyan -> Pink identity at Level 7 (1000+ taps).
 */
fun computeHostLevel(totalTaps: Long): HostLevelInfo {
    val safe = totalTaps.coerceAtLeast(0L)
    val thresholds = longArrayOf(0L, 50L, 100L, 250L, 500L, 750L, 1000L)
    val titles = arrayOf(
        "مبتدئ",
        "صاعد",
        "متألق",
        "نجم اللايف",
        "متوهج ذهبي",
        "سفير البث",
        "أسطورة MissLive",
    )

    val (level, curStart, nextEnd, title) = if (safe < 1000L) {
        var idx = 0
        for (i in thresholds.indices) {
            if (safe >= thresholds[i]) idx = i
        }
        val start = thresholds[idx]
        val end = thresholds.getOrElse(idx + 1) { 1000L }
        LevelTuple(idx + 1, start, end, titles[idx])
    } else {
        val extraLevels = ((safe - 1000L) / 500L).toInt()
        val start = 1000L + extraLevels * 500L
        val end = start + 500L
        val titleText = if (extraLevels == 0) "أسطورة MissLive" else "أيقونة MissLive"
        LevelTuple(7 + extraLevels, start, end, titleText)
    }

    val span = (nextEnd - curStart).coerceAtLeast(1L)
    val prog = ((safe - curStart).toFloat() / span.toFloat()).coerceIn(0f, 1f)

    val (startColor, endColor) = when {
        level >= 7 -> MissLiveIconPalette.CyanNeon to MissLiveIconPalette.PinkNeon
        level >= 5 -> MissLiveIconPalette.AmberFire to MissLiveIconPalette.PinkNeon
        level >= 3 -> MissLiveIconPalette.WarmGold to MissLiveIconPalette.AmberFire
        else -> Color(0xFFFFE082) to GoldAccent
    }

    val nextMilestone = when {
        safe < 100L -> 100L
        safe < 500L -> 500L
        safe < 1000L -> 1000L
        else -> ((safe / 1000L) + 1L) * 1000L
    }

    return HostLevelInfo(
        level = level,
        titleAr = title,
        totalTaps = safe,
        currentThreshold = curStart,
        nextThreshold = nextEnd,
        progress = prog,
        accentStart = startColor,
        accentEnd = endColor,
        nextMilestoneTarget = nextMilestone,
    )
}

private data class LevelTuple(
    val level: Int,
    val start: Long,
    val end: Long,
    val title: String,
)

/** Detects when tapping crosses 100, 500, or 1000 (and subsequent 1000s) reliably even on fast double-taps. */
fun detectCrossedMilestone(previousTaps: Long, newTaps: Long): TapMilestoneType? {
    if (newTaps <= previousTaps) return null
    val prevThousands = previousTaps / 1000L
    val newThousands = newTaps / 1000L
    return when {
        (previousTaps < 1000L && newTaps >= 1000L) || (newThousands > prevThousands && newTaps >= 1000L) ->
            TapMilestoneType.MILESTONE_1000
        previousTaps < 500L && newTaps >= 500L -> TapMilestoneType.MILESTONE_500
        previousTaps < 100L && newTaps >= 100L -> TapMilestoneType.MILESTONE_100
        else -> null
    }
}

/** Formats tap count concisely (e.g., 85, 1.2K). */
fun formatTapCountCompact(count: Long): String {
    val c = count.coerceAtLeast(0L)
    return if (c >= 10_000L) {
        String.format(java.util.Locale.US, "%.1fK", c / 1000f)
    } else {
        c.toString()
    }
}

/** Generates 1-3 flying golden coin particles spawned directly from a tap point. */
fun createTapCoinParticles(
    seqStart: Long,
    origin: Offset,
    comboCount: Int,
): List<TapCoinBurstItem> {
    val now = System.currentTimeMillis()
    val count = when {
        comboCount >= 18 -> 3
        comboCount >= 7 -> 2
        else -> 1
    }
    return List(count) { i ->
        val spread = if (count == 1) (Random.nextFloat() - 0.5f) * 140f else (i - (count - 1) / 2f) * 110f + (Random.nextFloat() - 0.5f) * 60f
        TapCoinBurstItem(
            id = seqStart + i,
            originX = origin.x + (Random.nextFloat() - 0.5f) * 28f,
            originY = origin.y + (Random.nextFloat() - 0.5f) * 18f,
            velocityX = spread,
            velocityY = -(360f + Random.nextFloat() * 190f),
            sizeDp = 30f + Random.nextFloat() * 14f + if (comboCount >= 12) 6f else 0f,
            spinDir = if (Random.nextBoolean()) 1f else -1f,
            spinSpeed = 240f + Random.nextFloat() * 240f,
            tiltDeg = (Random.nextFloat() - 0.5f) * 30f,
            createdAtMs = now,
        )
    }
}

/**
 * Frameless floating Live Tap Coin Counter + Interactive Progress Line.
 * Placed directly over the live video with NO card, NO background, and NO border around the coin.
 * The coin rotates smoothly in 3D and floats continuously without stopping.
 */
@Composable
fun LiveHostTapLevelHud(
    streamTapCount: Long,
    hostTotalTaps: Long,
    isHostView: Boolean,
    onClickInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val levelInfo = remember(hostTotalTaps) { computeHostLevel(hostTotalTaps) }
    val pulseScale = remember { Animatable(1f) }
    val animatedProgress by animateFloatAsState(
        targetValue = levelInfo.progress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "host_level_progress",
    )

    // Continuous non-stop coin motion & interactive progress-line shimmer
    val infinite = rememberInfiniteTransition(label = "tap_hud_coin_motion")
    val spinDeg by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "coin_continuous_spin",
    )
    val floatY by infinite.animateFloat(
        initialValue = -2.8f,
        targetValue = 2.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "coin_continuous_float",
    )
    val lineShimmer by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "progress_line_shimmer",
    )

    LaunchedEffect(streamTapCount) {
        if (streamTapCount > 0L) {
            pulseScale.snapTo(1.22f)
            pulseScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.48f, stiffness = 460f),
            )
        }
    }

    val density = LocalDensity.current
    val accentBrush = Brush.linearGradient(listOf(levelInfo.accentStart, levelInfo.accentEnd))
    val textShadow = remember {
        Shadow(
            color = Color.Black.copy(alpha = 0.90f),
            offset = Offset(1f, 2f),
            blurRadius = 7f,
        )
    }

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClickInfo)
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag(if (isHostView) "broadcaster_tap_level_hud" else "live_tap_level_hud"),
        verticalArrangement = Arrangement.spacedBy(3.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Borderless, frameless coin moving continuously without stopping
            Image(
                painter = painterResource(id = R.drawable.ic_misslive_coin),
                contentDescription = "عملة misslive",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(38.dp)
                    .graphicsLayer {
                        scaleX = pulseScale.value
                        scaleY = pulseScale.value
                        translationY = floatY * density.density
                        rotationY = spinDeg
                        rotationZ = sin(spinDeg * PI.toFloat() / 180f) * 6f
                        cameraDistance = 12f * density.density
                    },
            )

            // Crisp floating tap/coin count only (no surrounding frame)
            Text(
                text = formatTapCountCompact(streamTapCount),
                style = TextStyle(
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    shadow = textShadow,
                ),
                maxLines = 1,
                modifier = Modifier.graphicsLayer {
                    scaleX = pulseScale.value
                    scaleY = pulseScale.value
                },
            )
        }

        // Interactive glowing progress line reacting to taps
        Box(
            modifier = Modifier
                .width(114.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.24f)),
        ) {
            val fillFraction = animatedProgress.coerceAtLeast(0.06f)
            Box(
                modifier = Modifier
                    .fillMaxWidth(fillFraction)
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(accentBrush),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val sx = size.width * lineShimmer
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.72f),
                                Color.Transparent,
                            ),
                            startX = sx - 28f,
                            endX = sx + 28f,
                        ),
                    )
                }
            }
        }
    }
}

/** Flying coin particles layer triggered dynamically by viewer/host taps. */
@Composable
fun LiveTapCoinParticlesLayer(
    particles: List<TapCoinBurstItem>,
    frameTimeMs: Long,
    modifier: Modifier = Modifier,
) {
    if (particles.isEmpty()) return
    val density = LocalDensity.current
    val coinPainter = painterResource(id = R.drawable.ic_misslive_coin)

    Box(modifier = modifier.fillMaxSize()) {
        particles.forEach { p ->
            val ageSec = ((frameTimeMs - p.createdAtMs).coerceAtLeast(0L)) / 1000f
            val lifeSec = 1.05f
            if (ageSec < lifeSec) {
                val t = ageSec / lifeSec
                val xPx = p.originX + p.velocityX * ageSec + sin(ageSec * 7.5f + p.id) * 18f
                val yPx = p.originY + p.velocityY * ageSec + 220f * ageSec * ageSec
                val alpha = when {
                    t < 0.12f -> t / 0.12f
                    t > 0.68f -> (1f - (t - 0.68f) / 0.32f).coerceIn(0f, 1f)
                    else -> 1f
                }
                val scale = when {
                    t < 0.16f -> 0.45f + (t / 0.16f) * 0.65f
                    else -> 1.1f - (t - 0.16f) * 0.25f
                }
                val sizePx = with(density) { p.sizeDp.dp.toPx() }
                Image(
                    painter = coinPainter,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (xPx - sizePx / 2f).roundToInt(),
                                y = (yPx - sizePx / 2f).roundToInt(),
                            )
                        }
                        .size(p.sizeDp.dp)
                        .graphicsLayer {
                            this.alpha = alpha
                            scaleX = scale
                            scaleY = scale
                            rotationY = ageSec * p.spinSpeed * p.spinDir
                            rotationZ = p.tiltDeg + sin(ageSec * 5f) * 14f
                            cameraDistance = 12f * density.density
                        },
                )
            }
        }
    }
}

/** Floating combo burst pill shown briefly during rapid tapping. */
@Composable
fun LiveTapComboPill(
    comboCount: Int,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = comboCount >= 3,
        enter = scaleIn(spring(dampingRatio = 0.55f)) + fadeIn(tween(120)),
        exit = scaleOut(tween(180)) + fadeOut(tween(180)),
        modifier = modifier,
    ) {
        val accent = when {
            comboCount >= 25 -> listOf(MissLiveIconPalette.CyanNeon, MissLiveIconPalette.PinkNeon)
            comboCount >= 12 -> listOf(MissLiveIconPalette.AmberFire, MissLiveIconPalette.PinkNeon)
            else -> listOf(MissLiveIconPalette.WarmGold, MissLiveIconPalette.AmberFire)
        }
        Surface(
            color = MissLiveIconPalette.Obsidian.copy(alpha = 0.72f),
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.2.dp, Brush.linearGradient(accent)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_misslive_coin),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "×$comboCount",
                    style = TextStyle(
                        brush = Brush.linearGradient(accent),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                )
            }
        }
    }
}

/** Floating level-up announcement pill. */
@Composable
fun LiveTapLevelUpBanner(
    levelInfo: HostLevelInfo?,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = levelInfo != null,
        enter = slideInVertically { -it / 2 } + scaleIn(spring(dampingRatio = 0.6f)) + fadeIn(),
        exit = slideOutVertically { -it / 2 } + fadeOut(),
        modifier = modifier,
    ) {
        levelInfo?.let { info ->
            val grad = Brush.linearGradient(listOf(info.accentStart, info.accentEnd))
            Surface(
                color = MissLiveIconPalette.Obsidian.copy(alpha = 0.88f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.5.dp, grad),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(text = "⬆️", fontSize = 16.sp)
                    Text(
                        text = "ارتفع مستوى البث إلى ${info.level} • ${info.titleAr}",
                        fontFamily = CairoFontFamily,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

/**
 * Full-screen non-blocking milestone overlay supporting the 3 distinct tiers:
 *  - 100 taps: GIF-like looping slightly larger golden coin with bounce, 3D spin & shimmer.
 *  - 500 taps: Different figure-8 orbital motion + 6 orbiting mini-coins + shockwave rings.
 *  - 1000 taps: Completely different grand neon vortex in the TRUE MissLive app icon colors!
 */
@Composable
fun LiveTapMilestoneOverlay(
    milestone: TapMilestoneType?,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = milestone != null,
        enter = fadeIn(tween(220)) + scaleIn(tween(280, easing = FastOutSlowInEasing), initialScale = 0.72f),
        exit = fadeOut(tween(380)) + scaleOut(tween(320), targetScale = 1.12f),
        modifier = modifier.fillMaxSize(),
    ) {
        when (milestone) {
            TapMilestoneType.MILESTONE_100 -> Milestone100GifCoin()
            TapMilestoneType.MILESTONE_500 -> Milestone500OrbitCelebration()
            TapMilestoneType.MILESTONE_1000 -> Milestone1000TrueIconCelebration()
            null -> Unit
        }
    }
}

/** 100 Taps: Slightly larger animated GIF-like looping golden coin with shimmer sweep & glow ring. */
@Composable
private fun Milestone100GifCoin() {
    val infinite = rememberInfiniteTransition(label = "m100_gif")
    val flipDeg by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "m100_flip",
    )
    val bounceY by infinite.animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 560, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "m100_bounce",
    )
    val haloScale by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "m100_halo",
    )
    val shimmerX by infinite.animateFloat(
        initialValue = -1.2f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "m100_shimmer",
    )

    val density = LocalDensity.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("milestone_100_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.offset(y = (-24).dp),
        ) {
            Box(
                modifier = Modifier.size(196.dp),
                contentAlignment = Alignment.Center,
            ) {
                // Soft pulsing golden aura + animated sparkle dots
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val baseR = size.minDimension * 0.34f * haloScale
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                MissLiveIconPalette.WarmGold.copy(alpha = 0.50f),
                                MissLiveIconPalette.WarmGold.copy(alpha = 0.14f),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = baseR * 1.45f,
                        ),
                        center = center,
                        radius = baseR * 1.45f,
                    )
                    // GIF-like looping orbiting sparkle dots
                    repeat(8) { idx ->
                        val angle = (idx * 45.0 + flipDeg * 0.7) * PI / 180.0
                        val r = size.minDimension * 0.42f
                        val dotPos = Offset(
                            x = center.x + (cos(angle) * r).toFloat(),
                            y = center.y + (sin(angle) * r).toFloat(),
                        )
                        drawCircle(
                            color = if (idx % 2 == 0) MissLiveIconPalette.WarmGold else Color.White,
                            radius = if (idx % 2 == 0) 5.5f else 3.5f,
                            center = dotPos,
                        )
                    }
                }

                // Slightly larger animated GIF-like coin with glossy diagonal shimmer
                Box(
                    modifier = Modifier
                        .size(122.dp)
                        .graphicsLayer {
                            translationY = bounceY * density.density
                            rotationY = flipDeg
                            rotationZ = sin(flipDeg * PI.toFloat() / 180f) * 8f
                            cameraDistance = 14f * density.density
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_misslive_coin),
                        contentDescription = "عملة 100 تكبيسة",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                    ) {
                        val sx = size.width * shimmerX
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.55f),
                                    Color.Transparent,
                                ),
                                start = Offset(sx - 40f, 0f),
                                end = Offset(sx + 50f, size.height),
                            ),
                        )
                    }
                }
            }

            Surface(
                color = MissLiveIconPalette.Obsidian.copy(alpha = 0.80f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.5.dp, MissLiveIconPalette.WarmGold),
            ) {
                Text(
                    text = "✨ 100 تكبيسة! عملة MissLive ✨",
                    fontFamily = CairoFontFamily,
                    color = MissLiveIconPalette.WarmGold,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp),
                )
            }
        }
    }
}

/** 500 Taps: Completely distinct figure-8 motion, 6 orbiting mini-coins & golden-rose shockwaves. */
@Composable
private fun Milestone500OrbitCelebration() {
    val infinite = rememberInfiniteTransition(label = "m500_orbit")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "m500_phase",
    )
    val shock1 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "m500_shock1",
    )
    val shock2 by infinite.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "m500_shock2",
    )

    val density = LocalDensity.current
    val coinPainter = painterResource(id = R.drawable.ic_misslive_coin)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("milestone_500_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        val figX = sin(phase) * 34f
        val figY = sin(phase * 2f) * 20f - 24f

        // Dual expanding shockwave rings & glowing meteor trail
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f - with(density) { 24.dp.toPx() })
            val maxR = size.minDimension * 0.48f

            listOf(shock1, shock2 % 1f).forEach { s ->
                val radius = maxR * (0.28f + s * 0.72f)
                val alpha = (1f - s).coerceIn(0f, 1f) * 0.78f
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(
                            MissLiveIconPalette.AmberFire.copy(alpha = alpha),
                            MissLiveIconPalette.PinkNeon.copy(alpha = alpha),
                            MissLiveIconPalette.WarmGold.copy(alpha = alpha),
                            MissLiveIconPalette.AmberFire.copy(alpha = alpha),
                        )
                    ),
                    radius = radius,
                    center = center,
                    style = Stroke(width = (10f * (1f - s * 0.6f)).coerceAtLeast(3f)),
                )
            }

            // Warm central aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        MissLiveIconPalette.AmberFire.copy(alpha = 0.42f),
                        MissLiveIconPalette.PinkNeon.copy(alpha = 0.16f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = maxR * 0.9f,
                ),
                radius = maxR * 0.9f,
                center = center,
            )
        }

        // Figure-8 main centerpiece + 6 orbiting mini-coins
        Box(
            modifier = Modifier
                .size(260.dp)
                .offset(x = figX.dp, y = figY.dp),
            contentAlignment = Alignment.Center,
        ) {
            repeat(6) { idx ->
                val angle = phase + (idx * (2f * PI.toFloat() / 6f))
                val orbitX = cos(angle) * 102f
                val orbitY = sin(angle) * 56f
                val depthScale = 0.72f + (sin(angle) + 1f) * 0.22f
                Image(
                    painter = coinPainter,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .offset(x = orbitX.dp, y = orbitY.dp)
                        .size(44.dp)
                        .graphicsLayer {
                            scaleX = depthScale
                            scaleY = depthScale
                            rotationZ = (angle * 180f / PI.toFloat())
                            alpha = 0.68f + (sin(angle) + 1f) * 0.16f
                        },
                )
            }

            // Main enlarged coin swaying with figure-8 rhythm
            Image(
                painter = coinPainter,
                contentDescription = "احتفالية 500 تكبيسة",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(144.dp)
                    .graphicsLayer {
                        val pulse = 1f + sin(phase * 2f) * 0.08f
                        scaleX = pulse
                        scaleY = pulse
                        rotationZ = sin(phase) * 22f
                        rotationX = cos(phase * 2f) * 18f
                        cameraDistance = 14f * density.density
                    },
            )
        }

        Surface(
            color = MissLiveIconPalette.Obsidian.copy(alpha = 0.86f),
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(
                1.8.dp,
                Brush.linearGradient(listOf(MissLiveIconPalette.AmberFire, MissLiveIconPalette.PinkNeon)),
            ),
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = 128.dp),
        ) {
            Text(
                text = "🔥 500 تكبيسة • موجة ذهبية مشتعلة! 🔥",
                fontFamily = CairoFontFamily,
                style = TextStyle(
                    brush = Brush.linearGradient(listOf(MissLiveIconPalette.WarmGold, MissLiveIconPalette.PinkNeon)),
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 9.dp),
            )
        }
    }
}

/**
 * 1000 Taps: COMPLETELY DIFFERENT grand spectacle rendered in the
 * TRUE colors of the MissLive app icon (Obsidian #05060B, Cyan #00E5FF,
 * Hot Pink #FF2D85, crisp White core #FFFFFF, and LIVE dot #FF2D55).
 */
@Composable
private fun Milestone1000TrueIconCelebration() {
    val infinite = rememberInfiniteTransition(label = "m1000_neon")
    val spinFast by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "m1000_spin_fast",
    )
    val spinReverse by infinite.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "m1000_spin_rev",
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "m1000_pulse",
    )
    val liveBlink by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "m1000_live_blink",
    )
    val wave by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "m1000_wave",
    )

    val density = LocalDensity.current
    val trueIconBrush = remember {
        Brush.linearGradient(
            listOf(
                MissLiveIconPalette.CyanNeon,
                MissLiveIconPalette.WhiteCore,
                MissLiveIconPalette.PinkNeon,
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        MissLiveIconPalette.CyanNeon.copy(alpha = 0.14f),
                        MissLiveIconPalette.Obsidian.copy(alpha = 0.72f),
                        MissLiveIconPalette.Obsidian.copy(alpha = 0.88f),
                    )
                )
            )
            .testTag("milestone_1000_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        // Counter-rotating true-color neon vortex beams, shockwaves & Cyan/Pink starfield
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f - with(density) { 26.dp.toPx() })
            val outerR = size.minDimension * 0.48f

            // Radial light beams alternating true Cyan & Hot Pink
            rotate(degrees = spinReverse, pivot = center) {
                repeat(12) { idx ->
                    val angle = (idx * 30.0) * PI / 180.0
                    val end = Offset(
                        x = center.x + (cos(angle) * outerR * 1.15f).toFloat(),
                        y = center.y + (sin(angle) * outerR * 1.15f).toFloat(),
                    )
                    drawLine(
                        color = if (idx % 2 == 0) {
                            MissLiveIconPalette.CyanNeon.copy(alpha = 0.28f)
                        } else {
                            MissLiveIconPalette.PinkNeon.copy(alpha = 0.28f)
                        },
                        start = center,
                        end = end,
                        strokeWidth = 6f,
                        cap = StrokeCap.Round,
                    )
                }
            }

            // Dual glowing radial aura behind real app icon
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        MissLiveIconPalette.CyanNeon.copy(alpha = 0.38f),
                        MissLiveIconPalette.PinkNeon.copy(alpha = 0.28f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = outerR * 0.92f * pulse,
                ),
                radius = outerR * 0.92f * pulse,
                center = center,
            )

            // Expanding neon pulse ring
            drawCircle(
                brush = Brush.sweepGradient(
                    listOf(
                        MissLiveIconPalette.CyanNeon.copy(alpha = (1f - wave) * 0.9f),
                        MissLiveIconPalette.PinkNeon.copy(alpha = (1f - wave) * 0.9f),
                        MissLiveIconPalette.CyanNeon.copy(alpha = (1f - wave) * 0.9f),
                    )
                ),
                radius = outerR * (0.34f + wave * 0.72f),
                center = center,
                style = Stroke(width = 8f * (1f - wave * 0.5f)),
            )

            // Crisp segmented vortex ring rotating rapidly
            rotate(degrees = spinFast, pivot = center) {
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(
                            MissLiveIconPalette.CyanNeon,
                            MissLiveIconPalette.WhiteCore,
                            MissLiveIconPalette.PinkNeon,
                            MissLiveIconPalette.CyanNeon,
                        )
                    ),
                    radius = outerR * 0.54f,
                    center = center,
                    style = Stroke(width = 7f),
                )
            }

            // 14 orbiting true-color neon particles (Cyan, Pink, White)
            repeat(14) { idx ->
                val angle = ((idx * (360f / 14f)) + spinFast * 0.65f) * PI / 180.0
                val dist = outerR * (0.64f + (idx % 3) * 0.14f)
                val pos = Offset(
                    x = center.x + (cos(angle) * dist).toFloat(),
                    y = center.y + (sin(angle) * dist).toFloat(),
                )
                val color = when (idx % 3) {
                    0 -> MissLiveIconPalette.CyanNeon
                    1 -> MissLiveIconPalette.PinkNeon
                    else -> MissLiveIconPalette.WhiteCore
                }
                drawCircle(color = color, radius = if (idx % 2 == 0) 7.5f else 4.8f, center = pos)
            }
        }

        // Centerpiece: Real MissLive App Icon in its TRUE obsidian + Cyan/Pink neon colors
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.offset(y = (-14).dp),
        ) {
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .graphicsLayer {
                        scaleX = pulse
                        scaleY = pulse
                        rotationY = sin(spinFast * PI.toFloat() / 180f) * 14f
                        rotationZ = cos(spinReverse * PI.toFloat() / 180f) * 5f
                        cameraDistance = 16f * density.density
                    }
                    .clip(CircleShape)
                    .background(MissLiveIconPalette.Obsidian)
                    .border(width = 4.dp, brush = trueIconBrush, shape = CircleShape)
                    .padding(10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_misslive_fg),
                    contentDescription = "أيقونة MissLive الحقيقية عند 1000 تكبيسة",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                )
                // Signature red ● LIVE dot pulse mirroring the real icon
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(14.dp)
                        .alpha(liveBlink)
                        .clip(CircleShape)
                        .background(MissLiveIconPalette.LiveDotRed)
                        .border(1.5.dp, Color.White, CircleShape),
                )
            }

            Surface(
                color = MissLiveIconPalette.Obsidian.copy(alpha = 0.92f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(2.2.dp, trueIconBrush),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "👑 1000 تكبيسة! 👑",
                        fontFamily = CairoFontFamily,
                        style = TextStyle(
                            brush = trueIconBrush,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                    )
                    Text(
                        text = "توهّج MissLive الحقيقي • أسطورة البث",
                        fontFamily = CairoFontFamily,
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Stable
class LiveTapController(
    val particles: List<TapCoinBurstItem>,
    val frameTimeMs: Long,
    val comboCount: Int,
    val activeMilestone: TapMilestoneType?,
    val levelUpBanner: HostLevelInfo?,
    val onTapAt: (Offset, delta: Long) -> Unit,
)

/**
 * Shared interactive live-tap controller used by both viewer LiveStreamFullScreenCard
 * and host BroadcasterCameraScreen so coins, sounds, level-ups, and 100/500/1000 celebrations
 * behave identically across the whole live experience.
 */
@Composable
fun rememberLiveTapController(
    streamId: String,
    hostTotalTaps: Long,
    onRegisterTap: (delta: Long) -> Unit,
): LiveTapController {
    val haptic = LocalHapticFeedback.current
    val particles = remember(streamId) { mutableStateListOf<TapCoinBurstItem>() }
    var seq by remember(streamId) { mutableLongStateOf(0L) }
    var frameTimeMs by remember(streamId) { mutableLongStateOf(System.currentTimeMillis()) }
    var comboCount by remember(streamId) { mutableIntStateOf(0) }
    var lastTapEpochMs by remember(streamId) { mutableLongStateOf(0L) }
    var activeMilestone by remember(streamId) { mutableStateOf<TapMilestoneType?>(null) }
    var milestoneToken by remember(streamId) { mutableLongStateOf(0L) }
    var levelUpBanner by remember(streamId) { mutableStateOf<HostLevelInfo?>(null) }
    var levelUpToken by remember(streamId) { mutableLongStateOf(0L) }
    val latestHostTapsRef = remember(streamId) { longArrayOf(hostTotalTaps) }
    LaunchedEffect(hostTotalTaps) {
        if (hostTotalTaps > latestHostTapsRef[0]) {
            latestHostTapsRef[0] = hostTotalTaps
        }
    }

    // Drive smooth 60fps particle animation only while particles exist
    LaunchedEffect(particles.size > 0) {
        while (particles.isNotEmpty()) {
            withFrameMillis {
                val now = System.currentTimeMillis()
                frameTimeMs = now
                particles.removeAll { now - it.createdAtMs > 1100L }
            }
        }
    }

    // Auto-clear rapid combo counter after 1.6s of inactivity
    LaunchedEffect(lastTapEpochMs) {
        if (lastTapEpochMs > 0L) {
            delay(1600L)
            if (System.currentTimeMillis() - lastTapEpochMs >= 1550L) {
                comboCount = 0
            }
        }
    }

    // Auto-dismiss milestone celebration after its configured duration
    LaunchedEffect(milestoneToken) {
        val current = activeMilestone
        if (current != null && milestoneToken > 0L) {
            delay(current.durationMs)
            activeMilestone = null
        }
    }

    // Auto-dismiss level-up pill
    LaunchedEffect(levelUpToken) {
        if (levelUpBanner != null && levelUpToken > 0L) {
            delay(2800L)
            levelUpBanner = null
        }
    }

    val handleTap: (Offset, Long) -> Unit = { origin, delta ->
        val now = System.currentTimeMillis()
        val prevTotal = maxOf(latestHostTapsRef[0], hostTotalTaps)
        val nextTotal = prevTotal + delta
        latestHostTapsRef[0] = nextTotal

        comboCount = if (now - lastTapEpochMs <= 1400L) comboCount + 1 else 1
        lastTapEpochMs = now
        frameTimeMs = now

        val newItems = createTapCoinParticles(
            seqStart = seq,
            origin = origin,
            comboCount = comboCount,
        )
        seq += newItems.size
        particles.addAll(newItems)
        if (particles.size > 60) {
            particles.removeRange(0, particles.size - 60)
        }

        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onRegisterTap(delta)

        val crossed = detectCrossedMilestone(prevTotal, nextTotal)
        if (crossed != null) {
            activeMilestone = crossed
            milestoneToken += 1L
            when (crossed) {
                TapMilestoneType.MILESTONE_100 -> LiveTapSoundEngine.playMilestone100()
                TapMilestoneType.MILESTONE_500 -> LiveTapSoundEngine.playMilestone500()
                TapMilestoneType.MILESTONE_1000 -> LiveTapSoundEngine.playMilestone1000()
            }
        } else {
            LiveTapSoundEngine.playTapPop(comboCount)
        }

        val prevLevel = computeHostLevel(prevTotal)
        val nextLevel = computeHostLevel(nextTotal)
        if (nextLevel.level > prevLevel.level) {
            levelUpBanner = nextLevel
            levelUpToken += 1L
        }
    }

    return LiveTapController(
        particles = particles,
        frameTimeMs = frameTimeMs,
        comboCount = comboCount,
        activeMilestone = activeMilestone,
        levelUpBanner = levelUpBanner,
        onTapAt = handleTap,
    )
}
