package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.IconButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import coil.compose.AsyncImage
import com.example.data.model.AppCatalog
import com.example.data.model.DocTypeOption
import com.example.data.model.LiveStream
import com.example.data.model.Order
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.data.model.SellerKyc
import com.example.data.model.UserProfile
import com.example.data.security.SecurityUtils
import com.example.data.storage.LocalAppStore
import com.example.ui.components.InteractiveMoroccoMapPicker
import com.example.ui.components.ProductImageView
import com.example.ui.components.RealSelfieCaptureDialog
import com.example.ui.components.TikTokPrimaryButton
import com.example.ui.components.TikTokSecondaryButton
import com.example.ui.components.tikTokFilterChipColors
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GoLiveBottomSheet(
    userProfile: UserProfile?,
    userLocation: Pair<Double, Double>?,
    fallbackName: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onLaunch: (
        sellerName: String,
        title: String,
        category: String,
        coverKey: String,
        city: String,
        country: String,
        whatsapp: String,
        deliveryInCity: Boolean,
        deliveryFee: Double,
        currency: String,
        latitude: Double,
        longitude: Double,
    ) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var sellerName by remember { mutableStateOf(userProfile?.displayName?.ifBlank { fallbackName } ?: fallbackName) }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(AppCatalog.categories.first()) }
    var coverKey by remember { mutableStateOf("fashion") }
    var city by remember { mutableStateOf(userProfile?.city ?: "الدار البيضاء") }
    var country by remember { mutableStateOf(userProfile?.country ?: "المغرب") }
    var whatsapp by remember { mutableStateOf(userProfile?.whatsappNumber ?: "") }
    var deliveryInCity by remember { mutableStateOf(userProfile?.deliveryInCity ?: true) }
    var feeText by remember { mutableStateOf((userProfile?.deliveryFeeMad ?: 20.0).toInt().toString()) }
    val currency = userProfile?.preferredCurrency ?: "MAD"
    val broadcastLat = userLocation?.first ?: userProfile?.latitude ?: 33.5731
    val broadcastLng = userLocation?.second ?: userProfile?.longitude ?: -7.5898

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = TikTokSurfaceWhite) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("إطلاق بث مباشر جديد", style = MaterialTheme.typography.headlineSmall, color = TikTokInk, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = sellerName,
                    onValueChange = { if (it.length <= 60) sellerName = it },
                    label = { Text("اسم المتجر / البائع") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = tikTokTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 100) title = it },
                    label = { Text("عنوان البث المباشر") },
                    placeholder = { Text("مثال: عرض مباشر لأحدث الموديلات بتخفيض") },
                    singleLine = false,
                    maxLines = 2,
                    shape = RoundedCornerShape(10.dp),
                    colors = tikTokTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("go_live_title_input"),
                )
                Text("نوع المنتجات", style = MaterialTheme.typography.titleSmall, color = TikTokInk, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppCatalog.categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) },
                            colors = tikTokFilterChipColors(),
                            border = null,
                        )
                    }
                }
                Text("خلفية الاستوديو", style = MaterialTheme.typography.titleSmall, color = TikTokInk, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppCatalog.coverKeys.forEach { (key, label) ->
                        FilterChip(
                            selected = coverKey == key,
                            onClick = { coverKey = key },
                            label = { Text(label) },
                            colors = tikTokFilterChipColors(),
                            border = null,
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = { if (it.length <= 60) city = it },
                        label = { Text("المدينة") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = tikTokTextFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = country,
                        onValueChange = { if (it.length <= 60) country = it },
                        label = { Text("الدولة") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = tikTokTextFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = whatsapp,
                    onValueChange = { if (it.length <= 24) whatsapp = it },
                    label = { Text("رقم واتساب / الهاتف الدولي للزبناء") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = tikTokTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("إتاحة التوصيل داخل المدينة", style = MaterialTheme.typography.bodyMedium, color = TikTokInk)
                    Switch(
                        checked = deliveryInCity,
                        onCheckedChange = { deliveryInCity = it },
                        colors = androidx.compose.material3.SwitchDefaults.colors(
                            checkedThumbColor = androidx.compose.ui.graphics.Color.White,
                            checkedTrackColor = TikTokPink,
                        ),
                    )
                }
                if (deliveryInCity) {
                    OutlinedTextField(
                        value = feeText,
                        onValueChange = { feeText = it.filter { ch -> ch.isDigit() }.take(5) },
                        label = { Text("رسوم التوصيل ($currency)") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = tikTokTextFieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Surface(
                    color = TikTokInputBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = EmeraldVerified, modifier = Modifier.size(18.dp))
                        Text(
                            text = "سيظهر بثك أولاً للمشاهدين القريبين من $city (${String.format("%.2f", broadcastLat)}, ${String.format("%.2f", broadcastLng)})",
                            style = MaterialTheme.typography.bodySmall,
                            color = TikTokInkSecondary,
                        )
                    }
                }
                TikTokPrimaryButton(
                    text = "بدء البث الآن وإضافة المنتجات",
                    icon = Icons.Filled.Podcasts,
                    enabled = title.trim().length >= 3 && sellerName.trim().length >= 2,
                    isBusy = isBusy,
                    height = 52.dp,
                    onClick = {
                        onLaunch(
                            sellerName,
                            title,
                            category,
                            coverKey,
                            city,
                            country,
                            whatsapp,
                            deliveryInCity,
                            feeText.toDoubleOrNull() ?: 20.0,
                            currency,
                            broadcastLat,
                            broadcastLng,
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "launch_live_stream_button",
                )
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SellerStudioBottomSheet(
    myStreams: List<LiveStream>,
    myProducts: List<Product> = emptyList(),
    defaultCurrency: String,
    defaultDeliveryInCity: Boolean,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onOpenGoLive: () -> Unit,
    onOpenCamera: (LiveStream) -> Unit,
    onEndStream: (String) -> Unit,
    onAddProduct: (
        streamId: String,
        name: String,
        description: String,
        category: String,
        price: Double,
        currency: String,
        stock: Long,
        colors: List<String>,
        sizes: List<String>,
        deliveryInCity: Boolean,
        imageUrl: String,
        localImagePath: String?,
    ) -> Unit,
    onUpdateProductQuick: (streamId: String, productId: String, price: Double, stock: Long) -> Unit = { _, _, _, _ -> },
    onDeleteProduct: (streamId: String, productId: String) -> Unit = { _, _ -> },
    onShareProduct: (LiveStream, Product) -> Unit = { _, _ -> },
    allCategories: List<ProductCategory> = AppCatalog.defaultProductCategories,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val liveStreams = remember(myStreams) { myStreams.filter { it.status == "LIVE" } }
    val parentCategories = remember(allCategories) { allCategories.filter { it.parent_id.isNullOrBlank() } }
    var selectedStreamId by remember(liveStreams) { mutableStateOf(liveStreams.firstOrNull()?.id ?: "") }
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var selectedParentId by remember(parentCategories) { mutableStateOf(parentCategories.firstOrNull()?.id ?: "") }
    var selectedSubId by remember { mutableStateOf<String?>(null) }
    val selectedParentCat = remember(parentCategories, selectedParentId) {
        parentCategories.firstOrNull { it.id == selectedParentId } ?: parentCategories.firstOrNull()
    }
    val childSubCategories = remember(allCategories, selectedParentCat) {
        if (selectedParentCat == null) emptyList()
        else allCategories.filter { it.parent_id == selectedParentCat.id }
    }
    val selectedSubCat = remember(childSubCategories, selectedSubId) {
        childSubCategories.firstOrNull { it.id == selectedSubId }
    }
    var priceText by remember { mutableStateOf("") }
    var stockText by remember { mutableStateOf("10") }
    var imageUrlText by remember { mutableStateOf("") }
    var pickedProductPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var deliveryInCity by remember { mutableStateOf(defaultDeliveryInCity) }
    val selectedColors = remember { mutableStateListOf("أسود", "أبيض") }
    val selectedSizes = remember { mutableStateListOf("M", "L") }

    val productPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) pickedProductPhotoUri = uri
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = TikTokSurfaceWhite) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("لوحة البائع وإضافة المنتجات", style = MaterialTheme.typography.headlineSmall, color = TikTokInk, fontWeight = FontWeight.Bold)

                if (liveStreams.isEmpty()) {
                    Surface(
                        color = TikTokInputBg,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                "أنشئ بثاً مباشراً أولاً لتثبيت منتجاتك داخله.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TikTokInkSecondary,
                            )
                            TikTokPrimaryButton(
                                text = "ابدأ بثاً مباشراً الآن",
                                onClick = onOpenGoLive,
                                height = 48.dp,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                } else {
                    Text("بثوثك النشطة", style = MaterialTheme.typography.titleSmall, color = TikTokInkMuted)
                    liveStreams.forEach { st ->
                        val active = st.id == selectedStreamId
                        Surface(
                            color = if (active) TikTokPink.copy(alpha = 0.08f) else TikTokInputBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (active) TikTokPink else TikTokDivider),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedStreamId = st.id },
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(st.title, style = MaterialTheme.typography.titleSmall, color = TikTokInk, fontWeight = FontWeight.Bold)
                                    Text(st.category, style = MaterialTheme.typography.bodySmall, color = TikTokInkMuted)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TikTokPrimaryButton(
                                        text = "كاميرتي",
                                        icon = Icons.Filled.Videocam,
                                        height = 48.dp,
                                        onClick = { onOpenCamera(st) },
                                        testTag = "studio_open_camera_${st.id}",
                                    )
                                    TikTokSecondaryButton(
                                        text = "إنهاء",
                                        icon = Icons.Filled.StopCircle,
                                        containerColor = TikTokSurfaceWhite,
                                        contentColor = TikTokPink,
                                        borderColor = TikTokPink.copy(alpha = 0.45f),
                                        height = 48.dp,
                                        onClick = { onEndStream(st.id) },
                                    )
                                }
                            }
                        }
                    }

                    Text("إضافة منتج جديد للبث المحدد", style = MaterialTheme.typography.titleMedium, color = TikTokInk, fontWeight = FontWeight.Bold)

                    // Product Photo Upload Card (Zero-permission Android Photo Picker)
                    Surface(
                        color = TikTokInputBg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (pickedProductPhotoUri != null) EmeraldVerified else TikTokDivider,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                productPhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("seller_upload_product_photo_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (pickedProductPhotoUri != null) {
                                    AsyncImage(
                                        model = pickedProductPhotoUri,
                                        contentDescription = "معاينة صورة المنتج",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.matchParentSize(),
                                    )
                                } else {
                                    Surface(
                                        color = TikTokPink.copy(alpha = 0.12f),
                                        modifier = Modifier.matchParentSize(),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.AddPhotoAlternate,
                                                contentDescription = "رفع صورة المنتج",
                                                tint = TikTokPink,
                                                modifier = Modifier.size(30.dp),
                                            )
                                        }
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = if (pickedProductPhotoUri != null) "تم اختيار صورة المنتج ✓" else "رفع صورة المنتج من هاتفك",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (pickedProductPhotoUri != null) EmeraldVerified else TikTokInk,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = if (pickedProductPhotoUri != null) "اضغط لتغيير الصورة (بدون أذونات تخزين)" else "اضغط لفتح معرض الصور وإضافة صورة واضحة للمنتج",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TikTokInkMuted,
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = imageUrlText,
                        onValueChange = { if (it.length <= 500) imageUrlText = it },
                        label = { Text("رابط صورة HTTPS (اختياري لمشاركتها على كل الهواتف)") },
                        leadingIcon = { Icon(Icons.Filled.Link, contentDescription = null, tint = TikTokInkMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = tikTokTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("seller_product_image_url_input"),
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { if (it.length <= 80) name = it },
                        label = { Text("اسم المنتج") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = tikTokTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("seller_product_name_input"),
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { if (it.length <= 400) desc = it },
                        label = { Text("وصف مختصر (اختياري)") },
                        maxLines = 2,
                        shape = RoundedCornerShape(10.dp),
                        colors = tikTokTextFieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    // Quick promo badges
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("🔥 تخفيض خاص", "🚚 توصيل مجاني", "⚡ كمية محدودة").forEach { tag ->
                            FilterChip(
                                selected = desc.contains(tag),
                                onClick = {
                                    desc = if (desc.contains(tag)) desc.replace(tag, "").trim()
                                    else listOf(desc.trim(), tag).filter { it.isNotEmpty() }.joinToString(" • ").take(400)
                                },
                                label = { Text(tag) },
                                colors = tikTokFilterChipColors(),
                                border = null,
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { priceText = it.filter { c -> c.isDigit() || c == '.' }.take(8) },
                            label = { Text("الثمن ($defaultCurrency)") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = tikTokTextFieldColors(),
                            modifier = Modifier.weight(1f).testTag("seller_product_price_input"),
                        )
                        OutlinedTextField(
                            value = stockText,
                            onValueChange = { stockText = it.filter { c -> c.isDigit() }.take(5) },
                            label = { Text("الكمية") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = tikTokTextFieldColors(),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text("التصنيف الرئيسي", style = MaterialTheme.typography.labelMedium, color = TikTokInkMuted)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        parentCategories.forEach { parent ->
                            FilterChip(
                                selected = selectedParentCat?.id == parent.id,
                                onClick = {
                                    selectedParentId = parent.id
                                    selectedSubId = null
                                },
                                label = { Text(parent.name) },
                                colors = tikTokFilterChipColors(),
                                border = null,
                            )
                        }
                    }
                    if (childSubCategories.isNotEmpty()) {
                        Text("التصنيف الفرعي (${selectedParentCat?.name.orEmpty()})", style = MaterialTheme.typography.labelMedium, color = TikTokInkMuted)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = selectedSubId == null,
                                onClick = { selectedSubId = null },
                                label = { Text("الكل / عام") },
                                colors = tikTokFilterChipColors(),
                                border = null,
                            )
                            childSubCategories.forEach { sub ->
                                FilterChip(
                                    selected = selectedSubId == sub.id,
                                    onClick = { selectedSubId = sub.id },
                                    label = { Text(sub.name) },
                                    colors = tikTokFilterChipColors(),
                                    border = null,
                                )
                            }
                        }
                    }
                    Text("الألوان المتوفرة", style = MaterialTheme.typography.labelMedium, color = TikTokInkMuted)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AppCatalog.defaultColors.forEach { c ->
                            val picked = c in selectedColors
                            FilterChip(
                                selected = picked,
                                onClick = {
                                    if (picked && selectedColors.size > 1) selectedColors.remove(c)
                                    else if (!picked && selectedColors.size < 12) selectedColors.add(c)
                                },
                                label = { Text(c) },
                                colors = tikTokFilterChipColors(),
                                border = null,
                            )
                        }
                    }
                    Text("المقاسات المتوفرة", style = MaterialTheme.typography.labelMedium, color = TikTokInkMuted)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AppCatalog.defaultSizes.forEach { s ->
                            val picked = s in selectedSizes
                            FilterChip(
                                selected = picked,
                                onClick = {
                                    if (picked && selectedSizes.size > 1) selectedSizes.remove(s)
                                    else if (!picked && selectedSizes.size < 16) selectedSizes.add(s)
                                },
                                label = { Text(s) },
                                colors = tikTokFilterChipColors(),
                                border = null,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("التوصيل داخل المدينة متاح", style = MaterialTheme.typography.bodyMedium, color = TikTokInk)
                        Switch(
                            checked = deliveryInCity,
                            onCheckedChange = { deliveryInCity = it },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                checkedThumbColor = androidx.compose.ui.graphics.Color.White,
                                checkedTrackColor = TikTokPink,
                            ),
                        )
                    }
                    TikTokPrimaryButton(
                        text = "إضافة المنتج إلى البث والمتجر",
                        enabled = selectedStreamId.isNotBlank() && name.trim().length >= 2 && (priceText.toDoubleOrNull() ?: 0.0) > 0.0,
                        isBusy = isBusy,
                        height = 50.dp,
                        onClick = {
                            val price = priceText.toDoubleOrNull() ?: 0.0
                            val stock = stockText.toLongOrNull() ?: 0L
                            val savedLocalPath = pickedProductPhotoUri?.let { LocalAppStore.savePickedProductImage(context, it) }
                            val encodedCategory = AppCatalog.encodeCategoryPath(
                                parentName = selectedParentCat?.name ?: AppCatalog.categories.first(),
                                subName = selectedSubCat?.name,
                            )
                            onAddProduct(
                                selectedStreamId,
                                name,
                                desc,
                                encodedCategory,
                                price,
                                defaultCurrency,
                                stock,
                                selectedColors.toList(),
                                selectedSizes.toList(),
                                deliveryInCity,
                                imageUrlText.trim(),
                                savedLocalPath,
                            )
                            name = ""
                            desc = ""
                            priceText = ""
                            imageUrlText = ""
                            pickedProductPhotoUri = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "seller_add_product_submit",
                    )

                    // Existing Products Manager for Selected Stream
                    val streamProducts = remember(myProducts, selectedStreamId) {
                        myProducts.filter { it.streamId == selectedStreamId }
                    }
                    if (streamProducts.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "إدارة منتجاتك الحالية (${streamProducts.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = TikTokInk,
                            fontWeight = FontWeight.Bold,
                        )
                        streamProducts.forEach { prod ->
                            val sym = AppCatalog.currencySymbol(prod.currency)
                            Surface(
                                color = TikTokInputBg,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.8.dp, TikTokDivider),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    ProductImageView(
                                        product = prod,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(10.dp)),
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(prod.name, style = MaterialTheme.typography.titleSmall, color = TikTokInk, maxLines = 1, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "${prod.price.toInt()} $sym • المخزون: ${prod.stockQuantity}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TikTokPink,
                                            fontWeight = FontWeight.Medium,
                                        )
                                    }
                                    val selectedStreamObj = liveStreams.firstOrNull { it.id == prod.streamId } ?: liveStreams.firstOrNull()
                                    if (selectedStreamObj != null) {
                                        IconButton(
                                            onClick = { onShareProduct(selectedStreamObj, prod) },
                                            modifier = Modifier.size(48.dp),
                                        ) {
                                            Icon(Icons.Filled.Share, contentDescription = "مشاركة المنتج", tint = TikTokInk)
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            if (prod.stockQuantity > 0) {
                                                onUpdateProductQuick(prod.streamId, prod.id, prod.price, prod.stockQuantity - 1)
                                            }
                                        },
                                        modifier = Modifier.size(48.dp),
                                    ) {
                                        Icon(Icons.Filled.Remove, contentDescription = "إنقاص المخزون", tint = TikTokInk)
                                    }
                                    IconButton(
                                        onClick = {
                                            onUpdateProductQuick(prod.streamId, prod.id, prod.price, prod.stockQuantity + 1)
                                        },
                                        modifier = Modifier.size(48.dp),
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = "زيادة المخزون", tint = EmeraldVerified)
                                    }
                                    IconButton(
                                        onClick = { onDeleteProduct(prod.streamId, prod.id) },
                                        modifier = Modifier.size(48.dp),
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "حذف المنتج", tint = TikTokPink)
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun KycVerificationBottomSheet(
    existingKyc: SellerKyc?,
    defaultCity: String,
    defaultCountry: String,
    defaultLat: Double,
    defaultLng: Double,
    mandatoryNotice: Boolean,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        fullName: String,
        docType: String,
        idNumber: String,
        country: String,
        city: String,
        hasPhoto: Boolean,
        hasSelfie: Boolean,
        latitude: Double,
        longitude: Double,
    ) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var fullName by remember { mutableStateOf(existingKyc?.fullName ?: "") }
    var docType by remember { mutableStateOf(existingKyc?.documentType ?: DocTypeOption.NATIONAL_ID.code) }
    var idNumber by remember { mutableStateOf("") }
    var country by remember { mutableStateOf(existingKyc?.country?.ifBlank { defaultCountry } ?: defaultCountry) }
    var city by remember { mutableStateOf(existingKyc?.city?.ifBlank { defaultCity } ?: defaultCity.ifBlank { "الدار البيضاء" }) }
    var pickedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var hasSelfieCaptured by remember { mutableStateOf(existingKyc?.hasSelfieCapture ?: false) }
    var showSelfieDialog by remember { mutableStateOf(false) }
    var pickedLat by remember { mutableStateOf(existingKyc?.latitude ?: defaultLat) }
    var pickedLng by remember { mutableStateOf(existingKyc?.longitude ?: defaultLng) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> pickedPhotoUri = uri }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = TikTokSurfaceWhite) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.Badge, contentDescription = null, tint = TikTokPink)
                    Text("التحقق الإلزامي لهوية التاجر", style = MaterialTheme.typography.headlineSmall, color = TikTokInk, fontWeight = FontWeight.Bold)
                }

                if (mandatoryNotice) {
                    Surface(
                        color = TikTokPink.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, TikTokPink.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "إلزامي قبل فتح البث: أكّد هويتك بالاسم الكامل، البطاقة الوطنية، سيلفي حقيقي بالكاميرا، وتحديد موقعك على الخريطة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TikTokInk,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                Surface(
                    color = EmeraldVerified.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = EmeraldVerified)
                        Text(
                            text = "حماية عالية: لا يُحفَظ رقم البطاقة الوطنية كنص مكشوف أبداً، بل يُحوَّل إلى تجزئة مشفرة SHA-256 داخل خزنة خاصة بحسابك فقط.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TikTokInkSecondary,
                        )
                    }
                }

                if (existingKyc != null) {
                    Surface(
                        color = TikTokInputBg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "حالة التحقق: ${AppCatalog.verificationLabel(existingKyc.verificationStatus)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = TikTokInk,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "الاسم المسجل: ${existingKyc.fullName} • الوثيقة: ${existingKyc.maskedIdSuffix}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TikTokInkMuted,
                            )
                            Text(
                                text = "سيلفي حقيقي: ${if (existingKyc.hasSelfieCapture) "مؤكَّد ✓" else "مطلوب"} • الموقع: ${existingKyc.city}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (existingKyc.hasSelfieCapture) EmeraldVerified else TikTokPink,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { if (it.length <= 100) fullName = it },
                    label = { Text("الاسم الكامل كما في البطاقة") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = tikTokTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("kyc_full_name_input"),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DocTypeOption.entries.forEach { opt ->
                        FilterChip(
                            selected = docType == opt.code,
                            onClick = { docType = opt.code },
                            label = { Text(opt.labelAr) },
                            colors = tikTokFilterChipColors(),
                            border = null,
                        )
                    }
                }
                OutlinedTextField(
                    value = idNumber,
                    onValueChange = { if (it.length <= 30) idNumber = it },
                    label = { Text("رقم البطاقة الوطنية أو جواز السفر") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = tikTokTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("kyc_id_number_input"),
                )

                // Step 1: ID photo picker (zero-permission Android Photo Picker)
                TikTokSecondaryButton(
                    text = if (pickedPhotoUri != null) "صورة البطاقة الوطنية مرفقة ✓" else "1) إرفاق صورة البطاقة الوطنية",
                    icon = if (pickedPhotoUri != null) Icons.Filled.CheckCircle else Icons.Filled.AddPhotoAlternate,
                    containerColor = if (pickedPhotoUri != null) EmeraldVerified.copy(alpha = 0.12f) else TikTokInputBg,
                    contentColor = if (pickedPhotoUri != null) EmeraldVerified else TikTokInk,
                    borderColor = if (pickedPhotoUri != null) EmeraldVerified else TikTokDivider,
                    height = 50.dp,
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "kyc_pick_photo_button",
                )

                // Step 2: Mandatory real front-camera Selfie capture
                TikTokSecondaryButton(
                    text = if (hasSelfieCaptured) "تم التقاط السيلفي الحقيقي ✓" else "2) التقاط سيلفي حقيقي بالكاميرا (إلزامي)",
                    icon = if (hasSelfieCaptured) Icons.Filled.CheckCircle else Icons.Filled.CameraAlt,
                    containerColor = if (hasSelfieCaptured) EmeraldVerified.copy(alpha = 0.12f) else TikTokPink.copy(alpha = 0.08f),
                    contentColor = if (hasSelfieCaptured) EmeraldVerified else TikTokPink,
                    borderColor = if (hasSelfieCaptured) EmeraldVerified else TikTokPink.copy(alpha = 0.45f),
                    height = 50.dp,
                    onClick = { showSelfieDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "kyc_capture_selfie_button",
                )

                // Step 3: Interactive Morocco map location pin
                InteractiveMoroccoMapPicker(
                    selectedLat = pickedLat,
                    selectedLng = pickedLng,
                    selectedCity = city,
                    onLocationPicked = { lat, lng, pickedCity ->
                        pickedLat = lat
                        pickedLng = lng
                        city = pickedCity
                    },
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = country,
                        onValueChange = { if (it.length <= 60) country = it },
                        label = { Text("الدولة") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = tikTokTextFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = city,
                        onValueChange = { if (it.length <= 60) city = it },
                        label = { Text("المدينة") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = tikTokTextFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                }

                val canSubmit = !isBusy &&
                    existingKyc?.verificationStatus != "VERIFIED" &&
                    fullName.trim().length >= 4 &&
                    idNumber.trim().length >= 4 &&
                    hasSelfieCaptured

                TikTokPrimaryButton(
                    text = if (hasSelfieCaptured) "تأكيد الهوية والسيلفي والموقع" else "التقط السيلفي الحقيقي أولاً للمتابعة",
                    enabled = canSubmit,
                    isBusy = isBusy,
                    height = 52.dp,
                    onClick = {
                        onSubmit(
                            fullName,
                            docType,
                            idNumber,
                            country,
                            city,
                            pickedPhotoUri != null,
                            hasSelfieCaptured,
                            pickedLat,
                            pickedLng,
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "kyc_submit_button",
                )
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    if (showSelfieDialog) {
        RealSelfieCaptureDialog(
            onDismiss = { showSelfieDialog = false },
            onSelfieConfirmed = {
                hasSelfieCaptured = true
                showSelfieDialog = false
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OrdersBottomSheet(
    buyerOrders: List<Order>,
    sellerOrders: List<Order>,
    onUpdateStatus: (orderId: String, newStatus: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var tabIndex by remember { mutableIntStateOf(0) }
    var statusFilter by remember { mutableStateOf("ALL") }
    val rawOrders = if (tabIndex == 0) buyerOrders else sellerOrders
    val shownOrders = remember(rawOrders, statusFilter) {
        if (statusFilter == "ALL") rawOrders else rawOrders.filter { it.status == statusFilter }
    }
    val totalSellerRevenue = remember(sellerOrders) {
        sellerOrders.filter { it.status != "CANCELLED" }.sumOf { it.totalPrice }.toInt()
    }
    val pendingSellerCount = remember(sellerOrders) {
        sellerOrders.count { it.status == "PENDING" }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = TikTokSurfaceWhite) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("إدارة الطلبات والمبيعات", style = MaterialTheme.typography.headlineSmall, color = TikTokInk, fontWeight = FontWeight.Bold)
                    if (rawOrders.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                val report = buildString {
                                    appendLine("ملخص طلبات MissLive التجارة مباشرة")
                                    appendLine("عدد الطلبات المعروضة: ${shownOrders.size}")
                                    if (tabIndex == 1) appendLine("إجمالي المبيعات (غير الملغاة): $totalSellerRevenue")
                                    shownOrders.take(15).forEachIndexed { idx, ord ->
                                        appendLine("${idx + 1}. ${ord.productName} (${ord.quantity}x) — ${AppCatalog.orderStatusLabel(ord.status)} — ${ord.buyerCity}")
                                    }
                                }
                                shareCleanText(context, "تقرير طلبات MissLive", report)
                            },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = "مشاركة ملخص الطلبات", tint = TikTokInk)
                        }
                    }
                }

                PrimaryTabRow(
                    selectedTabIndex = tabIndex,
                    containerColor = TikTokInputBg,
                    contentColor = TikTokInk,
                ) {
                    Tab(
                        selected = tabIndex == 0,
                        onClick = { tabIndex = 0; statusFilter = "ALL" },
                        selectedContentColor = TikTokPink,
                        unselectedContentColor = TikTokInkMuted,
                        text = { Text("مشترياتي (${buyerOrders.size})", fontWeight = FontWeight.Bold) },
                    )
                    Tab(
                        selected = tabIndex == 1,
                        onClick = { tabIndex = 1; statusFilter = "ALL" },
                        selectedContentColor = TikTokPink,
                        unselectedContentColor = TikTokInkMuted,
                        text = { Text("طلبات متجري (${sellerOrders.size})", fontWeight = FontWeight.Bold) },
                    )
                }

                // Revenue & Quick Stats Card on Seller tab
                if (tabIndex == 1) {
                    Surface(
                        color = TikTokInputBg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = EmeraldVerified)
                                Column {
                                    Text("إجمالي المبيعات", style = MaterialTheme.typography.labelSmall, color = TikTokInkMuted)
                                    Text("$totalSellerRevenue د.م", style = MaterialTheme.typography.titleMedium, color = EmeraldVerified, fontWeight = FontWeight.Bold)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("بانتظار التأكيد", style = MaterialTheme.typography.labelSmall, color = TikTokInkMuted)
                                Text("$pendingSellerCount", style = MaterialTheme.typography.titleMedium, color = TikTokPink, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Status Filter Chips
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ALL" to "الكل", "PENDING" to "انتظار", "CONFIRMED" to "مؤكد", "SHIPPED" to "مشحون", "COMPLETED" to "مكتمل").forEach { (code, label) ->
                        FilterChip(
                            selected = statusFilter == code,
                            onClick = { statusFilter = code },
                            label = { Text(label) },
                            colors = tikTokFilterChipColors(),
                            border = null,
                        )
                    }
                }

                if (shownOrders.isEmpty()) {
                    Surface(
                        color = TikTokInputBg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (tabIndex == 0) "لا توجد مشتريات في هذا التصنيف." else "لا توجد طلبات واردة في هذا التصنيف.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TikTokInkSecondary,
                            modifier = Modifier.padding(20.dp),
                        )
                    }
                } else {
                    shownOrders.forEach { ord ->
                        val sym = AppCatalog.currencySymbol(ord.currency)
                        Surface(
                            color = TikTokInputBg,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.8.dp, TikTokDivider),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(ord.productName, style = MaterialTheme.typography.titleSmall, color = TikTokInk, fontWeight = FontWeight.Bold)
                                    Text(
                                        AppCatalog.orderStatusLabel(ord.status),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TikTokPink,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Text(
                                    "اللون: ${ord.selectedColor} • المقاس: ${ord.selectedSize} • الكمية: ${ord.quantity}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TikTokInkSecondary,
                                )
                                Text(
                                    "${AppCatalog.paymentLabel(ord.paymentMethod)} • ${AppCatalog.deliveryLabel(ord.deliveryMode)} • ${ord.totalPrice.toInt()} $sym",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldVerified,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    "${ord.buyerCity} — ${ord.buyerAddress} (${ord.buyerPhone})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TikTokInkMuted,
                                )

                                if (tabIndex == 1) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (ord.status == "PENDING") {
                                            TikTokPrimaryButton(
                                                text = "تأكيد",
                                                containerColor = EmeraldVerified,
                                                height = 48.dp,
                                                onClick = { onUpdateStatus(ord.id, "CONFIRMED") },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                        if (ord.status == "CONFIRMED") {
                                            TikTokPrimaryButton(
                                                text = "شحن",
                                                height = 48.dp,
                                                onClick = { onUpdateStatus(ord.id, "SHIPPED") },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                        if (ord.status == "SHIPPED") {
                                            TikTokPrimaryButton(
                                                text = "مكتمل",
                                                containerColor = EmeraldVerified,
                                                height = 48.dp,
                                                onClick = { onUpdateStatus(ord.id, "COMPLETED") },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                SecurityUtils.openWhatsApp(
                                                    context,
                                                    ord.buyerPhone,
                                                    "مرحباً، بخصوص طلبك على MissLive: ${ord.productName} (${ord.quantity}x) — الحالة: ${AppCatalog.orderStatusLabel(ord.status)}",
                                                )
                                            },
                                            border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.6f)),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = WhatsAppGreen.copy(alpha = 0.10f),
                                                contentColor = WhatsAppGreen,
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.height(48.dp),
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "مراسلة المشتري", tint = WhatsAppGreen, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                } else if (tabIndex == 0 && ord.status == "PENDING") {
                                    TikTokSecondaryButton(
                                        text = "إلغاء الطلب",
                                        containerColor = TikTokSurfaceWhite,
                                        contentColor = TikTokPink,
                                        borderColor = TikTokPink.copy(alpha = 0.45f),
                                        height = 48.dp,
                                        onClick = { onUpdateStatus(ord.id, "CANCELLED") },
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
