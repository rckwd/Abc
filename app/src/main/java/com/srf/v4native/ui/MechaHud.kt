package com.srf.v4native.ui

import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.os.Build
import android.widget.ImageView
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.srf.v4native.R
import kotlinx.coroutines.delay

object MechaPalette {
    val Bg = Color(0xFF050B14)
    val Surface = Color(0xFF081220)
    val CardTop = Color(0xFF102338)
    val Card = Color(0xFF0A1728)
    val CardBottom = Color(0xFF060E1A)
    val Border = Color(0xFF1A3A4A)
    val Green = Color(0xFF00F58A)
    val Cyan = Color(0xFF00D4FF)
    val Red = Color(0xFFFF4D6D)
    val Amber = Color(0xFFFBBF24)
    val TextMain = Color(0xFFF1F5F9)
    val TextSub = Color(0xFF7DD3FC)
}

@Composable
fun chamferedShape(cut: Dp = 10.dp): Shape {
    val cutPx = with(LocalDensity.current) { cut.toPx() }
    return GenericShape { size, _ ->
        val c = cutPx.coerceAtMost(minOf(size.width, size.height) * 0.28f)
        moveTo(c, 0f)
        lineTo(size.width - c, 0f)
        lineTo(size.width, c)
        lineTo(size.width, size.height - c)
        lineTo(size.width - c, size.height)
        lineTo(c, size.height)
        lineTo(0f, size.height - c)
        lineTo(0f, c)
        close()
    }
}

@Composable
fun MechaHudDivider(
    color: Color = MechaPalette.Green,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxWidth().height(2.dp)) {
        val grad = Brush.horizontalGradient(
            listOf(
                Color.Transparent,
                color.copy(alpha = 0.55f),
                color,
                MechaPalette.Cyan,
                color.copy(alpha = 0.55f),
                Color.Transparent
            )
        )
        drawLine(grad, Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), strokeWidth = 3f)
    }
}

@Composable
fun MechaBevelPanel(
    accentColor: Color,
    cut: Dp = 10.dp,
    modifier: Modifier = Modifier,
    forceDark: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = forceDark || MaterialTheme.colorScheme.surface != Color(0xFFFFFFFF)
    val cutPx = with(LocalDensity.current) { cut.toPx() }
    val shape = chamferedShape(cut)
    val clickMod = if (onClick != null) modifier.clickable { onClick() } else modifier

    Box(modifier = clickMod.clip(shape)) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val c = cutPx.coerceAtMost(minOf(w, h) * 0.28f)
            val path = Path().apply {
                moveTo(c, 1f)
                lineTo(w - c, 1f)
                lineTo(w - 1f, c)
                lineTo(w - 1f, h - c)
                lineTo(w - c, h - 1f)
                lineTo(c, h - 1f)
                lineTo(1f, h - c)
                lineTo(1f, c)
                close()
            }
            drawPath(
                path = path,
                brush = Brush.linearGradient(
                    colors = if (isDark) listOf(
                        MechaPalette.CardTop,
                        MechaPalette.Card,
                        MechaPalette.CardBottom
                    ) else listOf(
                        Color(0xFFFFFFFF),
                        Color(0xFFF8FAFC),
                        Color(0xFFF1F5F9)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(accentColor.copy(alpha = 0.16f), Color.Transparent),
                    startY = 0f,
                    endY = h * 0.55f
                )
            )
            drawPath(
                path = path,
                color = accentColor.copy(alpha = 0.28f),
                style = Stroke(width = 8f)
            )
            drawPath(
                path = path,
                color = accentColor.copy(alpha = 0.88f),
                style = Stroke(width = 2.4f)
            )
            drawLine(accentColor, Offset(c, 1.5f), Offset(c + (w * 0.18f), 1.5f), strokeWidth = 4f, cap = StrokeCap.Round)
            drawLine(accentColor, Offset(w - c, h - 1.5f), Offset(w - c - (w * 0.18f), h - 1.5f), strokeWidth = 4f, cap = StrokeCap.Round)
        }
        content()
    }
}

