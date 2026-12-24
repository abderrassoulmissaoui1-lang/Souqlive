package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppCatalog
import com.example.data.model.LiveStream
import com.example.data.model.Product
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

@Composable
fun ProductsShowcaseFeedPane(
    catalogItems: List<Pair<LiveStream, Product>>,
    favoriteIds: Set<String>,
    distanceLabelFor: (LiveStream) -> String?,
    onToggleFavorite: (String) -> Unit,
    onOpenStream: (LiveStream) -> Unit,
    onOrderProduct: (LiveStream, Product, String, String) -> Unit,
    onShareProduct: (LiveStream, Product) -> Unit,
    onNotify: (String) -> Unit,
) {
    val context = LocalContext.current
    val appLanguage = LocalAppLanguage.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("الكل") }
    var sortOrder by remember { mutableStateOf(ProductSortOrder.DEFAULT) }

    val categories = remember {
        listOf("الكل", "المفضلة") + AppCatalog.categories
    }

    val filtered = remember(catalogItems, searchQuery, selectedCategory, sortOrder, favoriteIds) {
        val q = searchQuery.trim().lowercase()
        val base = catalogItems.filter { (st, prod) ->
            val matchesCat = when (selectedCategory) {
                "الكل" -> true
                "المفضلة" -> prod.id in favoriteIds
                else -> prod.category == selectedCategory
            }
            val matchesSearch = q.isEmpty() ||
                prod.name.lowercase().contains(q) ||
                prod.description.lowercase().contains(q) ||
                st.sellerName.lowercase().contains(q) ||
                st.sellerCity.lowercase().contains(q)
            matchesCat && matchesSearch
        }
        when (sortOrder) {
            ProductSortOrder.DEFAULT -> base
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

                // Category Chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(categories) { cat ->
                        val active = selectedCategory == cat
                        val countLabel = if (cat == "المفضلة" && favoriteIds.isNotEmpty()) " (${favoriteIds.size})" else ""
                        FilterChip(
                            selected = active,
                            onClick = { selectedCategory = cat },
                            label = { Text("$cat$countLabel", fontWeight = if (active) FontWeight.Bold else FontWeight.Medium) },
                            colors = tikTokFilterChipColors(),
                            border = null,
                            modifier = Modifier.testTag("products_cat_$cat"),
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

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
                            Text(
                                text = "متجر MissLive • ${filtered.size} منتج متاح",
                                style = MaterialTheme.typography.titleSmall,
                                color = TikTokInk,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "اطلب مباشرة أو ادخل البث",
                                style = MaterialTheme.typography.labelSmall,
                                color = TikTokInkMuted,
                            )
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
                                        text = if (selectedCategory == "المفضلة") "قائمة المفضلة فارغة بعد" else "لا توجد منتجات مطابقة لبحثك",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TikTokInk,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = if (selectedCategory == "المفضلة") "اضغط على القلب لحفظ المنتجات التي أعجبتك." else "جرّب كلمة بحث أخرى أو اختر «الكل».",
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
}
