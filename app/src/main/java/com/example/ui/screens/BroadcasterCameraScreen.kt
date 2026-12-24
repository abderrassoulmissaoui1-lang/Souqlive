package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import android.util.Size
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.AppCatalog
import com.example.data.model.ChatMessage
import com.example.data.model.LiveStream
import com.example.data.model.Product
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.coverDrawableFor
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianStroke
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.glassBorderBrush
import com.example.ui.theme.glassPanel

private enum class StreamQuality(
    val shortLabel: String,
    val titleAr: String,
    val targetSize: Size,
) {
    LOW_360P("اقتصادي", "اقتصادي (أقل جودة)", Size(480, 360)),
    MED_480P("متوسط", "متوسط (متوازن)", Size(640, 480)),
    HD_720P("عالي", "جودة عالية", Size(1280, 720)),
    FHD_1080P("فائق", "أعلى جودة", Size(1920, 1080)),
}

private fun formatMmSs(seconds: Long): String {
    val safe = seconds.coerceAtLeast(0L)
    val mins = safe / 60L
    val secs = safe % 60L
    return String.format("%02d:%02d", mins, secs)
}

@Composable
fun BroadcasterCameraScreen(
    stream: LiveStream,
    products: List<Product>,
    chatMessages: List<ChatMessage>,
    onMinimize: () -> Unit,
    onEndBroadcast: () -> Unit,
    onOpenAddProducts: () -> Unit,
    onSaveBroadcast: (durationSeconds: Long, clipSummaries: List<String>) -> Unit = { _, _ -> },
    onOpenSavedArchive: () -> Unit = {},
    onSendSellerChat: (String) -> Unit,
    onNotify: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDeniedOnce by remember { mutableStateOf(false) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            permissionDeniedOnce = true
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Default to front camera just like TikTok live so the seller immediately sees themselves
    var lensFacing by remember { mutableStateOf(CameraSelector.LENS_FACING_FRONT) }
    var torchEnabled by remember { mutableStateOf(false) }
    var viewerPreviewMode by remember { mutableStateOf(false) }
    var cameraUnavailable by remember { mutableStateOf(false) }
    var activeCamera by remember { mutableStateOf<Camera?>(null) }
    var chatDraft by remember { mutableStateOf("") }
    var selectedQuality by remember { mutableStateOf(StreamQuality.HD_720P) }
    var showQualityBar by remember { mutableStateOf(false) }
    var elapsedSeconds by remember(stream.id) { mutableLongStateOf(0L) }
    var lastClipStartSec by remember(stream.id) { mutableLongStateOf(0L) }
    val recordedClips = remember(stream.id) { mutableStateListOf<String>() }

    LaunchedEffect(stream.id) {
        while (true) {
            delay(1000L)
            elapsedSeconds += 1L
        }
    }

    LaunchedEffect(torchEnabled, activeCamera, lensFacing) {
        val cam = activeCamera ?: return@LaunchedEffect
        val allowTorch = torchEnabled && lensFacing == CameraSelector.LENS_FACING_BACK && cam.cameraInfo.hasFlashUnit()
        runCatching { cam.cameraControl.enableTorch(allowTorch) }
    }

    BackHandler {
        if (viewerPreviewMode) {
            viewerPreviewMode = false
        } else {
            onMinimize()
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg)
                .testTag("broadcaster_camera_screen"),
        ) {
            when {
                hasCameraPermission && !cameraUnavailable -> {
                    CameraXLivePreview(
                        lensFacing = lensFacing,
                        torchEnabled = torchEnabled && lensFacing == CameraSelector.LENS_FACING_BACK,
                        streamQuality = selectedQuality,
                        lifecycleOwner = lifecycleOwner,
                        onCameraBound = { cam -> activeCamera = cam },
                        onCameraError = { err ->
                            Log.w("BroadcasterCamera", "Camera preview unavailable: $err")
                            cameraUnavailable = true
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                hasCameraPermission && cameraUnavailable -> {
                    // Graceful fallback when running on an emulator or device without camera hardware
                    Image(
                        painter = painterResource(id = coverDrawableFor(stream.coverKey)),
                        contentDescription = stream.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Surface(
                        color = ObsidianBg.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 24.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Videocam,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(40.dp),
                            )
                            Text(
                                text = "الكاميرا غير متاحة على هذا الجهاز حالياً",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "بثك المباشر نشط للزبناء، وعند التشغيل على هاتف بكاميرا أمامية أو خلفية ستظهر صورتك مباشرة هنا.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                            )
                            OutlinedButton(
                                onClick = { cameraUnavailable = false },
                                border = BorderStroke(1.dp, GoldAccent),
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text("إعادة محاولة تشغيل الكاميرا", color = GoldAccent)
                            }
                        }
                    }
                }

                else -> {
                    // Permission request UI
                    Image(
                        painter = painterResource(id = coverDrawableFor(stream.coverKey)),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ObsidianBg.copy(alpha = 0.82f)),
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(CoralPrimary.copy(alpha = 0.18f))
                                .border(1.5.dp, CoralPrimary.copy(alpha = 0.55f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Videocam,
                                contentDescription = "إذن الكاميرا",
                                tint = CoralPrimary,
                                modifier = Modifier.size(36.dp),
                            )
                        }
                        Text(
                            text = "اسمح بالوصول إلى الكاميرا",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = if (permissionDeniedOnce) {
                                "تم رفض إذن الكاميرا. يمكنك تفعيله من إعدادات الهاتف أو المحاولة مجدداً لتظهر لنفسك كما يراك المشاهدون."
                            } else {
                                "لترى نفسك أثناء البث المباشر تماماً مثل التيكتوك وتتنقل بين الكاميرا الأمامية والخلفية، فعّل إذن الكاميرا."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                        )
                        Button(
                            onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                            colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("request_camera_permission_button"),
                        ) {
                            Text("تفعيل الكاميرا الآن", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = onMinimize,
                            border = BorderStroke(1.dp, ObsidianStroke),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                        ) {
                            Text("العودة إلى البثوث", color = TextPrimary)
                        }
                    }
                }
            }

            // Atmospheric dark vignette so overlay text stays crisp over any bright camera feed
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to ObsidianBg.copy(alpha = 0.65f),
                                0.2f to Color.Transparent,
                                0.62f to Color.Transparent,
                                1.0f to ObsidianBg.copy(alpha = 0.88f),
                            )
                        )
                    ),
            )

            // Top Broadcast Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .align(Alignment.TopCenter),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LivePulseBadge(previewOnly = false)
                        Surface(
                            color = ObsidianBg.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, glassBorderBrush()),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RemoveRedEye,
                                    contentDescription = "عدد المشاهدين",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "${stream.viewerCount} • ${formatMmSs(elapsedSeconds)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                )
                            }
                        }
                        if (!viewerPreviewMode && hasCameraPermission && !cameraUnavailable) {
                            Surface(
                                color = ObsidianBg.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, glassBorderBrush(EmeraldVerified)),
                            ) {
                                Text(
                                    text = if (lensFacing == CameraSelector.LENS_FACING_FRONT) "أمامية" else "خلفية",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldVerified,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (!viewerPreviewMode) {
                            Surface(
                                color = DangerRed.copy(alpha = 0.9f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .clickable(onClick = onEndBroadcast)
                                    .testTag("broadcaster_end_live_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.StopCircle,
                                        contentDescription = "إنهاء البث",
                                        tint = TextPrimary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text("إنهاء", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                                }
                            }
                        }
                        IconButton(
                            onClick = {
                                if (viewerPreviewMode) viewerPreviewMode = false else onMinimize()
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(ObsidianBg.copy(alpha = 0.62f))
                                .testTag("broadcaster_close_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = if (viewerPreviewMode) "إظهار أدوات البث" else "إخفاء شاشة الكاميرا",
                                tint = TextPrimary,
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = viewerPreviewMode, enter = fadeIn(), exit = fadeOut()) {
                    Surface(
                        color = GoldAccent.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    ) {
                        Text(
                            text = "معاينة شاشة المشاهد — اضغط زر الإغلاق لإرجاع الأدوات",
                            style = MaterialTheme.typography.labelSmall,
                            color = ObsidianBg,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }

                // Expandable Broadcast Quality Selector (Lowest 360p -> Highest 1080p FHD)
                AnimatedVisibility(visible = showQualityBar && !viewerPreviewMode, enter = fadeIn(), exit = fadeOut()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassPanel(shape = RoundedCornerShape(16.dp), accent = GoldAccent, topAlpha = 0.72f, bottomAlpha = 0.56f)
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StreamQuality.entries.forEach { q ->
                            val active = q == selectedQuality
                            Surface(
                                color = if (active) GoldAccent else ObsidianBg.copy(alpha = 0.48f),
                                shape = RoundedCornerShape(12.dp),
                                border = if (active) BorderStroke(1.dp, GoldAccent) else BorderStroke(1.dp, glassBorderBrush()),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clickable {
                                        selectedQuality = q
                                        showQualityBar = false
                                        onNotify("تم ضبط جودة البث على: ${q.titleAr} (${q.shortLabel})")
                                    }
                                    .testTag("stream_quality_${q.name}"),
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 2.dp),
                                ) {
                                    Text(
                                        text = q.shortLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) ObsidianBg else TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = when (q) {
                                            StreamQuality.LOW_360P -> "أقل"
                                            StreamQuality.MED_480P -> "متوسط"
                                            StreamQuality.HD_720P -> "عالي"
                                            StreamQuality.FHD_1080P -> "أعلى"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) ObsidianBg.copy(alpha = 0.85f) else TextSecondary,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Right-side Broadcaster Controls (hidden in pure Viewer Preview mode!)
            AnimatedVisibility(
                visible = !viewerPreviewMode,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CameraToolButton(
                        icon = Icons.Filled.Cameraswitch,
                        label = "قلب الكاميرا",
                        tint = TextPrimary,
                        onClick = {
                            if (!hasCameraPermission) {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            } else {
                                cameraUnavailable = false
                                val next = if (lensFacing == CameraSelector.LENS_FACING_FRONT) {
                                    CameraSelector.LENS_FACING_BACK
                                } else {
                                    CameraSelector.LENS_FACING_FRONT
                                }
                                if (next == CameraSelector.LENS_FACING_FRONT) torchEnabled = false
                                lensFacing = next
                            }
                        },
                        testTag = "broadcaster_flip_camera_button",
                    )

                    if (lensFacing == CameraSelector.LENS_FACING_BACK && hasCameraPermission && !cameraUnavailable) {
                        CameraToolButton(
                            icon = if (torchEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                            label = if (torchEnabled) "إطفاء الفلاش" else "الفلاش",
                            tint = if (torchEnabled) GoldAccent else TextPrimary,
                            onClick = {
                                val hasFlash = activeCamera?.cameraInfo?.hasFlashUnit() == true
                                if (hasFlash) {
                                    torchEnabled = !torchEnabled
                                } else {
                                    onNotify("هذا الجهاز لا يدعم الفلاش مع الكاميرا الحالية.")
                                }
                            },
                            testTag = "broadcaster_torch_button",
                        )
                    }

                    CameraToolButton(
                        icon = Icons.Filled.HighQuality,
                        label = selectedQuality.shortLabel,
                        tint = if (showQualityBar) EmeraldVerified else GoldAccent,
                        onClick = { showQualityBar = !showQualityBar },
                        testTag = "broadcaster_quality_button",
                    )

                    CameraToolButton(
                        icon = if (viewerPreviewMode) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        label = "عرض المشاهد",
                        tint = GoldAccent,
                        onClick = { viewerPreviewMode = true },
                        testTag = "broadcaster_viewer_preview_button",
                    )

                    CameraToolButton(
                        icon = Icons.Filled.ContentCut,
                        label = if (recordedClips.isEmpty()) "مقطع" else "مقطع (${recordedClips.size})",
                        tint = GoldAccent,
                        onClick = {
                            val endSec = elapsedSeconds.coerceAtLeast(lastClipStartSec + 1L)
                            val label = "مقطع ${recordedClips.size + 1} (${formatMmSs(lastClipStartSec)} - ${formatMmSs(endSec)})"
                            recordedClips.add(label)
                            lastClipStartSec = endSec
                            onNotify("تم تسجيل $label — اضغط «حفظ البث» للاحتفاظ به ومشاركته!")
                        },
                        testTag = "broadcaster_mark_clip_button",
                    )

                    CameraToolButton(
                        icon = Icons.Filled.BookmarkAdd,
                        label = "حفظ البث",
                        tint = EmeraldVerified,
                        onClick = {
                            onSaveBroadcast(elapsedSeconds, recordedClips.toList())
                        },
                        testTag = "broadcaster_save_stream_button",
                    )

                    CameraToolButton(
                        icon = Icons.Filled.Movie,
                        label = "محفوظاتي",
                        tint = TextPrimary,
                        onClick = onOpenSavedArchive,
                        testTag = "broadcaster_open_archive_button",
                    )

                    CameraToolButton(
                        icon = Icons.Filled.ShoppingBag,
                        label = "منتجات (${products.size})",
                        tint = CoralPrimary,
                        onClick = onOpenAddProducts,
                        testTag = "broadcaster_products_button",
                    )
                }
            }

            // Bottom Overlay — Viewer-Mirror Info, Live Chat & Seller Reply
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Live incoming chat messages
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    chatMessages.takeLast(3).forEach { msg ->
                        Surface(
                            color = if (msg.sellerMessage) {
                                CoralPrimary.copy(alpha = 0.40f)
                            } else {
                                ObsidianBg.copy(alpha = 0.58f)
                            },
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text(
                                text = "${msg.senderName}: ${msg.text}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }

                // Stream title + delivery badge (Glass card)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassPanel(shape = RoundedCornerShape(18.dp), topAlpha = 0.56f, bottomAlpha = 0.40f),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "${stream.sellerName} • ${stream.category}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldAccent,
                        )
                        Text(
                            text = stream.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (stream.deliveryInCity) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalShipping,
                                    contentDescription = null,
                                    tint = EmeraldVerified,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "توصيل داخل ${stream.sellerCity} (${stream.deliveryFeeMad.toInt()} ${AppCatalog.currencySymbol(stream.currency)})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldVerified,
                                )
                            }
                        }
                    }
                }

                // Seller live reply input (hidden in viewer preview)
                if (!viewerPreviewMode) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TextField(
                            value = chatDraft,
                            onValueChange = { if (it.length <= 240) chatDraft = it },
                            placeholder = {
                                Text(
                                    text = "رد على تعليقات المشاهدين كبائع...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(999.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = ObsidianBg.copy(alpha = 0.78f),
                                unfocusedContainerColor = ObsidianBg.copy(alpha = 0.68f),
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = {
                                if (chatDraft.isNotBlank()) {
                                    onSendSellerChat(chatDraft)
                                    chatDraft = ""
                                }
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(CoralPrimary),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "إرسال رد البائع",
                                tint = TextPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    // Arabic Camera Quality Mode Strip
                    Spacer(Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StreamQuality.entries.forEach { q ->
                            val active = q == selectedQuality && !showQualityBar
                            Surface(
                                color = if (active) Color.White else Color.Transparent,
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .clickable {
                                        selectedQuality = q
                                        showQualityBar = false
                                        onNotify("تم ضبط جودة البث: ${q.titleAr}")
                                    }
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = q.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) ObsidianBg else Color.White.copy(alpha = 0.80f),
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Surface(
                            color = if (showQualityBar) Color.White else Color.Transparent,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .clickable { showQualityBar = !showQualityBar }
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "مباشر",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (showQualityBar) ObsidianBg else Color.White.copy(alpha = 0.85f),
                                fontWeight = if (showQualityBar) FontWeight.Bold else FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        // Products shortcut on start
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.16f))
                                .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .clickable(onClick = onOpenAddProducts),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.ShoppingBag, contentDescription = "المنتجات", tint = Color.White, modifier = Modifier.size(22.dp))
                        }

                        // Big iconic TikTok white double-ring shutter button (records a highlight clip!)
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(CircleShape)
                                .border(4.dp, Color.White, CircleShape)
                                .padding(6.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable {
                                    val endSec = elapsedSeconds.coerceAtLeast(lastClipStartSec + 1L)
                                    val label = "مقطع ${recordedClips.size + 1} (${formatMmSs(lastClipStartSec)} - ${formatMmSs(endSec)})"
                                    recordedClips.add(label)
                                    lastClipStartSec = endSec
                                    onNotify("تم حفظ $label من البث المباشر!")
                                }
                                .testTag("broadcaster_shutter_clip_btn"),
                        )

                        // Save Archive shortcut on end
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.16f))
                                .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .clickable {
                                    onSaveBroadcast(elapsedSeconds, recordedClips.toList())
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.BookmarkAdd, contentDescription = "حفظ البث", tint = EmeraldVerified, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraXLivePreview(
    lensFacing: Int,
    torchEnabled: Boolean,
    streamQuality: StreamQuality,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    onCameraBound: (Camera) -> Unit,
    onCameraError: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val previewView = remember(context) {
        PreviewView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    var cameraProviderRef by remember { mutableStateOf<ProcessCameraProvider?>(null) }

    DisposableEffect(lensFacing, streamQuality, lifecycleOwner) {
        val future = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)

        val listener = Runnable {
            runCatching {
                val cameraProvider = future.get()
                cameraProviderRef = cameraProvider
                cameraProvider.unbindAll()

                val desiredSelector = CameraSelector.Builder()
                    .requireLensFacing(lensFacing)
                    .build()

                val finalSelector = when {
                    cameraProvider.hasCamera(desiredSelector) -> desiredSelector
                    cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                    cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                    else -> {
                        onCameraError("لا توجد كاميرا متوفرة على هذا الجهاز")
                        return@runCatching
                    }
                }

                val resolutionSelector = ResolutionSelector.Builder()
                    .setResolutionStrategy(
                        ResolutionStrategy(
                            streamQuality.targetSize,
                            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER,
                        )
                    )
                    .build()

                val preview = Preview.Builder()
                    .setResolutionSelector(resolutionSelector)
                    .build()
                    .also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }

                val camera = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    finalSelector,
                    preview,
                )
                camera.cameraControl.enableTorch(torchEnabled)
                onCameraBound(camera)
            }.onFailure { err ->
                onCameraError(err.message ?: "تعذر تشغيل الكاميرا، حاول مرة أخرى")
            }
        }

        future.addListener(listener, executor)

        onDispose {
            runCatching { cameraProviderRef?.unbindAll() }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier,
    )
}

@Composable
private fun CameraToolButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .glassPanel(shape = CircleShape, accent = tint, topAlpha = 0.54f, bottomAlpha = 0.36f),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(23.dp),
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary,
        )
    }
}
