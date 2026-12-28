package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.TikTokDivider
import com.example.ui.theme.TikTokInk
import com.example.ui.theme.TikTokInkMuted
import com.example.ui.theme.TikTokInputBg
import com.example.ui.theme.TikTokPink
import com.example.ui.theme.TikTokSurfaceWhite

/**
 * Admin Dashboard Sheet for managing live-stream gifts in the database:
 * id, Arabic/English name, price, animationUrl (Lottie/SVGA/WebM Alpha CDN),
 * audioUrl (MP3/AAC CDN), durationMs, priority (NORMAL / MEGA / LEGENDARY),
 * plus WebSocket room server URL configuration and live test preview.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GiftAdminDashboardSheet(
    gifts: List<LiveGiftOption>,
    wsServerUrl: String,
    onSaveWsUrl: (String) -> Unit,
    onUpsertGift: (LiveGiftOption) -> Unit,
    onResetDefaults: () -> Unit,
    onPreviewGift: (LiveGiftOption) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var editingGift by remember { mutableStateOf<LiveGiftOption?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var wsDraft by remember(wsServerUrl) { mutableStateOf(wsServerUrl) }

    val filtered = remember(gifts, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) gifts
        else gifts.filter {
            it.titleAr.lowercase().contains(q) ||
                it.titleEn.lowercase().contains(q) ||
                it.id.lowercase().contains(q) ||
                it.pack.shortLabelAr.lowercase().contains(q) ||
                it.number.toString() == q
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TikTokSurfaceWhite,
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            val activeEdit = editingGift
            if (activeEdit != null) {
                GiftEditForm(
                    initial = activeEdit,
                    onSave = { updated ->
                        onUpsertGift(updated)
                        editingGift = null
                    },
                    onPreview = onPreviewGift,
                    onCancel = { editingGift = null },
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = null, tint = TikTokPink)
                            Column {
                                Text(
                                    text = "لوحة إدارة الهدايا (${gifts.size})",
                                    fontFamily = CairoFontFamily,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TikTokInk,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = "تحكم في ملفات Lottie/WebM، الصوت MP3/AAC، المدة، والأولوية",
                                    fontSize = 10.5.sp,
                                    color = TikTokInkMuted,
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = TikTokInk)
                        }
                    }

                    // WebSocket Server URL Config
                    Surface(
                        color = TikTokInputBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.8.dp, TikTokDivider),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "رابط خادم المزامنة الفورية (WebSocket)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TikTokInk,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                OutlinedTextField(
                                    value = wsDraft,
                                    onValueChange = { wsDraft = it },
                                    placeholder = { Text("wss://your-server.com/live-gifts", fontSize = 11.5.sp) },
                                    singleLine = true,
                                    colors = tikTokTextFieldColors(),
                                    modifier = Modifier.weight(1f),
                                )
                                Button(
                                    onClick = { onSaveWsUrl(wsDraft) },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(48.dp),
                                ) {
                                    Text("حفظ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("ابحث بالاسم أو ID أو الرقم...", fontSize = 12.sp) },
                            singleLine = true,
                            colors = tikTokTextFieldColors(),
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = {
                                editingGift = LiveGiftOption(
                                    number = (gifts.maxOfOrNull { it.number } ?: 0) + 1,
                                    id = "custom_gift_${System.currentTimeMillis() % 10000}",
                                    emoji = "🎁",
                                    titleAr = "هدية جديدة",
                                    titleEn = "New Gift",
                                    coinsCost = 50L,
                                    tier = GiftTier.LUXURY,
                                    effectDescriptionAr = "تأثير هدية مخصص",
                                    durationMs = 4000L,
                                    priority = GiftPriority.MEGA,
                                )
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .background(TikTokPink.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                                .testTag("admin_add_gift_btn"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "إضافة هدية", tint = TikTokPink)
                        }
                        IconButton(
                            onClick = onResetDefaults,
                            modifier = Modifier
                                .size(48.dp)
                                .background(TikTokInputBg, RoundedCornerShape(12.dp))
                                .testTag("admin_reset_gifts_btn"),
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "استعادة الافتراضي", tint = TikTokInk)
                        }
                    }

                    HorizontalDivider(thickness = 0.6.dp, color = TikTokDivider)

                    if (filtered.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .testTag("admin_gifts_empty_state"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "لا توجد هدايا حالياً — اضغط + لإضافة هدية جديدة.",
                                color = TikTokInkMuted,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 200.dp, max = 380.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(filtered, key = { it.id }) { gift ->
                            Surface(
                                color = TikTokInputBg,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.7.dp, TikTokDivider),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    if (gift.artResId != null) {
                                        Image(
                                            painter = painterResource(id = gift.artResId),
                                            contentDescription = gift.titleAr,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(10.dp)),
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color(0xFF101822)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(gift.emoji, fontSize = 22.sp)
                                        }
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${gift.pack.shortLabelAr} • #${gift.number} ${gift.titleAr} • ${gift.coinsCost} عملة",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TikTokInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "ID: ${gift.id} • ${gift.priority.labelAr} • ${gift.durationMs / 1000.0}ث",
                                            fontSize = 10.sp,
                                            color = TikTokInkMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (gift.animationUrl.isNotBlank() || gift.audioUrl.isNotBlank()) {
                                            Text(
                                                text = buildString {
                                                    if (gift.animationUrl.isNotBlank()) append("✓ حركة CDN ")
                                                    if (gift.audioUrl.isNotBlank()) append("✓ صوت CDN")
                                                },
                                                fontSize = 9.5.sp,
                                                color = EmeraldVerified,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { onPreviewGift(gift) },
                                        modifier = Modifier.testTag("admin_preview_gift_${gift.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = "معاينة الحركة والصوت",
                                            tint = EmeraldVerified,
                                        )
                                    }
                                    IconButton(
                                        onClick = { editingGift = gift },
                                        modifier = Modifier.testTag("admin_edit_gift_${gift.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Edit,
                                            contentDescription = "تعديل الهدية",
                                            tint = TikTokPink,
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
    }
}

@Composable
private fun GiftEditForm(
    initial: LiveGiftOption,
    onSave: (LiveGiftOption) -> Unit,
    onPreview: (LiveGiftOption) -> Unit,
    onCancel: () -> Unit,
) {
    var id by remember(initial) { mutableStateOf(initial.id) }
    var nameAr by remember(initial) { mutableStateOf(initial.titleAr) }
    var nameEn by remember(initial) { mutableStateOf(initial.titleEn) }
    var priceText by remember(initial) { mutableStateOf(initial.coinsCost.toString()) }
    var durationText by remember(initial) { mutableStateOf(initial.durationMs.toString()) }
    var animUrl by remember(initial) { mutableStateOf(initial.animationUrl) }
    var audioUrl by remember(initial) { mutableStateOf(initial.audioUrl) }
    var priority by remember(initial) { mutableStateOf(initial.priority) }

    val buildUpdated = {
        val parsedPrice = priceText.toLongOrNull()?.coerceAtLeast(1L) ?: initial.coinsCost
        val parsedDuration = durationText.toLongOrNull()?.coerceIn(1800L, 10_000L) ?: initial.durationMs
        initial.copy(
            id = id.trim().ifBlank { initial.id },
            titleAr = nameAr.trim().ifBlank { initial.titleAr },
            titleEn = nameEn.trim().ifBlank { initial.titleEn },
            coinsCost = parsedPrice,
            durationMs = parsedDuration,
            animationUrl = animUrl.trim(),
            audioUrl = audioUrl.trim(),
            priority = priority,
            isBigGift = parsedPrice > com.example.data.model.WalletDefaults.BIG_GIFT_COIN_THRESHOLD,
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "تعديل بيانات الهدية #${initial.number}",
            fontFamily = CairoFontFamily,
            style = MaterialTheme.typography.titleMedium,
            color = TikTokInk,
            fontWeight = FontWeight.ExtraBold,
        )
        OutlinedTextField(
            value = id,
            onValueChange = { id = it },
            label = { Text("معرّف الهدية (id)") },
            singleLine = true,
            colors = tikTokTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = nameAr,
                onValueChange = { nameAr = it },
                label = { Text("الاسم بالعربية") },
                singleLine = true,
                colors = tikTokTextFieldColors(),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = nameEn,
                onValueChange = { nameEn = it },
                label = { Text("English Name") },
                singleLine = true,
                colors = tikTokTextFieldColors(),
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it.filter(Char::isDigit) },
                label = { Text("السعر (عملة)") },
                singleLine = true,
                colors = tikTokTextFieldColors(),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = durationText,
                onValueChange = { durationText = it.filter(Char::isDigit) },
                label = { Text("المدة (مللي ثانية)") },
                singleLine = true,
                colors = tikTokTextFieldColors(),
                modifier = Modifier.weight(1f),
            )
        }
        OutlinedTextField(
            value = animUrl,
            onValueChange = { animUrl = it },
            label = { Text("رابط فيديو/حركة الهدية (MP4 / WebM / Lottie JSON / SVGA)") },
            placeholder = { Text("https://cdn.example.com/gifts/lion_roar.mp4") },
            singleLine = true,
            colors = tikTokTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = audioUrl,
            onValueChange = { audioUrl = it },
            label = { Text("رابط ملف الصوت (MP3 / AAC - مثل زئير الأسد)") },
            placeholder = { Text("https://cdn.example.com/audio/lion_roar.mp3") },
            singleLine = true,
            colors = tikTokTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )

        Text("الأولوية في قائمة الانتظار:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TikTokInk)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GiftPriority.entries.forEach { p ->
                val selected = p == priority
                Surface(
                    color = if (selected) GoldAccent.copy(alpha = 0.25f) else TikTokInputBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(if (selected) 1.4.dp else 0.8.dp, if (selected) GoldAccent else TikTokDivider),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { priority = p },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = p.labelAr,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TikTokInk,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = { onPreview(buildUpdated()) },
                modifier = Modifier.weight(1f).height(48.dp),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("معاينة")
            }
            Button(
                onClick = { onSave(buildUpdated()) },
                colors = ButtonDefaults.buttonColors(containerColor = TikTokPink),
                modifier = Modifier.weight(1f).height(48.dp),
            ) {
                Text("حفظ التعديل", fontWeight = FontWeight.Bold)
            }
        }
        OutlinedButton(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            Text("إلغاء", color = TikTokInk)
        }
    }
}
