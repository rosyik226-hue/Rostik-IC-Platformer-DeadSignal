package com.ic.platformer.ui.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun PauseIcon(modifier: Modifier = Modifier, color: Color = Color.White) {
    PolygonIcon(polygons = SHAPES, modifier = modifier, color = color)
}

private val SHAPES = listOf(
        listOf(7f to 5f, 10f to 5f, 10f to 19f, 7f to 19f),
        listOf(14f to 5f, 17f to 5f, 17f to 19f, 14f to 19f),
)
