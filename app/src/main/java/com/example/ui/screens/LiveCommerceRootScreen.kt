package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Chat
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
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.MoroccanFlagView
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
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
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

    var showZellijSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(1900)
        showZellijSplash = false
    }

    LaunchedEffect(showZellijSplash) {
        if (!showZellijSplash) {
            if (!hasCameraPerm || !hasAudioPerm || !hasLocationPerm) {
                requestAllPermissions()
            } else {
                refreshGpsLocation()
            }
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
    var activeBroadcasterStream by remember { mutableStateOf<LiveStream?>(null) }

    // Immediately launch nested 4-step Merchant KYC Wizard after Google Sign-In as a merchant
    LaunchedEffect(openMerchantWizardOnStart, viewModel.isSignedIn) {
        if (openMerchantWizardOnStart && viewModel.isSignedIn) {
            showZellijSplash = false
            kycMandatoryNotice = true
            showKycSheet = true
            onMerchantWizardConsumed()
        }
    }

    val promptSignInInSettings: (String) -> Unit = { msg ->
        scope.launch {
            horizontalPagerState.animateScrollToPage(0)
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Mandatory merchant verification gate before launching any broadcast
    val attemptGoLive: () -> Unit = {
        if (!viewModel.isSignedIn) {
            promptSignInInSettings("سجّل الدخول كتاجر بحساب Google من الإعدادات لتوثيق هويتك وبدء بث مباشر.")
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

    // System back button returns to Center Live Feed (Page 1) if on Left or Right panel
    BackHandler(enabled = horizontalPagerState.currentPage != 1) {
        scope.launch { horizontalPagerState.animateScrollToPage(1) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = ObsidianBg,
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { _ ->
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                HorizontalPager(
                    state = horizontalPagerState,
                    beyondViewportPageCount = 1,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianBg)
                        .testTag("main_horizontal_pager"),
                ) { page ->
                    when (page) {
                        0 -> LeftSettingsRatingsPanel(
                            friends = friends,
                            userProfile = userProfile,
                            sellerKyc = sellerKyc,
                            userLocation = userLocation,
                            hasCameraPermission = hasCameraPerm,
                            hasAudioPermission = hasAudioPerm,
                            hasLocationPermission = hasLocationPerm,
                            isSignedIn = viewModel.isSignedIn,
                            currentUserEmail = viewModel.currentUserEmail,
                            fallbackUserName = viewModel.currentUserName,
                            isBusy = isBusy,
                            buyerOrderCount = buyerOrders.size,
                            sellerOrderCount = sellerOrders.size,
                            savedBroadcastCount = savedBroadcasts.size,
                            onBackToLive = { scope.launch { horizontalPagerState.animateScrollToPage(1) } },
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
                            onOpenGoLive = attemptGoLive,
                            onOpenSellerStudio = {
                                if (!viewModel.isSignedIn) {
                                    promptSignInInSettings("سجّل الدخول بحساب Google من الإعدادات لإدارة منتجاتك.")
                                } else {
                                    showSellerStudioSheet = true
                                }
                            },
                            onOpenKyc = {
                                if (!viewModel.isSignedIn) {
                                    promptSignInInSettings("سجّل الدخول كتاجر بحساب Google من الإعدادات لتوثيق هويتك.")
                                } else {
                                    kycMandatoryNotice = false
                                    showKycSheet = true
                                }
                            },
                            onOpenOrders = {
                                if (!viewModel.isSignedIn) {
                                    promptSignInInSettings("سجّل الدخول بحساب Google من الإعدادات لعرض طلباتك ومبيعاتك.")
                                } else {
                                    showOrdersSheet = true
                                }
                            },
                            onOpenSavedArchive = {
                                if (!viewModel.isSignedIn) {
                                    promptSignInInSettings("سجّل الدخول بحساب Google من الإعدادات لعرض بثوثك المحفوظة ومقاطعك.")
                                } else {
                                    showSavedBroadcastsSheet = true
                                }
                            },
                            onSaveProfile = { name, city, country, wa, deliv, fee, cur, role, lat, lng ->
                                viewModel.saveProfile(name, city, country, wa, deliv, fee, cur, role, lat, lng)
                            },
                            onSelectLanguage = onSelectLanguage,
                            onRequestMerchantSignIn = onRequestMerchantWizardOnAuth,
                            onAuthSuccess = { asMerchant ->
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (asMerchant) {
                                            "مرحباً أيها التاجر! أكمل خطوات تأكيد الهوية والموقع."
                                        } else {
                                            "مرحباً بك كزائر! تم تسجيل الدخول بحساب Google بنجاح."
                                        }
                                    )
                                }
                            },
                            onSignOut = {
                                signOutUser(credentialManager, scope)
                            },
                        )

                        1 -> VerticalLiveFeedPane(
                            streams = streams,
                            currentUserId = viewModel.currentUserId,
                            friendIds = friendIds,
                            activeProducts = activeProducts,
                            activeMessages = activeMessages,
                            localLikes = localLikes,
                            distanceLabelFor = viewModel::distanceLabelFor,
                            onActiveStreamChanged = viewModel::selectActiveStream,
                            onOpenLeftSettings = { scope.launch { horizontalPagerState.animateScrollToPage(0) } },
                            onOpenRightProducts = { scope.launch { horizontalPagerState.animateScrollToPage(2) } },
                            onOpenRatings = { st ->
                                viewModel.selectActiveStream(st)
                                showRatingsSheet = true
                            },
                            onShareStream = { st -> shareStreamTarget = st },
                            onOpenGoLive = attemptGoLive,
                            onAddOrRemoveFriend = { st ->
                                if (!viewModel.isSignedIn) {
                                    promptSignInInSettings("سجّل الدخول بحساب Google من الإعدادات لإضافة الأصدقاء.")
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
                            onLike = viewModel::sendLike,
                            onSendChat = viewModel::sendChat,
                            onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        )

                    2 -> RightProductsPanel(
                        stream = selectedStream,
                        products = activeProducts,
                        onBackToLive = { scope.launch { horizontalPagerState.animateScrollToPage(1) } },
                        onOrderProduct = { product, color, size ->
                            checkoutTarget = CheckoutTarget(selectedStream, product, color, size)
                        },
                        onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                    )
                }
            }
        }

        // Full-screen Moroccan Zellij splash overlay on app launch
        ZellijSplashOverlay(
            visible = showZellijSplash,
            onSkip = { showZellijSplash = false },
        )
    }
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
            onAddProduct = { streamId, name, desc, cat, price, cur, stock, colors, sizes, deliv ->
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
                )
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
    currentUserId: String,
    friendIds: Set<String>,
    activeProducts: List<Product>,
    activeMessages: List<ChatMessage>,
    localLikes: Map<String, Long>,
    distanceLabelFor: (LiveStream) -> String?,
    onActiveStreamChanged: (LiveStream) -> Unit,
    onOpenLeftSettings: () -> Unit,
    onOpenRightProducts: () -> Unit,
    onOpenRatings: (LiveStream) -> Unit,
    onShareStream: (LiveStream) -> Unit,
    onOpenGoLive: () -> Unit,
    onAddOrRemoveFriend: (LiveStream) -> Unit,
    onOpenBroadcasterCamera: (LiveStream) -> Unit,
    onLike: (LiveStream) -> Unit,
    onSendChat: (LiveStream, String) -> Unit,
    onNotify: (String) -> Unit,
) {
    val verticalPagerState = rememberPagerState(initialPage = 0, pageCount = { streams.size })

    LaunchedEffect(verticalPagerState, streams) {
        snapshotFlow { verticalPagerState.currentPage }.collect { idx ->
            streams.getOrNull(idx)?.let(onActiveStreamChanged)
        }
    }

    VerticalPager(
        state = verticalPagerState,
        modifier = Modifier
            .fillMaxSize()
            .testTag("vertical_live_pager"),
    ) { page ->
        val stream = streams[page]
        LiveStreamFullScreenCard(
            stream = stream,
            isOwner = stream.sellerId == currentUserId && !stream.previewOnly,
            isFriend = stream.sellerId in friendIds,
            distanceLabel = distanceLabelFor(stream),
            featuredProduct = activeProducts.firstOrNull(),
            productCount = activeProducts.size,
            chatMessages = activeMessages,
            likeCount = localLikes[stream.id] ?: stream.likeCount,
            onOpenLeftSettings = onOpenLeftSettings,
            onOpenRightProducts = onOpenRightProducts,
            onOpenRatings = { onOpenRatings(stream) },
            onShareStream = { onShareStream(stream) },
            onOpenGoLive = onOpenGoLive,
            onAddOrRemoveFriend = { onAddOrRemoveFriend(stream) },
            onOpenBroadcasterCamera = { onOpenBroadcasterCamera(stream) },
            onLike = { onLike(stream) },
            onSendChat = { text -> onSendChat(stream, text) },
            onNotify = onNotify,
        )
    }
}

@Composable
private fun LiveStreamFullScreenCard(
    stream: LiveStream,
    isOwner: Boolean,
    isFriend: Boolean,
    distanceLabel: String?,
    featuredProduct: Product?,
    productCount: Int,
    chatMessages: List<ChatMessage>,
    likeCount: Long,
    onOpenLeftSettings: () -> Unit,
    onOpenRightProducts: () -> Unit,
    onOpenRatings: () -> Unit,
    onShareStream: () -> Unit,
    onOpenGoLive: () -> Unit,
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
    var showHeartBurst by remember { mutableStateOf(false) }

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

        // Cinematic dark vignette gradients for crisp text contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to ObsidianBg.copy(alpha = 0.72f),
                            0.22f to Color.Transparent,
                            0.52f to ObsidianBg.copy(alpha = 0.15f),
                            0.80f to ObsidianBg.copy(alpha = 0.80f),
                            1.0f to ObsidianBg.copy(alpha = 0.96f),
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
                tint = CoralPrimary,
                modifier = Modifier.size(110.dp),
            )
        }

        // Top Bar — KEEP in LTR positions so LEFT icon opens Left Panel and RIGHT icon opens Right Products!
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .align(Alignment.TopCenter),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // LEFT edge: App Settings (Glass pill)
                    Surface(
                        color = ObsidianBg.copy(alpha = 0.44f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, glassBorderBrush(GoldAccent)),
                        modifier = Modifier
                            .clickable(onClick = onOpenLeftSettings)
                            .testTag("edge_open_left_settings_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = s.settingsTitle,
                                tint = GoldAccent,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = s.settingsTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                            )
                        }
                    }

                    // CENTER: Moroccan flag + LIVE pill + viewer count
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        MoroccanFlagView(modifier = Modifier.size(width = 22.dp, height = 15.dp))
                        LivePulseBadge(previewOnly = stream.previewOnly)
                        Surface(
                            color = ObsidianBg.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RemoveRedEye,
                                    contentDescription = "عدد المشاهدين",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "${stream.viewerCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                )
                            }
                        }
                    }

                    // RIGHT edge: Stream Products (Swipe Right -> Left)
                    Surface(
                        color = CoralPrimary.copy(alpha = 0.90f),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .clickable(onClick = onOpenRightProducts)
                            .testTag("edge_open_right_products_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Text(
                                text = "${s.productsLabel} ($productCount)",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                            )
                            Icon(
                                imageVector = Icons.Filled.ShoppingBag,
                                contentDescription = s.productsLabel,
                                tint = TextPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                // Compact glass gesture cue pill
                Surface(
                    color = ObsidianBg.copy(alpha = 0.38f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, glassBorderBrush()),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SwipeVertical,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = s.gestureCue,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary.copy(alpha = 0.92f),
                        )
                    }
                }
            }
        }

        // Bottom Content Area (Dynamic RTL / LTR based on chosen language)
        CompositionLocalProvider(LocalLayoutDirection provides appLanguage.layoutDirection) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Main Info + Chat overlay
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        // Latest live chat messages
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            chatMessages.takeLast(3).forEach { msg ->
                                Surface(
                                    color = if (msg.sellerMessage) {
                                        CoralPrimary.copy(alpha = 0.36f)
                                    } else {
                                        ObsidianBg.copy(alpha = 0.56f)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                ) {
                                    Text(
                                        text = "${msg.senderName}: ${msg.text}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }

                        // Seller Identity + City + Category
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(CoralPrimary)
                                    .border(1.5.dp, GoldAccent, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stream.sellerName.take(1),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = stream.sellerName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (stream.sellerVerified) {
                                        VerifiedSellerBadge()
                                    }
                                    if (!isOwner) {
                                        Surface(
                                            color = if (isFriend) EmeraldVerified.copy(alpha = 0.25f) else CoralPrimary.copy(alpha = 0.85f),
                                            shape = RoundedCornerShape(999.dp),
                                            border = BorderStroke(
                                                1.dp,
                                                if (isFriend) EmeraldVerified else CoralPrimary,
                                            ),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clickable(onClick = onAddOrRemoveFriend)
                                                .testTag("add_friend_button_${stream.id}"),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                            ) {
                                                Icon(
                                                    imageVector = if (isFriend) Icons.Filled.Check else Icons.Filled.PersonAdd,
                                                    contentDescription = if (isFriend) s.friendLabel else s.addFriendLabel,
                                                    tint = if (isFriend) EmeraldVerified else TextPrimary,
                                                    modifier = Modifier.size(12.dp),
                                                )
                                                Text(
                                                    text = if (isFriend) s.friendLabel else s.addFriendLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextPrimary,
                                                )
                                            }
                                        }
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = buildString {
                                            append("${stream.sellerCity} • ${stream.category}")
                                            if (!distanceLabel.isNullOrBlank()) append(" • $distanceLabel")
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        Text(
                            text = stream.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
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
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldVerified,
                                )
                            }
                        }
                    }

                    // TikTok-style side action rail
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        RailActionButton(
                            icon = Icons.Filled.Favorite,
                            tint = CoralPrimary,
                            label = "$likeCount",
                            onClick = onLike,
                            testTag = "live_like_button",
                        )
                        RailActionButton(
                            icon = Icons.Filled.ShoppingBag,
                            tint = GoldAccent,
                            label = s.productsLabel,
                            onClick = onOpenRightProducts,
                            testTag = "live_rail_products_button",
                        )
                        RailActionButton(
                            icon = Icons.Filled.Star,
                            tint = GoldAccent,
                            label = s.ratingsLabel,
                            onClick = onOpenRatings,
                            testTag = "live_rail_ratings_button",
                        )
                        RailActionButton(
                            icon = Icons.Filled.Share,
                            tint = TextPrimary,
                            label = s.shareLabel,
                            onClick = onShareStream,
                            testTag = "live_rail_share_button",
                        )
                        RailActionButton(
                            icon = Icons.Filled.Chat,
                            tint = WhatsAppGreen,
                            label = s.whatsappLabel,
                            onClick = {
                                if (stream.whatsappNumber.isBlank()) {
                                    onNotify("استخدم الدردشة المباشرة أو أضف رقمك من الإعدادات عند فتح بثك الخاص.")
                                } else {
                                    SecurityUtils.openWhatsApp(
                                        context,
                                        stream.whatsappNumber,
                                        "مرحباً، أشاهد بثك المباشر: ${stream.title}",
                                    )
                                }
                            },
                            testTag = "live_rail_whatsapp_button",
                        )
                        if (isOwner) {
                            RailActionButton(
                                icon = Icons.Filled.Videocam,
                                tint = EmeraldVerified,
                                label = s.myCameraLabel,
                                onClick = onOpenBroadcasterCamera,
                                testTag = "live_rail_my_camera_button",
                            )
                        }
                        RailActionButton(
                            icon = Icons.Filled.AddCircle,
                            tint = TextPrimary,
                            label = s.newLiveLabel,
                            onClick = onOpenGoLive,
                            testTag = "live_rail_go_live_button",
                        )
                    }
                }

                // Pinned Featured Product Card (Frosted Glass)
                if (featuredProduct != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassPanel(shape = RoundedCornerShape(18.dp), accent = GoldAccent, topAlpha = 0.62f, bottomAlpha = 0.44f)
                            .clickable(onClick = onOpenRightProducts)
                            .testTag("pinned_product_card"),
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
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CoralPrimary.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ShoppingBag,
                                        contentDescription = null,
                                        tint = CoralPrimary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Column {
                                    Text(
                                        text = featuredProduct.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${featuredProduct.price.toInt()} ${AppCatalog.currencySymbol(featuredProduct.currency)} • ${featuredProduct.colors.size} ألوان • ${featuredProduct.sizes.size} مقاسات",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldAccent,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                            Surface(
                                color = CoralPrimary,
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(
                                    text = s.viewAllLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }

                // Live Chat Composer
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
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(999.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = ObsidianBg.copy(alpha = 0.78f),
                            unfocusedContainerColor = ObsidianBg.copy(alpha = 0.68f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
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
                            .background(CoralPrimary)
                            .testTag("live_chat_send_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "إرسال رسالة",
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp),
                        )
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
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .glassPanel(shape = CircleShape, accent = tint, topAlpha = 0.48f, bottomAlpha = 0.30f),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(23.dp),
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary,
        )
    }
}
