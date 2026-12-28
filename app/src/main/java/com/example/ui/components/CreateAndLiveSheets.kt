package com.example.ui.components

import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.draw.rotate
import com.example.data.model.AppCatalog
import com.example.data.model.LiveStream
import com.example.data.model.ProductCategory
import com.example.data.music.ReelMusicRepository
import com.example.data.music.ReelMusicTrack
import com.example.data.storage.LocalAppStore
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.TajawalFontFamily
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokDivider
import com.example.ui.theme.TikTokInk
import com.example.ui.theme.TikTokInkMuted
import com.example.ui.theme.TikTokInkSecondary
import com.example.ui.theme.TikTokPink
import com.example.ui.theme.TikTokSurfaceWhite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * 3-choice creation sheet launched when tapping the animated pure black center "+" button:
 * 1) Start Live Broadcast
 * 2) Upload a Reel video
 * 3) Upload a Product
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateActionChooserSheet(
    onDismiss: () -> Unit,
    onGoLive: () -> Unit,
    onUploadReel: () -> Unit,
    onUploadProduct: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF101014),
        contentColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "ماذا تريد أن تفعل؟",
                    fontFamily = CairoFontFamily,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "اختر بدء البث المباشر أو رفع ريلز أو إضافة منتج جديد لمتجرك",
                    fontFamily = TajawalFontFamily,
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 13.sp,
                )

                Spacer(Modifier.height(4.dp))

                CreateChoiceOptionCard(
                    icon = Icons.Filled.Videocam,
                    accent = TikTokPink,
                    title = "بدء البث المباشر",
                    subtitle = "افتح الكاميرا وتفاعل مع المشاهدين وبِع منتوجاتك مباشرة",
                    testTag = "create_choice_go_live",
                    onClick = {
                        onDismiss()
                        onGoLive()
                    },
                )

                CreateChoiceOptionCard(
                    icon = Icons.Filled.Movie,
                    accent = TikTokCyan,
                    title = "رفع ريلز",
                    subtitle = "اختر فيديو قصيراً من هاتفك وشاركه في قسم ريلز",
                    testTag = "create_choice_upload_reel",
                    onClick = {
                        onDismiss()
                        onUploadReel()
                    },
                )

                CreateChoiceOptionCard(
                    icon = Icons.Filled.ShoppingBag,
                    accent = GoldAccent,
                    title = "رفع منتج جديد",
                    subtitle = "أضف منتجاً مع الصور والسعر وشاركه مع الزبائن فوراً",
                    testTag = "create_choice_upload_product",
                    onClick = {
                        onDismiss()
                        onUploadProduct()
                    },
                )

                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun CreateChoiceOptionCard(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        color = Color(0xFF1A1A22),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(25.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    fontFamily = CairoFontFamily,
                    color = Color.White,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = subtitle,
                    fontFamily = TajawalFontFamily,
                    color = Color.White.copy(alpha = 0.68f),
                    fontSize = 12.sp,
                    maxLines = 2,
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronLeft,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.55f),
            )
        }
    }
}

