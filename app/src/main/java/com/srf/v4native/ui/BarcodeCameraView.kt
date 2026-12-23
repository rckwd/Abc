package com.srf.v4native.ui

import android.annotation.SuppressLint
import android.util.Size
import android.view.MotionEvent
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.delay
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.roundToInt

@SuppressLint("UnsafeOptInUsageError", "ClickableViewAccessibility", "UnusedBoxWithConstraintsScope")
@Composable
fun BarcodeCameraView(
    modifier: Modifier = Modifier,
    torchEnabled: Boolean,
    onCodeDetected: (String) -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    val executor = remember { Executors.newSingleThreadExecutor() }
    // Semua format barcode & QR tetap aktif
    val scanner = remember { BarcodeScanning.getClient() }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var lastCode by remember { mutableStateOf("") }
    var lastScanTime by remember { mutableLongStateOf(0L) }
    var lockedActive by remember { mutableStateOf(false) }
    var zoomRatio by remember { mutableFloatStateOf(1f) }

    // Ukuran kotak scan bisa ditarik 4 ujungnya (disimpan dalam px)
    var boxWidthDp by remember { mutableFloatStateOf(256f) }
    var boxHeightDp by remember { mutableFloatStateOf(132f) }

    // Nilai fraksi kotak terhadap area preview untuk ROI dinamis
    var viewWidthPx by remember { mutableFloatStateOf(1f) }
    var viewHeightPx by remember { mutableFloatStateOf(1f) }

    val curBoxWidthDp by rememberUpdatedState(boxWidthDp)
    val curBoxHeightDp by rememberUpdatedState(boxHeightDp)
    val curViewW by rememberUpdatedState(viewWidthPx)
    val curViewH by rememberUpdatedState(viewHeightPx)

    val infiniteTransition = rememberInfiniteTransition(label = "laser_anim")
    val laserProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_y"
    )

    LaunchedEffect(lockedActive) {
        if (lockedActive) {
            delay(750L)
            lockedActive = false
        }
    }

    LaunchedEffect(torchEnabled, camera) {
        runCatching { camera?.cameraControl?.enableTorch(torchEnabled) }
    }

    LaunchedEffect(zoomRatio, camera) {
        runCatching { camera?.cameraControl?.setZoomRatio(zoomRatio) }
    }

    DisposableEffect(Unit) {
        previewView.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                val cam = camera
                if (cam != null) {
                    val point = previewView.meteringPointFactory.createPoint(event.x, event.y)
                    val action = FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE)
                        .setAutoCancelDuration(3, TimeUnit.SECONDS)
                        .build()
                    runCatching { cam.cameraControl.startFocusAndMetering(action) }
                }
            }
            false
        }

        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            val provider = providerFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }
            val analysis = ImageAnalysis.Builder()
                .setTargetResolution(Size(1280, 720))
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()

            analysis.setAnalyzer(executor) { imageProxy ->
                val mediaImage = imageProxy.image
                if (mediaImage != null) {
                    val rot = imageProxy.imageInfo.rotationDegrees
                    val uprightW = if (rot == 90 || rot == 270) imageProxy.height.toFloat() else imageProxy.width.toFloat()
                    val uprightH = if (rot == 90 || rot == 270) imageProxy.width.toFloat() else imageProxy.height.toFloat()

                    val image = InputImage.fromMediaImage(mediaImage, rot)
                    scanner.process(image)
                        .addOnSuccessListener { barcodes ->
                            if (barcodes.isEmpty() || uprightW <= 0f || uprightH <= 0f) return@addOnSuccessListener

                            // Dynamic ROI menyesuaikan ukuran kotak yg ditarik + kompensasi FILL_CENTER crop
                            val vw = curViewW.coerceAtLeast(1f)
                            val vh = curViewH.coerceAtLeast(1f)
                            val boxWPx = curBoxWidthDp * density.density
                            val boxHPx = curBoxHeightDp * density.density

                            // PreviewView FILL_CENTER scaling:
                            val scale = max(vw / uprightW, vh / uprightH)
                            val scaledImgW = uprightW * scale
                            val scaledImgH = uprightH * scale
                            val offsetX = (scaledImgW - vw) / 2f
                            val offsetY = (scaledImgH - vh) / 2f

                            val roiLeft = (vw - boxWPx) / 2f
                            val roiRight = roiLeft + boxWPx
                            val roiTop = (vh - boxHPx) / 2f
                            val roiBottom = roiTop + boxHPx

                            val inBox = barcodes.mapNotNull { bc ->
                                val rawVal = bc.rawValue?.trim()?.uppercase()
                                val box = bc.boundingBox
                                if (rawVal.isNullOrBlank() || box == null) return@mapNotNull null

                                val cxView = box.centerX() * scale - offsetX
                                val cyView = box.centerY() * scale - offsetY
                                val inside = cxView in roiLeft..roiRight && cyView in roiTop..roiBottom
                                if (!inside) return@mapNotNull null

                                val dx = cxView - vw / 2f
                                val dy = cyView - vh / 2f
                                Pair(rawVal, dx * dx + dy * dy)
                            }

                            // Ambil yang paling dekat dengan titik tengah kotak
                            val raw = inBox.minByOrNull { it.second }?.first
                            if (!raw.isNullOrBlank()) {
                                val now = System.currentTimeMillis()
                                if (raw != lastCode || (now - lastScanTime) > 3500L) {
                                    lastCode = raw
                                    lastScanTime = now
                                    lockedActive = true
                                    onCodeDetected(raw)
                                }
                            }
                        }
                        .addOnCompleteListener { imageProxy.close() }
                } else {
                    imageProxy.close()
                }
            }

            runCatching {
                provider.unbindAll()
                val bound = provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analysis
                )
                camera = bound
                val centerPoint = previewView.meteringPointFactory.createPoint(
                    previewView.width / 2f,
                    previewView.height / 2f
                )
                val afAction = FocusMeteringAction.Builder(centerPoint, FocusMeteringAction.FLAG_AF)
                    .setAutoCancelDuration(3, TimeUnit.SECONDS)
                    .build()
                runCatching { bound.cameraControl.startFocusAndMetering(afAction) }
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            runCatching { ProcessCameraProvider.getInstance(context).get().unbindAll() }
            executor.shutdown()
            scanner.close()
        }
    }

    BoxWithConstraints(modifier = modifier) {
        val maxW = maxWidth.value
        val maxH = maxHeight.value
        val curMaxWPx = with(density) { maxWidth.toPx() }
        val curMaxHPx = with(density) { maxHeight.toPx() }
        SideEffect {
            if (viewWidthPx != curMaxWPx) viewWidthPx = curMaxWPx
            if (viewHeightPx != curMaxHPx) viewHeightPx = curMaxHPx
        }

        val clampedW = boxWidthDp.coerceIn(130f, (maxW - 24f).coerceAtLeast(140f))
        val clampedH = boxHeightDp.coerceIn(72f, (maxH - 88f).coerceAtLeast(80f))
        val sidePad = ((maxW - clampedW) / 2f).coerceAtLeast(0f)
        val topPad = ((maxH - clampedH) / 2f).coerceAtLeast(0f)
        val boxColor = if (lockedActive) Color(0xFF38BDF8) else Color(0xFF22C55E)

        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())

        // Mask gelap tipis di luar kotak bidik
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(topPad.dp)
                .background(Color(0x66000000))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(topPad.dp)
                .background(Color(0x66000000))
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(sidePad.dp)
                .height(clampedH.dp)
                .background(Color(0x66000000))
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(sidePad.dp)
                .height(clampedH.dp)
                .background(Color(0x66000000))
        )

        // Label mikro ukuran / LOCKED di atas kotak
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-(clampedH / 2f) - 18f).dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (lockedActive) Color(0xCC0284C7) else Color(0x99052E16))
                .padding(horizontal = 10.dp, vertical = 2.dp)
        ) {
            Text(
                text = if (lockedActive) "LOCKED" else "Tarik sudut · ${clampedW.roundToInt()}×${clampedH.roundToInt()}",
                color = Color.White,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        // Kotak bidik aktif + garis laser naik-turun + 4 handle tarik sudut
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .width(clampedW.dp)
                .height(clampedH.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(14.dp))
                    .border(if (lockedActive) 3.dp else 2.dp, boxColor, RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp, vertical = 10.dp)
            ) {
                val travelPx = ((clampedH - 24f).coerceAtLeast(16f) * density.density)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .offset { IntOffset(0, (laserProgress * travelPx).roundToInt()) }
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    if (lockedActive) Color(0xFF7DD3FC) else Color(0xFF4ADE80),
                                    boxColor,
                                    if (lockedActive) Color(0xFF7DD3FC) else Color(0xFF4ADE80),
                                    Color.Transparent
                                )
                            ),
                            shape = RoundedCornerShape(2.dp)
                        )
                )
            }

            // 4 handle sudut untuk resize simetris dari tengah
            val handleSize = 22.dp
            val updateSize: (Float, Float) -> Unit = { dwPx, dhPx ->
                val dwDp = dwPx / density.density
                val dhDp = dhPx / density.density
                boxWidthDp = (boxWidthDp + dwDp * 2f).coerceIn(130f, (maxW - 24f).coerceAtLeast(140f))
                boxHeightDp = (boxHeightDp + dhDp * 2f).coerceIn(72f, (maxH - 88f).coerceAtLeast(80f))
            }

            CornerHandle(
                color = boxColor,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = (-8).dp, y = (-8).dp)
                    .size(handleSize)
                    .pointerInput(maxW, maxH) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            updateSize(-drag.x, -drag.y)
                        }
                    }
            )
            CornerHandle(
                color = boxColor,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 8.dp, y = (-8).dp)
                    .size(handleSize)
                    .pointerInput(maxW, maxH) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            updateSize(drag.x, -drag.y)
                        }
                    }
            )
            CornerHandle(
                color = boxColor,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = (-8).dp, y = 8.dp)
                    .size(handleSize)
                    .pointerInput(maxW, maxH) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            updateSize(-drag.x, drag.y)
                        }
                    }
            )
            CornerHandle(
                color = boxColor,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 8.dp, y = 8.dp)
                    .size(handleSize)
                    .pointerInput(maxW, maxH) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            updateSize(drag.x, drag.y)
                        }
                    }
            )
        }

        // Pill kecil ganti zoom 1x / 1.5x
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0xAA0F172A))
                .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(999.dp))
                .padding(horizontal = 4.dp, vertical = 3.dp)
        ) {
            listOf(1f to "1x", 1.5f to "1.5x").forEach { (ratio, label) ->
                val active = zoomRatio == ratio
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (active) Color(0xFF22C55E) else Color.Transparent)
                        .clickable { zoomRatio = ratio }
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = label,
                        color = if (active) Color(0xFF052E16) else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CornerHandle(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xCC052E16))
            .border(2.dp, color, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
    }
}