@Composable
fun AnimatedGifView(
    resId: Int,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            ImageView(ctx).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                adjustViewBounds = true
            }
        },
        update = { imageView ->
            if (imageView.tag == resId) return@AndroidView
            imageView.tag = resId
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                runCatching {
                    val source = ImageDecoder.createSource(imageView.resources, resId)
                    val drawable = ImageDecoder.decodeDrawable(source)
                    imageView.setImageDrawable(drawable)
                    if (drawable is AnimatedImageDrawable) {
                        drawable.repeatCount = AnimatedImageDrawable.REPEAT_INFINITE
                        drawable.start()
                    }
                }.onFailure {
                    imageView.setImageResource(R.drawable.robot_mascot)
                }
            } else {
                imageView.setImageResource(R.drawable.robot_mascot)
            }
        }
    )
}

@Composable
fun MechaRobotAvatar(
    isOnline: Boolean,
    mode: String = "HOME", // "HOME" | "SCAN" | "IDLE"
    sizeDp: Dp = 52.dp,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "robot_pulse")
    val glowAlpha by inf.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )
    val floatY by inf.animateFloat(
        initialValue = -1.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )
    val haloColor = when {
        !isOnline -> MechaPalette.Red
        mode == "SCAN" -> MechaPalette.Green
        mode == "IDLE" -> MechaPalette.Cyan
        else -> MechaPalette.Green
    }
    val gifRes = when (mode) {
        "SCAN" -> R.raw.robot_scan
        "IDLE" -> R.raw.robot_idle
        else -> R.raw.robot_home
    }

    Box(
        modifier = modifier
            .size(sizeDp)
            .offset(y = floatY.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(haloColor.copy(alpha = glowAlpha), Color.Transparent),
                    center = center,
                    radius = size.minDimension * 0.52f
                ),
                radius = size.minDimension * 0.52f
            )
        }
        AnimatedGifView(
            resId = gifRes,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Iron Man / JARVIS-style Helmet Visor POV overlay for barcode scanning.
 * Reacts to active scan flash state (LOCKED / ERROR / WARN / RETUR).
 */
@Composable
fun MechaLaserOverlay(
    color: Color = MechaPalette.Green,
    modeLabel: String = "KIRIM",
    isOnline: Boolean = true,
    flashKind: String? = null,
    modifier: Modifier = Modifier
) {
    val activeColor = when (flashKind) {
        "ERROR" -> MechaPalette.Red
        "WARN" -> MechaPalette.Amber
        "RETUR" -> MechaPalette.Cyan
        null -> color
        else -> MechaPalette.Green
    }
    val isLocked = flashKind != null

    val inf = rememberInfiniteTransition(label = "visor_hud")
    val laserProgress by inf.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.86f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1550, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_y"
    )
    val rotAngle by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hud_rot"
    )
    val pulseTick by inf.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_tick"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val padX = if (isLocked) w * 0.06f else w * 0.085f
            val padY = if (isLocked) h * 0.125f else h * 0.15f
            val left = padX
            val right = w - padX
            val top = padY
            val bottom = h - padY
            val boxW = right - left
            val boxH = bottom - top
            val cornerLen = (w * 0.115f).coerceAtMost(52f)

            // Outer dark helmet-visor tint
            drawRect(
                color = Color(0xFF040912).copy(alpha = 0.36f),
                topLeft = Offset(0f, 0f),
                size = Size(w, top)
            )
            drawRect(
                color = Color(0xFF040912).copy(alpha = 0.36f),
                topLeft = Offset(0f, bottom),
                size = Size(w, h - bottom)
            )
            drawRect(
                color = Color(0xFF040912).copy(alpha = 0.22f),
                topLeft = Offset(0f, top),
                size = Size(left, boxH)
            )
            drawRect(
                color = Color(0xFF040912).copy(alpha = 0.22f),
                topLeft = Offset(right, top),
                size = Size(w - right, boxH)
            )

            // Curved visor rim arcs (top & bottom edges)
            drawArc(
                color = activeColor.copy(alpha = 0.35f),
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(-w * 0.1f, -h * 0.04f),
                size = Size(w * 1.2f, h * 0.16f),
                style = Stroke(width = 3f)
            )
            drawArc(
                color = activeColor.copy(alpha = 0.35f),
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(-w * 0.1f, h * 0.88f),
                size = Size(w * 1.2f, h * 0.16f),
                style = Stroke(width = 3f)
            )

            // Rotating segmented JARVIS / Arc-Reactor targeting rings
            val ringR = minOf(boxW, boxH) * 0.42f
            val ringTopLeft = Offset(cx - ringR, cy - ringR)
            val ringSize = Size(ringR * 2f, ringR * 2f)
            drawArc(
                color = activeColor.copy(alpha = if (isLocked) 0.72f else 0.28f),
                startAngle = rotAngle,
                sweepAngle = 55f,
                useCenter = false,
                topLeft = ringTopLeft,
                size = ringSize,
                style = Stroke(width = if (isLocked) 5f else 3f, cap = StrokeCap.Round)
            )
            drawArc(
                color = activeColor.copy(alpha = if (isLocked) 0.72f else 0.28f),
                startAngle = rotAngle + 120f,
                sweepAngle = 55f,
                useCenter = false,
                topLeft = ringTopLeft,
                size = ringSize,
                style = Stroke(width = if (isLocked) 5f else 3f, cap = StrokeCap.Round)
            )
            drawArc(
                color = activeColor.copy(alpha = if (isLocked) 0.72f else 0.28f),
                startAngle = rotAngle + 240f,
                sweepAngle = 55f,
                useCenter = false,
                topLeft = ringTopLeft,
                size = ringSize,
                style = Stroke(width = if (isLocked) 5f else 3f, cap = StrokeCap.Round)
            )

            // Counter-rotating inner dashed compass ring
            val innerR = ringR * 0.76f
            val innerTL = Offset(cx - innerR, cy - innerR)
            val innerSize = Size(innerR * 2f, innerR * 2f)
            drawArc(
                color = MechaPalette.Cyan.copy(alpha = if (isLocked) 0.55f else 0.22f),
                startAngle = -rotAngle * 1.3f,
                sweepAngle = 210f,
                useCenter = false,
                topLeft = innerTL,
                size = innerSize,
                style = Stroke(
                    width = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 12f), 0f)
                )
            )

            // Center crosshair micro-ticks
            drawLine(activeColor.copy(alpha = 0.5f), Offset(cx - 20f, cy), Offset(cx - 7f, cy), 2f)
            drawLine(activeColor.copy(alpha = 0.5f), Offset(cx + 7f, cy), Offset(cx + 20f, cy), 2f)
            drawLine(activeColor.copy(alpha = 0.5f), Offset(cx, cy - 20f), Offset(cx, cy - 7f), 2f)
            drawLine(activeColor.copy(alpha = 0.5f), Offset(cx, cy + 7f), Offset(cx, cy + 20f), 2f)

            // Left & right vertical telemetry tick scales
            val tickCount = 10
            for (i in 0..tickCount) {
                val ty = top + (boxH * i / tickCount)
                val major = (i % 5 == 0)
                val tickLen = if (major) 18f else 9f
                val tAlpha = if (major) 0.65f * pulseTick else 0.30f
                drawLine(activeColor.copy(alpha = tAlpha), Offset(left - 6f - tickLen, ty), Offset(left - 6f, ty), if (major) 3f else 1.5f)
                drawLine(activeColor.copy(alpha = tAlpha), Offset(right + 6f, ty), Offset(right + 6f + tickLen, ty), if (major) 3f else 1.5f)
            }

            // Inner dashed target frame
            drawRect(
                color = activeColor.copy(alpha = if (isLocked) 0.78f else 0.38f),
                topLeft = Offset(left + 10f, top + 10f),
                size = Size((boxW - 20f).coerceAtLeast(0f), (boxH - 20f).coerceAtLeast(0f)),
                style = Stroke(
                    width = if (isLocked) 3f else 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                )
            )

            // Layered neon corner armor brackets (glow + core)
            fun drawBracket(x1: Float, y1: Float, x2: Float, y2: Float) {
                drawLine(activeColor.copy(alpha = 0.38f), Offset(x1, y1), Offset(x2, y2), 14f, StrokeCap.Round)
                drawLine(activeColor, Offset(x1, y1), Offset(x2, y2), 5f, StrokeCap.Round)
            }
            drawBracket(left, top, left + cornerLen, top)
            drawBracket(left, top, left, top + cornerLen)
            drawBracket(right, top, right - cornerLen, top)
            drawBracket(right, top, right, top + cornerLen)
            drawBracket(left, bottom, left + cornerLen, bottom)
            drawBracket(left, bottom, left, bottom - cornerLen)
            drawBracket(right, bottom, right - cornerLen, bottom)
            drawBracket(right, bottom, right, bottom - cornerLen)

            // Corner energy nodes
            val dotR = if (isLocked) 7.5f else 5.5f
            listOf(Offset(left, top), Offset(right, top), Offset(left, bottom), Offset(right, bottom)).forEach { pt ->
                drawCircle(activeColor.copy(alpha = 0.35f), dotR * 2f, pt)
                drawCircle(activeColor, dotR, pt)
            }

            // Sweeping dual-layer laser beam (freezes centered when locked)
            val y = if (isLocked) cy else top + boxH * laserProgress
            drawLine(activeColor.copy(alpha = 0.25f), Offset(left + 6f, y), Offset(right - 6f, y), 18f, StrokeCap.Round)
            drawLine(activeColor.copy(alpha = 0.68f), Offset(left + 6f, y), Offset(right - 6f, y), 6f, StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.92f), Offset(left + 12f, y), Offset(right - 12f, y), 2f, StrokeCap.Round)
        }

        // Top-left visor telemetry readout
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 10.dp, top = 8.dp)
                .background(MechaPalette.Bg.copy(alpha = 0.62f), RoundedCornerShape(6.dp))
                .border(1.dp, activeColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = "VISOR · $modeLabel",
                color = activeColor,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 9.5.sp,
                letterSpacing = 1.sp
            )
            Text(
                text = when {
                    !isOnline -> "NET: OFFLINE"
                    isLocked && flashKind == "ERROR" -> "ALERT · BATAL"
                    isLocked -> "TARGET LOCKED"
                    else -> "TARGETING..."
                },
                color = MechaPalette.TextMain.copy(alpha = 0.88f),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 8.5.sp
            )
        }
    }
}

