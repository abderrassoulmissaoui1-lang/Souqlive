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
import com.example.ui.components.TikTokCard
import com.example.ui.components.TikTokPrimaryButton
import com.example.ui.components.TikTokSecondaryButton
import com.example.ui.components.tikTokFilterChipColors
import com.example.ui.components.tikTokTextFieldColors
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.TikTokBgLight
import com.example.ui.theme.TikTokDivider
import com.example.ui.theme.TikTokInk
import com.example.ui.theme.TikTokInkMuted
import com.example.ui.theme.TikTokInkSecondary
import com.example.ui.theme.TikTokInputBg
import com.example.ui.theme.TikTokPink
import com.example.ui.theme.TikTokSurfaceWhite
import com.example.ui.theme.WhatsAppGreen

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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TikTokBgLight)
                    .testTag("merchant_kyc_wizard_dialog"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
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
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "الخطوة السابقة", tint = TikTokInk)
                                }
                            } else {
                                MoroccanFlagView(modifier = Modifier.size(width = 30.dp, height = 20.dp))
                            }
                            Column {
                                Text(
                                    text = "توثيق حساب التاجر (${step + 1}/4)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TikTokInk,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = stepTitles[step],
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TikTokInkMuted,
                                )
                            }
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("wizard_close_button")) {
                            Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = TikTokInk)
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (step + 1) / 4f },
                        color = TikTokPink,
                        trackColor = TikTokDivider,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp)),
                    )

                    // Nested step indicators
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(
                            Icons.Filled.Badge to step0Valid,
                            Icons.Filled.CameraAlt to step1Valid,
                            Icons.Filled.Phone to step2Valid,
                            Icons.Filled.LocationOn to step3Valid,
                        ).forEachIndexed { idx, (icon, done) ->
                            val active = idx == step
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            active -> TikTokPink
                                            done -> EmeraldVerified.copy(alpha = 0.14f)
                                            else -> TikTokSurfaceWhite
                                        }
                                    )
                                    .border(
                                        1.dp,
                                        when {
                                            active -> TikTokPink
                                            done -> EmeraldVerified
                                            else -> TikTokDivider
                                        },
                                        RoundedCornerShape(10.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (done) Icons.Filled.CheckCircle else icon,
                                    contentDescription = stepTitles[idx],
                                    tint = when {
                                        active -> Color.White
                                        done -> EmeraldVerified
                                        else -> TikTokInkMuted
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
                                        TikTokCard(contentPadding = 16.dp) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Icon(Icons.Filled.Shield, contentDescription = null, tint = EmeraldVerified)
                                                Text(
                                                    text = "أدخل اسمك الكامل كما هو مكتوب حرفياً في البطاقة الوطنية. رقم البطاقة يُشفَّر بتجزئة SHA-256 ولا يظهر لأي شخص.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TikTokInkSecondary,
                                                )
                                            }
                                            OutlinedTextField(
                                                value = fullName,
                                                onValueChange = { if (it.length <= 100) fullName = it },
                                                label = { Text("الاسم الكامل المطابق للبطاقة (الاسم والنسب)") },
                                                singleLine = true,
                                                shape = RoundedCornerShape(10.dp),
                                                colors = tikTokTextFieldColors(),
                                                modifier = Modifier.fillMaxWidth().testTag("wizard_full_name_input"),
                                            )
                                            if (fullName.isNotBlank() && !nameHasTwoWords) {
                                                Text(
                                                    text = "يرجى إدخال الاسم والنسب معاً كما في البطاقة الوطنية.",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TikTokPink,
                                                )
                                            }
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
                                                label = { Text("رقم البطاقة الوطنية") },
                                                singleLine = true,
                                                shape = RoundedCornerShape(10.dp),
                                                colors = tikTokTextFieldColors(),
                                                modifier = Modifier.fillMaxWidth().testTag("wizard_id_number_input"),
                                            )
                                            TikTokSecondaryButton(
                                                text = if (pickedPhotoUri != null) "تم إرفاق صورة البطاقة الوطنية ✓" else "إرفاق صورة البطاقة الوطنية",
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
                                                testTag = "wizard_id_photo_button",
                                            )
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
                                                    colors = CheckboxDefaults.colors(
                                                        checkedColor = TikTokPink,
                                                        uncheckedColor = TikTokInkMuted,
                                                        checkmarkColor = Color.White,
                                                    ),
                                                    modifier = Modifier.testTag("wizard_name_match_checkbox"),
                                                )
                                                Text(
                                                    text = "أُقرّ أن الاسم الكامل المدخل مطابق تماماً للاسم المكتوب على البطاقة الوطنية.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TikTokInk,
                                                )
                                            }
                                        }
                                    }

                                    1 -> {
                                        TikTokCard(contentPadding = 20.dp) {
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
                                                            if (hasSelfieCaptured) EmeraldVerified.copy(alpha = 0.14f)
                                                            else TikTokPink.copy(alpha = 0.10f)
                                                        )
                                                        .border(
                                                            2.dp,
                                                            if (hasSelfieCaptured) EmeraldVerified else TikTokPink,
                                                            CircleShape,
                                                        ),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(
                                                        imageVector = if (hasSelfieCaptured) Icons.Filled.CheckCircle else Icons.Filled.CameraAlt,
                                                        contentDescription = null,
                                                        tint = if (hasSelfieCaptured) EmeraldVerified else TikTokPink,
                                                        modifier = Modifier.size(44.dp),
                                                    )
                                                }
                                                Text(
                                                    text = if (hasSelfieCaptured) "تم التقاط السيلفي الحقيقي بنجاح!" else "التقط صورة سيلفي حقيقية الآن",
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = TikTokInk,
                                                    fontWeight = FontWeight.Bold,
                                                    textAlign = TextAlign.Center,
                                                )
                                                Text(
                                                    text = "تُستخدم الكاميرا الأمامية للتحقق من مطابقة هويتك مع بطاقتك الوطنية قبل السماح لك بالبث المباشر والبيع.",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = TikTokInkSecondary,
                                                    textAlign = TextAlign.Center,
                                                )
                                                TikTokPrimaryButton(
                                                    text = if (hasSelfieCaptured) "إعادة التقاط السيلفي" else "فتح الكاميرا لالتقاط السيلفي",
                                                    icon = Icons.Filled.CameraAlt,
                                                    containerColor = if (hasSelfieCaptured) EmeraldVerified else TikTokPink,
                                                    height = 50.dp,
                                                    onClick = { showSelfieDialog = true },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    testTag = "wizard_open_selfie_button",
                                                )
                                            }
                                        }
                                    }

                                    2 -> {
                                        TikTokCard(contentPadding = 16.dp) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Icon(Icons.Filled.Phone, contentDescription = null, tint = TikTokPink)
                                                Text(
                                                    "تأكيد رقم هاتف التاجر",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = TikTokInk,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }
                                            Text(
                                                text = "أدخل رقم هاتفك الدولي أو المغربي (+212) لتمكين الزبناء من التواصل معك وتأكيد الطلبات داخل وخارج مدينتك.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TikTokInkSecondary,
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
                                                shape = RoundedCornerShape(10.dp),
                                                colors = tikTokTextFieldColors(),
                                                modifier = Modifier.fillMaxWidth().testTag("wizard_phone_input"),
                                            )
                                            TikTokSecondaryButton(
                                                text = "التحقق من الرقم عبر واتساب",
                                                enabled = SecurityUtils.isValidPhone(cleanPhone) && cleanPhone.length >= 9,
                                                containerColor = WhatsAppGreen.copy(alpha = 0.12f),
                                                contentColor = WhatsAppGreen,
                                                borderColor = WhatsAppGreen.copy(alpha = 0.45f),
                                                height = 48.dp,
                                                onClick = {
                                                    if (SecurityUtils.isValidPhone(cleanPhone) && cleanPhone.length >= 9) {
                                                        sentVerifyPrompt = true
                                                        SecurityUtils.openWhatsApp(
                                                            context = context,
                                                            phone = cleanPhone,
                                                            message = "تأكيد رقم التاجر في تطبيق MissLive التجارة مباشرة: $fullName",
                                                        )
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                                testTag = "wizard_verify_whatsapp_button",
                                            )
                                            if (sentVerifyPrompt) {
                                                Surface(
                                                    color = EmeraldVerified.copy(alpha = 0.12f),
                                                    shape = RoundedCornerShape(10.dp),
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
                                                    colors = CheckboxDefaults.colors(
                                                        checkedColor = TikTokPink,
                                                        uncheckedColor = TikTokInkMuted,
                                                        checkmarkColor = Color.White,
                                                    ),
                                                    modifier = Modifier.testTag("wizard_phone_confirm_checkbox"),
                                                )
                                                Text(
                                                    text = "أؤكد أن رقم الهاتف أعلاه صحيح ويعود لي شخصياً للتواصل مع المشترين.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TikTokInk,
                                                )
                                            }
                                        }
                                    }

                                    3 -> {
                                        TikTokCard(contentPadding = 16.dp) {
                                            Text(
                                                text = "حدّد موقع متجرك أو مكان البث على خريطة المغرب ليظهر بثك أولاً للمشاهدين القريبين منك.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TikTokInkSecondary,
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
                                                    shape = RoundedCornerShape(10.dp),
                                                    colors = tikTokTextFieldColors(),
                                                    modifier = Modifier.weight(1f),
                                                )
                                                OutlinedTextField(
                                                    value = city,
                                                    onValueChange = { if (it.length <= 60) city = it },
                                                    label = { Text("المدينة / المنطقة") },
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(10.dp),
                                                    colors = tikTokTextFieldColors(),
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Wizard Navigation CTA (Exact TikTok #FE2C55 full-width button)
                    val canProceed = when (step) {
                        0 -> step0Valid
                        1 -> step1Valid
                        2 -> step2Valid
                        else -> step3Valid && !isBusy
                    }

                    TikTokPrimaryButton(
                        text = when (step) {
                            0 -> "متابعة إلى السيلفي الحقيقي"
                            1 -> "متابعة إلى تأكيد الهاتف"
                            2 -> "متابعة إلى تأكيد الموقع"
                            else -> "إرسال التوثيق الكامل وفتح حساب التاجر"
                        },
                        icon = if (step == 3) Icons.Filled.VerifiedUser else Icons.Filled.CheckCircle,
                        enabled = canProceed,
                        isBusy = step == 3 && isBusy,
                        height = 52.dp,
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
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "wizard_next_or_submit_button",
                    )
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
