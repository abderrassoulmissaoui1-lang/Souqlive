package com.example.data.storage

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.data.model.Product
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Controls what the main center screen displays:
 * live TikTok-style broadcasts or the interactive products catalog grid.
 */
enum class FeedDisplayMode(val code: String) {
    STREAMS("STREAMS"),
    PRODUCTS("PRODUCTS");

    companion object {
        fun fromCode(code: String?): FeedDisplayMode =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: STREAMS
    }
}

object LocalAppStore {
    private const val PREFS_NAME = "misslive_app_prefs"
    private const val KEY_FEED_MODE = "feed_display_mode"
    private const val KEY_FAVORITES = "favorite_product_ids"
    private const val KEY_PRODUCT_IMG_PREFIX = "prod_img_"
    private const val KEY_PRODUCT_NAME_IMG_PREFIX = "prod_name_img_"
    private const val IMAGES_DIR = "product_images"
    private const val MAX_DIM_PX = 960
    private const val JPEG_QUALITY = 84

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // --- Feed Display Mode (Streams vs Products) ---

    fun loadFeedMode(context: Context): FeedDisplayMode =
        FeedDisplayMode.fromCode(prefs(context).getString(KEY_FEED_MODE, FeedDisplayMode.STREAMS.code))

    fun saveFeedMode(context: Context, mode: FeedDisplayMode) {
        prefs(context).edit().putString(KEY_FEED_MODE, mode.code).apply()
    }

    // --- Favorite / Wishlist Products ---

    fun loadFavorites(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_FAVORITES, emptySet())?.toSet().orEmpty()

    fun toggleFavorite(context: Context, productId: String): Set<String> {
        val current = loadFavorites(context).toMutableSet()
        if (!current.add(productId)) {
            current.remove(productId)
        }
        prefs(context).edit().putStringSet(KEY_FAVORITES, current).apply()
        return current
    }

    // --- Zero-permission Product Photo Upload & Persistence ---

