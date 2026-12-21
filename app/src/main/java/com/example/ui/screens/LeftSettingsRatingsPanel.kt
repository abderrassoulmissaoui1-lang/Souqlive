package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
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
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.GlassAmbientBackdrop
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCardHigh
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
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
        GlassAmbientBackdrop {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            ) {
                // Top Glass Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .glassPanel(shape = RoundedCornerShape(22.dp), accent = GoldAccent, topAlpha = 0.62f, bottomAlpha = 0.44f),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            if (currentPage == SettingsSubPage.HUB) {
                                MoroccanFlagView(modifier = Modifier.size(width = 32.dp, height = 21.dp))
                            } else {
                                IconButton(
                                    onClick = { currentPage = SettingsSubPage.HUB },
                                    modifier = Modifier.testTag("settings_subpage_back_button"),
                                ) {
                                    Icon(
                                        imageVector = if (appLanguage.isRtl) Icons.AutoMirrored.Filled.ArrowForward else Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = s.backLabel,
                                        tint = GoldAccent,
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = headerTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = headerSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                if (currentPage != SettingsSubPage.HUB) {
                                    currentPage = SettingsSubPage.HUB
                                } else {
                                    onBackToLive()
                                }
                            },
                            modifier = Modifier.testTag("settings_back_to_live_button"),
                        ) {
                            Icon(
                                imageVector = if (appLanguage.isRtl) Icons.AutoMirrored.Filled.ArrowForward else Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = s.backLabel,
                                tint = TextPrimary,
                            )
                        }
                    }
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
                                    .testTag("left_settings_panel_list"),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                // 1. Account Card at Top
                                item {
                                    AccountHeaderGlassCard(
                                        isSignedIn = isSignedIn,
                                        displayName = displayName,
                                        fallbackUserName = fallbackUserName,
                                        currentUserEmail = currentUserEmail,
                                        isSigningIn = isSigningIn,
                                        authError = authError,
                                        connectedText = s.connectedGoogle,
                                        signInTitle = s.signInTitle,
                                        signInSubtitle = s.signInSubtitle,
                                        visitorLabel = s.visitorSignIn,
                                        merchantLabel = s.merchantSignIn,
                                        onVisitorSignIn = {
                                            authError = null
                                            isSigningIn = true
                                            onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
                                                scope = scope,
                                                onAuthSuccess = {
                                                    isSigningIn = false
                                                    onAuthSuccess(false)
                                                },
                                                onAuthError = { msg ->
                                                    isSigningIn = false
                                                    authError = msg
                                                },
                                                onAuthCancelled = { isSigningIn = false },
                                            )
                                        },
                                        onMerchantSignIn = {
                                            authError = null
                                            isSigningIn = true
                                            onRequestMerchantSignIn()
                                            onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
                                                scope = scope,
                                                onAuthSuccess = {
                                                    isSigningIn = false
                                                    onAuthSuccess(true)
                                                },
                                                onAuthError = { msg ->
                                                    isSigningIn = false
                                                    authError = msg
                                                },
                                                onAuthCancelled = { isSigningIn = false },
                                            )
                                        },
                                    )
                                }

                                // 2. Clean Menu Buttons — Each feature opens its own dedicated space!
                                item {
                                    SettingsMenuButton(
                                        icon = Icons.Filled.Language,
                                        tint = Color(0xFF4CC9F0),
                                        title = s.menuLanguageTitle,
                                        subtitle = "${appLanguage.flag} ${appLanguage.nativeLabel} — ${s.menuLanguageSubtitle}",
                                        badge = appLanguage.code.uppercase(),
                                        isRtl = appLanguage.isRtl,
                                        onClick = { currentPage = SettingsSubPage.LANGUAGE },
                                        testTag = "settings_btn_language",
                                    )
                                }

                                item {
                                    SettingsMenuButton(
                                        icon = Icons.Filled.Storefront,
                                        tint = CoralPrimary,
                                        title = s.menuSellerToolsTitle,
                                        subtitle = s.menuSellerToolsSubtitle,
                                        isRtl = appLanguage.isRtl,
                                        onClick = { currentPage = SettingsSubPage.SELLER_TOOLS },
                                        testTag = "settings_btn_seller_tools",
                                    )
                                }

                                item {
                                    SettingsMenuButton(
                                        icon = Icons.Filled.Badge,
                                        tint = EmeraldVerified,
                                        title = s.menuKycTitle,
                                        subtitle = AppCatalog.verificationLabel(kycStatus),
                                        isRtl = appLanguage.isRtl,
                                        onClick = onOpenKyc,
                                        testTag = "open_kyc_card",
                                    )
                                }

                                item {
                                    SettingsMenuButton(
                                        icon = Icons.Filled.Movie,
                                        tint = GoldAccent,
                                        title = s.menuSavedTitle,
                                        subtitle = "$savedBroadcastCount",
                                        badge = if (savedBroadcastCount > 0) "$savedBroadcastCount" else null,
                                        isRtl = appLanguage.isRtl,
                                        onClick = onOpenSavedArchive,
                                        testTag = "open_saved_broadcasts_card",
                                    )
                                }

                                item {
                                    SettingsMenuButton(
                                        icon = Icons.Filled.ReceiptLong,
                                        tint = GoldAccent,
                                        title = s.menuOrdersTitle,
                                        subtitle = "$buyerOrderCount • $sellerOrderCount",
                                        isRtl = appLanguage.isRtl,
                                        onClick = onOpenOrders,
                                        testTag = "open_orders_card",
                                    )
                                }

                                item {
                                    SettingsMenuButton(
                                        icon = Icons.Filled.LocalShipping,
                                        tint = EmeraldVerified,
                                        title = s.menuDeliveryTitle,
                                        subtitle = s.menuDeliverySubtitle,
                                        isRtl = appLanguage.isRtl,
                                        onClick = { currentPage = SettingsSubPage.ACCOUNT_DELIVERY },
                                        testTag = "settings_btn_account_delivery",
                                    )
                                }

                                item {
                                    SettingsMenuButton(
                                        icon = Icons.Filled.CameraAlt,
                                        tint = CoralPrimary,
                                        title = s.menuPermissionsTitle,
                                        subtitle = s.menuPermissionsSubtitle,
                                        badge = "$permCount/3",
                                        isRtl = appLanguage.isRtl,
                                        onClick = { currentPage = SettingsSubPage.PERMISSIONS },
                                        testTag = "settings_btn_permissions",
                                    )
                                }

                                item {
                                    SettingsMenuButton(
                                        icon = Icons.Filled.LocationOn,
                                        tint = GoldAccent,
                                        title = s.menuLocationTitle,
                                        subtitle = "$nearestCity • ${s.menuLocationSubtitle}",
                                        isRtl = appLanguage.isRtl,
                                        onClick = { currentPage = SettingsSubPage.LOCATION },
                                        testTag = "settings_btn_location",
                                    )
                                }

                                item {
                                    SettingsMenuButton(
                                        icon = Icons.Filled.Group,
                                        tint = Color(0xFF9B7BFF),
                                        title = s.menuFriendsTitle,
                                        subtitle = s.menuFriendsSubtitle,
                                        badge = if (friends.isNotEmpty()) "${friends.size}" else null,
                                        isRtl = appLanguage.isRtl,
                                        onClick = { currentPage = SettingsSubPage.FRIENDS },
                                        testTag = "settings_btn_friends",
                                    )
                                }

                                item {
                                    SettingsMenuButton(
                                        icon = Icons.Filled.Shield,
                                        tint = EmeraldVerified,
                                        title = s.menuSecurityTitle,
                                        subtitle = s.menuSecuritySubtitle,
                                        isRtl = appLanguage.isRtl,
                                        onClick = { currentPage = SettingsSubPage.SECURITY },
                                        testTag = "settings_btn_security",
                                    )
                                }

                                // Sign Out button (only when signed in)
                                if (isSignedIn) {
                                    item {
                                        Spacer(Modifier.height(4.dp))
                                        OutlinedButton(
                                            onClick = onSignOut,
                                            border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.65f)),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(50.dp)
                                                .testTag("sign_out_button"),
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text(s.signOut, style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }

                                // Personal signature footer
                                item {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp, bottom = 20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            MoroccanFlagView(modifier = Modifier.size(width = 18.dp, height = 12.dp))
                                            Text(
                                                text = "عبد الرسول ميساوي • أربعاء العونات",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GoldAccent.copy(alpha = 0.78f),
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.testTag("settings_creator_signature"),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Dedicated Language Picker Sub-Page (7 Worldwide Languages)
                        SettingsSubPage.LANGUAGE -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize().testTag("settings_page_language"),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                item {
                                    GlassCard(accent = Color(0xFF4CC9F0), modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = s.selectLanguageHint,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                        )
                                    }
                                }
                                items(AppLanguage.entries.size) { idx ->
                                    val lang = AppLanguage.entries[idx]
                                    val selected = lang == appLanguage
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .glassPanel(
                                                shape = RoundedCornerShape(18.dp),
                                                accent = if (selected) EmeraldVerified else Color.White,
                                                topAlpha = if (selected) 0.74f else 0.50f,
                                                bottomAlpha = if (selected) 0.54f else 0.34f,
                                                borderWidth = if (selected) 1.5.dp else 1.dp,
                                            )
                                            .clickable { onSelectLanguage(lang) }
                                            .testTag("language_option_${lang.code}"),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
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
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = TextPrimary,
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    )
                                                    Text(
                                                        text = "${lang.subtitle} • ${if (lang.isRtl) "RTL" else "LTR"}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = TextSecondary,
                                                    )
                                                }
                                            }
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = "Selected",
                                                    tint = EmeraldVerified,
                                                    modifier = Modifier.size(22.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Dedicated Seller Tools Sub-Page
                        SettingsSubPage.SELLER_TOOLS -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize().testTag("settings_page_seller_tools"),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                item {
                                    GlassCard(accent = CoralPrimary, modifier = Modifier.fillMaxWidth()) {
                                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Button(
                                                onClick = onOpenGoLive,
                                                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                                shape = RoundedCornerShape(16.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(54.dp)
                                                    .testTag("open_go_live_button"),
                                            ) {
                                                Icon(Icons.Filled.Podcasts, contentDescription = null, modifier = Modifier.size(20.dp))
                                                Spacer(Modifier.width(8.dp))
                                                Text(s.startLiveBtn, style = MaterialTheme.typography.labelLarge)
                                            }
                                            OutlinedButton(
                                                onClick = onOpenSellerStudio,
                                                border = BorderStroke(1.dp, GoldAccent),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldAccent),
                                                shape = RoundedCornerShape(16.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(52.dp)
                                                    .testTag("open_seller_studio_button"),
                                            ) {
                                                Icon(Icons.Filled.Storefront, contentDescription = null, modifier = Modifier.size(20.dp))
                                                Spacer(Modifier.width(8.dp))
                                                Text(s.myProductsBtn, style = MaterialTheme.typography.labelLarge)
                                            }
                                        }
                                    }
                                }
                                item {
                                    SettingsMenuButton(
                                        icon = Icons.Filled.Badge,
                                        tint = EmeraldVerified,
                                        title = s.menuKycTitle,
                                        subtitle = AppCatalog.verificationLabel(kycStatus),
                                        isRtl = appLanguage.isRtl,
                                        onClick = onOpenKyc,
                                        testTag = "seller_tools_kyc_btn",
                                    )
                                }
                                item {
                                    SettingsMenuButton(
                                        icon = Icons.Filled.Movie,
                                        tint = GoldAccent,
                                        title = s.menuSavedTitle,
                                        subtitle = "$savedBroadcastCount",
                                        isRtl = appLanguage.isRtl,
                                        onClick = onOpenSavedArchive,
                                        testTag = "seller_tools_saved_btn",
                                    )
                                }
                            }
                        }

                        // Dedicated Account & Delivery Sub-Page
                        SettingsSubPage.ACCOUNT_DELIVERY -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize().testTag("settings_page_account_delivery"),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                item {
                                    GlassCard(accent = EmeraldVerified, modifier = Modifier.fillMaxWidth()) {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            OutlinedTextField(
                                                value = displayName,
                                                onValueChange = { if (it.length <= 60) displayName = it },
                                                label = { Text("الاسم أو اسم المتجر") },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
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
                                                label = { Text("WhatsApp (+212...)") },
                                                singleLine = true,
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
                                                    color = TextPrimary,
                                                )
                                                Switch(
                                                    checked = deliveryInCity,
                                                    onCheckedChange = { deliveryInCity = it },
                                                    colors = SwitchDefaults.colors(checkedTrackColor = EmeraldVerified),
                                                )
                                            }
                                            OutlinedTextField(
                                                value = deliveryFeeText,
                                                onValueChange = { deliveryFeeText = it.filter { ch -> ch.isDigit() }.take(5) },
                                                label = { Text("رسوم التوصيل ($selectedCurrency)") },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                            Text("نوع الحساب", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                listOf("BUYER" to "مشتري", "SELLER" to "تاجر / بائع").forEach { (roleCode, label) ->
                                                    val active = accountRole == roleCode
                                                    Surface(
                                                        color = if (active) GoldAccent else ObsidianCardHigh,
                                                        shape = RoundedCornerShape(10.dp),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(48.dp)
                                                            .clickable { accountRole = roleCode }
                                                            .testTag("role_toggle_$roleCode"),
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Text(
                                                                text = label,
                                                                style = MaterialTheme.typography.labelLarge,
                                                                color = if (active) ObsidianBg else TextPrimary,
                                                                fontWeight = FontWeight.Bold,
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                AppCatalog.currencies.forEach { code ->
                                                    val active = code == selectedCurrency
                                                    Surface(
                                                        color = if (active) CoralPrimary else ObsidianCardHigh,
                                                        shape = RoundedCornerShape(10.dp),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(48.dp)
                                                            .clickable { selectedCurrency = code },
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Text(
                                                                text = "$code (${AppCatalog.currencySymbol(code)})",
                                                                style = MaterialTheme.typography.labelMedium,
                                                                color = TextPrimary,
                                                                fontWeight = FontWeight.Bold,
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Button(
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
                                                enabled = !isBusy,
                                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified, contentColor = ObsidianBg),
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(50.dp)
                                                    .testTag("save_profile_settings_button"),
                                            ) {
                                                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text(s.saveSettingsBtn, style = MaterialTheme.typography.labelLarge)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Dedicated Device Permissions Sub-Page
                        SettingsSubPage.PERMISSIONS -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize().testTag("settings_page_permissions"),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                item {
                                    GlassCard(accent = CoralPrimary, modifier = Modifier.fillMaxWidth()) {
                                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                            PermissionRow(Icons.Filled.CameraAlt, s.camPermLabel, hasCameraPermission, s.grantedLabel, s.requiredLabel)
                                            PermissionRow(Icons.Filled.Mic, s.micPermLabel, hasAudioPermission, s.grantedLabel, s.requiredLabel)
                                            PermissionRow(Icons.Filled.LocationOn, s.locPermLabel, hasLocationPermission, s.grantedLabel, s.requiredLabel)
                                            if (!hasCameraPermission || !hasAudioPermission || !hasLocationPermission) {
                                                Button(
                                                    onClick = onRequestPermissions,
                                                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                                    shape = RoundedCornerShape(14.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(50.dp)
                                                        .testTag("settings_request_permissions_button"),
                                                ) {
                                                    Text(s.enableAllBtn, style = MaterialTheme.typography.labelLarge)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Dedicated Location & Proximity Sub-Page
                        SettingsSubPage.LOCATION -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize().testTag("settings_page_location"),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                item {
                                    GlassCard(accent = GoldAccent, modifier = Modifier.fillMaxWidth()) {
                                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(28.dp))
                                                Column {
                                                    Text(
                                                        text = "${s.currentRegionPrefix}: $nearestCity",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = TextPrimary,
                                                    )
                                                    Text(
                                                        text = "GPS: ${String.format("%.4f", activeLat)}, ${String.format("%.4f", activeLng)}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = TextSecondary,
                                                    )
                                                }
                                            }
                                            Button(
                                                onClick = onRefreshLocation,
                                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified, contentColor = ObsidianBg),
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(50.dp)
                                                    .testTag("settings_refresh_gps_button"),
                                            ) {
                                                Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(8.dp))
                                                Text(s.refreshGpsBtn, style = MaterialTheme.typography.labelLarge)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Dedicated Friends Sub-Page
                        SettingsSubPage.FRIENDS -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize().testTag("settings_page_friends"),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                if (friends.isEmpty()) {
                                    item {
                                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                                            Text(
                                                text = s.noFriendsText,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextSecondary,
                                            )
                                        }
                                    }
                                } else {
                                    items(friends.size, key = { friends[it].friendId }) { idx ->
                                        val fr = friends[idx]
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .glassPanel(shape = RoundedCornerShape(16.dp), topAlpha = 0.54f, bottomAlpha = 0.36f),
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(fr.friendName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                                    if (fr.friendCity.isNotBlank()) {
                                                        Text(fr.friendCity, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                                    }
                                                }
                                                IconButton(
                                                    onClick = { onRemoveFriend(fr.friendId) },
                                                    modifier = Modifier.testTag("remove_friend_${fr.friendId}"),
                                                ) {
                                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove", tint = DangerRed)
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
                                modifier = Modifier.fillMaxSize().testTag("settings_page_security"),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                item {
                                    GlassCard(
                                        accent = EmeraldVerified,
                                        tint = EmeraldVerified.copy(alpha = 0.08f),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.Top,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Shield,
                                                contentDescription = null,
                                                tint = EmeraldVerified,
                                                modifier = Modifier.size(32.dp),
                                            )
                                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text(
                                                    text = s.menuSecurityTitle,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = EmeraldVerified,
                                                )
                                                Text(
                                                    text = s.securityBody,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = TextSecondary,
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
private fun AccountHeaderGlassCard(
    isSignedIn: Boolean,
    displayName: String,
    fallbackUserName: String,
    currentUserEmail: String,
    isSigningIn: Boolean,
    authError: String?,
    connectedText: String,
    signInTitle: String,
    signInSubtitle: String,
    visitorLabel: String,
    merchantLabel: String,
    onVisitorSignIn: () -> Unit,
    onMerchantSignIn: () -> Unit,
) {
    GlassCard(
        accent = if (isSignedIn) EmeraldVerified else CoralPrimary,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (isSignedIn) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(EmeraldVerified.copy(alpha = 0.2f))
                            .border(1.dp, glassBorderBrush(EmeraldVerified), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = displayName.trim().take(1).ifBlank { "م" },
                            style = MaterialTheme.typography.titleLarge,
                            color = EmeraldVerified,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayName.ifBlank { fallbackUserName },
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        if (currentUserEmail.isNotBlank()) {
                            Text(
                                text = currentUserEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        Text(
                            text = connectedText,
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldVerified,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(CoralPrimary.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = null,
                            tint = CoralPrimary,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = signInTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(text = signInSubtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
                if (!authError.isNullOrBlank()) {
                    Surface(
                        color = Color(0xFF3A1520).copy(alpha = 0.85f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = authError,
                            color = Color(0xFFFFB4C2),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
                Button(
                    onClick = onVisitorSignIn,
                    enabled = !isSigningIn,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified, contentColor = ObsidianBg),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_visitor_sign_in_button"),
                ) {
                    if (isSigningIn) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = ObsidianBg, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Filled.AccountCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(visitorLabel, style = MaterialTheme.typography.labelLarge)
                    }
                }
                OutlinedButton(
                    onClick = onMerchantSignIn,
                    enabled = !isSigningIn,
                    border = BorderStroke(1.dp, GoldAccent),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldAccent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_merchant_sign_in_button"),
                ) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(merchantLabel, style = MaterialTheme.typography.labelLarge)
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
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .glassPanel(shape = RoundedCornerShape(18.dp), accent = tint, topAlpha = 0.56f, bottomAlpha = 0.38f)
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
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
            }
            if (!badge.isNullOrBlank()) {
                Surface(
                    color = tint.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = tint,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
            Icon(
                imageVector = if (isRtl) Icons.Filled.ChevronLeft else Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = TextMuted,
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
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (granted) EmeraldVerified else GoldAccent,
                modifier = Modifier.size(20.dp),
            )
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (granted) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldVerified, modifier = Modifier.size(16.dp))
            }
            Text(
                text = if (granted) grantedText else requiredText,
                style = MaterialTheme.typography.labelSmall,
                color = if (granted) EmeraldVerified else CoralPrimary,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