/**
 * Live Streams directory sheet launched from the top "مباشر" TV icon so users
 * can see and jump straight into any currently displayed live broadcast.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveLiveStreamsSheet(
    streams: List<LiveStream>,
    distanceLabelFor: (LiveStream) -> String?,
    onSelectStream: (LiveStream) -> Unit,
    onStartOwnLive: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val pulse = rememberInfiniteTransition(label = "live_sheet_pulse")
    val dotAlpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "live_sheet_dot",
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TikTokSurfaceWhite,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 580.dp)
                    .navigationBarsPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .graphicsLayer { alpha = dotAlpha }
                                .clip(CircleShape)
                                .background(TikTokPink),
                        )
                        Text(
                            text = "البثوث المباشرة المعروضة",
                            fontFamily = CairoFontFamily,
                            color = TikTokInk,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Surface(
                            color = TikTokPink.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Text(
                                text = "${streams.size}",
                                color = TikTokPink,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }

                    Surface(
                        color = Color.Black,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .clickable {
                                onDismiss()
                                onStartOwnLive()
                            }
                            .testTag("live_directory_start_btn"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Filled.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Text(
                                text = "ابدأ بثك",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                if (streams.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LiveTv,
                            contentDescription = null,
                            tint = TikTokInkMuted,
                            modifier = Modifier.size(44.dp),
                        )
                        Text(
                            text = "لا توجد بثوث مباشرة حالياً",
                            fontFamily = CairoFontFamily,
                            color = TikTokInk,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "كن أول من يطلق بثاً مباشراً لبيع منتوجاته الآن!",
                            color = TikTokInkMuted,
                            fontSize = 13.sp,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(streams, key = { it.id }) { stream ->
                            val dist = distanceLabelFor(stream)
                            Surface(
                                color = Color(0xFFF8F8FA),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.8.dp, TikTokDivider),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onDismiss()
                                        onSelectStream(stream)
                                    }
                                    .testTag("live_directory_item_${stream.id}"),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 72.dp, height = 88.dp)
                                            .clip(RoundedCornerShape(10.dp)),
                                    ) {
                                        Image(
                                            painter = painterResource(id = coverDrawableFor(stream.coverKey)),
                                            contentDescription = stream.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Surface(
                                            color = TikTokPink,
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(5.dp),
                                        ) {
                                            Text(
                                                text = "مباشر",
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                            )
                                        }
                                        Surface(
                                            color = Color.Black.copy(alpha = 0.62f),
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(4.dp),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            ) {
                                                Icon(Icons.Filled.Visibility, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                                                Text(
                                                    text = "${stream.viewerCount}",
                                                    color = Color.White,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = stream.title,
                                            fontFamily = CairoFontFamily,
                                            color = TikTokInk,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Text(
                                                text = stream.sellerName,
                                                color = TikTokInkSecondary,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            if (stream.sellerVerified) {
                                                VerifiedSellerBadge()
                                            }
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.LocationOn,
                                                contentDescription = null,
                                                tint = EmeraldVerified,
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Text(
                                                text = if (dist != null) "${stream.sellerCity} • $dist" else stream.sellerCity,
                                                color = TikTokInkMuted,
                                                fontSize = 11.5.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }

                                    Icon(
                                        imageVector = Icons.Filled.ChevronLeft,
                                        contentDescription = "مشاهدة البث",
                                        tint = TikTokInkMuted,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Zero-permission Upload Reel Video sheet powered by Android Photo Picker (VideoOnly).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UploadReelBottomSheet(
    ownerId: String,
    ownerName: String,
    allCategories: List<ProductCategory> = AppCatalog.defaultProductCategories,
    userLatitude: Double? = null,
    userLongitude: Double? = null,
    onManageCategories: (() -> Unit)? = null,
    onReelPublished: (LocalAppStore.ReelVideoItem) -> Unit,
    onNotify: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val parentCategories = remember(allCategories) {
        allCategories.filter { it.parent_id.isNullOrBlank() }
    }
    var selectedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var caption by remember { mutableStateOf("") }
    var priceLabel by remember { mutableStateOf("") }
    var selectedParentId by remember { mutableStateOf(parentCategories.firstOrNull()?.id ?: "") }
    var selectedSubId by remember { mutableStateOf<String?>(null) }
    val selectedParentCat = remember(parentCategories, selectedParentId) {
        parentCategories.firstOrNull { it.id == selectedParentId } ?: parentCategories.firstOrNull()
    }
    val childSubCategories = remember(allCategories, selectedParentCat) {
        if (selectedParentCat == null) emptyList()
        else allCategories.filter { it.parent_id == selectedParentCat.id }
    }
    val selectedSubCat = remember(childSubCategories, selectedSubId) {
        childSubCategories.firstOrNull { it.id == selectedSubId }
    }
    var isSaving by remember { mutableStateOf(false) }

    // Music mixing state
    var selectedMusicTrack by remember { mutableStateOf<ReelMusicTrack?>(null) }
    var showMusicPicker by remember { mutableStateOf(false) }
    var musicStartMs by remember { mutableStateOf(0L) }
    var musicVolume by remember { mutableStateOf(0.85f) }
    var videoVolume by remember { mutableStateOf(0.45f) }
    var previewVideoPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var previewMusicPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    // Update video preview volume immediately when slider changes
    LaunchedEffect(videoVolume, selectedMusicTrack, showMusicPicker) {
        previewVideoPlayer?.let { mp ->
            val effectiveVol = if (showMusicPicker) 0f else if (selectedMusicTrack == null) 0.8f else videoVolume
            runCatching { mp.setVolume(effectiveVol, effectiveVol) }
        }
    }

    // Manage synchronized music preview playback inside the upload sheet
    LaunchedEffect(selectedMusicTrack?.id, showMusicPicker) {
        runCatching {
            previewMusicPlayer?.stop()
            previewMusicPlayer?.release()
        }
        previewMusicPlayer = null

        val track = selectedMusicTrack
        if (track != null && !showMusicPicker) {
            val source = if (track.isLocalFile && track.localPath.isNotBlank()) track.localPath else track.audioUrl
            if (source.isNotBlank()) {
                runCatching {
                    val mp = MediaPlayer().apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build()
                        )
                        setDataSource(source)
                        setOnPreparedListener { ready ->
                            if (selectedMusicTrack?.id == track.id && !showMusicPicker) {
                                ready.isLooping = true
                                ready.setVolume(musicVolume, musicVolume)
                                val safeStart = musicStartMs.coerceIn(0L, (ready.duration - 2000).coerceAtLeast(0).toLong())
                                if (safeStart > 0L) runCatching { ready.seekTo(safeStart.toInt()) }
                                ready.start()
                            } else {
                                runCatching { ready.release() }
                            }
                        }
                        setOnErrorListener { _, _, _ -> true }
                        prepareAsync()
                    }
                    previewMusicPlayer = mp
                }
            }
        }
    }

    LaunchedEffect(musicVolume) {
        previewMusicPlayer?.let { mp ->
            runCatching { mp.setVolume(musicVolume, musicVolume) }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                previewMusicPlayer?.stop()
                previewMusicPlayer?.release()
            }
            previewMusicPlayer = null
        }
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            selectedVideoUri = uri
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TikTokSurfaceWhite,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.Movie, contentDescription = null, tint = TikTokPink, modifier = Modifier.size(22.dp))
                    Text(
                        text = "رفع فيديو ريلز",
                        fontFamily = CairoFontFamily,
                        color = TikTokInk,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                // Video Picker / Preview Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF101015))
                        .border(
                            width = 1.2.dp,
                            color = if (selectedVideoUri != null) TikTokCyan else TikTokDivider,
                            shape = RoundedCornerShape(16.dp),
                        )
                        .clickable(enabled = !isSaving) {
                            videoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        }
                        .testTag("upload_reel_pick_video_btn"),
                    contentAlignment = Alignment.Center,
                ) {
                    val uri = selectedVideoUri
                    if (uri != null) {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    tag = uri
                                    setOnPreparedListener { mp ->
                                        previewVideoPlayer = mp
                                        mp.isLooping = true
                                        val effectiveVol = if (showMusicPicker) 0f else if (selectedMusicTrack == null) 0.8f else videoVolume
                                        mp.setVolume(effectiveVol, effectiveVol)
                                        start()
                                    }
                                    setVideoURI(uri)
                                }
                            },
                            update = { vv ->
                                if (vv.tag != uri) {
                                    vv.tag = uri
                                    vv.setVideoURI(uri)
                                }
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                        Surface(
                            color = Color.Black.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(10.dp),
                        ) {
                            Text(
                                text = "اضغط لتغيير الفيديو",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            )
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(TikTokPink.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VideoLibrary,
                                    contentDescription = "اختر فيديو",
                                    tint = TikTokPink,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Text(
                                text = "اضغط لاختيار فيديو ريلز من هاتفك",
                                fontFamily = CairoFontFamily,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "بدون الحاجة لصلاحيات التخزين",
                                color = Color.White.copy(alpha = 0.60f),
                                fontSize = 11.5.sp,
                            )
                        }
                    }
                }

                // Music Mixer Selector Card (Copyright-free & Worldwide by Location)
                val currentMusic = selectedMusicTrack
                Surface(
                    color = if (currentMusic != null) {
                        if (currentMusic.isCopyrightFree) EmeraldVerified.copy(alpha = 0.08f)
                        else TikTokPink.copy(alpha = 0.07f)
                    } else {
                        Color(0xFFF6F7F9)
                    },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = if (currentMusic != null) 1.3.dp else 0.9.dp,
                        color = when {
                            currentMusic == null -> TikTokDivider
                            currentMusic.isCopyrightFree -> EmeraldVerified
                            else -> TikTokPink
                        },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable(enabled = !isSaving) { showMusicPicker = true }
                                .testTag("upload_reel_add_music_btn"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (currentMusic?.isCopyrightFree == true) {
                                            Brush.linearGradient(listOf(EmeraldVerified, TikTokCyan))
                                        } else {
                                            Brush.linearGradient(listOf(TikTokCyan, TikTokPink))
                                        }
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MusicNote,
                                    contentDescription = "إضافة موسيقى",
                                    tint = Color.White,
                                    modifier = Modifier.size(21.dp),
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentMusic?.title ?: "دمج مقطع موسيقي مع الريلز",
                                    fontFamily = CairoFontFamily,
                                    color = TikTokInk,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (currentMusic != null) {
                                        "${currentMusic.artist} • ${currentMusic.licenseLabel}"
                                    } else {
                                        "موسيقى بدون كوبيرايت • أغاني العالم حسب موقعك"
                                    },
                                    color = if (currentMusic?.isCopyrightFree == true) EmeraldVerified else TikTokInkMuted,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            if (currentMusic != null) {
                                IconButton(
                                    onClick = {
                                        selectedMusicTrack = null
                                        musicStartMs = 0L
                                    },
                                    modifier = Modifier.testTag("upload_reel_remove_music_btn"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "إزالة الموسيقى",
                                        tint = TikTokInkSecondary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.ChevronLeft,
                                    contentDescription = "فتح مكتبة الموسيقى",
                                    tint = TikTokInkMuted,
                                )
                            }
                        }

                        if (currentMusic != null) {
                            val maxStartSec = ((currentMusic.durationMs - 4_000L) / 1000L).coerceAtLeast(0L)
                            if (maxStartSec >= 2L) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "بداية المقطع الموسيقي",
                                            color = TikTokInkSecondary,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = ReelMusicRepository.formatDuration(musicStartMs),
                                            color = TikTokInk,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Slider(
                                        value = (musicStartMs / 1000f).coerceIn(0f, maxStartSec.toFloat()),
                                        onValueChange = { sec ->
                                            val newMs = (sec * 1000L).toLong()
                                            musicStartMs = newMs
                                            previewMusicPlayer?.let { mp ->
                                                runCatching { mp.seekTo(newMs.toInt()) }
                                            }
                                        },
                                        valueRange = 0f..maxStartSec.toFloat(),
                                        colors = SliderDefaults.colors(
                                            thumbColor = TikTokPink,
                                            activeTrackColor = TikTokPink,
                                        ),
                                        modifier = Modifier.testTag("upload_reel_music_start_slider"),
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "صوت الموسيقى (${(musicVolume * 100).toInt()}%)",
                                        color = TikTokInkSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Slider(
                                        value = musicVolume,
                                        onValueChange = { musicVolume = it },
                                        valueRange = 0f..1f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = EmeraldVerified,
                                            activeTrackColor = EmeraldVerified,
                                        ),
                                        modifier = Modifier.testTag("upload_reel_music_vol_slider"),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "صوت الفيديو (${(videoVolume * 100).toInt()}%)",
                                        color = TikTokInkSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Slider(
                                        value = videoVolume,
                                        onValueChange = { videoVolume = it },
                                        valueRange = 0f..1f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = TikTokCyan,
                                            activeTrackColor = TikTokCyan,
                                        ),
                                        modifier = Modifier.testTag("upload_reel_video_vol_slider"),
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = caption,
                    onValueChange = { if (it.length <= 180) caption = it },
                    label = { Text("وصف وتفصيل الريلز") },
                    placeholder = { Text("مثال: جاكيت كتان طبيعي، المقاسات S-XL، توصيل سريع!") },
                    colors = tikTokTextFieldColors(),
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upload_reel_caption_input"),
                )

                // Quick detail badges
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    listOf("🔥 تخفيض", "🚚 توصيل سريع", "✨ جديد").forEach { tag ->
                        FilterChip(
                            selected = caption.contains(tag),
                            onClick = {
                                caption = if (caption.contains(tag)) {
                                    caption.replace(tag, "").replace(" •  • ", " • ").trim(' ', '•')
                                } else {
                                    listOf(caption.trim(), tag).filter { it.isNotEmpty() }.joinToString(" • ").take(180)
                                }
                            },
                            label = { Text(tag, fontSize = 11.5.sp) },
                            colors = tikTokFilterChipColors(),
                            border = null,
                        )
                    }
                }

                OutlinedTextField(
                    value = priceLabel,
                    onValueChange = { if (it.length <= 28) priceLabel = it },
                    label = { Text("السعر (اختياري)") },
                    placeholder = { Text("مثال: 299 درهم") },
                    colors = tikTokTextFieldColors(),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upload_reel_price_input"),
                )

                // Level 1: Main Category Selector (parent_id = null)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "التصنيف الرئيسي",
                        color = TikTokInkSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    if (onManageCategories != null) {
                        Text(
                            text = "إدارة التصنيفات",
                            color = TikTokPink,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onManageCategories)
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                .testTag("upload_reel_manage_cats_btn"),
                        )
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    parentCategories.forEach { parent ->
                        FilterChip(
                            selected = selectedParentCat?.id == parent.id,
                            onClick = {
                                selectedParentId = parent.id
                                selectedSubId = null
                            },
                            label = { Text(parent.name, fontSize = 12.sp) },
                            colors = tikTokFilterChipColors(),
                            border = null,
                            modifier = Modifier.testTag("upload_reel_cat_${parent.id}"),
                        )
                    }
                }

                // Level 2: Subcategory Selector (parent_id = selectedParent.id)
                AnimatedVisibility(visible = childSubCategories.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "التصنيف الفرعي (${selectedParentCat?.name.orEmpty()})",
                            color = TikTokInkSecondary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            FilterChip(
                                selected = selectedSubId == null,
                                onClick = { selectedSubId = null },
                                label = { Text("الكل / عام", fontSize = 11.5.sp) },
                                colors = tikTokFilterChipColors(),
                                border = null,
                                modifier = Modifier.testTag("upload_reel_subcat_ALL"),
                            )
                            childSubCategories.forEach { sub ->
                                FilterChip(
                                    selected = selectedSubId == sub.id,
                                    onClick = { selectedSubId = sub.id },
                                    label = { Text(sub.name, fontSize = 11.5.sp) },
                                    colors = tikTokFilterChipColors(),
                                    border = null,
                                    modifier = Modifier.testTag("upload_reel_subcat_${sub.id}"),
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        val uri = selectedVideoUri
                        if (uri == null) {
                            onNotify("اختر فيديو من هاتفك أولاً.")
                            return@Button
                        }
                        if (caption.trim().isEmpty()) {
                            onNotify("اكتب وصفاً قصيراً وتفاصيل لفيديو الريلز.")
                            return@Button
                        }
                        isSaving = true
                        scope.launch {
                            val savedPath = withContext(Dispatchers.IO) {
                                LocalAppStore.savePickedReelVideo(context, uri)
                            }
                            val track = selectedMusicTrack
                            val savedMusicPath = if (track != null) {
                                ReelMusicRepository.downloadTrackToLocal(context, track).orEmpty()
                            } else {
                                ""
                            }
                            isSaving = false
                            if (savedPath != null) {
                                val encodedCat = AppCatalog.encodeCategoryPath(
                                    parentName = selectedParentCat?.name ?: AppCatalog.categories.first(),
                                    subName = selectedSubCat?.name,
                                )
                                val newReel = LocalAppStore.ReelVideoItem(
                                    id = "reel_${UUID.randomUUID().toString().take(10)}",
                                    ownerId = ownerId.ifBlank { "guest" },
                                    ownerName = ownerName.ifBlank { "متجر ميس لايف" },
                                    caption = caption.trim(),
                                    category = encodedCat,
                                    priceLabel = priceLabel.trim(),
                                    localVideoPath = savedPath,
                                    createdAtMs = System.currentTimeMillis(),
                                    musicTitle = track?.title.orEmpty(),
                                    musicArtist = track?.artist.orEmpty(),
                                    musicLocalPath = savedMusicPath,
                                    musicRemoteUrl = track?.audioUrl.orEmpty(),
                                    musicLicenseLabel = track?.licenseLabel.orEmpty(),
                                    musicIsCopyrightFree = track?.isCopyrightFree == true,
                                    musicCountryCode = track?.countryCode.orEmpty(),
                                    musicStartMs = if (track != null) musicStartMs else 0L,
                                    musicVolume = if (track != null) musicVolume else 0f,
                                    videoVolume = if (track != null) videoVolume else 1f,
                                )
                                onReelPublished(newReel)
                            } else {
                                onNotify("تعذر حفظ الفيديو المختار. جرّب فيديو آخر.")
                            }
                        }
                    },
                    enabled = !isSaving,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("upload_reel_publish_btn"),
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (selectedMusicTrack != null) "جاري دمج وحفظ الريلز والموسيقى..." else "جاري حفظ الريلز...",
                            fontWeight = FontWeight.Bold,
                        )
                    } else {
                        Icon(Icons.Filled.Movie, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("نشر الريلز الآن", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }

                Spacer(Modifier.height(8.dp))
            }
        }
    }

    if (showMusicPicker) {
        ReelMusicPickerSheet(
            userLatitude = userLatitude,
            userLongitude = userLongitude,
            currentlySelectedTrackId = selectedMusicTrack?.id,
            onTrackSelected = { chosen ->
                selectedMusicTrack = chosen
                musicStartMs = 0L
                showMusicPicker = false
            },
            onNotify = onNotify,
            onDismiss = { showMusicPicker = false },
        )
    }
}

/**
 * Full-screen vertical player for user-uploaded Reels videos inside the "ريلز" feed.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReelVideoFullScreenCard(
    reel: LocalAppStore.ReelVideoItem,
    canDelete: Boolean,
    isActivePage: Boolean = true,
    onToggleLike: () -> Unit,
    onUploadAnother: () -> Unit,
    onDelete: () -> Unit,
    onLockedPromoteClick: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    var isPaused by remember(reel.id) { mutableStateOf(false) }
    var isMuted by remember(reel.id) { mutableStateOf(false) }
    var mediaPlayerRef by remember(reel.id) { mutableStateOf<MediaPlayer?>(null) }
    var musicPlayerRef by remember(reel.id) { mutableStateOf<MediaPlayer?>(null) }
    var videoViewRef by remember(reel.id) { mutableStateOf<VideoView?>(null) }

    val musicDataSource = remember(reel.id, reel.musicLocalPath, reel.musicRemoteUrl) {
        val local = reel.musicLocalPath.takeIf { it.isNotBlank() && File(it).exists() && File(it).length() > 0L }
        local ?: reel.musicRemoteUrl.takeIf { it.startsWith("https://") }
    }
    val hasMusic = reel.musicTitle.isNotBlank() && !musicDataSource.isNullOrBlank()

    val discTransition = rememberInfiniteTransition(label = "reel_music_disc")
    val discRotation by discTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "disc_rotation",
    )

    val latestIsActive by rememberUpdatedState(isActivePage)
    val latestIsPaused by rememberUpdatedState(isPaused)
    val latestIsMuted by rememberUpdatedState(isMuted)

    // Create & manage synchronized music MediaPlayer
    LaunchedEffect(reel.id, musicDataSource) {
        runCatching {
            musicPlayerRef?.stop()
            musicPlayerRef?.release()
        }
        musicPlayerRef = null
        val src = musicDataSource ?: return@LaunchedEffect
        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(src)
                setOnPreparedListener { ready ->
                    ready.isLooping = true
                    val targetVol = if (latestIsMuted) 0f else reel.musicVolume
                    ready.setVolume(targetVol, targetVol)
                    val safeStart = reel.musicStartMs.coerceIn(0L, (ready.duration - 2000).coerceAtLeast(0).toLong())
                    if (safeStart > 0L) runCatching { ready.seekTo(safeStart.toInt()) }
                    if (latestIsActive && !latestIsPaused) ready.start()
                }
                setOnErrorListener { _, _, _ -> true }
                prepareAsync()
            }
            musicPlayerRef = mp
        }
    }

    // Keep video and music tightly synced with active page, pause, and mute states
    LaunchedEffect(isActivePage, isPaused, isMuted, hasMusic) {
        val vv = videoViewRef
        val vidVol = when {
            isMuted || !isActivePage -> 0f
            hasMusic -> reel.videoVolume
            else -> 1f
        }
        mediaPlayerRef?.let { mp -> runCatching { mp.setVolume(vidVol, vidVol) } }
        val musVol = if (isMuted || !isActivePage) 0f else reel.musicVolume
        musicPlayerRef?.let { mp -> runCatching { mp.setVolume(musVol, musVol) } }

        if (isActivePage && !isPaused) {
            runCatching { vv?.start() }
            runCatching {
                musicPlayerRef?.let { mp ->
                    if (!mp.isPlaying) mp.start()
                }
            }
        } else {
            runCatching { vv?.pause() }
            runCatching {
                musicPlayerRef?.let { mp ->
                    if (mp.isPlaying) mp.pause()
                }
            }
        }
    }

    DisposableEffect(reel.id) {
        onDispose {
            runCatching { videoViewRef?.stopPlayback() }
            runCatching {
                musicPlayerRef?.stop()
                musicPlayerRef?.release()
            }
            musicPlayerRef = null
            mediaPlayerRef = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable {
                val vv = videoViewRef ?: return@clickable
                if (isPaused) {
                    vv.start()
                    runCatching { musicPlayerRef?.start() }
                    isPaused = false
                } else {
                    vv.pause()
                    runCatching { musicPlayerRef?.pause() }
                    isPaused = true
                }
            }
            .testTag("reel_video_card_${reel.id}"),
    ) {
        AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    videoViewRef = this
                    setOnPreparedListener { mp ->
                        mediaPlayerRef = mp
                        mp.isLooping = true
                        val vol = when {
                            isMuted || !isActivePage -> 0f
                            hasMusic -> reel.videoVolume
                            else -> 1f
                        }
                        mp.setVolume(vol, vol)
                        if (isActivePage && !isPaused) start()
                    }
                    setVideoURI(Uri.fromFile(File(reel.localVideoPath)))
                }
            },
            update = { vv ->
                videoViewRef = vv
            },
            modifier = Modifier.fillMaxSize(),
        )

        // Subtle top and bottom gradients for crisp text contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.45f),
                        0.22f to Color.Transparent,
                        0.68f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.78f),
                    )
                ),
        )

        AnimatedVisibility(
            visible = isPaused,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "تشغيل", tint = Color.White, modifier = Modifier.size(40.dp))
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 14.dp, vertical = 18.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val (parsedParent, parsedSub) = remember(reel.category) {
                        AppCatalog.parseCategoryPath(reel.category)
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Surface(
                            color = TikTokCyan.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(0.8.dp, TikTokCyan),
                        ) {
                            Text(
                                text = "ريلز • $parsedParent",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            )
                        }
                        if (!parsedSub.isNullOrBlank()) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.52f),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.55f)),
                            ) {
                                Text(
                                    text = parsedSub,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                )
                            }
                        }
                        if (reel.priceLabel.isNotBlank()) {
                            Surface(
                                color = TikTokPink,
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = reel.priceLabel,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }

                    Text(
                        text = "@${reel.ownerName}",
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            shadow = Shadow(Color.Black, blurRadius = 8f),
                        ),
                    )
                    Text(
                        text = reel.caption,
                        style = TextStyle(
                            color = Color.White.copy(alpha = 0.94f),
                            fontSize = 13.5.sp,
                            shadow = Shadow(Color.Black, blurRadius = 8f),
                        ),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (reel.musicTitle.isNotBlank()) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.56f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(
                                0.8.dp,
                                if (reel.musicIsCopyrightFree) EmeraldVerified.copy(alpha = 0.8f)
                                else Color.White.copy(alpha = 0.35f),
                            ),
                            modifier = Modifier.testTag("reel_music_pill_${reel.id}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .rotate(if (!isPaused && isActivePage) discRotation else 0f)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                if (reel.musicIsCopyrightFree) listOf(EmeraldVerified, TikTokCyan)
                                                else listOf(TikTokCyan, TikTokPink)
                                            )
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MusicNote,
                                        contentDescription = "الموسيقى المدمجة",
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp),
                                    )
                                }
                                Text(
                                    text = buildString {
                                        append(reel.musicTitle)
                                        if (reel.musicArtist.isNotBlank()) {
                                            append(" • ")
                                            append(reel.musicArtist)
                                        }
                                    },
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                if (reel.musicIsCopyrightFree) {
                                    Icon(
                                        imageVector = Icons.Filled.Verified,
                                        contentDescription = "بدون كوبيرايت",
                                        tint = EmeraldVerified,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Right/End Action Rail
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onToggleLike)
                            .testTag("reel_like_btn_${reel.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "إعجاب",
                            tint = if (reel.isLiked) TikTokPink else Color.White,
                            modifier = Modifier.size(30.dp),
                        )
                        Text(
                            text = "${reel.likeCount}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    IconButton(
                        onClick = { isMuted = !isMuted },
                        modifier = Modifier.testTag("reel_mute_btn_${reel.id}"),
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (isMuted) "تشغيل الصوت" else "كتم الصوت",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                    }

                    IconButton(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "شاهد هذا الريلز على تطبيق MissLive - ميس لايف:\n${reel.caption}${if (reel.priceLabel.isNotBlank()) " — ${reel.priceLabel}" else ""}",
                                )
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "مشاركة الريلز"))
                        },
                        modifier = Modifier.testTag("reel_share_btn_${reel.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "مشاركة الريلز",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                    }

                    if (canDelete && onLockedPromoteClick != null) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onLockedPromoteClick)
                                .testTag("reel_locked_promote_btn_${reel.id}"),
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Icon(
                                    imageVector = Icons.Filled.Campaign,
                                    contentDescription = "ترويج مقفل حالياً",
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(26.dp),
                                )
                                Box(
                                    modifier = Modifier
                                        .size(13.dp)
                                        .clip(CircleShape)
                                        .background(TikTokPink),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "مقفل",
                                        tint = Color.White,
                                        modifier = Modifier.size(8.dp),
                                    )
                                }
                            }
                            Text(
                                text = "ترويج",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    if (canDelete) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("reel_delete_btn_${reel.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "حذف الريلز",
                                tint = Color(0xFFFF6B81),
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
