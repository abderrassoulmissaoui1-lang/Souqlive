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
import androidx.compose.material.icons.filled.Chat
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
import com.example.ui.components.VerifiedSellerBadge
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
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
    appendLine("شاهد هذا البث المباشر على سوق لايف المغرب")
    appendLine("المتجر: ${stream.sellerName}")
    appendLine("العنوان: ${stream.title}")
    appendLine("المدينة: ${stream.sellerCity} • الفئة: ${stream.category}")
    if (stream.deliveryInCity) {
        appendLine("التوصيل داخل المدينة متاح")
    }
}

fun buildCleanClipShareMessage(broadcast: SavedBroadcast, clipSummary: String? = null): String = buildString {
    appendLine("مقطع من بث مباشر على سوق لايف المغرب")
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
        containerColor = ObsidianSurface.copy(alpha = 0.94f),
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
                    Text("مشاركة البث مع المتابعين", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                }

                GlassCard(accent = GoldAccent, contentPadding = 14.dp) {
                    Text(cleanMessage.trim(), style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                }

                Button(
                    onClick = {
                        shareCleanText(context, "بث مباشر — ${stream.sellerName}", cleanMessage)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("share_stream_system_button"),
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("مشاركة نظيفة مع متابعيك", style = MaterialTheme.typography.labelLarge)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            val ok = SecurityUtils.openWhatsApp(context, stream.whatsappNumber.ifBlank { "212" }, cleanMessage)
                            if (!ok) shareCleanText(context, stream.sellerName, cleanMessage)
                            onDismiss()
                        },
                        border = BorderStroke(1.dp, WhatsAppGreen),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("share_stream_whatsapp_button"),
                    ) {
                        Icon(Icons.Filled.Chat, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("واتساب", color = WhatsAppGreen)
                    }
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            clipboard?.setPrimaryClip(ClipData.newPlainText("SouqLive", cleanMessage))
                            onNotify("تم نسخ رسالة البث النظيفة!")
                            onDismiss()
                        },
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("share_stream_copy_button"),
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("نسخ", color = GoldAccent)
                    }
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
        containerColor = ObsidianSurface.copy(alpha = 0.94f),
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
                        Text("تقييمات البائع", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(stream.sellerName, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            if (stream.sellerVerified) VerifiedSellerBadge()
                        }
                    }
                    Surface(
                        color = GoldAccent.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(14.dp),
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
                                color = GoldAccent,
                            )
                        }
                    }
                }

                GlassCard(accent = GoldAccent, contentPadding = 14.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        InteractiveStarRating(rating = newRating, onRatingChanged = { newRating = it })
                        OutlinedTextField(
                            value = newComment,
                            onValueChange = { if (it.length <= 300) newComment = it },
                            label = { Text("اكتب تقييمك للبائع") },
                            maxLines = 2,
                            modifier = Modifier.fillMaxWidth().testTag("ratings_sheet_comment_input"),
                        )
                        Button(
                            onClick = {
                                onSubmitReview(newRating.toLong(), newComment)
                                newComment = ""
                            },
                            enabled = !isBusy && newComment.trim().length >= 2,
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = ObsidianBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("ratings_sheet_submit_button"),
                        ) {
                            Text("إرسال التقييم", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                reviews.forEach { rev ->
                    GlassCard(contentPadding = 12.dp, shape = RoundedCornerShape(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(rev.reviewerName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                repeat(rev.rating.toInt().coerceIn(1, 5)) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(rev.comment, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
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
        containerColor = ObsidianSurface.copy(alpha = 0.94f),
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
                    Icon(Icons.Filled.Movie, contentDescription = null, tint = GoldAccent)
                    Text("بثوثي المحفوظة والمقاطع", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                }
                Text(
                    text = "احتفظ ببثك المباشر في حسابك لقص مقاطع مميزة ومشاركتها مع متابعيك في أي وقت.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )

                if (savedBroadcasts.isEmpty()) {
                    GlassCard(contentPadding = 20.dp) {
                        Text(
                            text = "لا توجد بثوث محفوظة بعد. أثناء البث المباشر اضغط زر «حفظ البث» داخل شاشة الكاميرا ليُحفَظ هنا.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                    }
                } else {
                    savedBroadcasts.forEach { rec ->
                        GlassCard(accent = EmeraldVerified, contentPadding = 14.dp) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(rec.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "${rec.category} • ${rec.sellerCity} • ${rec.durationSeconds / 60}د ${rec.durationSeconds % 60}ث",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                        )
                                    }
                                    IconButton(onClick = { onDeleteBroadcast(rec.id) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف البث المحفوظ", tint = DangerRed)
                                    }
                                }

                                if (rec.clipSummaries.isNotEmpty()) {
                                    rec.clipSummaries.forEach { clip ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color.White.copy(alpha = 0.06f), RoundedCornerShape(10.dp))
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text("✂️ $clip", style = MaterialTheme.typography.bodySmall, color = GoldAccent, modifier = Modifier.weight(1f))
                                            IconButton(
                                                onClick = {
                                                    shareCleanText(
                                                        context,
                                                        "مقطع من بث ${rec.sellerName}",
                                                        buildCleanClipShareMessage(rec, clip),
                                                    )
                                                },
                                            ) {
                                                Icon(Icons.Filled.Share, contentDescription = "مشاركة المقطع", tint = EmeraldVerified, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = {
                                            activeClipTargetId = if (activeClipTargetId == rec.id) null else rec.id
                                        },
                                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.7f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(48.dp),
                                    ) {
                                        Icon(Icons.Filled.ContentCut, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("أخذ مقطع", color = GoldAccent, style = MaterialTheme.typography.labelMedium)
                                    }
                                    Button(
                                        onClick = {
                                            shareCleanText(context, rec.title, buildCleanClipShareMessage(rec))
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(48.dp),
                                    ) {
                                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("مشاركة", style = MaterialTheme.typography.labelMedium)
                                    }
                                }

                                if (activeClipTargetId == rec.id) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = clipTitle,
                                            onValueChange = { if (it.length <= 45) clipTitle = it },
                                            label = { Text("عنوان المقطع") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedTextField(
                                                value = clipStartSec,
                                                onValueChange = { if (it.length <= 8) clipStartSec = it },
                                                label = { Text("من") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f),
                                            )
                                            OutlinedTextField(
                                                value = clipEndSec,
                                                onValueChange = { if (it.length <= 8) clipEndSec = it },
                                                label = { Text("إلى") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                        Button(
                                            onClick = {
                                                val label = clipTitle.trim().ifBlank { "مقطع مميز" }
                                                onAddClip(rec, label, "$clipStartSec - $clipEndSec")
                                                clipTitle = ""
                                                activeClipTargetId = null
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified, contentColor = ObsidianBg),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth().height(48.dp),
                                        ) {
                                            Text("حفظ المقطع ومشاركته لاحقاً")
                                        }
                                    }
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