/**
 * Interactive floating robot companion widget inside Scan POV.
 * Tap the robot to cycle its animation pose (SCAN -> HOME -> IDLE) & pulse feedback.
 */
@Composable
fun MechaScanCompanion(
    isOnline: Boolean,
    flashKind: String?,
    flashTitle: String?,
    modifier: Modifier = Modifier
) {
    var poseIdx by remember { mutableIntStateOf(0) }
    val poses = listOf("SCAN", "HOME", "IDLE")
    val poseQuotes = listOf("SIAP SCAN", "STANDBY", "AWASI RESI")
    val mode = when (flashKind) {
        "ERROR" -> "IDLE"
        null -> poses[poseIdx % poses.size]
        else -> "HOME"
    }
    val bubbleColor = when (flashKind) {
        "ERROR" -> MechaPalette.Red
        "WARN" -> MechaPalette.Amber
        "RETUR" -> MechaPalette.Cyan
        null -> if (isOnline) MechaPalette.Green else MechaPalette.Red
        else -> MechaPalette.Green
    }
    val statusText = when {
        !flashTitle.isNullOrBlank() -> flashTitle.take(16)
        !isOnline -> "OFFLINE"
        else -> poseQuotes[poseIdx % poseQuotes.size]
    }

    Row(
        modifier = modifier
            .clickable { poseIdx = (poseIdx + 1) % poses.size },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .background(MechaPalette.Bg.copy(alpha = 0.78f), RoundedCornerShape(8.dp))
                .border(1.dp, bubbleColor.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = statusText,
                color = bubbleColor,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 9.sp,
                letterSpacing = 0.6.sp
            )
        }
        MechaRobotAvatar(
            isOnline = isOnline,
            mode = mode,
            sizeDp = 64.dp
        )
    }
}

