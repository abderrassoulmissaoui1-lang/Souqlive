package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwipeVertical
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.auth.signOutUser
import com.example.data.location.LocationHelper
import com.example.data.model.AppCatalog
import com.example.data.model.ChatMessage
import com.example.data.model.LiveStream
import com.example.data.model.Product
import com.example.data.model.UiState
import com.example.data.security.SecurityUtils
import com.example.data.storage.FeedDisplayMode
import com.example.data.storage.LocalAppStore
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.HomeTopFeedTab
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.MainNavTab
import com.example.ui.components.MoroccanFlagView
import com.example.ui.components.TikTokBottomNavBar
import com.example.ui.components.TikTokHomeTopTabsBar
import com.example.ui.components.TikTokPermissionDialog
import com.example.ui.components.VerifiedSellerBadge
import com.example.ui.components.ZellijSplashOverlay
import com.example.ui.components.coverDrawableFor
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianStroke
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokPink
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.glassBorderBrush
import com.example.ui.theme.glassPanel
import com.example.ui.viewmodel.SouqLiveViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class CheckoutTarget(
    val stream: LiveStream,
    val product: Product,
    val color: String,
    val size: String,
)

@Composable
fun LiveCommerceRootScreen(
    viewModel: SouqLiveViewModel,
    openMerchantWizardOnStart: Boolean = false,
    onMerchantWizardConsumed: () -> Unit = {},
    onRequestMerchantWizardOnAuth: () -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val feedState by viewModel.liveFeedState.collectAsStateWithLifecycle()
    val streams = (feedState as? UiState.Success)?.data ?: AppCatalog.starterShowcaseStreams
    val selectedStream by viewModel.selectedStream.collectAsStateWithLifecycle()
    val activeProducts by viewModel.activeProducts.collectAsStateWithLifecycle()
    val catalogProducts by viewModel.allCatalogProducts.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val activeSellerReviews by viewModel.activeSellerReviews.collectAsStateWithLifecycle()
    val friends by viewModel.friends.collectAsStateWithLifecycle()
    val savedBroadcasts by viewModel.savedBroadcasts.collectAsStateWithLifecycle()
    val friendIds = remember(friends) { friends.map { it.friendId }.toSet() }
    val localLikes by viewModel.localLikes.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val sellerKyc by viewModel.sellerKyc.collectAsStateWithLifecycle()
    val userLocation by viewModel.userLocation.collectAsStateWithLifecycle()
    val myStreams by viewModel.myStreams.collectAsStateWithLifecycle()
    val buyerOrders by viewModel.buyerOrders.collectAsStateWithLifecycle()
    val sellerOrders by viewModel.sellerOrders.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    var feedMode by remember { mutableStateOf(LocalAppStore.loadFeedMode(context)) }
    var favoriteIds by remember { mutableStateOf(LocalAppStore.loadFavorites(context)) }
    var likedStreamIds by remember { mutableStateOf(LocalAppStore.loadLikedStreamIds(context)) }
    var onboardingData by remember { mutableStateOf(LocalAppStore.loadOnboardingData(context)) }

    var selectedMainTab by remember { mutableStateOf(MainNavTab.HOME) }
    var homeTopTab by remember {
        mutableStateOf(
            if (LocalAppStore.loadFeedMode(context) == FeedDisplayMode.PRODUCTS) HomeTopFeedTab.EXPLORE
            else HomeTopFeedTab.FOR_YOU
        )
    }
    var showSettingsOverlay by remember { mutableStateOf(false) }
    var showRightProductsOverlay by remember { mutableStateOf(false) }
    var showTikTokLoginSheet by remember { mutableStateOf(false) }
    var showBirthdayOnboarding by remember { mutableStateOf(false) }
    var showNicknameOnboarding by remember { mutableStateOf(false) }
    var showPermissionPromptDialog by remember { mutableStateOf(false) }
    var pendingCreateAfterPermission by remember { mutableStateOf(false) }

    val sellerRevenueMad = remember(sellerOrders) {
        sellerOrders.filter { it.status != "CANCELLED" }.sumOf { it.totalPrice }.toInt()
    }
    val activeSellerStreamCount = remember(myStreams) {
        myStreams.count { it.status == "LIVE" }
    }
    val myOwnedProducts = remember(catalogProducts, viewModel.currentUserId) {
        catalogProducts.filter { it.first.sellerId == viewModel.currentUserId && !it.first.previewOnly }
            .map { it.second }
    }
    val setFeedMode: (FeedDisplayMode) -> Unit = { newMode ->
        feedMode = newMode
        LocalAppStore.saveFeedMode(context, newMode)
        homeTopTab = if (newMode == FeedDisplayMode.PRODUCTS) HomeTopFeedTab.EXPLORE else HomeTopFeedTab.FOR_YOU
    }
    val toggleFavoriteProduct: (String) -> Unit = { prodId ->
        favoriteIds = LocalAppStore.toggleFavorite(context, prodId)
    }
    val toggleLikedStreamLocal: (String) -> Unit = { streamId ->
        likedStreamIds = LocalAppStore.toggleLikedStream(context, streamId)
    }

    // Real runtime permissions state
    var hasCameraPerm by remember { mutableStateOf(LocationHelper.hasCameraPermission(context)) }
    var hasAudioPerm by remember { mutableStateOf(LocationHelper.hasAudioPermission(context)) }
    var hasLocationPerm by remember { mutableStateOf(LocationHelper.hasLocationPermission(context)) }

    val refreshGpsLocation = remember(context) {
        {
            LocationHelper.fetchCurrentLocation(
                context = context,
                onResult = { lat, lng -> viewModel.updateUserLocation(lat, lng) },
                onUnavailable = {
                    val fallbackLat = userProfile?.latitude ?: 33.5731
                    val fallbackLng = userProfile?.longitude ?: -7.5898
                    viewModel.updateUserLocation(fallbackLat, fallbackLng)
                },
            )
        }
    }

    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        hasCameraPerm = results[Manifest.permission.CAMERA] == true || LocationHelper.hasCameraPermission(context)
        hasAudioPerm = results[Manifest.permission.RECORD_AUDIO] == true || LocationHelper.hasAudioPermission(context)
        hasLocationPerm = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            LocationHelper.hasLocationPermission(context)
        if (hasLocationPerm) {
            refreshGpsLocation()
        }
        if (pendingCreateAfterPermission && hasCameraPerm && hasAudioPerm) {
            pendingCreateAfterPermission = false
            showPermissionPromptDialog = false
        }
    }

    val requestAllPermissions = {
        permissionsLauncher.launch(
            arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            )
        )
    }

    val requestCameraMicPermissions = {
        permissionsLauncher.launch(
            arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
            )
        )
    }

    var showZellijSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(1700)
        showZellijSplash = false
    }

    LaunchedEffect(showZellijSplash) {
        if (!showZellijSplash && hasLocationPerm) {
            refreshGpsLocation()
        }
    }

    // Outer 3-page HorizontalPager MUST run in LayoutDirection.Ltr so:
    // Page 0 (LEFT): Settings & Seller Ratings — swipe Left-to-Right to reveal
    // Page 1 (CENTER): Vertical Live Stream Feed — default page
    // Page 2 (RIGHT): Current Stream Products — swipe Right-to-Left to reveal
    val horizontalPagerState = rememberPagerState(initialPage = 1, pageCount = { 3 })

    var checkoutTarget by remember { mutableStateOf<CheckoutTarget?>(null) }
    var showGoLiveSheet by remember { mutableStateOf(false) }
    var showSellerStudioSheet by remember { mutableStateOf(false) }
    var showKycSheet by remember { mutableStateOf(false) }
    var kycMandatoryNotice by remember { mutableStateOf(false) }
    var showOrdersSheet by remember { mutableStateOf(false) }
    var showRatingsSheet by remember { mutableStateOf(false) }
    var showSavedBroadcastsSheet by remember { mutableStateOf(false) }
    var shareStreamTarget by remember { mutableStateOf<LiveStream?>(null) }
    var shareProductTarget by remember { mutableStateOf<Pair<LiveStream, Product>?>(null) }
    var activeBroadcasterStream by remember { mutableStateOf<LiveStream?>(null) }

    // Automatically launch TikTok onboarding (Birthday -> Nickname) and then nested 4-step KYC wizard after signing in
    LaunchedEffect(openMerchantWizardOnStart, viewModel.isSignedIn, sellerKyc) {
        if (openMerchantWizardOnStart && viewModel.isSignedIn) {
            showZellijSplash = false
            val currentOnboarding = LocalAppStore.loadOnboardingData(context)
            onboardingData = currentOnboarding
            if (!currentOnboarding.completed) {
                showBirthdayOnboarding = true
            } else {
                val alreadyVerified = sellerKyc != null &&
                    sellerKyc!!.fullName.length >= 4 &&
                    sellerKyc!!.hasSelfieCapture &&
                    sellerKyc!!.phoneConfirmed
                if (!alreadyVerified) {
                    kycMandatoryNotice = true
                    showKycSheet = true
                }
            }
            onMerchantWizardConsumed()
        }
    }

    val promptSignInInSettings: (String) -> Unit = { msg ->
        showTikTokLoginSheet = true
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    // Mandatory merchant verification gate + TikTok contextual Camera/Mic permission sheet
    val attemptGoLive: () -> Unit = {
        if (!hasCameraPerm || !hasAudioPerm) {
            pendingCreateAfterPermission = true
            showPermissionPromptDialog = true
        } else if (!viewModel.isSignedIn) {
            promptSignInInSettings("سجّل الدخول بحساب Google لبدء بث مباشر أو إضافة منتجاتك.")
        } else {
            val kyc = sellerKyc
            val isReady = kyc != null &&
                kyc.fullName.length >= 4 &&
                kyc.hasSelfieCapture &&
                kyc.phoneConfirmed
            if (isReady) {
                showGoLiveSheet = true
            } else {
                kycMandatoryNotice = true
                showKycSheet = true
                scope.launch {
                    snackbarHostState.showSnackbar("أكمل تأكيد الهوية (الاسم المطابق، البطاقة، السيلفي، الهاتف، والموقع) قبل فتح البث.")
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    BackHandler(enabled = showSettingsOverlay || showRightProductsOverlay || selectedMainTab != MainNavTab.HOME) {
        when {
            showRightProductsOverlay -> showRightProductsOverlay = false
            showSettingsOverlay -> showSettingsOverlay = false
            selectedMainTab != MainNavTab.HOME -> selectedMainTab = MainNavTab.HOME
        }
    }

    val isDarkFeedChrome = selectedMainTab == MainNavTab.HOME && homeTopTab != HomeTopFeedTab.EXPLORE
    val favoriteProductPairs = remember(catalogProducts, favoriteIds) {
        catalogProducts.filter { it.second.id in favoriteIds }
    }
    val likedStreamItems = remember(streams, likedStreamIds) {
        streams.filter { it.id in likedStreamIds }
    }
    val totalLikesReceived = remember(myStreams, localLikes, streams) {
        val myLikes = myStreams.sumOf { localLikes[it.id] ?: it.likeCount }
        if (myLikes > 0L) myLikes else likedStreamIds.size.toLong()
    }
    val displayHandle = remember(onboardingData.handle, viewModel.currentUserEmail) {
        onboardingData.handle.ifBlank {
            val prefix = viewModel.currentUserEmail.substringBefore("@")
                .lowercase()
                .replace(Regex("[^a-z0-9._]"), "")
            if (prefix.isNotBlank()) "@$prefix" else "@misslive.user"
        }
    }
    val displayProfileName = remember(onboardingData.nickname, userProfile?.displayName, viewModel.currentUserName) {
        onboardingData.nickname.ifBlank {
            userProfile?.displayName?.ifBlank { viewModel.currentUserName } ?: viewModel.currentUserName
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = if (isDarkFeedChrome) ObsidianBg else Color.White,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!showSettingsOverlay && !showRightProductsOverlay) {
                    TikTokBottomNavBar(
                        selectedTab = selectedMainTab,
                        isDarkSurface = isDarkFeedChrome,
                        showFriendsDot = friends.isNotEmpty() || streams.any { !it.previewOnly },
                        inboxBadgeCount = sellerOrders.count { it.status == "PENDING" || it.status == "NEW" },
                        onSelectTab = { tab -> selectedMainTab = tab },
                        onCreateClick = attemptGoLive,
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding()),
            ) {
                when (selectedMainTab) {
                    MainNavTab.HOME -> {
                        val followingStreams = remember(streams, friendIds) {
                            val matched = streams.filter { it.sellerId in friendIds }
                            if (matched.isNotEmpty()) matched else streams
                        }
                        Box(modifier = Modifier.fillMaxSize()) {
                            when (homeTopTab) {
                                HomeTopFeedTab.EXPLORE -> {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.White),
                                    ) {
                                        TikTokHomeTopTabsBar(
                                            selectedTab = homeTopTab,
                                            isLightTheme = true,
                                            onSelectTab = { tab ->
                                                homeTopTab = tab
                                                if (tab == HomeTopFeedTab.EXPLORE) setFeedMode(FeedDisplayMode.PRODUCTS)
                                                else setFeedMode(FeedDisplayMode.STREAMS)
                                            },
                                            onSearchClick = { /* Explore already shows inline search */ },
                                            onLiveTvClick = attemptGoLive,
                                        )
                                        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                            ProductsShowcaseFeedPane(
                                                catalogItems = catalogProducts,
                                                favoriteIds = favoriteIds,
                                                distanceLabelFor = viewModel::distanceLabelFor,
                                                onToggleFavorite = toggleFavoriteProduct,
                                                onOpenStream = { st ->
                                                    viewModel.selectActiveStream(st)
                                                    setFeedMode(FeedDisplayMode.STREAMS)
                                                },
                                                onOrderProduct = { st, prod, color, size ->
                                                    viewModel.selectActiveStream(st)
                                                    checkoutTarget = CheckoutTarget(st, prod, color, size)
                                                },
                                                onShareProduct = { st, prod ->
                                                    shareProductTarget = st to prod
                                                },
                                                onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                            )
                                        }
                                    }
                                }

                                HomeTopFeedTab.FOR_YOU, HomeTopFeedTab.FOLLOWING -> {
                                    val feedItems = if (homeTopTab == HomeTopFeedTab.FOLLOWING) followingStreams else streams
                                    VerticalLiveFeedPane(
                                        streams = feedItems,
                                        initialStreamId = selectedStream.id,
                                        currentUserId = viewModel.currentUserId,
                                        friendIds = friendIds,
                                        likedStreamIds = likedStreamIds,
                                        activeProducts = activeProducts,
                                        activeMessages = activeMessages,
                                        localLikes = localLikes,
                                        homeTopTab = homeTopTab,
                                        onSelectTopTab = { tab ->
                                            homeTopTab = tab
                                            if (tab == HomeTopFeedTab.EXPLORE) setFeedMode(FeedDisplayMode.PRODUCTS)
                                            else setFeedMode(FeedDisplayMode.STREAMS)
                                        },
                                        distanceLabelFor = viewModel::distanceLabelFor,
                                        onActiveStreamChanged = viewModel::selectActiveStream,
                                        onOpenLeftSettings = { showSettingsOverlay = true },
                                        onOpenRightProducts = { showRightProductsOverlay = true },
                                        onSwitchToProductsFeed = { homeTopTab = HomeTopFeedTab.EXPLORE },
                                        onOpenRatings = { st ->
                                            viewModel.selectActiveStream(st)
                                            showRatingsSheet = true
                                        },
                                        onShareStream = { st -> shareStreamTarget = st },
                                        onOpenGoLive = attemptGoLive,
                                        onAddOrRemoveFriend = { st ->
                                            if (!viewModel.isSignedIn) {
                                                promptSignInInSettings("سجّل الدخول بحساب Google لإضافة الأصدقاء.")
                                            } else if (st.sellerId in friendIds) {
                                                viewModel.removeFriend(st.sellerId)
                                            } else {
                                                viewModel.addFriend(st)
                                            }
                                        },
                                        onOpenBroadcasterCamera = { st ->
                                            viewModel.selectActiveStream(st)
                                            activeBroadcasterStream = st
                                        },
                                        onLike = { st ->
                                            toggleLikedStreamLocal(st.id)
                                            viewModel.sendLike(st)
                                        },
                                        onSendChat = viewModel::sendChat,
                                        onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                    )
                                }
                            }
                        }
                    }

                    MainNavTab.FRIENDS -> {
                        TikTokFriendsTab(
                            friends = friends,
                            streams = streams,
                            friendIds = friendIds,
                            isSignedIn = viewModel.isSignedIn,
                            onAddFriend = { st ->
                                if (!viewModel.isSignedIn) {
                                    showTikTokLoginSheet = true
                                } else {
                                    viewModel.addFriend(st)
                                }
                            },
                            onRemoveFriend = viewModel::removeFriend,
                            onOpenStream = { st ->
                                viewModel.selectActiveStream(st)
                                homeTopTab = HomeTopFeedTab.FOR_YOU
                                selectedMainTab = MainNavTab.HOME
                            },
                            onSignInClick = { showTikTokLoginSheet = true },
                        )
                    }

                    MainNavTab.INBOX -> {
                        TikTokInboxTab(
                            isSignedIn = viewModel.isSignedIn,
                            buyerOrders = buyerOrders,
                            sellerOrders = sellerOrders,
                            savedBroadcasts = savedBroadcasts,
                            onOpenOrders = { showOrdersSheet = true },
                            onOpenSavedArchive = { showSavedBroadcastsSheet = true },
                            onOpenSellerStudio = { showSellerStudioSheet = true },
                            onSignInClick = { showTikTokLoginSheet = true },
                        )
                    }

                    MainNavTab.PROFILE -> {
                        TikTokProfileTab(
                            isSignedIn = viewModel.isSignedIn,
                            displayName = displayProfileName,
                            handle = displayHandle,
                            bio = onboardingData.bio,
                            friendsCount = friends.size,
                            ordersCount = buyerOrders.size + sellerOrders.size,
                            totalLikes = totalLikesReceived,
                            myStreams = myStreams,
                            myProducts = myOwnedProducts,
                            savedBroadcasts = savedBroadcasts,
                            favoriteProducts = favoriteProductPairs,
                            likedStreams = likedStreamItems,
                            onOpenSettings = { showSettingsOverlay = true },
                            onSignInClick = { showTikTokLoginSheet = true },
                            onOpenCreateLive = attemptGoLive,
                            onOpenSellerStudio = {
                                if (!viewModel.isSignedIn) showTikTokLoginSheet = true
                                else showSellerStudioSheet = true
                            },
                            onOpenSavedArchive = {
                                if (!viewModel.isSignedIn) showTikTokLoginSheet = true
                                else showSavedBroadcastsSheet = true
                            },
                            onOpenFriends = { selectedMainTab = MainNavTab.FRIENDS },
                            onOpenStream = { st ->
                                viewModel.selectActiveStream(st)
                                homeTopTab = HomeTopFeedTab.FOR_YOU
                                selectedMainTab = MainNavTab.HOME
                            },
                            onSaveNickname = { newNick ->
                                LocalAppStore.saveNicknameAndComplete(context, newNick, viewModel.currentUserEmail)
                                onboardingData = LocalAppStore.loadOnboardingData(context)
                            },
                            onSaveBio = { newBio ->
                                LocalAppStore.saveBio(context, newBio)
                                onboardingData = LocalAppStore.loadOnboardingData(context)
                            },
                        )
                    }
                }
            }
        }

        // Full-screen TikTok Settings & Privacy Overlay (opened via ☰ hamburger icon on Profile or Settings button)
        if (showSettingsOverlay) {
            LeftSettingsRatingsPanel(
                friends = friends,
                userProfile = userProfile,
                sellerKyc = sellerKyc,
                userLocation = userLocation,
                hasCameraPermission = hasCameraPerm,
                hasAudioPermission = hasAudioPerm,
                hasLocationPermission = hasLocationPerm,
                isSignedIn = viewModel.isSignedIn,
                currentUserEmail = viewModel.currentUserEmail,
                fallbackUserName = displayProfileName,
                isBusy = isBusy,
                buyerOrderCount = buyerOrders.size,
                sellerOrderCount = sellerOrders.size,
                savedBroadcastCount = savedBroadcasts.size,
                favoriteCount = favoriteIds.size,
                activeStreamCount = activeSellerStreamCount,
                sellerRevenueMad = sellerRevenueMad,
                feedMode = feedMode,
                onChangeFeedMode = setFeedMode,
                onBackToLive = { showSettingsOverlay = false },
                onRequestPermissions = requestAllPermissions,
                onRefreshLocation = {
                    if (hasLocationPerm) {
                        refreshGpsLocation()
                        scope.launch { snackbarHostState.showSnackbar("تم تحديث موقعك وترتيب البثوث القريبة أولاً.") }
                    } else {
                        requestAllPermissions()
                    }
                },
                onRemoveFriend = viewModel::removeFriend,
                onOpenGoLive = {
                    showSettingsOverlay = false
                    attemptGoLive()
                },
                onOpenSellerStudio = {
                    showSettingsOverlay = false
                    if (!viewModel.isSignedIn) {
                        promptSignInInSettings("سجّل الدخول بحساب Google لإدارة منتجاتك.")
                    } else {
                        showSellerStudioSheet = true
                    }
                },
                onOpenKyc = {
                    showSettingsOverlay = false
                    if (!viewModel.isSignedIn) {
                        promptSignInInSettings("سجّل الدخول بحساب Google لتوثيق هويتك.")
                    } else {
                        kycMandatoryNotice = false
                        showKycSheet = true
                    }
                },
                onOpenOrders = {
                    showSettingsOverlay = false
                    if (!viewModel.isSignedIn) {
                        promptSignInInSettings("سجّل الدخول بحساب Google لعرض طلباتك ومبيعاتك.")
                    } else {
                        showOrdersSheet = true
                    }
                },
                onOpenSavedArchive = {
                    showSettingsOverlay = false
                    if (!viewModel.isSignedIn) {
                        promptSignInInSettings("سجّل الدخول بحساب Google لعرض بثوثك المحفوظة.")
                    } else {
                        showSavedBroadcastsSheet = true
                    }
                },
                onSaveProfile = { name, city, country, wa, deliv, fee, cur, role, lat, lng ->
                    viewModel.saveProfile(name, city, country, wa, deliv, fee, cur, role, lat, lng)
                },
                onSelectLanguage = onSelectLanguage,
                onRequestMerchantSignIn = onRequestMerchantWizardOnAuth,
                onAuthSuccess = {
                    showSettingsOverlay = false
                },
                onSignOut = {
                    signOutUser(credentialManager, scope)
                    showSettingsOverlay = false
                },
                onOpenLoginSheet = {
                    showSettingsOverlay = false
                    showTikTokLoginSheet = true
                },
            )
        }

        // Full-screen Current Stream Products Panel (opened from Shopping Bag icon on live feed)
        if (showRightProductsOverlay) {
            RightProductsPanel(
                stream = selectedStream,
                products = activeProducts,
                favoriteIds = favoriteIds,
                onToggleFavorite = toggleFavoriteProduct,
                onBackToLive = { showRightProductsOverlay = false },
                onOrderProduct = { product, color, size ->
                    showRightProductsOverlay = false
                    checkoutTarget = CheckoutTarget(selectedStream, product, color, size)
                },
                onShareProduct = { product ->
                    shareProductTarget = selectedStream to product
                },
                onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
            )
        }

        // Full-screen Moroccan Zellij splash overlay on app launch
        ZellijSplashOverlay(
            visible = showZellijSplash,
            onSkip = { showZellijSplash = false },
        )
    }

    // TikTok Contextual Camera & Microphone Permission Overlay (Screenshot 021458)
    if (showPermissionPromptDialog) {
        TikTokPermissionDialog(
            hasCameraPermission = hasCameraPerm,
            hasAudioPermission = hasAudioPerm,
            onRequestPermissions = {
                requestCameraMicPermissions()
                showPermissionPromptDialog = false
            },
            onDismiss = {
                pendingCreateAfterPermission = false
                showPermissionPromptDialog = false
            },
        )
    }

    // TikTok Login Sheet (REAL Google Sign-In via Credential Manager)
    if (showTikTokLoginSheet) {
        TikTokLoginBottomSheet(
            onDismiss = { showTikTokLoginSheet = false },
            onSignedInSuccess = {
                showTikTokLoginSheet = false
                onRequestMerchantWizardOnAuth()
            },
        )
    }

    // TikTok Onboarding Step 1: Birthday Wheel Picker (Screenshot 021336)
    if (showBirthdayOnboarding) {
        TikTokBirthdayDialog(
            initialDay = onboardingData.birthDay,
            initialMonth = onboardingData.birthMonth,
            initialYear = onboardingData.birthYear,
            onBack = { showBirthdayOnboarding = false },
            onContinue = { d, m, y ->
                LocalAppStore.saveBirthday(context, d, m, y)
                onboardingData = LocalAppStore.loadOnboardingData(context)
                showBirthdayOnboarding = false
                showNicknameOnboarding = true
            },
        )
    }

    // TikTok Onboarding Step 2: Create Nickname (Screenshot 021352) -> then KYC Wizard if merchant incomplete
    if (showNicknameOnboarding) {
        TikTokNicknameDialog(
            initialNickname = displayProfileName,
            onSkip = {
                LocalAppStore.saveNicknameAndComplete(context, displayProfileName, viewModel.currentUserEmail)
                onboardingData = LocalAppStore.loadOnboardingData(context)
                showNicknameOnboarding = false
                val verified = sellerKyc != null && sellerKyc!!.fullName.length >= 4 && sellerKyc!!.hasSelfieCapture && sellerKyc!!.phoneConfirmed
                if (!verified) {
                    kycMandatoryNotice = true
                    showKycSheet = true
                }
            },
            onContinue = { nick ->
                LocalAppStore.saveNicknameAndComplete(context, nick, viewModel.currentUserEmail)
                onboardingData = LocalAppStore.loadOnboardingData(context)
                showNicknameOnboarding = false
                val verified = sellerKyc != null && sellerKyc!!.fullName.length >= 4 && sellerKyc!!.hasSelfieCapture && sellerKyc!!.phoneConfirmed
                if (!verified) {
                    kycMandatoryNotice = true
                    showKycSheet = true
                }
            },
        )
    }

    checkoutTarget?.let { target ->
        CheckoutBottomSheet(
            stream = target.stream,
            product = target.product,
            initialColor = target.color,
            initialSize = target.size,
            userProfile = userProfile,
            isBusy = isBusy,
            onDismiss = { checkoutTarget = null },
            onSubmitOrder = { color, size, qty, deliveryFee, paymentMethod, deliveryMode, city, address, phone ->
                viewModel.placeOrder(
                    stream = target.stream,
                    product = target.product,
                    selectedColor = color,
                    selectedSize = size,
                    quantity = qty,
                    deliveryFee = deliveryFee,
                    paymentMethod = paymentMethod,
                    deliveryMode = deliveryMode,
                    buyerCity = city,
                    buyerAddress = address,
                    buyerPhone = phone,
                    onSuccess = {
                        checkoutTarget = null
                        if (paymentMethod == "WHATSAPP_DIRECT" && target.stream.whatsappNumber.isNotBlank()) {
                            SecurityUtils.openWhatsApp(
                                context,
                                target.stream.whatsappNumber,
                                "تأكيد طلب: ${target.product.name} | اللون: $color | المقاس: $size | الكمية: $qty | المدينة: $city",
                            )
                        }
                    },
                )
            },
        )
    }

    if (showGoLiveSheet) {
        GoLiveBottomSheet(
            userProfile = userProfile,
            userLocation = userLocation,
            fallbackName = viewModel.currentUserName,
            isBusy = isBusy,
            onDismiss = { showGoLiveSheet = false },
            onLaunch = { sellerName, title, category, coverKey, city, country, wa, deliv, fee, cur, lat, lng ->
                viewModel.launchLiveStream(
                    sellerName = sellerName,
                    title = title,
                    category = category,
                    coverKey = coverKey,
                    city = city,
                    country = country,
                    whatsappNumber = wa,
                    deliveryInCity = deliv,
                    deliveryFeeMad = fee,
                    currency = cur,
                    latitude = lat,
                    longitude = lng,
                    onCreated = { streamId ->
                        showGoLiveSheet = false
                        val newStream = LiveStream(
                            id = streamId,
                            sellerId = viewModel.currentUserId,
                            sellerName = sellerName.trim(),
                            sellerCity = city.trim(),
                            sellerCountry = country.trim(),
                            sellerVerified = false,
                            title = title.trim(),
                            category = category,
                            coverKey = coverKey,
                            whatsappNumber = wa.trim(),
                            deliveryInCity = deliv,
                            deliveryFeeMad = fee,
                            currency = cur,
                            latitude = lat,
                            longitude = lng,
                            status = "LIVE",
                            viewerCount = 1L,
                            likeCount = 0L,
                            previewOnly = false,
                        )
                        viewModel.selectActiveStream(newStream)
                        activeBroadcasterStream = newStream
                    },
                )
            },
        )
    }

    activeBroadcasterStream?.let { liveStream ->
        BroadcasterCameraScreen(
            stream = liveStream,
            products = activeProducts,
            chatMessages = activeMessages,
            onMinimize = { activeBroadcasterStream = null },
            onEndBroadcast = {
                viewModel.endLiveStream(liveStream.id)
                activeBroadcasterStream = null
            },
            onOpenAddProducts = { showSellerStudioSheet = true },
            onSaveBroadcast = { durationSec, clips ->
                viewModel.saveBroadcastRecord(liveStream, durationSec, clips)
            },
            onOpenSavedArchive = { showSavedBroadcastsSheet = true },
            onSendSellerChat = { text -> viewModel.sendChat(liveStream, text) },
            onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
        )
    }

    if (showSellerStudioSheet) {
        SellerStudioBottomSheet(
            myStreams = myStreams,
            myProducts = myOwnedProducts,
            defaultCurrency = userProfile?.preferredCurrency ?: "MAD",
            defaultDeliveryInCity = userProfile?.deliveryInCity ?: true,
            isBusy = isBusy,
            onDismiss = { showSellerStudioSheet = false },
            onOpenGoLive = {
                showSellerStudioSheet = false
                attemptGoLive()
            },
            onOpenCamera = { st ->
                showSellerStudioSheet = false
                viewModel.selectActiveStream(st)
                activeBroadcasterStream = st
            },
            onEndStream = { streamId ->
                viewModel.endLiveStream(streamId)
                if (activeBroadcasterStream?.id == streamId) {
                    activeBroadcasterStream = null
                }
            },
            onAddProduct = { streamId, name, desc, cat, price, cur, stock, colors, sizes, deliv, imgUrl, localImgPath ->
                if (!localImgPath.isNullOrBlank()) {
                    LocalAppStore.bindLocalImageToProduct(context, "", streamId, name, localImgPath)
                }
                viewModel.addProductToStream(
                    streamId = streamId,
                    name = name,
                    description = desc,
                    category = cat,
                    price = price,
                    currency = cur,
                    stockQuantity = stock,
                    colors = colors,
                    sizes = sizes,
                    deliveryInCity = deliv,
                    imageUrl = imgUrl,
                    onCreated = { productId ->
                        if (!localImgPath.isNullOrBlank()) {
                            LocalAppStore.bindLocalImageToProduct(context, productId, streamId, name, localImgPath)
                        }
                    },
                )
            },
            onUpdateProductQuick = { streamId, productId, price, stock ->
                viewModel.updateProductQuick(streamId, productId, price, stock)
            },
            onDeleteProduct = { streamId, productId ->
                viewModel.deleteProductFromStream(streamId, productId)
            },
        )
    }

    if (showKycSheet) {
        MerchantKycWizardDialog(
            existingKyc = sellerKyc,
            defaultPhone = userProfile?.whatsappNumber ?: "",
            defaultCity = userProfile?.city ?: "أربعاء العونات",
            defaultCountry = userProfile?.country ?: "المغرب",
            defaultLat = userLocation?.first ?: userProfile?.latitude ?: 32.6833,
            defaultLng = userLocation?.second ?: userProfile?.longitude ?: -8.3333,
            isBusy = isBusy,
            onDismiss = {
                showKycSheet = false
                kycMandatoryNotice = false
            },
            onComplete = { fullName, docType, idNum, phone, country, city, hasPhoto, hasSelfie, phoneConfirmed, lat, lng ->
                viewModel.submitKyc(
                    fullName = fullName,
                    docType = docType,
                    idNumber = idNum,
                    phoneNumber = phone,
                    country = country,
                    city = city,
                    hasDocumentPhoto = hasPhoto,
                    hasSelfieCapture = hasSelfie,
                    phoneConfirmed = phoneConfirmed,
                    latitude = lat,
                    longitude = lng,
                ) {
                    val wasMandatory = kycMandatoryNotice
                    showKycSheet = false
                    kycMandatoryNotice = false
                    if (wasMandatory) {
                        showGoLiveSheet = true
                    }
                }
            },
        )
    }

    shareStreamTarget?.let { streamToShare ->
        ShareStreamBottomSheet(
            stream = streamToShare,
            onDismiss = { shareStreamTarget = null },
            onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
        )
    }

    shareProductTarget?.let { (streamToShare, productToShare) ->
        ShareProductBottomSheet(
            stream = streamToShare,
            product = productToShare,
            friends = friends,
            isSignedIn = viewModel.isSignedIn,
            onDismiss = { shareProductTarget = null },
            onSendToFriends = { selectedFriends, _ ->
                viewModel.shareProductToFriends(streamToShare, productToShare, selectedFriends)
            },
            onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
        )
    }

    if (showRatingsSheet) {
        SellerRatingsBottomSheet(
            stream = selectedStream,
            reviews = activeSellerReviews,
            isBusy = isBusy,
            onSubmitReview = { rating, comment ->
                viewModel.submitSellerReview(selectedStream, rating, comment) {}
            },
            onDismiss = { showRatingsSheet = false },
        )
    }

    if (showSavedBroadcastsSheet) {
        SavedBroadcastsSheet(
            savedBroadcasts = savedBroadcasts,
            onAddClip = { rec, clipTitle, rangeText ->
                viewModel.addClipToBroadcast(rec, clipTitle, rangeText)
            },
            onDeleteBroadcast = viewModel::deleteSavedBroadcast,
            onDismiss = { showSavedBroadcastsSheet = false },
        )
    }

    if (showOrdersSheet) {
        OrdersBottomSheet(
            buyerOrders = buyerOrders,
            sellerOrders = sellerOrders,
            onUpdateStatus = viewModel::updateOrderStatus,
            onDismiss = { showOrdersSheet = false },
        )
    }
}

