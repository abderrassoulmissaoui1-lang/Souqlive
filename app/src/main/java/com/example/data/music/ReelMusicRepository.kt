package com.example.data.music

import android.content.Context
import android.location.Geocoder
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.resume

/**
 * Represents a music track that can be previewed and mixed with a Reel video.
 */
data class ReelMusicTrack(
    val id: String,
    val title: String,
    val artist: String,
    val audioUrl: String,
    val artworkUrl: String = "",
    val durationMs: Long = 30_000L,
    val countryCode: String = "MA",
    val isCopyrightFree: Boolean = false,
    val licenseLabel: String = "",
    val sourceName: String = "",
    val isLocalFile: Boolean = false,
    val localPath: String = "",
)

data class MusicCountryOption(
    val code: String,
    val nameAr: String,
    val flag: String,
)

object ReelMusicRepository {
    private const val USER_AGENT = "MissLiveAndroid/3.0 (https://misslive.app)"
    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 12_000
    private const val MUSIC_DIR = "reel_music"
    private const val MAX_AUDIO_BYTES = 20L * 1024L * 1024L

    val worldCountries: List<MusicCountryOption> = listOf(
        MusicCountryOption("MA", "المغرب", "🇲🇦"),
        MusicCountryOption("EG", "مصر", "🇪🇬"),
        MusicCountryOption("SA", "السعودية", "🇸🇦"),
        MusicCountryOption("AE", "الإمارات", "🇦🇪"),
        MusicCountryOption("DZ", "الجزائر", "🇩🇿"),
        MusicCountryOption("TN", "تونس", "🇹🇳"),
        MusicCountryOption("FR", "فرنسا", "🇫🇷"),
        MusicCountryOption("ES", "إسبانيا", "🇪🇸"),
        MusicCountryOption("US", "أمريكا", "🇺🇸"),
        MusicCountryOption("GB", "بريطانيا", "🇬🇧"),
        MusicCountryOption("TR", "تركيا", "🇹🇷"),
        MusicCountryOption("DE", "ألمانيا", "🇩🇪"),
        MusicCountryOption("IT", "إيطاليا", "🇮🇹"),
        MusicCountryOption("BR", "البرازيل", "🇧🇷"),
        MusicCountryOption("JP", "اليابان", "🇯🇵"),
    )

    val quickMoodQueries: List<Pair<String, String>> = listOf(
        "رائج" to "",
        "بوب" to "pop",
        "هادئ" to "chill lofi",
        "عربي" to "arabic",
        "إلكتروني" to "electronic",
        "حماسي" to "upbeat dance",
        "أكوستيك" to "acoustic guitar",
        "سينمائي" to "cinematic",
    )

    fun countryLabelFor(code: String): String {
        val clean = code.uppercase(Locale.ROOT)
        val match = worldCountries.firstOrNull { it.code == clean }
        return if (match != null) "${match.flag} ${match.nameAr}" else "🌍 $clean"
    }

    fun formatDuration(durationMs: Long): String {
        val totalSec = (durationMs / 1000L).coerceAtLeast(0L)
        val mins = totalSec / 60L
        val secs = totalSec % 60L
        return if (mins > 0) String.format(Locale.ROOT, "%d:%02d", mins, secs)
        else String.format(Locale.ROOT, "0:%02d", secs)
    }

    /**
     * Resolves an ISO-2 country code from GPS coordinates via Geocoder,
     * falling back safely to device locale or "MA".
     */
    suspend fun detectCountryCode(
        context: Context,
        latitude: Double?,
        longitude: Double?,
    ): String = withContext(Dispatchers.IO) {
        val fallback = Locale.getDefault().country
            ?.uppercase(Locale.ROOT)
            ?.takeIf { it.length == 2 }
            ?: "MA"

        if (latitude == null || longitude == null || !Geocoder.isPresent()) {
            return@withContext fallback
        }

        val geocoded = runCatching {
            val geocoder = Geocoder(context, Locale.ENGLISH)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine<String?> { cont ->
                    geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                        val code = addresses.firstOrNull()?.countryCode
                            ?.uppercase(Locale.ROOT)
                            ?.takeIf { it.length == 2 }
                        if (cont.isActive) cont.resume(code)
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(latitude, longitude, 1)
                    ?.firstOrNull()
                    ?.countryCode
                    ?.uppercase(Locale.ROOT)
                    ?.takeIf { it.length == 2 }
            }
        }.getOrNull()

        geocoded ?: fallback
    }

