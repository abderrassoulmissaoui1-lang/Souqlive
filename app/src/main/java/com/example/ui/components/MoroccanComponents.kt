package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.location.LocationHelper
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianStroke
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

val MoroccoRed = Color(0xFFC1272D)
val MoroccoGreen = Color(0xFF006233)

/**
 * Accurate Moroccan flag rendered cleanly with Canvas: crimson red field with emerald green five-pointed star.
 */
@Composable
fun MoroccanFlagView(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .border(1.dp, GoldAccent.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
    ) {
        // Moroccan red field
        drawRect(color = MoroccoRed)

        // Centered emerald green interwoven five-pointed pentagram
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension * 0.28f
        val starOrder = listOf(0, 2, 4, 1, 3)
        val path = Path()
        starOrder.forEachIndexed { idx, pointIndex ->
            val angle = -PI / 2.0 + (2.0 * PI * pointIndex / 5.0)
            val px = cx + (radius * cos(angle)).toFloat()
            val py = cy + (radius * sin(angle)).toFloat()
            if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        drawPath(
            path = path,
            color = MoroccoGreen,
            style = Stroke(width = size.minDimension * 0.055f),
        )
    }
}

/**
 * Full-screen Moroccan Zellij splash overlay shown briefly when opening the app.
 */
@Composable
fun ZellijSplashOverlay(
    visible: Boolean,
    onSkip: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg)
                .clickable(onClick = onSkip)
                .testTag("zellij_splash_screen"),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_zellij_splash),
                contentDescription = "خلفية الزليج المغربي",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to ObsidianBg.copy(alpha = 0.45f),
                                0.5f to ObsidianBg.copy(alpha = 0.52f),
                                1.0f to ObsidianBg.copy(alpha = 0.85f),
                            )
                        )
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MoroccanFlagView(modifier = Modifier.size(width = 48.dp, height = 32.dp))
                    Text(
                        text = "صُنع بطابع مغربي أصيل",
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldAccent,
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_misslive_fg),
                        contentDescription = "شعار MissLive - ميس لايف",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(132.dp)
                            .clip(RoundedCornerShape(30.dp))
                            .border(2.dp, GoldAccent, RoundedCornerShape(30.dp)),
                    )
                    MoroccanFlagView(modifier = Modifier.size(width = 86.dp, height = 56.dp))
                    Text(
                        text = "MissLive - ميس لايف",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "بث مباشر • بيع وشراء آمن • أولوية حسب موقعك",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary.copy(alpha = 0.92f),
                        textAlign = TextAlign.Center,
                    )
                }

                Surface(
                    color = ObsidianBg.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                ) {
                    Text(
                        text = "اضغط للمتابعة فوراً",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldAccent,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}

/**
 * Interactive touch-to-pin map of Morocco allowing merchants to pin their exact coordinates
 * using either live GPS or tapping directly on the map / selecting a Moroccan city.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveMoroccoMapPicker(
    selectedLat: Double,
    selectedLng: Double,
    selectedCity: String,
    onLocationPicked: (lat: Double, lng: Double, city: String) -> Unit,
) {
    val context = LocalContext.current
    // Bounding box covering Morocco (including southern provinces)
    val minLat = 21.0
    val maxLat = 36.2
    val minLng = -17.2
    val maxLng = -0.8

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "حدد موقعك على الخريطة",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
            )
            OutlinedButton(
                onClick = {
                    LocationHelper.fetchCurrentLocation(
                        context = context,
                        onResult = { lat, lng ->
                            val nearest = LocationHelper.nearestCityName(lat, lng)
                            onLocationPicked(lat, lng, nearest)
                        },
                        onUnavailable = {
                            onLocationPicked(33.5731, -7.5898, "الدار البيضاء")
                        },
                    )
                },
                border = BorderStroke(1.dp, EmeraldVerified),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(48.dp).testTag("map_use_gps_button"),
            ) {
                Icon(Icons.Filled.MyLocation, contentDescription = null, tint = EmeraldVerified, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("موقعي GPS", color = EmeraldVerified, style = MaterialTheme.typography.labelMedium)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF0E2A3A), Color(0xFF163D32), Color(0xFF1F2B24))
                    )
                )
                .border(1.dp, GoldAccent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val nx = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        val ny = (offset.y / size.height.toFloat()).coerceIn(0f, 1f)
                        val lng = minLng + nx * (maxLng - minLng)
                        val lat = maxLat - ny * (maxLat - minLat)
                        val city = LocationHelper.nearestCityName(lat, lng)
                        onLocationPicked(lat, lng, city)
                    }
                }
                .testTag("interactive_morocco_map"),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Subtle map grid lines
                val gridColor = Color.White.copy(alpha = 0.08f)
                for (i in 1..4) {
                    val y = size.height * i / 5f
                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), 1f)
                    val x = size.width * i / 5f
                    drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), 1f)
                }

                // Simplified stylized Morocco land polygon
                val landPoints = listOf(
                    35.78 to -5.9, 35.2 to -3.0, 34.9 to -1.9, 32.0 to -2.2,
                    29.5 to -6.5, 27.6 to -8.7, 25.0 to -12.0, 21.5 to -16.8,
                    23.7 to -16.0, 27.1 to -13.4, 30.4 to -9.7, 33.5 to -7.6,
                    34.2 to -6.7,
                )
                val path = Path()
                landPoints.forEachIndexed { i, (la, ln) ->
                    val px = (((ln - minLng) / (maxLng - minLng)) * size.width).toFloat()
                    val py = (((maxLat - la) / (maxLat - minLat)) * size.height).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path, color = MoroccoGreen.copy(alpha = 0.36f))
                drawPath(path, color = GoldAccent.copy(alpha = 0.65f), style = Stroke(width = 2.5f))

                // City dots
                LocationHelper.moroccanCities.forEach { c ->
                    val cx = (((c.lng - minLng) / (maxLng - minLng)) * size.width).toFloat()
                    val cy = (((maxLat - c.lat) / (maxLat - minLat)) * size.height).toFloat()
                    drawCircle(color = Color.White.copy(alpha = 0.7f), radius = 4f, center = Offset(cx, cy))
                }
            }

            // Live selected pin marker aligned precisely to container bounds
            val pinFracX = (((selectedLng - minLng) / (maxLng - minLng)).coerceIn(0.05, 0.95)).toFloat()
            val pinFracY = (((maxLat - selectedLat) / (maxLat - minLat)).coerceIn(0.08, 0.92)).toFloat()
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val mapWidth = maxWidth
                val mapHeight = maxHeight
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = "الموقع المختار",
                    tint = MoroccoRed,
                    modifier = Modifier
                        .size(34.dp)
                        .align(Alignment.TopStart)
                        .offset(
                            x = (mapWidth * pinFracX - 17.dp).coerceIn(0.dp, (mapWidth - 34.dp).coerceAtLeast(0.dp)),
                            y = (mapHeight * pinFracY - 30.dp).coerceIn(0.dp, (mapHeight - 34.dp).coerceAtLeast(0.dp)),
                        ),
                )
            }

            Surface(
                color = ObsidianBg.copy(alpha = 0.76f),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp),
            ) {
                Text(
                    text = "📍 $selectedCity (${String.format("%.2f", selectedLat)}, ${String.format("%.2f", selectedLng)})",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }

        // Quick city selector chips
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LocationHelper.moroccanCities.take(8).forEach { c ->
                FilterChip(
                    selected = selectedCity == c.nameAr,
                    onClick = { onLocationPicked(c.lat, c.lng, c.nameAr) },
                    label = { Text(c.nameAr, style = MaterialTheme.typography.labelSmall) },
                )
            }
        }
    }
}

/**
 * Real CameraX front-camera selfie capture dialog for mandatory merchant verification.
 */
@Composable
fun RealSelfieCaptureDialog(
    onDismiss: () -> Unit,
    onSelfieConfirmed: (Bitmap?) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var cameraUnavailable by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted -> hasPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasPermission) launcher.launch(Manifest.permission.CAMERA)
    }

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

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = ObsidianSurface,
            modifier = Modifier.fillMaxSize(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("التقاط سيلفي حقيقي للتوثيق", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = TextPrimary)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 12.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(ObsidianCard)
                        .border(2.dp, EmeraldVerified.copy(alpha = 0.65f), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    when {
                        capturedBitmap != null -> {
                            Image(
                                bitmap = capturedBitmap!!.asImageBitmap(),
                                contentDescription = "صورة السيلفي الملتقطة",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        hasPermission && !cameraUnavailable -> {
                            var providerRef by remember { mutableStateOf<ProcessCameraProvider?>(null) }
                            DisposableEffect(lifecycleOwner) {
                                val future = ProcessCameraProvider.getInstance(context)
                                future.addListener({
                                    runCatching {
                                        val provider = future.get()
                                        providerRef = provider
                                        provider.unbindAll()
                                        val selector = when {
                                            provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                                            provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                                            else -> {
                                                cameraUnavailable = true
                                                return@runCatching
                                            }
                                        }
                                        val preview = Preview.Builder().build().also {
                                            it.surfaceProvider = previewView.surfaceProvider
                                        }
                                        provider.bindToLifecycle(lifecycleOwner, selector, preview)
                                    }.onFailure { cameraUnavailable = true }
                                }, ContextCompat.getMainExecutor(context))
                                onDispose { runCatching { providerRef?.unbindAll() } }
                            }
                            AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
                        }

                        else -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(24.dp),
                            ) {
                                Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(48.dp))
                                Text(
                                    text = if (!hasPermission) "المرجو السماح بإذن الكاميرا لالتقاط السيلفي الحقيقي."
                                    else "الكاميرا غير متوفرة حالياً على هذا المحاكي — يمكنك تأكيد الفحص على هاتف فعلي.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center,
                                )
                                if (!hasPermission) {
                                    Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) {
                                        Text("تفعيل الكاميرا")
                                    }
                                }
                            }
                        }
                    }
                }

                if (capturedBitmap != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = { capturedBitmap = null },
                            modifier = Modifier.weight(1f).height(52.dp),
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("إعادة الالتقاط")
                        }
                        Button(
                            onClick = { onSelfieConfirmed(capturedBitmap) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified, contentColor = ObsidianBg),
                            modifier = Modifier.weight(1f).height(52.dp).testTag("confirm_selfie_button"),
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("تأكيد السيلفي")
                        }
                    }
                } else {
                    Button(
                        onClick = {
                            if (hasPermission && !cameraUnavailable) {
                                capturedBitmap = previewView.bitmap
                            } else {
                                onSelfieConfirmed(null)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("capture_selfie_button"),
                    ) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (hasPermission && !cameraUnavailable) "التقاط صورة السيلفي الآن" else "تأكيد متابعة التحقق",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}
