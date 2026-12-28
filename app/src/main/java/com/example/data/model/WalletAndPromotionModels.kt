package com.example.data.model

/**
 * Locked virtual wallet & in-app promotion models.
 * Both features remain strictly locked until further user instructions
 * (no spending, no wallet screen access, no promotion flow, and no subscription plans).
 */
object WalletDefaults {
    const val STARTER_COINS: Long = 30L
    const val WALLET_LOCKED: Boolean = true
    const val PROMOTION_LOCKED: Boolean = true

    /** Official MissLive Coin identity. */
    const val COIN_LABEL_AR: String = "عملة MissLive"
    const val COIN_TYPE_PLACEHOLDER: String = "MISSLIVE_COIN"

    /** Gifts strictly above this coin cost are Big Gifts locked once preview mode is disabled. */
    const val BIG_GIFT_COIN_THRESHOLD: Long = 30L

    /** Unlocked for live gift previewing with motion & sound. */
    const val UNLOCK_GIFTS_FOR_PREVIEW: Boolean = true

    const val WALLET_LOCKED_MESSAGE_AR: String =
        "محفظة MissLive مقفلة حالياً — رصيدك الترحيبي: 30 عملة MissLive، ولا يمكن فتحها أو شراء/استخدام العملة الآن حتى تصدر تعليمات جديدة."

    const val PROMOTION_LOCKED_MESSAGE_AR: String =
        "زر الترويج مقفل حالياً — سيتيح لاحقاً ترويج المحتوى داخل التطبيق (داخل المدينة، داخل الدولة، دول مختارة، أو نحو العالم) محسوباً بعدد المشاهدين."
}

data class WalletAccountState(
    val userId: String,
    val coinBalance: Long = WalletDefaults.STARTER_COINS,
    val coinTypeCode: String = WalletDefaults.COIN_TYPE_PLACEHOLDER,
    val isLocked: Boolean = WalletDefaults.WALLET_LOCKED,
)

/**
 * Geographic reach scopes reserved for the future locked Promote button.
 * Cost is calculated strictly based on how many viewers inside the app see the promotion.
 */
enum class PromotionScope(val labelAr: String, val rateMultiplier: Double) {
    CITY("داخل المدينة", 1.0),
    COUNTRY("داخل الدولة", 1.5),
    SELECTED_COUNTRIES("دول مختارة", 2.0),
    WORLDWIDE("حول العالم", 2.8),
}

data class PromotionPlanDraft(
    val targetContentId: String = "",
    val targetContentType: String = "PRODUCT", // PRODUCT, REEL, LIVE
    val scope: PromotionScope = PromotionScope.CITY,
    val targetCity: String = "",
    val targetCountries: List<String> = emptyList(),
    val targetViewersCount: Int = 500,
    val isLocked: Boolean = WalletDefaults.PROMOTION_LOCKED,
) {
    fun estimatedCoinsCost(): Long =
        PromotionCalculator.estimateCoinsForViewers(scope, targetViewersCount)
}

object PromotionCalculator {
    /**
     * Helper prepared for future activation: estimates coins needed based on viewer count & reach.
     * Currently unused by any payment or deduction flow while Promotion remains locked.
     */
    fun estimateCoinsForViewers(scope: PromotionScope, viewerCount: Int): Long {
        val safeViewers = viewerCount.coerceAtLeast(100)
        val basePerHundred = 1.0 * scope.rateMultiplier
        return kotlin.math.ceil((safeViewers / 100.0) * basePerHundred).toLong().coerceAtLeast(1L)
    }
}