@Composable
private fun VerticalLiveFeedPane(
    streams: List<LiveStream>,
    initialStreamId: String = "",
    currentUserId: String,
    friendIds: Set<String>,
    likedStreamIds: Set<String>,
    activeProducts: List<Product>,
    activeMessages: List<ChatMessage>,
    localLikes: Map<String, Long>,
    homeTopTab: HomeTopFeedTab,
    onSelectTopTab: (HomeTopFeedTab) -> Unit,
    distanceLabelFor: (LiveStream) -> String?,
    onActiveStreamChanged: (LiveStream) -> Unit,
    onOpenLeftSettings: () -> Unit,
    onOpenRightProducts: () -> Unit,
    onSwitchToProductsFeed: () -> Unit,
    onOpenRatings: (LiveStream) -> Unit,
    onShareStream: (LiveStream) -> Unit,
    onOpenGoLive: () -> Unit,
    onAddOrRemoveFriend: (LiveStream) -> Unit,
    onOpenBroadcasterCamera: (LiveStream) -> Unit,
    onLike: (LiveStream) -> Unit,
    onSendChat: (LiveStream, String) -> Unit,
    onNotify: (String) -> Unit,
) {
    val startIndex = remember(streams, initialStreamId) {
        if (initialStreamId.isBlank()) 0
        else streams.indexOfFirst { it.id == initialStreamId }.coerceAtLeast(0)
    }
    val verticalPagerState = rememberPagerState(initialPage = startIndex, pageCount = { streams.size })

    LaunchedEffect(initialStreamId, streams) {
        if (initialStreamId.isNotBlank()) {
            val targetIdx = streams.indexOfFirst { it.id == initialStreamId }
            if (targetIdx >= 0 && targetIdx != verticalPagerState.currentPage) {
                verticalPagerState.scrollToPage(targetIdx)
            }
        }
    }

    LaunchedEffect(verticalPagerState, streams) {
        snapshotFlow { verticalPagerState.currentPage }.collect { idx ->
            streams.getOrNull(idx)?.let(onActiveStreamChanged)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        VerticalPager(
            state = verticalPagerState,
            beyondViewportPageCount = 1,
            key = { page -> streams.getOrNull(page)?.id ?: page },
            modifier = Modifier
                .fillMaxSize()
                .testTag("vertical_live_pager"),
        ) { page ->
            val stream = streams[page]
            LiveStreamFullScreenCard(
                stream = stream,
                isOwner = stream.sellerId == currentUserId && !stream.previewOnly,
                isFriend = stream.sellerId in friendIds,
                isLiked = stream.id in likedStreamIds,
                showSwipeHint = page == 0,
                distanceLabel = distanceLabelFor(stream),
                featuredProduct = activeProducts.firstOrNull(),
                productCount = activeProducts.size,
                chatMessages = activeMessages,
                likeCount = localLikes[stream.id] ?: stream.likeCount,
                onOpenRightProducts = onOpenRightProducts,
                onOpenRatings = { onOpenRatings(stream) },
                onShareStream = { onShareStream(stream) },
                onAddOrRemoveFriend = { onAddOrRemoveFriend(stream) },
                onOpenBroadcasterCamera = { onOpenBroadcasterCamera(stream) },
                onLike = { onLike(stream) },
                onSendChat = { text -> onSendChat(stream, text) },
                onNotify = onNotify,
            )
        }

        // Exact TikTok Top Bar floating cleanly over the full-bleed stream
        TikTokHomeTopTabsBar(
            selectedTab = homeTopTab,
            isLightTheme = false,
            onSelectTab = onSelectTopTab,
            onSearchClick = onSwitchToProductsFeed,
            onLiveTvClick = onOpenGoLive,
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
}

@Composable
private fun LiveStreamFullScreenCard(
    stream: LiveStream,
    isOwner: Boolean,
    isFriend: Boolean,
    isLiked: Boolean,
    showSwipeHint: Boolean,
    distanceLabel: String?,
    featuredProduct: Product?,
    productCount: Int,
    chatMessages: List<ChatMessage>,
    likeCount: Long,
    onOpenRightProducts: () -> Unit,
    onOpenRatings: () -> Unit,
    onShareStream: () -> Unit,
    onAddOrRemoveFriend: () -> Unit,
    onOpenBroadcasterCamera: () -> Unit,
    onLike: () -> Unit,
    onSendChat: (String) -> Unit,
    onNotify: (String) -> Unit,
) {
    val context = LocalContext.current
    val appLanguage = LocalAppLanguage.current
    val s = LocalAppStrings.current
    var chatDraft by remember(stream.id) { mutableStateOf("") }
    var showChatComposer by remember(stream.id) { mutableStateOf(false) }
    var showHeartBurst by remember { mutableStateOf(false) }
    var isSaved by remember(stream.id) { mutableStateOf(false) }

    LaunchedEffect(showHeartBurst) {
        if (showHeartBurst) {
            delay(550)
            showHeartBurst = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .pointerInput(stream.id) {
                detectTapGestures(
                    onDoubleTap = {
                        showHeartBurst = true
                        onLike()
                    }
                )
            },
    ) {
        Image(
            painter = painterResource(id = coverDrawableFor(stream.coverKey)),
            contentDescription = stream.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Subtle TikTok-style top & bottom gradients so white labels & action rail stay razor-sharp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Black.copy(alpha = 0.50f),
                            0.18f to Color.Transparent,
                            0.56f to Color.Transparent,
                            0.84f to Color.Black.copy(alpha = 0.62f),
                            1.0f to Color.Black.copy(alpha = 0.88f),
                        )
                    )
                ),
        )

        // Double-tap heart burst
        AnimatedVisibility(
            visible = showHeartBurst,
            enter = scaleIn(tween(150)) + fadeIn(tween(100)),
            exit = scaleOut(tween(250)) + fadeOut(tween(250)),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = TikTokPink,
                modifier = Modifier.size(110.dp),
            )
        }

        // Subtle TikTok swipe-up hint matching Screenshot 020834 ("مرر للأعلى للمزيد")
        if (showSwipeHint && !showChatComposer) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 60.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.SwipeVertical,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(26.dp),
                )
                Text(
                    text = "مرر للأعلى للمزيد",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        // Bottom TikTok Overlay: Left Action Rail + Right Caption (RTL layout matching Screenshot 020834!)
        CompositionLocalProvider(LocalLayoutDirection provides appLanguage.layoutDirection) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .imePadding()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Seller Info + Live Description + Hashtags + Pinned Product Pill
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        // Subtle live chat lines when user opened chat
                        if (showChatComposer && chatMessages.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                chatMessages.takeLast(3).forEach { msg ->
                                    Surface(
                                        color = if (msg.sellerMessage) TikTokPink.copy(alpha = 0.42f) else Color.Black.copy(alpha = 0.48f),
                                        shape = RoundedCornerShape(10.dp),
                                    ) {
                                        Text(
                                            text = "${msg.senderName}: ${msg.text}",
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // Compact Pinned Product chip (TikTok Shop style)
                        if (featuredProduct != null) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.52f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .clickable(onClick = onOpenRightProducts)
                                    .testTag("pinned_product_card"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ShoppingBag,
                                        contentDescription = "المنتجات",
                                        tint = TikTokCyan,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "${featuredProduct.name} • ${featuredProduct.price.toInt()} ${AppCatalog.currencySymbol(featuredProduct.currency)}",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        // Seller Handle + Verified + LIVE status
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = stream.sellerName,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (stream.sellerVerified) {
                                VerifiedSellerBadge()
                            }
                            if (!stream.previewOnly) {
                                Surface(color = TikTokPink, shape = RoundedCornerShape(4.dp)) {
                                    Text(
                                        text = "مباشر",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }

                        // Title & Hashtags matching TikTok caption style
                        Text(
                            text = buildString {
                                append(stream.title)
                                append("  #${stream.category.replace(" ", "_")}  #${stream.sellerCity.replace(" ", "_")}")
                                if (!distanceLabel.isNullOrBlank()) append("  • $distanceLabel")
                            },
                            color = Color.White.copy(alpha = 0.94f),
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )

                        if (stream.deliveryInCity) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalShipping,
                                    contentDescription = null,
                                    tint = EmeraldVerified,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "توصيل سريع داخل ${stream.sellerCity} (${stream.deliveryFeeMad.toInt()} ${AppCatalog.currencySymbol(stream.currency)})",
                                    color = EmeraldVerified,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }

                    // Exact TikTok Vertical Action Rail (Left side in RTL matching Screenshot 020834!)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(bottom = 2.dp),
                    ) {
                        // Avatar with Pink "+" Follow/Friend Badge
                        Box(
                            modifier = Modifier
                                .size(width = 50.dp, height = 58.dp)
                                .clickable(onClick = onAddOrRemoveFriend)
                                .testTag("add_friend_button_${stream.id}"),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            Image(
                                painter = painterResource(coverDrawableFor(stream.coverKey)),
                                contentDescription = stream.sellerName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, Color.White, CircleShape),
                            )
                            if (!isOwner) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(if (isFriend) EmeraldVerified else TikTokPink),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (isFriend) Icons.Filled.Check else Icons.Filled.Add,
                                        contentDescription = if (isFriend) "صديق" else "متابعة",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }

                        // Heart (Like)
                        RailActionButton(
                            icon = Icons.Filled.Favorite,
                            tint = if (isLiked) TikTokPink else Color.White,
                            label = "$likeCount",
                            onClick = onLike,
                            testTag = "live_like_button",
                        )

                        // Comment Bubble (opens live chat composer)
                        RailActionButton(
                            icon = Icons.Filled.ChatBubble,
                            tint = Color.White,
                            label = "${chatMessages.size}",
                            onClick = { showChatComposer = !showChatComposer },
                            testTag = "live_rail_chat_toggle",
                        )

                        // Bookmark / Save Stream
                        RailActionButton(
                            icon = Icons.Filled.Bookmark,
                            tint = if (isSaved) GoldAccent else Color.White,
                            label = if (productCount > 0) "$productCount" else "حفظ",
                            onClick = {
                                isSaved = !isSaved
                                onNotify(if (isSaved) "تم حفظ البث في مفضلتك." else "تمت إزالة الحفظ.")
                            },
                            testTag = "live_rail_bookmark_button",
                        )

                        // Share Arrow
                        RailActionButton(
                            icon = Icons.Filled.Share,
                            tint = Color.White,
                            label = s.shareLabel,
                            onClick = onShareStream,
                            testTag = "live_rail_share_button",
                        )

                        if (isOwner) {
                            RailActionButton(
                                icon = Icons.Filled.Videocam,
                                tint = EmeraldVerified,
                                label = "كاميرتي",
                                onClick = onOpenBroadcasterCamera,
                                testTag = "live_rail_my_camera_button",
                            )
                        }

                        // Bottom spinning/rounded Seller Product Disc (opens Stream Products!)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1E1E22))
                                .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                                .clickable(onClick = onOpenRightProducts)
                                .testTag("live_rail_products_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ShoppingBag,
                                contentDescription = s.productsLabel,
                                tint = TikTokCyan,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                // Expandable Live Chat Input Bar (clean TikTok style, only visible when tapped!)
                AnimatedVisibility(visible = showChatComposer) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TextField(
                            value = chatDraft,
                            onValueChange = { if (it.length <= 240) chatDraft = it },
                            placeholder = {
                                Text(
                                    text = s.chatPlaceholder,
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.7f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(999.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Black.copy(alpha = 0.78f),
                                unfocusedContainerColor = Color.Black.copy(alpha = 0.62f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("live_chat_input"),
                        )
                        IconButton(
                            onClick = {
                                if (chatDraft.isNotBlank()) {
                                    onSendChat(chatDraft)
                                    chatDraft = ""
                                }
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(TikTokPink)
                                .testTag("live_chat_send_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "إرسال رسالة",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RailActionButton(
    icon: ImageVector,
    tint: Color,
    label: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(32.dp),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
        )
    }
}

