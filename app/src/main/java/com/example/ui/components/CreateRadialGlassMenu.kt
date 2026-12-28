package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokPink
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Glossy, ultra-transparent circular radial glassmorphic menu that blooms straight
 * upward from the animated black center "+" button in the bottom navigation bar.
 */
@Composable
fun CreateRadialGlassMenu(
    visible: Boolean,
    onDismiss: () -> Unit,
    onGoLive: () -> Unit,
    onUploadReel: () -> Unit,
    onUploadProduct: () -> Unit,
) {
    BackHandler(enabled = visible) {
        onDismiss()
    }

    val haptic = LocalHapticFeedback.current

    val bloomProduct = remember { Animatable(0f) }
    val bloomLive = remember { Animatable(0f) }
    val bloomReel = remember { Animatable(0f) }

    LaunchedEffect(visible) {
        if (visible) {
            bloomProduct.snapTo(0f)
            bloomLive.snapTo(0f)
            bloomReel.snapTo(0f)
            launch {
                bloomLive.animateTo(
                    1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
            launch {
                delay(45)
                bloomReel.animateTo(
                    1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
            launch {
                delay(85)
                bloomProduct.animateTo(
                    1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
        }
    }

    val infinite = rememberInfiniteTransition(label = "radial_glass_shimmer")
    val shimmerAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "glass_rim_angle",
    )
    val softPulse by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glass_soft_pulse",
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(160)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                // Ultra-transparent scrim so the live broadcast stays vividly visible underneath
                .background(Color.Black.copy(alpha = 0.22f))
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = onDismiss,
                )
                .testTag("radial_glass_create_overlay"),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp)
                    .size(width = 300.dp, height = 220.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                // Soft translucent circular arc guide glowing delicately behind the bubbles
                Canvas(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 18.dp)
                        .size(220.dp)
                        .graphicsLayer {
                            alpha = (bloomLive.value * 0.42f).coerceIn(0f, 0.42f)
                        },
                ) {
                    drawArc(
                        brush = Brush.horizontalGradient(
                            listOf(
                                GoldAccent.copy(alpha = 0.35f),
                                Color.White.copy(alpha = 0.72f),
                                TikTokCyan.copy(alpha = 0.35f),
                            )
                        ),
                        startAngle = 195f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(size.width * 0.06f, size.height * 0.14f),
                        size = Size(size.width * 0.88f, size.height * 0.88f),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }

                // LEFT BUBBLE: رفع منتج
                GlossyGlassRadialBubble(
                    icon = Icons.Filled.ShoppingBag,
                    label = "رفع منتج",
                    accent = GoldAccent,
                    progress = bloomProduct.value,
                    targetX = (-98).dp,
                    targetY = (-64).dp,
                    shimmerAngle = shimmerAngle,
                    softPulse = softPulse,
                    testTag = "create_choice_upload_product",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDismiss()
                        onUploadProduct()
                    },
                )

                // CENTER PEAK BUBBLE: بث مباشر
                GlossyGlassRadialBubble(
                    icon = Icons.Filled.Videocam,
                    label = "بث مباشر",
                    accent = TikTokPink,
                    progress = bloomLive.value,
                    targetX = 0.dp,
                    targetY = (-122).dp,
                    shimmerAngle = -shimmerAngle,
                    softPulse = softPulse,
                    testTag = "create_choice_go_live",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDismiss()
                        onGoLive()
                    },
                )

                // RIGHT BUBBLE: رفع ريلز
                GlossyGlassRadialBubble(
                    icon = Icons.Filled.Movie,
                    label = "رفع ريلز",
                    accent = TikTokCyan,
                    progress = bloomReel.value,
                    targetX = 98.dp,
                    targetY = (-64).dp,
                    shimmerAngle = shimmerAngle + 120f,
                    softPulse = softPulse,
                    testTag = "create_choice_upload_reel",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDismiss()
                        onUploadReel()
                    },
                )

                // Anchor translucent glossy Close "✕" circle matching the center black button spot
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 0.dp)
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss)
                        .testTag("radial_glass_close_btn"),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val r = size.minDimension / 2f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.52f),
                                    Color.White.copy(alpha = 0.14f),
                                ),
                                center = Offset(r * 0.72f, r * 0.65f),
                                radius = r * 1.1f,
                            ),
                            radius = r - 1.dp.toPx(),
                        )
                        drawCircle(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.85f),
                                    Color.White.copy(alpha = 0.18f),
                                    Color.White.copy(alpha = 0.55f),
                                )
                            ),
                            radius = r - 1.dp.toPx(),
                            style = Stroke(width = 1.2.dp.toPx()),
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "إغلاق الخيارات",
                        tint = Color.White,
                        modifier = Modifier
                            .size(22.dp)
                            .graphicsLayer { rotationZ = (1f - bloomLive.value) * -90f },
                    )
                }
            }
        }
    }
}

