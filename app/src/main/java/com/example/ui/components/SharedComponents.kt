package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.Product
import com.example.data.storage.LocalAppStore
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.InfoSky
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianStroke
import com.example.ui.theme.TextPrimary

fun coverDrawableFor(coverKey: String): Int = when (coverKey) {
    "sneakers" -> R.drawable.img_live_sneakers
    "beauty" -> R.drawable.img_live_beauty
    "tech" -> R.drawable.img_live_tech
    else -> R.drawable.img_live_fashion
}

fun categoryCoverKey(category: String): String = when {
    category.contains("أحذية") || category.contains("إكسسوار") -> "sneakers"
    category.contains("تجميل") || category.contains("عطور") -> "beauty"
    category.contains("إلكترون") -> "tech"
    else -> "fashion"
}

@Composable
fun ProductImageView(
    product: Product,
    modifier: Modifier = Modifier,
    fallbackCoverKey: String? = null,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val context = LocalContext.current
    val model = androidx.compose.runtime.remember(product.id, product.imageUrl, product.name) {
        LocalAppStore.resolveProductImageModel(context, product)
    }
    val fallbackRes = coverDrawableFor(fallbackCoverKey ?: categoryCoverKey(product.category))
    if (model != null) {
        AsyncImage(
            model = model,
            contentDescription = product.name,
            contentScale = contentScale,
            error = painterResource(id = fallbackRes),
            placeholder = painterResource(id = fallbackRes),
            modifier = modifier,
        )
    } else {
        Image(
            painter = painterResource(id = fallbackRes),
            contentDescription = product.name,
            contentScale = contentScale,
            modifier = modifier,
        )
    }
}

fun swatchColorFor(colorName: String): Color = when (colorName.trim()) {
    "أسود" -> Color(0xFF1A1A22)
    "أبيض" -> Color(0xFFF5F6FA)
    "أحمر" -> Color(0xFFE53935)
    "بيج" -> Color(0xFFD7C0A1)
    "أزرق" -> Color(0xFF2979FF)
    "ذهبي" -> Color(0xFFFFB800)
    "أخضر" -> Color(0xFF2E9E6B)
    "وردي" -> Color(0xFFF06292)
    else -> Color(0xFF7B8298)
}

@Composable
fun LivePulseBadge(previewOnly: Boolean = false, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "live_pulse")
    val pulseAlpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )
    val bgColor = if (previewOnly) InfoSky.copy(alpha = 0.9f) else CoralPrimary
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(999.dp),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .alpha(pulseAlpha)
                    .clip(CircleShape)
                    .background(Color.White),
            )
            Text(
                text = if (previewOnly) "معاينة مباشرة" else "مباشر",
                style = MaterialTheme.typography.labelMedium,
                color = if (previewOnly) ObsidianBg else TextPrimary,
            )
        }
    }
}

/**
 * High-visibility pulsing LIVE badge overlaid on product photos when the owner is live.
 * Tapping jumps directly into that seller's live broadcast.
 */
@Composable
fun ClickableLiveNowBadge(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "مباشر",
) {
    val transition = rememberInfiniteTransition(label = "product_live_pulse")
    val pulseAlpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "product_pulse_alpha",
    )
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            color = Color(0xFFD90429).copy(alpha = 0.94f),
            shape = RoundedCornerShape(999.dp),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.85f)),
            shadowElevation = 6.dp,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .alpha(pulseAlpha)
                        .clip(CircleShape)
                        .background(Color.White),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
                )
            }
        }
    }
}

@Composable
fun VerifiedSellerBadge(modifier: Modifier = Modifier) {
    Surface(
        color = EmeraldVerified.copy(alpha = 0.18f),
        shape = RoundedCornerShape(999.dp),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = "بائع موثق",
                tint = EmeraldVerified,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = "موثَّق",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldVerified,
            )
        }
    }
}

@Composable
fun SameCityDeliveryChip(city: String, feeLabel: String, modifier: Modifier = Modifier) {
    Surface(
        color = ObsidianBg.copy(alpha = 0.65f),
        shape = RoundedCornerShape(999.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldVerified.copy(alpha = 0.45f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.LocalShipping,
                contentDescription = "توصيل داخل المدينة",
                tint = EmeraldVerified,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = "توصيل داخل $city • $feeLabel",
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
            )
        }
    }
}

@Composable
fun InteractiveStarRating(
    rating: Int,
    onRatingChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (star in 1..5) {
            val selected = star <= rating
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { onRatingChanged(star) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (selected) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = "تقييم $star نجوم",
                    tint = if (selected) GoldAccent else ObsidianStroke,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}
