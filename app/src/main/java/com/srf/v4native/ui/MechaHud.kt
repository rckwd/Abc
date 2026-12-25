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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.srf.v4native.R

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
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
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
            // Metallic diagonal gradient fill
            drawPath(
                path = path,
                brush = Brush.linearGradient(
                    colors = listOf(
                        MechaPalette.CardTop,
                        MechaPalette.Card,
                        MechaPalette.CardBottom
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )
            // Soft neon accent tint at top
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(accentColor.copy(alpha = 0.16f), Color.Transparent),
                    startY = 0f,
                    endY = h * 0.55f
                )
            )
            // Outer soft glow stroke
            drawPath(
                path = path,
                color = accentColor.copy(alpha = 0.28f),
                style = Stroke(width = 8f)
            )
            // Crisp beveled neon rim
            drawPath(
                path = path,
                color = accentColor.copy(alpha = 0.88f),
                style = Stroke(width = 2.4f)
            )
            // Corner bright energy ticks (top-left & bottom-right)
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

@Composable
fun MechaLaserOverlay(
    color: Color = MechaPalette.Green,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "laser_scan")
    val progress by inf.animateFloat(
        initialValue = 0.12f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1650, easing = LinearEasing),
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
        val boxW = right - left
        val boxH = bottom - top
        val cornerLen = (w * 0.11f).coerceAtMost(48f)

        // Subtle dark vignette outside reticle
        drawRect(
            color = Color(0xFF050B14).copy(alpha = 0.28f),
            topLeft = Offset(0f, 0f),
            size = Size(w, top)
        )
        drawRect(
            color = Color(0xFF050B14).copy(alpha = 0.28f),
            topLeft = Offset(0f, bottom),
            size = Size(w, h - bottom)
        )

        // Faint dashed inner scan zone
        drawRect(
            color = color.copy(alpha = 0.42f),
            topLeft = Offset(left + 12f, top + 12f),
            size = Size((boxW - 24f).coerceAtLeast(0f), (boxH - 24f).coerceAtLeast(0f)),
            style = Stroke(
                width = 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
            )
        )

        // Layered neon corner armor brackets (glow + crisp core)
        fun drawBracket(x1: Float, y1: Float, x2: Float, y2: Float) {
            drawLine(color.copy(alpha = 0.35f), Offset(x1, y1), Offset(x2, y2), 14f, StrokeCap.Round)
            drawLine(color, Offset(x1, y1), Offset(x2, y2), 5f, StrokeCap.Round)
        }
        drawBracket(left, top, left + cornerLen, top)
        drawBracket(left, top, left, top + cornerLen)
        drawBracket(right, top, right - cornerLen, top)
        drawBracket(right, top, right, top + cornerLen)
        drawBracket(left, bottom, left + cornerLen, bottom)
        drawBracket(left, bottom, left, bottom - cornerLen)
        drawBracket(right, bottom, right - cornerLen, bottom)
        drawBracket(right, bottom, right, bottom - cornerLen)

        // Corner node dots
        val dotR = 6f
        listOf(Offset(left, top), Offset(right, top), Offset(left, bottom), Offset(right, bottom)).forEach { pt ->
            drawCircle(color.copy(alpha = 0.35f), dotR * 2f, pt)
            drawCircle(color, dotR, pt)
        }

        // Sweeping dual-layer neon laser beam
        val y = top + boxH * progress
        drawLine(color.copy(alpha = 0.25f), Offset(left + 6f, y), Offset(right - 6f, y), 18f, StrokeCap.Round)
        drawLine(color.copy(alpha = 0.65f), Offset(left + 6f, y), Offset(right - 6f, y), 6f, StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.9f), Offset(left + 12f, y), Offset(right - 12f, y), 2f, StrokeCap.Round)
    }
}