@Composable
private fun GlossyGlassRadialBubble(
    icon: ImageVector,
    label: String,
    accent: Color,
    progress: Float,
    targetX: Dp,
    targetY: Dp,
    shimmerAngle: Float,
    softPulse: Float,
    testTag: String,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .offset {
                IntOffset(
                    x = (targetX.toPx() * progress).roundToInt(),
                    y = (targetY.toPx() * progress).roundToInt(),
                )
            }
            .graphicsLayer {
                val s = (0.35f + 0.65f * progress).coerceAtLeast(0.1f)
                scaleX = s
                scaleY = s
                alpha = progress.coerceIn(0f, 1f)
            }
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onClick,
            )
            .testTag(testTag),
    ) {
        Box(
            modifier = Modifier.size(68.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val r = size.minDimension / 2f
                val center = Offset(w / 2f, h / 2f)

                // Soft luminous outer aura
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.24f * softPulse),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = r * 1.15f,
                    ),
                    radius = r * 1.15f,
                    center = center,
                )

                val circleR = r - 3.dp.toPx()

                // Ultra-transparent liquid crystal body fill
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.20f),
                            accent.copy(alpha = 0.10f),
                            Color.White.copy(alpha = 0.04f),
                        ),
                        center = Offset(w * 0.34f, h * 0.28f),
                        radius = circleR * 1.25f,
                    ),
                    radius = circleR,
                    center = center,
                )

                // Glossy top-left glass reflection crescent (wet mirror sheen!)
                drawOval(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.62f),
                            Color.White.copy(alpha = 0.04f),
                        ),
                        startY = h * 0.10f,
                        endY = h * 0.44f,
                    ),
                    topLeft = Offset(w * 0.22f, h * 0.12f),
                    size = Size(w * 0.56f, h * 0.26f),
                )

                // Subtle bottom inner caustic bounce light
                drawOval(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            accent.copy(alpha = 0.28f),
                        ),
                        startY = h * 0.68f,
                        endY = h * 0.90f,
                    ),
                    topLeft = Offset(w * 0.26f, h * 0.72f),
                    size = Size(w * 0.48f, h * 0.16f),
                )

                // Rotating shimmering crystal rim border
                rotate(degrees = shimmerAngle, pivot = center) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colorStops = arrayOf(
                                0.0f to Color.White.copy(alpha = 0.92f),
                                0.22f to accent.copy(alpha = 0.45f),
                                0.50f to Color.White.copy(alpha = 0.22f),
                                0.78f to accent.copy(alpha = 0.68f),
                                1.0f to Color.White.copy(alpha = 0.92f),
                            ),
                            center = center,
                        ),
                        radius = circleR,
                        center = center,
                        style = Stroke(width = 1.6.dp.toPx()),
                    )
                }
            }

            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(29.dp),
            )
        }

        Spacer(Modifier.height(4.dp))

        Text(
            text = label,
            fontFamily = CairoFontFamily,
            style = TextStyle(
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.85f),
                    offset = Offset(0f, 1.5f),
                    blurRadius = 6f,
                ),
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}
