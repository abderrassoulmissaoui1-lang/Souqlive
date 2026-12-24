package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.LiveStream
import com.example.data.model.SavedBroadcast
import com.example.data.model.SellerReview
import com.example.data.security.SecurityUtils
import com.example.ui.components.InteractiveStarRating
import com.example.ui.components.MoroccanFlagView
import com.example.ui.components.TikTokCard
import com.example.ui.components.TikTokPrimaryButton
import com.example.ui.components.TikTokSecondaryButton
import com.example.ui.components.VerifiedSellerBadge
import com.example.ui.components.tikTokTextFieldColors
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.TikTokDivider
import com.example.ui.theme.TikTokInk
import com.example.ui.theme.TikTokInkMuted
import com.example.ui.theme.TikTokInkSecondary
import com.example.ui.theme.TikTokInputBg
import com.example.ui.theme.TikTokPink
import com.example.ui.theme.TikTokSurfaceWhite
import com.example.ui.theme.WhatsAppGreen

fun shareCleanText(context: Context, title: String, message: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, message)
        type = "text/plain"
    }
    val chooser = Intent.createChooser(sendIntent, title)
    runCatching { context.startActivity(chooser) }
}

fun buildCleanStreamShareMessage(stream: LiveStream): String = buildString {
    appendLine("شاهد هذا البث المباشر على MissLive التجارة مباشرة")
    appendLine("المتجر: ${stream.sellerName}")
    appendLine("العنوان: ${stream.title}")
    appendLine("المدينة: ${stream.sellerCity} • الفئة: ${stream.category}")
    if (stream.deliveryInCity) {
        appendLine("التوصيل داخل المدينة متاح")
    }
}

