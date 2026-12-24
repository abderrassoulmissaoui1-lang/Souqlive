package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.AppCatalog
import com.example.data.model.LiveStream
import com.example.data.model.Product
import com.example.data.security.SecurityUtils
import com.example.ui.components.ClickableLiveNowBadge
import com.example.ui.components.ProductImageView
import com.example.ui.components.SameCityDeliveryChip
import com.example.ui.components.TikTokPrimaryButton
import com.example.ui.components.TikTokSubPageHeader
import com.example.ui.components.VerifiedSellerBadge
import com.example.ui.components.swatchColorFor
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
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

@Composable
fun RightProductsPanel(
    stream: LiveStream,
    products: List<Product>,
    favoriteIds: Set<String> = emptySet(),
    onToggleFavorite: (String) -> Unit = {},
    onBackToLive: () -> Unit,
    onOrderProduct: (Product, String, String) -> Unit,
    onShareProduct: (Product) -> Unit = {},
    onNotify: (String) -> Unit,
) {
    val context = LocalContext.current
    val appLanguage = LocalAppLanguage.current
    val s = LocalAppStrings.current
    val currency = AppCatalog.currencySymbol(stream.currency)
    val feeLabel = if (stream.deliveryFeeMad <= 0.0) "مجاني" else "${stream.deliveryFeeMad.toInt()} $currency"

    CompositionLocalProvider(LocalLayoutDirection provides appLanguage.layoutDirection) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(TikTokBgLight),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            ) {
                // Clean TikTok Light Header
                Surface(
                    color = TikTokSurfaceWhite,
                    shape = RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                IconButton(
                                    onClick = onBackToLive,
                                    modifier = Modifier.testTag("products_back_to_live_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "العودة إلى البث المباشر",
                                        tint = TikTokInk,
                                    )
                                }
                                Column {
                                    Text(
                                        text = s.productsLabel,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TikTokInk,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = stream.sellerName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TikTokInkMuted,
                                        )
                                        if (stream.sellerVerified) {
                                            VerifiedSellerBadge()
                                        }
                                    }
                                }
                            }
                            Surface(
                                color = TikTokPink.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = "${products.size} منتج",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TikTokPink,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (stream.deliveryInCity) {
                                SameCityDeliveryChip(city = stream.sellerCity, feeLabel = feeLabel)
                            } else {
                                Text(
                                    text = "شحن وطني ودولي متاح",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TikTokInkMuted,
                                )
                            }

                            if (stream.whatsappNumber.isNotBlank()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    IconButton(
                                        onClick = {
                                            val opened = SecurityUtils.openWhatsApp(
                                                context = context,
                                                phone = stream.whatsappNumber,
                                                message = "مرحباً، أستفسر عن منتجات بث: ${stream.title}",
                                            )
                                            if (!opened) onNotify("تعذر فتح واتساب.")
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(WhatsAppGreen.copy(alpha = 0.14f))
                                            .testTag("products_whatsapp_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Chat,
                                            contentDescription = "تواصل واتساب",
                                            tint = WhatsAppGreen,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            val opened = SecurityUtils.dialPhone(context, stream.whatsappNumber)
                                            if (!opened) onNotify("تعذر إجراء الاتصال.")
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(TikTokInputBg)
                                            .testTag("products_call_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Call,
                                            contentDescription = "اتصال مباشر",
                                            tint = TikTokInk,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (products.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Inventory2,
                                contentDescription = null,
                                tint = TikTokInkMuted,
                                modifier = Modifier.size(56.dp),
                            )
                            Text(
                                text = "لا توجد منتجات مضافة لهذا البث بعد",
                                style = MaterialTheme.typography.titleMedium,
                                color = TikTokInk,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "إذا كنت صاحب البث، افتح الإعدادات ثم أدوات التاجر لإضافة المنتجات بالألوان والمقاسات والكمية.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TikTokInkMuted,
                            )
                        }
                    }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("stream_products_list"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(products, key = { it.id }) { product ->
                        StreamProductCard(
                            product = product,
                            stream = stream,
                            isFavorite = product.id in favoriteIds,
                            onToggleFavorite = { onToggleFavorite(product.id) },
                            onEnterLive = onBackToLive,
                            onShareProduct = { onShareProduct(product) },
                            onOrderClick = { color, size -> onOrderProduct(product, color, size) },
                            onWhatsAppOrder = { color, size ->
                                if (stream.whatsappNumber.isBlank()) {
                                    onNotify("لم يضف البائع رقم واتساب بعد — استخدم الطلب المباشر داخل التطبيق.")
                                } else {
                                    val msg = "مرحباً! أريد طلب: ${product.name} | اللون: $color | المقاس: $size | الثمن: ${product.price.toInt()} ${AppCatalog.currencySymbol(product.currency)}"
                                    val ok = SecurityUtils.openWhatsApp(context, stream.whatsappNumber, msg)
                                    if (!ok) onNotify("تعذر فتح تطبيق واتساب.")
                                }
                            },
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StreamProductCard(
    product: Product,
    stream: LiveStream,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onEnterLive: () -> Unit,
    onShareProduct: () -> Unit,
    onOrderClick: (selectedColor: String, selectedSize: String) -> Unit,
    onWhatsAppOrder: (selectedColor: String, selectedSize: String) -> Unit,
) {
    val colors = product.colors.ifEmpty { listOf("أسود") }
    val sizes = product.sizes.ifEmpty { listOf("موحد") }
    var selectedColor by remember(product.id) { mutableStateOf(colors.first()) }
    var selectedSize by remember(product.id) { mutableStateOf(sizes.first()) }
    val symbol = AppCatalog.currencySymbol(product.currency)

    Surface(
        color = TikTokSurfaceWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.8.dp, TikTokDivider),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp)),
            ) {
                ProductImageView(
                    product = product,
                    fallbackCoverKey = stream.coverKey,
                    modifier = Modifier.fillMaxSize(),
                )
                if (stream.status == "LIVE") {
                    ClickableLiveNowBadge(
                        label = "مباشر الآن",
                        onClick = onEnterLive,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                            .testTag("right_panel_live_badge_${product.id}"),
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    IconButton(
                        onClick = onShareProduct,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("share_product_${product.id}"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.90f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = "مشاركة المنتج", tint = TikTokInk, modifier = Modifier.size(17.dp))
                        }
                    }
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("fav_product_${product.id}"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.90f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة للمفضلة",
                                tint = if (isFavorite) TikTokPink else TikTokInk,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = product.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = TikTokInkMuted,
                    )
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = TikTokInk,
                        fontWeight = FontWeight.Bold,
                    )
                    if (product.description.isNotBlank()) {
                        Text(
                            text = product.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = TikTokInkSecondary,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${product.price.toInt()} $symbol",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TikTokPink,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Surface(
                        color = if (product.stockQuantity > 0) EmeraldVerified.copy(alpha = 0.14f) else TikTokPink.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = if (product.stockQuantity > 0) "متوفر: ${product.stockQuantity}" else "نفدت الكمية",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (product.stockQuantity > 0) EmeraldVerified else TikTokPink,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            // Colors
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "اللون: $selectedColor",
                    style = MaterialTheme.typography.labelMedium,
                    color = TikTokInkMuted,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    colors.forEach { colorName ->
                        val active = colorName == selectedColor
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) TikTokPink.copy(alpha = 0.12f) else TikTokInputBg)
                                .border(
                                    width = if (active) 1.5.dp else 0.8.dp,
                                    color = if (active) TikTokPink else TikTokDivider,
                                    shape = RoundedCornerShape(999.dp),
                                )
                                .clickable { selectedColor = colorName }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(swatchColorFor(colorName))
                                    .border(0.8.dp, Color.Black.copy(alpha = 0.2f), CircleShape),
                            )
                            Text(
                                text = colorName,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) TikTokPink else TikTokInk,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            // Sizes
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "المقاس: $selectedSize",
                    style = MaterialTheme.typography.labelMedium,
                    color = TikTokInkMuted,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    sizes.forEach { sizeLabel ->
                        val active = sizeLabel == selectedSize
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) TikTokPink else TikTokInputBg)
                                .border(
                                    width = if (active) 1.dp else 0.8.dp,
                                    color = if (active) TikTokPink else TikTokDivider,
                                    shape = RoundedCornerShape(10.dp),
                                )
                                .clickable { selectedSize = sizeLabel }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = sizeLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) Color.White else TikTokInk,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            if (product.deliveryInCity) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalShipping,
                        contentDescription = null,
                        tint = EmeraldVerified,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "التوصيل داخل ${stream.sellerCity} متاح",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldVerified,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TikTokPrimaryButton(
                    text = "اطلب الآن",
                    icon = Icons.Filled.ShoppingCartCheckout,
                    enabled = product.stockQuantity > 0,
                    height = 48.dp,
                    onClick = { onOrderClick(selectedColor, selectedSize) },
                    modifier = Modifier.weight(1f),
                    testTag = "order_product_button_${product.id}",
                )

                OutlinedButton(
                    onClick = { onWhatsAppOrder(selectedColor, selectedSize) },
                    border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = WhatsAppGreen.copy(alpha = 0.10f),
                        contentColor = WhatsAppGreen,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("whatsapp_order_button_${product.id}"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = "طلب عبر واتساب",
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