    /**
     * Copies and downscales a picked Photo Picker image into app-private storage so it
     * remains readable across restarts without requesting any storage permissions.
     */
    fun savePickedProductImage(context: Context, sourceUri: Uri): String? {
        return runCatching {
            val dir = File(context.filesDir, IMAGES_DIR).apply { if (!exists()) mkdirs() }
            val outFile = File(dir, "prod_${UUID.randomUUID().toString().replace("-", "").take(12)}.jpg")

            val original = context.contentResolver.openInputStream(sourceUri)?.use { input ->
                BitmapFactory.decodeStream(input)
            } ?: return null

            val maxSide = max(original.width, original.height)
            val scaled = if (maxSide > MAX_DIM_PX) {
                val ratio = MAX_DIM_PX.toFloat() / maxSide.toFloat()
                Bitmap.createScaledBitmap(
                    original,
                    (original.width * ratio).roundToInt().coerceAtLeast(1),
                    (original.height * ratio).roundToInt().coerceAtLeast(1),
                    true,
                )
            } else {
                original
            }

            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, fos)
            }
            if (scaled !== original) scaled.recycle()
            original.recycle()
            outFile.absolutePath
        }.getOrNull()
    }

    fun bindLocalImageToProduct(
        context: Context,
        productId: String,
        streamId: String,
        productName: String,
        localPath: String,
    ) {
        val editor = prefs(context).edit()
        if (productId.isNotBlank()) {
            editor.putString("$KEY_PRODUCT_IMG_PREFIX$productId", localPath)
        }
        val key = productNameKey(streamId, productName)
        if (key.isNotBlank()) {
            editor.putString("$KEY_PRODUCT_NAME_IMG_PREFIX$key", localPath)
        }
        editor.apply()
    }

    fun resolveLocalImageFile(context: Context, product: Product): File? {
        val p = prefs(context)
        val directPath = p.getString("$KEY_PRODUCT_IMG_PREFIX${product.id}", null)
            ?: p.getString("$KEY_PRODUCT_NAME_IMG_PREFIX${productNameKey(product.streamId, product.name)}", null)
            ?: return null
        val file = File(directPath)
        return if (file.exists() && file.length() > 0L) file else null
    }

    /**
     * Returns an image model consumable by Coil AsyncImage:
     * a valid HTTPS URL if provided, otherwise a locally saved product JPEG File, else null.
     */
    fun resolveProductImageModel(context: Context, product: Product): Any? {
        val cleanUrl = product.imageUrl.trim()
        if (cleanUrl.startsWith("https://")) return cleanUrl
        return resolveLocalImageFile(context, product)
    }

    private const val KEY_ONBOARDING_DONE = "tt_onboarding_done"
    private const val KEY_BIRTH_DAY = "tt_birth_day"
    private const val KEY_BIRTH_MONTH = "tt_birth_month"
    private const val KEY_BIRTH_YEAR = "tt_birth_year"
    private const val KEY_NICKNAME = "tt_nickname"
    private const val KEY_HANDLE = "tt_handle"
    private const val KEY_BIO = "tt_bio"
    private const val KEY_DATA_SAVER = "tt_data_saver"
    private const val KEY_LIKED_STREAMS = "tt_liked_stream_ids"

    // --- TikTok-style Onboarding & Profile Metadata (stored locally so Firestore rules stay strict) ---

    data class OnboardingProfileData(
        val completed: Boolean = false,
        val birthDay: Int = 22,
        val birthMonth: Int = 4,
        val birthYear: Int = 1995,
        val nickname: String = "",
        val handle: String = "",
        val bio: String = "",
        val dataSaverEnabled: Boolean = false,
    )

    fun loadOnboardingData(context: Context): OnboardingProfileData {
        val p = prefs(context)
        return OnboardingProfileData(
            completed = p.getBoolean(KEY_ONBOARDING_DONE, false),
            birthDay = p.getInt(KEY_BIRTH_DAY, 22).coerceIn(1, 31),
            birthMonth = p.getInt(KEY_BIRTH_MONTH, 4).coerceIn(1, 12),
            birthYear = p.getInt(KEY_BIRTH_YEAR, 1995).coerceIn(1930, 2012),
            nickname = p.getString(KEY_NICKNAME, "").orEmpty(),
            handle = p.getString(KEY_HANDLE, "").orEmpty(),
            bio = p.getString(KEY_BIO, "").orEmpty(),
            dataSaverEnabled = p.getBoolean(KEY_DATA_SAVER, false),
        )
    }

    fun saveBirthday(context: Context, day: Int, month: Int, year: Int) {
        prefs(context).edit()
            .putInt(KEY_BIRTH_DAY, day.coerceIn(1, 31))
            .putInt(KEY_BIRTH_MONTH, month.coerceIn(1, 12))
            .putInt(KEY_BIRTH_YEAR, year.coerceIn(1930, 2012))
            .apply()
    }

    fun saveNicknameAndComplete(context: Context, nickname: String, email: String = "") {
        val cleanNick = nickname.trim().take(30)
        val baseHandle = when {
            email.contains("@") -> email.substringBefore("@")
            cleanNick.isNotBlank() -> cleanNick
            else -> "misslive.user"
        }.lowercase()
            .replace(Regex("[^a-z0-9._]"), "")
            .ifBlank { "misslive.shop" }
            .take(22)
        prefs(context).edit()
            .putString(KEY_NICKNAME, cleanNick)
            .putString(KEY_HANDLE, "@$baseHandle")
            .putBoolean(KEY_ONBOARDING_DONE, true)
            .apply()
    }

    fun saveBio(context: Context, bio: String) {
        prefs(context).edit().putString(KEY_BIO, bio.trim().take(120)).apply()
    }

    fun saveDataSaver(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_DATA_SAVER, enabled).apply()
    }

    fun loadLikedStreamIds(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_LIKED_STREAMS, emptySet())?.toSet().orEmpty()

    fun toggleLikedStream(context: Context, streamId: String): Set<String> {
        val current = loadLikedStreamIds(context).toMutableSet()
        if (!current.add(streamId)) current.remove(streamId)
        prefs(context).edit().putStringSet(KEY_LIKED_STREAMS, current).apply()
        return current
    }

    fun computeCacheSizeBytes(context: Context): Long {
        val cacheBytes = runCatching { context.cacheDir.walkTopDown().filter { it.isFile }.sumOf { it.length() } }.getOrDefault(0L)
        return cacheBytes
    }

    fun clearAppCache(context: Context): Long {
        val before = computeCacheSizeBytes(context)
        runCatching {
            context.cacheDir.listFiles()?.forEach { child ->
                if (child.isDirectory) child.deleteRecursively() else child.delete()
            }
        }
        return before
    }

    // --- Per-User Profile Avatar & Account Background Banner (Zero-permission Photo Picker) ---

    private const val PROFILE_IMAGES_DIR = "profile_images"
    private const val KEY_PROFILE_AVATAR_PREFIX = "profile_avatar_"
    private const val KEY_PROFILE_BANNER_PREFIX = "profile_banner_"

    private fun safeUserKey(userId: String): String =
        userId.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "guest" }

    fun savePickedProfileImage(context: Context, sourceUri: Uri, prefix: String = "avatar"): String? {
        return runCatching {
            val dir = File(context.filesDir, PROFILE_IMAGES_DIR).apply { if (!exists()) mkdirs() }
            val outFile = File(dir, "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(12)}.jpg")

            val original = context.contentResolver.openInputStream(sourceUri)?.use { input ->
                BitmapFactory.decodeStream(input)
            } ?: return null

            val maxSide = max(original.width, original.height)
            val targetMax = if (prefix == "banner") 1280 else 720
            val scaled = if (maxSide > targetMax) {
                val ratio = targetMax.toFloat() / maxSide.toFloat()
                Bitmap.createScaledBitmap(
                    original,
                    (original.width * ratio).roundToInt().coerceAtLeast(1),
                    (original.height * ratio).roundToInt().coerceAtLeast(1),
                    true,
                )
            } else {
                original
            }

            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, fos)
            }
            if (scaled !== original) scaled.recycle()
            original.recycle()
            outFile.absolutePath
        }.getOrNull()
    }

    fun saveProfileAvatarPath(context: Context, userId: String, localPath: String) {
        val key = "$KEY_PROFILE_AVATAR_PREFIX${safeUserKey(userId)}"
        val previous = prefs(context).getString(key, null)
        if (!previous.isNullOrBlank() && previous != localPath) {
            runCatching { File(previous).delete() }
        }
        prefs(context).edit().putString(key, localPath).apply()
    }

    fun loadProfileAvatarFile(context: Context, userId: String): File? {
        val path = prefs(context).getString("$KEY_PROFILE_AVATAR_PREFIX${safeUserKey(userId)}", null)
            ?: return null
        val file = File(path)
        return if (file.exists() && file.length() > 0L) file else null
    }

    fun saveProfileBannerPath(context: Context, userId: String, localPath: String) {
        val key = "$KEY_PROFILE_BANNER_PREFIX${safeUserKey(userId)}"
        val previous = prefs(context).getString(key, null)
        if (!previous.isNullOrBlank() && previous != localPath) {
            runCatching { File(previous).delete() }
        }
        prefs(context).edit().putString(key, localPath).apply()
    }

    fun loadProfileBannerFile(context: Context, userId: String): File? {
        val path = prefs(context).getString("$KEY_PROFILE_BANNER_PREFIX${safeUserKey(userId)}", null)
            ?: return null
        val file = File(path)
        return if (file.exists() && file.length() > 0L) file else null
    }

    fun clearProfileBanner(context: Context, userId: String) {
        val key = "$KEY_PROFILE_BANNER_PREFIX${safeUserKey(userId)}"
        val previous = prefs(context).getString(key, null)
        if (!previous.isNullOrBlank()) {
            runCatching { File(previous).delete() }
        }
        prefs(context).edit().remove(key).apply()
    }

    // --- Zero-permission Reels Video Upload & Persistence ---

    private const val REELS_DIR = "reels_videos"
    private const val KEY_REELS_JSON = "misslive_reels_json"

    data class ReelVideoItem(
        val id: String,
        val ownerId: String,
        val ownerName: String,
        val caption: String,
        val category: String,
        val priceLabel: String,
        val localVideoPath: String,
        val createdAtMs: Long,
        val likeCount: Long = 0L,
        val isLiked: Boolean = false,
        val musicTitle: String = "",
        val musicArtist: String = "",
        val musicLocalPath: String = "",
        val musicRemoteUrl: String = "",
        val musicLicenseLabel: String = "",
        val musicIsCopyrightFree: Boolean = false,
        val musicCountryCode: String = "",
        val musicStartMs: Long = 0L,
        val musicVolume: Float = 0.85f,
        val videoVolume: Float = 0.45f,
    )

    /**
     * Copies a video selected via the zero-permission Android Photo Picker into
     * app-private storage so it remains playable without requesting storage permissions.
     */
    fun savePickedReelVideo(context: Context, sourceUri: Uri): String? {
        return runCatching {
            val dir = File(context.filesDir, REELS_DIR).apply { if (!exists()) mkdirs() }
            val outFile = File(dir, "reel_${UUID.randomUUID().toString().replace("-", "").take(12)}.mp4")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output, bufferSize = 32 * 1024)
                }
            } ?: return null
            if (outFile.length() > 0L) outFile.absolutePath else {
                outFile.delete()
                null
            }
        }.getOrNull()
    }

    fun loadReels(context: Context): List<ReelVideoItem> {
        val raw = prefs(context).getString(KEY_REELS_JSON, null) ?: return emptyList()
        return runCatching {
            val arr = org.json.JSONArray(raw)
            val result = mutableListOf<ReelVideoItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val path = obj.optString("localVideoPath", "")
                val file = File(path)
                if (file.exists() && file.length() > 0L) {
                    result.add(
                        ReelVideoItem(
                            id = obj.optString("id"),
                            ownerId = obj.optString("ownerId"),
                            ownerName = obj.optString("ownerName"),
                            caption = obj.optString("caption"),
                            category = obj.optString("category", "أزياء"),
                            priceLabel = obj.optString("priceLabel"),
                            localVideoPath = path,
                            createdAtMs = obj.optLong("createdAtMs", 0L),
                            likeCount = obj.optLong("likeCount", 0L),
                            isLiked = obj.optBoolean("isLiked", false),
                            musicTitle = obj.optString("musicTitle", ""),
                            musicArtist = obj.optString("musicArtist", ""),
                            musicLocalPath = obj.optString("musicLocalPath", ""),
                            musicRemoteUrl = obj.optString("musicRemoteUrl", ""),
                            musicLicenseLabel = obj.optString("musicLicenseLabel", ""),
                            musicIsCopyrightFree = obj.optBoolean("musicIsCopyrightFree", false),
                            musicCountryCode = obj.optString("musicCountryCode", ""),
                            musicStartMs = obj.optLong("musicStartMs", 0L).coerceAtLeast(0L),
                            musicVolume = obj.optDouble("musicVolume", 0.85).toFloat().coerceIn(0f, 1f),
                            videoVolume = obj.optDouble("videoVolume", 0.45).toFloat().coerceIn(0f, 1f),
                        )
                    )
                }
            }
            result.sortedByDescending { it.createdAtMs }
        }.getOrDefault(emptyList())
    }

    private fun saveReelsList(context: Context, items: List<ReelVideoItem>) {
        val arr = org.json.JSONArray()
        items.forEach { item ->
            arr.put(
                org.json.JSONObject().apply {
                    put("id", item.id)
                    put("ownerId", item.ownerId)
                    put("ownerName", item.ownerName)
                    put("caption", item.caption)
                    put("category", item.category)
                    put("priceLabel", item.priceLabel)
                    put("localVideoPath", item.localVideoPath)
                    put("createdAtMs", item.createdAtMs)
                    put("likeCount", item.likeCount)
                    put("isLiked", item.isLiked)
                    put("musicTitle", item.musicTitle)
                    put("musicArtist", item.musicArtist)
                    put("musicLocalPath", item.musicLocalPath)
                    put("musicRemoteUrl", item.musicRemoteUrl)
                    put("musicLicenseLabel", item.musicLicenseLabel)
                    put("musicIsCopyrightFree", item.musicIsCopyrightFree)
                    put("musicCountryCode", item.musicCountryCode)
                    put("musicStartMs", item.musicStartMs)
                    put("musicVolume", item.musicVolume.toDouble())
                    put("videoVolume", item.videoVolume.toDouble())
                }
            )
        }
        prefs(context).edit().putString(KEY_REELS_JSON, arr.toString()).apply()
    }

    fun addReel(context: Context, item: ReelVideoItem): List<ReelVideoItem> {
        val updated = listOf(item) + loadReels(context)
        saveReelsList(context, updated)
        return updated
    }

    fun toggleReelLike(context: Context, reelId: String): List<ReelVideoItem> {
        val updated = loadReels(context).map { item ->
            if (item.id == reelId) {
                val nowLiked = !item.isLiked
                item.copy(
                    isLiked = nowLiked,
                    likeCount = (item.likeCount + if (nowLiked) 1L else -1L).coerceAtLeast(0L),
                )
            } else {
                item
            }
        }
        saveReelsList(context, updated)
        return updated
    }

    fun deleteReel(context: Context, reelId: String): List<ReelVideoItem> {
        val current = loadReels(context)
        val target = current.firstOrNull { it.id == reelId }
        val updated = current.filterNot { it.id == reelId }
        target?.let { removed ->
            runCatching { File(removed.localVideoPath).delete() }
            if (removed.musicLocalPath.isNotBlank() &&
                updated.none { it.musicLocalPath == removed.musicLocalPath }
            ) {
                runCatching { File(removed.musicLocalPath).delete() }
            }
        }
        saveReelsList(context, updated)
        return updated
    }

    // --- Hierarchical Categories Store (parent_id tree, editable locally & sync-ready) ---

    private const val KEY_CATEGORIES_JSON = "misslive_categories_parent_tree_json"

    fun loadCategories(context: Context): List<com.example.data.model.ProductCategory> {
        val raw = prefs(context).getString(KEY_CATEGORIES_JSON, null)
            ?: return com.example.data.model.AppCatalog.defaultProductCategories
        return runCatching {
            val arr = org.json.JSONArray(raw)
            if (arr.length() == 0) return com.example.data.model.AppCatalog.defaultProductCategories
            val list = mutableListOf<com.example.data.model.ProductCategory>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val parentRaw = if (obj.isNull("parent_id")) null else obj.optString("parent_id").ifBlank { null }
                list.add(
                    com.example.data.model.ProductCategory(
                        id = obj.optString("id"),
                        name = obj.optString("name"),
                        parent_id = parentRaw,
                        sortOrder = obj.optInt("sortOrder", i),
                    )
                )
            }
            list.sortedBy { it.sortOrder }
        }.getOrDefault(com.example.data.model.AppCatalog.defaultProductCategories)
    }

    fun saveCategories(context: Context, categories: List<com.example.data.model.ProductCategory>) {
        val arr = org.json.JSONArray()
        categories.forEachIndexed { idx, cat ->
            arr.put(
                org.json.JSONObject().apply {
                    put("id", cat.id)
                    put("name", cat.name.trim())
                    if (cat.parent_id.isNullOrBlank()) {
                        put("parent_id", org.json.JSONObject.NULL)
                    } else {
                        put("parent_id", cat.parent_id)
                    }
                    put("sortOrder", idx)
                }
            )
        }
        prefs(context).edit().putString(KEY_CATEGORIES_JSON, arr.toString()).apply()
    }

    fun upsertCategory(
        context: Context,
        category: com.example.data.model.ProductCategory,
    ): List<com.example.data.model.ProductCategory> {
        val current = loadCategories(context).toMutableList()
        val existingIdx = current.indexOfFirst { it.id == category.id }
        if (existingIdx >= 0) {
            current[existingIdx] = category
        } else {
            current.add(category.copy(sortOrder = current.size))
        }
        saveCategories(context, current)
        return current
    }

    fun deleteCategory(
        context: Context,
        categoryId: String,
    ): List<com.example.data.model.ProductCategory> {
        // Removing a parent category also safely removes its orphaned child subcategories
        val updated = loadCategories(context)
            .filterNot { it.id == categoryId || it.parent_id == categoryId }
        saveCategories(context, updated)
        return updated
    }

    fun resetCategories(context: Context): List<com.example.data.model.ProductCategory> {
        prefs(context).edit().remove(KEY_CATEGORIES_JSON).apply()
        return com.example.data.model.AppCatalog.defaultProductCategories
    }

    // --- Locked Wallet Starter Balance (30 coins per user; strictly read-only until unlocked) ---

    private const val KEY_WALLET_COINS_PREFIX = "misslive_wallet_coins_locked_"

    fun loadLockedWalletState(
        context: Context,
        userId: String,
    ): com.example.data.model.WalletAccountState {
        val safeId = safeUserKey(userId)
        val key = "$KEY_WALLET_COINS_PREFIX$safeId"
        val p = prefs(context)
        val balance = if (p.contains(key)) {
            p.getLong(key, com.example.data.model.WalletDefaults.STARTER_COINS)
        } else {
            p.edit().putLong(key, com.example.data.model.WalletDefaults.STARTER_COINS).apply()
            com.example.data.model.WalletDefaults.STARTER_COINS
        }
        return com.example.data.model.WalletAccountState(
            userId = userId.ifBlank { "guest" },
            coinBalance = balance.coerceAtLeast(0L),
            coinTypeCode = com.example.data.model.WalletDefaults.COIN_TYPE_PLACEHOLDER,
            isLocked = com.example.data.model.WalletDefaults.WALLET_LOCKED,
        )
    }

    // --- Live Tap Counters & Host Level Persistence (separate from locked Wallet coins) ---

    private const val KEY_STREAM_TAPS_PREFIX = "misslive_stream_taps_"
    private const val KEY_HOST_TAPS_PREFIX = "misslive_host_taps_"

    fun loadStreamTapCount(context: Context, streamId: String): Long =
        prefs(context).getLong("$KEY_STREAM_TAPS_PREFIX${safeUserKey(streamId)}", 0L).coerceAtLeast(0L)

    fun addStreamTaps(context: Context, streamId: String, delta: Long = 1L): Long {
        val key = "$KEY_STREAM_TAPS_PREFIX${safeUserKey(streamId)}"
        val updated = (prefs(context).getLong(key, 0L) + delta).coerceAtLeast(0L)
        prefs(context).edit().putLong(key, updated).apply()
        return updated
    }

    fun loadHostTotalTaps(context: Context, sellerId: String): Long =
        prefs(context).getLong("$KEY_HOST_TAPS_PREFIX${safeUserKey(sellerId)}", 0L).coerceAtLeast(0L)

    fun addHostTaps(context: Context, sellerId: String, delta: Long = 1L): Long {
        val key = "$KEY_HOST_TAPS_PREFIX${safeUserKey(sellerId)}"
        val updated = (prefs(context).getLong(key, 0L) + delta).coerceAtLeast(0L)
        prefs(context).edit().putLong(key, updated).apply()
        return updated
    }

    // --- Interactive Gifts Admin Database Configs, Mute State & WebSocket URL ---

    private const val KEY_GIFT_CONFIGS_JSON = "misslive_gift_configs_v7_json"
    private const val KEY_GIFT_CONFIGS_LEGACY_V4 = "misslive_gift_configs_v4_json"
    private const val KEY_GIFT_CONFIGS_LEGACY_V5 = "misslive_gift_configs_v5_json"
    private const val KEY_GIFT_CONFIGS_LEGACY_V6 = "misslive_gift_configs_v6_json"
    private const val KEY_GIFT_SOUND_MUTED = "misslive_gift_sound_muted"
    private const val KEY_GIFT_WS_URL = "misslive_gift_ws_server_url"

    fun isGiftSoundMuted(context: Context): Boolean =
        prefs(context).getBoolean(KEY_GIFT_SOUND_MUTED, false)

    fun setGiftSoundMuted(context: Context, muted: Boolean) {
        prefs(context).edit().putBoolean(KEY_GIFT_SOUND_MUTED, muted).apply()
    }

    fun loadGiftWsServerUrl(context: Context): String =
        prefs(context).getString(KEY_GIFT_WS_URL, "").orEmpty()

    fun saveGiftWsServerUrl(context: Context, url: String) {
        prefs(context).edit().putString(KEY_GIFT_WS_URL, url.trim()).apply()
    }

    fun loadGiftCatalog(context: Context): List<com.example.ui.components.LiveGiftOption> {
        val sp = prefs(context)
        if (sp.contains(KEY_GIFT_CONFIGS_LEGACY_V4) ||
            sp.contains(KEY_GIFT_CONFIGS_LEGACY_V5) ||
            sp.contains(KEY_GIFT_CONFIGS_LEGACY_V6)
        ) {
            sp.edit()
                .remove(KEY_GIFT_CONFIGS_LEGACY_V4)
                .remove(KEY_GIFT_CONFIGS_LEGACY_V5)
                .remove(KEY_GIFT_CONFIGS_LEGACY_V6)
                .apply()
        }
        val defaults = com.example.ui.components.LiveGiftCatalog.defaultGifts
        val raw = sp.getString(KEY_GIFT_CONFIGS_JSON, null) ?: return defaults
        return runCatching {
            val arr = org.json.JSONArray(raw)
            if (arr.length() == 0) return emptyList()
            val loaded = mutableListOf<com.example.ui.components.LiveGiftOption>()
            val seenIds = mutableSetOf<String>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.optString("id")
                val fallback = defaults.firstOrNull { it.id == id }
                val price = obj.optLong("price", fallback?.coinsCost ?: 10L).coerceAtLeast(1L)
                val tierCode = obj.optString("tier", fallback?.tier?.code ?: "SIMPLE")
                val tier = com.example.ui.components.GiftTier.entries.firstOrNull { it.code == tierCode }
                    ?: fallback?.tier ?: com.example.ui.components.GiftTier.SIMPLE
                val priority = com.example.ui.components.GiftPriority.fromCode(
                    obj.optString("priority", fallback?.priority?.code)
                )
                val pack = com.example.ui.components.GiftPack.fromCode(
                    obj.optString("pack", fallback?.pack?.code)
                )
                val resolvedId = id.ifBlank { "gift_${i + 1}" }
                seenIds.add(resolvedId)
                loaded.add(
                    com.example.ui.components.LiveGiftOption(
                        number = obj.optInt("number", fallback?.number ?: (i + 1)),
                        id = resolvedId,
                        emoji = obj.optString("emoji", fallback?.emoji ?: "🎁"),
                        titleAr = obj.optString("name", fallback?.titleAr ?: "هدية"),
                        titleEn = obj.optString("nameEn", fallback?.titleEn ?: "Gift"),
                        coinsCost = price,
                        tier = tier,
                        effectDescriptionAr = obj.optString("effectDescriptionAr", fallback?.effectDescriptionAr ?: "تأثير هدية تفاعلي"),
                        artResId = fallback?.artResId ?: com.example.ui.components.LiveGiftCatalog.defaultDrawableFor(id),
                        useMissLiveCoinArt = obj.optBoolean("useMissLiveCoinArt", fallback?.useMissLiveCoinArt ?: false),
                        animationUrl = obj.optString("animationUrl", ""),
                        audioUrl = obj.optString("audioUrl", ""),
                        durationMs = obj.optLong("durationMs", fallback?.durationMs ?: 3200L).coerceIn(1800L, 10_000L),
                        priority = priority,
                        isBigGift = price > com.example.data.model.WalletDefaults.BIG_GIFT_COIN_THRESHOLD,
                        pack = pack,
                    )
                )
            }
            // Merge any newly added default gifts not yet present in saved prefs
            defaults.forEach { def ->
                if (def.id !in seenIds) loaded.add(def)
            }
            loaded.sortedWith(compareBy({ it.pack.ordinal }, { it.number }))
        }.getOrDefault(defaults)
    }

    fun saveGiftCatalog(context: Context, gifts: List<com.example.ui.components.LiveGiftOption>) {
        val arr = org.json.JSONArray()
        gifts.forEach { gift ->
            arr.put(
                org.json.JSONObject().apply {
                    put("number", gift.number)
                    put("id", gift.id.trim())
                    put("emoji", gift.emoji)
                    put("name", gift.titleAr.trim())
                    put("nameEn", gift.titleEn.trim())
                    put("price", gift.coinsCost)
                    put("tier", gift.tier.code)
                    put("effectDescriptionAr", gift.effectDescriptionAr.trim())
                    put("useMissLiveCoinArt", gift.useMissLiveCoinArt)
                    put("animationUrl", gift.animationUrl.trim())
                    put("audioUrl", gift.audioUrl.trim())
                    put("durationMs", gift.durationMs)
                    put("priority", gift.priority.code)
                    put("pack", gift.pack.code)
                }
            )
        }
        prefs(context).edit().putString(KEY_GIFT_CONFIGS_JSON, arr.toString()).apply()
    }

    fun upsertGiftConfig(
        context: Context,
        gift: com.example.ui.components.LiveGiftOption,
    ): List<com.example.ui.components.LiveGiftOption> {
        val current = loadGiftCatalog(context).toMutableList()
        val idx = current.indexOfFirst { it.id == gift.id }
        if (idx >= 0) {
            current[idx] = gift
        } else {
            val packMax = current.filter { it.pack == gift.pack }.maxOfOrNull { it.number } ?: 0
            current.add(gift.copy(number = packMax + 1))
        }
        val sorted = current.sortedWith(compareBy({ it.pack.ordinal }, { it.number }))
        saveGiftCatalog(context, sorted)
        return sorted
    }

    fun resetGiftCatalog(context: Context): List<com.example.ui.components.LiveGiftOption> {
        prefs(context).edit()
            .remove(KEY_GIFT_CONFIGS_JSON)
            .remove(KEY_GIFT_CONFIGS_LEGACY_V4)
            .remove(KEY_GIFT_CONFIGS_LEGACY_V5)
            .remove(KEY_GIFT_CONFIGS_LEGACY_V6)
            .apply()
        return com.example.ui.components.LiveGiftCatalog.defaultGifts
    }

    private fun productNameKey(streamId: String, name: String): String =
        "${streamId.trim()}_${name.trim().lowercase()}"
}