fun buildCleanClipShareMessage(broadcast: SavedBroadcast, clipSummary: String? = null): String = buildString {
    appendLine("مقطع من بث مباشر على MissLive التجارة مباشرة")
    appendLine("المتجر: ${broadcast.sellerName} (${broadcast.sellerCity})")
    appendLine("البث: ${broadcast.title}")
    if (!clipSummary.isNullOrBlank()) {
        appendLine("المقطع: $clipSummary")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareStreamBottomSheet(
    stream: LiveStream,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cleanMessage = remember(stream) { buildCleanStreamShareMessage(stream) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TikTokSurfaceWhite,
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MoroccanFlagView(modifier = Modifier.size(width = 28.dp, height = 18.dp))
                    Text("مشاركة البث مع المتابعين", style = MaterialTheme.typography.headlineSmall, color = TikTokInk, fontWeight = FontWeight.Bold)
                }

                TikTokCard(containerColor = TikTokInputBg, contentPadding = 14.dp) {
                    Text(cleanMessage.trim(), style = MaterialTheme.typography.bodyMedium, color = TikTokInk)
                }

                TikTokPrimaryButton(
                    text = "مشاركة نظيفة مع متابعيك",
                    icon = Icons.Filled.Share,
                    height = 50.dp,
                    onClick = {
                        shareCleanText(context, "بث مباشر — ${stream.sellerName}", cleanMessage)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "share_stream_system_button",
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    TikTokSecondaryButton(
                        text = "واتساب",
                        icon = Icons.AutoMirrored.Filled.Chat,
                        containerColor = WhatsAppGreen.copy(alpha = 0.12f),
                        contentColor = WhatsAppGreen,
                        borderColor = WhatsAppGreen.copy(alpha = 0.45f),
                        onClick = {
                            val ok = SecurityUtils.openWhatsApp(context, stream.whatsappNumber.ifBlank { "212" }, cleanMessage)
                            if (!ok) shareCleanText(context, stream.sellerName, cleanMessage)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "share_stream_whatsapp_button",
                    )
                    TikTokSecondaryButton(
                        text = "نسخ",
                        icon = Icons.Filled.ContentCopy,
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            clipboard?.setPrimaryClip(ClipData.newPlainText("MissLive", cleanMessage))
                            onNotify("تم نسخ رسالة البث النظيفة!")
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "share_stream_copy_button",
                    )
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerRatingsBottomSheet(
    stream: LiveStream,
    reviews: List<SellerReview>,
    isBusy: Boolean,
    onSubmitReview: (rating: Long, comment: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var newRating by remember { mutableIntStateOf(5) }
    var newComment by remember { mutableStateOf("") }
    val avgRating = remember(reviews) {
        if (reviews.isEmpty()) 0.0 else reviews.map { it.rating }.average()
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("تقييمات البائع", style = MaterialTheme.typography.headlineSmall, color = TikTokInk, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(stream.sellerName, style = MaterialTheme.typography.bodySmall, color = TikTokInkMuted)
                            if (stream.sellerVerified) VerifiedSellerBadge()
                        }
                    }
                    Surface(
                        color = GoldAccent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (reviews.isEmpty()) "جديد" else String.format("%.1f", avgRating),
                                style = MaterialTheme.typography.labelLarge,
                                color = TikTokInk,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                TikTokCard(containerColor = TikTokInputBg, contentPadding = 14.dp) {
                    InteractiveStarRating(rating = newRating, onRatingChanged = { newRating = it })
                    OutlinedTextField(
                        value = newComment,
                        onValueChange = { if (it.length <= 300) newComment = it },
                        label = { Text("اكتب تقييمك للبائع") },
                        maxLines = 2,
                        shape = RoundedCornerShape(10.dp),
                        colors = tikTokTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("ratings_sheet_comment_input"),
                    )
                    TikTokPrimaryButton(
                        text = "إرسال التقييم",
                        enabled = newComment.trim().length >= 2,
                        isBusy = isBusy,
                        height = 48.dp,
                        onClick = {
                            onSubmitReview(newRating.toLong(), newComment)
                            newComment = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "ratings_sheet_submit_button",
                    )
                }

                reviews.forEach { rev ->
                    TikTokCard(containerColor = TikTokInputBg, contentPadding = 12.dp, shape = RoundedCornerShape(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(rev.reviewerName, style = MaterialTheme.typography.titleSmall, color = TikTokInk, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                repeat(rev.rating.toInt().coerceIn(1, 5)) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                        Text(rev.comment, style = MaterialTheme.typography.bodySmall, color = TikTokInkSecondary)
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedBroadcastsSheet(
    savedBroadcasts: List<SavedBroadcast>,
    onAddClip: (broadcast: SavedBroadcast, clipTitle: String, rangeText: String) -> Unit,
    onDeleteBroadcast: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeClipTargetId by remember { mutableStateOf<String?>(null) }
    var clipTitle by remember { mutableStateOf("") }
    var clipStartSec by remember { mutableStateOf("00:10") }
    var clipEndSec by remember { mutableStateOf("00:40") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TikTokSurfaceWhite,
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Movie, contentDescription = null, tint = TikTokPink)
                    Text("بثوثي المحفوظة والمقاطع", style = MaterialTheme.typography.headlineSmall, color = TikTokInk, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "احتفظ ببثك المباشر في حسابك لقص مقاطع مميزة ومشاركتها مع متابعيك في أي وقت.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TikTokInkMuted,
                )

                if (savedBroadcasts.isEmpty()) {
                    TikTokCard(containerColor = TikTokInputBg, contentPadding = 18.dp) {
                        Text(
                            text = "لا توجد بثوث محفوظة بعد. أثناء البث المباشر اضغط زر «حفظ البث» داخل شاشة الكاميرا ليُحفَظ هنا.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TikTokInkSecondary,
                        )
                    }
                } else {
                    savedBroadcasts.forEach { rec ->
                        TikTokCard(
                            containerColor = TikTokSurfaceWhite,
                            borderColor = TikTokDivider,
                            contentPadding = 14.dp,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rec.title, style = MaterialTheme.typography.titleSmall, color = TikTokInk, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${rec.category} • ${rec.sellerCity} • ${rec.durationSeconds / 60}د ${rec.durationSeconds % 60}ث",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TikTokInkMuted,
                                    )
                                }
                                IconButton(onClick = { onDeleteBroadcast(rec.id) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف البث المحفوظ", tint = TikTokPink)
                                }
                            }

                            if (rec.clipSummaries.isNotEmpty()) {
                                rec.clipSummaries.forEach { clip ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(TikTokInputBg, RoundedCornerShape(10.dp))
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text("✂️ $clip", style = MaterialTheme.typography.bodySmall, color = TikTokInk, modifier = Modifier.weight(1f))
                                        IconButton(
                                            onClick = {
                                                shareCleanText(
                                                    context,
                                                    "مقطع من بث ${rec.sellerName}",
                                                    buildCleanClipShareMessage(rec, clip),
                                                )
                                            },
                                        ) {
                                            Icon(Icons.Filled.Share, contentDescription = "مشاركة المقطع", tint = TikTokPink, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                TikTokSecondaryButton(
                                    text = "أخذ مقطع",
                                    icon = Icons.Filled.ContentCut,
                                    onClick = {
                                        activeClipTargetId = if (activeClipTargetId == rec.id) null else rec.id
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                                TikTokPrimaryButton(
                                    text = "مشاركة",
                                    icon = Icons.Filled.Share,
                                    height = 48.dp,
                                    onClick = {
                                        shareCleanText(context, rec.title, buildCleanClipShareMessage(rec))
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }

                            if (activeClipTargetId == rec.id) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = clipTitle,
                                        onValueChange = { if (it.length <= 45) clipTitle = it },
                                        label = { Text("عنوان المقطع") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(10.dp),
                                        colors = tikTokTextFieldColors(),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = clipStartSec,
                                            onValueChange = { if (it.length <= 8) clipStartSec = it },
                                            label = { Text("من") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(10.dp),
                                            colors = tikTokTextFieldColors(),
                                            modifier = Modifier.weight(1f),
                                        )
                                        OutlinedTextField(
                                            value = clipEndSec,
                                            onValueChange = { if (it.length <= 8) clipEndSec = it },
                                            label = { Text("إلى") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(10.dp),
                                            colors = tikTokTextFieldColors(),
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    TikTokPrimaryButton(
                                        text = "حفظ المقطع ومشاركته لاحقاً",
                                        containerColor = EmeraldVerified,
                                        height = 48.dp,
                                        onClick = {
                                            val label = clipTitle.trim().ifBlank { "مقطع مميز" }
                                            onAddClip(rec, label, "$clipStartSec - $clipEndSec")
                                            clipTitle = ""
                                            activeClipTargetId = null
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}
