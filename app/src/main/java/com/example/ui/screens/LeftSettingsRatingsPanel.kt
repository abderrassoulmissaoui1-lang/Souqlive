package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DataUsage
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.HeadsetMic
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Videocam
import com.example.data.storage.FeedDisplayMode
import com.example.data.storage.LocalAppStore
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.geometry.Offset
import androidx.credentials.CredentialManager
import com.example.BuildConfig
import com.example.R
import com.example.data.auth.onGoogleSignInClicked
import com.example.data.location.LocationHelper
import com.example.data.model.AppCatalog
import com.example.data.model.Friend
import com.example.data.model.SellerKyc
import com.example.data.model.UserProfile
import com.example.ui.components.MoroccanFlagView
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.ReemKufiFontFamily
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.GoldAccent
import com.example.ui.components.TikTokCard
import com.example.ui.components.TikTokPillOption
import com.example.ui.components.TikTokPrimaryButton
import com.example.ui.components.TikTokSecondaryButton
import com.example.ui.components.TikTokSubPageHeader
import com.example.ui.components.tikTokTextFieldColors
import com.example.ui.theme.TikTokBgLight
import com.example.ui.theme.TikTokDivider
import com.example.ui.theme.TikTokInk
import com.example.ui.theme.TikTokInkMuted
import com.example.ui.theme.TikTokInkSecondary
import com.example.ui.theme.TikTokInputBg
import com.example.ui.theme.TikTokPink
import com.example.ui.theme.TikTokSurfaceWhite
import com.example.ui.theme.glassBorderBrush
import com.example.ui.theme.glassPanel

private enum class SettingsSubPage {
    HUB,
    LANGUAGE,
    SELLER_TOOLS,
    ACCOUNT_DELIVERY,
    PERMISSIONS,
    LOCATION,
    FRIENDS,
    SECURITY,
}

