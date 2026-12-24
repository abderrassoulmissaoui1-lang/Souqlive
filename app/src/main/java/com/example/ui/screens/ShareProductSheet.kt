package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppCatalog
import com.example.data.model.Friend
import com.example.data.model.LiveStream
import com.example.data.model.Product
import com.example.ui.components.ProductImageView
import com.example.ui.components.TikTokPrimaryButton
import com.example.ui.components.TikTokSecondaryButton
import com.example.ui.components.tikTokTextFieldColors
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.TikTokDivider
import com.example.ui.theme.TikTokInk
import com.example.ui.theme.TikTokInkMuted
import com.example.ui.theme.TikTokInkSecondary
import com.example.ui.theme.TikTokInputBg
import com.example.ui.theme.TikTokPink
import com.example.ui.theme.TikTokSurfaceWhite
import com.example.ui.theme.WhatsAppGreen

fun buildProductShareMessage(stream: LiveStream, product: Product): String = buildString {
    val sym = AppCatalog.currencySymbol(product.currency)
    appendLine("شاهد هذا المنتج على MissLive التجارة مباشرة")
    appendLine("المنتج: ${product.name}")
    appendLine("الثمن: ${product.price.toInt()} $sym")
    appendLine("المتجر: ${stream.sellerName} (${stream.sellerCity})")
    if (stream.status == "LIVE") {
        appendLine("البائع مباشر الآن على التطبيق!")
    }
    if (product.description.isNotBlank()) {
        appendLine(product.description.take(120))
    }
}

