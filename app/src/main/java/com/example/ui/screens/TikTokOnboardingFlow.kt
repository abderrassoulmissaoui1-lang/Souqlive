package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import com.example.data.auth.onGoogleSignInClicked
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokDivider
import com.example.ui.theme.TikTokInk
import com.example.ui.theme.TikTokInkMuted
import com.example.ui.theme.TikTokInkSecondary
import com.example.ui.theme.TikTokInputBg
import com.example.ui.theme.TikTokPink
import com.example.ui.theme.TikTokSurfaceWhite
import kotlinx.coroutines.launch

private val ARABIC_MONTHS = listOf(
    "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
    "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
)

/**
 * TikTok-style Login Modal Sheet using REAL Google Sign-In via Jetpack Credential Manager.
 * Honest authentication: no fake phone/password or unconfigured third-party login stubs.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TikTokLoginBottomSheet(
    title: String = "تسجيل الدخول إلى MissLive",
    subtitle: String = "سجّل الدخول بحساب Google لحفظ ملفك، طلباتك، المفضلة، أو لتوثيق حسابك كتاجر وبدء البث المباشر.",
    onDismiss: () -> Unit,
    onSignedInSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isBusy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = TikTokSurfaceWhite,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Spacer(Modifier.size(48.dp))
                    Text(
                        text = title,
                        color = TikTokInk,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = TikTokInk)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = subtitle,
                    color = TikTokInkMuted,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp,
                )
                Spacer(Modifier.height(22.dp))

                if (!errorMsg.isNullOrBlank()) {
                    Surface(
                        color = TikTokPink.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    ) {
                        Text(
                            text = errorMsg.orEmpty(),
                            color = TikTokPink,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(12.dp),
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                // Real Google Sign-In pill button matching TikTok account chooser style
                OutlinedButton(
                    onClick = {
                        if (isBusy) return@OutlinedButton
                        isBusy = true
                        errorMsg = null
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            onAuthSuccess = {
                                isBusy = false
                                onSignedInSuccess()
                            },
                            onAuthError = { err ->
                                isBusy = false
                                errorMsg = err
                            },
                            onAuthCancelled = {
                                isBusy = false
                            },
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, TikTokDivider),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = TikTokSurfaceWhite,
                        contentColor = TikTokInk,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("tiktok_google_signin_button"),
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = TikTokPink,
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF3F4F6)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "G",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = Color(0xFF4285F4),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "المتابعة باستخدام Google",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TikTokInk,
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Surface(
                    color = TikTokInputBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = null,
                            tint = Color(0xFF16A34A),
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "دخول آمن وموثّق عبر Google لحماية حسابات المشترين والتجار. بعد الدخول لأول مرة ستكمل خطوات تاريخ الميلاد واللقب، وتوثيق الهوية للتجار.",
                            color = TikTokInkSecondary,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full-screen TikTok-style Birthday Step ("ما هو تاريخ ميلادك؟") with 3-column scroll wheel picker.
 */