@Composable
fun LeftSettingsRatingsPanel(
    friends: List<Friend>,
    userProfile: UserProfile?,
    sellerKyc: SellerKyc?,
    userLocation: Pair<Double, Double>?,
    hasCameraPermission: Boolean,
    hasAudioPermission: Boolean,
    hasLocationPermission: Boolean,
    isSignedIn: Boolean,
    currentUserEmail: String,
    fallbackUserName: String,
    isBusy: Boolean,
    buyerOrderCount: Int,
    sellerOrderCount: Int,
    savedBroadcastCount: Int,
    favoriteCount: Int = 0,
    activeStreamCount: Int = 0,
    sellerRevenueMad: Int = 0,
    feedMode: FeedDisplayMode = FeedDisplayMode.STREAMS,
    onChangeFeedMode: (FeedDisplayMode) -> Unit = {},
    onBackToLive: () -> Unit,
    onRequestPermissions: () -> Unit,
    onRefreshLocation: () -> Unit,
    onRemoveFriend: (String) -> Unit,
    onOpenGoLive: () -> Unit,
    onOpenSellerStudio: () -> Unit,
    onOpenKyc: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenSavedArchive: () -> Unit,
    onSaveProfile: (
        displayName: String,
        city: String,
        country: String,
        whatsapp: String,
        deliveryInCity: Boolean,
        deliveryFee: Double,
        currency: String,
        accountRole: String,
        latitude: Double,
        longitude: Double,
    ) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onRequestMerchantSignIn: () -> Unit,
    onAuthSuccess: (asMerchant: Boolean) -> Unit,
    onSignOut: () -> Unit,
    onOpenLoginSheet: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val appLanguage = LocalAppLanguage.current
    val s = LocalAppStrings.current

    var currentPage by remember { mutableStateOf(SettingsSubPage.HUB) }

    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    var displayName by remember(userProfile?.displayName, fallbackUserName) {
        mutableStateOf(userProfile?.displayName?.ifBlank { fallbackUserName } ?: fallbackUserName)
    }
    var city by remember(userProfile?.city) { mutableStateOf(userProfile?.city ?: "الدار البيضاء") }
    var country by remember(userProfile?.country) { mutableStateOf(userProfile?.country ?: "المغرب") }
    var whatsapp by remember(userProfile?.whatsappNumber) { mutableStateOf(userProfile?.whatsappNumber ?: "") }
    var deliveryInCity by remember(userProfile?.deliveryInCity) { mutableStateOf(userProfile?.deliveryInCity ?: true) }
    var deliveryFeeText by remember(userProfile?.deliveryFeeMad) {
        mutableStateOf((userProfile?.deliveryFeeMad ?: 20.0).toInt().toString())
    }
    var selectedCurrency by remember(userProfile?.preferredCurrency) {
        mutableStateOf(userProfile?.preferredCurrency ?: "MAD")
    }
    var accountRole by remember(userProfile?.accountRole) {
        mutableStateOf(userProfile?.accountRole ?: "BUYER")
    }

    val kycStatus = sellerKyc?.verificationStatus ?: userProfile?.sellerBadgeStatus ?: "UNVERIFIED"
    val activeLat = userLocation?.first ?: userProfile?.latitude ?: 32.6833
    val activeLng = userLocation?.second ?: userProfile?.longitude ?: -8.3333
    val nearestCity = remember(activeLat, activeLng) { LocationHelper.nearestCityName(activeLat, activeLng) }
    val permCount = listOf(hasCameraPermission, hasAudioPermission, hasLocationPermission).count { it }

    var dataSaverEnabled by remember { mutableStateOf(LocalAppStore.loadOnboardingData(context).dataSaverEnabled) }
    var cacheSizeLabel by remember {
        val bytes = LocalAppStore.computeCacheSizeBytes(context)
        mutableStateOf(String.format("%.1f MB", bytes / (1024.0 * 1024.0)))
    }
    var cacheMessage by remember { mutableStateOf<String?>(null) }

    // Pressing system back inside a sub-page returns cleanly to the main Settings Hub
    BackHandler(enabled = currentPage != SettingsSubPage.HUB) {
        currentPage = SettingsSubPage.HUB
    }

    val headerTitle = when (currentPage) {
        SettingsSubPage.HUB -> s.settingsTitle
        SettingsSubPage.LANGUAGE -> s.menuLanguageTitle
        SettingsSubPage.SELLER_TOOLS -> s.menuSellerToolsTitle
        SettingsSubPage.ACCOUNT_DELIVERY -> s.menuDeliveryTitle
        SettingsSubPage.PERMISSIONS -> s.menuPermissionsTitle
        SettingsSubPage.LOCATION -> s.menuLocationTitle
        SettingsSubPage.FRIENDS -> "${s.menuFriendsTitle} (${friends.size})"
        SettingsSubPage.SECURITY -> s.menuSecurityTitle
    }

    val headerSubtitle = when (currentPage) {
        SettingsSubPage.HUB -> s.settingsSubtitle
        SettingsSubPage.LANGUAGE -> "${appLanguage.flag} ${appLanguage.nativeLabel}"
        SettingsSubPage.SELLER_TOOLS -> s.menuSellerToolsSubtitle
        SettingsSubPage.ACCOUNT_DELIVERY -> s.menuDeliverySubtitle
        SettingsSubPage.PERMISSIONS -> "$permCount / 3"
        SettingsSubPage.LOCATION -> nearestCity
        SettingsSubPage.FRIENDS -> s.menuFriendsSubtitle
        SettingsSubPage.SECURITY -> s.menuSecuritySubtitle
    }

    CompositionLocalProvider(LocalLayoutDirection provides appLanguage.layoutDirection) {
        val isHubLight = currentPage == SettingsSubPage.HUB
        val rootModifier = Modifier
            .fillMaxSize()
            .background(TikTokBgLight)
            .statusBarsPadding()
            .navigationBarsPadding()

        Box(modifier = rootModifier) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header: Clean TikTok light bar across HUB and all nested sub-pages
                if (isHubLight) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(TikTokBgLight)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start,
                        ) {
                            IconButton(
                                onClick = onBackToLive,
                                modifier = Modifier.testTag("settings_back_to_live_button"),
                            ) {
                                Icon(
                                    imageVector = if (appLanguage.isRtl) Icons.AutoMirrored.Filled.ArrowForward else Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = s.backLabel,
                                    tint = TikTokInk,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                        }
                        Text(
                            text = "الإعدادات والخصوصية",
                            color = TikTokInk,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }
                } else {
                    TikTokSubPageHeader(
                        title = headerTitle,
                        subtitle = headerSubtitle,
                        isRtl = appLanguage.isRtl,
                        onBack = { currentPage = SettingsSubPage.HUB },
                        backgroundColor = TikTokBgLight,
                        backTestTag = "settings_subpage_back_button",
                    )
                    HorizontalDivider(thickness = 0.6.dp, color = TikTokDivider)
                }

                AnimatedContent(
                    targetState = currentPage,
                    transitionSpec = {
                        val forward = targetState != SettingsSubPage.HUB
                        if (forward) {
                            (slideInHorizontally { -it / 3 } + fadeIn()) togetherWith
                                (slideOutHorizontally { it / 3 } + fadeOut())
                        } else {
                            (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                                (slideOutHorizontally { -it / 3 } + fadeOut())
                        }
                    },
                    label = "settings_subpage_transition",
                    modifier = Modifier.fillMaxSize(),
                ) { page ->
                    when (page) {
                        SettingsSubPage.HUB -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(TikTokBgLight)
                                    .testTag("left_settings_panel_list"),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                // Top single card: تفضيلات المحتوى (Switches Streams <-> Products)
                                item {
                                    TikTokSettingsGroupCard {
                                        TikTokSettingsRowItem(
                                            icon = Icons.Outlined.Videocam,
                                            title = "تفضيلات المحتوى",
                                            trailingBadge = if (feedMode == FeedDisplayMode.STREAMS) "البثوث" else "المنتجات",
                                            isRtl = appLanguage.isRtl,
                                            onClick = {
                                                val next = if (feedMode == FeedDisplayMode.STREAMS) FeedDisplayMode.PRODUCTS else FeedDisplayMode.STREAMS
                                                onChangeFeedMode(next)
                                            },
                                            testTag = "settings_feed_mode_switch",
                                        )
                                    }
                                }

                                // Section: الحساب
                                item { TikTokSettingsSectionHeader("الحساب") }
                                item {
                                    TikTokSettingsGroupCard {
                                        TikTokSettingsRowItem(
                                            icon = Icons.Outlined.Person,
                                            title = if (isSignedIn) "حسابي (${displayName.ifBlank { fallbackUserName }})" else "حسابي",
                                            showCreateAccountPill = !isSignedIn,
                                            isRtl = appLanguage.isRtl,
                                            onClick = {
                                                if (!isSignedIn) {
                                                    if (onOpenLoginSheet != null) {
                                                        onOpenLoginSheet()
                                                    } else {
                                                        onRequestMerchantSignIn()
                                                        onGoogleSignInClicked(
                                                            context = context,
                                                            credentialManager = credentialManager,
                                                            scope = scope,
                                                            onAuthSuccess = { onAuthSuccess(true) },
                                                            onAuthError = { authError = it },
                                                            onAuthCancelled = {},
                                                        )
                                                    }
                                                } else {
                                                    currentPage = SettingsSubPage.ACCOUNT_DELIVERY
                                                }
                                            },
                                            testTag = "settings_btn_account_delivery",
                                        )
                                    }
                                }

                                // Section: المحتوى والعرض
                                item { TikTokSettingsSectionHeader("المحتوى والعرض") }
                                item {
                                    TikTokSettingsGroupCard {
                                        TikTokSettingsRowItem(
                                            icon = Icons.Outlined.LiveTv,
                                            title = "البث المباشر",
                                            trailingBadge = if (activeStreamCount > 0) "$activeStreamCount مباشر" else null,
                                            isRtl = appLanguage.isRtl,
                                            onClick = onOpenGoLive,
                                            testTag = "settings_btn_live",
                                        )
                                        TikTokSettingsRowDivider()
                                        TikTokSettingsRowItem(
                                            icon = Icons.Outlined.Campaign,
                                            title = "أدوات التاجر والمنتجات",
                                            isRtl = appLanguage.isRtl,
                                            onClick = { currentPage = SettingsSubPage.SELLER_TOOLS },
                                            testTag = "settings_btn_seller_tools",
                                        )
                                        TikTokSettingsRowDivider()
                                        TikTokSettingsRowItem(
                                            icon = Icons.Outlined.PlayArrow,
                                            title = "تشغيل • الطلبات والمبيعات",
                                            trailingBadge = if (buyerOrderCount + sellerOrderCount > 0) "${buyerOrderCount + sellerOrderCount}" else null,
                                            isRtl = appLanguage.isRtl,
                                            onClick = onOpenOrders,
                                            testTag = "open_orders_card",
                                        )
                                        TikTokSettingsRowDivider()
                                        TikTokSettingsRowItem(
                                            icon = Icons.Outlined.DarkMode,
                                            title = "العرض",
                                            trailingBadge = if (feedMode == FeedDisplayMode.PRODUCTS) "المنتجات" else "البثوث",
                                            isRtl = appLanguage.isRtl,
                                            onClick = {
                                                val next = if (feedMode == FeedDisplayMode.STREAMS) FeedDisplayMode.PRODUCTS else FeedDisplayMode.STREAMS
                                                onChangeFeedMode(next)
                                            },
                                            testTag = "settings_mode_products_btn",
                                        )
                                        TikTokSettingsRowDivider()
                                        TikTokSettingsRowItem(
                                            icon = Icons.Outlined.Translate,
                                            title = "اللغة",
                                            trailingBadge = "${appLanguage.flag} ${appLanguage.nativeLabel}",
                                            isRtl = appLanguage.isRtl,
                                            onClick = { currentPage = SettingsSubPage.LANGUAGE },
                                            testTag = "settings_btn_language",
                                        )
                                    }
                                }

                                // Section: ذاكرة التخزين المؤقت والبيانات
                                item { TikTokSettingsSectionHeader("ذاكرة التخزين المؤقت والبيانات") }
                                item {
                                    TikTokSettingsGroupCard {
                                        TikTokSettingsRowItem(
                                            icon = Icons.Outlined.DeleteOutline,
                                            title = "تحرير المساحة",
                                            trailingBadge = cacheMessage ?: cacheSizeLabel,
                                            isRtl = appLanguage.isRtl,
                                            onClick = {
                                                LocalAppStore.clearAppCache(context)
                                                cacheSizeLabel = "0.0 MB"
                                                cacheMessage = "تم التنظيف"
                                            },
                                            testTag = "settings_btn_clear_cache",
                                        )
                                        TikTokSettingsRowDivider()
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    dataSaverEnabled = !dataSaverEnabled
                                                    LocalAppStore.saveDataSaver(context, dataSaverEnabled)
                                                }
                                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                                .testTag("settings_btn_data_saver"),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.DataUsage,
                                                contentDescription = null,
                                                tint = TikTokInkMuted,
                                                modifier = Modifier.size(22.dp),
                                            )
                                            Text(
                                                text = "توفير البيانات",
                                                color = TikTokInk,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.weight(1f),
                                            )
                                            Switch(
                                                checked = dataSaverEnabled,
                                                onCheckedChange = {
                                                    dataSaverEnabled = it
                                                    LocalAppStore.saveDataSaver(context, it)
                                                },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = Color.White,
                                                    checkedTrackColor = TikTokPink,
                                                ),
                                            )
                                        }
                                        TikTokSettingsRowDivider()
                                        TikTokSettingsRowItem(
                                            icon = Icons.Outlined.SmartDisplay,
                                            title = "الخلفية • البثوث المحفوظة",
                                            trailingBadge = if (savedBroadcastCount > 0) "$savedBroadcastCount" else null,
                                            isRtl = appLanguage.isRtl,
                                            onClick = onOpenSavedArchive,
                                            testTag = "open_saved_broadcasts_card",
                                        )
                                    }
                                }

                                // Section: الدعم وحول التطبيق
                                item { TikTokSettingsSectionHeader("الدعم وحول التطبيق") }
                                item {
                                    TikTokSettingsGroupCard {
                                        TikTokSettingsRowItem(
                                            icon = Icons.Outlined.HeadsetMic,
                                            title = "مركز المساعدة • الموقع",
                                            trailingBadge = nearestCity,
                                            isRtl = appLanguage.isRtl,
                                            onClick = { currentPage = SettingsSubPage.LOCATION },
                                            testTag = "settings_btn_location",
                                        )
                                        TikTokSettingsRowDivider()
                                        TikTokSettingsRowItem(
                                            icon = Icons.Outlined.Lock,
                                            title = "مركز الخصوصية والأذونات",
                                            trailingBadge = "$permCount/3",
                                            isRtl = appLanguage.isRtl,
                                            onClick = { currentPage = SettingsSubPage.PERMISSIONS },
                                            testTag = "settings_btn_permissions",
                                        )
                                        TikTokSettingsRowDivider()
                                        TikTokSettingsRowItem(
                                            icon = Icons.Outlined.Info,
                                            title = "الشروط والسياسات • الأمان",
                                            isRtl = appLanguage.isRtl,
                                            onClick = { currentPage = SettingsSubPage.SECURITY },
                                            testTag = "settings_btn_security",
                                        )
                                        TikTokSettingsRowDivider()
                                        TikTokSettingsRowItem(
                                            icon = Icons.Filled.Group,
                                            title = s.menuFriendsTitle,
                                            trailingBadge = if (friends.isNotEmpty()) "${friends.size}" else null,
                                            isRtl = appLanguage.isRtl,
                                            onClick = { currentPage = SettingsSubPage.FRIENDS },
                                            testTag = "settings_btn_friends",
                                        )
                                    }
                                }

                                // Bottom Login / Logout link + Version matching Screenshot 021226
                                item {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp, bottom = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = if (isSignedIn) "تسجيل الخروج" else "تسجيل الدخول",
                                            color = if (isSignedIn) TikTokPink else TikTokInkMuted,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier
                                                .clickable {
                                                    if (isSignedIn) {
                                                        onSignOut()
                                                    } else if (onOpenLoginSheet != null) {
                                                        onOpenLoginSheet()
                                                    } else {
                                                        onRequestMerchantSignIn()
                                                    }
                                                }
                                                .padding(horizontal = 24.dp, vertical = 10.dp)
                                                .testTag(if (isSignedIn) "sign_out_button" else "settings_visitor_sign_in_button"),
                                        )
                                        Text(
                                            text = "الإصدار ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                                            color = TikTokInkMuted.copy(alpha = 0.7f),
                                            fontSize = 12.sp,
                                        )
                                    }
                                }

                                // Personal signature footer — Red & Black Moroccan Zellij ornament on top, geometric Zellij-styled name BELOW
                                item {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 12.dp, bottom = 24.dp)
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(Color(0xFFF6F5F3))
                                            .border(
                                                width = 1.6.dp,
                                                brush = Brush.linearGradient(
                                                    colors = listOf(
                                                        Color(0xFF0D0D12),
                                                        Color(0xFFD90429),
                                                        Color(0xFF0D0D12),
                                                    )
                                                ),
                                                shape = RoundedCornerShape(20.dp),
                                            )
                                            .testTag("settings_creator_signature"),
                                    ) {
                                        // 1) Pure unobstructed red-and-black Moroccan Zellij & drones line-art drawing
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(148.dp)
                                                .background(Color(0xFFF6F5F3)),
                                        ) {
                                            Image(
                                                painter = painterResource(id = R.drawable.img_signature_lineart_ma_1797907439621),
                                                contentDescription = "رسم خطي مغربي بالأحمر والأسود لفسيفساء الزليج والدرونات",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                            // Thin framing stripe at top edge
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopCenter)
                                                    .fillMaxWidth()
                                                    .height(3.dp)
                                                    .background(
                                                        Brush.horizontalGradient(
                                                            listOf(Color(0xFF0D0D12), Color(0xFFD90429), Color(0xFF0D0D12))
                                                        )
                                                    ),
                                            )
                                        }

                                        // 2) Geometric red-and-black Zellij mosaic tile divider ribbon
                                        ZellijMosaicRibbon(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(16.dp),
                                        )

                                        // 3) Name placed cleanly BELOW the Zellij ornament, written in geometric Zellij tile style
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color(0xFF0B0B0F)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            // Subtle inlaid diamond Zellij grid behind the name
                                            Canvas(modifier = Modifier.matchParentSize()) {
                                                val step = 18.dp.toPx()
                                                val redLine = Color(0xFFD90429).copy(alpha = 0.22f)
                                                var x = -size.height
                                                while (x < size.width + size.height) {
                                                    drawLine(
                                                        color = redLine,
                                                        start = Offset(x, 0f),
                                                        end = Offset(x + size.height, size.height),
                                                        strokeWidth = 1f,
                                                    )
                                                    drawLine(
                                                        color = redLine,
                                                        start = Offset(x + size.height, 0f),
                                                        end = Offset(x, size.height),
                                                        strokeWidth = 1f,
                                                    )
                                                    x += step
                                                }
                                            }

                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                ) {
                                                    ZellijEightPointStar(modifier = Modifier.size(18.dp))
                                                    // Layered geometric mosaic tile typography (Reem Kufi)
                                                    Box(contentAlignment = Alignment.Center) {
                                                        // Crimson mosaic tile drop-layer
                                                        Text(
                                                            text = "عبد الرسول المساوي",
                                                            style = TextStyle(
                                                                fontFamily = ReemKufiFontFamily,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 24.sp,
                                                                letterSpacing = 0.8.sp,
                                                                color = Color(0xFFD90429),
                                                            ),
                                                            maxLines = 1,
                                                            modifier = Modifier.padding(top = 2.dp, start = 2.dp),
                                                        )
                                                        // Crisp ivory tile face with geometric outline feel
                                                        Text(
                                                            text = "عبد الرسول المساوي",
                                                            style = TextStyle(
                                                                fontFamily = ReemKufiFontFamily,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 24.sp,
                                                                letterSpacing = 0.8.sp,
                                                                color = Color(0xFFF6F5F3),
                                                                shadow = Shadow(
                                                                    color = Color(0xFF000000),
                                                                    offset = Offset(0f, 1.5f),
                                                                    blurRadius = 3f,
                                                                ),
                                                            ),
                                                            textAlign = TextAlign.Center,
                                                            maxLines = 1,
                                                        )
                                                    }
                                                    ZellijEightPointStar(modifier = Modifier.size(18.dp))
                                                }
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                ) {
                                                    MoroccanFlagView(modifier = Modifier.size(width = 18.dp, height = 12.dp))
                                                    Text(
                                                        text = "أربعاء العونات • المغرب",
                                                        style = TextStyle(
                                                            fontFamily = ReemKufiFontFamily,
                                                            fontWeight = FontWeight.Normal,
                                                            fontSize = 12.sp,
                                                            letterSpacing = 0.4.sp,
                                                            color = Color(0xFFFF4D6D),
                                                        ),
                                                        textAlign = TextAlign.Center,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Dedicated Language Picker Sub-Page (7 Worldwide Languages)
                        SettingsSubPage.LANGUAGE -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(TikTokBgLight)
                                    .testTag("settings_page_language"),
                                contentPadding = PaddingValues(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                item {
                                    TikTokCard(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = s.selectLanguageHint,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TikTokInkSecondary,
                                        )
                                    }
                                }
                                item {
                                    TikTokSettingsGroupCard {
                                        AppLanguage.entries.forEachIndexed { idx, lang ->
                                            val selected = lang == appLanguage
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { onSelectLanguage(lang) }
                                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                                    .testTag("language_option_${lang.code}"),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                ) {
                                                    Text(text = lang.flag, fontSize = 24.sp)
                                                    Column {
                                                        Text(
                                                            text = lang.nativeLabel,
                                                            fontSize = 15.sp,
                                                            color = if (selected) TikTokPink else TikTokInk,
                                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                        )
                                                        Text(
                                                            text = "${lang.subtitle} • ${if (lang.isRtl) "RTL" else "LTR"}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = TikTokInkMuted,
                                                        )
                                                    }
                                                }
                                                if (selected) {
                                                    Icon(
                                                        imageVector = Icons.Filled.CheckCircle,
                                                        contentDescription = "Selected",
                                                        tint = TikTokPink,
                                                        modifier = Modifier.size(22.dp),
                                                    )
                                                }
                                            }
                                            if (idx < AppLanguage.entries.lastIndex) {
                                                TikTokSettingsRowDivider()
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Dedicated Seller Tools Sub-Page
                        SettingsSubPage.SELLER_TOOLS -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(TikTokBgLight)
                                    .testTag("settings_page_seller_tools"),
                                contentPadding = PaddingValues(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                // Live Store Analytics Summary
                                item {
                                    TikTokCard(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = TikTokPink, modifier = Modifier.size(18.dp))
                                            Text("لوحة إحصائيات المتجر", fontSize = 15.sp, color = TikTokInk, fontWeight = FontWeight.Bold)
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Surface(
                                                color = TikTokInputBg,
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text("$activeStreamCount", style = MaterialTheme.typography.titleLarge, color = TikTokPink, fontWeight = FontWeight.Bold)
                                                    Text("بث نشط", style = MaterialTheme.typography.labelSmall, color = TikTokInkMuted)
                                                }
                                            }
                                            Surface(
                                                color = TikTokInputBg,
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text("$sellerOrderCount", style = MaterialTheme.typography.titleLarge, color = TikTokInk, fontWeight = FontWeight.Bold)
                                                    Text("طلبات متجرك", style = MaterialTheme.typography.labelSmall, color = TikTokInkMuted)
                                                }
                                            }
                                            Surface(
                                                color = TikTokInputBg,
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text("$sellerRevenueMad", style = MaterialTheme.typography.titleLarge, color = EmeraldVerified, fontWeight = FontWeight.Bold)
                                                    Text("مبيعات (د.م)", style = MaterialTheme.typography.labelSmall, color = TikTokInkMuted)
                                                }
                                            }
                                        }
                                    }
                                }
                                item {
                                    TikTokCard(modifier = Modifier.fillMaxWidth()) {
                                        TikTokPrimaryButton(
                                            text = s.startLiveBtn,
                                            icon = Icons.Filled.Podcasts,
                                            onClick = onOpenGoLive,
                                            height = 50.dp,
                                            modifier = Modifier.fillMaxWidth(),
                                            testTag = "open_go_live_button",
                                        )
                                        TikTokSecondaryButton(
                                            text = "رفع الصور وإدارة المنتجات",
                                            icon = Icons.Filled.Storefront,
                                            onClick = onOpenSellerStudio,
                                            height = 48.dp,
                                            modifier = Modifier.fillMaxWidth(),
                                            testTag = "open_seller_studio_button",
                                        )
                                        TikTokSecondaryButton(
                                            text = "عرض واجهة المتجر (المفضلة: $favoriteCount)",
                                            icon = Icons.Filled.ShoppingBag,
                                            onClick = {
                                                onChangeFeedMode(FeedDisplayMode.PRODUCTS)
                                                onBackToLive()
                                            },
                                            height = 48.dp,
                                            modifier = Modifier.fillMaxWidth(),
                                            testTag = "seller_tools_open_catalog",
                                        )
                                    }
                                }
                                item {
                                    TikTokSettingsGroupCard {
                                        TikTokSettingsRowItem(
                                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                                            title = s.menuOrdersTitle,
                                            trailingBadge = if (sellerOrderCount > 0) "$sellerOrderCount طلب" else "$buyerOrderCount مشتريات",
                                            isRtl = appLanguage.isRtl,
                                            onClick = onOpenOrders,
                                            testTag = "seller_tools_orders_btn",
                                        )
                                        TikTokSettingsRowDivider()
                                        TikTokSettingsRowItem(
                                            icon = Icons.Filled.Movie,
                                            title = s.menuSavedTitle,
                                            trailingBadge = "$savedBroadcastCount",
                                            isRtl = appLanguage.isRtl,
                                            onClick = onOpenSavedArchive,
                                            testTag = "seller_tools_saved_btn",
                                        )
                                    }
                                }
                            }
                        }

                        // Dedicated Account & Delivery Sub-Page
                        SettingsSubPage.ACCOUNT_DELIVERY -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(TikTokBgLight)
                                    .testTag("settings_page_account_delivery"),
                                contentPadding = PaddingValues(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                item {
                                    TikTokCard(modifier = Modifier.fillMaxWidth()) {
                                        OutlinedTextField(
                                            value = displayName,
                                            onValueChange = { if (it.length <= 60) displayName = it },
                                            label = { Text("الاسم أو اسم المتجر") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(10.dp),
                                            colors = tikTokTextFieldColors(),
                                            modifier = Modifier.fillMaxWidth(),
                                        )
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
                                            label = { Text("واتساب (+212...)") },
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
                                            Text(
                                                text = "تفعيل التوصيل داخل المدينة",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TikTokInk,
                                            )
                                            Switch(
                                                checked = deliveryInCity,
                                                onCheckedChange = { deliveryInCity = it },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = Color.White,
                                                    checkedTrackColor = TikTokPink,
                                                ),
                                            )
                                        }
                                        OutlinedTextField(
                                            value = deliveryFeeText,
                                            onValueChange = { deliveryFeeText = it.filter { ch -> ch.isDigit() }.take(5) },
                                            label = { Text("رسوم التوصيل ($selectedCurrency)") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(10.dp),
                                            colors = tikTokTextFieldColors(),
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                        Text("نوع الحساب", style = MaterialTheme.typography.labelMedium, color = TikTokInkMuted)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            listOf("BUYER" to "مشتري", "SELLER" to "تاجر / بائع").forEach { (roleCode, label) ->
                                                TikTokPillOption(
                                                    label = label,
                                                    selected = accountRole == roleCode,
                                                    onClick = { accountRole = roleCode },
                                                    modifier = Modifier.weight(1f),
                                                    testTag = "role_toggle_$roleCode",
                                                )
                                            }
                                        }
                                        Text("العملة المفضلة", style = MaterialTheme.typography.labelMedium, color = TikTokInkMuted)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            AppCatalog.currencies.forEach { code ->
                                                TikTokPillOption(
                                                    label = "$code (${AppCatalog.currencySymbol(code)})",
                                                    selected = code == selectedCurrency,
                                                    onClick = { selectedCurrency = code },
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        TikTokPrimaryButton(
                                            text = s.saveSettingsBtn,
                                            icon = Icons.Filled.Save,
                                            enabled = !isBusy,
                                            isBusy = isBusy,
                                            onClick = {
                                                onSaveProfile(
                                                    displayName,
                                                    city,
                                                    country,
                                                    whatsapp,
                                                    deliveryInCity,
                                                    deliveryFeeText.toDoubleOrNull() ?: 20.0,
                                                    selectedCurrency,
                                                    accountRole,
                                                    activeLat,
                                                    activeLng,
                                                )
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            testTag = "save_profile_settings_button",
                                        )
                                    }
                                }
                            }
                        }

                        // Dedicated Device Permissions Sub-Page
                        SettingsSubPage.PERMISSIONS -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(TikTokBgLight)
                                    .testTag("settings_page_permissions"),
                                contentPadding = PaddingValues(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                item {
                                    TikTokCard(modifier = Modifier.fillMaxWidth()) {
                                        PermissionRow(Icons.Filled.CameraAlt, s.camPermLabel, hasCameraPermission, s.grantedLabel, s.requiredLabel)
                                        TikTokSettingsRowDivider()
                                        PermissionRow(Icons.Filled.Mic, s.micPermLabel, hasAudioPermission, s.grantedLabel, s.requiredLabel)
                                        TikTokSettingsRowDivider()
                                        PermissionRow(Icons.Filled.LocationOn, s.locPermLabel, hasLocationPermission, s.grantedLabel, s.requiredLabel)
                                        if (!hasCameraPermission || !hasAudioPermission || !hasLocationPermission) {
                                            Spacer(Modifier.height(4.dp))
                                            TikTokPrimaryButton(
                                                text = s.enableAllBtn,
                                                onClick = onRequestPermissions,
                                                modifier = Modifier.fillMaxWidth(),
                                                testTag = "settings_request_permissions_button",
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Dedicated Location & Proximity Sub-Page
                        SettingsSubPage.LOCATION -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(TikTokBgLight)
                                    .testTag("settings_page_location"),
                                contentPadding = PaddingValues(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                item {
                                    TikTokCard(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .background(TikTokPink.copy(alpha = 0.12f)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = TikTokPink, modifier = Modifier.size(24.dp))
                                            }
                                            Column {
                                                Text(
                                                    text = "${s.currentRegionPrefix}: $nearestCity",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = TikTokInk,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                                Text(
                                                    text = "الإحداثيات: ${String.format("%.4f", activeLat)}, ${String.format("%.4f", activeLng)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TikTokInkMuted,
                                                )
                                            }
                                        }
                                        TikTokPrimaryButton(
                                            text = s.refreshGpsBtn,
                                            icon = Icons.Filled.MyLocation,
                                            onClick = onRefreshLocation,
                                            modifier = Modifier.fillMaxWidth(),
                                            testTag = "settings_refresh_gps_button",
                                        )
                                    }
                                }
                            }
                        }

                        // Dedicated Friends Sub-Page
                        SettingsSubPage.FRIENDS -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(TikTokBgLight)
                                    .testTag("settings_page_friends"),
                                contentPadding = PaddingValues(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                if (friends.isEmpty()) {
                                    item {
                                        TikTokCard(modifier = Modifier.fillMaxWidth()) {
                                            Text(
                                                text = s.noFriendsText,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TikTokInkSecondary,
                                            )
                                        }
                                    }
                                } else {
                                    item {
                                        TikTokSettingsGroupCard {
                                            friends.forEachIndexed { idx, fr ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 14.dp, vertical = 10.dp),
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
                                                                .size(40.dp)
                                                                .clip(CircleShape)
                                                                .background(TikTokInputBg),
                                                            contentAlignment = Alignment.Center,
                                                        ) {
                                                            Text(
                                                                text = fr.friendName.firstOrNull()?.toString() ?: "م",
                                                                color = TikTokInk,
                                                                fontWeight = FontWeight.Bold,
                                                            )
                                                        }
                                                        Column {
                                                            Text(fr.friendName, style = MaterialTheme.typography.titleSmall, color = TikTokInk, fontWeight = FontWeight.SemiBold)
                                                            if (fr.friendCity.isNotBlank()) {
                                                                Text(fr.friendCity, style = MaterialTheme.typography.labelSmall, color = TikTokInkMuted)
                                                            }
                                                        }
                                                    }
                                                    IconButton(
                                                        onClick = { onRemoveFriend(fr.friendId) },
                                                        modifier = Modifier
                                                            .size(48.dp)
                                                            .testTag("remove_friend_${fr.friendId}"),
                                                    ) {
                                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove", tint = TikTokPink)
                                                    }
                                                }
                                                if (idx < friends.lastIndex) {
                                                    TikTokSettingsRowDivider()
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Dedicated Security Center Sub-Page
                        SettingsSubPage.SECURITY -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(TikTokBgLight)
                                    .testTag("settings_page_security"),
                                contentPadding = PaddingValues(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                item {
                                    TikTokCard(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.Top,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .background(EmeraldVerified.copy(alpha = 0.14f)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Shield,
                                                    contentDescription = null,
                                                    tint = EmeraldVerified,
                                                    modifier = Modifier.size(24.dp),
                                                )
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text(
                                                    text = s.menuSecurityTitle,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = TikTokInk,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                                Text(
                                                    text = s.securityBody,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = TikTokInkSecondary,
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
}

@Composable
private fun SettingsMenuButton(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    badge: String? = null,
    isRtl: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        color = TikTokSurfaceWhite,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(TikTokInputBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, color = TikTokInk, fontWeight = FontWeight.SemiBold)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TikTokInkMuted, maxLines = 1)
            }
            if (!badge.isNullOrBlank()) {
                Surface(
                    color = TikTokPink,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
            Icon(
                imageVector = if (isRtl) Icons.Filled.ChevronLeft else Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = TikTokInkMuted.copy(alpha = 0.7f),
            )
        }
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    label: String,
    granted: Boolean,
    grantedText: String,
    requiredText: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (granted) EmeraldVerified else TikTokInkMuted,
                modifier = Modifier.size(20.dp),
            )
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TikTokInk, fontWeight = FontWeight.Medium)
        }
        Surface(
            color = if (granted) EmeraldVerified.copy(alpha = 0.14f) else TikTokPink.copy(alpha = 0.12f),
            shape = RoundedCornerShape(999.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                if (granted) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldVerified, modifier = Modifier.size(14.dp))
                }
                Text(
                    text = if (granted) grantedText else requiredText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (granted) EmeraldVerified else TikTokPink,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun TikTokSettingsSectionHeader(title: String) {
    Text(
        text = title,
        color = TikTokInkMuted,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, top = 6.dp, bottom = 2.dp),
    )
}

@Composable
private fun TikTokSettingsGroupCard(content: @Composable () -> Unit) {
    Surface(
        color = TikTokSurfaceWhite,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun TikTokSettingsRowDivider() {
    HorizontalDivider(
        thickness = 0.6.dp,
        color = TikTokDivider,
        modifier = Modifier.padding(horizontal = 16.dp),
    )
}

@Composable
private fun TikTokSettingsRowItem(
    icon: ImageVector,
    title: String,
    trailingBadge: String? = null,
    showCreateAccountPill: Boolean = false,
    isRtl: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = TikTokInkMuted,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = title,
            color = TikTokInk,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
        if (showCreateAccountPill) {
            Surface(
                color = TikTokPink,
                shape = RoundedCornerShape(999.dp),
            ) {
                Text(
                    text = "إنشاء حساب",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
        } else if (!trailingBadge.isNullOrBlank()) {
            Text(
                text = trailingBadge,
                color = TikTokInkMuted,
                fontSize = 12.sp,
            )
        }
        Icon(
            imageVector = if (isRtl) Icons.Filled.ChevronLeft else Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = TikTokInkMuted.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun ZellijMosaicRibbon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.background(Color(0xFF0B0B0F))) {
        val h = size.height
        val tileW = h * 1.15f
        val count = (size.width / tileW).toInt() + 2
        val red = Color(0xFFD90429)
        val ivory = Color(0xFFF6F5F3)
        val black = Color(0xFF0B0B0F)

        // Crisp top & bottom borders
        drawLine(color = red, start = Offset(0f, 1f), end = Offset(size.width, 1f), strokeWidth = 2f)
        drawLine(color = red, start = Offset(0f, h - 1f), end = Offset(size.width, h - 1f), strokeWidth = 2f)

        for (i in 0 until count) {
            val cx = i * tileW
            val cy = h / 2f
            val r = h * 0.42f
            val diamond = Path().apply {
                moveTo(cx, cy - r)
                lineTo(cx + r, cy)
                lineTo(cx, cy + r)
                lineTo(cx - r, cy)
                close()
            }
            drawPath(diamond, color = if (i % 2 == 0) red else ivory)
            drawPath(diamond, color = black, style = Stroke(width = 1.2f))

            val innerR = r * 0.45f
            val innerDiamond = Path().apply {
                moveTo(cx, cy - innerR)
                lineTo(cx + innerR, cy)
                lineTo(cx, cy + innerR)
                lineTo(cx - innerR, cy)
                close()
            }
            drawPath(innerDiamond, color = if (i % 2 == 0) ivory else red)
        }
    }
}

@Composable
private fun ZellijEightPointStar(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.44f
        val d = r * 0.72f
        val red = Color(0xFFD90429)
        val ivory = Color(0xFFF6F5F3)

        val sq1 = Path().apply {
            moveTo(cx - d, cy - d)
            lineTo(cx + d, cy - d)
            lineTo(cx + d, cy + d)
            lineTo(cx - d, cy + d)
            close()
        }
        val sq2 = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r, cy)
            lineTo(cx, cy + r)
            lineTo(cx - r, cy)
            close()
        }
        drawPath(sq1, color = red)
        drawPath(sq2, color = red)
        drawPath(sq1, color = ivory, style = Stroke(width = 1.2f))
        drawPath(sq2, color = ivory, style = Stroke(width = 1.2f))
        drawCircle(color = ivory, radius = r * 0.22f, center = Offset(cx, cy))
    }
}
