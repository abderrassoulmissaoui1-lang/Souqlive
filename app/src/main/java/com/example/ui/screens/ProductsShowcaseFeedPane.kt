package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppCatalog
import com.example.data.model.LiveStream
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.data.security.SecurityUtils
import com.example.ui.components.ClickableLiveNowBadge
import com.example.ui.components.ProductImageView
import com.example.ui.components.TikTokPrimaryButton
import com.example.ui.components.VerifiedSellerBadge
import com.example.ui.components.tikTokFilterChipColors
import com.example.ui.components.tikTokTextFieldColors
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TikTokBgLight
import com.example.ui.theme.TikTokDivider
import com.example.ui.theme.TikTokInk
import com.example.ui.theme.TikTokInkMuted
import com.example.ui.theme.TikTokInkSecondary
import com.example.ui.theme.TikTokInputBg
import com.example.ui.theme.TikTokPink
import com.example.ui.theme.TikTokSurfaceWhite
import com.example.ui.theme.WhatsAppGreen

private enum class ProductSortOrder(val labelAr: String) {
    DEFAULT("الأقرب"),
    PRICE_LOW("الأقل ثمناً"),
    PRICE_HIGH("الأعلى ثمناً"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsShowcaseFeedPane(
    catalogItems: List<Pair<LiveStream, Product>>,
    favoriteIds: Set<String>,
    allCategories: List<ProductCategory> = AppCatalog.defaultProductCategories,
    distanceLabelFor: (LiveStream) -> String?,
    distanceKmFor: (LiveStream) -> Double? = { null },
    searchFocusTrigger: Int = 0,
    onToggleFavorite: (String) -> Unit,
    onOpenStream: (LiveStream) -> Unit,
    onOrderProduct: (LiveStream, Product, String, String) -> Unit,
    onShareProduct: (LiveStream, Product) -> Unit,
    onOpenSellerStudio: () -> Unit = {},
    onOpenGoLive: () -> Unit = {},
    onManageCategories: () -> Unit = {},
    onNotify: (String) -> Unit,
) {
    val context = LocalContext.current
    val appLanguage = LocalAppLanguage.current
    var searchQuery by remember { mutableStateOf("") }
    // Two-level category state: "ALL" | "FAV" | parentCategory.id
    var selectedMainKey by remember { mutableStateOf("ALL") }
    var selectedSubId by remember { mutableStateOf<String?>(null) }
    var sortOrder by remember { mutableStateOf(ProductSortOrder.DEFAULT) }
    var showShareOrLiveChoiceSheet by remember { mutableStateOf(false) }
    val searchFocusRequester = remember { FocusRequester() }

    LaunchedEffect(searchFocusTrigger) {
        if (searchFocusTrigger > 0) {
            runCatching { searchFocusRequester.requestFocus() }
        }
    }

    val mainCategories = remember(allCategories) {
        allCategories.filter { it.parent_id.isNullOrBlank() }
    }
    val selectedParent = remember(mainCategories, selectedMainKey) {
        mainCategories.firstOrNull { it.id == selectedMainKey }
    }
    val subCategories = remember(allCategories, selectedParent) {
        if (selectedParent == null) emptyList()
        else allCategories.filter { it.parent_id == selectedParent.id }
    }
    val selectedSub = remember(subCategories, selectedSubId) {
        subCategories.firstOrNull { it.id == selectedSubId }
    }

    // Reset stale selection if user deleted the selected category in CategoryManager
    LaunchedEffect(mainCategories, subCategories) {
        if (selectedMainKey != "ALL" && selectedMainKey != "FAV" && selectedParent == null) {
            selectedMainKey = "ALL"
            selectedSubId = null
        } else if (selectedSubId != null && selectedSub == null) {
            selectedSubId = null
        }
    }

    val filtered = remember(catalogItems, searchQuery, selectedMainKey, selectedParent, selectedSub, allCategories, sortOrder, favoriteIds) {
        val q = searchQuery.trim().lowercase()
        val base = catalogItems.filter { (st, prod) ->
            val matchesCat = when (selectedMainKey) {
                "ALL" -> true
                "FAV" -> prod.id in favoriteIds
                else -> AppCatalog.matchesCategoryFilter(
                    rawProductCategory = prod.category,
                    productName = prod.name,
                    selectedParent = selectedParent,
                    selectedSub = selectedSub,
                    allCategories = allCategories,
                )
            }
            val matchesSearch = q.isEmpty() ||
                prod.name.lowercase().contains(q) ||
                prod.description.lowercase().contains(q) ||
                prod.category.lowercase().contains(q) ||
                st.sellerName.lowercase().contains(q) ||
                st.sellerCity.lowercase().contains(q)
            matchesCat && matchesSearch
        }
        when (sortOrder) {
            ProductSortOrder.DEFAULT -> base.sortedWith(
                compareBy<Pair<LiveStream, Product>> { distanceKmFor(it.first) ?: Double.MAX_VALUE }
                    .thenByDescending { it.first.status == "LIVE" }
            )
            ProductSortOrder.PRICE_LOW -> base.sortedBy { it.second.price }
            ProductSortOrder.PRICE_HIGH -> base.sortedByDescending { it.second.price }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides appLanguage.layoutDirection) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(TikTokSurfaceWhite),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
            ) {
                Spacer(Modifier.height(6.dp))

                // Search bar + Sort button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("ابحث عن منتج أو متجر أو مدينة...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TikTokInkMuted) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "مسح البحث", tint = TikTokInkMuted)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = tikTokTextFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(searchFocusRequester)
                            .testTag("products_feed_search_input"),
                    )

                    Surface(
                        color = TikTokInputBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(0.8.dp, TikTokDivider),
                        modifier = Modifier
                            .height(52.dp)
                            .clickable {
                                val nextIdx = (ProductSortOrder.entries.indexOf(sortOrder) + 1) % ProductSortOrder.entries.size
                                sortOrder = ProductSortOrder.entries[nextIdx]
                            }
                            .testTag("products_feed_sort_btn"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Filled.SwapVert, contentDescription = "ترتيب", tint = TikTokInk, modifier = Modifier.size(18.dp))
                            Text(
                                text = sortOrder.labelAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = TikTokInk,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Level 1: Main Categories Strip (parent_id = null) + Manage button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LazyRow(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(start = 12.dp, end = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item(key = "main_all") {
                            val active = selectedMainKey == "ALL"
                            FilterChip(
                                selected = active,
                                onClick = {
                                    selectedMainKey = "ALL"
                                    selectedSubId = null
                                },
                                label = { Text("الكل", fontWeight = if (active) FontWeight.Bold else FontWeight.Medium) },
                                colors = tikTokFilterChipColors(),
                                border = null,
                                modifier = Modifier.testTag("products_cat_ALL"),
                            )
                        }
                        item(key = "main_fav") {
                            val active = selectedMainKey == "FAV"
                            val countLabel = if (favoriteIds.isNotEmpty()) " (${favoriteIds.size})" else ""
                            FilterChip(
                                selected = active,
                                onClick = {
                                    selectedMainKey = "FAV"
                                    selectedSubId = null
                                },
                                label = { Text("المفضلة$countLabel", fontWeight = if (active) FontWeight.Bold else FontWeight.Medium) },
                                colors = tikTokFilterChipColors(),
                                border = null,
                                modifier = Modifier.testTag("products_cat_FAV"),
                            )
                        }
                        items(mainCategories, key = { it.id }) { parent ->
                            val active = selectedMainKey == parent.id
                            FilterChip(
                                selected = active,
                                onClick = {
                                    selectedMainKey = parent.id
                                    selectedSubId = null
                                },
                                label = { Text(parent.name, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium) },
                                colors = tikTokFilterChipColors(),
                                border = null,
                                modifier = Modifier.testTag("products_cat_${parent.id}"),
                            )
                        }
                    }

                    IconButton(
                        onClick = onManageCategories,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .testTag("products_manage_categories_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = "إدارة التصنيفات الرئيسية والفرعية",
                            tint = TikTokInk,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                // Level 2: Subcategories Strip (appears smoothly right under Level 1 for the selected parent)
                AnimatedVisibility(
                    visible = selectedParent != null && subCategories.isNotEmpty(),
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    Surface(
                        color = TikTokBgLight,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            item(key = "sub_all") {
                                val active = selectedSubId == null
                                Surface(
                                    color = if (active) TikTokInk else TikTokSurfaceWhite,
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(0.8.dp, if (active) TikTokInk else TikTokDivider),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { selectedSubId = null }
                                        .testTag("products_subcat_ALL"),
                                ) {
                                    Text(
                                        text = "الكل",
                                        color = if (active) Color.White else TikTokInkSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                    )
                                }
                            }
                            items(subCategories, key = { it.id }) { sub ->
                                val active = selectedSubId == sub.id
                                Surface(
                                    color = if (active) TikTokPink else TikTokSurfaceWhite,
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(0.8.dp, if (active) TikTokPink else TikTokDivider),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { selectedSubId = sub.id }
                                        .testTag("products_subcat_${sub.id}"),
                                ) {
                                    Text(
                                        text = sub.name,
                                        color = if (active) Color.White else TikTokInk,
                                        fontSize = 12.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                // Product Grid
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 164.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .background(TikTokBgLight)
                        .testTag("products_showcase_grid"),
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = buildString {
                                        if (selectedParent != null) {
                                            append(selectedParent.name)
                                            if (selectedSub != null) append(" • ${selectedSub.name}")
                                        } else if (selectedMainKey == "FAV") {
                                            append("المفضلة")
                                        } else {
                                            append("متجر MissLive")
                                        }
                                        append(" • ${filtered.size} منتج متاح")
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TikTokInk,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "اطلب مباشرة أو شارك منتوجاتك",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TikTokInkMuted,
                                )
                            }
                            Button(
                                onClick = { showShareOrLiveChoiceSheet = true },
                                colors = ButtonDefaults.buttonColors(containerColor = TikTokPink, contentColor = Color.White),
                                shape = RoundedCornerShape(999.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("products_upload_choice_btn"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AddCircle,
                                    contentDescription = "رفع منتج أو بث مباشر",
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "رفع منتج / بث",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    if (filtered.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp, horizontal = 24.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Filled.Storefront, contentDescription = null, tint = TikTokInkMuted, modifier = Modifier.size(52.dp))
                                    Text(
                                        text = if (selectedMainKey == "FAV") "قائمة المفضلة فارغة بعد" else "لا توجد منتجات مطابقة لبحثك",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TikTokInk,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = if (selectedMainKey == "FAV") "اضغط على القلب لحفظ المنتجات التي أعجبتك." else "جرّب كلمة بحث أخرى أو اختر «الكل».",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TikTokInkMuted,
                                    )
                                }
                            }
                        }
                    } else {
                        items(filtered, key = { (_, p) -> "${p.streamId}_${p.id}" }) { (stream, product) ->
                            val isFav = product.id in favoriteIds
                            val isOwnerLive = stream.status == "LIVE"
                            val symbol = AppCatalog.currencySymbol(product.currency)
                            val distanceText = distanceLabelFor(stream)
                            val defaultColor = product.colors.firstOrNull() ?: "أسود"
                            val defaultSize = product.sizes.firstOrNull() ?: "موحد"

                            Surface(
                                color = TikTokSurfaceWhite,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    width = if (isOwnerLive) 1.4.dp else 0.8.dp,
                                    color = if (isOwnerLive) TikTokPink else TikTokDivider,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenStream(stream) }
                                    .testTag("catalog_product_card_${product.id}"),
                            ) {
                                Column {
                                    // Product Image with LIVE badge + favorite + share + price
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1.0f)
                                            .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)),
                                    ) {
                                        ProductImageView(
                                            product = product,
                                            fallbackCoverKey = stream.coverKey,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        colorStops = arrayOf(
                                                            0.0f to Color.Transparent,
                                                            0.62f to Color.Transparent,
                                                            1.0f to ObsidianBg.copy(alpha = 0.65f),
                                                        )
                                                    )
                                                )
                                        )

                                        // Pulsing clickable LIVE badge when product owner is broadcasting
                                        if (isOwnerLive) {
                                            ClickableLiveNowBadge(
                                                label = "مباشر الآن",
                                                onClick = { onOpenStream(stream) },
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(4.dp)
                                                    .testTag("catalog_live_badge_${product.id}"),
                                            )
                                        }

                                        // Favorite button (48.dp touch target)
                                        IconButton(
                                            onClick = { onToggleFavorite(product.id) },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(2.dp)
                                                .size(48.dp)
                                                .testTag("catalog_fav_${product.id}"),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White.copy(alpha = 0.90f)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                                    contentDescription = if (isFav) "إزالة من المفضلة" else "إضافة للمفضلة",
                                                    tint = if (isFav) TikTokPink else TikTokInk,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }

                                        // Price Badge bottom start
                                        Surface(
                                            color = TikTokPink,
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(8.dp),
                                        ) {
                                            Text(
                                                text = "${product.price.toInt()} $symbol",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            )
                                        }

                                        // Share product icon bottom end -> opens social + multi-select friends sheet
                                        IconButton(
                                            onClick = { onShareProduct(stream, product) },
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .size(48.dp)
                                                .testTag("catalog_share_${product.id}"),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White.copy(alpha = 0.90f)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Share,
                                                    contentDescription = "مشاركة المنتج",
                                                    tint = TikTokInk,
                                                    modifier = Modifier.size(15.dp),
                                                )
                                            }
                                        }
                                    }

                                    // Info body
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Text(
                                            text = product.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TikTokInk,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Text(
                                                text = stream.sellerName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TikTokInkSecondary,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false),
                                            )
                                            if (stream.sellerVerified) {
                                                VerifiedSellerBadge()
                                            }
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = EmeraldVerified, modifier = Modifier.size(13.dp))
                                            Text(
                                                text = buildString {
                                                    append(stream.sellerCity)
                                                    if (!distanceText.isNullOrBlank()) append(" • $distanceText")
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                                color = TikTokInkMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            TikTokPrimaryButton(
                                                text = "اطلب",
                                                icon = Icons.Filled.ShoppingCartCheckout,
                                                enabled = product.stockQuantity > 0,
                                                height = 48.dp,
                                                onClick = { onOrderProduct(stream, product, defaultColor, defaultSize) },
                                                modifier = Modifier.weight(1f),
                                                testTag = "catalog_order_${product.id}",
                                            )
                                            IconButton(
                                                onClick = {
                                                    if (stream.whatsappNumber.isBlank()) {
                                                        onNotify("استخدم زر «اطلب» للطلب المباشر داخل التطبيق.")
                                                    } else {
                                                        val msg = "مرحباً! أريد طلب: ${product.name} (${product.price.toInt()} $symbol)"
                                                        val ok = SecurityUtils.openWhatsApp(context, stream.whatsappNumber, msg)
                                                        if (!ok) onNotify("تعذر فتح واتساب.")
                                                    }
                                                },
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(WhatsAppGreen.copy(alpha = 0.14f)),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                                    contentDescription = "طلب عبر واتساب",
                                                    tint = WhatsAppGreen,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Spacer(Modifier.height(18.dp))
                    }
                }
            }
        }
    }

    if (showShareOrLiveChoiceSheet) {
        val choiceSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showShareOrLiveChoiceSheet = false },
            sheetState = choiceSheetState,
            containerColor = TikTokSurfaceWhite,
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "شارك منتوجاتك أو افتح بثاً مباشراً",
                        style = MaterialTheme.typography.titleLarge,
                        color = TikTokInk,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "اختر الطريقة التي تناسبك لعرض منتوجاتك للزبناء:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TikTokInkMuted,
                    )

                    Surface(
                        color = TikTokInputBg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, TikTokPink.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showShareOrLiveChoiceSheet = false
                                onOpenSellerStudio()
                            }
                            .testTag("products_choice_upload_btn"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(TikTokPink.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AddPhotoAlternate,
                                    contentDescription = "رفع ومشاركة منتوجاتك",
                                    tint = TikTokPink,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "رفع ومشاركة منتوجاتي",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TikTokInk,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "أضف صوراً وأسعاراً لمنتوجاتك وشاركها مباشرة مع الزبناء",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TikTokInkMuted,
                                )
                            }
                        }
                    }

                    Surface(
                        color = TikTokInputBg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, EmeraldVerified.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showShareOrLiveChoiceSheet = false
                                onOpenGoLive()
                            }
                            .testTag("products_choice_golive_btn"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(EmeraldVerified.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Podcasts,
                                    contentDescription = "بدء بث مباشر الآن",
                                    tint = EmeraldVerified,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "بدء بث مباشر الآن",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TikTokInk,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "افتح الكاميرا واعرض منتوجاتك مباشرة للزبناء القريبين منك",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TikTokInkMuted,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}
