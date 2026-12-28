package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.graphicsLayer
import com.example.data.gifts.GiftSocketStatus
import com.example.data.gifts.LiveGiftEvent
import com.example.data.model.ChatMessage
import com.example.data.model.WalletDefaults
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokDivider
import com.example.ui.theme.TikTokInk
import com.example.ui.theme.TikTokInkMuted
import com.example.ui.theme.TikTokInputBg
import com.example.ui.theme.TikTokPink
import com.example.ui.theme.TikTokSurfaceWhite

// Gift catalog schema lives in LiveGiftCatalog.kt (currently cleared to start fresh)

/**
 * Bottom live comments strip over video.
 * When no gift is active: pure shadowed floating text (zero clutter).
 * When a gift appears: lights up with a glowing Cyan/Pink/Gold animated border,
 * subtle pop pulse, and a live highlighted reaction line showing the gift's cutout icon & combo!
 */
@Composable
fun LiveFloatingCommentsOverlay(
    messages: List<ChatMessage>,
    modifier: Modifier = Modifier,
    maxVisible: Int = 4,
    activeGift: LiveGiftEvent? = null,
) {
    if (messages.isEmpty() && activeGift == null) return
    val shadow = remember {
        Shadow(
            color = Color.Black.copy(alpha = 0.92f),
            offset = Offset(1f, 2f),
            blurRadius = 6f,
        )
    }
    val reactScale by animateFloatAsState(
        targetValue = if (activeGift != null) 1.03f else 1f,
        animationSpec = spring(dampingRatio = 0.48f, stiffness = 420f),
        label = "comments_gift_react_scale",
    )
    val giftBorderBrush = Brush.linearGradient(
        if (activeGift != null) {
            listOf(activeGift.gift.tier.accentStart, MissLiveIconPalette.PinkNeon, MissLiveIconPalette.WarmGold)
        } else {
            listOf(Color.Transparent, Color.Transparent)
        }
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = reactScale
                scaleY = reactScale
            }
            .then(
                if (activeGift != null) {
                    Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xB80E1220),
                                    Color(0x940B0E18),
                                )
                            )
                        )
                        .border(1.4.dp, giftBorderBrush, RoundedCornerShape(14.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                } else {
                    Modifier
                }
            ),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        AnimatedVisibility(
            visible = activeGift != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            val evt = activeGift ?: return@AnimatedVisibility
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 3.dp)
                    .testTag("comments_live_gift_reaction"),
            ) {
                if (evt.gift.artResId != null) {
                    Image(
                        painter = painterResource(id = evt.gift.artResId),
                        contentDescription = evt.gift.titleAr,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(26.dp),
                    )
                } else {
                    Text(evt.gift.emoji, fontSize = 18.sp)
                }
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = MissLiveIconPalette.WarmGold, fontWeight = FontWeight.ExtraBold)) {
                            append("🔥 ${evt.senderName} ")
                        }
                        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                            append("أهدى ${evt.gift.titleAr} ")
                        }
                        withStyle(SpanStyle(color = MissLiveIconPalette.CyanNeon, fontWeight = FontWeight.Black)) {
                            append("×${evt.comboCount}")
                        }
                    },
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        messages.takeLast(maxVisible).forEach { msg ->
            val annotated = buildAnnotatedString {
                if (msg.sellerMessage) {
                    withStyle(SpanStyle(color = GoldAccent, fontWeight = FontWeight.ExtraBold)) {
                        append("★ البائع ")
                    }
                }
                withStyle(
                    SpanStyle(
                        color = if (msg.sellerMessage) TikTokCyan else Color(0xFFFFD1DC),
                        fontWeight = FontWeight.Bold,
                    )
                ) {
                    append("${msg.senderName}: ")
                }
                withStyle(
                    SpanStyle(
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                    )
                ) {
                    append(msg.text)
                }
            }
            Text(
                text = annotated,
                style = TextStyle(
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    shadow = shadow,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Dedicated Comments & Gifts Sheet:
 * Holds comment history, quick comment chips, comment-related actions,
 * and the expandable Gifts panel triggered via a button inside Comments.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LiveCommentsAndGiftsSheet(
    streamTitle: String,
    messages: List<ChatMessage>,
    isBroadcaster: Boolean,
    onDismiss: () -> Unit,
    onSendChat: (String) -> Unit,
    onSendGift: (LiveGiftOption) -> Unit,
    onShareStream: (() -> Unit)? = null,
    walletCoins: Long = WalletDefaults.STARTER_COINS,
    giftsCatalog: List<LiveGiftOption> = LiveGiftCatalog.defaultGifts,
    isSoundMuted: Boolean = false,
    socketStatus: GiftSocketStatus = GiftSocketStatus.LOCAL_MODE,
    onToggleMute: () -> Unit = {},
    onOpenAdminPanel: (() -> Unit)? = null,
    initialShowGiftsDrawer: Boolean = false,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var chatDraft by remember { mutableStateOf("") }
    var showGiftsDrawer by remember(initialShowGiftsDrawer) { mutableStateOf(initialShowGiftsDrawer) }
    var selectedPack by remember { mutableStateOf<GiftPack?>(null) }
    var selectedGiftTier by remember { mutableStateOf<GiftTier?>(null) }
    var lockedGiftNotice by remember { mutableStateOf<String?>(null) }
    val packScopedGifts = remember(selectedPack, giftsCatalog) {
        val pack = selectedPack
        if (pack == null) giftsCatalog else giftsCatalog.filter { it.pack == pack }
    }
    val visibleGifts = remember(selectedGiftTier, packScopedGifts) {
        val tier = selectedGiftTier
        if (tier == null) packScopedGifts
        else packScopedGifts.filter { it.tier == tier }
    }

    val quickReplies = remember(isBroadcaster) {
        if (isBroadcaster) {
            listOf("مرحباً بالجميع ✨", "التوصيل متاح اليوم 🚚", "تفضلوا بطلب المنتج من السلة 🛍️", "الكمية محدودة ⚡")
        } else {
            listOf("كم الثمن؟ 💰", "هل يوجد مقاس آخر؟", "تبارك الله ممتاز 🔥", "هل التوصيل متاح لمدينتي؟ 🚚")
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TikTokSurfaceWhite,
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Sheet Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "التعليقات والهدايا (${messages.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = TikTokInk,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = streamTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = TikTokInkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = TikTokInk)
                    }
                }

                HorizontalDivider(thickness = 0.6.dp, color = TikTokDivider)

                // Comments List (pure readable text rows)
                if (messages.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ChatBubbleOutline,
                                contentDescription = null,
                                tint = TikTokInkMuted,
                                modifier = Modifier.size(32.dp),
                            )
                            Text(
                                text = "لا توجد تعليقات بعد — ابدأ المحادثة أو أرسل هدية!",
                                style = MaterialTheme.typography.bodySmall,
                                color = TikTokInkMuted,
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 140.dp, max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(messages, key = { it.id.ifBlank { "${it.senderId}_${it.text.hashCode()}" } }) { msg ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Text(
                                    text = buildAnnotatedString {
                                        if (msg.sellerMessage) {
                                            withStyle(SpanStyle(color = TikTokPink, fontWeight = FontWeight.ExtraBold)) {
                                                append("[البائع] ")
                                            }
                                        }
                                        withStyle(SpanStyle(color = TikTokInk, fontWeight = FontWeight.Bold)) {
                                            append("${msg.senderName}: ")
                                        }
                                        withStyle(SpanStyle(color = TikTokInk.copy(alpha = 0.85f), fontWeight = FontWeight.Normal)) {
                                            append(msg.text)
                                        }
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                }

                // Comment-related Action Row inside Comments (Gifts Button + Share Stream + Quick Replies)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        color = if (showGiftsDrawer) TikTokPink else TikTokPink.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, TikTokPink.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { showGiftsDrawer = !showGiftsDrawer }
                            .testTag("comments_gifts_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CardGiftcard,
                                contentDescription = "الهدايا",
                                tint = if (showGiftsDrawer) Color.White else TikTokPink,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = if (showGiftsDrawer) "إخفاء الهدايا" else "الهدايا (${giftsCatalog.size}) 🎁",
                                color = if (showGiftsDrawer) Color.White else TikTokPink,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    if (onShareStream != null) {
                        Surface(
                            color = TikTokInputBg,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(0.8.dp, TikTokDivider),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable {
                                    onDismiss()
                                    onShareStream()
                                }
                                .testTag("comments_share_stream_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = "مشاركة البث",
                                    tint = TikTokInk,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "مشاركة البث",
                                    color = TikTokInk,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }

                // Expandable MissLive Gifts Panel inside Comments Drawer
                AnimatedVisibility(
                    visible = showGiftsDrawer,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Surface(
                        color = TikTokInputBg,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(0.9.dp, TikTokDivider),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column {
                                    Text(
                                        text = if (giftsCatalog.isEmpty()) "هدايا misslive (0)" else "هدايا misslive (${giftsCatalog.size})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TikTokInk,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Text(
                                        text = if (socketStatus == GiftSocketStatus.LOCAL_MODE) {
                                            "جاهزة مباشرة • بدون حاجة لأي روابط"
                                        } else {
                                            socketStatus.labelAr
                                        },
                                        fontSize = 10.sp,
                                        color = if (socketStatus == GiftSocketStatus.CONNECTED || socketStatus == GiftSocketStatus.RTC_DATA_CHANNEL) Color(0xFF059669) else TikTokInkMuted,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    if (onOpenAdminPanel != null) {
                                        IconButton(
                                            onClick = onOpenAdminPanel,
                                            modifier = Modifier.testTag("gifts_sheet_admin_button"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Settings,
                                                contentDescription = "لوحة إدارة الهدايا",
                                                tint = TikTokInk,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                    Surface(
                                        color = Color(0xFFFFF8E1),
                                        shape = RoundedCornerShape(999.dp),
                                        border = BorderStroke(0.7.dp, GoldAccent.copy(alpha = 0.65f)),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Image(
                                                painter = painterResource(id = R.drawable.ic_misslive_coin),
                                                contentDescription = "عملة MissLive",
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Text(
                                                text = "$walletCoins",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = TikTokInk,
                                            )
                                            Icon(
                                                imageVector = Icons.Filled.Lock,
                                                contentDescription = "المحفظة مقفلة حالياً",
                                                tint = TikTokInkMuted,
                                                modifier = Modifier.size(11.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            if (giftsCatalog.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp)
                                        .testTag("gifts_empty_state"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CardGiftcard,
                                            contentDescription = null,
                                            tint = TikTokInkMuted,
                                            modifier = Modifier.size(30.dp),
                                        )
                                        Text(
                                            text = "لا توجد هدايا حالياً",
                                            color = TikTokInk,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = "تم حذف جميع الهدايا — القائمة جاهزة للبدء من جديد.",
                                            color = TikTokInkMuted,
                                            fontSize = 11.sp,
                                        )
                                    }
                                }
                            } else {
                            // Collection Pack Strip
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                item {
                                    val active = selectedPack == null
                                    Surface(
                                        color = if (active) TikTokPink else TikTokSurfaceWhite,
                                        shape = RoundedCornerShape(999.dp),
                                        border = BorderStroke(0.9.dp, if (active) TikTokPink else TikTokDivider),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .clickable { selectedPack = null }
                                            .testTag("gift_pack_ALL"),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                        ) {
                                            Text(
                                                text = "كل المجموعات (${giftsCatalog.size})",
                                                color = if (active) Color.White else TikTokInk,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                            )
                                        }
                                    }
                                }
                                items(GiftPack.entries) { pack ->
                                    val active = selectedPack == pack
                                    val packCount = giftsCatalog.count { it.pack == pack }
                                    Surface(
                                        color = when {
                                            active -> MissLiveIconPalette.Obsidian
                                            pack.isLuxuryPack -> Color(0xFFFFF8E1)
                                            else -> TikTokSurfaceWhite
                                        },
                                        shape = RoundedCornerShape(999.dp),
                                        border = BorderStroke(
                                            width = if (active || pack.isLuxuryPack) 1.3.dp else 0.8.dp,
                                            color = when {
                                                active -> MissLiveIconPalette.CyanNeon
                                                pack.isLuxuryPack -> GoldAccent
                                                else -> TikTokDivider
                                            },
                                        ),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .clickable { selectedPack = pack }
                                            .testTag("gift_pack_${pack.code}"),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                        ) {
                                            Text(
                                                text = if (pack.isLuxuryPack) "★ ${pack.shortLabelAr} ($packCount)" else "${pack.shortLabelAr} ($packCount)",
                                                color = if (active) Color.White else TikTokInk,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                }
                            }

                            // Tier Filter Strip (48dp touch height)
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                item {
                                    val active = selectedGiftTier == null
                                    Surface(
                                        color = if (active) TikTokInk else TikTokSurfaceWhite,
                                        shape = RoundedCornerShape(999.dp),
                                        border = BorderStroke(0.8.dp, if (active) TikTokInk else TikTokDivider),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .clickable { selectedGiftTier = null }
                                            .testTag("gift_filter_ALL"),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                        ) {
                                            Text(
                                                text = "الكل (${packScopedGifts.size})",
                                                color = if (active) Color.White else TikTokInk,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                }
                                items(GiftTier.entries) { tier ->
                                    val active = selectedGiftTier == tier
                                    val tierCount = packScopedGifts.count { it.tier == tier }
                                    Surface(
                                        color = if (active) tier.accentStart.copy(alpha = 0.22f) else TikTokSurfaceWhite,
                                        shape = RoundedCornerShape(999.dp),
                                        border = BorderStroke(
                                            width = if (active) 1.3.dp else 0.8.dp,
                                            color = if (active) tier.accentStart else TikTokDivider,
                                        ),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .clickable { selectedGiftTier = tier }
                                            .testTag("gift_filter_${tier.code}"),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                        ) {
                                            Text(
                                                text = "${tier.filterLabelAr} ($tierCount)",
                                                color = if (active) TikTokInk else TikTokInkMuted,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                }
                            }

                            // 3-Column Scrollable Grid of 50 Gifts
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 120.dp, max = 290.dp)
                                    .testTag("live_gifts_grid"),
                            ) {
                                gridItems(visibleGifts, key = { it.id }) { gift ->
                                    val isLocked = gift.isBigGift && !WalletDefaults.UNLOCK_GIFTS_FOR_PREVIEW
                                    val isDarkStyledCard = gift.tier == GiftTier.APEX || gift.pack != GiftPack.PHOTOREALISTIC
                                    val tierBorder = Brush.linearGradient(
                                        listOf(gift.tier.accentStart, gift.tier.accentEnd)
                                    )
                                    Surface(
                                        color = when {
                                            gift.tier == GiftTier.APEX -> Color(0xFF0A0D18)
                                            gift.pack == GiftPack.ARMORED_ANIMALS -> Color(0xFF0E1729)
                                            gift.pack == GiftPack.VEHICLES -> Color(0xFF161A23)
                                            gift.pack == GiftPack.PREMIUM -> Color(0xFF141827)
                                            gift.pack == GiftPack.SHOPPING -> Color(0xFF1A1E24)
                                            isLocked -> Color(0xFFF3F4F6)
                                            else -> TikTokSurfaceWhite
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(
                                            width = if (gift.tier == GiftTier.APEX || gift.tier == GiftTier.LEGENDARY || gift.pack.isLuxuryPack || gift.pack == GiftPack.PREMIUM) 1.35.dp else 0.9.dp,
                                            brush = if (isLocked || gift.pack.isLuxuryPack || gift.pack == GiftPack.PREMIUM || gift.tier == GiftTier.APEX) tierBorder else Brush.linearGradient(
                                                listOf(gift.tier.accentStart.copy(alpha = 0.65f), gift.tier.accentEnd.copy(alpha = 0.65f))
                                            ),
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                if (isLocked) {
                                                    lockedGiftNotice =
                                                        "#${gift.number} ${gift.titleAr} (${gift.titleEn}) — ${gift.tier.labelAr}: ${gift.effectDescriptionAr}. تتطلب شراء ${gift.coinsCost} ${WalletDefaults.COIN_LABEL_AR} (المحفظة مقفلة حالياً)."
                                                } else {
                                                    lockedGiftNotice = null
                                                    onSendGift(gift)
                                                }
                                            }
                                            .testTag("gift_option_${gift.id}"),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 6.dp, vertical = 7.dp),
                                        ) {
                                            Text(
                                                text = "#${gift.number}",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = when {
                                                    gift.tier == GiftTier.APEX -> MissLiveIconPalette.WarmGold
                                                    isDarkStyledCard -> Color.White.copy(alpha = 0.72f)
                                                    else -> TikTokInkMuted
                                                },
                                                modifier = Modifier.align(Alignment.TopStart),
                                            )
                                            if (isLocked) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .size(16.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (gift.tier == GiftTier.APEX) MissLiveIconPalette.PinkNeon
                                                            else TikTokPink
                                                        ),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Lock,
                                                        contentDescription = "يتطلب شراء عملة MissLive",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(9.5.dp),
                                                    )
                                                }
                                            } else if (selectedPack == null) {
                                                Surface(
                                                    color = when (gift.pack) {
                                                        GiftPack.ARMORED_ANIMALS -> MissLiveIconPalette.CyanNeon.copy(alpha = 0.28f)
                                                        GiftPack.VEHICLES -> GoldAccent.copy(alpha = 0.28f)
                                                        GiftPack.PHOTOREALISTIC -> MissLiveIconPalette.CyanNeon.copy(alpha = 0.18f)
                                                        GiftPack.PREMIUM -> MissLiveIconPalette.PinkNeon.copy(alpha = 0.25f)
                                                        GiftPack.SHOPPING -> GoldAccent.copy(alpha = 0.22f)
                                                    },
                                                    shape = RoundedCornerShape(999.dp),
                                                    modifier = Modifier.align(Alignment.TopEnd),
                                                ) {
                                                    Text(
                                                        text = if (gift.pack.isLuxuryPack) "فاخرة" else gift.pack.shortLabelAr,
                                                        fontSize = 7.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = when (gift.pack) {
                                                            GiftPack.ARMORED_ANIMALS -> Color(0xFF8BEFFF)
                                                            GiftPack.VEHICLES -> MissLiveIconPalette.WarmGold
                                                            GiftPack.PHOTOREALISTIC -> TikTokInk
                                                            GiftPack.PREMIUM -> Color(0xFFFFA5D0)
                                                            GiftPack.SHOPPING -> MissLiveIconPalette.WarmGold
                                                        },
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                                    )
                                                }
                                            }
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 12.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                            ) {
                                                if (gift.useMissLiveCoinArt) {
                                                    Image(
                                                        painter = painterResource(id = R.drawable.ic_misslive_coin),
                                                        contentDescription = gift.titleAr,
                                                        contentScale = ContentScale.Fit,
                                                        modifier = Modifier.size(44.dp),
                                                    )
                                                } else if (gift.artResId != null) {
                                                    Image(
                                                        painter = painterResource(id = gift.artResId),
                                                        contentDescription = gift.titleAr,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier
                                                            .size(48.dp)
                                                            .clip(RoundedCornerShape(10.dp)),
                                                    )
                                                } else {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(48.dp)
                                                            .clip(if (gift.pack == GiftPack.PREMIUM) RoundedCornerShape(14.dp) else CircleShape)
                                                            .background(
                                                                Brush.radialGradient(
                                                                    colors = listOf(
                                                                        gift.tier.accentStart.copy(alpha = 0.34f),
                                                                        gift.tier.accentEnd.copy(alpha = 0.14f),
                                                                        Color.Transparent,
                                                                    )
                                                                )
                                                            ),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        Text(
                                                            text = gift.emoji,
                                                            fontSize = 27.sp,
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = gift.titleAr,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isDarkStyledCard) Color.White else TikTokInk,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = gift.titleEn,
                                                    fontSize = 8.5.sp,
                                                    color = if (isDarkStyledCard) Color.White.copy(alpha = 0.72f) else TikTokInkMuted,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                ) {
                                                    Image(
                                                        painter = painterResource(id = R.drawable.ic_misslive_coin),
                                                        contentDescription = null,
                                                        contentScale = ContentScale.Fit,
                                                        modifier = Modifier.size(12.dp),
                                                    )
                                                    Text(
                                                        text = LiveGiftCatalog.formatCoinCost(gift.coinsCost),
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = when {
                                                            isDarkStyledCard -> MissLiveIconPalette.WarmGold
                                                            isLocked -> Color(0xFFB45309)
                                                            else -> TikTokPink
                                                        },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (lockedGiftNotice != null) {
                                Surface(
                                    color = Color(0xFFFFF8E1),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("gift_locked_purchase_notice"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_misslive_coin),
                                            contentDescription = "عملة MissLive",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(26.dp),
                                        )
                                        Text(
                                            text = lockedGiftNotice.orEmpty(),
                                            color = TikTokInk,
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = if (WalletDefaults.UNLOCK_GIFTS_FOR_PREVIEW) {
                                        "جميع الهدايا المتاحة (${giftsCatalog.size}) مفتوحة الآن للمعاينة كـ هدايا صغيرة بدون صوت — المحفظة ثابتة على 30 عملة."
                                    } else {
                                        "الهدايا البسيطة متاحة حالياً (1–30 عملة) • الهدايا الأكبر مقفلة حتى تفعيل شراء العملة — ويمكن معاينتها من لوحة الإدارة ⚙️."
                                    },
                                    color = TikTokInkMuted,
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp,
                                )
                            }
                            }
                        }
                    }
                }

                // Quick Comment Chips inside Comments Drawer (48dp touch target)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(quickReplies) { quickText ->
                        Surface(
                            color = TikTokInputBg,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { onSendChat(quickText) },
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp),
                            ) {
                                Text(
                                    text = quickText,
                                    color = TikTokInk,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }

                // Chat Input Bar inside Comments Sheet
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = chatDraft,
                        onValueChange = { if (it.length <= 240) chatDraft = it },
                        placeholder = {
                            Text(
                                text = if (isBroadcaster) "اكتب رداً للمشاهدين..." else "أضف تعليقاً...",
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(999.dp),
                        colors = tikTokTextFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("live_chat_input"),
                    )
                    IconButton(
                        onClick = {
                            if (chatDraft.isNotBlank()) {
                                onSendChat(chatDraft)
                                chatDraft = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .testTag("live_chat_send_button"),
                    ) {
                        Surface(
                            color = TikTokPink,
                            shape = CircleShape,
                            modifier = Modifier.size(44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "إرسال التعليق",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
