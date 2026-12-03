package com.ic.platformer.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateValue
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

@Composable
fun GridSpriteAnimation(
    spriteSheet: ImageBitmap,
    columns: Int = 8,
    rows: Int = 8,
    totalFrames: Int = columns * rows,
    frameDurationMillis: Int = 50,
    isPixelArt: Boolean = false,
    modifier: Modifier = Modifier,
) {
    // Размер одной клетки листа
    val frameWidth = spriteSheet.width / columns
    val frameHeight = spriteSheet.height / rows

    // Бесконечный счётчик, который плавно бежит от 0 до totalFrames и начинает заново
    val infiniteTransition = rememberInfiniteTransition(label = "grid_sprite_transition")
    val currentFrame by infiniteTransition.animateValue(
        initialValue = 0,
        targetValue = totalFrames,
        typeConverter = Int.VectorConverter,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = totalFrames * frameDurationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "grid_frame_index",
    )

    Canvas(modifier = modifier) {
        val frameIndex = currentFrame.coerceIn(0, totalFrames - 1)
        // Номер колонки и строки клетки в сетке
        val column = frameIndex % columns
        val row = frameIndex / columns
        drawImage(
            image = spriteSheet,
            srcOffset = IntOffset(x = column * frameWidth, y = row * frameHeight),
            srcSize = IntSize(width = frameWidth, height = frameHeight),
            dstOffset = IntOffset.Zero,
            dstSize = IntSize(width = size.width.toInt(), height = size.height.toInt()),
            filterQuality = if (isPixelArt) FilterQuality.None else FilterQuality.Low,
        )
    }
}
