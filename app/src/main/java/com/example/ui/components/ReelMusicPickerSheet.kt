package com.example.ui.components

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.music.ReelMusicRepository
import com.example.data.music.ReelMusicTrack
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokDivider
import com.example.ui.theme.TikTokInk
import com.example.ui.theme.TikTokInkMuted
import com.example.ui.theme.TikTokInkSecondary
import com.example.ui.theme.TikTokPink
import com.example.ui.theme.TikTokSurfaceWhite
import kotlinx.coroutines.launch

private enum class MusicLibraryTab(val labelAr: String, val tag: String) {
    NO_COPYRIGHT("بدون كوبيرايت", "no_copyright"),
    WORLDWIDE("حول العالم", "worldwide"),
    DEVICE("من هاتفي", "device"),
}

/**
 * Interactive music picker sheet allowing Reel creators to attach:
 * 1. Real copyright-free / Creative Commons commercial-safe tracks (Openverse + Internet Archive)
 * 2. Real worldwide charts & search by GPS-detected or selected country (Apple RSS / iTunes)
 * 3. Local audio files selected zero-permission from the user's phone
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReelMusicPickerSheet(
    userLatitude: Double?,
    userLongitude: Double?,
    currentlySelectedTrackId: String?,
    onTrackSelected: (ReelMusicTrack) -> Unit,
    onNotify: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var activeTab by remember { mutableStateOf(MusicLibraryTab.NO_COPYRIGHT) }
    var detectedCountry by remember { mutableStateOf("MA") }
    var selectedCountry by remember { mutableStateOf("MA") }
    var searchInput by remember { mutableStateOf("") }
    var activeQuery by remember { mutableStateOf("") }
    var selectedMood by remember { mutableStateOf("رائج") }

    var tracks by remember { mutableStateOf<List<ReelMusicTrack>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var isImportingLocal by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    // Single reusable MediaPlayer for live track preview
    var previewPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var playingTrackId by remember { mutableStateOf<String?>(null) }
    var bufferingTrackId by remember { mutableStateOf<String?>(null) }

    val stopPreview = remember {
        {
            runCatching {
                previewPlayer?.stop()
                previewPlayer?.release()
            }
            previewPlayer = null
            playingTrackId = null
            bufferingTrackId = null
        }
    }

    DisposableEffect(Unit) {
        onDispose { stopPreview() }
    }

    val startOrTogglePreview: (ReelMusicTrack) -> Unit = { track ->
        if (playingTrackId == track.id || bufferingTrackId == track.id) {
            stopPreview()
        } else {
            stopPreview()
            val dataSource = if (track.isLocalFile && track.localPath.isNotBlank()) track.localPath else track.audioUrl
            if (dataSource.isBlank()) {
                onNotify("لا يتوفر رابط معاينة لهذا المقطع.")
            } else {
                bufferingTrackId = track.id
                runCatching {
                    val mp = MediaPlayer().apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build()
                        )
                        setDataSource(dataSource)
                        setOnPreparedListener { ready ->
                            if (bufferingTrackId == track.id) {
                                bufferingTrackId = null
                                playingTrackId = track.id
                                ready.isLooping = true
                                ready.start()
                            } else {
                                runCatching { ready.release() }
                            }
                        }
                        setOnErrorListener { _, _, _ ->
                            if (bufferingTrackId == track.id || playingTrackId == track.id) {
                                bufferingTrackId = null
                                playingTrackId = null
                                onNotify("تعذر تشغيل المعاينة لهذا المقطع حالياً.")
                            }
                            true
                        }
                        prepareAsync()
                    }
                    previewPlayer = mp
                }.onFailure {
                    bufferingTrackId = null
                    playingTrackId = null
                    onNotify("تعذر تحميل صوت المقطع.")
                }
            }
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) {
            isImportingLocal = true
            scope.launch {
                val localTrack = ReelMusicRepository.savePickedAudioFile(context, uri)
                isImportingLocal = false
                if (localTrack != null) {
                    stopPreview()
                    onTrackSelected(localTrack)
                } else {
                    onNotify("تعذر قراءة الملف الصوتي (الحد الأقصى 20 ميجابايت).")
                }
            }
        }
    }

    // Detect user's country once from GPS or locale
    LaunchedEffect(userLatitude, userLongitude) {
        val code = ReelMusicRepository.detectCountryCode(context, userLatitude, userLongitude)
        detectedCountry = code
        if (selectedCountry == "MA" && code != "MA") {
            selectedCountry = code
        }
    }

    // Load tracks whenever tab, country, or query changes
    val loadTracksTrigger = remember { mutableStateOf(0) }
    LaunchedEffect(activeTab, selectedCountry, activeQuery, loadTracksTrigger.value) {
        if (activeTab == MusicLibraryTab.DEVICE) {
            isLoading = false
            errorMsg = null
            return@LaunchedEffect
        }
        stopPreview()
        isLoading = true
        errorMsg = null
        val fetched = when (activeTab) {
            MusicLibraryTab.NO_COPYRIGHT -> ReelMusicRepository.fetchCopyrightFreeMusic(activeQuery)
            MusicLibraryTab.WORLDWIDE -> ReelMusicRepository.fetchWorldwideSongs(selectedCountry, activeQuery)
            MusicLibraryTab.DEVICE -> emptyList()
        }
        tracks = fetched
        isLoading = false
        if (fetched.isEmpty()) {
            errorMsg = if (activeTab == MusicLibraryTab.NO_COPYRIGHT) {
                "لم نعثر على مقاطع بدون كوبيرايت مطابقة. جرّب كلمة أخرى مثل pop أو arabic."
            } else {
                "لم نتمكن من جلب الأغاني لهذا البلد الآن. تحقق من الاتصال أو جرّب البحث."
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            stopPreview()
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = TikTokSurfaceWhite,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 420.dp, max = 660.dp)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(TikTokCyan, TikTokPink))
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MusicNote,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "مكتبة الموسيقى للريلز",
                                fontFamily = CairoFontFamily,
                                color = TikTokInk,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "موقعك الحالي: ${ReelMusicRepository.countryLabelFor(detectedCountry)}",
                                color = TikTokInkMuted,
                                fontSize = 11.5.sp,
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            stopPreview()
                            onDismiss()
                        },
                        modifier = Modifier.testTag("music_picker_close_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "إغلاق",
                            tint = TikTokInk,
                        )
                    }
                }

                // 3-tab selector (No-Copyright / Worldwide by Location / Device)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MusicLibraryTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        val accent = when (tab) {
                            MusicLibraryTab.NO_COPYRIGHT -> EmeraldVerified
                            MusicLibraryTab.WORLDWIDE -> TikTokPink
                            MusicLibraryTab.DEVICE -> TikTokCyan
                        }
                        Surface(
                            color = if (selected) accent.copy(alpha = 0.14f) else Color(0xFFF3F4F6),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (selected) 1.4.dp else 0.8.dp,
                                color = if (selected) accent else TikTokDivider,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    activeTab = tab
                                }
                                .testTag("music_tab_${tab.tag}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = when (tab) {
                                        MusicLibraryTab.NO_COPYRIGHT -> Icons.Filled.Verified
                                        MusicLibraryTab.WORLDWIDE -> Icons.Filled.Public
                                        MusicLibraryTab.DEVICE -> Icons.Filled.AudioFile
                                    },
                                    contentDescription = null,
                                    tint = if (selected) accent else TikTokInkSecondary,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = tab.labelAr,
                                    color = if (selected) TikTokInk else TikTokInkSecondary,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                // Online Search & Filters
                if (activeTab != MusicLibraryTab.DEVICE) {
                    OutlinedTextField(
                        value = searchInput,
                        onValueChange = { searchInput = it },
                        placeholder = {
                            Text(
                                text = if (activeTab == MusicLibraryTab.NO_COPYRIGHT)
                                    "ابحث عن موسيقى بدون كوبيرايت..."
                                else
                                    "ابحث عن أغنية أو فنان حول العالم...",
                                fontSize = 13.sp,
                            )
                        },
                        singleLine = true,
                        colors = tikTokTextFieldColors(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                selectedMood = ""
                                activeQuery = searchInput.trim()
                            }
                        ),
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (searchInput.isNotBlank()) {
                                    IconButton(
                                        onClick = {
                                            searchInput = ""
                                            selectedMood = "رائج"
                                            activeQuery = ""
                                        },
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "مسح البحث",
                                            tint = TikTokInkMuted,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        selectedMood = ""
                                        activeQuery = searchInput.trim()
                                    },
                                    modifier = Modifier.testTag("music_search_submit_btn"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = "بحث",
                                        tint = TikTokPink,
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("music_search_input"),
                    )

                    // Country strip when browsing Worldwide / By Location
                    AnimatedVisibility(visible = activeTab == MusicLibraryTab.WORLDWIDE) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            FilterChip(
                                selected = selectedCountry == detectedCountry,
                                onClick = {
                                    selectedCountry = detectedCountry
                                    activeQuery = ""
                                    searchInput = ""
                                    selectedMood = "رائج"
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.MyLocation,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                    )
                                },
                                label = { Text("موقعي (${ReelMusicRepository.countryLabelFor(detectedCountry)})", fontSize = 11.5.sp) },
                                colors = tikTokFilterChipColors(),
                                border = null,
                                modifier = Modifier.testTag("music_country_gps_chip"),
                            )
                            ReelMusicRepository.worldCountries.forEach { country ->
                                FilterChip(
                                    selected = selectedCountry == country.code,
                                    onClick = {
                                        selectedCountry = country.code
                                        activeQuery = ""
                                        searchInput = ""
                                        selectedMood = "رائج"
                                    },
                                    label = { Text("${country.flag} ${country.nameAr}", fontSize = 11.5.sp) },
                                    colors = tikTokFilterChipColors(),
                                    border = null,
                                    modifier = Modifier.testTag("music_country_${country.code}"),
                                )
                            }
                        }
                    }

                    // Quick Mood / Genre Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ReelMusicRepository.quickMoodQueries.forEach { (label, queryTerm) ->
                            FilterChip(
                                selected = selectedMood == label && activeQuery == queryTerm,
                                onClick = {
                                    selectedMood = label
                                    searchInput = queryTerm
                                    activeQuery = queryTerm
                                },
                                label = { Text(label, fontSize = 11.5.sp) },
                                colors = tikTokFilterChipColors(),
                                border = null,
                                modifier = Modifier.testTag("music_mood_$label"),
                            )
                        }
                    }

                    // Subtle compliance & licensing hint banner
                    Surface(
                        color = if (activeTab == MusicLibraryTab.NO_COPYRIGHT) {
                            EmeraldVerified.copy(alpha = 0.10f)
                        } else {
                            TikTokPink.copy(alpha = 0.08f)
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (activeTab == MusicLibraryTab.NO_COPYRIGHT) {
                                "جميع المقاطع هنا مرخصة برخصة Creative Commons / بدون حقوق طبع (CC0 / CC BY) ومناسبة للاستخدام التجاري."
                            } else {
                                "أشهر الأغاني العالمية حسب موقعك عبر معاينات 30 ثانية — لاستخدام تجاري كامل بدون كوبيرايت اختر تبويب «بدون كوبيرايت»."
                            },
                            color = if (activeTab == MusicLibraryTab.NO_COPYRIGHT) EmeraldVerified else TikTokInkSecondary,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        )
                    }
                }

                // Content Body
                when {
                    activeTab == MusicLibraryTab.DEVICE -> {
                        Surface(
                            color = Color(0xFFF8F9FA),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, TikTokDivider),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(CircleShape)
                                        .background(TikTokCyan.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AudioFile,
                                        contentDescription = null,
                                        tint = TikTokCyan,
                                        modifier = Modifier.size(30.dp),
                                    )
                                }
                                Text(
                                    text = "اختر مقطعاً صوتياً من هاتفك",
                                    fontFamily = CairoFontFamily,
                                    color = TikTokInk,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "يمكنك دمج أي ملف MP3 أو M4A أو WAV مع فيديو الريلز مباشرة بدون الحاجة لصلاحيات التخزين.",
                                    color = TikTokInkMuted,
                                    fontSize = 12.5.sp,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.height(4.dp))
                                Button(
                                    onClick = { audioPickerLauncher.launch("audio/*") },
                                    enabled = !isImportingLocal,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.Black,
                                        contentColor = Color.White,
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .height(50.dp)
                                        .testTag("music_pick_local_audio_btn"),
                                ) {
                                    if (isImportingLocal) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text("جاري استيراد الصوت...")
                                    } else {
                                        Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("اختيار ملف صوتي", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = true)
                                .heightIn(min = 200.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                CircularProgressIndicator(color = TikTokPink, strokeWidth = 3.dp)
                                Text(
                                    text = if (activeTab == MusicLibraryTab.NO_COPYRIGHT)
                                        "جاري جلب الموسيقى بدون كوبيرايت..."
                                    else
                                        "جاري جلب أشهر أغاني ${ReelMusicRepository.countryLabelFor(selectedCountry)}...",
                                    color = TikTokInkSecondary,
                                    fontSize = 13.sp,
                                )
                            }
                        }
                    }

                    errorMsg != null -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = true)
                                .heightIn(min = 180.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(horizontal = 24.dp),
                            ) {
                                Text(
                                    text = errorMsg.orEmpty(),
                                    color = TikTokInkSecondary,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                )
                                Button(
                                    onClick = { loadTracksTrigger.value++ },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.Black,
                                        contentColor = Color.White,
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("music_retry_btn"),
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("إعادة المحاولة")
                                }
                            }
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = true),
                            contentPadding = PaddingValues(bottom = 16.dp, top = 2.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(tracks, key = { it.id }) { track ->
                                val isPlaying = playingTrackId == track.id
                                val isBuffering = bufferingTrackId == track.id
                                val isSelected = currentlySelectedTrackId == track.id

                                MusicTrackRow(
                                    track = track,
                                    isPlaying = isPlaying,
                                    isBuffering = isBuffering,
                                    isSelected = isSelected,
                                    onTogglePreview = { startOrTogglePreview(track) },
                                    onSelect = {
                                        stopPreview()
                                        onTrackSelected(track)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MusicTrackRow(
    track: ReelMusicTrack,
    isPlaying: Boolean,
    isBuffering: Boolean,
    isSelected: Boolean,
    onTogglePreview: () -> Unit,
    onSelect: () -> Unit,
) {
    Surface(
        color = if (isSelected) TikTokPink.copy(alpha = 0.08f) else Color(0xFFF9FAFB),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (isSelected || isPlaying) 1.3.dp else 0.7.dp,
            color = when {
                isSelected -> TikTokPink
                isPlaying -> TikTokCyan
                else -> TikTokDivider
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("music_track_row_${track.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Artwork + Preview Toggle Button (>= 48.dp touch target)
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF15161B))
                    .border(
                        width = if (isPlaying) 1.5.dp else 0.dp,
                        color = if (isPlaying) TikTokCyan else Color.Transparent,
                        shape = RoundedCornerShape(10.dp),
                    )
                    .clickable(onClick = onTogglePreview)
                    .testTag("music_preview_btn_${track.id}"),
                contentAlignment = Alignment.Center,
            ) {
                if (track.artworkUrl.isNotBlank()) {
                    AsyncImage(
                        model = track.artworkUrl,
                        contentDescription = track.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize(),
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color.Black.copy(alpha = 0.42f)),
                    )
                }
                when {
                    isBuffering -> CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp),
                    )
                    isPlaying -> Icon(
                        imageVector = Icons.Filled.Pause,
                        contentDescription = "إيقاف المعاينة",
                        tint = TikTokCyan,
                        modifier = Modifier.size(24.dp),
                    )
                    else -> Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "تشغيل المعاينة",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            // Track Info
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onTogglePreview),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = track.title,
                    fontFamily = CairoFontFamily,
                    color = TikTokInk,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${track.artist} • ${ReelMusicRepository.formatDuration(track.durationMs)}",
                    color = TikTokInkMuted,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (track.licenseLabel.isNotBlank()) {
                    Surface(
                        color = if (track.isCopyrightFree) {
                            EmeraldVerified.copy(alpha = 0.14f)
                        } else {
                            Color(0xFFF3E5F5)
                        },
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = track.licenseLabel,
                            color = if (track.isCopyrightFree) EmeraldVerified else Color(0xFF7B1FA2),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            // Select / Use Button
            Surface(
                color = if (isSelected) EmeraldVerified else Color.Black,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onSelect)
                    .testTag("music_select_btn_${track.id}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "مختار",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    Text(
                        text = if (isSelected) "مختار" else "دمج",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
