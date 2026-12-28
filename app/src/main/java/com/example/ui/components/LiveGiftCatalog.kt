package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.data.model.WalletDefaults

/** Supported transparent gift animation formats for the live overlay engine. */
enum class GiftAnimationFormat(val code: String, val labelAr: String) {
    WEBM_ALPHA("WEBM_ALPHA", "WebM/MP4 شفاف"),
    LOTTIE("LOTTIE", "Lottie JSON"),
    SVGA("SVGA", "SVGA"),
    CUTOUT_ALPHA("CUTOUT_ALPHA", "مؤثر مباشر شفاف");

    companion object {
        fun fromUrl(url: String, fallback: GiftAnimationFormat = CUTOUT_ALPHA): GiftAnimationFormat {
            val clean = url.trim().lowercase()
            if (!clean.startsWith("http://") && !clean.startsWith("https://")) return fallback
            return when {
                clean.contains(".webm") || clean.contains(".mp4") ||
                    clean.contains(".mov") || clean.contains(".m3u8") -> WEBM_ALPHA
                clean.contains(".json") || clean.contains("lottie") -> LOTTIE
                clean.contains(".svga") -> SVGA
                else -> fallback
            }
        }
    }
}

/** All 5 MissLive Gift Poster Collections (260 offline-ready gifts total). */
enum class GiftPack(
    val code: String,
    val labelAr: String,
    val shortLabelAr: String,
    val isLuxuryPack: Boolean = false,
) {
    ARMORED_ANIMALS("ARMORED_ANIMALS", "حيوانات مدرعة (50)", "حيوانات مدرعة", isLuxuryPack = true),
    VEHICLES("VEHICLES", "مركبات فاخرة (60)", "مركبات فاخرة", isLuxuryPack = true),
    PHOTOREALISTIC("PHOTOREALISTIC", "واقعية (50)", "واقعية"),
    PREMIUM("PREMIUM", "مميزة (50)", "مميزة"),
    SHOPPING("SHOPPING", "التسوق (50)", "التسوق");

    companion object {
        fun fromCode(code: String?): GiftPack =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PHOTOREALISTIC
    }
}

/** Priority controlling queue ordering and full-screen overlay intensity. */
enum class GiftPriority(
    val code: String,
    val labelAr: String,
    val rank: Int,
) {
    NORMAL("NORMAL", "عادي", 0),
    MEGA("MEGA", "ضخم", 1),
    LEGENDARY("LEGENDARY", "أسطوري", 2);

    companion object {
        fun fromCode(code: String?): GiftPriority =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NORMAL
    }
}

enum class GiftTier(
    val code: String,
    val labelAr: String,
    val filterLabelAr: String,
    val accentStart: Color,
    val accentEnd: Color,
) {
    SIMPLE("SIMPLE", "بسيطة", "بسيطة", Color(0xFF00C896), Color(0xFF00E5FF)),
    MEDIUM("MEDIUM", "متوسطة", "متوسطة", Color(0xFFFF8C24), Color(0xFFFF2D85)),
    LUXURY("LUXURY", "فاخرة", "فاخرة", Color(0xFFFFD15C), Color(0xFFF59E0B)),
    MEGA("MEGA", "ضخمة", "ضخمة", Color(0xFFFF2D85), Color(0xFF9333EA)),
    LEGENDARY("LEGENDARY", "أسطورية", "أسطورية", Color(0xFF00E5FF), Color(0xFFFF2D85)),
    APEX("APEX", "أسطورية (القمة)", "القمة", Color(0xFFFFD15C), Color(0xFF00E5FF)),
}

/** Complete offline-ready gift model (no external URLs required; optional CDN overrides supported). */
data class LiveGiftOption(
    val number: Int,
    val id: String,
    val emoji: String,
    val titleAr: String,
    val titleEn: String,
    val coinsCost: Long,
    val tier: GiftTier,
    val effectDescriptionAr: String,
    @DrawableRes val artResId: Int? = null,
    val useMissLiveCoinArt: Boolean = false,
    val animationUrl: String = "",
    val audioUrl: String = "",
    val durationMs: Long = 3200L,
    val priority: GiftPriority = when (tier) {
        GiftTier.SIMPLE, GiftTier.MEDIUM -> GiftPriority.NORMAL
        GiftTier.LUXURY, GiftTier.MEGA -> GiftPriority.MEGA
        GiftTier.LEGENDARY, GiftTier.APEX -> GiftPriority.LEGENDARY
    },
    val isBigGift: Boolean = coinsCost > WalletDefaults.BIG_GIFT_COIN_THRESHOLD,
    val pack: GiftPack = GiftPack.PHOTOREALISTIC,
) {
    val animationFormat: GiftAnimationFormat get() = GiftAnimationFormat.fromUrl(animationUrl)
    val coinsLabel: String get() = "$coinsCost ${WalletDefaults.COIN_LABEL_AR}"
    val tierAndEffectLabel: String get() = "${tier.labelAr} / $effectDescriptionAr"
    val isFullScreenGift: Boolean get() = false
}

/**
 * Complete 260 MissLive Gifts Catalog — ALL 5 posters embedded locally as transparent WebP cutouts
 * (under 2 MB total — ZERO external URLs needed!).
 */
