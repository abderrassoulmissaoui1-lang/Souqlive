package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.AppCatalog
import com.example.data.model.LiveStream
import com.example.data.model.Product
import com.example.data.model.SavedBroadcast
import com.example.ui.components.ProductImageView
import com.example.ui.components.coverDrawableFor
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokDivider
import com.example.ui.theme.TikTokInk
import com.example.ui.theme.TikTokInkMuted
import com.example.ui.theme.TikTokInputBg
import com.example.ui.theme.TikTokPink
import com.example.ui.theme.TikTokSurfaceWhite
import java.io.File

private enum class ProfileContentTab { MY_ITEMS, PRIVATE_SAVED, FAVORITES, LIKED }

/**
 * Exact TikTok-matching Profile Screen (both logged-out & logged-in states).
 * Supports profile avatar editing & account background cover for both customers and sellers.
 */
@Composable
fun TikTokProfileTab(
    isSignedIn: Boolean,
    displayName: String,
    handle: String,
    bio: String,
    accountRole: String = "BUYER",
    avatarFile: File? = null,
    bannerFile: File? = null,
    friendsCount: Int,
    ordersCount: Int,
    totalLikes: Long,
    myStreams: List<LiveStream>,
    myProducts: List<Product>,
    savedBroadcasts: List<SavedBroadcast>,
    favoriteProducts: List<Pair<LiveStream, Product>>,
    likedStreams: List<LiveStream>,
    onOpenSettings: () -> Unit,
    onSignInClick: () -> Unit,
    onOpenCreateLive: () -> Unit,
    onOpenSellerStudio: () -> Unit,
    onOpenSavedArchive: () -> Unit,
    onOpenFriends: () -> Unit,
    onExploreLiveClick: () -> Unit,
    onOpenStream: (LiveStream) -> Unit,
    onSaveNickname: (String) -> Unit,
    onSaveBio: (String) -> Unit,
    onUpdateAvatar: (Uri) -> Unit = {},
    onUpdateBanner: (Uri) -> Unit = {},
    onClearBanner: () -> Unit = {},
    walletCoins: Long = com.example.data.model.WalletDefaults.STARTER_COINS,
    onLockedWalletClick: () -> Unit = {},
    onLockedPromoteClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(ProfileContentTab.MY_ITEMS) }
    var showBioDialog by remember { mutableStateOf(false) }
    var showEditNameDialog by remember { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) onUpdateAvatar(uri)
    }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) onUpdateBanner(uri)
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(TikTokSurfaceWhite)
                .statusBarsPadding(),
        ) {
            if (!isSignedIn) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = "الملف الشخصي",
                        color = TikTokInk,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.Center),
                    )
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .testTag("profile_settings_menu_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Menu,
                            contentDescription = "الإعدادات والخصوصية",
                            tint = TikTokInk,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
                HorizontalDivider(thickness = 0.6.dp, color = TikTokDivider)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PersonOutline,
                        contentDescription = null,
                        tint = TikTokInkMuted.copy(alpha = 0.65f),
                        modifier = Modifier.size(92.dp),
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "تسجيل الدخول إلى حساب موجود",
                        color = TikTokInkMuted,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(22.dp))
                    Button(
                        onClick = onSignInClick,
                        colors = ButtonDefaults.buttonColors(containerColor = TikTokPink, contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.76f)
                            .height(48.dp)
                            .testTag("profile_login_button"),
                    ) {
                        Text(
                            text = "تسجيل الدخول",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            } else {
                // Logged-in Profile Header with customizable backdrop & avatar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = onOpenFriends,
                        modifier = Modifier.testTag("profile_add_friends_btn"),
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = Icons.Filled.PersonAdd,
                                contentDescription = "الأصدقاء",
                                tint = TikTokInk,
                                modifier = Modifier.size(24.dp),
                            )
                            if (friendsCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = 6.dp, y = (-4).dp)
                                        .clip(CircleShape)
                                        .background(TikTokPink)
                                        .padding(horizontal = 4.dp, vertical = 1.dp),
                                ) {
                                    Text(
                                        text = "$friendsCount",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        color = TikTokInputBg,
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = if (accountRole == "SELLER") "حساب تاجر / متجر" else "حساب زبون",
                            color = TikTokInkMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        android.content.Intent.EXTRA_TEXT,
                                        "تابع حسابي على MissLive التجارة مباشرة: $displayName ($handle)",
                                    )
                                }
                                context.startActivity(android.content.Intent.createChooser(sendIntent, "مشاركة الحساب"))
                            },
                            modifier = Modifier.testTag("profile_share_btn"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = "مشاركة الحساب",
                                tint = TikTokInk,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("profile_settings_menu_btn"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = "الإعدادات والخصوصية",
                                tint = TikTokInk,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                }

                // Centered Avatar + Background Banner Showcase below Profile Picture
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        color = TikTokSurfaceWhite,
                        shape = RoundedCornerShape(14.dp),
                        shadowElevation = 4.dp,
                        border = BorderStroke(0.6.dp, TikTokDivider),
                        modifier = Modifier
                            .offset(y = 8.dp)
                            .clickable { showBioDialog = true },
                    ) {
                        Text(
                            text = if (bio.isNotBlank()) bio.take(28) else "هل لديك أفكار؟",
                            color = TikTokInkMuted,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }

                    // Editable Circular Profile Avatar (for Customer or Store Owner)
                    Box(modifier = Modifier.size(96.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(Color(0xFFE67E22))
                                .border(2.dp, TikTokSurfaceWhite, CircleShape)
                                .clickable {
                                    avatarPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("profile_edit_avatar_btn"),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (avatarFile != null) {
                                AsyncImage(
                                    model = avatarFile,
                                    contentDescription = "صورة البروفيل",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Text(
                                    text = displayName.trim().take(1).uppercase().ifBlank { "M" },
                                    color = Color.White,
                                    fontSize = 40.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        // Cyan "+" live quick-start badge on BottomStart
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .minimumInteractiveComponentSize()
                                .offset(x = 2.dp, y = (-2).dp)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(TikTokCyan)
                                .border(2.dp, TikTokSurfaceWhite, CircleShape)
                                .clickable(onClick = onOpenCreateLive),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "بدء بث مباشر",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        // Camera edit badge on BottomEnd to change profile photo
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .minimumInteractiveComponentSize()
                                .offset(x = (-2).dp, y = (-2).dp)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(TikTokPink)
                                .border(2.dp, TikTokSurfaceWhite, CircleShape)
                                .clickable {
                                    avatarPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CameraAlt,
                                contentDescription = "تعديل صورة البروفيل",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Dedicated Account Background Banner Section directly under Profile Picture
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(if (bannerFile != null) 88.dp else 54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(TikTokInputBg)
                            .border(0.8.dp, TikTokDivider, RoundedCornerShape(14.dp))
                            .clickable {
                                bannerPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("profile_edit_cover_btn"),
                    ) {
                        if (bannerFile != null) {
                            AsyncImage(
                                model = bannerFile,
                                contentDescription = "خلفية الحساب",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color.Black.copy(alpha = 0.55f),
                                                Color.Black.copy(alpha = 0.20f),
                                            )
                                        )
                                    ),
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Wallpaper,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "تغيير خلفية الحساب",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                IconButton(
                                    onClick = onClearBanner,
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.55f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "إزالة الخلفية",
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp),
                                        )
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AddPhotoAlternate,
                                    contentDescription = "إضافة خلفية للحساب",
                                    tint = TikTokPink,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "إضافة خلفية لحسابك أسفل الصورة الشخصية",
                                    color = TikTokInk,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    // Display Name + Edit Pencil
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = displayName.ifBlank { "مستخدم MissLive" },
                            color = TikTokInk,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Surface(
                            color = TikTokInputBg,
                            shape = CircleShape,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .clickable { showEditNameDialog = true }
                                .testTag("profile_edit_name_btn"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "تعديل الاسم",
                                    tint = TikTokInk,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = handle.ifBlank { "@misslive.user" },
                        color = TikTokInkMuted,
                        fontSize = 13.sp,
                    )

                    Spacer(Modifier.height(12.dp))
                    // 3 Stats Columns: أتابعه | متابع | تسجيلات الإعجاب
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ProfileStatColumn(count = "$friendsCount", label = "أتابعه", onClick = onOpenFriends)
                        Box(modifier = Modifier.width(1.dp).height(20.dp).background(TikTokDivider))
                        ProfileStatColumn(count = "$ordersCount", label = "متابع / طلب", onClick = onOpenSellerStudio)
                        Box(modifier = Modifier.width(1.dp).height(20.dp).background(TikTokDivider))
                        ProfileStatColumn(count = "$totalLikes", label = "تسجيلات الإعجاب", onClick = { activeTab = ProfileContentTab.LIKED })
                    }

                    Spacer(Modifier.height(10.dp))
                    // Bio Pill button
                    Surface(
                        color = TikTokInputBg,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .clickable { showBioDialog = true }
                            .testTag("profile_bio_button"),
                    ) {
                        Text(
                            text = if (bio.isBlank()) "+ إضافة سيرة ذاتية" else bio,
                            color = TikTokInk,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    // Locked Wallet (30 starter coins) & Locked Promote button
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        com.example.ui.components.LockedWalletPill(
                            coinBalance = walletCoins,
                            onLockedClick = onLockedWalletClick,
                        )
                        com.example.ui.components.LockedPromoteButton(
                            onLockedClick = onLockedPromoteClick,
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                // 4 Icon Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                ) {
                    ProfileTabIcon(Icons.Filled.GridView, "منشوراتي", activeTab == ProfileContentTab.MY_ITEMS) {
                        activeTab = ProfileContentTab.MY_ITEMS
                    }
                    ProfileTabIcon(Icons.Outlined.Lock, "محفوظات", activeTab == ProfileContentTab.PRIVATE_SAVED) {
                        activeTab = ProfileContentTab.PRIVATE_SAVED
                    }
                    ProfileTabIcon(Icons.Filled.BookmarkBorder, "المفضلة", activeTab == ProfileContentTab.FAVORITES) {
                        activeTab = ProfileContentTab.FAVORITES
                    }
                    ProfileTabIcon(Icons.Filled.FavoriteBorder, "الإعجابات", activeTab == ProfileContentTab.LIKED) {
                        activeTab = ProfileContentTab.LIKED
                    }
                }
                HorizontalDivider(thickness = 0.6.dp, color = TikTokDivider)

                // Tab Content Area
                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    when (activeTab) {
                        ProfileContentTab.MY_ITEMS -> {
                            if (myStreams.isEmpty() && myProducts.isEmpty()) {
                                ProfileEmptyActionState(
                                    icon = Icons.Filled.PhotoLibrary,
                                    message = "شارك بثاً مباشراً أو أضف منتجاتك الآن",
                                    buttonLabel = "تحميل",
                                    onClick = onOpenSellerStudio,
                                )
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(3),
                                    contentPadding = PaddingValues(2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    items(myStreams, key = { "st_${it.id}" }) { st ->
                                        Box(
                                            modifier = Modifier
                                                .aspectRatio(0.76f)
                                                .clickable { onOpenStream(st) },
                                        ) {
                                            Image(
                                                painter = painterResource(coverDrawableFor(st.coverKey)),
                                                contentDescription = st.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                            Surface(
                                                color = TikTokPink,
                                                shape = RoundedCornerShape(4.dp),
                                                modifier = Modifier.align(Alignment.TopStart).padding(4.dp),
                                            ) {
                                                Text(
                                                    text = if (st.status == "LIVE") "مباشر" else "بث",
                                                    color = Color.White,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                    }
                                    items(myProducts, key = { "pr_${it.id}" }) { prod ->
                                        Box(
                                            modifier = Modifier
                                                .aspectRatio(0.76f)
                                                .clickable(onClick = onOpenSellerStudio),
                                        ) {
                                            ProductImageView(
                                                product = prod,
                                                fallbackCoverKey = "fashion",
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                            Surface(
                                                color = Color.Black.copy(alpha = 0.6f),
                                                shape = RoundedCornerShape(4.dp),
                                                modifier = Modifier.align(Alignment.BottomStart).padding(4.dp),
                                            ) {
                                                Text(
                                                    text = "${prod.price.toInt()} ${AppCatalog.currencySymbol(prod.currency)}",
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        ProfileContentTab.PRIVATE_SAVED -> {
                            ProfileEmptyActionState(
                                icon = Icons.Filled.LockOpen,
                                message = if (savedBroadcasts.isEmpty()) "بثوثك المحفوظة ومقاطعك الخاصة ستظهر هنا"
                                else "لديك ${savedBroadcasts.size} بث محفوظ ومقاطع جاهزة للمشاركة",
                                buttonLabel = if (savedBroadcasts.isEmpty()) "بدء بث" else "عرض الأرشيف",
                                onClick = if (savedBroadcasts.isEmpty()) onOpenCreateLive else onOpenSavedArchive,
                            )
                        }

                        ProfileContentTab.FAVORITES -> {
                            if (favoriteProducts.isEmpty()) {
                                ProfileEmptyActionState(
                                    icon = Icons.Filled.BookmarkBorder,
                                    message = "اضغط على القلب فوق أي منتج لحفظه هنا",
                                    buttonLabel = "تصفح المنتجات",
                                    onClick = onExploreLiveClick,
                                )
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(3),
                                    contentPadding = PaddingValues(2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    items(favoriteProducts, key = { it.second.id }) { (st, prod) ->
                                        Box(
                                            modifier = Modifier
                                                .aspectRatio(0.76f)
                                                .clickable { onOpenStream(st) },
                                        ) {
                                            ProductImageView(
                                                product = prod,
                                                fallbackCoverKey = st.coverKey,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                            Surface(
                                                color = Color.Black.copy(alpha = 0.62f),
                                                shape = RoundedCornerShape(4.dp),
                                                modifier = Modifier.align(Alignment.BottomStart).padding(4.dp),
                                            ) {
                                                Text(
                                                    text = "${prod.price.toInt()} ${AppCatalog.currencySymbol(prod.currency)}",
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        ProfileContentTab.LIKED -> {
                            if (likedStreams.isEmpty()) {
                                ProfileEmptyActionState(
                                    icon = Icons.Filled.FavoriteBorder,
                                    message = "البثوث التي أعجبتك ستظهر هنا",
                                    buttonLabel = "العودة للبثوث",
                                    onClick = onExploreLiveClick,
                                )
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(3),
                                    contentPadding = PaddingValues(2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    items(likedStreams, key = { it.id }) { st ->
                                        Box(
                                            modifier = Modifier
                                                .aspectRatio(0.76f)
                                                .clickable { onOpenStream(st) },
                                        ) {
                                            Image(
                                                painter = painterResource(coverDrawableFor(st.coverKey)),
                                                contentDescription = st.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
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

    if (showBioDialog) {
        var draftBio by remember { mutableStateOf(bio) }
        AlertDialog(
            onDismissRequest = { showBioDialog = false },
            containerColor = TikTokSurfaceWhite,
            title = { Text("السيرة الذاتية", color = TikTokInk, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = draftBio,
                    onValueChange = { if (it.length <= 120) draftBio = it },
                    placeholder = { Text("اكتب نبذة قصيرة عنك أو عن متجرك...") },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveBio(draftBio)
                        showBioDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TikTokPink),
                ) { Text("حفظ", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showBioDialog = false }) { Text("إلغاء", color = TikTokInkMuted) }
            },
        )
    }

    if (showEditNameDialog) {
        var draftName by remember { mutableStateOf(displayName) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            containerColor = TikTokSurfaceWhite,
            title = { Text("تعديل اللقب", color = TikTokInk, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { if (it.length <= 30) draftName = it },
                    singleLine = true,
                    placeholder = { Text("اكتب اسمك أو اسم متجرك") },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (draftName.isNotBlank()) onSaveNickname(draftName.trim())
                        showEditNameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TikTokPink),
                ) { Text("حفظ", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) { Text("إلغاء", color = TikTokInkMuted) }
            },
        )
    }
}

@Composable
private fun ProfileStatColumn(count: String, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(text = count, color = TikTokInk, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Text(text = label, color = TikTokInkMuted, fontSize = 12.sp)
    }
}

@Composable
private fun ProfileTabIcon(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(68.dp)
            .clickable(onClick = onClick)
            .padding(top = 8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) TikTokInk else TikTokInkMuted,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .width(42.dp)
                .height(2.dp)
                .background(if (selected) TikTokInk else Color.Transparent),
        )
    }
}

@Composable
private fun ProfileEmptyActionState(
    icon: ImageVector,
    message: String,
    buttonLabel: String,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TikTokInkMuted.copy(alpha = 0.55f),
            modifier = Modifier.size(48.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = message,
            color = TikTokInk,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(containerColor = TikTokPink, contentColor = Color.White),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.height(48.dp),
        ) {
            Text(text = buttonLabel, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 18.dp))
        }
    }
}
