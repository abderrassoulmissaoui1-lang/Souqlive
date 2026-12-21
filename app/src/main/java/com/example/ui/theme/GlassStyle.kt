package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val GlassWhiteBorderTop = Color.White.copy(alpha = 0.28f)
val GlassWhiteBorderBottom = Color.White.copy(alpha = 0.06f)
val GlassSurfaceTint = Color(0xFF141826).copy(alpha = 0.62f)
val GlassSurfaceStrong = Color(0xFF111522).copy(alpha = 0.78f)
val GlassSurfaceSoft = Color.White.copy(alpha = 0.09f)

fun glassBorderBrush(accent: Color = Color.White): Brush = Brush.linearGradient(
    colors = listOf(
        accent.copy(alpha = 0.34f),
        Color.White.copy(alpha = 0.14f),
        Color.White.copy(alpha = 0.05f),
    ),
    start = Offset(0f, 0f),
    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
)

fun glassFillBrush(tint: Color = Color(0xFF181D2E), topAlpha: Float = 0.68f, bottomAlpha: Float = 0.46f): Brush =
    Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.12f),
            tint.copy(alpha = topAlpha),
            tint.copy(alpha = bottomAlpha),
        ),
        start = Offset(0f, 0f),
        end = Offset(0f, Float.POSITIVE_INFINITY),
    )

fun Modifier.glassPanel(
    shape: Shape = RoundedCornerShape(22.dp),
    accent: Color = Color.White,
    tint: Color = Color(0xFF161B2B),
    topAlpha: Float = 0.68f,
    bottomAlpha: Float = 0.48f,
    borderWidth: Dp = 1.dp,
): Modifier = this
    .clip(shape)
    .background(glassFillBrush(tint = tint, topAlpha = topAlpha, bottomAlpha = bottomAlpha))
    .border(borderWidth, glassBorderBrush(accent), shape)

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    accent: Color = Color.White,
    tint: Color = Color(0xFF161B2B),
    borderWidth: Dp = 1.dp,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .glassPanel(
                shape = shape,
                accent = accent,
                tint = tint,
                borderWidth = borderWidth,
            )
            .padding(contentPadding),
        content = content,
    )
}

@Composable
fun GlassPillSurface(
    modifier: Modifier = Modifier,
    accent: Color = Color.White,
    tint: Color = Color(0xFF121625),
    alpha: Float = 0.62f,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(tint.copy(alpha = alpha))
            .border(BorderStroke(1.dp, glassBorderBrush(accent)), shape),
        content = content,
    )
}

/**
 * Ambient deep Moroccan glassmorphic backdrop with subtle emerald, crimson, and gold radial glows
 * so translucent frosted glass cards feel luminous and layered.
 */
@Composable
fun GlassAmbientBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A0D16),
                        Color(0xFF0E1320),
                        Color(0xFF0A0C14),
                    )
                )
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFC1272D).copy(alpha = 0.16f),
                            Color.Transparent,
                        ),
                        center = Offset(140f, 180f),
                        radius = 640f,
                    )
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF006233).copy(alpha = 0.16f),
                            Color.Transparent,
                        ),
                        center = Offset(900f, 1200f),
                        radius = 700f,
                    )
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            GoldAccent.copy(alpha = 0.09f),
                            Color.Transparent,
                        ),
                        center = Offset(820f, 260f),
                        radius = 520f,
                    )
                ),
        )
        content()
    }
}