object LiveGiftCatalog {
    val photorealisticGifts: List<LiveGiftOption> = listOf(
        LiveGiftOption(1, "real_rose", "🌹", "وردة طبيعية", "Real Rose", 1L, GiftTier.SIMPLE, "تطاير بتلات ورد طبيعية", R.drawable.gift_pho_01, durationMs = 2400L, priority = GiftPriority.NORMAL, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(2, "neon_heart", "💖", "قلب نيون حقيقي", "Neon Heart", 1L, GiftTier.SIMPLE, "نبضات قلوب نيون وردية", R.drawable.gift_pho_02, durationMs = 2400L, priority = GiftPriority.NORMAL, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(3, "golden_like", "👍", "إبهام ذهبي", "Golden Like", 2L, GiftTier.SIMPLE, "إعجاب ذهبي لامع", R.drawable.gift_pho_03, durationMs = 2400L, priority = GiftPriority.NORMAL, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(4, "glowing_star", "⭐", "نجمة مضيئة", "Glowing Star", 2L, GiftTier.SIMPLE, "وميض نجمة ذهبية متوهجة", R.drawable.gift_pho_04, durationMs = 2500L, priority = GiftPriority.NORMAL, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(5, "misslive_coin", "🪙", "عملة misslive", "misslive Coin", 5L, GiftTier.SIMPLE, "رنين وتناثر عملات MissLive", R.drawable.gift_pho_05, useMissLiveCoinArt = true, durationMs = 2800L, priority = GiftPriority.NORMAL, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(6, "hot_coffee", "☕", "فنجان قهوة", "Hot Coffee", 5L, GiftTier.SIMPLE, "كوب قهوة ساخن مع بخار", R.drawable.gift_pho_06, durationMs = 2600L, priority = GiftPriority.NORMAL, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(7, "real_balloons", "🎈", "بالونات ملونة", "Real Balloons", 5L, GiftTier.SIMPLE, "بالونات ملونة ترتفع للأعلى", R.drawable.gift_pho_07, durationMs = 2800L, priority = GiftPriority.NORMAL, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(8, "cute_kitten", "🐱", "قطة كيوت", "Cute Kitten", 10L, GiftTier.SIMPLE, "قطة لطيفة مع قلوب", R.drawable.gift_pho_08, durationMs = 2800L, priority = GiftPriority.NORMAL, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(9, "exotic_parrot", "🦜", "ببغاء ملون", "Exotic Parrot", 10L, GiftTier.SIMPLE, "ببغاء يرفرف بألوان زاهية", R.drawable.gift_pho_09, durationMs = 2900L, priority = GiftPriority.NORMAL, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(10, "white_rabbit", "🐰", "أرنب أبيض", "White Rabbit", 10L, GiftTier.SIMPLE, "قفزة أرنب أبيض سحري", R.drawable.gift_pho_10, durationMs = 2800L, priority = GiftPriority.NORMAL, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(11, "husky_dog", "🐺", "كلب هاسكي", "Husky Dog", 15L, GiftTier.MEDIUM, "هاسكي لطيف يتحرك بحماس", R.drawable.gift_pho_11, durationMs = 3000L, priority = GiftPriority.NORMAL, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(12, "arabian_falcon", "🦅", "صقر حر", "Arabian Falcon", 20L, GiftTier.MEDIUM, "تحليق صقر حر مع صفير هوائي", R.drawable.gift_pho_12, durationMs = 3400L, priority = GiftPriority.MEGA, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(13, "wild_gazelle", "🦌", "غزال بري", "Wild Gazelle", 25L, GiftTier.MEDIUM, "قفزة غزال بري رشيق", R.drawable.gift_pho_13, durationMs = 3000L, priority = GiftPriority.NORMAL, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(14, "jumping_dolphin", "🐬", "دولفين قافز", "Jumping Dolphin", 30L, GiftTier.MEDIUM, "قفزة دولفين وسط رذاذ ماء", R.drawable.gift_pho_14, durationMs = 3200L, priority = GiftPriority.MEGA, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(15, "studio_mic", "🎤", "ميكروفون فضي", "Studio Mic", 35L, GiftTier.MEDIUM, "ميكروفون مع موجات صوتية", R.drawable.gift_pho_15, durationMs = 3200L, priority = GiftPriority.NORMAL, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(16, "shopping_bag", "🛍️", "حقيبة تسوق", "Shopping Bag", 40L, GiftTier.MEDIUM, "حقيبة تخرج هدايا متطايرة", R.drawable.gift_pho_16, durationMs = 3200L, priority = GiftPriority.NORMAL, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(17, "luxury_perfume", "🧴", "عطر فاخر", "Luxury Perfume", 45L, GiftTier.MEDIUM, "رذاذ عطر ذهبي متوهج", R.drawable.gift_pho_17, durationMs = 3300L, priority = GiftPriority.NORMAL, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(18, "celebration_cake", "🎂", "كعكة احتفال", "Celebration Cake", 50L, GiftTier.MEDIUM, "كعكة مضيئة بالشموع", R.drawable.gift_pho_18, durationMs = 3400L, priority = GiftPriority.MEGA, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(19, "gift_box", "🎁", "صندوق هدايا", "Gift Box", 60L, GiftTier.MEDIUM, "صندوق ينفتح عن مفاجآت", R.drawable.gift_pho_19, durationMs = 3400L, priority = GiftPriority.NORMAL, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(20, "golden_ticket", "🎟️", "تذكرة ذهبية", "Golden Ticket", 70L, GiftTier.MEDIUM, "تذكرة VIP تلمع على الشاشة", R.drawable.gift_pho_20, durationMs = 3400L, priority = GiftPriority.NORMAL, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(21, "fresh_bouquet", "💐", "باقة زهور طبيعية", "Fresh Bouquet", 100L, GiftTier.LUXURY, "باقة ضخمة تملأ الشاشة", R.drawable.gift_pho_21, durationMs = 4000L, priority = GiftPriority.MEGA, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(22, "bengal_tiger", "🐅", "نمر بنغالي", "Bengal Tiger", 120L, GiftTier.LUXURY, "انقضاض نمر بنغالي وزئير حاد", R.drawable.gift_pho_22, durationMs = 4500L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(23, "arabian_horse", "🐎", "حصان عربي أصيل", "Arabian Horse", 150L, GiftTier.LUXURY, "عدو حصان عربي أصيل مع صهيل", R.drawable.gift_pho_23, durationMs = 4500L, priority = GiftPriority.MEGA, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(24, "african_lion", "🦁", "أسد أفريقي", "African Lion", 200L, GiftTier.LUXURY, "الأسد يظهر بملء الشاشة ويزأر بقوة!", R.drawable.gift_pho_24, durationMs = 5200L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(25, "cheetah", "🐆", "فهد مرقط", "Cheetah", 250L, GiftTier.LUXURY, "انطلاقة فهد خاطفة على الشاشة", R.drawable.gift_pho_25, durationMs = 4200L, priority = GiftPriority.MEGA, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(26, "polar_bear", "🐻‍❄️", "دب قطبي", "Polar Bear", 300L, GiftTier.LUXURY, "دب قطبي عملاق وسط ثلوج لامعة", R.drawable.gift_pho_26, durationMs = 4400L, priority = GiftPriority.MEGA, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(27, "golden_eagle", "🦅", "عقاب ذهبي", "Golden Eagle", 350L, GiftTier.LUXURY, "انقضاض عقاب ذهبي بجناحين واسعين", R.drawable.gift_pho_27, durationMs = 4600L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(28, "diamond_ring", "💍", "خاتم ألماس", "Diamond Ring", 400L, GiftTier.LUXURY, "بريق ألماس يضيء البث", R.drawable.gift_pho_28, durationMs = 4400L, priority = GiftPriority.MEGA, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(29, "royal_crown", "👑", "تاج ملكي", "Royal Crown", 450L, GiftTier.LUXURY, "تاج ملكي متوهج يهبط بفخامة", R.drawable.gift_pho_29, durationMs = 4600L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(30, "treasure_chest", "🧰", "صندوق كنز", "Treasure Chest", 500L, GiftTier.LUXURY, "كنز ذهبي يتفجر من الصندوق", R.drawable.gift_pho_30, durationMs = 4600L, priority = GiftPriority.MEGA, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(31, "sport_bike", "🏍️", "دراجة نارية", "Sport Bike", 600L, GiftTier.MEGA, "انطلاقة دراجة نارية سريعة", R.drawable.gift_pho_31, durationMs = 4400L, priority = GiftPriority.MEGA, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(32, "offroad_4x4", "🚙", "سيارة دفع رباعي", "4x4 Off-Road", 700L, GiftTier.MEGA, "دفع رباعي يتجاوز الشاشة بقوة", R.drawable.gift_pho_32, durationMs = 4400L, priority = GiftPriority.MEGA, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(33, "vintage_car", "🚗", "سيارة كلاسيكية", "Vintage Car", 800L, GiftTier.MEGA, "سيارة كلاسيكية حمراء فاخرة", R.drawable.gift_pho_33, durationMs = 4400L, priority = GiftPriority.MEGA, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(34, "supercar", "🏎️", "سيارة رياضية", "Supercar", 1000L, GiftTier.MEGA, "سيارة خارقة مع صوت محرك وانجراف", R.drawable.gift_pho_34, durationMs = 5000L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(35, "formula_1_car", "🏎️", "سيارة فورمولا 1", "Formula 1 Car", 1200L, GiftTier.MEGA, "سباق فورمولا 1 بسرعة خاطفة", R.drawable.gift_pho_35, durationMs = 4800L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(36, "monster_truck", "🛻", "شاحنة وحشية", "Monster Truck", 1400L, GiftTier.MEGA, "قفزة شاحنة وحشية مع اهتزاز", R.drawable.gift_pho_36, durationMs = 4600L, priority = GiftPriority.MEGA, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(37, "steam_train", "🚂", "قطار بخاري", "Steam Train", 1600L, GiftTier.MEGA, "قطار بخاري ذهبي يعبر الشاشة", R.drawable.gift_pho_37, durationMs = 4800L, priority = GiftPriority.MEGA, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(38, "helicopter", "🚁", "طائرة مروحية", "Helicopter", 1800L, GiftTier.MEGA, "مروحية تحلق فوق البث", R.drawable.gift_pho_38, durationMs = 4800L, priority = GiftPriority.MEGA, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(39, "private_jet", "🛩️", "طائرة خاصة", "Private Jet", 2000L, GiftTier.MEGA, "طائرة خاصة تخترق السحاب", R.drawable.gift_pho_39, durationMs = 5000L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(40, "fighter_jet", "✈️", "طائرة مقاتلة", "Fighter Jet", 2500L, GiftTier.MEGA, "تحليق مقاتلة نفاثة بسرعة الصوت", R.drawable.gift_pho_40, durationMs = 5000L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(41, "luxury_yacht", "🛥️", "يخت فاخر", "Luxury Yacht", 3000L, GiftTier.LEGENDARY, "يخت ملكي يبحر عبر الشاشة", R.drawable.gift_pho_41, durationMs = 5200L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(42, "cruise_ship", "🚢", "سفينة سياحية", "Cruise Ship", 3500L, GiftTier.LEGENDARY, "سفينة ضخمة مضاءة ليلاً", R.drawable.gift_pho_42, durationMs = 5200L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(43, "hot_air_balloon", "🎈", "منطاد طائر", "Hot Air Balloon", 4000L, GiftTier.LEGENDARY, "منطاد ملون يحلق فوق البث", R.drawable.gift_pho_43, durationMs = 5000L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(44, "zeppelin_airship", "🎈", "طائرة زبلن", "Zeppelin Airship", 4500L, GiftTier.LEGENDARY, "منطاد زبلن أسطوري يعبر السماء", R.drawable.gift_pho_44, durationMs = 5200L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(45, "space_shuttle", "🚀", "مكوك فضائي", "Space Shuttle", 5000L, GiftTier.LEGENDARY, "إطلاق مكوك فضائي مع لهب ودخان", R.drawable.gift_pho_45, durationMs = 5500L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(46, "medieval_castle", "🏰", "قلعة تاريخية", "Medieval Castle", 6000L, GiftTier.LEGENDARY, "قلعة أسطورية وسط ألعاب نارية", R.drawable.gift_pho_46, durationMs = 5500L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(47, "royal_palace", "🏛️", "قصر ملكي", "Royal Palace", 7000L, GiftTier.LEGENDARY, "قصر ملكي ذهبي يضيء الشاشة", R.drawable.gift_pho_47, durationMs = 5600L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(48, "pirate_ship", "🏴‍☠️", "سفينة قراصنة", "Pirate Ship", 8000L, GiftTier.LEGENDARY, "سفينة قراصنة تبحر وسط الغيوم", R.drawable.gift_pho_48, durationMs = 5600L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(49, "futuristic_jet", "🛸", "طائرة مستقبلية", "Futuristic Jet", 9000L, GiftTier.LEGENDARY, "مركبة مستقبلية تشع بأشعة الليزر", R.drawable.gift_pho_49, durationMs = 5800L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PHOTOREALISTIC),
        LiveGiftOption(50, "mythic_gold_dragon", "🐉", "تنين ذهبي أسطوري", "Mythic Gold Dragon", 10000L, GiftTier.APEX, "التنين الذهبي يلتف ويزأر مع مؤثرات نيون وذهب هائلة!", R.drawable.gift_pho_50, durationMs = 6500L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PHOTOREALISTIC),
    )

    val premiumGifts: List<LiveGiftOption> = listOf(
        LiveGiftOption(1, "prem_luxury_rose", "🌹", "وردة فاخرة", "Luxury Rose", 1L, GiftTier.SIMPLE, "وردة مخملية مع بريق نيون", R.drawable.gift_prm_01, durationMs = 2400L, priority = GiftPriority.NORMAL, pack = GiftPack.PREMIUM),
        LiveGiftOption(2, "prem_neon_heart", "💖", "قلب نيون", "Neon Heart", 1L, GiftTier.SIMPLE, "نبض قلب نيون وردي متوهج", R.drawable.gift_prm_02, durationMs = 2400L, priority = GiftPriority.NORMAL, pack = GiftPack.PREMIUM),
        LiveGiftOption(3, "prem_golden_like", "👍", "كبسة ذهبية", "Golden Like", 1L, GiftTier.SIMPLE, "إعجاب ذهبي لامع", R.drawable.gift_prm_03, durationMs = 2400L, priority = GiftPriority.NORMAL, pack = GiftPack.PREMIUM),
        LiveGiftOption(4, "prem_glowing_star", "🌟", "نجمة مضيئة", "Glowing Star", 2L, GiftTier.SIMPLE, "وميض نجمة نيون ذهبية", R.drawable.gift_prm_04, durationMs = 2500L, priority = GiftPriority.NORMAL, pack = GiftPack.PREMIUM),
        LiveGiftOption(5, "prem_misslive_coin", "🪙", "عملة misslive", "misslive Coin", 2L, GiftTier.SIMPLE, "رنين عملة MissLive الذهبية", R.drawable.gift_prm_05, useMissLiveCoinArt = true, durationMs = 2600L, priority = GiftPriority.NORMAL, pack = GiftPack.PREMIUM),
        LiveGiftOption(6, "prem_warm_coffee", "☕", "قهوة دافئة", "Warm Coffee", 3L, GiftTier.SIMPLE, "فنجان قهوة دافئة مع بخار", R.drawable.gift_prm_06, durationMs = 2600L, priority = GiftPriority.NORMAL, pack = GiftPack.PREMIUM),
        LiveGiftOption(7, "prem_magic_lollipop", "🍭", "مصاصة سحرية", "Magic Lollipop", 3L, GiftTier.SIMPLE, "مصاصة قوس قزح متوهجة", R.drawable.gift_prm_07, durationMs = 2600L, priority = GiftPriority.NORMAL, pack = GiftPack.PREMIUM),
        LiveGiftOption(8, "prem_glow_balloon", "🎈", "بالون طائر", "Glow Balloon", 5L, GiftTier.SIMPLE, "بالون نيون يحلق للأعلى", R.drawable.gift_prm_08, durationMs = 2800L, priority = GiftPriority.NORMAL, pack = GiftPack.PREMIUM),
        LiveGiftOption(9, "prem_sweet_candy", "🍬", "حلوى ملونة", "Sweet Candy", 5L, GiftTier.SIMPLE, "حلوى ملونة مع شرر نيون", R.drawable.gift_prm_09, durationMs = 2600L, priority = GiftPriority.NORMAL, pack = GiftPack.PREMIUM),
        LiveGiftOption(10, "prem_golden_bell", "🔔", "جرس ذهبي", "Golden Bell", 5L, GiftTier.SIMPLE, "جرس ذهبي يرن بصوت نقي", R.drawable.gift_prm_10, durationMs = 2700L, priority = GiftPriority.NORMAL, pack = GiftPack.PREMIUM),
        LiveGiftOption(11, "prem_velvet_ribbon", "🎀", "شريطة مخملية", "Velvet Ribbon", 5L, GiftTier.MEDIUM, "شريطة حمراء فاخرة لامعة", R.drawable.gift_prm_11, durationMs = 2800L, priority = GiftPriority.NORMAL, pack = GiftPack.PREMIUM),
        LiveGiftOption(12, "prem_neon_shades", "🕶️", "نظارة نيون", "Neon Shades", 10L, GiftTier.MEDIUM, "نظارة نيون زرقاء ووردية", R.drawable.gift_prm_12, durationMs = 3000L, priority = GiftPriority.NORMAL, pack = GiftPack.PREMIUM),
        LiveGiftOption(13, "prem_stylish_hat", "🎩", "قبعة أنيقة", "Stylish Hat", 10L, GiftTier.MEDIUM, "قبعة أنيقة بتأثير سحري", R.drawable.gift_prm_13, durationMs = 3000L, priority = GiftPriority.NORMAL, pack = GiftPack.PREMIUM),
        LiveGiftOption(14, "prem_golden_mic", "🎙️", "ميكروفون ذهبي", "Golden Mic", 10L, GiftTier.MEDIUM, "ميكروفون ذهبي بموجات صوتية", R.drawable.gift_prm_14, durationMs = 3200L, priority = GiftPriority.MEGA, pack = GiftPack.PREMIUM),
        LiveGiftOption(15, "prem_magic_cupcake", "🧁", "كب كيك سحري", "Magic Cupcake", 12L, GiftTier.MEDIUM, "كب كيك نيون مع نجوم لامعة", R.drawable.gift_prm_15, durationMs = 3000L, priority = GiftPriority.NORMAL, pack = GiftPack.PREMIUM),
        LiveGiftOption(16, "prem_shopping_bag", "🛍️", "حقيبة تسوق", "Shopping Bag", 15L, GiftTier.MEDIUM, "حقيبة MissLive نيون متوهجة", R.drawable.gift_prm_16, durationMs = 3200L, priority = GiftPriority.NORMAL, pack = GiftPack.PREMIUM),
        LiveGiftOption(17, "prem_luxury_lipstick", "💄", "أحمر شفاه فاخر", "Luxury Lipstick", 15L, GiftTier.MEDIUM, "بريق أحمر شفاه فاخر", R.drawable.gift_prm_17, durationMs = 3000L, priority = GiftPriority.NORMAL, pack = GiftPack.PREMIUM),
        LiveGiftOption(18, "prem_sparkle_ice_cream", "🍦", "آيس كريم براق", "Sparkle Ice Cream", 15L, GiftTier.MEDIUM, "آيس كريم صيفي متلألئ", R.drawable.gift_prm_18, durationMs = 3000L, priority = GiftPriority.NORMAL, pack = GiftPack.PREMIUM),
        LiveGiftOption(19, "prem_glow_gift_box", "🎁", "علبة هدايا", "Glow Gift Box", 20L, GiftTier.MEDIUM, "علبة نيون تنفتح بمفاجآت", R.drawable.gift_prm_19, durationMs = 3400L, priority = GiftPriority.MEGA, pack = GiftPack.PREMIUM),
        LiveGiftOption(20, "prem_golden_ticket", "🎟️", "تذكرة ذهبية", "Golden Ticket", 20L, GiftTier.MEDIUM, "تذكرة VIP ذهبية لامعة", R.drawable.gift_prm_20, durationMs = 3200L, priority = GiftPriority.NORMAL, pack = GiftPack.PREMIUM),
        LiveGiftOption(21, "prem_royal_bouquet", "💐", "باقة ورد فاخرة", "Royal Bouquet", 25L, GiftTier.LUXURY, "باقة ورود ملكية ضخمة", R.drawable.gift_prm_21, durationMs = 3800L, priority = GiftPriority.MEGA, pack = GiftPack.PREMIUM),
        LiveGiftOption(22, "prem_luxury_perfume", "✨", "عطر فرنسي", "Luxury Perfume", 30L, GiftTier.LUXURY, "رذاذ عطر فرنسي ذهبي", R.drawable.gift_prm_22, durationMs = 3800L, priority = GiftPriority.MEGA, pack = GiftPack.PREMIUM),
        LiveGiftOption(23, "prem_celebration_cake", "🎂", "كعكة احتفال", "Celebration Cake", 35L, GiftTier.LUXURY, "كعكة احتفال مضاءة بالشموع", R.drawable.gift_prm_23, durationMs = 4000L, priority = GiftPriority.MEGA, pack = GiftPack.PREMIUM),
        LiveGiftOption(24, "prem_neon_headphones", "🎧", "سماعات نيون", "Neon Headphones", 40L, GiftTier.LUXURY, "سماعات ديسكو بنبضات نيون", R.drawable.gift_prm_24, durationMs = 4000L, priority = GiftPriority.MEGA, pack = GiftPack.PREMIUM),
        LiveGiftOption(25, "prem_luxury_watch", "⌚", "ساعة فاخرة", "Luxury Watch", 45L, GiftTier.LUXURY, "ساعة ذهبية فاخرة متألقة", R.drawable.gift_prm_25, durationMs = 4000L, priority = GiftPriority.MEGA, pack = GiftPack.PREMIUM),
        LiveGiftOption(26, "prem_diamond_ring", "💍", "خاتم ألماس", "Diamond Ring", 50L, GiftTier.LUXURY, "بريق ألماس يملأ الشاشة", R.drawable.gift_prm_26, durationMs = 4200L, priority = GiftPriority.MEGA, pack = GiftPack.PREMIUM),
        LiveGiftOption(27, "prem_royal_crown", "👑", "تاج ملكي", "Royal Crown", 60L, GiftTier.LUXURY, "تاج ملكي ذهبي متوهج", R.drawable.gift_prm_27, durationMs = 4400L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PREMIUM),
        LiveGiftOption(28, "prem_glow_diamond", "💎", "ألماس متوهج", "Glow Diamond", 70L, GiftTier.LUXURY, "ألماسة زرقاء تشع بألوان الطيف", R.drawable.gift_prm_28, durationMs = 4400L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PREMIUM),
        LiveGiftOption(29, "prem_treasure_chest", "🧰", "صندوق كنز", "Treasure Chest", 80L, GiftTier.LUXURY, "كنز ذهبي يتفجر بتوهج", R.drawable.gift_prm_29, durationMs = 4400L, priority = GiftPriority.MEGA, pack = GiftPack.PREMIUM),
        LiveGiftOption(30, "prem_neon_teddy_bear", "🧸", "دب نيون ضخم", "Neon Teddy Bear", 90L, GiftTier.LUXURY, "دب نيون عملاق بإضاءة مزدوجة", R.drawable.gift_prm_30, durationMs = 4600L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PREMIUM),
        LiveGiftOption(31, "prem_grand_fireworks", "🎆", "ألعاب نارية", "Grand Fireworks", 100L, GiftTier.MEGA, "انفجار ألعاب نارية بملء الشاشة", R.drawable.gift_prm_31, durationMs = 4600L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PREMIUM),
        LiveGiftOption(32, "prem_pro_camera", "📷", "كاميرا احترافية", "Pro Camera", 120L, GiftTier.MEGA, "فلاشات تصوير وبساط أحمر", R.drawable.gift_prm_32, durationMs = 4400L, priority = GiftPriority.MEGA, pack = GiftPack.PREMIUM),
        LiveGiftOption(33, "prem_crystal_heel", "👠", "كعب كريستالي", "Crystal Heel", 150L, GiftTier.MEGA, "حذاء كريستالي مضيء فاخر", R.drawable.gift_prm_33, durationMs = 4400L, priority = GiftPriority.MEGA, pack = GiftPack.PREMIUM),
        LiveGiftOption(34, "prem_designer_handbag", "👜", "حقيبة ماركة", "Designer Handbag", 180L, GiftTier.MEGA, "حقيبة ماركة فارهة للتسوق", R.drawable.gift_prm_34, durationMs = 4400L, priority = GiftPriority.MEGA, pack = GiftPack.PREMIUM),
        LiveGiftOption(35, "prem_pearl_necklace", "📿", "عقد لؤلؤ", "Pearl Necklace", 200L, GiftTier.MEGA, "عقد لؤلؤ متوهج ببريق ناعم", R.drawable.gift_prm_35, durationMs = 4400L, priority = GiftPriority.MEGA, pack = GiftPack.PREMIUM),
        LiveGiftOption(36, "prem_golden_trophy", "🏆", "كأس ذهبي", "Golden Trophy", 250L, GiftTier.MEGA, "كأس البطولة الذهبي مع احتفال", R.drawable.gift_prm_36, durationMs = 4800L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PREMIUM),
        LiveGiftOption(37, "prem_dream_balloon", "🎈", "منطاد الأحلام", "Dream Balloon", 300L, GiftTier.MEGA, "منطاد الأحلام النيون في السماء", R.drawable.gift_prm_37, durationMs = 4600L, priority = GiftPriority.MEGA, pack = GiftPack.PREMIUM),
        LiveGiftOption(38, "prem_delivery_truck", "🚚", "شاحنة هدايا", "Delivery Truck", 350L, GiftTier.MEGA, "شاحنة هدايا فاخرة تعبر البث", R.drawable.gift_prm_38, durationMs = 4600L, priority = GiftPriority.MEGA, pack = GiftPack.PREMIUM),
        LiveGiftOption(39, "prem_golden_kite", "🪁", "طائرة ورقية ذهبية", "Golden Kite", 400L, GiftTier.MEGA, "طائرة ذهبية تحلق بوميض", R.drawable.gift_prm_39, durationMs = 4600L, priority = GiftPriority.MEGA, pack = GiftPack.PREMIUM),
        LiveGiftOption(40, "prem_classic_car", "🚗", "سيارة كلاسيكية", "Classic Car", 450L, GiftTier.MEGA, "سيارة كلاسيكية حمراء فاخرة", R.drawable.gift_prm_40, durationMs = 4800L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PREMIUM),
        LiveGiftOption(41, "prem_royal_yacht", "🛥️", "يخت ملكي", "Royal Yacht", 500L, GiftTier.LEGENDARY, "يخت ملكي فاخر يبحر عبر البث", R.drawable.gift_prm_41, durationMs = 5200L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PREMIUM),
        LiveGiftOption(42, "prem_supercar", "🏎️", "سيارة خارقة", "Supercar", 600L, GiftTier.LEGENDARY, "سيارة خارقة ذهبية مع صوت محرك!", R.drawable.gift_prm_42, durationMs = 5200L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PREMIUM),
        LiveGiftOption(43, "prem_private_jet", "🛩️", "طائرة خاصة", "Private Jet", 700L, GiftTier.LEGENDARY, "طائرة خاصة تخترق السحاب", R.drawable.gift_prm_43, durationMs = 5200L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PREMIUM),
        LiveGiftOption(44, "prem_space_rocket", "🚀", "صاروخ فضائي", "Space Rocket", 800L, GiftTier.LEGENDARY, "إطلاق صاروخ فضائي مع دوي هائل", R.drawable.gift_prm_44, durationMs = 5400L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PREMIUM),
        LiveGiftOption(45, "prem_dream_castle", "🏰", "قلعة الأحلام", "Dream Castle", 900L, GiftTier.LEGENDARY, "قلعة الأحلام وسط ألعاب نارية", R.drawable.gift_prm_45, durationMs = 5500L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PREMIUM),
        LiveGiftOption(46, "prem_airship", "🎈", "منطاد فاخر", "Airship", 1000L, GiftTier.LEGENDARY, "منطاد ذهبي أسطوري يعبر الشاشة", R.drawable.gift_prm_46, durationMs = 5400L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PREMIUM),
        LiveGiftOption(47, "prem_golden_wings", "🪽", "أجنحة ذهبية", "Golden Wings", 1100L, GiftTier.LEGENDARY, "أجنحة ذهبية متوهجة تملأ البث", R.drawable.gift_prm_47, durationMs = 5600L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PREMIUM),
        LiveGiftOption(48, "prem_royal_palace", "🕌", "قصر ملكي", "Royal Palace", 1200L, GiftTier.LEGENDARY, "قصر ملكي مضاء بالذهب والنجوم", R.drawable.gift_prm_48, durationMs = 5600L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PREMIUM),
        LiveGiftOption(49, "prem_spaceship", "🛸", "سفينة فضائية", "Spaceship", 1500L, GiftTier.LEGENDARY, "سفينة فضائية تخترق الشاشة", R.drawable.gift_prm_49, durationMs = 5800L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PREMIUM),
        LiveGiftOption(50, "prem_cosmic_planet", "🪐", "كوكب مضيء", "Cosmic Planet", 2000L, GiftTier.APEX, "كوكب كوني متوهج بحلقات نيون ساحرة!", R.drawable.gift_prm_50, durationMs = 6200L, priority = GiftPriority.LEGENDARY, pack = GiftPack.PREMIUM),
    )

    val shoppingGifts: List<LiveGiftOption> = listOf(
        LiveGiftOption(1, "shop_rose", "🌹", "وردة", "Rose", 1L, GiftTier.SIMPLE, "تطاير ورود حمراء رقيقة", R.drawable.gift_shp_01, durationMs = 2400L, priority = GiftPriority.NORMAL, pack = GiftPack.SHOPPING),
        LiveGiftOption(2, "shop_heart", "❤️", "قلب", "Heart", 1L, GiftTier.SIMPLE, "نبضات قلوب حمراء لطيفة", R.drawable.gift_shp_02, durationMs = 2400L, priority = GiftPriority.NORMAL, pack = GiftPack.SHOPPING),
        LiveGiftOption(3, "shop_like", "👍", "كبسة / إعجاب", "Like", 1L, GiftTier.SIMPLE, "إعجاب فوري يلمع على البث", R.drawable.gift_shp_03, durationMs = 2400L, priority = GiftPriority.NORMAL, pack = GiftPack.SHOPPING),
        LiveGiftOption(4, "shop_star", "⭐", "نجمة", "Star", 2L, GiftTier.SIMPLE, "وميض نجمة ذهبية سريعة", R.drawable.gift_shp_04, durationMs = 2500L, priority = GiftPriority.NORMAL, pack = GiftPack.SHOPPING),
        LiveGiftOption(5, "shop_coin", "🪙", "عملة", "Coin", 2L, GiftTier.SIMPLE, "رنين عملة MissLive", R.drawable.gift_shp_05, useMissLiveCoinArt = true, durationMs = 2600L, priority = GiftPriority.NORMAL, pack = GiftPack.SHOPPING),
        LiveGiftOption(6, "shop_coffee", "☕", "قهوة", "Coffee", 3L, GiftTier.SIMPLE, "كوب قهوة ساخن مع بخار", R.drawable.gift_shp_06, durationMs = 2600L, priority = GiftPriority.NORMAL, pack = GiftPack.SHOPPING),
        LiveGiftOption(7, "shop_lollipop", "🍭", "مصاصة", "Lollipop", 3L, GiftTier.SIMPLE, "مصاصة ملونة مرحة", R.drawable.gift_shp_07, durationMs = 2600L, priority = GiftPriority.NORMAL, pack = GiftPack.SHOPPING),
        LiveGiftOption(8, "shop_balloon", "🎈", "بالون", "Balloon", 5L, GiftTier.SIMPLE, "بالون أحمر يرتفع للأعلى", R.drawable.gift_shp_08, durationMs = 2800L, priority = GiftPriority.NORMAL, pack = GiftPack.SHOPPING),
        LiveGiftOption(9, "shop_candy", "🍬", "حلوى", "Candy", 5L, GiftTier.SIMPLE, "حلوى ملونة تتناثر بلطف", R.drawable.gift_shp_09, durationMs = 2600L, priority = GiftPriority.NORMAL, pack = GiftPack.SHOPPING),
        LiveGiftOption(10, "shop_bell", "🔔", "جرس", "Bell", 5L, GiftTier.SIMPLE, "جرس ذهبي يدق برنين نقي", R.drawable.gift_shp_10, durationMs = 2700L, priority = GiftPriority.NORMAL, pack = GiftPack.SHOPPING),
        LiveGiftOption(11, "shop_ribbon", "🎀", "شريطة", "Ribbon", 5L, GiftTier.MEDIUM, "شريطة حمراء احتفالية", R.drawable.gift_shp_11, durationMs = 2800L, priority = GiftPriority.NORMAL, pack = GiftPack.SHOPPING),
        LiveGiftOption(12, "shop_glasses", "🕶️", "نظارة", "Glasses", 10L, GiftTier.MEDIUM, "نظارة عصرية أنيقة", R.drawable.gift_shp_12, durationMs = 3000L, priority = GiftPriority.NORMAL, pack = GiftPack.SHOPPING),
        LiveGiftOption(13, "shop_hat", "👒", "قبعة", "Hat", 10L, GiftTier.MEDIUM, "قبعة أنيقة تطير برشاقة", R.drawable.gift_shp_13, durationMs = 3000L, priority = GiftPriority.NORMAL, pack = GiftPack.SHOPPING),
        LiveGiftOption(14, "shop_mic", "🎤", "ميكروفون", "Mic", 10L, GiftTier.MEDIUM, "ميكروفون بموجات صوتية", R.drawable.gift_shp_14, durationMs = 3200L, priority = GiftPriority.MEGA, pack = GiftPack.SHOPPING),
        LiveGiftOption(15, "shop_cupcake", "🧁", "كب كيك", "Cupcake", 12L, GiftTier.MEDIUM, "كب كيك احتفالي لذيذ", R.drawable.gift_shp_15, durationMs = 3000L, priority = GiftPriority.NORMAL, pack = GiftPack.SHOPPING),
        LiveGiftOption(16, "shop_shopping_bag", "🛍️", "حقيبة", "Shopping Bag", 15L, GiftTier.MEDIUM, "حقيبة تسوق تخرج هدايا", R.drawable.gift_shp_16, durationMs = 3200L, priority = GiftPriority.NORMAL, pack = GiftPack.SHOPPING),
        LiveGiftOption(17, "shop_lipstick", "💄", "أحمر شفاه", "Lipstick", 15L, GiftTier.MEDIUM, "أحمر شفاه أنيق متوهج", R.drawable.gift_shp_17, durationMs = 3000L, priority = GiftPriority.NORMAL, pack = GiftPack.SHOPPING),
        LiveGiftOption(18, "shop_ice_cream", "🍦", "آيس كريم", "Ice Cream", 15L, GiftTier.MEDIUM, "آيس كريم صيفي بارد", R.drawable.gift_shp_18, durationMs = 3000L, priority = GiftPriority.NORMAL, pack = GiftPack.SHOPPING),
        LiveGiftOption(19, "shop_gift_box", "🎁", "علبة هدية", "Gift Box", 20L, GiftTier.MEDIUM, "علبة هدية تنفتح بمفاجآت", R.drawable.gift_shp_19, durationMs = 3400L, priority = GiftPriority.MEGA, pack = GiftPack.SHOPPING),
        LiveGiftOption(20, "shop_ticket", "🎟️", "تذكرة", "Ticket", 20L, GiftTier.MEDIUM, "تذكرة ذهبية تلمع على الشاشة", R.drawable.gift_shp_20, durationMs = 3200L, priority = GiftPriority.NORMAL, pack = GiftPack.SHOPPING),
        LiveGiftOption(21, "shop_bouquet", "💐", "باقة ورد", "Bouquet", 25L, GiftTier.LUXURY, "باقة ورد جميلة تملأ الشاشة", R.drawable.gift_shp_21, durationMs = 3800L, priority = GiftPriority.MEGA, pack = GiftPack.SHOPPING),
        LiveGiftOption(22, "shop_perfume", "🧴", "عطر", "Perfume", 30L, GiftTier.LUXURY, "رذاذ عطر أنيق متلألئ", R.drawable.gift_shp_22, durationMs = 3800L, priority = GiftPriority.MEGA, pack = GiftPack.SHOPPING),
        LiveGiftOption(23, "shop_cake", "🎂", "كعكة", "Cake", 35L, GiftTier.LUXURY, "كعكة عيد ميلاد بالشموع", R.drawable.gift_shp_23, durationMs = 4000L, priority = GiftPriority.MEGA, pack = GiftPack.SHOPPING),
        LiveGiftOption(24, "shop_headphones", "🎧", "سماعات", "Headphones", 40L, GiftTier.LUXURY, "سماعات موسيقية متوهجة", R.drawable.gift_shp_24, durationMs = 4000L, priority = GiftPriority.MEGA, pack = GiftPack.SHOPPING),
        LiveGiftOption(25, "shop_watch", "⌚", "ساعة", "Watch", 45L, GiftTier.LUXURY, "ساعة أنيقة بعقارب ذهبية", R.drawable.gift_shp_25, durationMs = 4000L, priority = GiftPriority.MEGA, pack = GiftPack.SHOPPING),
        LiveGiftOption(26, "shop_ring", "💍", "خاتم", "Ring", 50L, GiftTier.LUXURY, "خاتم ألماس لامع", R.drawable.gift_shp_26, durationMs = 4200L, priority = GiftPriority.MEGA, pack = GiftPack.SHOPPING),
        LiveGiftOption(27, "shop_crown", "👑", "تاج", "Crown", 60L, GiftTier.LUXURY, "تاج ذهبي ملكي", R.drawable.gift_shp_27, durationMs = 4400L, priority = GiftPriority.LEGENDARY, pack = GiftPack.SHOPPING),
        LiveGiftOption(28, "shop_diamond", "💎", "ماسة", "Diamond", 70L, GiftTier.LUXURY, "ماسة براقة تضيء البث", R.drawable.gift_shp_28, durationMs = 4400L, priority = GiftPriority.LEGENDARY, pack = GiftPack.SHOPPING),
        LiveGiftOption(29, "shop_treasure_chest", "🧰", "صندوق كنز", "Treasure Chest", 80L, GiftTier.LUXURY, "صندوق ينفتح عن كنز ذهبي", R.drawable.gift_shp_29, durationMs = 4400L, priority = GiftPriority.MEGA, pack = GiftPack.SHOPPING),
        LiveGiftOption(30, "shop_teddy_bear", "🧸", "دب لعبة", "Teddy Bear", 90L, GiftTier.LUXURY, "دب لطيف عملاق يلوح بحب", R.drawable.gift_shp_30, durationMs = 4600L, priority = GiftPriority.LEGENDARY, pack = GiftPack.SHOPPING),
        LiveGiftOption(31, "shop_fireworks", "🎆", "ألعاب نارية", "Fireworks", 100L, GiftTier.MEGA, "انفجار ألعاب نارية احتفالية", R.drawable.gift_shp_31, durationMs = 4600L, priority = GiftPriority.LEGENDARY, pack = GiftPack.SHOPPING),
        LiveGiftOption(32, "shop_camera", "📷", "كاميرا", "Camera", 120L, GiftTier.MEGA, "فلاشات كاميرا وسجادة حمراء", R.drawable.gift_shp_32, durationMs = 4400L, priority = GiftPriority.MEGA, pack = GiftPack.SHOPPING),
        LiveGiftOption(33, "shop_high_heel", "👠", "حذاء كعب", "High Heel", 150L, GiftTier.MEGA, "كعب أنيق يلمع ببريق أحمر", R.drawable.gift_shp_33, durationMs = 4400L, priority = GiftPriority.MEGA, pack = GiftPack.SHOPPING),
        LiveGiftOption(34, "shop_handbag", "👜", "حقيبة يد", "Handbag", 180L, GiftTier.MEGA, "حقيبة يد فاخرة للتسوق", R.drawable.gift_shp_34, durationMs = 4400L, priority = GiftPriority.MEGA, pack = GiftPack.SHOPPING),
        LiveGiftOption(35, "shop_necklace", "📿", "قلادة", "Necklace", 200L, GiftTier.MEGA, "قلادة ذهبية فاخرة", R.drawable.gift_shp_35, durationMs = 4400L, priority = GiftPriority.MEGA, pack = GiftPack.SHOPPING),
        LiveGiftOption(36, "shop_trophy", "🏆", "كأس", "Trophy", 250L, GiftTier.MEGA, "كأس فوز ذهبي لامع", R.drawable.gift_shp_36, durationMs = 4800L, priority = GiftPriority.LEGENDARY, pack = GiftPack.SHOPPING),
        LiveGiftOption(37, "shop_hot_air_balloon", "🎈", "منطاد", "Hot Air Balloon", 300L, GiftTier.MEGA, "منطاد ملون يحلق في السماء", R.drawable.gift_shp_37, durationMs = 4600L, priority = GiftPriority.MEGA, pack = GiftPack.SHOPPING),
        LiveGiftOption(38, "shop_delivery_truck", "🚚", "شاحنة", "Delivery Truck", 350L, GiftTier.MEGA, "شاحنة توصيل سريعة تعبر البث", R.drawable.gift_shp_38, durationMs = 4600L, priority = GiftPriority.MEGA, pack = GiftPack.SHOPPING),
        LiveGiftOption(39, "shop_paper_plane", "✈️", "طائرة ورقية", "Paper Plane", 400L, GiftTier.MEGA, "طائرة ورقية تنطلق برشاقة", R.drawable.gift_shp_39, durationMs = 4600L, priority = GiftPriority.MEGA, pack = GiftPack.SHOPPING),
        LiveGiftOption(40, "shop_car", "🚗", "سيارة", "Car", 450L, GiftTier.MEGA, "سيارة حمراء سريعة تعبر الشاشة", R.drawable.gift_shp_40, durationMs = 4800L, priority = GiftPriority.LEGENDARY, pack = GiftPack.SHOPPING),
        LiveGiftOption(41, "shop_yacht", "🛥️", "يخت", "Yacht", 500L, GiftTier.LEGENDARY, "يخت فاخر يبحر عبر البث", R.drawable.gift_shp_41, durationMs = 5200L, priority = GiftPriority.LEGENDARY, pack = GiftPack.SHOPPING),
        LiveGiftOption(42, "shop_sportscar", "🏎️", "سيارة سباق", "Sportscar", 600L, GiftTier.LEGENDARY, "سيارة سباق مع صوت محرك قوي", R.drawable.gift_shp_42, durationMs = 5200L, priority = GiftPriority.LEGENDARY, pack = GiftPack.SHOPPING),
        LiveGiftOption(43, "shop_jet", "🛩️", "طائرة", "Jet", 700L, GiftTier.LEGENDARY, "طائرة نفاثة تخترق السحاب", R.drawable.gift_shp_43, durationMs = 5200L, priority = GiftPriority.LEGENDARY, pack = GiftPack.SHOPPING),
        LiveGiftOption(44, "shop_rocket", "🚀", "صاروخ", "Rocket", 800L, GiftTier.LEGENDARY, "إطلاق صاروخ فضائي مع لهب ودوي", R.drawable.gift_shp_44, durationMs = 5400L, priority = GiftPriority.LEGENDARY, pack = GiftPack.SHOPPING),
        LiveGiftOption(45, "shop_castle", "🏰", "قلعة", "Castle", 900L, GiftTier.LEGENDARY, "قلعة أسطورية وسط ألعاب نارية", R.drawable.gift_shp_45, durationMs = 5500L, priority = GiftPriority.LEGENDARY, pack = GiftPack.SHOPPING),
        LiveGiftOption(46, "shop_zeppelin", "🛸", "منطاد كبير", "Zeppelin", 1000L, GiftTier.LEGENDARY, "منطاد كبير يعبر سماء البث", R.drawable.gift_shp_46, durationMs = 5400L, priority = GiftPriority.LEGENDARY, pack = GiftPack.SHOPPING),
        LiveGiftOption(47, "shop_wings", "🪽", "أجنحة", "Wings", 1100L, GiftTier.LEGENDARY, "أجنحة ملائكية مضيئة بملء الشاشة", R.drawable.gift_shp_47, durationMs = 5600L, priority = GiftPriority.LEGENDARY, pack = GiftPack.SHOPPING),
        LiveGiftOption(48, "shop_palace", "🕌", "قصر", "Palace", 1200L, GiftTier.LEGENDARY, "قصر ملكي مضاء بالذهب", R.drawable.gift_shp_48, durationMs = 5600L, priority = GiftPriority.LEGENDARY, pack = GiftPack.SHOPPING),
        LiveGiftOption(49, "shop_spaceship", "🚀", "سفينة فضاء", "Spaceship", 1500L, GiftTier.LEGENDARY, "انطلاق سفينة فضاء عبر المجرة", R.drawable.gift_shp_49, durationMs = 5800L, priority = GiftPriority.LEGENDARY, pack = GiftPack.SHOPPING),
        LiveGiftOption(50, "shop_planet", "🪐", "كوكب", "Planet", 2000L, GiftTier.APEX, "كوكب بحلقات متوهجة يملأ الشاشة!", R.drawable.gift_shp_50, durationMs = 6200L, priority = GiftPriority.LEGENDARY, pack = GiftPack.SHOPPING),
    )

    val armoredAnimalGifts: List<LiveGiftOption> get() = LiveLuxuryGiftsCatalog.armoredAnimalGifts
    val vehicleGifts: List<LiveGiftOption> get() = LiveLuxuryGiftsCatalog.vehicleGifts

    val defaultGifts: List<LiveGiftOption> =
        armoredAnimalGifts + vehicleGifts + photorealisticGifts + premiumGifts + shoppingGifts

    val allGifts: List<LiveGiftOption> get() = defaultGifts

    fun defaultDrawableFor(giftId: String): Int? =
        defaultGifts.firstOrNull { it.id == giftId }?.artResId

    fun formatCoinCost(cost: Long): String = when {
        cost >= 1000L && cost % 1000L == 0L -> "${cost / 1000L}K"
        cost >= 1000L -> String.format(java.util.Locale.US, "%.1fK", cost / 1000f)
        else -> cost.toString()
    }
}
