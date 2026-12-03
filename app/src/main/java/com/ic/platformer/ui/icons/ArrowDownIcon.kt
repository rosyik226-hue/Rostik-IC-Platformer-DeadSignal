package com.ic.platformer.ui.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun ArrowDownIcon(modifier: Modifier = Modifier, color: Color = Color.White) {
    PolygonIcon(polygons = SHAPES, modifier = modifier, color = color)
}

private val SHAPES = listOf(
        listOf(12f to 21f, 19.5f to 13.5f, 17f to 11f, 12f to 16f, 7f to 11f, 4.5f to 13.5f),
        listOf(12f to 13f, 19.5f to 5.5f, 17f to 3f, 12f to 8f, 7f to 3f, 4.5f to 5.5f),
)
