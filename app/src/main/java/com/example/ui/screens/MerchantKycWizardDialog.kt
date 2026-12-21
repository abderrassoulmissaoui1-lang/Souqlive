package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.DocTypeOption
import com.example.data.model.SellerKyc
import com.example.data.security.SecurityUtils
import com.example.ui.components.InteractiveMoroccoMapPicker
import com.example.ui.components.MoroccanFlagView
import com.example.ui.components.RealSelfieCaptureDialog
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.GlassAmbientBackdrop
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianStroke
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Full-screen nested 4-step glassmorphic merchant verification wizard:
 *  Step 0: Full name (enforced match to ID card) + National ID photo + ID number
 *  Step 1: Real front-camera selfie capture (CameraX)
 *  Step 2: Phone number confirmation (Moroccan/international format + explicit confirmation)
 *  Step 3: Location pin confirmation on Morocco map (includes GPS & أربعاء العونات)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MerchantKycWizardDialog(
    existingKyc: SellerKyc?,
    defaultPhone: String,
    defaultCity: String,
    defaultCountry: String,
    defaultLat: Double,
    defaultLng: Double,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onComplete: (
        fullName: String,
        docType: String,
        idNumber: String,
        phoneNumber: String,
        country: String,
        city: String,
        hasPhoto: Boolean,
        hasSelfie: Boolean,
        phoneConfirmed: Boolean,
        latitude: Double,
        longitude: Double,
    ) -> Unit,
) {
    val context = LocalContext.current
    var step by remember { mutableIntStateOf(0) }

    // Step 0: Identity & ID Card
    var fullName by remember { mutableStateOf(existingKyc?.fullName ?: "") }
    var docType by remember { mutableStateOf(existingKyc?.documentType ?: DocTypeOption.NATIONAL_ID.code) }
    var idNumber by remember { mutableStateOf("") }
    var nameMatchesIdChecked by remember { mutableStateOf(false) }
    var pickedPhotoUri by remember { mutableStateOf<Uri?>(null) }

    // Step 1: Real Selfie
    var hasSelfieCaptured by remember { mutableStateOf(existingKyc?.hasSelfieCapture ?: false) }
    var showSelfieDialog by remember { mutableStateOf(false) }

    // Step 2: Phone Confirmation
    var phoneNumber by remember { mutableStateOf(defaultPhone.ifBlank { "+212" }) }
    var phoneConfirmed by remember { mutableStateOf(existingKyc?.phoneConfirmed ?: false) }
    var sentVerifyPrompt by remember { mutableStateOf(false) }

    // Step 3: Map Location
    var country by remember { mutableStateOf(existingKyc?.country?.ifBlank { defaultCountry } ?: defaultCountry) }
    var city by remember { mutableStateOf(existingKyc?.city?.ifBlank { defaultCity } ?: defaultCity.ifBlank { "أربعاء العونات" }) }
    var pickedLat by remember { mutableStateOf(existingKyc?.latitude ?: defaultLat) }
    var pickedLng by remember { mutableStateOf(existingKyc?.longitude ?: defaultLng) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> pickedPhotoUri = uri }

    val nameHasTwoWords = fullName.trim().split(Regex("\\s+")).filter { it.length >= 2 }.size >= 2
    val step0Valid = nameHasTwoWords && idNumber.trim().length >= 4 && nameMatchesIdChecked
    val step1Valid = hasSelfieCaptured
    val cleanPhone = phoneNumber.trim()
    val step2Valid = SecurityUtils.isValidPhone(cleanPhone) && cleanPhone.length >= 9 && phoneConfirmed
    val step3Valid = city.trim().length >= 2 && country.trim().length >= 2

    val stepTitles = listOf(
        "الاسم والبطاقة الوطنية",
        "التقاط السيلفي الحقيقي",
        "تأكيد رقم الهاتف",
        "تأكيد الموقع على الخريطة",
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            GlassAmbientBackdrop(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("merchant_kyc_wizard_dialog"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Top header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (step > 0) {
                                IconButton(
                                    onClick = { step -= 1 },
                                    modifier = Modifier.testTag("wizard_back_step_button"),
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "الخطوة السابقة", tint = TextPrimary)
                                }
                            } else {
                                MoroccanFlagView(modifier = Modifier.size(width = 30.dp, height = 20.dp))
                            }
                            Column {
                                Text(
                                    text = "توثيق حساب التاجر (${step + 1}/4)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = stepTitles[step],
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldAccent,
                                )
                            }
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("wizard_close_button")) {
                            Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = TextPrimary)
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (step + 1) / 4f },
                        color = EmeraldVerified,
                        trackColor = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp)),
                    )

                    // Nested step indicators
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(
                            Icons.Filled.Badge to (step0Valid),
                            Icons.Filled.CameraAlt to (step1Valid),
                            Icons.Filled.Phone to (step2Valid),
                            Icons.Filled.LocationOn to (step3Valid),
                        ).forEachIndexed { idx, (icon, done) ->
                            val active = idx == step
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            active -> CoralPrimary.copy(alpha = 0.34f)
                                            done -> EmeraldVerified.copy(alpha = 0.2f)
                                            else -> Color.White.copy(alpha = 0.06f)
                                        }
                                    )
                                    .border(
                                        1.dp,
                                        when {
                                            active -> CoralPrimary
                                            done -> EmeraldVerified.copy(alpha = 0.65f)
                                            else -> Color.White.copy(alpha = 0.12f)
                                        },
                                        RoundedCornerShape(12.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (done) Icons.Filled.CheckCircle else icon,
                                    contentDescription = stepTitles[idx],
                                    tint = when {
                                        done -> EmeraldVerified
                                        active -> TextPrimary
                                        else -> TextSecondary
                                    },
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    // Animated Nested Page Content
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) {
                        AnimatedContent(
                            targetState = step,
                            transitionSpec = {
                                (slideInHorizontally { if (targetState > initialState) -it else it } + fadeIn()) togetherWith
                                    (slideOutHorizontally { if (targetState > initialState) it else -it } + fadeOut())
                            },
                            label = "kyc_wizard_step",
                        ) { currentStep ->
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                when (currentStep) {
                                    0 -> {
                                        GlassCard(accent = EmeraldVerified) {
                                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                ) {
                                                    Icon(Icons.Filled.Shield, contentDescription = null, tint = EmeraldVerified)
                                                    Text(
                                                        text = "أدخل اسمك الكامل كما هو مكتوب حرفياً في البطاقة الوطنية. رقم البطاقة يُشفَّر بتجزئة SHA-256 ولا يظهر لأي شخص.",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = TextPrimary,
                                                    )
                                                }
                                                OutlinedTextField(
                                                    value = fullName,
                                                    onValueChange = { if (it.length <= 100) fullName = it },
                                                    label = { Text("الاسم الكامل المطابق للبطاقة (الاسم والنسب)") },
                                                    singleLine = true,
                                                    modifier = Modifier.fillMaxWidth().testTag("wizard_full_name_input"),
                                                )
                                                if (fullName.isNotBlank() && !nameHasTwoWords) {
                                                    Text(
                                                        text = "يرجى إدخال الاسم والنسب معاً كما في البطاقة الوطنية.",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = CoralPrimary,
                                                    )
                                                }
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
                                                    label = { Text("رقم البطاقة الوطنية") },
                                                    singleLine = true,
                                                    modifier = Modifier.fillMaxWidth().testTag("wizard_id_number_input"),
                                                )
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
                                                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("wizard_id_photo_button"),
                                                ) {
                                                    Icon(
                                                        imageVector = if (pickedPhotoUri != null) Icons.Filled.CheckCircle else Icons.Filled.AddPhotoAlternate,
                                                        contentDescription = null,
                                                        tint = if (pickedPhotoUri != null) EmeraldVerified else TextPrimary,
                                                    )
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(
                                                        if (pickedPhotoUri != null) "تم إرفاق صورة البطاقة الوطنية ✓" else "إرفاق صورة البطاقة الوطنية",
                                                        style = MaterialTheme.typography.labelLarge,
                                                    )
                                                }
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable { nameMatchesIdChecked = !nameMatchesIdChecked }
                                                        .padding(vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Checkbox(
                                                        checked = nameMatchesIdChecked,
                                                        onCheckedChange = { nameMatchesIdChecked = it },
                                                        colors = CheckboxDefaults.colors(checkedColor = EmeraldVerified),
                                                        modifier = Modifier.testTag("wizard_name_match_checkbox"),
                                                    )
                                                    Text(
                                                        text = "أُقرّ أن الاسم الكامل المدخل مطابق تماماً للاسم المكتوب على البطاقة الوطنية.",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = TextPrimary,
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    1 -> {
                                        GlassCard(accent = CoralPrimary) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(92.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (hasSelfieCaptured) EmeraldVerified.copy(alpha = 0.22f)
                                                            else CoralPrimary.copy(alpha = 0.2f)
                                                        )
                                                        .border(
                                                            2.dp,
                                                            if (hasSelfieCaptured) EmeraldVerified else CoralPrimary,
                                                            CircleShape,
                                                        ),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(
                                                        imageVector = if (hasSelfieCaptured) Icons.Filled.CheckCircle else Icons.Filled.CameraAlt,
                                                        contentDescription = null,
                                                        tint = if (hasSelfieCaptured) EmeraldVerified else CoralPrimary,
                                                        modifier = Modifier.size(44.dp),
                                                    )
                                                }
                                                Text(
                                                    text = if (hasSelfieCaptured) "تم التقاط السيلفي الحقيقي بنجاح!" else "التقط صورة سيلفي حقيقية الآن",
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = TextPrimary,
                                                    textAlign = TextAlign.Center,
                                                )
                                                Text(
                                                    text = "تُستخدم الكاميرا الأمامية للتحقق من مطابقة هويتك مع بطاقتك الوطنية قبل السماح لك بالبث المباشر والبيع.",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = TextSecondary,
                                                    textAlign = TextAlign.Center,
                                                )
                                                Button(
                                                    onClick = { showSelfieDialog = true },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = if (hasSelfieCaptured) EmeraldVerified else CoralPrimary,
                                                        contentColor = if (hasSelfieCaptured) ObsidianBg else TextPrimary,
                                                    ),
                                                    shape = RoundedCornerShape(14.dp),
                                                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("wizard_open_selfie_button"),
                                                ) {
                                                    Icon(Icons.Filled.CameraAlt, contentDescription = null)
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(
                                                        if (hasSelfieCaptured) "إعادة التقاط السيلفي" else "فتح الكاميرا لالتقاط السيلفي",
                                                        style = MaterialTheme.typography.labelLarge,
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    2 -> {
                                        GlassCard(accent = GoldAccent) {
                                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                ) {
                                                    Icon(Icons.Filled.Phone, contentDescription = null, tint = GoldAccent)
                                                    Text("تأكيد رقم هاتف التاجر", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                                }
                                                Text(
                                                    text = "أدخل رقم هاتفك الدولي أو المغربي (+212) لتمكين الزبناء من التواصل معك وتأكيد الطلبات داخل وخارج مدينتك.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextSecondary,
                                                )
                                                OutlinedTextField(
                                                    value = phoneNumber,
                                                    onValueChange = {
                                                        if (it.length <= 24) {
                                                            phoneNumber = it
                                                            phoneConfirmed = false
                                                        }
                                                    },
                                                    label = { Text("رقم الهاتف / واتساب (+2126...)") },
                                                    singleLine = true,
                                                    modifier = Modifier.fillMaxWidth().testTag("wizard_phone_input"),
                                                )
                                                OutlinedButton(
                                                    onClick = {
                                                        if (SecurityUtils.isValidPhone(cleanPhone) && cleanPhone.length >= 9) {
                                                            sentVerifyPrompt = true
                                                            SecurityUtils.openWhatsApp(
                                                                context = context,
                                                                phone = cleanPhone,
                                                                message = "تأكيد رقم التاجر في تطبيق سوق لايف المغرب: $fullName",
                                                            )
                                                        }
                                                    },
                                                    enabled = SecurityUtils.isValidPhone(cleanPhone) && cleanPhone.length >= 9,
                                                    border = BorderStroke(1.dp, EmeraldVerified),
                                                    shape = RoundedCornerShape(14.dp),
                                                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("wizard_verify_whatsapp_button"),
                                                ) {
                                                    Text("التحقق من الرقم عبر واتساب", color = EmeraldVerified, style = MaterialTheme.typography.labelLarge)
                                                }
                                                if (sentVerifyPrompt) {
                                                    Surface(
                                                        color = EmeraldVerified.copy(alpha = 0.14f),
                                                        shape = RoundedCornerShape(12.dp),
                                                        modifier = Modifier.fillMaxWidth(),
                                                    ) {
                                                        Text(
                                                            text = "تحقق من رقمك ثم أكّد أسفله أن هذا الرقم ملكك ونشط لاستقبال طلبات الزبناء.",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = EmeraldVerified,
                                                            modifier = Modifier.padding(10.dp),
                                                        )
                                                    }
                                                }
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable { phoneConfirmed = !phoneConfirmed }
                                                        .padding(vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Checkbox(
                                                        checked = phoneConfirmed,
                                                        onCheckedChange = { phoneConfirmed = it },
                                                        colors = CheckboxDefaults.colors(checkedColor = EmeraldVerified),
                                                        modifier = Modifier.testTag("wizard_phone_confirm_checkbox"),
                                                    )
                                                    Text(
                                                        text = "أؤكد أن رقم الهاتف أعلاه صحيح ويعود لي شخصياً للتواصل مع المشترين.",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = TextPrimary,
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    3 -> {
                                        GlassCard(accent = EmeraldVerified) {
                                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Text(
                                                    text = "حدّد موقع متجرك أو مكان البث على خريطة المغرب ليظهر بثك أولاً للمشاهدين القريبين منك.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextSecondary,
                                                )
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
                                                        label = { Text("المدينة / المنطقة") },
                                                        singleLine = true,
                                                        modifier = Modifier.weight(1f),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Wizard Navigation CTA
                    val canProceed = when (step) {
                        0 -> step0Valid
                        1 -> step1Valid
                        2 -> step2Valid
                        else -> step3Valid && !isBusy
                    }

                    Button(
                        onClick = {
                            if (step < 3) {
                                step += 1
                            } else {
                                onComplete(
                                    fullName.trim(),
                                    docType,
                                    idNumber.trim(),
                                    cleanPhone,
                                    country.trim(),
                                    city.trim(),
                                    pickedPhotoUri != null,
                                    hasSelfieCaptured,
                                    phoneConfirmed,
                                    pickedLat,
                                    pickedLng,
                                )
                            }
                        },
                        enabled = canProceed,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (step == 3) EmeraldVerified else CoralPrimary,
                            contentColor = if (step == 3) ObsidianBg else TextPrimary,
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("wizard_next_or_submit_button"),
                    ) {
                        Icon(
                            imageVector = if (step == 3) Icons.Filled.VerifiedUser else Icons.Filled.CheckCircle,
                            contentDescription = null,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = when (step) {
                                0 -> "متابعة إلى السيلفي الحقيقي"
                                1 -> "متابعة إلى تأكيد الهاتف"
                                2 -> "متابعة إلى تأكيد الموقع"
                                else -> "إرسال التوثيق الكامل وفتح حساب التاجر"
                            },
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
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