@Composable
fun TikTokBirthdayDialog(
    initialDay: Int = 22,
    initialMonth: Int = 4,
    initialYear: Int = 1995,
    onBack: () -> Unit,
    onContinue: (day: Int, month: Int, year: Int) -> Unit,
) {
    val days = remember { (1..31).toList() }
    val years = remember { (1940..2012).toList() }
    var selectedDay by remember { mutableIntStateOf(initialDay.coerceIn(1, 31)) }
    var selectedMonth by remember { mutableIntStateOf(initialMonth.coerceIn(1, 12)) }
    var selectedYear by remember { mutableIntStateOf(initialYear.coerceIn(1940, 2012)) }

    Dialog(
        onDismissRequest = onBack,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TikTokSurfaceWhite)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .testTag("tiktok_birthday_screen"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "رجوع",
                            tint = TikTokInk,
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ما هو تاريخ ميلادك؟",
                            color = TikTokInk,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "لن يظهر تاريخ ميلادك علناً.",
                            color = TikTokInkMuted,
                            fontSize = 14.sp,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    BirthdayCakeIllustration(modifier = Modifier.size(64.dp))
                }

                Spacer(Modifier.height(26.dp))
                // Selected date preview pill matching Screenshot 021336
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(TikTokInputBg)
                        .padding(horizontal = 18.dp, vertical = 15.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = "$selectedDay ${ARABIC_MONTHS[selectedMonth - 1]} $selectedYear",
                        color = TikTokInk,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }

                Spacer(Modifier.weight(1f))

                // 3-Column Scroll Wheel Picker (Day | Month | Year)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(168.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        WheelPickerColumn(
                            items = days.map { it.toString() },
                            initialIndex = (selectedDay - 1).coerceIn(0, days.lastIndex),
                            onIndexSelected = { idx -> selectedDay = days[idx] },
                            modifier = Modifier.weight(1f),
                        )
                        WheelPickerColumn(
                            items = ARABIC_MONTHS,
                            initialIndex = (selectedMonth - 1).coerceIn(0, ARABIC_MONTHS.lastIndex),
                            onIndexSelected = { idx -> selectedMonth = idx + 1 },
                            modifier = Modifier.weight(1.25f),
                        )
                        WheelPickerColumn(
                            items = years.map { it.toString() },
                            initialIndex = years.indexOf(selectedYear).coerceAtLeast(0),
                            onIndexSelected = { idx -> selectedYear = years[idx] },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = { onContinue(selectedDay, selectedMonth, selectedYear) },
                    colors = ButtonDefaults.buttonColors(containerColor = TikTokPink, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 26.dp)
                        .height(50.dp)
                        .testTag("tiktok_birthday_continue_btn"),
                ) {
                    Text(text = "متابعة", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun WheelPickerColumn(
    items: List<String>,
    initialIndex: Int,
    onIndexSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val itemHeight = 48.dp
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val centeredIndex by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex.coerceIn(0, items.lastIndex)
        }
    }
    LaunchedEffect(centeredIndex) {
        onIndexSelected(centeredIndex)
    }

    Box(modifier = modifier.height(itemHeight * 3)) {
        // Horizontal selection guide lines matching Screenshot 021336
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(Modifier.height(itemHeight))
            HorizontalDivider(thickness = 1.dp, color = TikTokDivider)
            Spacer(Modifier.height(itemHeight - 1.dp))
            HorizontalDivider(thickness = 1.dp, color = TikTokDivider)
        }
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(vertical = itemHeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize(),
        ) {
            itemsIndexed(items) { idx, label ->
                val isSelected = idx == centeredIndex
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) TikTokInk else TikTokInkMuted.copy(alpha = 0.5f),
                        fontSize = if (isSelected) 18.sp else 15.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

@Composable
private fun BirthdayCakeIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.045f, cap = StrokeCap.Round)
        // Plate
        drawLine(TikTokInk, Offset(w * 0.14f, h * 0.84f), Offset(w * 0.86f, h * 0.84f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
        // Bottom tier
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.18f, h * 0.62f),
            size = Size(w * 0.64f, h * 0.22f),
            cornerRadius = CornerRadius(6f, 6f),
        )
        drawRoundRect(
            color = TikTokInk,
            topLeft = Offset(w * 0.18f, h * 0.62f),
            size = Size(w * 0.64f, h * 0.22f),
            cornerRadius = CornerRadius(6f, 6f),
            style = stroke,
        )
        // Top tier cyan frosting
        drawRoundRect(
            color = TikTokCyan.copy(alpha = 0.65f),
            topLeft = Offset(w * 0.27f, h * 0.43f),
            size = Size(w * 0.46f, h * 0.19f),
            cornerRadius = CornerRadius(6f, 6f),
        )
        drawRoundRect(
            color = TikTokInk,
            topLeft = Offset(w * 0.27f, h * 0.43f),
            size = Size(w * 0.46f, h * 0.19f),
            cornerRadius = CornerRadius(6f, 6f),
            style = stroke,
        )
        // Candle
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.45f, h * 0.27f),
            size = Size(w * 0.10f, h * 0.16f),
        )
        drawRoundRect(
            color = TikTokInk,
            topLeft = Offset(w * 0.45f, h * 0.27f),
            size = Size(w * 0.10f, h * 0.16f),
            style = stroke,
        )
        // Flame
        val flame = Path().apply {
            moveTo(w * 0.50f, h * 0.10f)
            quadraticTo(w * 0.60f, h * 0.20f, w * 0.50f, h * 0.26f)
            quadraticTo(w * 0.40f, h * 0.20f, w * 0.50f, h * 0.10f)
            close()
        }
        drawPath(flame, color = Color(0xFFFF6B35))
        // Sparkles
        drawCircle(TikTokPink, radius = w * 0.03f, center = Offset(w * 0.18f, h * 0.36f))
        drawCircle(TikTokPink, radius = w * 0.025f, center = Offset(w * 0.84f, h * 0.34f))
        drawCircle(Color(0xFFFF6B35), radius = w * 0.025f, center = Offset(w * 0.26f, h * 0.20f))
        drawCircle(TikTokCyan, radius = w * 0.025f, center = Offset(w * 0.76f, h * 0.18f))
    }
}