private fun shareTextToSocialApp(
    context: Context,
    appLabel: String,
    title: String,
    message: String,
    candidatePackages: List<String>,
    onNotify: (String) -> Unit,
) {
    // Copy to clipboard as a reliable helper (especially useful for Instagram/TikTok captions)
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("MissLive", message))

    for (pkg in candidatePackages) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, message)
            setPackage(pkg)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launched = runCatching {
            context.startActivity(intent)
        }.isSuccess
        if (launched) {
            onNotify("تم فتح $appLabel لمشاركة المنتج (ونُسخ الوصف احتياطياً)!")
            return
        }
    }

    // Graceful fallback to Android system chooser if app isn't installed
    shareCleanText(context, title, message)
    onNotify("تطبيق $appLabel غير مثبت — فُتحت قائمة المشاركة العامة ونُسخ الوصف.")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareProductBottomSheet(
    stream: LiveStream,
    product: Product,
    friends: List<Friend>,
    isSignedIn: Boolean,
    onDismiss: () -> Unit,
    onSendToFriends: (selectedFriends: List<Friend>, message: String) -> Unit,
    onNotify: (String) -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val shareMessage = remember(stream, product) { buildProductShareMessage(stream, product) }
    val symbol = AppCatalog.currencySymbol(product.currency)

    val selectedFriendIds = remember { mutableStateListOf<String>() }
    var friendSearch by remember { mutableStateOf("") }

    val filteredFriends = remember(friends, friendSearch) {
        val q = friendSearch.trim().lowercase()
        if (q.isEmpty()) friends
        else friends.filter {
            it.friendName.lowercase().contains(q) || it.friendCity.lowercase().contains(q)
        }
    }
    val allSelected = friends.isNotEmpty() && selectedFriendIds.size == friends.size

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TikTokSurfaceWhite,
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 20.dp)
                    .testTag("share_product_bottom_sheet"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Sheet Title
                Text(
                    text = "مشاركة المنتج",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TikTokInk,
                    fontWeight = FontWeight.Bold,
                )

                // Compact Product Preview Card
                Surface(
                    color = TikTokInputBg,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ProductImageView(
                            product = product,
                            fallbackCoverKey = stream.coverKey,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = product.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = TikTokInk,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${product.price.toInt()} $symbol • ${stream.sellerName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TikTokPink,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                            )
                        }
                        if (stream.status == "LIVE") {
                            Surface(
                                color = TikTokPink,
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = "مباشر",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }
                }

                // 1) Social Media Platforms Row: WhatsApp, Facebook, Instagram, TikTok
                Text(
                    text = "مشاركة عبر مواقع التواصل الاجتماعي",
                    style = MaterialTheme.typography.titleSmall,
                    color = TikTokInk,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SocialShareTile(
                        label = "واتساب",
                        icon = Icons.AutoMirrored.Filled.Chat,
                        accentBrush = Brush.linearGradient(listOf(Color(0xFF25D366), Color(0xFF128C7E))),
                        modifier = Modifier.weight(1f).testTag("share_social_whatsapp"),
                        onClick = {
                            shareTextToSocialApp(
                                context = context,
                                appLabel = "واتساب",
                                title = product.name,
                                message = shareMessage,
                                candidatePackages = listOf("com.whatsapp", "com.whatsapp.w4b"),
                                onNotify = onNotify,
                            )
                            onDismiss()
                        },
                    )
                    SocialShareTile(
                        label = "فيسبوك",
                        icon = Icons.Filled.Public,
                        accentBrush = Brush.linearGradient(listOf(Color(0xFF1877F2), Color(0xFF0D47A1))),
                        modifier = Modifier.weight(1f).testTag("share_social_facebook"),
                        onClick = {
                            shareTextToSocialApp(
                                context = context,
                                appLabel = "فيسبوك",
                                title = product.name,
                                message = shareMessage,
                                candidatePackages = listOf("com.facebook.katana", "com.facebook.lite"),
                                onNotify = onNotify,
                            )
                            onDismiss()
                        },
                    )
                    SocialShareTile(
                        label = "إنستغرام",
                        icon = Icons.Filled.CameraAlt,
                        accentBrush = Brush.linearGradient(listOf(Color(0xFFF58529), Color(0xFFDD2A7B), Color(0xFF8134AF))),
                        modifier = Modifier.weight(1f).testTag("share_social_instagram"),
                        onClick = {
                            shareTextToSocialApp(
                                context = context,
                                appLabel = "إنستغرام",
                                title = product.name,
                                message = shareMessage,
                                candidatePackages = listOf("com.instagram.android"),
                                onNotify = onNotify,
                            )
                            onDismiss()
                        },
                    )
                    SocialShareTile(
                        label = "تيك توك",
                        icon = Icons.Filled.MusicNote,
                        accentBrush = Brush.linearGradient(listOf(Color(0xFF00F2EA), Color(0xFF111118), Color(0xFFFF0050))),
                        modifier = Modifier.weight(1f).testTag("share_social_tiktok"),
                        onClick = {
                            shareTextToSocialApp(
                                context = context,
                                appLabel = "تيك توك",
                                title = product.name,
                                message = shareMessage,
                                candidatePackages = listOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill"),
                                onNotify = onNotify,
                            )
                            onDismiss()
                        },
                    )
                }

                // Quick Copy / System Share utility row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TikTokSecondaryButton(
                        text = "نسخ التفاصيل",
                        icon = Icons.Filled.ContentCopy,
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            clipboard?.setPrimaryClip(ClipData.newPlainText("MissLive", shareMessage))
                            onNotify("تم نسخ تفاصيل المنتج بنجاح!")
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "share_product_copy_btn",
                    )
                    TikTokSecondaryButton(
                        text = "تطبيقات أخرى",
                        icon = Icons.Filled.Share,
                        onClick = {
                            shareCleanText(context, product.name, shareMessage)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "share_product_more_btn",
                    )
                }

                HorizontalDivider(color = TikTokDivider)

                // 2) Multi-select App Friends Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Filled.Group, contentDescription = null, tint = TikTokPink, modifier = Modifier.size(20.dp))
                        Text(
                            text = "أصدقاؤك على التطبيق (${friends.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = TikTokInk,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    if (friends.isNotEmpty()) {
                        TextButton(
                            onClick = {
                                if (allSelected) {
                                    selectedFriendIds.clear()
                                } else {
                                    selectedFriendIds.clear()
                                    selectedFriendIds.addAll(friends.map { it.friendId })
                                }
                            },
                            modifier = Modifier.height(48.dp).testTag("share_friends_select_all_btn"),
                        ) {
                            Text(
                                text = if (allSelected) "إلغاء الكل" else "تحديد الكل",
                                color = TikTokPink,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                if (!isSignedIn) {
                    Surface(
                        color = TikTokInputBg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "سجّل الدخول بحساب Google لتظهر قائمة أصدقائك وتشارك المنتج معهم مباشرة داخل التطبيق.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TikTokInkSecondary,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                } else if (friends.isEmpty()) {
                    Surface(
                        color = TikTokInputBg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "قائمة أصدقائك فارغة بعد — اضغط «أضف صديق» بجانب أي بائع أو بث لتشاركه المنتجات هنا.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TikTokInkSecondary,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                } else {
                    if (friends.size > 4) {
                        OutlinedTextField(
                            value = friendSearch,
                            onValueChange = { friendSearch = it },
                            placeholder = { Text("ابحث في أصدقائك...") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TikTokInkMuted) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = tikTokTextFieldColors(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp)
                            .testTag("share_friends_multi_list"),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(filteredFriends, key = { it.friendId }) { friend ->
                            val isSelected = friend.friendId in selectedFriendIds
                            Surface(
                                color = if (isSelected) TikTokPink.copy(alpha = 0.08f) else TikTokInputBg,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    width = if (isSelected) 1.4.dp else 0.8.dp,
                                    color = if (isSelected) TikTokPink else TikTokDivider,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (isSelected) selectedFriendIds.remove(friend.friendId)
                                        else selectedFriendIds.add(friend.friendId)
                                    }
                                    .testTag("share_friend_row_${friend.friendId}"),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) TikTokPink
                                                    else Color.White
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = friend.friendName.firstOrNull()?.toString() ?: "م",
                                                color = if (isSelected) Color.White else TikTokInk,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = friend.friendName,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = TikTokInk,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            if (friend.friendCity.isNotBlank()) {
                                                Text(
                                                    text = friend.friendCity,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TikTokInkMuted,
                                                )
                                            }
                                        }
                                    }
                                    Icon(
                                        imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                        contentDescription = if (isSelected) "محدد" else "غير محدد",
                                        tint = if (isSelected) TikTokPink else TikTokInkMuted,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                        }
                    }

                    TikTokPrimaryButton(
                        text = if (selectedFriendIds.isEmpty()) "اختر صديقاً أو أكثر للإرسال"
                        else "إرسال المنتج إلى (${selectedFriendIds.size}) من الأصدقاء",
                        icon = Icons.AutoMirrored.Filled.Send,
                        enabled = selectedFriendIds.isNotEmpty(),
                        height = 50.dp,
                        onClick = {
                            val chosen = friends.filter { it.friendId in selectedFriendIds }
                            onSendToFriends(chosen, shareMessage)
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "share_send_to_selected_friends_btn",
                    )
                }
            }
        }
    }
}

@Composable
private fun SocialShareTile(
    label: String,
    icon: ImageVector,
    accentBrush: Brush,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(TikTokInputBg)
            .border(0.8.dp, TikTokDivider, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(accentBrush),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = TikTokInk,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}