    /**
     * Fetches real copyright-free / Creative Commons commercial-safe music tracks
     * from Openverse Audio API v1, with automatic fallback to Internet Archive.
     */
    suspend fun fetchCopyrightFreeMusic(query: String): List<ReelMusicTrack> =
        withContext(Dispatchers.IO) {
            val cleanQuery = query.trim().ifBlank { "upbeat music" }
            val openverseTracks = runCatching { queryOpenverse(cleanQuery) }.getOrDefault(emptyList())
            if (openverseTracks.isNotEmpty()) {
                return@withContext openverseTracks
            }
            // Fallback to Internet Archive open-licensed audio collection
            runCatching { queryInternetArchive(cleanQuery) }.getOrDefault(emptyList())
        }

    /**
     * Fetches real top songs by country (Apple RSS v2 + iTunes Lookup) or searches
     * songs worldwide via the public iTunes Search API (30-second M4A previews).
     */
    suspend fun fetchWorldwideSongs(
        countryCode: String,
        query: String,
    ): List<ReelMusicTrack> = withContext(Dispatchers.IO) {
        val cc = countryCode.trim().lowercase(Locale.ROOT).takeIf { it.length == 2 } ?: "ma"
        val cleanQuery = query.trim()

        if (cleanQuery.isNotBlank()) {
            val searched = runCatching { searchItunes(cc, cleanQuery) }.getOrDefault(emptyList())
            if (searched.isNotEmpty()) return@withContext searched
            return@withContext runCatching { searchItunes("us", cleanQuery) }.getOrDefault(emptyList())
        }

        // First try the official top songs chart for the user's country
        val chartTracks = runCatching { fetchAppleTopChartWithPreviews(cc) }.getOrDefault(emptyList())
        if (chartTracks.isNotEmpty()) {
            return@withContext chartTracks
        }

        // Fallback to popular search terms tailored to the country
        val fallbackTerm = when (cc) {
            "ma", "dz", "tn" -> "moroccan hits"
            "eg", "sa", "ae" -> "arabic hits"
            "fr" -> "french pop"
            "es" -> "latin pop"
            "tr" -> "turkish pop"
            else -> "top hits"
        }
        val regional = runCatching { searchItunes(cc, fallbackTerm) }.getOrDefault(emptyList())
        if (regional.isNotEmpty()) return@withContext regional

        runCatching { searchItunes("us", "top hits") }.getOrDefault(emptyList())
    }