/**
 * Full-screen TikTok-style Create Nickname Step ("إنشاء لقب") matching Screenshot 021352.
 */
@Composable
fun TikTokNicknameDialog(
    initialNickname: String,
    onSkip: () -> Unit,
    onContinue: (String) -> Unit,
) {
    var nickname by remember { mutableStateOf(initialNickname.take(30)) }
    var showHelp by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onSkip,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TikTokSurfaceWhite)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .testTag("tiktok_nickname_screen"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TextButton(
                        onClick = onSkip,
                        modifier = Modifier.testTag("tiktok_nickname_skip_btn"),
                    ) {
                        Text(text = "تخطي", color = TikTokInk, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    }
                    IconButton(onClick = { showHelp = !showHelp }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = "مساعدة",
                            tint = TikTokInkMuted,
                        )
                    }
                }

                if (showHelp) {
                    Surface(
                        color = TikTokInputBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "هذا الاسم يظهر لمتابعيك في البث المباشر والمنتجات، ويمكنك تغييره في أي وقت من ملفك الشخصي.",
                            color = TikTokInkSecondary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    Text(
                        text = "إنشاء لقب",
                        color = TikTokInk,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "يمكن أن يكون هذا أي اسم تحبه ويمكن تغييره لاحقاً. إذا تخطيت هذه الخطوة، فسيتم تعيين لقب افتراضي لك تلقائياً.",
                        color = TikTokInkMuted,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    )
                    Spacer(Modifier.height(22.dp))
                    OutlinedTextField(
                        value = nickname,
                        onValueChange = { if (it.length <= 30) nickname = it },
                        singleLine = true,
                        placeholder = { Text("اكتب اسمك أو اسم متجرك", color = TikTokInkMuted) },
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = TikTokInputBg,
                            unfocusedContainerColor = TikTokInputBg,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = TikTokInk,
                            unfocusedTextColor = TikTokInk,
                            cursorColor = TikTokPink,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tiktok_nickname_input"),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${nickname.length}/30",
                        color = TikTokInkMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.align(Alignment.End),
                    )
                }

                Spacer(Modifier.weight(1f))
                Button(
                    onClick = { onContinue(nickname.trim().ifBlank { initialNickname }) },
                    colors = ButtonDefaults.buttonColors(containerColor = TikTokPink, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 26.dp)
                        .height(50.dp)
                        .testTag("tiktok_nickname_continue_btn"),
                ) {
                    Text(text = "متابعة", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