@Composable
fun MechaGateIntroOverlay(onBootSound: () -> Unit = {}, onFinished: () -> Unit) {
    val openProgress = remember { Animatable(0f) }
    val pulseGlow = remember { Animatable(0f) }
    val fadeOut = remember { Animatable(1f) }

    val inf = rememberInfiniteTransition(label = "boot_ring")
    val ringRot by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "boot_rot"
    )

    LaunchedEffect(Unit) {
        onBootSound()
        pulseGlow.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
        delay(550)
        openProgress.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        fadeOut.animateTo(0f, tween(220))
        onFinished()
    }

    val p = openProgress.value
    val g = pulseGlow.value
    val a = fadeOut.value

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onFinished() }
    ) {
        // Left & Right armored blast doors sliding apart
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val halfW = w / 2f
            val slide = halfW * 1.08f * p

            val leftPath = Path().apply {
                moveTo(-slide, 0f)
                lineTo(halfW - slide, 0f)
                lineTo(halfW - 22f - slide, h * 0.42f)
                lineTo(halfW + 18f - slide, h * 0.58f)
                lineTo(halfW - slide, h)
                lineTo(-slide, h)
                close()
            }
            drawPath(
                leftPath,
                brush = Brush.horizontalGradient(
                    listOf(Color(0xFF040911), Color(0xFF0B1C2F), Color(0xFF0F283F)),
                    startX = -slide,
                    endX = halfW - slide
                ),
                alpha = a
            )
            val rightPath = Path().apply {
                moveTo(w + slide, 0f)
                lineTo(halfW + slide, 0f)
                lineTo(halfW - 22f + slide, h * 0.42f)
                lineTo(halfW + 18f + slide, h * 0.58f)
                lineTo(halfW + slide, h)
                lineTo(w + slide, h)
                close()
            }
            drawPath(
                rightPath,
                brush = Brush.horizontalGradient(
                    listOf(Color(0xFF0F283F), Color(0xFF0B1C2F), Color(0xFF040911)),
                    startX = halfW + slide,
                    endX = w + slide
                ),
                alpha = a
            )

            val ribColor = MechaPalette.Cyan.copy(alpha = 0.14f * a)
            for (i in 0..7) {
                val yy = h * (0.08f + i * 0.12f)
                drawLine(ribColor, Offset(-slide, yy), Offset(halfW - 40f - slide, yy - 24f), 2f)
                drawLine(ribColor, Offset(w + slide, yy), Offset(halfW + 40f + slide, yy - 24f), 2f)
            }

            val seamGlow = MechaPalette.Green.copy(alpha = 0.45f * g * a)
            val seamCore = MechaPalette.Green.copy(alpha = 0.95f * g * a)
            drawLine(seamGlow, Offset(halfW - slide, 0f), Offset(halfW - 22f - slide, h * 0.42f), 14f)
            drawLine(seamGlow, Offset(halfW - 22f - slide, h * 0.42f), Offset(halfW + 18f - slide, h * 0.58f), 14f)
            drawLine(seamGlow, Offset(halfW + 18f - slide, h * 0.58f), Offset(halfW - slide, h), 14f)
            drawLine(seamCore, Offset(halfW - slide, 0f), Offset(halfW - 22f - slide, h * 0.42f), 3.5f)
            drawLine(seamCore, Offset(halfW - 22f - slide, h * 0.42f), Offset(halfW + 18f - slide, h * 0.58f), 3.5f)
            drawLine(seamCore, Offset(halfW + 18f - slide, h * 0.58f), Offset(halfW - slide, h), 3.5f)

            drawLine(seamGlow, Offset(halfW + slide, 0f), Offset(halfW - 22f + slide, h * 0.42f), 14f)
            drawLine(seamGlow, Offset(halfW - 22f + slide, h * 0.42f), Offset(halfW + 18f + slide, h * 0.58f), 14f)
            drawLine(seamGlow, Offset(halfW + 18f + slide, h * 0.58f), Offset(halfW + slide, h), 14f)
            drawLine(seamCore, Offset(halfW + slide, 0f), Offset(halfW - 22f + slide, h * 0.42f), 3.5f)
            drawLine(seamCore, Offset(halfW - 22f + slide, h * 0.42f), Offset(halfW + 18f + slide, h * 0.58f), 3.5f)
            drawLine(seamCore, Offset(halfW + 18f + slide, h * 0.58f), Offset(halfW + slide, h), 3.5f)

            // Rotating Iron Man visor boot ring centered behind robot
            if (p < 0.72f) {
                val r = minOf(w, h) * 0.24f * (0.7f + 0.3f * g)
                val alphaRing = ((1f - p * 1.25f) * g * a).coerceIn(0f, 1f)
                val tl = Offset(w / 2f - r, h / 2f - r - 24f)
                val sz = Size(r * 2f, r * 2f)
                drawArc(
                    color = MechaPalette.Cyan.copy(alpha = 0.75f * alphaRing),
                    startAngle = ringRot,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = tl,
                    size = sz,
                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = MechaPalette.Green.copy(alpha = 0.8f * alphaRing),
                    startAngle = ringRot + 180f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = tl,
                    size = sz,
                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                )
                val r2 = r * 1.18f
                val tl2 = Offset(w / 2f - r2, h / 2f - r2 - 24f)
                drawArc(
                    color = MechaPalette.Green.copy(alpha = 0.35f * alphaRing),
                    startAngle = -ringRot * 0.8f,
                    sweepAngle = 220f,
                    useCenter = false,
                    topLeft = tl2,
                    size = Size(r2 * 2f, r2 * 2f),
                    style = Stroke(
                        width = 2.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    )
                )
            }
        }

        if (p < 0.72f) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MechaRobotAvatar(isOnline = true, mode = "HOME", sizeDp = 132.dp)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "SRF V4 SE",
                    color = MechaPalette.Green.copy(alpha = (1f - p * 1.2f).coerceIn(0f, 1f)),
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 22.sp,
                    letterSpacing = 3.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (g < 0.9f) "INITIALIZING VISOR..." else "VISOR ONLINE · TAP TO SKIP",
                    color = MechaPalette.Cyan.copy(alpha = (1f - p * 1.3f).coerceIn(0f, 1f)),
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.5.sp,
                    letterSpacing = 1.6.sp
                )
            }
        }
    }
}


