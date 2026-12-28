package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.gifts.LiveGiftEvent
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokPink
import kotlin.math.PI
import kotlin.math.sin

/**
 * Interactive Liquid Sea-Wave Comments Bar pinned at the bottom of the live stream.
 *
 * - When the user / broadcaster is NOT typing (idle): renders a living translucent
 *   ocean-wave glass surface with layered cyan/aqua/deep-sea sine waves, glowing crest
 *   foam highlights, and rising bubbles that swell reactively with taps, comments, and gifts!
 * - When focused or typing: smoothly calms into a crisp frosted dark-glass input bar.
 * - Includes the **All Gifts** button directly inside the bar (zero separate comments icon!).
 */
@Composable
fun LiveSeaWaveCommentsBar(
    isBroadcaster: Boolean,
    giftsCount: Int,
    activitySignal: Long,
    activeGift: LiveGiftEvent?,
    onSendComment: (String) -> Unit,
    onOpenAllGifts: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var draft by remember { mutableStateOf("") }
    var isFocused by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val isTyping = isFocused || draft.isNotEmpty()

    // Reactive energy surge triggered on every tap, comment, or gift event
    val energy = remember { Animatable(0f) }
    LaunchedEffect(activitySignal, activeGift?.eventId, activeGift?.comboCount) {
        if (activitySignal > 0L || activeGift != null) {
            energy.snapTo(if (activeGift != null) 1f else 0.72f)
            energy.animateTo(
                targetValue = if (activeGift != null) 0.48f else 0f,
                animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            )
        }
    }

    // Continuous smooth wave motion
    val infinite = rememberInfiniteTransition(label = "sea_wave_comments_bar")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wave_phase",
    )
    val bubblePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bubble_phase",
    )

    // Smoothly calm wave height when typing so text stays razor sharp
    val waveIntensity by animateFloatAsState(
        targetValue = if (isTyping) 0.14f else (1f + energy.value * 0.9f),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 260f),
        label = "wave_intensity",
    )
    val barPulseScale by animateFloatAsState(
        targetValue = if (activeGift != null) 1.025f else 1f,
        animationSpec = spring(dampingRatio = 0.48f, stiffness = 380f),
        label = "bar_pulse_scale",
    )

    val shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp, bottomStart = 22.dp, bottomEnd = 22.dp)
    val borderBrush = if (activeGift != null) {
        Brush.horizontalGradient(listOf(TikTokCyan, TikTokPink, MissLiveIconPalette.WarmGold))
    } else if (isTyping) {
        Brush.horizontalGradient(listOf(TikTokCyan.copy(alpha = 0.85f), Color.White.copy(alpha = 0.55f)))
    } else {
        Brush.horizontalGradient(listOf(Color(0x9900E5FF), Color(0x8822D3EE), Color(0x88FF2D85)))
    }

    val sendAction = {
        val clean = draft.trim()
        if (clean.isNotEmpty()) {
            onSendComment(clean)
            draft = ""
            focusManager.clearFocus()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = barPulseScale
                scaleY = barPulseScale
            }
            .height(62.dp)
            .clip(shape)
            .border(1.25.dp, borderBrush, shape)
            .testTag("live_sea_wave_comments_bar"),
    ) {
        // Reuse Path instances across frames for zero-GC 60fps wave animation
        val backPath = remember { Path() }
        val frontPath = remember { Path() }
        val crestPath = remember { Path() }

        // Real-time Animated Liquid Sea-Wave Canvas Backdrop
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            // Base frosted sea-glass depth
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x55081A2E),
                        Color(0xC807192E),
                    ),
                ),
            )

            // Back translucent deep-teal ocean swell
            backPath.reset()
            run {
                val baseY = h * 0.42f
                val amp = (h * 0.16f) * waveIntensity
                backPath.moveTo(0f, h)
                backPath.lineTo(0f, baseY)
                var x = 0f
                val step = 14f
                while (x <= w + step) {
                    val nx = x / w
                    val y = baseY + sin(nx * 2f * PI.toFloat() * 1.4f + wavePhase) * amp +
                        sin(nx * 2f * PI.toFloat() * 2.8f - wavePhase * 0.6f) * (amp * 0.35f)
                    backPath.lineTo(x, y)
                    x += step
                }
                backPath.lineTo(w, h)
                backPath.close()
            }
            drawPath(
                path = backPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        (if (activeGift != null) TikTokPink else Color(0xFF0EA5E9)).copy(alpha = 0.40f),
                        Color(0xFF0C4A6E).copy(alpha = 0.56f),
                    ),
                ),
            )

            // Front shimmering aqua liquid wave + bright foam crest
            frontPath.reset()
            run {
                val baseY = h * 0.54f
                val amp = (h * 0.13f) * waveIntensity
                frontPath.moveTo(0f, h)
                frontPath.lineTo(0f, baseY)
                var x = 0f
                val step = 14f
                while (x <= w + step) {
                    val nx = x / w
                    val y = baseY + sin(nx * 2f * PI.toFloat() * 2.1f - wavePhase * 1.25f) * amp
                    frontPath.lineTo(x, y)
                    x += step
                }
                frontPath.lineTo(w, h)
                frontPath.close()
            }
            drawPath(
                path = frontPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        TikTokCyan.copy(alpha = 0.34f + energy.value * 0.16f),
                        Color(0xFF0284C7).copy(alpha = 0.44f),
                        (if (activeGift != null) MissLiveIconPalette.WarmGold else TikTokPink).copy(alpha = 0.30f + energy.value * 0.18f),
                    ),
                ),
            )

            // Glowing sea-foam crest highlight line tracing the front wave
            if (!isTyping) {
                crestPath.reset()
                val baseY = h * 0.54f
                val amp = (h * 0.13f) * waveIntensity
                var x = 0f
                val step = 14f
                var first = true
                while (x <= w + step) {
                    val nx = x / w
                    val y = baseY + sin(nx * 2f * PI.toFloat() * 2.1f - wavePhase * 1.25f) * amp
                    if (first) {
                        crestPath.moveTo(x, y)
                        first = false
                    } else {
                        crestPath.lineTo(x, y)
                    }
                    x += step
                }
                drawPath(
                    path = crestPath,
                    color = Color.White.copy(alpha = 0.38f + energy.value * 0.35f),
                    style = Stroke(width = 2.2f),
                )

                // Delicate floating sea bubbles reacting to live energy
                val bubbleCount = 7
                for (i in 0 until bubbleCount) {
                    val seed = (i * 0.145f + 0.06f) % 1f
                    val progress = (bubblePhase + i * 0.17f) % 1f
                    val bx = w * (seed + sin(progress * 2f * PI.toFloat() + i) * 0.025f)
                    val by = h * (0.95f - progress * 0.80f)
                    val br = 2.4f + (i % 3) * 1.8f + energy.value * 1.6f
                    drawCircle(
                        color = Color.White.copy(alpha = sin(progress * PI.toFloat()) * (0.34f + energy.value * 0.3f)),
                        radius = br,
                        center = Offset(bx, by),
                    )
                }
            }
        }

        // Foreground Controls: Inline Comment Input + Send + All Gifts Button
        Row(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // All Gifts Button directly inside the Comments Bar (48dp touch target)
            Surface(
                color = if (activeGift != null) {
                    TikTokPink
                } else {
                    Color(0xD60C1829)
                },
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.linearGradient(listOf(TikTokCyan, TikTokPink)),
                ),
                modifier = Modifier
                    .height(48.dp)
                    .clickable(onClick = onOpenAllGifts)
                    .testTag("comments_bar_all_gifts_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CardGiftcard,
                        contentDescription = "كل الهدايا",
                        tint = if (activeGift != null) Color.White else MissLiveIconPalette.WarmGold,
                        modifier = Modifier.size(19.dp),
                    )
                    Text(
                        text = if (giftsCount > 0) "الهدايا ($giftsCount)" else "الهدايا",
                        fontFamily = CairoFontFamily,
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Inline text field (frosted ocean transparent look when idle, crisp when typing)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (isTyping) Color(0xCC0D1B2A) else Color(0x36FFFFFF)
                    )
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (draft.isEmpty()) {
                    Text(
                        text = if (isBroadcaster) "اكتب تعليقاً أو رداً..." else "أضف تعليقاً للموجة...",
                        fontFamily = CairoFontFamily,
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 240) draft = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = CairoFontFamily,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    cursorBrush = SolidColor(TikTokCyan),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { sendAction() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused }
                        .testTag("live_bottom_comment_input"),
                )
            }

            // Send Button (48dp touch target)
            IconButton(
                onClick = { sendAction() },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("live_bottom_comment_send_button"),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (draft.isNotBlank()) {
                                Brush.linearGradient(listOf(TikTokCyan, TikTokPink))
                            } else {
                                Brush.linearGradient(listOf(Color(0x6600E5FF), Color(0x550EA5E9)))
                            }
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "إرسال التعليق",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
