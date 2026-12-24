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

    private fun productNameKey(streamId: String, name: String): String =
        "${streamId.trim()}_${name.trim().lowercase()}"
}

