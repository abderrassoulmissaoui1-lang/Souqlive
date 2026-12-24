package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppCatalog
import com.example.data.model.Order
import com.example.data.model.SavedBroadcast
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokDivider
import com.example.ui.theme.TikTokInk
import com.example.ui.theme.TikTokInkMuted
import com.example.ui.theme.TikTokPink
import com.example.ui.theme.TikTokSurfaceWhite

/**
 * TikTok-style Inbox tab ("صندوق الوارد") showing real buyer/seller orders,
 * saved broadcast clips, and activity notifications.
 */
@Composable
fun TikTokInboxTab(
    isSignedIn: Boolean,
    buyerOrders: List<Order>,
    sellerOrders: List<Order>,
    savedBroadcasts: List<SavedBroadcast>,
    onOpenOrders: () -> Unit,
    onOpenSavedArchive: () -> Unit,
    onOpenSellerStudio: () -> Unit,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(TikTokSurfaceWhite)
                .statusBarsPadding(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(
                    text = "صندوق الوارد",
                    color = TikTokInk,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            HorizontalDivider(thickness = 0.6.dp, color = TikTokDivider)

            if (!isSignedIn) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Notifications,
                        contentDescription = null,
                        tint = TikTokInkMuted.copy(alpha = 0.55f),
                        modifier = Modifier.size(68.dp),
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "الرسائل والإشعارات تظهر هنا",
                        color = TikTokInk,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "سجّل الدخول لمتابعة طلباتك، إشعارات المبيعات، ومشاركات المنتجات من أصدقائك.",
                        color = TikTokInkMuted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = onSignInClick,
                        colors = ButtonDefaults.buttonColors(containerColor = TikTokPink),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(48.dp).testTag("inbox_signin_btn"),
                    ) {
                        Text("تسجيل الدخول", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                ) {
                    item {
                        InboxCategoryRow(
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            tint = TikTokPink,
                            title = "طلبات الشراء والمبيعات",
                            subtitle = "${buyerOrders.size} طلب • ${sellerOrders.size} مبيع",
                            onClick = onOpenOrders,
                        )
                    }
                    item {
                        InboxCategoryRow(
                            icon = Icons.Filled.Movie,
                            tint = TikTokCyan,
                            title = "البثوث المحفوظة والمقاطع",
                            subtitle = "${savedBroadcasts.size} بث محفوظ",
                            onClick = onOpenSavedArchive,
                        )
                    }
                    item {
                        InboxCategoryRow(
                            icon = Icons.Filled.Storefront,
                            tint = Color(0xFF16A34A),
                            title = "أدوات التاجر والمنتجات",
                            subtitle = "إدارة الأسعار، المخزون، والصور",
                            onClick = onOpenSellerStudio,
                        )
                    }
                    item {
                        HorizontalDivider(thickness = 0.6.dp, color = TikTokDivider, modifier = Modifier.padding(vertical = 6.dp))
                        Text(
                            text = "آخر الإشعارات",
                            color = TikTokInkMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        )
                    }

                    val allOrders = (sellerOrders + buyerOrders).take(12)
                    if (allOrders.isEmpty()) {
                        item {
                            Text(
                                text = "لا توجد طلبات أو إشعارات جديدة حالياً.",
                                color = TikTokInkMuted,
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 36.dp),
                            )
                        }
                    } else {
                        items(allOrders, key = { "ord_${it.id}" }) { order ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onOpenOrders)
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(TikTokPink.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = TikTokPink, modifier = Modifier.size(22.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = order.productName,
                                        color = TikTokInk,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = "الكمية ${order.quantity} • ${order.totalPrice.toInt()} ${AppCatalog.currencySymbol(order.currency)} • ${order.buyerCity}",
                                        color = TikTokInkMuted,
                                        fontSize = 12.sp,
                                    )
                                }
                                Surface(
                                    color = TikTokPink.copy(alpha = 0.10f),
                                    shape = RoundedCornerShape(6.dp),
                                ) {
                                    Text(
                                        text = AppCatalog.orderStatusLabel(order.status),
                                        color = TikTokPink,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InboxCategoryRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(22.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = TikTokInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(text = subtitle, color = TikTokInkMuted, fontSize = 12.sp)
        }
        Icon(Icons.Filled.ChevronLeft, contentDescription = null, tint = TikTokInkMuted)
    }
}
