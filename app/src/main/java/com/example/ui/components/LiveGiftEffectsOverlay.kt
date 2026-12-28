package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.R
import com.example.data.gifts.GiftRtcDataChannelAdapter
import com.example.data.gifts.GiftSocketStatus
import com.example.data.gifts.LiveGiftEvent
import com.example.data.gifts.LiveGiftQueueManager
import com.example.data.gifts.LiveGiftSocketClient
import com.example.ui.audio.GiftAudioManager
import com.example.ui.theme.CairoFontFamily
import kotlin.math.PI
import kotlin.math.sin

/**
 * Compact Silent In-Stream Gift Overlay for misslive.
 *
 * - Renders ALL gifts as small, lightweight floating gifts with gentle motion
 *   sliding smoothly **Right -> Left** above the bottom comments bar so the live
 *   video remains completely clear and unobstructed.
 * - Strictly **silent** — no sound effects or audio playback ever trigger.
 */
@Composable
fun LiveGiftEffectOverlay(
    event: LiveGiftEvent?,
    queuedCount: Int,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier,
    pendingQueue: List<LiveGiftEvent> = emptyList(),
) {
    // Gifts are always silent — guarantee no audio ever plays
    LaunchedEffect(event?.eventId) {
        GiftAudioManager.stopAll()
    }
    DisposableEffect(Unit) {
        onDispose { GiftAudioManager.stopAll() }
    }

    var videoFailed by remember(event?.eventId) { mutableStateOf(false) }
    val rawAnimUrl = event?.gift?.animationUrl?.trim().orEmpty()
    val playingRealVideo = event != null && isGiftVideoUrl(rawAnimUrl) && !videoFailed

    val comboScale = remember { Animatable(1f) }
    LaunchedEffect(event?.comboCount, event?.eventId) {
        if (event != null) {
            comboScale.snapTo(if (event.comboCount > 1) 1.38f else 1.18f)
            comboScale.animateTo(1f, spring(dampingRatio = 0.48f, stiffness = 460f))
        }
    }

    AnimatedVisibility(
        visible = event != null,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(240)),
        modifier = modifier.fillMaxSize(),
    ) {
        val current = event ?: return@AnimatedVisibility
        val g = current.gift
        val neonBorderBrush = remember {
            Brush.linearGradient(listOf(MissLiveIconPalette.CyanNeon, MissLiveIconPalette.PinkNeon))
        }
        val goldTextBrush = remember {
            Brush.linearGradient(listOf(Color(0xFFFFF7C2), MissLiveIconPalette.WarmGold, Color(0xFFFF9F1C)))
        }

        val infinite = rememberInfiniteTransition(label = "small_gift_${g.id}")
        val floatPhase by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "small_gift_float",
        )
        val gentlePulse by infinite.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.07f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 680, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "small_gift_pulse",
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("live_gift_effect_overlay_${g.id}"),
        ) {
            // Compact Right-to-Left Small Gift Strip positioned cleanly above bottom comments
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(start = 14.dp, end = 88.dp, bottom = 228.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // Small upcoming gifts waiting in queue (Right -> Left horizontal line)
                if (pendingQueue.isNotEmpty() || queuedCount > 0) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gift_queue_rtl_strip"),
                        ) {
                            if (queuedCount > 0) {
                                item(key = "queue_count_chip") {
                                    Surface(
                                        color = MissLiveIconPalette.Obsidian.copy(alpha = 0.72f),
                                        shape = RoundedCornerShape(999.dp),
                                        border = BorderStroke(0.8.dp, neonBorderBrush),
                                        modifier = Modifier.testTag("gift_queue_count_pill"),
                                    ) {
                                        Text(
                                            text = "+$queuedCount",
                                            fontFamily = CairoFontFamily,
                                            color = MissLiveIconPalette.CyanNeon,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                            }
                            items(pendingQueue.take(4), key = { it.eventId }) { queued ->
                                Surface(
                                    color = Color(0x9E121420),
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(0.8.dp, MissLiveIconPalette.CyanNeon.copy(alpha = 0.50f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        if (queued.gift.artResId != null) {
                                            Image(
                                                painter = painterResource(id = queued.gift.artResId),
                                                contentDescription = queued.gift.titleAr,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        } else {
                                            Text(queued.gift.emoji, fontSize = 12.sp)
                                        }
                                        Text(
                                            text = "${queued.senderName} ×${queued.comboCount}",
                                            fontFamily = CairoFontFamily,
                                            color = Color.White,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Active Small Silent Gift Banner sliding physically Right -> Left
                AnimatedContent(
                    targetState = current,
                    transitionSpec = {
                        (slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) { fullWidth -> fullWidth } + fadeIn(tween(180))) togetherWith
                            (slideOutHorizontally(tween(240, easing = FastOutSlowInEasing)) { fullWidth -> -fullWidth } + fadeOut(tween(160)))
                    },
                    label = "gift_sender_banner_rtl",
                ) { active ->
                    val ag = active.gift
                    val lottieUrl = ag.animationUrl.trim()
                    val hasLottieUrl = !playingRealVideo &&
                        GiftAnimationFormat.fromUrl(lottieUrl) == GiftAnimationFormat.LOTTIE

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.testTag("gift_sender_banner"),
                        ) {
                            Surface(
                                color = Color(0xBA121420),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.1.dp, neonBorderBrush),
                                modifier = Modifier.weight(1f, fill = false),
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 6.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(neonBorderBrush)
                                            .padding(1.5.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF1E2233)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = active.senderName.trim().firstOrNull()?.toString() ?: "م",
                                            fontFamily = CairoFontFamily,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f, fill = false)) {
                                        Text(
                                            text = active.senderName,
                                            fontFamily = CairoFontFamily,
                                            color = Color.White,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "أهدى ${ag.titleAr}",
                                            fontFamily = CairoFontFamily,
                                            color = Color(0xFFD5E1F5),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }

                                    Text(
                                        text = "×${active.comboCount}",
                                        style = TextStyle(
                                            brush = goldTextBrush,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Black,
                                        ),
                                        modifier = Modifier.graphicsLayer {
                                            scaleX = comboScale.value
                                            scaleY = comboScale.value
                                        },
                                    )
                                }
                            }

                            // Small borderless animated gift icon floating right beside the sender pill
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .graphicsLayer {
                                        translationY = sin(floatPhase) * 6f
                                        rotationZ = sin(floatPhase) * 6f
                                        scaleX = gentlePulse
                                        scaleY = gentlePulse
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                when {
                                    playingRealVideo -> {
                                        GiftVideoOverlayPlayer(
                                            videoUrl = rawAnimUrl,
                                            isMuted = true,
                                            onVideoError = { videoFailed = true },
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(14.dp)),
                                        )
                                    }
                                    hasLottieUrl -> {
                                        val comp by rememberLottieComposition(LottieCompositionSpec.Url(lottieUrl))
                                        if (comp != null) {
                                            LottieAnimation(
                                                composition = comp,
                                                iterations = LottieConstants.IterateForever,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        } else if (ag.artResId != null) {
                                            Image(
                                                painter = painterResource(id = ag.artResId),
                                                contentDescription = ag.titleAr,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        } else {
                                            Text(text = ag.emoji, fontSize = 36.sp)
                                        }
                                    }
                                    ag.useMissLiveCoinArt -> {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_misslive_coin),
                                            contentDescription = ag.titleAr,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .graphicsLayer { rotationY = floatPhase * (180f / PI.toFloat()) },
                                        )
                                    }
                                    ag.artResId != null -> {
                                        Image(
                                            painter = painterResource(id = ag.artResId),
                                            contentDescription = ag.titleAr,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }
                                    else -> {
                                        Text(text = ag.emoji, fontSize = 36.sp)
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

@Stable
class LiveGiftRoomController(
    val activeEvent: LiveGiftEvent?,
    val queuedCount: Int,
    val pendingQueue: List<LiveGiftEvent>,
    val socketStatus: GiftSocketStatus,
    val enqueueGift: (senderId: String, senderName: String, gift: LiveGiftOption) -> Unit,
    val onRtcDataMessage: (String) -> Unit,
)

@Composable
fun rememberLiveGiftRoomController(
    roomId: String,
    userId: String,
    wsServerUrl: String,
    giftsCatalog: List<LiveGiftOption>,
    rtcAdapter: GiftRtcDataChannelAdapter? = null,
): LiveGiftRoomController {
    val queueManager = remember(roomId) { LiveGiftQueueManager() }
    val socketClient = remember(roomId, userId, wsServerUrl, rtcAdapter) {
        LiveGiftSocketClient(
            roomId = roomId,
            userId = userId,
            serverUrl = wsServerUrl,
            giftLookup = { id -> giftsCatalog.firstOrNull { it.id == id } },
            rtcAdapter = rtcAdapter,
        )
    }

    val activeEvent by queueManager.activeEvent.collectAsState()
    val queuedCount by queueManager.queuedCount.collectAsState()
    val pendingQueue by queueManager.pendingQueueList.collectAsState()
    val socketStatus by socketClient.status.collectAsState()

    LaunchedEffect(socketClient, queueManager) {
        socketClient.connect()
        socketClient.incomingEvents.collect { event ->
            queueManager.enqueue(event)
        }
    }

    DisposableEffect(socketClient, queueManager) {
        onDispose {
            socketClient.disconnect()
            queueManager.clear()
            GiftAudioManager.stopAll()
        }
    }

    val enqueueGift: (String, String, LiveGiftOption) -> Unit = { senderId, senderName, gift ->
        val event = LiveGiftEvent(
            eventId = "${gift.id}_${System.nanoTime()}",
            roomId = roomId,
            senderId = senderId,
            senderName = senderName.ifBlank { "مشاهد" },
            gift = gift,
            comboCount = 1,
            timestampMs = System.currentTimeMillis(),
        )
        val sentViaNetwork = socketClient.sendGiftEvent(event)
        if (!sentViaNetwork) {
            queueManager.enqueue(event)
        }
    }

    return LiveGiftRoomController(
        activeEvent = activeEvent,
        queuedCount = queuedCount,
        pendingQueue = pendingQueue,
        socketStatus = socketStatus,
        enqueueGift = enqueueGift,
        onRtcDataMessage = { raw -> socketClient.onRtcDataMessage(raw) },
    )
}