    private fun queryOpenverse(query: String): List<ReelMusicTrack> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val urlStr = "https://api.openverse.org/v1/audio/?q=$encoded&category=music&license_type=commercial&page_size=25"
        val body = httpGet(urlStr) ?: return emptyList()
        val root = JSONObject(body)
        val results = root.optJSONArray("results") ?: return emptyList()
        val tracks = mutableListOf<ReelMusicTrack>()
        for (i in 0 until results.length()) {
            val obj = results.optJSONObject(i) ?: continue
            val audioUrl = obj.optString("url").ifBlank { obj.optString("fileUrl") }.trim()
            if (!audioUrl.startsWith("https://")) continue
            val ext = audioUrl.substringBefore('?').substringAfterLast('.', "").lowercase(Locale.ROOT)
            val filetype = obj.optString("filetype", ext).lowercase(Locale.ROOT)
            if (filetype !in setOf("mp3", "m4a", "wav", "aac", "ogg", "flac", "")) continue

            val id = obj.optString("id").ifBlank { "ov_$i" }
            val title = obj.optString("title").trim().ifBlank { "مقطع موسيقي بدون كوبيرايت" }
            val creator = obj.optString("creator").trim().ifBlank { "فنان مستقل" }
            val license = obj.optString("license").uppercase(Locale.ROOT).ifBlank { "CC" }
            val licenseVer = obj.optString("license_version").ifBlank { obj.optString("licenseVersion") }
            val durationMs = when {
                obj.has("duration") -> obj.optLong("duration", 60_000L)
                obj.has("durationMs") -> obj.optLong("durationMs", 60_000L)
                else -> obj.optLong("duration_seconds", 60L) * 1000L
            }.coerceAtLeast(3_000L)
            val thumb = obj.optString("thumbnail").trim().takeIf { it.startsWith("https://") }.orEmpty()
            val badge = buildString {
                append("CC ")
                append(license)
                if (licenseVer.isNotBlank() && license != "CC0" && license != "PDM") {
                    append(" ")
                    append(licenseVer)
                }
                append(" • بدون كوبيرايت")
            }
            tracks.add(
                ReelMusicTrack(
                    id = "ov_$id",
                    title = title,
                    artist = creator,
                    audioUrl = audioUrl,
                    artworkUrl = thumb,
                    durationMs = durationMs,
                    countryCode = "GLOBAL",
                    isCopyrightFree = true,
                    licenseLabel = badge,
                    sourceName = obj.optString("source").ifBlank { "Openverse" },
                )
            )
        }
        return tracks
    }

    private fun queryInternetArchive(query: String): List<ReelMusicTrack> {
        val searchExpr = "mediatype:audio AND (licenseurl:*creativecommons* OR licenseurl:*publicdomain*) AND ($query)"
        val encoded = URLEncoder.encode(searchExpr, "UTF-8")
        val urlStr = "https://archive.org/advancedsearch.php?q=$encoded&fl[]=identifier&fl[]=title&fl[]=creator&fl[]=licenseurl&rows=12&output=json"
        val body = httpGet(urlStr) ?: return emptyList()
        val docs = JSONObject(body).optJSONObject("response")?.optJSONArray("docs") ?: return emptyList()
        val tracks = mutableListOf<ReelMusicTrack>()
        for (i in 0 until docs.length()) {
            if (tracks.size >= 10) break
            val doc = docs.optJSONObject(i) ?: continue
            val identifier = doc.optString("identifier").trim()
            if (identifier.isBlank()) continue
            val title = doc.optString("title").trim().ifBlank { identifier }
            val creatorRaw = doc.opt("creator")
            val creator = when (creatorRaw) {
                is org.json.JSONArray -> creatorRaw.optString(0)
                is String -> creatorRaw
                else -> ""
            }.ifBlank { "Internet Archive" }

            // Fetch metadata to locate a real playable MP3
            val metaBody = httpGet("https://archive.org/metadata/$identifier") ?: continue
            val files = runCatching { JSONObject(metaBody).optJSONArray("files") }.getOrNull() ?: continue
            var chosenFile: String? = null
            var durationMs = 60_000L
            for (j in 0 until files.length()) {
                val f = files.optJSONObject(j) ?: continue
                val name = f.optString("name")
                if (name.endsWith(".mp3", ignoreCase = true) && !name.contains("_64kb", ignoreCase = true)) {
                    chosenFile = name
                    val lenSec = f.optString("length").substringBefore(':').toDoubleOrNull()
                    if (lenSec != null && lenSec > 0) {
                        durationMs = (lenSec * 1000.0).toLong()
                    }
                    break
                }
            }
            if (chosenFile == null) continue
            val encodedFile = URLEncoder.encode(chosenFile, "UTF-8").replace("+", "%20")
            tracks.add(
                ReelMusicTrack(
                    id = "ia_${identifier}_${chosenFile.hashCode()}",
                    title = title,
                    artist = creator,
                    audioUrl = "https://archive.org/download/$identifier/$encodedFile",
                    artworkUrl = "https://archive.org/services/img/$identifier",
                    durationMs = durationMs.coerceAtLeast(5_000L),
                    countryCode = "GLOBAL",
                    isCopyrightFree = true,
                    licenseLabel = "CC / ملكية عامة • بدون كوبيرايت",
                    sourceName = "Internet Archive",
                )
            )
        }
        return tracks
    }

    private fun fetchAppleTopChartWithPreviews(ccLower: String): List<ReelMusicTrack> {
        val rssUrl = "https://rss.applemarketingtools.com/api/v2/$ccLower/music/most-played/25/songs.json"
        val rssBody = httpGet(rssUrl) ?: return emptyList()
        val feedResults = JSONObject(rssBody).optJSONObject("feed")?.optJSONArray("results") ?: return emptyList()
        val ids = mutableListOf<String>()
        for (i in 0 until feedResults.length()) {
            val item = feedResults.optJSONObject(i) ?: continue
            val id = item.optString("id").trim()
            if (id.isNotBlank()) ids.add(id)
        }
        if (ids.isEmpty()) return emptyList()

        val lookupUrl = "https://itunes.apple.com/lookup?id=${ids.joinToString(",")}&country=$ccLower"
        val lookupBody = httpGet(lookupUrl) ?: return emptyList()
        return parseItunesResults(lookupBody, ccLower.uppercase(Locale.ROOT))
    }

    private fun searchItunes(ccLower: String, term: String): List<ReelMusicTrack> {
        val encoded = URLEncoder.encode(term, "UTF-8")
        val urlStr = "https://itunes.apple.com/search?term=$encoded&country=$ccLower&media=music&entity=song&limit=25"
        val body = httpGet(urlStr) ?: return emptyList()
        return parseItunesResults(body, ccLower.uppercase(Locale.ROOT))
    }

    private fun parseItunesResults(jsonBody: String, countryUpper: String): List<ReelMusicTrack> {
        val arr = JSONObject(jsonBody).optJSONArray("results") ?: return emptyList()
        val list = mutableListOf<ReelMusicTrack>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val previewUrl = obj.optString("previewUrl").trim()
            if (!previewUrl.startsWith("https://")) continue
            val trackId = obj.optLong("trackId", 0L)
            val title = obj.optString("trackName").trim().ifBlank { continue }
            val artist = obj.optString("artistName").trim().ifBlank { "فنان" }
            val artwork = obj.optString("artworkUrl100").trim()
                .replace("100x100bb", "240x240bb")
                .takeIf { it.startsWith("https://") }
                .orEmpty()
            // Apple previewUrl clips are always 30s samples
            list.add(
                ReelMusicTrack(
                    id = "it_${trackId}_$countryUpper",
                    title = title,
                    artist = artist,
                    audioUrl = previewUrl,
                    artworkUrl = artwork,
                    durationMs = 30_000L,
                    countryCode = countryUpper,
                    isCopyrightFree = false,
                    licenseLabel = "معاينة 30ث • ${countryLabelFor(countryUpper)}",
                    sourceName = "Apple iTunes",
                )
            )
        }
        return list
    }

    /**
     * Downloads a remote HTTPS audio clip into app-private storage so the published Reel
     * mixes and loops instantaneously even offline.
     */
    suspend fun downloadTrackToLocal(context: Context, track: ReelMusicTrack): String? =
        withContext(Dispatchers.IO) {
            if (track.isLocalFile && track.localPath.isNotBlank()) {
                val f = File(track.localPath)
                return@withContext if (f.exists() && f.length() > 0L) f.absolutePath else null
            }
            if (!track.audioUrl.startsWith("https://")) return@withContext null

            val safeId = track.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(36)
            val rawExt = track.audioUrl.substringBefore('?').substringAfterLast('.', "m4a").lowercase(Locale.ROOT)
            val ext = if (rawExt in setOf("mp3", "m4a", "wav", "aac", "ogg")) rawExt else "m4a"
            val dir = File(context.filesDir, MUSIC_DIR).apply { if (!exists()) mkdirs() }
            val outFile = File(dir, "track_${safeId}.$ext")
            if (outFile.exists() && outFile.length() > 2048L) {
                return@withContext outFile.absolutePath
            }

            runCatching {
                val conn = (URL(track.audioUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = 20_000
                    instanceFollowRedirects = true
                    setRequestProperty("User-Agent", USER_AGENT)
                }
                try {
                    if (conn.responseCode !in 200..299) return@runCatching null
                    val tempFile = File(dir, "tmp_${UUID.randomUUID().toString().take(8)}.$ext")
                    var copied = 0L
                    conn.inputStream.use { input ->
                        FileOutputStream(tempFile).use { output ->
                            val buf = ByteArray(16 * 1024)
                            while (true) {
                                val read = input.read(buf)
                                if (read <= 0) break
                                copied += read
                                if (copied > MAX_AUDIO_BYTES) {
                                    tempFile.delete()
                                    return@runCatching null
                                }
                                output.write(buf, 0, read)
                            }
                        }
                    }
                    if (tempFile.length() > 1024L) {
                        tempFile.renameTo(outFile)
                        outFile.absolutePath
                    } else {
                        tempFile.delete()
                        null
                    }
                } finally {
                    conn.disconnect()
                }
            }.getOrNull()
        }

    /**
     * Copies a user-picked local audio file via the zero-permission document picker
     * into app-private storage so it survives restarts without storage permissions.
     */
    suspend fun savePickedAudioFile(context: Context, uri: Uri): ReelMusicTrack? =
        withContext(Dispatchers.IO) {
            runCatching {
                val displayName = queryDisplayName(context, uri)
                    .substringBeforeLast('.')
                    .ifBlank { "مقطع صوتي من جهازي" }
                    .take(60)
                val mime = context.contentResolver.getType(uri).orEmpty().lowercase(Locale.ROOT)
                val ext = when {
                    mime.contains("mpeg") || mime.contains("mp3") -> "mp3"
                    mime.contains("wav") -> "wav"
                    mime.contains("ogg") -> "ogg"
                    else -> "m4a"
                }
                val dir = File(context.filesDir, MUSIC_DIR).apply { if (!exists()) mkdirs() }
                val outFile = File(dir, "local_${UUID.randomUUID().toString().replace("-", "").take(12)}.$ext")
                var total = 0L
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(outFile).use { output ->
                        val buf = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buf)
                            if (read <= 0) break
                            total += read
                            if (total > MAX_AUDIO_BYTES) {
                                outFile.delete()
                                return@runCatching null
                            }
                            output.write(buf, 0, read)
                        }
                    }
                } ?: return@runCatching null

                if (outFile.length() <= 0L) {
                    outFile.delete()
                    return@runCatching null
                }

                // Read real duration via MediaMetadataRetriever if available
                val durationMs = runCatching {
                    val retriever = android.media.MediaMetadataRetriever()
                    retriever.setDataSource(outFile.absolutePath)
                    val dur = retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                    retriever.release()
                    dur
                }.getOrNull() ?: 30_000L

                ReelMusicTrack(
                    id = "local_${outFile.nameWithoutExtension}",
                    title = displayName,
                    artist = "ملف صوتي من هاتفك",
                    audioUrl = "",
                    durationMs = durationMs.coerceAtLeast(1_000L),
                    countryCode = "LOCAL",
                    isCopyrightFree = true,
                    licenseLabel = "ملف شخصي",
                    sourceName = "هاتفي",
                    isLocalFile = true,
                    localPath = outFile.absolutePath,
                )
            }.getOrNull()
        }

    private fun queryDisplayName(context: Context, uri: Uri): String {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
        }.getOrNull().orEmpty()
    }

    private fun httpGet(urlStr: String): String? {
        if (!urlStr.startsWith("https://")) return null
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Accept", "application/json")
        }
        return try {
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } else {
                null
            }
        } finally {
            conn.disconnect()
        }
    }
}
