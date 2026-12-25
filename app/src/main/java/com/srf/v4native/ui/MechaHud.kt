package com.srf.v4native.ui

import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.os.Build
import android.widget.ImageView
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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.srf.v4native.R

object MechaPalette {
    val Bg = Color(0xFF050B14)
    val Surface = Color(0xFF0A1525)
    val Card = Color(0xFF0D1B2E)
    val Border = Color(0xFF1A3A4A)
    val Green = Color(0xFF00F58A)
    val Cyan = Color(0xFF00D4FF)
    val Red = Color(0xFFFF4D6D)
    val Amber = Color(0xFFFBBF24)
    val TextMain = Color(0xFFF1F5F9)
    val TextSub = Color(0xFF7DD3FC)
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
    sizeDp: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "robot_pulse")
    val glowAlpha by inf.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )
    val floatY by inf.animateFloat(
        initialValue = -1.2f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )
    val ringColor = when {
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
            .offset(y = floatY.dp)
            .clip(CircleShape)
            .background(MechaPalette.Bg)
            .border(
                width = 1.8.dp,
                brush = Brush.sweepGradient(
                    listOf(
                        ringColor.copy(alpha = glowAlpha),
                        MechaPalette.Cyan.copy(alpha = glowAlpha * 0.65f),
                        ringColor.copy(alpha = glowAlpha)
                    )
                ),
                shape = CircleShape
            )
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedGifView(
            resId = gifRes,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun MechaLaserOverlay(
    color: Color = MechaPalette.Green,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "laser_scan")
    val progress by inf.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_y"
    )
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val padX = w * 0.08f
        val padY = h * 0.14f
        val left = padX
        val right = w - padX
        val top = padY
        val bottom = h - padY
        val cornerLen = (w * 0.09f).coerceAtMost(36f)
        val strokeW = 4.5f

        drawLine(color, Offset(left, top), Offset(left + cornerLen, top), strokeW, StrokeCap.Round)
        drawLine(color, Offset(left, top), Offset(left, top + cornerLen), strokeW, StrokeCap.Round)
        drawLine(color, Offset(right, top), Offset(right - cornerLen, top), strokeW, StrokeCap.Round)
        drawLine(color, Offset(right, top), Offset(right, top + cornerLen), strokeW, StrokeCap.Round)
        drawLine(color, Offset(left, bottom), Offset(left + cornerLen, bottom), strokeW, StrokeCap.Round)
        drawLine(color, Offset(left, bottom), Offset(left, bottom - cornerLen), strokeW, StrokeCap.Round)
        drawLine(color, Offset(right, bottom), Offset(right - cornerLen, bottom), strokeW, StrokeCap.Round)
        drawLine(color, Offset(right, bottom), Offset(right, bottom - cornerLen), strokeW, StrokeCap.Round)

        val y = top + (bottom - top) * progress
        drawLine(
            color = color.copy(alpha = 0.25f),
            start = Offset(left + 4f, y),
            end = Offset(right - 4f, y),
            strokeWidth = 10f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(left + 4f, y),
            end = Offset(right - 4f, y),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
    }
}


@Composable
fun chamferedShape(cut: Dp = 10.dp): Shape {
    val cutPx = with(LocalDensity.current) { cut.toPx() }
    return GenericShape { size, _ ->
        val c = cutPx.coerceAtMost(minOf(size.width, size.height) * 0.3f)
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
