package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val city: String = "",
    val country: String = "",
    val whatsappNumber: String = "",
    val deliveryInCity: Boolean = true,
    val deliveryFeeMad: Double = 20.0,
    val preferredCurrency: String = "MAD",
    val accountRole: String = "BUYER",
    val latitude: Double = 33.5731,
    val longitude: Double = -7.5898,
    val sellerBadgeStatus: String = "UNVERIFIED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SellerKyc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val documentType: String = "NATIONAL_ID",
    val maskedIdSuffix: String = "",
    val idNumberHash: String = "",
    val country: String = "",
    val city: String = "",
    val verificationStatus: String = "PENDING",
    val hasDocumentPhoto: Boolean = false,
    val hasSelfieCapture: Boolean = false,
    val phoneConfirmed: Boolean = false,
    val latitude: Double = 33.5731,
    val longitude: Double = -7.5898,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Friend(
    @DocumentId val id: String = "",
    val userId: String = "",
    val friendId: String = "",
    val friendName: String = "",
    val friendCity: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SavedBroadcast(
    @DocumentId val id: String = "",
    val userId: String = "",
    val streamId: String = "",
    val title: String = "",
    val sellerName: String = "",
    val sellerCity: String = "",
    val category: String = "",
    val durationSeconds: Long = 0L,
    val clipSummaries: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LiveStream(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val sellerCity: String = "",
    val sellerCountry: String = "",
    val sellerVerified: Boolean = false,
    val title: String = "",
    val category: String = "",
    val coverKey: String = "fashion",
    val whatsappNumber: String = "",
    val deliveryInCity: Boolean = true,
    val deliveryFeeMad: Double = 20.0,
    val currency: String = "MAD",
    val latitude: Double = 33.5731,
    val longitude: Double = -7.5898,
    val status: String = "LIVE",
    val viewerCount: Long = 1L,
    val likeCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val previewOnly: Boolean = false,
)

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val streamId: String = "",
    val name: String = "",
    val description: String = "",
    val category: String = "",
    val price: Double = 0.0,
    val currency: String = "MAD",
    val stockQuantity: Long = 0L,
    val colors: List<String> = emptyList(),
    val sizes: List<String> = emptyList(),
    val deliveryInCity: Boolean = true,
    val imageUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val streamId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val sellerMessage: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Order(
    @DocumentId val id: String = "",
    val buyerId: String = "",
    val sellerId: String = "",
    val streamId: String = "",
    val productId: String = "",
    val productName: String = "",
    val selectedColor: String = "",
    val selectedSize: String = "",
    val quantity: Long = 1L,
    val unitPrice: Double = 0.0,
    val deliveryFee: Double = 0.0,
    val totalPrice: Double = 0.0,
    val currency: String = "MAD",
    val paymentMethod: String = "COD",
    val deliveryMode: String = "SAME_CITY",
    val buyerCity: String = "",
    val buyerAddress: String = "",
    val buyerPhone: String = "",
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ProductCategory(
    @DocumentId val id: String = "",
    val name: String = "",
    val parent_id: String? = null,
    val sortOrder: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SellerReview(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val reviewerId: String = "",
    val reviewerName: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class PaymentMethodOption(val code: String, val labelAr: String, val subtitleAr: String) {
    COD("COD", "الدفع عند الاستلام", "ادفع نقداً عند توصيل المنتج إليك"),
    BANK_TRANSFER("BANK_TRANSFER", "تحويل بنكي", "تأكيد الحجز وإرسال رقم الحساب البنكي"),
    CARD_REQUEST("CARD_REQUEST", "بطاقة بنكية", "طلب رابط دفع إلكتروني مؤمَّن"),
    WHATSAPP_DIRECT("WHATSAPP_DIRECT", "طلب عبر واتساب", "التنسيق المباشر مع البائع حول العالم"),
}

enum class DeliveryModeOption(val code: String, val labelAr: String) {
    SAME_CITY("SAME_CITY", "توصيل داخل المدينة"),
    NATIONAL_SHIPPING("NATIONAL_SHIPPING", "شحن وطني / دولي"),
    PICKUP("PICKUP", "استلام مباشر من البائع"),
}

enum class DocTypeOption(val code: String, val labelAr: String) {
    NATIONAL_ID("NATIONAL_ID", "البطاقة الوطنية"),
    PASSPORT("PASSPORT", "جواز السفر"),
    DRIVER_LICENSE("DRIVER_LICENSE", "رخصة القيادة"),
}

object AppCatalog {
    const val CATEGORY_SEPARATOR = " / "

    val defaultProductCategories: List<ProductCategory> = listOf(
        // Main Categories (parent_id = null)
        ProductCategory(id = "cat_clothing", name = "ملابس", parent_id = null, sortOrder = 0),
        ProductCategory(id = "cat_shoes", name = "أحذية وإكسسوارات", parent_id = null, sortOrder = 1),
        ProductCategory(id = "cat_tech", name = "إلكترونيات", parent_id = null, sortOrder = 2),
        ProductCategory(id = "cat_beauty", name = "تجميل وعطور", parent_id = null, sortOrder = 3),
        ProductCategory(id = "cat_home", name = "أثاث منزلي", parent_id = null, sortOrder = 4),
        ProductCategory(id = "cat_local", name = "منتجات محلية", parent_id = null, sortOrder = 5),

        // Subcategories of ملابس
        ProductCategory(id = "sub_pants", name = "سراويل", parent_id = "cat_clothing", sortOrder = 0),
        ProductCategory(id = "sub_jackets", name = "جاكيتات", parent_id = "cat_clothing", sortOrder = 1),
        ProductCategory(id = "sub_coats", name = "معاطف", parent_id = "cat_clothing", sortOrder = 2),
        ProductCategory(id = "sub_shirts", name = "قمصان", parent_id = "cat_clothing", sortOrder = 3),
        ProductCategory(id = "sub_traditional", name = "قفاطن وتقليدي", parent_id = "cat_clothing", sortOrder = 4),

        // Subcategories of أحذية وإكسسوارات
        ProductCategory(id = "sub_sneakers", name = "أحذية رياضية", parent_id = "cat_shoes", sortOrder = 0),
        ProductCategory(id = "sub_classic_shoes", name = "أحذية كلاسيكية", parent_id = "cat_shoes", sortOrder = 1),
        ProductCategory(id = "sub_watches", name = "ساعات", parent_id = "cat_shoes", sortOrder = 2),
        ProductCategory(id = "sub_bags", name = "حقائب", parent_id = "cat_shoes", sortOrder = 3),

        // Subcategories of إلكترونيات
        ProductCategory(id = "sub_audio", name = "سماعات", parent_id = "cat_tech", sortOrder = 0),
        ProductCategory(id = "sub_smartwatch", name = "ساعات ذكية", parent_id = "cat_tech", sortOrder = 1),
        ProductCategory(id = "sub_phones", name = "هواتف وإكسسوارات", parent_id = "cat_tech", sortOrder = 2),
        ProductCategory(id = "sub_chargers", name = "شواحن", parent_id = "cat_tech", sortOrder = 3),

        // Subcategories of تجميل وعطور
        ProductCategory(id = "sub_oils", name = "زيوت طبيعية", parent_id = "cat_beauty", sortOrder = 0),
        ProductCategory(id = "sub_perfumes", name = "عطور", parent_id = "cat_beauty", sortOrder = 1),
        ProductCategory(id = "sub_skincare", name = "عناية بالبشرة", parent_id = "cat_beauty", sortOrder = 2),
        ProductCategory(id = "sub_makeup", name = "مكياج", parent_id = "cat_beauty", sortOrder = 3),

        // Subcategories of أثاث منزلي
        ProductCategory(id = "sub_decor", name = "ديكور", parent_id = "cat_home", sortOrder = 0),
        ProductCategory(id = "sub_furniture", name = "مفروشات", parent_id = "cat_home", sortOrder = 1),
        ProductCategory(id = "sub_lighting", name = "إضاءة", parent_id = "cat_home", sortOrder = 2),
        ProductCategory(id = "sub_kitchen", name = "أواني", parent_id = "cat_home", sortOrder = 3),

        // Subcategories of منتجات محلية
        ProductCategory(id = "sub_argan_honey", name = "أركان وعسل", parent_id = "cat_local", sortOrder = 0),
        ProductCategory(id = "sub_crafts", name = "صناعة تقليدية", parent_id = "cat_local", sortOrder = 1),
        ProductCategory(id = "sub_rugs", name = "زرابي", parent_id = "cat_local", sortOrder = 2),
    )

    val categories = defaultProductCategories.filter { it.parent_id == null }.map { it.name }

    fun encodeCategoryPath(parentName: String, subName: String?): String {
        val cleanParent = parentName.trim()
        val cleanSub = subName?.trim().orEmpty()
        if (cleanSub.isEmpty()) return cleanParent.take(50)
        val combined = "$cleanParent$CATEGORY_SEPARATOR$cleanSub"
        return if (combined.length <= 50) combined else cleanSub.take(50)
    }

    /**
     * Parses a stored product category string ("Parent / Sub" or legacy flat label)
     * into (parentName, subName?).
     */
    fun parseCategoryPath(raw: String, allCategories: List<ProductCategory> = defaultProductCategories): Pair<String, String?> {
        val trimmed = raw.trim()
        if (trimmed.contains(CATEGORY_SEPARATOR)) {
            val parts = trimmed.split(CATEGORY_SEPARATOR, limit = 2)
            return parts[0].trim() to parts.getOrNull(1)?.trim()?.ifBlank { null }
        }
        // Check legacy names or direct subcategory match
        val matchedSub = allCategories.firstOrNull { it.parent_id != null && it.name == trimmed }
        if (matchedSub != null) {
            val parent = allCategories.firstOrNull { it.id == matchedSub.parent_id }
            return (parent?.name ?: trimmed) to matchedSub.name
        }
        val legacyMapped = when (trimmed) {
            "ملابس وأزياء" -> "ملابس"
            "ديكور ومنزل" -> "أثاث منزلي"
            else -> trimmed
        }
        return legacyMapped to null
    }

    fun matchesCategoryFilter(
        rawProductCategory: String,
        productName: String,
        selectedParent: ProductCategory?,
        selectedSub: ProductCategory?,
        allCategories: List<ProductCategory>,
    ): Boolean {
        if (selectedParent == null) return true
        val (parsedParent, parsedSub) = parseCategoryPath(rawProductCategory, allCategories)
        val parentMatches = parsedParent == selectedParent.name ||
            rawProductCategory.contains(selectedParent.name) ||
            (selectedParent.name == "ملابس" && rawProductCategory.contains("أزياء")) ||
            (selectedParent.name == "أثاث منزلي" && rawProductCategory.contains("ديكور"))
        if (!parentMatches) return false
        if (selectedSub == null) return true
        if (parsedSub == selectedSub.name || rawProductCategory.contains(selectedSub.name)) return true
        // Smart keyword fallback for legacy products without explicit sub-category stored
        val subWord = selectedSub.name.split(" ").firstOrNull()?.removePrefix("ال").orEmpty()
        return subWord.length >= 3 && productName.contains(subWord, ignoreCase = true)
    }

    val currencies = listOf("MAD", "USD", "EUR")

    val defaultColors = listOf("أسود", "أبيض", "أحمر", "بيج", "أزرق", "ذهبي", "أخضر", "وردي")

    val defaultSizes = listOf("XS", "S", "M", "L", "XL", "XXL", "38", "39", "40", "41", "42", "43", "موحد")

    val coverKeys = listOf(
        "fashion" to "استوديو الأزياء",
        "sneakers" to "استوديو الأحذية",
        "beauty" to "استوديو التجميل",
        "tech" to "استوديو الإلكترونيات",
    )

    fun currencySymbol(code: String): String = when (code) {
        "USD" -> "$"
        "EUR" -> "€"
        else -> "د.م"
    }

    fun paymentLabel(code: String): String =
        PaymentMethodOption.entries.firstOrNull { it.code == code }?.labelAr ?: code

    fun deliveryLabel(code: String): String =
        DeliveryModeOption.entries.firstOrNull { it.code == code }?.labelAr ?: code

    fun orderStatusLabel(code: String): String = when (code) {
        "PENDING" -> "قيد الانتظار"
        "CONFIRMED" -> "تم التأكيد"
        "SHIPPED" -> "في الطريق"
        "DELIVERED" -> "تم التسليم"
        "COMPLETED" -> "مكتمل"
        "CANCELLED" -> "ملغى"
        else -> "قيد الانتظار"
    }

    fun verificationLabel(code: String): String = when (code) {
        "VERIFIED" -> "موثَّق رسمياً"
        "PENDING" -> "قيد المراجعة"
        "REJECTED" -> "مرفوض — أعد المحاولة"
        else -> "غير موثَّق"
    }

    // Clearly labeled local showcase streams so vertical & horizontal swipes work immediately on first launch
    val starterShowcaseStreams: List<LiveStream> = listOf(
        LiveStream(
            id = "showcase_fashion",
            sellerId = "showcase_seller_fashion",
            sellerName = "دار مراكش للأزياء",
            sellerCity = "الدار البيضاء",
            sellerCountry = "المغرب",
            sellerVerified = true,
            title = "تشكيلة الكتان والمعاطف العصرية بتخفيض مباشر اليوم",
            category = "ملابس وأزياء",
            coverKey = "fashion",
            whatsappNumber = "",
            deliveryInCity = true,
            deliveryFeeMad = 20.0,
            currency = "MAD",
            latitude = 33.5731,
            longitude = -7.5898,
            status = "LIVE",
            viewerCount = 412L,
            likeCount = 1280L,
            previewOnly = true,
        ),
        LiveStream(
            id = "showcase_sneakers",
            sellerId = "showcase_seller_sneakers",
            sellerName = "أوربان ستايل شوز",
            sellerCity = "الرباط",
            sellerCountry = "المغرب",
            sellerVerified = true,
            title = "عرض مباشر للأحذية الرياضية والساعات الكلاسيكية",
            category = "أحذية وإكسسوارات",
            coverKey = "sneakers",
            whatsappNumber = "",
            deliveryInCity = true,
            deliveryFeeMad = 25.0,
            currency = "MAD",
            latitude = 34.0209,
            longitude = -6.8416,
            status = "LIVE",
            viewerCount = 289L,
            likeCount = 864L,
            previewOnly = true,
        ),
        LiveStream(
            id = "showcase_beauty",
            sellerId = "showcase_seller_beauty",
            sellerName = "واحة الأركان للعناية",
            sellerCity = "أكادير",
            sellerCountry = "المغرب",
            sellerVerified = true,
            title = "زيوت طبيعية وعطور زهر البرتقال — شحن للجميع",
            category = "تجميل وعطور",
            coverKey = "beauty",
            whatsappNumber = "",
            deliveryInCity = true,
            deliveryFeeMad = 15.0,
            currency = "MAD",
            latitude = 30.4278,
            longitude = -9.5981,
            status = "LIVE",
            viewerCount = 524L,
            likeCount = 1940L,
            previewOnly = true,
        ),
        LiveStream(
            id = "showcase_tech",
            sellerId = "showcase_seller_tech",
            sellerName = "تيك لايف ستور",
            sellerCity = "طنجة",
            sellerCountry = "المغرب",
            sellerVerified = false,
            title = "سماعات عزل الضوضاء وساعات ذكية بضمان سنة كاملة",
            category = "إلكترونيات",
            coverKey = "tech",
            whatsappNumber = "",
            deliveryInCity = true,
            deliveryFeeMad = 30.0,
            currency = "MAD",
            latitude = 35.7595,
            longitude = -5.8340,
            status = "LIVE",
            viewerCount = 196L,
            likeCount = 532L,
            previewOnly = true,
        ),
    )

    val starterShowcaseProducts: Map<String, List<Product>> = mapOf(
        "showcase_fashion" to listOf(
            Product(
                id = "sp_f1",
                sellerId = "showcase_seller_fashion",
                streamId = "showcase_fashion",
                name = "جاكيت كتان مطرز",
                description = "قماش كتان طبيعي خفيف مناسب لجميع الفصول مع خياطة متقنة.",
                category = "ملابس / جاكيتات",
                price = 340.0,
                currency = "MAD",
                stockQuantity = 18L,
                colors = listOf("أحمر", "بيج", "أسود"),
                sizes = listOf("S", "M", "L", "XL"),
                deliveryInCity = true,
            ),
            Product(
                id = "sp_f2",
                sellerId = "showcase_seller_fashion",
                streamId = "showcase_fashion",
                name = "معطف طويل كاجوال",
                description = "تصميم أنيق بتفاصيل عصرية وجيوب عملية.",
                category = "ملابس / معاطف",
                price = 490.0,
                currency = "MAD",
                stockQuantity = 9L,
                colors = listOf("بيج", "أسود", "أزرق"),
                sizes = listOf("M", "L", "XL", "XXL"),
                deliveryInCity = true,
            ),
        ),
        "showcase_sneakers" to listOf(
            Product(
                id = "sp_s1",
                sellerId = "showcase_seller_sneakers",
                streamId = "showcase_sneakers",
                name = "حذاء رياضي مريح يومي",
                description = "نعل مرن خفيف الوزن وتصميم مناسب للمشي الطويل.",
                category = "أحذية وإكسسوارات / أحذية رياضية",
                price = 295.0,
                currency = "MAD",
                stockQuantity = 24L,
                colors = listOf("أبيض", "أسود", "أزرق"),
                sizes = listOf("39", "40", "41", "42", "43"),
                deliveryInCity = true,
            ),
            Product(
                id = "sp_s2",
                sellerId = "showcase_seller_sneakers",
                streamId = "showcase_sneakers",
                name = "ساعة ستانلس كلاسيكية",
                description = "مقاومة للماء للاستخدام اليومي مع علبة هدايا.",
                category = "أحذية وإكسسوارات / ساعات",
                price = 420.0,
                currency = "MAD",
                stockQuantity = 7L,
                colors = listOf("أسود", "ذهبي"),
                sizes = listOf("موحد"),
                deliveryInCity = true,
            ),
        ),
        "showcase_beauty" to listOf(
            Product(
                id = "sp_b1",
                sellerId = "showcase_seller_beauty",
                streamId = "showcase_beauty",
                name = "زيت الأركان العضوي 100 مل",
                description = "معصور على البارد للعناية بالبشرة والشعر.",
                category = "تجميل وعطور / زيوت طبيعية",
                price = 140.0,
                currency = "MAD",
                stockQuantity = 40L,
                colors = listOf("ذهبي"),
                sizes = listOf("موحد"),
                deliveryInCity = true,
            ),
            Product(
                id = "sp_b2",
                sellerId = "showcase_seller_beauty",
                streamId = "showcase_beauty",
                name = "خلاصة زهر البرتقال",
                description = "عطر طبيعي هادئ بلمسة انتعاش طويلة الأمد.",
                category = "تجميل وعطور / عطور",
                price = 115.0,
                currency = "MAD",
                stockQuantity = 26L,
                colors = listOf("أبيض", "ذهبي"),
                sizes = listOf("موحد"),
                deliveryInCity = true,
            ),
        ),
        "showcase_tech" to listOf(
            Product(
                id = "sp_t1",
                sellerId = "showcase_seller_tech",
                streamId = "showcase_tech",
                name = "سماعات لاسلكية بعزل الضوضاء",
                description = "بطارية تدوم 30 ساعة مع شحن سريع USB-C.",
                category = "إلكترونيات / سماعات",
                price = 380.0,
                currency = "MAD",
                stockQuantity = 14L,
                colors = listOf("أسود", "أبيض"),
                sizes = listOf("موحد"),
                deliveryInCity = true,
            ),
            Product(
                id = "sp_t2",
                sellerId = "showcase_seller_tech",
                streamId = "showcase_tech",
                name = "ساعة ذكية رياضية",
                description = "تتبع الخطوات والإشعارات ومقاومة لرذاذ الماء.",
                category = "إلكترونيات / ساعات ذكية",
                price = 310.0,
                currency = "MAD",
                stockQuantity = 11L,
                colors = listOf("أسود", "أزرق", "وردي"),
                sizes = listOf("موحد"),
                deliveryInCity = true,
            ),
        ),
    )

    val starterShowcaseChat: List<ChatMessage> = listOf(
        ChatMessage(
            id = "sc_1",
            streamId = "showcase",
            senderId = "sys_viewer_1",
            senderName = "سلمى • الدار البيضاء",
            text = "مرحباً! هل التوصيل داخل المدينة متاح اليوم؟",
            sellerMessage = false,
        ),
        ChatMessage(
            id = "sc_2",
            streamId = "showcase",
            senderId = "sys_seller",
            senderName = "البائع",
            text = "نعم مرحباً! اسحب من اليمين إلى اليسار لمشاهدة الألوان والمقاسات والطلب.",
            sellerMessage = true,
        ),
    )
}
