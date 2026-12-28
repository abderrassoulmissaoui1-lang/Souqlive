package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.WalletDefaults
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.TikTokDivider
import com.example.ui.theme.TikTokInk
import com.example.ui.theme.TikTokInkMuted
import com.example.ui.theme.TikTokInkSecondary
import com.example.ui.theme.TikTokPink

/**
 * Compact locked wallet pill displaying the user's starter 30 coin balance.
 * Strictly non-functional / locked until further instructions.
 */
@Composable
fun LockedWalletPill(
    coinBalance: Long = WalletDefaults.STARTER_COINS,
    onLockedClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = Color(0xFFFFF8E1),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.9.dp, GoldAccent.copy(alpha = 0.55f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onLockedClick)
            .testTag("locked_wallet_pill"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_misslive_coin),
                contentDescription = "عملة MissLive",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = "$coinBalance ${WalletDefaults.COIN_LABEL_AR}",
                color = TikTokInk,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "المحفظة مقفلة حالياً",
                tint = TikTokInkMuted,
                modifier = Modifier.size(13.dp),
            )
        }
    }
}

/**
 * Locked Promote button reserved for future in-app audience promotion
 * (city, country, selected countries, or worldwide — calculated by viewer count).
 */
@Composable
fun LockedPromoteButton(
    onLockedClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = Color(0xFFF3F4F6),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.9.dp, TikTokDivider),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onLockedClick)
            .testTag("locked_promote_button"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Campaign,
                contentDescription = "ترويج",
                tint = TikTokInkSecondary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = "ترويج",
                color = TikTokInk,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "مقفل حالياً",
                tint = TikTokPink,
                modifier = Modifier.size(13.dp),
            )
        }
    }
}

/**
 * Settings Hub row showing the locked cash wallet and its starter 30 coin balance.
 */
@Composable
fun LockedWalletSettingsRow(
    coinBalance: Long = WalletDefaults.STARTER_COINS,
    onLockedClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onLockedClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("settings_locked_wallet_row"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFF3CD)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.AccountBalanceWallet,
                contentDescription = "المحفظة",
                tint = Color(0xFFB45309),
                modifier = Modifier.size(19.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "المحفظة النقدية",
                color = TikTokInk,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "مقفلة حالياً — لا يمكن استخدامها الآن",
                color = TikTokInkMuted,
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Surface(
            color = Color(0xFFFFF8E1),
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(0.7.dp, GoldAccent.copy(alpha = 0.65f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_misslive_coin),
                    contentDescription = "عملة MissLive",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "$coinBalance ${WalletDefaults.COIN_LABEL_AR}",
                    color = TikTokInk,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                )
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "مقفلة",
                    tint = TikTokInkMuted,
                    modifier = Modifier.size(12.dp),
                )
            }
        }
    }
}

/**
 * Settings Hub row showing the locked Promote button (city / country / countries / worldwide by viewers).
 */
@Composable
fun LockedPromoteSettingsRow(
    onLockedClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onLockedClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("settings_locked_promote_row"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color(0xFFF3F4F6)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Campaign,
                contentDescription = "ترويج",
                tint = TikTokInkSecondary,
                modifier = Modifier.size(19.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "زر الترويج داخل التطبيق",
                color = TikTokInk,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "المدينة • الدولة • دول مختارة • العالم (حسب عدد المشاهدين)",
                color = TikTokInkMuted,
                fontSize = 11.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(4.dp))
        Surface(
            color = TikTokPink.copy(alpha = 0.10f),
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(0.7.dp, TikTokPink.copy(alpha = 0.35f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "مقفل",
                    tint = TikTokPink,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = "مقفل",
                    color = TikTokPink,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
