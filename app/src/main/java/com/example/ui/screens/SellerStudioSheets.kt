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
import androidx.compose.material3.TabRow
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
import com.example.data.model.AppCatalog
import com.example.data.model.DocTypeOption
import com.example.data.model.LiveStream
import com.example.data.model.Order
import com.example.data.model.SellerKyc
import com.example.data.model.UserProfile
import com.example.ui.components.InteractiveMoroccoMapPicker
import com.example.ui.components.RealSelfieCaptureDialog
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianStroke
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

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

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = ObsidianSurface) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("إطلاق بث مباشر جديد", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                OutlinedTextField(
                    value = sellerName,
                    onValueChange = { if (it.length <= 60) sellerName = it },
                    label = { Text("اسم المتجر / البائع") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 100) title = it },
                    label = { Text("عنوان البث المباشر") },
                    placeholder = { Text("مثال: عرض مباشر لأحدث الموديلات بتخفيض") },
                    singleLine = false,
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("go_live_title_input"),
                )
                Text("نوع المنتجات", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppCatalog.categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) },
                        )
                    }
                }
                Text("خلفية الاستوديو", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppCatalog.coverKeys.forEach { (key, label) ->
                        FilterChip(
                            selected = coverKey == key,
                            onClick = { coverKey = key },
                            label = { Text(label) },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = { if (it.length <= 60) city = it },
                        label = { Text("المدينة") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = country,
                        onValueChange = { if (it.length <= 60) country = it },
                        label = { Text("الدولة") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = whatsapp,
                    onValueChange = { if (it.length <= 24) whatsapp = it },
                    label = { Text("رقم واتساب / الهاتف الدولي للزبناء") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("إتاحة التوصيل داخل المدينة", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Switch(checked = deliveryInCity, onCheckedChange = { deliveryInCity = it })
                }
                if (deliveryInCity) {
                    OutlinedTextField(
                        value = feeText,
                        onValueChange = { feeText = it.filter { ch -> ch.isDigit() }.take(5) },
                        label = { Text("رسوم التوصيل ($currency)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Surface(
                    color = EmeraldVerified.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EmeraldVerified.copy(alpha = 0.35f)),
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
                            color = TextPrimary,
                        )
                    }
                }
                Button(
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
                    enabled = !isBusy && title.trim().length >= 3 && sellerName.trim().length >= 2,
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("launch_live_stream_button"),
                ) {
                    Icon(Icons.Filled.Podcasts, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("بدء البث الآن وإضافة المنتجات", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SellerStudioBottomSheet(
    myStreams: List<LiveStream>,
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
    ) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val liveStreams = remember(myStreams) { myStreams.filter { it.status == "LIVE" } }
    var selectedStreamId by remember(liveStreams) { mutableStateOf(liveStreams.firstOrNull()?.id ?: "") }
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(AppCatalog.categories.first()) }
    var priceText by remember { mutableStateOf("") }
    var stockText by remember { mutableStateOf("10") }
    var deliveryInCity by remember { mutableStateOf(defaultDeliveryInCity) }
    val selectedColors = remember { mutableStateListOf("أسود", "أبيض") }
    val selectedSizes = remember { mutableStateListOf("M", "L") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = ObsidianSurface) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("لوحة البائع وإضافة المنتجات", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)

                if (liveStreams.isEmpty()) {
                    Surface(
                        color = ObsidianCard,
                        shape = RoundedCornerShape(16.dp),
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
                                color = TextSecondary,
                            )
                            Button(
                                onClick = onOpenGoLive,
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                            ) {
                                Text("ابدأ بثاً مباشراً الآن")
                            }
                        }
                    }
                } else {
                    Text("بثوثك النشطة", style = MaterialTheme.typography.titleSmall, color = TextSecondary)
                    liveStreams.forEach { st ->
                        val active = st.id == selectedStreamId
                        Surface(
                            color = if (active) CoralPrimary.copy(alpha = 0.16f) else ObsidianCard,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (active) CoralPrimary else ObsidianStroke),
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
                                    Text(st.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(st.category, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Button(
                                        onClick = { onOpenCamera(st) },
                                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                        modifier = Modifier.height(48.dp).testTag("studio_open_camera_${st.id}"),
                                    ) {
                                        Icon(Icons.Filled.Videocam, contentDescription = "فتح الكاميرا", modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("كاميرتي")
                                    }
                                    OutlinedButton(
                                        onClick = { onEndStream(st.id) },
                                        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                                        modifier = Modifier.height(48.dp),
                                    ) {
                                        Icon(Icons.Filled.StopCircle, contentDescription = "إنهاء البث", modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("إنهاء")
                                    }
                                }
                            }
                        }
                    }

                    Text("إضافة منتج جديد للبث المحدد", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                    OutlinedTextField(
                        value = name,
                        onValueChange = { if (it.length <= 80) name = it },
                        label = { Text("اسم المنتج") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("seller_product_name_input"),
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { if (it.length <= 400) desc = it },
                        label = { Text("وصف مختصر (اختياري)") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { priceText = it.filter { c -> c.isDigit() || c == '.' }.take(8) },
                            label = { Text("الثمن ($defaultCurrency)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("seller_product_price_input"),
                        )
                        OutlinedTextField(
                            value = stockText,
                            onValueChange = { stockText = it.filter { c -> c.isDigit() }.take(5) },
                            label = { Text("الكمية") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text("نوع المنتج", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AppCatalog.categories.forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                        }
                    }
                    Text("الألوان المتوفرة", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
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
                            )
                        }
                    }
                    Text("المقاسات المتوفرة", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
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
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("التوصيل داخل المدينة متاح", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Switch(checked = deliveryInCity, onCheckedChange = { deliveryInCity = it })
                    }
                    Button(
                        onClick = {
                            val price = priceText.toDoubleOrNull() ?: 0.0
                            val stock = stockText.toLongOrNull() ?: 0L
                            onAddProduct(
                                selectedStreamId,
                                name,
                                desc,
                                category,
                                price,
                                defaultCurrency,
                                stock,
                                selectedColors.toList(),
                                selectedSizes.toList(),
                                deliveryInCity,
                            )
                            name = ""
                            desc = ""
                            priceText = ""
                        },
                        enabled = !isBusy && selectedStreamId.isNotBlank() && name.trim().length >= 2 && (priceText.toDoubleOrNull() ?: 0.0) > 0.0,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified, contentColor = ObsidianBg),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("seller_add_product_submit"),
                    ) {
                        Text("إضافة المنتج إلى البث المباشر", style = MaterialTheme.typography.labelLarge)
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

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = ObsidianSurface) {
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
                    Icon(Icons.Filled.Badge, contentDescription = null, tint = EmeraldVerified)
                    Text("التحقق الإلزامي لهوية التاجر", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                }

                if (mandatoryNotice) {
                    Surface(
                        color = CoralPrimary.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "إلزامي قبل فتح البث: أكّد هويتك بالاسم الكامل، البطاقة الوطنية، سيلفي حقيقي بالكاميرا، وتحديد موقعك على الخريطة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                Surface(
                    color = EmeraldVerified.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, EmeraldVerified.copy(alpha = 0.35f)),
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
                            color = TextPrimary,
                        )
                    }
                }

                if (existingKyc != null) {
                    Surface(
                        color = ObsidianCard,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "حالة التحقق: ${AppCatalog.verificationLabel(existingKyc.verificationStatus)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = GoldAccent,
                            )
                            Text(
                                text = "الاسم المسجل: ${existingKyc.fullName} • الوثيقة: ${existingKyc.maskedIdSuffix}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                            Text(
                                text = "سيلفي حقيقي: ${if (existingKyc.hasSelfieCapture) "مؤكَّد ✓" else "مطلوب"} • الموقع: ${existingKyc.city}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (existingKyc.hasSelfieCapture) EmeraldVerified else CoralPrimary,
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { if (it.length <= 100) fullName = it },
                    label = { Text("الاسم الكامل كما في البطاقة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("kyc_full_name_input"),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DocTypeOption.entries.forEach { opt ->
                        FilterChip(
                            selected = docType == opt.code,
                            onClick = { docType = opt.code },
                            label = { Text(opt.labelAr) },
                        )
                    }
                }
                OutlinedTextField(
                    value = idNumber,
                    onValueChange = { if (it.length <= 30) idNumber = it },
                    label = { Text("رقم البطاقة الوطنية أو جواز السفر") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("kyc_id_number_input"),
                )

                // Step 1: ID photo picker (zero-permission Android Photo Picker)
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    border = BorderStroke(
                        1.dp,
                        if (pickedPhotoUri != null) EmeraldVerified else ObsidianStroke,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("kyc_pick_photo_button"),
                ) {
                    Icon(
                        imageVector = if (pickedPhotoUri != null) Icons.Filled.CheckCircle else Icons.Filled.AddPhotoAlternate,
                        contentDescription = null,
                        tint = if (pickedPhotoUri != null) EmeraldVerified else TextPrimary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (pickedPhotoUri != null) "صورة البطاقة الوطنية مرفقة ✓" else "1) إرفاق صورة البطاقة الوطنية",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                // Step 2: Mandatory real front-camera Selfie capture
                OutlinedButton(
                    onClick = { showSelfieDialog = true },
                    border = BorderStroke(
                        1.dp,
                        if (hasSelfieCaptured) EmeraldVerified else CoralPrimary,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("kyc_capture_selfie_button"),
                ) {
                    Icon(
                        imageVector = if (hasSelfieCaptured) Icons.Filled.CheckCircle else Icons.Filled.CameraAlt,
                        contentDescription = null,
                        tint = if (hasSelfieCaptured) EmeraldVerified else CoralPrimary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (hasSelfieCaptured) "تم التقاط السيلفي الحقيقي ✓" else "2) التقاط سيلفي حقيقي بالكاميرا (إلزامي)",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (hasSelfieCaptured) EmeraldVerified else TextPrimary,
                    )
                }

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
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = city,
                        onValueChange = { if (it.length <= 60) city = it },
                        label = { Text("المدينة") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                val canSubmit = !isBusy &&
                    existingKyc?.verificationStatus != "VERIFIED" &&
                    fullName.trim().length >= 4 &&
                    idNumber.trim().length >= 4 &&
                    hasSelfieCaptured

                Button(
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
                    enabled = canSubmit,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified, contentColor = ObsidianBg),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("kyc_submit_button"),
                ) {
                    Text(
                        text = if (hasSelfieCaptured) "تأكيد الهوية والسيلفي والموقع" else "التقط السيلفي الحقيقي أولاً للمتابعة",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersBottomSheet(
    buyerOrders: List<Order>,
    sellerOrders: List<Order>,
    onUpdateStatus: (orderId: String, newStatus: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var tabIndex by remember { mutableIntStateOf(0) }
    val shownOrders = if (tabIndex == 0) buyerOrders else sellerOrders

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = ObsidianSurface) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("إدارة الطلبات والمبيعات", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                TabRow(selectedTabIndex = tabIndex, containerColor = ObsidianCard) {
                    Tab(
                        selected = tabIndex == 0,
                        onClick = { tabIndex = 0 },
                        text = { Text("مشترياتي (${buyerOrders.size})") },
                    )
                    Tab(
                        selected = tabIndex == 1,
                        onClick = { tabIndex = 1 },
                        text = { Text("طلبات متجري (${sellerOrders.size})") },
                    )
                }
                if (shownOrders.isEmpty()) {
                    Surface(
                        color = ObsidianCard,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (tabIndex == 0) "لا توجد مشتريات مسجلة بعد." else "لا توجد طلبات واردة إلى متجرك بعد.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(20.dp),
                        )
                    }
                } else {
                    shownOrders.forEach { ord ->
                        val sym = AppCatalog.currencySymbol(ord.currency)
                        Surface(
                            color = ObsidianCard,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, ObsidianStroke),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(ord.productName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(
                                        AppCatalog.orderStatusLabel(ord.status),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GoldAccent,
                                    )
                                }
                                Text(
                                    "اللون: ${ord.selectedColor} • المقاس: ${ord.selectedSize} • الكمية: ${ord.quantity}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                                Text(
                                    "${AppCatalog.paymentLabel(ord.paymentMethod)} • ${AppCatalog.deliveryLabel(ord.deliveryMode)} • ${ord.totalPrice.toInt()} $sym",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldVerified,
                                )
                                Text(
                                    "${ord.buyerCity} — ${ord.buyerAddress} (${ord.buyerPhone})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                )

                                if (tabIndex == 1 && ord.status !in listOf("COMPLETED", "CANCELLED")) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (ord.status == "PENDING") {
                                            Button(
                                                onClick = { onUpdateStatus(ord.id, "CONFIRMED") },
                                                modifier = Modifier.weight(1f).height(48.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified, contentColor = ObsidianBg),
                                            ) { Text("تأكيد") }
                                        }
                                        if (ord.status == "CONFIRMED") {
                                            Button(
                                                onClick = { onUpdateStatus(ord.id, "SHIPPED") },
                                                modifier = Modifier.weight(1f).height(48.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = ObsidianBg),
                                            ) { Text("شحن") }
                                        }
                                        if (ord.status == "SHIPPED") {
                                            Button(
                                                onClick = { onUpdateStatus(ord.id, "COMPLETED") },
                                                modifier = Modifier.weight(1f).height(48.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified, contentColor = ObsidianBg),
                                            ) { Text("مكتمل") }
                                        }
                                    }
                                } else if (tabIndex == 0 && ord.status == "PENDING") {
                                    OutlinedButton(
                                        onClick = { onUpdateStatus(ord.id, "CANCELLED") },
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                                    ) { Text("إلغاء الطلب") }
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