@Composable
fun MechaBackdrop(modifier: Modifier = Modifier) {
    val isDark = MaterialTheme.colorScheme.surface != Color(0xFFFFFFFF)
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                colors = if (isDark) listOf(Color(0xFF061322), Color(0xFF040B14), Color(0xFF030810))
                else listOf(Color(0xFFF8FAFC), Color(0xFFF1F5F9), Color(0xFFE2E8F0))
            )
        )
        val step = 52f
        val gridCol = if (isDark) MechaPalette.Cyan.copy(alpha = 0.045f) else Color(0xFF0F172A).copy(alpha = 0.04f)
        var x = 0f
        while (x < w) {
            drawLine(gridCol, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
            x += step
        }
        var y = 0f
        while (y < h) {
            drawLine(gridCol, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
            y += step
        }
        // Subtle glowing diagonal corner accents
        drawLine(MechaPalette.Green.copy(alpha = 0.14f), Offset(0f, 0f), Offset(w * 0.42f, h * 0.10f), strokeWidth = 4f)
        drawLine(MechaPalette.Cyan.copy(alpha = 0.12f), Offset(w, 0f), Offset(w * 0.62f, h * 0.09f), strokeWidth = 4f)
        drawLine(MechaPalette.Green.copy(alpha = 0.10f), Offset(0f, h), Offset(w * 0.38f, h * 0.90f), strokeWidth = 3f)
        drawLine(MechaPalette.Cyan.copy(alpha = 0.10f), Offset(w, h), Offset(w * 0.62f, h * 0.90f), strokeWidth = 3f)
    }
}
